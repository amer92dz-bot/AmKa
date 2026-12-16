package com.amka.ubayusuf.notifications

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.amka.ubayusuf.core.preferences.vaultScopeForUid
import java.util.concurrent.TimeUnit

object InboundNotificationScheduler {
  const val POLL_INTERVAL_MINUTES = 15L
  const val BACKOFF_MINUTES = 1L

  fun uniqueWorkNameForUid(uid: String): String =
    "inbound_relay_poll_${vaultScopeForUid(uid)}"

  fun scheduleForApprovedUser(context: Context, uid: String) {
    if (uid.isBlank()) return
    val appContext = context.applicationContext
    InboundNotificationHelper.ensureMessageNotificationChannel(appContext)
    val constraints =
      Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    val request =
      PeriodicWorkRequestBuilder<InboundNotificationWorker>(POLL_INTERVAL_MINUTES, TimeUnit.MINUTES)
        .setConstraints(constraints)
        .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, BACKOFF_MINUTES, TimeUnit.MINUTES)
        .addTag(InboundNotificationHelper.WORK_TAG_INBOUND)
        .setInputData(workDataOf(InboundNotificationHelper.KEY_EXPECTED_UID to uid))
        .build()

    WorkManager.getInstance(appContext).enqueueUniquePeriodicWork(
      uniqueWorkNameForUid(uid),
      ExistingPeriodicWorkPolicy.KEEP,
      request,
    )
  }

  fun cancelAll(context: Context) {
    val appContext = context.applicationContext
    WorkManager.getInstance(appContext).cancelAllWorkByTag(InboundNotificationHelper.WORK_TAG_INBOUND)
    InboundNotificationHelper.clearInboundNotifications(appContext)
  }
}
