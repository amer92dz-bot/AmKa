package com.amka.ubayusuf.chatheads

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.amka.ubayusuf.AmKaApplication

class ChatHeadActionReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    val app = context.applicationContext as? AmKaApplication ?: return
    when (intent?.action) {
      ChatHeadConstants.ACTION_DISMISS_ALL -> app.container.chatHeadController.clearAllAndStop()
      ChatHeadConstants.ACTION_DISMISS_BUBBLE -> {
        val id = intent.getStringExtra(ChatHeadConstants.EXTRA_BUBBLE_ID).orEmpty()
        if (id.isNotBlank()) {
          app.container.chatHeadController.dismissBubble(id)
        }
      }
    }
  }
}
