package com.amka.ubayusuf.notifications

import android.app.ForegroundServiceStartNotAllowedException
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.amka.ubayusuf.AmKaApplication
import com.amka.ubayusuf.MainActivity
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.diagnostics.DiagnosticLog
import kotlinx.coroutines.launch

/**
 * Optional persistent foreground service (`specialUse`) that keeps AmKa's Firestore
 * relay listener alive in the background while the user has "Keep connected" enabled.
 *
 * Never auto-started from BOOT or background; only started while the user is in the
 * foreground with an approved signed-in account and `keepConnectedEnabled == true`.
 */
class ConnectionKeepAliveService : Service() {
  private var isForegroundStarted = false

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    // Always enter foreground immediately before any early stop to prevent
    // ForegroundServiceDidNotStartInTimeException on Android 12+.
    if (!startForegroundCompat()) {
      DiagnosticLog.log(DiagnosticLog.TAG_KEEP_ALIVE, "fgs_start_failed")
      stopSelf()
      return START_NOT_STICKY
    }

    val container = (application as? AmKaApplication)?.container
    if (container == null) {
      DiagnosticLog.log(DiagnosticLog.TAG_KEEP_ALIVE, "stopped_no_container")
      stopForegroundAndSelf()
      return START_NOT_STICKY
    }

    val uid = resolveActiveUid(container)
    if (intent?.action == ACTION_STOP) {
      DiagnosticLog.log(DiagnosticLog.TAG_KEEP_ALIVE, "action_stop")
      if (!uid.isNullOrBlank()) {
        container.applicationScope.launch {
          runCatching { container.preferencesRepository.setKeepConnectedEnabled(uid, false) }
        }
      }
      stopForegroundAndSelf()
      return START_NOT_STICKY
    }

    if (uid.isNullOrBlank()) {
      DiagnosticLog.log(DiagnosticLog.TAG_KEEP_ALIVE, "stopped_no_uid")
      stopForegroundAndSelf()
      return START_NOT_STICKY
    }

