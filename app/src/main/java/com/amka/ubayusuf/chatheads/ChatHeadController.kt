package com.amka.ubayusuf.chatheads

import android.app.ForegroundServiceStartNotAllowedException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.amka.ubayusuf.core.diagnostics.DiagnosticLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AndroidChatHeadServicePort(
  private val context: Context,
) : ChatHeadServicePort {

  override fun canDrawOverlays(): Boolean = OverlayPermissionHelper.canDrawOverlays(context)

  override fun ensureServiceRunning(): ChatHeadStartResult {
    if (!canDrawOverlays()) {
      Log.w(TAG, "Overlay permission missing; cannot start ChatHeadService")
      DiagnosticLog.log(DiagnosticLog.TAG_FGS_START, "missing_overlay_perm")
      return ChatHeadStartResult.MissingOverlayPermission
    }
    val intent =
      Intent(context, ChatHeadService::class.java).apply {
        action = ChatHeadConstants.ACTION_SYNC
      }
    return try {
      ContextCompat.startForegroundService(context, intent)
      DiagnosticLog.log(DiagnosticLog.TAG_FGS_START, "started")
      ChatHeadStartResult.Started
    } catch (e: Exception) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        e is ForegroundServiceStartNotAllowedException
      ) {
        val reason = e.message ?: "ForegroundServiceStartNotAllowedException"
        Log.w(TAG, "Background FGS start blocked by Android 12+: $reason")
        DiagnosticLog.log(DiagnosticLog.TAG_FGS_START, "blocked_fgs")
        ChatHeadStartResult.ForegroundServiceBlocked(reason)
      } else if (e is SecurityException) {
        val reason = e.message ?: "SecurityException"
        Log.w(TAG, "SecurityException starting ChatHeadService: $reason")
        DiagnosticLog.log(DiagnosticLog.TAG_FGS_START, "blocked_security")
        ChatHeadStartResult.ForegroundServiceBlocked(reason)
      } else {
        val reason = e.message ?: e::class.java.simpleName
        Log.w(TAG, "Failed to start ChatHeadService: $reason", e)
        DiagnosticLog.log(DiagnosticLog.TAG_FGS_START, "failed:${e::class.java.simpleName}")
        ChatHeadStartResult.Failed(reason)
      }
    }
  }

  override fun stopService() {
    val intent =
      Intent(context, ChatHeadService::class.java).apply {
        action = ChatHeadConstants.ACTION_DISMISS_ALL
      }
    try {
      context.stopService(intent)
    } catch (e: Exception) {
      Log.w(TAG, "Failed to stop ChatHeadService: ${e.message}")
    }
  }

  companion object {
    private const val TAG = "AmKaChatHeads"
  }
}

