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
        current.take(maxVisibleBubbles).also { _bubbles.value = it }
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

  fun retryStartService(fallbackBubble: ChatHeadBubble? = null): ChatHeadStartResult {
    if (!servicePort.canDrawOverlays()) {
      clearAllAndStop()
      val res = ChatHeadStartResult.MissingOverlayPermission
      _lastStartResult.value = res
      return res
    }
    val current = synchronized(lock) { _bubbles.value }
    if (current.isEmpty()) {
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
    val current = synchronized(lock) { _bubbles.value }
    if (current.isEmpty()) {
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
    val remaining =
      synchronized(lock) {
        _bubbles.value.filterNot { it.id == bubbleId }.also { _bubbles.value = it }
      }
    if (remaining.isEmpty()) {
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
    val remaining =
      synchronized(lock) {
        _bubbles.value.filterNot { it.peerUid == peerUid || it.id == peerUid }.also {
          _bubbles.value = it
        }
      }
    if (remaining.isEmpty()) {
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