    DiagnosticLog.log(DiagnosticLog.TAG_KEEP_ALIVE, "started")
    container.applicationScope.launch {
      val enabled =
        runCatching { container.preferencesRepository.isKeepConnectedEnabled(uid) }
          .getOrDefault(true)
      if (!enabled) {
        DiagnosticLog.log(DiagnosticLog.TAG_KEEP_ALIVE, "stopped_pref_off")
        stopForegroundAndSelf()
        return@launch
      }
      runCatching { container.databaseProvider.getDatabaseForUser(uid) }
        .onFailure { err ->
          Log.w(TAG, "Vault open failed in keep-alive: ${err::class.java.simpleName}")
          DiagnosticLog.log(
            DiagnosticLog.TAG_KEEP_ALIVE,
            "vault_err:${err::class.java.simpleName}",
          )
        }
      container.chatRelayRepository.startSyncForUser(uid, container.applicationScope)
      DiagnosticLog.log(DiagnosticLog.TAG_KEEP_ALIVE, "sync_ensured")
    }
    return START_STICKY
  }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onDestroy() {
    if (isForegroundStarted) {
      runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
      isForegroundStarted = false
    }
    DiagnosticLog.log(DiagnosticLog.TAG_KEEP_ALIVE, "destroyed")
    super.onDestroy()
  }

  private fun resolveActiveUid(container: com.amka.ubayusuf.AppContainer): String? {
    val testUid = testUidProvider?.invoke()
    if (!testUid.isNullOrBlank()) return testUid
    return container.currentApprovedUid?.takeIf { it.isNotBlank() }
      ?: container.firebaseSparkProvider.auth?.currentUser?.uid?.takeIf { it.isNotBlank() }
  }

  private fun startForegroundCompat(): Boolean {
    val notification = buildNotification()
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        startForeground(
          NOTIFICATION_ID_CONNECTION,
          notification,
          ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
        )
      } else {
        startForeground(NOTIFICATION_ID_CONNECTION, notification)
      }
      isForegroundStarted = true
      true
    } catch (e: Exception) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        e is ForegroundServiceStartNotAllowedException
      ) {
        Log.w(TAG, "Keep-alive startForeground blocked by OS: ${e.message}")
      } else if (e is SecurityException) {
        Log.w(TAG, "Keep-alive startForeground SecurityException: ${e.message}")
      } else {
        Log.w(TAG, "Keep-alive startForeground failed: ${e.message}", e)
      }
      false
    }
  }

  private fun buildNotification(): Notification {
    ensureChannel(this)
    val openIntent =
      Intent(this, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
      }
    val openPendingIntent =
      PendingIntent.getActivity(
        this,
        NOTIFICATION_ID_CONNECTION,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val stopIntent =
      Intent(this, ConnectionKeepAliveService::class.java).apply {
        action = ACTION_STOP
      }
    val stopPendingIntent =
      PendingIntent.getService(
        this,
        NOTIFICATION_ID_CONNECTION + 1,
        stopIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    return NotificationCompat.Builder(this, CHANNEL_ID_CONNECTION)
      .setSmallIcon(R.drawable.ic_stat_message)
      .setContentTitle(getString(R.string.keep_alive_notif_title))
      .setContentText(getString(R.string.keep_alive_notif_body))
      .setPriority(NotificationCompat.PRIORITY_LOW)
      .setCategory(NotificationCompat.CATEGORY_SERVICE)
      .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
      .setOngoing(true)
      .setSilent(true)
      .setContentIntent(openPendingIntent)
      .addAction(0, getString(R.string.keep_alive_action_stop), stopPendingIntent)
      .build()
  }

  private fun stopForegroundAndSelf() {
    if (isForegroundStarted) {
      runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
      isForegroundStarted = false
    }
    stopSelf()
  }

  companion object {
    private const val TAG = "AmKaKeepAlive"
    const val CHANNEL_ID_CONNECTION = "amka_connection"
    const val NOTIFICATION_ID_CONNECTION = 4102
    const val ACTION_START = "com.amka.ubayusuf.action.KEEP_ALIVE_START"
    const val ACTION_STOP = "com.amka.ubayusuf.action.KEEP_ALIVE_STOP"

    internal var testUidProvider: (() -> String?)? = null

    fun ensureChannel(context: Context) {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
      val manager = context.getSystemService(NotificationManager::class.java) ?: return
      val channel =
        NotificationChannel(
          CHANNEL_ID_CONNECTION,
          context.getString(R.string.notif_channel_connection_name),
          NotificationManager.IMPORTANCE_LOW,
        ).apply {
          description = context.getString(R.string.notif_channel_connection_desc)
          setShowBadge(false)
          setSound(null, null)
          enableVibration(false)
        }
      manager.createNotificationChannel(channel)
    }

    fun startSafely(context: Context): Boolean {
      val intent =
        Intent(context, ConnectionKeepAliveService::class.java).apply {
          action = ACTION_START
        }
      return try {
        ContextCompat.startForegroundService(context, intent)
        DiagnosticLog.log(DiagnosticLog.TAG_KEEP_ALIVE, "start_requested")
        true
      } catch (e: Exception) {
        val label =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            e is ForegroundServiceStartNotAllowedException
          ) {
            "start_blocked_fgs"
          } else if (e is SecurityException) {
            "start_blocked_security"
          } else {
            "start_failed:${e::class.java.simpleName}"
          }
        Log.w(TAG, "Failed to start ConnectionKeepAliveService ($label): ${e.message}")
        DiagnosticLog.log(DiagnosticLog.TAG_KEEP_ALIVE, label)
        false
      }
    }

    fun stopSafely(context: Context) {
      val intent = Intent(context, ConnectionKeepAliveService::class.java)
      runCatching {
        context.stopService(intent)
        DiagnosticLog.log(DiagnosticLog.TAG_KEEP_ALIVE, "stop_requested")
      }.onFailure { err ->
        Log.w(TAG, "Failed to stop ConnectionKeepAliveService: ${err.message}")
      }
    }
  }
}
