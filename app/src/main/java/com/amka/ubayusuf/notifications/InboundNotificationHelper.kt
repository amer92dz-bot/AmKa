package com.amka.ubayusuf.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.amka.ubayusuf.MainActivity
import com.amka.ubayusuf.R
import com.amka.ubayusuf.chatheads.ChatHeadActionReceiver
import com.amka.ubayusuf.chatheads.ChatHeadConstants
import com.amka.ubayusuf.core.diagnostics.DiagnosticLog

object InboundNotificationHelper {
  private const val TAG = "AmKaNotifications"
  const val LEGACY_CHANNEL_ID_MESSAGES = "messages"
  const val LEGACY_CHANNEL_ID_MESSAGES_V2 = "messages_v2"
  const val CHANNEL_ID_MESSAGES = "messages_v3"
  const val CHANNEL_ID_CONNECTION = ConnectionKeepAliveService.CHANNEL_ID_CONNECTION
  const val NOTIFICATION_ID_INBOUND = 4101
  const val NOTIFICATION_ID_TEST = 4103
  const val WORK_TAG_INBOUND = "amka_inbound_notifications"
  const val KEY_EXPECTED_UID = "expected_uid"
  const val MAX_INBOX_QUERY_LIMIT = 20

  fun messageSoundUri(context: Context): Uri =
    Uri.parse("android.resource://${context.packageName}/${R.raw.amka_message}")

