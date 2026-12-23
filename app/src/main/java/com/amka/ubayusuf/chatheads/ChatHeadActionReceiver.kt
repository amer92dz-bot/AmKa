package com.amka.ubayusuf.chatheads

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.amka.ubayusuf.AmKaApplication

class ChatHeadActionReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val app = context.applicationContext as? AmKaApplication ?: return
    val controller = app.container.chatHeadController
    when (intent?.action) {
      ChatHeadConstants.ACTION_SHOW_BUBBLES -> {
        val peerUid = intent.getStringExtra(ChatHeadConstants.EXTRA_OPEN_PEER_UID)?.takeIf { it.isNotBlank() }
        val isGeneric = intent.getBooleanExtra(ChatHeadConstants.EXTRA_IS_GENERIC, peerUid == null)
        val fallbackBubble =
          ChatHeadBubble(
            id = controller.resolveBubbleId(peerUid, isGeneric = isGeneric),
            peerUid = peerUid,
            displayName = null,
            unreadCount = 1,
            isGeneric = isGeneric,
            showName = false,
            updatedAtMs = System.currentTimeMillis(),
          )
        controller.retryStartService(fallbackBubble = fallbackBubble)
      }
      ChatHeadConstants.ACTION_DISMISS_ALL -> controller.clearAllAndStop()
      ChatHeadConstants.ACTION_DISMISS_BUBBLE -> {
        val id = intent.getStringExtra(ChatHeadConstants.EXTRA_BUBBLE_ID).orEmpty()
        if (id.isNotBlank()) {
          controller.dismissBubble(id)
        }
      }
    }
  }
}
