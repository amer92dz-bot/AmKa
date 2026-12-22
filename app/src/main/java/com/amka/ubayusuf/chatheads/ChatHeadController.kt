package com.amka.ubayusuf.chatheads

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AndroidChatHeadServicePort(
  private val context: Context,
) : ChatHeadServicePort {

  override fun canDrawOverlays(): Boolean = OverlayPermissionHelper.canDrawOverlays(context)

  override fun ensureServiceRunning() {
    val intent =
      Intent(context, ChatHeadService::class.java).apply {
        action = ChatHeadConstants.ACTION_SYNC
      }
    runCatching {
      ContextCompat.startForegroundService(context, intent)
    }
  }

  override fun stopService() {
    val intent =
      Intent(context, ChatHeadService::class.java).apply {
        action = ChatHeadConstants.ACTION_DISMISS_ALL
      }
    runCatching {
      context.stopService(intent)
    }
  }
}

class ChatHeadController(
  private val servicePort: ChatHeadServicePort,
  private val maxVisibleBubbles: Int = ChatHeadConstants.MAX_VISIBLE_BUBBLES,
) {
  private val lock = Any()
  private val _bubbles = MutableStateFlow<List<ChatHeadBubble>>(emptyList())
  val bubbles: StateFlow<List<ChatHeadBubble>> = _bubbles.asStateFlow()

  fun showOrUpdateBubble(bubble: ChatHeadBubble): Boolean {
    if (!servicePort.canDrawOverlays()) {
      clearAllAndStop()
      return false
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

    if (updated.isNotEmpty()) {
      servicePort.ensureServiceRunning()
    }
    return true
  }

  fun dismissBubble(bubbleId: String) {
    val remaining =
      synchronized(lock) {
        _bubbles.value.filterNot { it.id == bubbleId }.also { _bubbles.value = it }
      }
    if (remaining.isEmpty()) {
      servicePort.stopService()
    } else if (servicePort.canDrawOverlays()) {
      servicePort.ensureServiceRunning()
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
      servicePort.stopService()
    } else if (servicePort.canDrawOverlays()) {
      servicePort.ensureServiceRunning()
    } else {
      clearAllAndStop()
    }
  }

  fun clearAllAndStop() {
    synchronized(lock) {
      _bubbles.value = emptyList()
    }
    servicePort.stopService()
  }

  fun resolveBubbleId(peerUid: String?, isGeneric: Boolean): String =
    if (isGeneric || peerUid.isNullOrBlank()) GENERIC_BUBBLE_ID else peerUid

  companion object {
    const val GENERIC_BUBBLE_ID = "__amka_generic__"
  }
}