  fun ensureMessageNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(NotificationManager::class.java) ?: return
    val soundUri = messageSoundUri(context)
    val audioAttributes =
      AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    val channel =
      NotificationChannel(
        CHANNEL_ID_MESSAGES,
        context.getString(R.string.notif_channel_messages_name),
        NotificationManager.IMPORTANCE_HIGH,
      ).apply {
        description = context.getString(R.string.notif_channel_messages_desc)
        lockscreenVisibility = android.app.Notification.VISIBILITY_PRIVATE
        setSound(soundUri, audioAttributes)
      }
    manager.createNotificationChannel(channel)
    runCatching { manager.deleteNotificationChannel(LEGACY_CHANNEL_ID_MESSAGES) }
    runCatching { manager.deleteNotificationChannel(LEGACY_CHANNEL_ID_MESSAGES_V2) }
  }

  fun ensureChatHeadsNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(NotificationManager::class.java) ?: return
    val channel =
      NotificationChannel(
        ChatHeadConstants.CHANNEL_ID_CHAT_HEADS,
        context.getString(R.string.notif_channel_chat_heads_name),
        NotificationManager.IMPORTANCE_LOW,
      ).apply {
        description = context.getString(R.string.notif_channel_chat_heads_desc)
        setShowBadge(false)
      }
    manager.createNotificationChannel(channel)
  }

  fun ensureConnectionNotificationChannel(context: Context) {
    ConnectionKeepAliveService.ensureChannel(context)
  }

  fun hasPostNotificationsPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun isMessageChannelEnabled(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return true
    val manager = context.getSystemService(NotificationManager::class.java) ?: return true
    val channel = manager.getNotificationChannel(CHANNEL_ID_MESSAGES) ?: return true
    return channel.importance != NotificationManager.IMPORTANCE_NONE
  }

  fun canPostNotifications(context: Context): Boolean {
    if (!hasPostNotificationsPermission(context)) {
      return false
    }
    val appEnabled =
      runCatching { NotificationManagerCompat.from(context).areNotificationsEnabled() }
        .getOrDefault(false)
    if (!appEnabled) return false
    return isMessageChannelEnabled(context)
  }

  @SuppressLint("MissingPermission")
  fun postGenericInboundNotification(
    context: Context,
    unseenCount: Int,
    requestCount: Int = 0,
    includeShowBubbleAction: Boolean = false,
    bubblePeerUid: String? = null,
    bubbleIsGeneric: Boolean = bubblePeerUid.isNullOrBlank(),
    notificationId: Int = NOTIFICATION_ID_INBOUND,
  ): Boolean {
    if (unseenCount <= 0) {
      DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_SKIPPED, "count_zero")
      return false
    }
    ensureMessageNotificationChannel(context)
    if (!hasPostNotificationsPermission(context)) {
      Log.w(TAG, "Skipping notification: POST_NOTIFICATIONS permission denied")
      DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_SKIPPED, "permission_denied")
      return false
    }
    val appEnabled =
      runCatching { NotificationManagerCompat.from(context).areNotificationsEnabled() }
        .getOrDefault(false)
    if (!appEnabled) {
      Log.w(TAG, "Skipping notification: app notifications disabled in system settings")
      DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_SKIPPED, "app_disabled")
      return false
    }
    if (!isMessageChannelEnabled(context)) {
      Log.w(TAG, "Skipping notification: '$CHANNEL_ID_MESSAGES' channel importance is NONE")
      DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_SKIPPED, "channel_disabled")
      return false
    }

    val launchIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        if (!bubblePeerUid.isNullOrBlank()) {
          putExtra(ChatHeadConstants.EXTRA_OPEN_PEER_UID, bubblePeerUid)
        }
      }
    val pendingIntent =
      PendingIntent.getActivity(
        context,
        notificationId,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val title = context.getString(R.string.notif_new_message_title)
    val onlyRequests = requestCount > 0 && requestCount == unseenCount
    val body =
      when {
        onlyRequests && requestCount == 1 ->
          context.getString(R.string.notif_new_request_body)
        onlyRequests ->
          context.getString(R.string.notif_new_requests_body, requestCount)
        unseenCount == 1 ->
          context.getString(R.string.notif_new_message_body)
        else ->
          context.getString(R.string.notif_new_messages_body, unseenCount)
      }

    val builder =
      NotificationCompat.Builder(context, CHANNEL_ID_MESSAGES)
        .setSmallIcon(R.drawable.ic_stat_message)
        .setContentTitle(title)
        .setContentText(body)
        .setCategory(NotificationCompat.CATEGORY_MESSAGE)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
        .setSound(messageSoundUri(context))
        .setOnlyAlertOnce(true)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)

    if (includeShowBubbleAction) {
      val showBubbleIntent =
        Intent(context, ChatHeadActionReceiver::class.java).apply {
          action = ChatHeadConstants.ACTION_SHOW_BUBBLES
          if (!bubblePeerUid.isNullOrBlank()) {
            putExtra(ChatHeadConstants.EXTRA_OPEN_PEER_UID, bubblePeerUid)
          }
          putExtra(ChatHeadConstants.EXTRA_IS_GENERIC, bubbleIsGeneric)
        }
      val showBubblePendingIntent =
        PendingIntent.getBroadcast(
          context,
          notificationId + 10,
          showBubbleIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      builder.addAction(
        0,
        context.getString(R.string.chat_heads_action_show_bubble),
        showBubblePendingIntent,
      )
    }

    return try {
      NotificationManagerCompat.from(context).notify(notificationId, builder.build())
      DiagnosticLog.log(
        DiagnosticLog.TAG_NOTIFY_OK,
        "id=$notificationId ch=$CHANNEL_ID_MESSAGES n=$unseenCount req=$requestCount",
      )
      true
    } catch (e: Exception) {
      Log.w(TAG, "Failed to post notification id=$notificationId: ${e.message}", e)
      DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_SKIPPED, "err:${e::class.java.simpleName}")
      false
    }
  }

  fun postTestNotification(
    context: Context,
    includeShowBubbleAction: Boolean = false,
  ): Boolean {
    return postGenericInboundNotification(
      context = context,
      unseenCount = 1,
      requestCount = 0,
      includeShowBubbleAction = includeShowBubbleAction,
      bubbleIsGeneric = true,
      notificationId = NOTIFICATION_ID_TEST,
    )
  }

  fun clearInboundNotifications(context: Context) {
    runCatching { NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_INBOUND) }
  }
}
