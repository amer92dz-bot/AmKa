package com.amka.ubayusuf.chatheads

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

data class ChatHeadBubble(
  val id: String,
  val peerUid: String? = null,
  val displayName: String? = null,
  val unreadCount: Int = 1,
  val photoUrl: String? = null,
  val isGeneric: Boolean = false,
  val showName: Boolean = false,
  val updatedAtMs: Long = System.currentTimeMillis(),
)

data class OverlaySession(
  val peerUid: String,
  val bubbleId: String,
  val peerName: String,
  val photoUrl: String? = null,
  val draft: String = "",
  val createdAtMs: Long = System.currentTimeMillis(),
)

data class ActiveOverlayState(
  val bubbleId: String,
  val peerUid: String,
  val peerName: String,
  val photoUrl: String? = null,
  val draft: String = "",
)

object ChatHeadConstants {
  const val CHANNEL_ID_CHAT_HEADS = "chat_heads"
  const val NOTIFICATION_ID_CHAT_HEADS = 4102
  const val MAX_VISIBLE_BUBBLES = 5

  const val ACTION_SHOW_OR_UPDATE = "com.amka.ubayusuf.chatheads.SHOW_OR_UPDATE"
  const val ACTION_SHOW_BUBBLES = "com.amka.ubayusuf.chatheads.SHOW_BUBBLES"
  const val ACTION_DISMISS_BUBBLE = "com.amka.ubayusuf.chatheads.DISMISS_BUBBLE"
  const val ACTION_DISMISS_ALL = "com.amka.ubayusuf.chatheads.DISMISS_ALL"
  const val ACTION_SYNC = "com.amka.ubayusuf.chatheads.SYNC"

  const val EXTRA_BUBBLE_ID = "com.amka.ubayusuf.extra.BUBBLE_ID"
  const val EXTRA_OPEN_PEER_UID = "com.amka.ubayusuf.extra.OPEN_PEER_UID"
  const val EXTRA_OPEN_PEER_NAME = "com.amka.ubayusuf.extra.OPEN_PEER_NAME"
  const val EXTRA_UNREAD_COUNT = "com.amka.ubayusuf.extra.UNREAD_COUNT"
  const val EXTRA_PHOTO_URL = "com.amka.ubayusuf.extra.PHOTO_URL"
  const val EXTRA_IS_GENERIC = "com.amka.ubayusuf.extra.IS_GENERIC"
  const val EXTRA_SHOW_NAME = "com.amka.ubayusuf.extra.SHOW_NAME"
}

sealed interface ChatHeadStartResult {
  data object Started : ChatHeadStartResult
  data object MissingOverlayPermission : ChatHeadStartResult
  data class ForegroundServiceBlocked(val reason: String) : ChatHeadStartResult
  data class Failed(val reason: String) : ChatHeadStartResult
}

object OverlayPermissionHelper {
  fun canDrawOverlays(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
      runCatching { Settings.canDrawOverlays(context) }.getOrDefault(false)
    } else {
      true
    }

  fun buildOverlayPermissionIntent(context: Context): Intent =
    Intent(
      Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
      Uri.parse("package:${context.packageName}"),
    ).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}

interface ChatHeadServicePort {
  fun canDrawOverlays(): Boolean
  fun ensureServiceRunning(): ChatHeadStartResult
  fun stopService()
}