class ChatHeadController(
  private val servicePort: ChatHeadServicePort,
  private val maxVisibleBubbles: Int = ChatHeadConstants.MAX_VISIBLE_BUBBLES,
) {
  private val lock = Any()
  private val _bubbles = MutableStateFlow<List<ChatHeadBubble>>(emptyList())
  val bubbles: StateFlow<List<ChatHeadBubble>> = _bubbles.asStateFlow()

  private val _activeOverlay = MutableStateFlow<ActiveOverlayState?>(null)
  val activeOverlay: StateFlow<ActiveOverlayState?> = _activeOverlay.asStateFlow()

  private val _overlaySessions = MutableStateFlow<Map<String, OverlaySession>>(emptyMap())
  val overlaySessions: StateFlow<Map<String, OverlaySession>> = _overlaySessions.asStateFlow()

  private val _recentPeerOrder = MutableStateFlow<List<String>>(emptyList())
  val recentPeerOrder: StateFlow<List<String>> = _recentPeerOrder.asStateFlow()

  private var hiddenBubbleForOverlay: ChatHeadBubble? = null

  private val _lastStartResult = MutableStateFlow<ChatHeadStartResult?>(null)
  val lastStartResult: StateFlow<ChatHeadStartResult?> = _lastStartResult.asStateFlow()

  @Volatile private var pendingServiceRetry = false

  fun showOrUpdateBubble(bubble: ChatHeadBubble): Boolean {
    return showOrUpdateBubbleWithResult(bubble) is ChatHeadStartResult.Started
  }

  fun showOrUpdateBubbleWithResult(bubble: ChatHeadBubble): ChatHeadStartResult {
    if (!servicePort.canDrawOverlays()) {
      clearAllAndStop()
      val res = ChatHeadStartResult.MissingOverlayPermission
      _lastStartResult.value = res
      return res
    }

    val updated =
      synchronized(lock) {
        val openOverlay = _activeOverlay.value
        val hidden = hiddenBubbleForOverlay
        if (openOverlay != null &&
          !bubble.isGeneric &&
          !bubble.peerUid.isNullOrBlank() &&
          (openOverlay.peerUid == bubble.peerUid || openOverlay.bubbleId == bubble.id)
        ) {
          hiddenBubbleForOverlay =
            bubble.copy(
              unreadCount = maxOf(1, bubble.unreadCount.takeIf { it > 0 } ?: ((hidden?.unreadCount ?: 0) + 1)),
              peerUid = bubble.peerUid,
              displayName = bubble.displayName ?: hidden?.displayName,
              photoUrl = bubble.photoUrl ?: hidden?.photoUrl,
              updatedAtMs = bubble.updatedAtMs,
            )
          return@synchronized _bubbles.value.ifEmpty { listOf(hiddenBubbleForOverlay!!) }
        }

        val current = _bubbles.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.id == bubble.id }
        val merged =
          if (existingIdx >= 0) {
            val existing = current.removeAt(existingIdx)
            bubble.copy(
              unreadCount = maxOf(1, bubble.unreadCount.takeIf { it > 0 } ?: (existing.unreadCount + 1)),
              peerUid = bubble.peerUid ?: existing.peerUid,
              displayName = bubble.displayName ?: existing.displayName,
              photoUrl = bubble.photoUrl ?: existing.photoUrl,
              updatedAtMs = bubble.updatedAtMs,
            )
          } else {
            bubble.copy(unreadCount = bubble.unreadCount.coerceAtLeast(1))
          }
        current.add(0, merged)
        val inactiveCap = if (openOverlay != null) (maxVisibleBubbles - 1).coerceAtLeast(0) else maxVisibleBubbles
        val trimmed = current.take(inactiveCap)
        _bubbles.value = trimmed
        val peerUid = merged.peerUid?.takeIf { it.isNotBlank() }
        if (!merged.isGeneric && peerUid != null) {
          val order = _recentPeerOrder.value.toMutableList()
          order.remove(peerUid)
          order.add(0, peerUid)
          _recentPeerOrder.value = order.take(maxVisibleBubbles)
        }
        trimmed
      }

    if (updated.isEmpty()) {
      return ChatHeadStartResult.Failed("No bubbles to display")
    }

    val startResult = servicePort.ensureServiceRunning()
    _lastStartResult.value = startResult
    pendingServiceRetry =
      startResult is ChatHeadStartResult.ForegroundServiceBlocked ||
        startResult is ChatHeadStartResult.Failed
    return startResult
  }

  /**
   * Opens the floating overlay conversation window for [bubble] instead of launching MainActivity.
   * Returns false if overlay permission is missing (clearing state) or if [bubble] is generic / lacks peerUid.
   */
  fun openOverlay(bubble: ChatHeadBubble): Boolean {
    if (!servicePort.canDrawOverlays()) {
      clearAllAndStop()
      val res = ChatHeadStartResult.MissingOverlayPermission
      _lastStartResult.value = res
      return false
    }
    val peerUid = bubble.peerUid?.takeIf { it.isNotBlank() }
    if (bubble.isGeneric || peerUid == null) {
      return false
    }

    val safeBubbleDisplayName =
      bubble.displayName
        ?.takeUnless { PeerDisplayNameResolver.isLikelyRawIdentifier(it, peerUid) }
        ?.let(PeerDisplayNameResolver::normalize)
        .orEmpty()

    synchronized(lock) {
      val current = _bubbles.value.toMutableList()
      val prevActive = _activeOverlay.value
      val prevHidden = hiddenBubbleForOverlay
      val sessions = LinkedHashMap(_overlaySessions.value)

      // Minimize previously fullscreen peer back to its bubble while keeping its session and draft.
      if (prevActive != null && prevActive.peerUid != peerUid) {
        sessions[prevActive.peerUid]?.let { prevSession ->
          sessions[prevActive.peerUid] = prevSession.copy(draft = prevActive.draft)
        }
        val restored =
          prevHidden
            ?: ChatHeadBubble(
              id = prevActive.bubbleId,
              peerUid = prevActive.peerUid,
              displayName = prevActive.peerName.ifBlank { null },
              photoUrl = prevActive.photoUrl,
              unreadCount = 1,
            )
        current.removeAll { it.id == restored.id || (restored.peerUid != null && it.peerUid == restored.peerUid) }
        current.add(0, restored)
      } else if (prevHidden != null && prevHidden.id != bubble.id && prevHidden.peerUid != peerUid) {
        current.removeAll { it.id == prevHidden.id }
        current.add(0, prevHidden)
      }

      val existing = current.firstOrNull { it.id == bubble.id || it.peerUid == peerUid }
      current.removeAll { it.id == bubble.id || it.peerUid == peerUid }
      hiddenBubbleForOverlay = (existing ?: bubble).copy(unreadCount = 1)
      // Keep active (1) + inactive strip bubbles <= maxVisibleBubbles to avoid orphaned bubbles without sessions.
      val maxInactive = (maxVisibleBubbles - 1).coerceAtLeast(0)
      _bubbles.value = current.take(maxInactive)

      val order = _recentPeerOrder.value.toMutableList()
      order.remove(peerUid)
      order.add(0, peerUid)
      _recentPeerOrder.value = order.take(maxVisibleBubbles)

      val existingSafeName =
        existing?.displayName
          ?.takeUnless { PeerDisplayNameResolver.isLikelyRawIdentifier(it, peerUid) }
          ?.let(PeerDisplayNameResolver::normalize)
          .orEmpty()
      val existingSession = sessions.remove(peerUid)
      val resolvedName =
        existingSafeName
          .ifBlank { safeBubbleDisplayName }
          .ifBlank { existingSession?.peerName.orEmpty() }
      val resolvedPhoto = existing?.photoUrl ?: bubble.photoUrl ?: existingSession?.photoUrl
      val preservedDraft = existingSession?.draft.orEmpty()

      val nextSession =
        OverlaySession(
          peerUid = peerUid,
          bubbleId = bubble.id,
          peerName = resolvedName,
          photoUrl = resolvedPhoto,
          draft = preservedDraft,
          createdAtMs = existingSession?.createdAtMs ?: System.currentTimeMillis(),
        )
      sessions[peerUid] = nextSession
      while (sessions.size > maxVisibleBubbles) {
        val currentOrder = _recentPeerOrder.value
        val oldestKey =
          sessions.keys
            .filter { it != peerUid }
            .maxByOrNull { key ->
              val idx = currentOrder.indexOf(key)
              if (idx < 0) Int.MAX_VALUE else idx
            } ?: break
        sessions.remove(oldestKey)
      }
      _overlaySessions.value = sessions

      _activeOverlay.value =
        ActiveOverlayState(
          bubbleId = bubble.id,
          peerUid = peerUid,
          peerName = resolvedName,
          photoUrl = resolvedPhoto,
          draft = preservedDraft,
        )
    }

    val startResult = servicePort.ensureServiceRunning()
    _lastStartResult.value = startResult
    pendingServiceRetry =
      startResult is ChatHeadStartResult.ForegroundServiceBlocked ||
        startResult is ChatHeadStartResult.Failed
    return true
  }

  fun updateSessionDraft(peerUid: String, draft: String) {
    if (peerUid.isBlank()) return
    synchronized(lock) {
      val sessions = LinkedHashMap(_overlaySessions.value)
      val existing = sessions[peerUid]
      if (existing != null) {
        sessions[peerUid] = existing.copy(draft = draft)
        _overlaySessions.value = sessions
      }
      val active = _activeOverlay.value
      if (active != null && active.peerUid == peerUid && active.draft != draft) {
        _activeOverlay.value = active.copy(draft = draft)
      }
    }
  }

  /** Closes the floating overlay window and restores its chat head bubble. */
  fun minimizeOverlay() {
    val hasBubbles =
      synchronized(lock) {
        val active = _activeOverlay.value
        if (active != null) {
          val sessions = LinkedHashMap(_overlaySessions.value)
          sessions[active.peerUid]?.let { existing ->
            sessions[active.peerUid] = existing.copy(draft = active.draft)
            _overlaySessions.value = sessions
          }
        }
        val restored = hiddenBubbleForOverlay
        hiddenBubbleForOverlay = null
        _activeOverlay.value = null
        if (restored != null) {
          val current = _bubbles.value.toMutableList()
          current.removeAll { it.id == restored.id || (restored.peerUid != null && it.peerUid == restored.peerUid) }
          current.add(0, restored)
          _bubbles.value = current.take(maxVisibleBubbles)
          val restoredPeer = restored.peerUid?.takeIf { it.isNotBlank() }
          if (restoredPeer != null) {
            val order = _recentPeerOrder.value.toMutableList()
            order.remove(restoredPeer)
            order.add(0, restoredPeer)
            _recentPeerOrder.value = order.take(maxVisibleBubbles)
          }
        }
        _bubbles.value.isNotEmpty()
      }

    if (!hasBubbles) {
      pendingServiceRetry = false
      servicePort.stopService()
    } else if (servicePort.canDrawOverlays()) {
      val result = servicePort.ensureServiceRunning()
      _lastStartResult.value = result
      pendingServiceRetry =
        result is ChatHeadStartResult.ForegroundServiceBlocked ||
          result is ChatHeadStartResult.Failed
    } else {
      clearAllAndStop()
    }
  }

  /** Closes the floating overlay window and optionally removes its bubble. */
  fun closeOverlay(removeBubble: Boolean = true) {
    if (!removeBubble) {
      minimizeOverlay()
      return
    }
    val hasRemaining =
      synchronized(lock) {
        val active = _activeOverlay.value
        val hidden = hiddenBubbleForOverlay
        _activeOverlay.value = null
        hiddenBubbleForOverlay = null
        if (active != null || hidden != null) {
          val sessions = LinkedHashMap(_overlaySessions.value)
          val removedPeers = HashSet<String>()
          if (active != null) {
            sessions.remove(active.peerUid)
            removedPeers.add(active.peerUid)
          }
          hidden?.peerUid?.let {
            sessions.remove(it)
            removedPeers.add(it)
          }
          _overlaySessions.value = sessions
          if (removedPeers.isNotEmpty()) {
            _recentPeerOrder.value = _recentPeerOrder.value.filterNot { it in removedPeers }
          }
          _bubbles.value =
            _bubbles.value.filterNot {
              (active != null && (it.id == active.bubbleId || it.peerUid == active.peerUid)) ||
                (hidden != null && it.id == hidden.id)
            }
        }
        _bubbles.value.isNotEmpty()
      }

    if (!hasRemaining) {
      pendingServiceRetry = false
      servicePort.stopService()
    } else if (servicePort.canDrawOverlays()) {
      val result = servicePort.ensureServiceRunning()
      _lastStartResult.value = result
      pendingServiceRetry =
        result is ChatHeadStartResult.ForegroundServiceBlocked ||
          result is ChatHeadStartResult.Failed
    } else {
      clearAllAndStop()
    }
  }

  /**
   * Closes any open overlay window when the full MainActivity resumes to avoid duplicate UI.
   * Drops the hidden bubble for that active overlay while leaving unrelated bubbles intact.
   */
  fun closeOverlayOnly() {
    val hadOverlay =
      synchronized(lock) {
        val open = _activeOverlay.value != null || hiddenBubbleForOverlay != null || _overlaySessions.value.isNotEmpty()
        _activeOverlay.value = null
        hiddenBubbleForOverlay = null
        _overlaySessions.value = emptyMap()
        val remainingPeers = _bubbles.value.mapNotNullTo(HashSet()) { it.peerUid }
        _recentPeerOrder.value = _recentPeerOrder.value.filter { it in remainingPeers }
        open
      }
    if (!hadOverlay) return
    val hasRemaining = synchronized(lock) { _bubbles.value.isNotEmpty() }
    if (!hasRemaining) {
      pendingServiceRetry = false
      servicePort.stopService()
    }
  }

  fun retryStartService(fallbackBubble: ChatHeadBubble? = null): ChatHeadStartResult {
    if (!servicePort.canDrawOverlays()) {
      clearAllAndStop()
      val res = ChatHeadStartResult.MissingOverlayPermission
      _lastStartResult.value = res
      return res
    }
    val hasContent = synchronized(lock) { _bubbles.value.isNotEmpty() || _activeOverlay.value != null }
    if (!hasContent) {
      return if (fallbackBubble != null) {
        showOrUpdateBubbleWithResult(fallbackBubble)
      } else {
        ChatHeadStartResult.Failed("No bubbles queued")
      }
    }
    val result = servicePort.ensureServiceRunning()
    _lastStartResult.value = result
    pendingServiceRetry =
      result is ChatHeadStartResult.ForegroundServiceBlocked ||
        result is ChatHeadStartResult.Failed
    return result
  }

  fun retryStartIfPending(): ChatHeadStartResult? {
    if (!pendingServiceRetry) return null
    val hasContent = synchronized(lock) { _bubbles.value.isNotEmpty() || _activeOverlay.value != null }
    if (!hasContent) {
      pendingServiceRetry = false
      return null
    }
    return retryStartService()
  }

  internal fun reportServiceStartFailure(result: ChatHeadStartResult) {
    _lastStartResult.value = result
    val tagDetail =
      when (result) {
        is ChatHeadStartResult.ForegroundServiceBlocked -> "service_blocked"
        ChatHeadStartResult.MissingOverlayPermission -> "service_missing_perm"
        is ChatHeadStartResult.Failed -> "service_failed"
        ChatHeadStartResult.Started -> "service_started"
      }
    DiagnosticLog.log(DiagnosticLog.TAG_FGS_START, tagDetail)
    pendingServiceRetry =
      result is ChatHeadStartResult.ForegroundServiceBlocked ||
        result is ChatHeadStartResult.Failed
  }

  fun dismissBubble(bubbleId: String) {
    val hasAnyContent =
      synchronized(lock) {
        val active = _activeOverlay.value
        val sessions = LinkedHashMap(_overlaySessions.value)
        if (active != null && active.bubbleId == bubbleId) {
          _activeOverlay.value = null
          hiddenBubbleForOverlay = null
          sessions.remove(active.peerUid)
        }
        sessions.entries.removeAll { it.value.bubbleId == bubbleId }
        _overlaySessions.value = sessions
        val remaining = _bubbles.value.filterNot { it.id == bubbleId }.also { _bubbles.value = it }
        val activePeer = _activeOverlay.value?.peerUid
        val keepPeers = remaining.mapNotNullTo(HashSet()) { it.peerUid }.apply {
          if (!activePeer.isNullOrBlank()) add(activePeer)
        }
        _recentPeerOrder.value = _recentPeerOrder.value.filter { it in keepPeers }
        remaining.isNotEmpty() || _activeOverlay.value != null
      }
    if (!hasAnyContent) {
      pendingServiceRetry = false
      servicePort.stopService()
    } else if (servicePort.canDrawOverlays()) {
      val result = servicePort.ensureServiceRunning()
      _lastStartResult.value = result
      pendingServiceRetry =
        result is ChatHeadStartResult.ForegroundServiceBlocked ||
          result is ChatHeadStartResult.Failed
    } else {
      clearAllAndStop()
    }
  }

  fun dismissForPeer(peerUid: String) {
    if (peerUid.isBlank()) return
    val hasAnyContent =
      synchronized(lock) {
        val active = _activeOverlay.value
        if (active != null && (active.peerUid == peerUid || active.bubbleId == peerUid)) {
          _activeOverlay.value = null
          hiddenBubbleForOverlay = null
        }
        val sessions = LinkedHashMap(_overlaySessions.value)
        sessions.remove(peerUid)
        _overlaySessions.value = sessions
        _recentPeerOrder.value = _recentPeerOrder.value.filterNot { it == peerUid }
        val remaining =
          _bubbles.value.filterNot { it.peerUid == peerUid || it.id == peerUid }.also {
            _bubbles.value = it
          }
        remaining.isNotEmpty() || _activeOverlay.value != null
      }
    if (!hasAnyContent) {
      pendingServiceRetry = false
      servicePort.stopService()
    } else if (servicePort.canDrawOverlays()) {
      val result = servicePort.ensureServiceRunning()
      _lastStartResult.value = result
      pendingServiceRetry =
        result is ChatHeadStartResult.ForegroundServiceBlocked ||
          result is ChatHeadStartResult.Failed
    } else {
      clearAllAndStop()
    }
  }

  fun clearAllAndStop() {
    synchronized(lock) {
      _bubbles.value = emptyList()
      _activeOverlay.value = null
      _overlaySessions.value = emptyMap()
      _recentPeerOrder.value = emptyList()
      hiddenBubbleForOverlay = null
    }
    pendingServiceRetry = false
    servicePort.stopService()
  }

  fun resolveBubbleId(peerUid: String?, isGeneric: Boolean): String =
    if (isGeneric || peerUid.isNullOrBlank()) GENERIC_BUBBLE_ID else peerUid

  companion object {
    const val GENERIC_BUBBLE_ID = "__amka_generic__"
  }
}
