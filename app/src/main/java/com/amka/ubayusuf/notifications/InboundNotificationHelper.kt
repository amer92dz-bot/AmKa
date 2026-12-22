package com.amka.ubayusuf.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.amka.ubayusuf.MainActivity
import com.amka.ubayusuf.R

object InboundNotificationHelper {
  const val CHANNEL_ID_MESSAGES = "messages"
  const val NOTIFICATION_ID_INBOUND = 4101
  const val WORK_TAG_INBOUND = "amka_inbound_notifications"
  const val KEY_EXPECTED_UID = "expected_uid"
  const val MAX_INBOX_QUERY_LIMIT = 20

  fun ensureMessageNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(NotificationManager::class.java) ?: return
    val channel =
      NotificationChannel(
        CHANNEL_ID_MESSAGES,
        context.getString(R.string.notif_channel_messages_name),
        NotificationManager.IMPORTANCE_DEFAULT,
      ).apply {
        description = context.getString(R.string.notif_channel_messages_desc)
      }
    manager.createNotificationChannel(channel)
  }

  fun ensureChatHeadsNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(NotificationManager::class.java) ?: return
    val channel =
      NotificationChannel(
        com.amka.ubayusuf.chatheads.ChatHeadConstants.CHANNEL_ID_CHAT_HEADS,
        context.getString(R.string.notif_channel_chat_heads_name),
        NotificationManager.IMPORTANCE_LOW,
      ).apply {
        description = context.getString(R.string.notif_channel_chat_heads_desc)
        setShowBadge(false)
      }
    manager.createNotificationChannel(channel)
  }

  fun hasPostNotificationsPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun canPostNotifications(context: Context): Boolean {
    if (!hasPostNotificationsPermission(context)) return false
    return runCatching { NotificationManagerCompat.from(context).areNotificationsEnabled() }
      .getOrDefault(false)
  }

  @SuppressLint("MissingPermission")
  fun postGenericInboundNotification(
    context: Context,
    unseenCount: Int,
    requestCount: Int = 0,
  ): Boolean {
    if (unseenCount <= 0) return false
    ensureMessageNotificationChannel(context)
    if (!canPostNotifications(context)) return false

    val launchIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
    val pendingIntent =
      PendingIntent.getActivity(
        context,
        NOTIFICATION_ID_INBOUND,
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

    val notification =
      NotificationCompat.Builder(context, CHANNEL_ID_MESSAGES)
        .setSmallIcon(R.drawable.ic_stat_message)
        .setContentTitle(title)
        .setContentText(body)
        .setCategory(NotificationCompat.CATEGORY_MESSAGE)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .build()

    return runCatching {
      NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_INBOUND, notification)
      true
    }.getOrDefault(false)
  }

  fun clearInboundNotifications(context: Context) {
    runCatching { NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID_INBOUND) }
  }
}
