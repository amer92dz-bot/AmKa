package com.amka.ubayusuf.notifications

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.amka.ubayusuf.core.preferences.vaultScopeForUid
import java.util.concurrent.TimeUnit

object InboundNotificationScheduler {
  private const val TAG = "AmKaNotifScheduler"
  const val POLL_INTERVAL_MINUTES = 15L
  const val BACKOFF_MINUTES = 1L

  fun uniqueWorkNameForUid(uid: String): String =
    "inbound_relay_poll_${vaultScopeForUid(uid)}"

  fun uniqueImmediateWorkNameForUid(uid: String): String =
    "inbound_relay_poll_now_${vaultScopeForUid(uid)}"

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

    try {
      WorkManager.getInstance(appContext).enqueueUniquePeriodicWork(
        uniqueWorkNameForUid(uid),
        ExistingPeriodicWorkPolicy.KEEP,
        request,
      )
    } catch (e: Exception) {
      Log.w(TAG, "Failed to schedule periodic inbound poll: ${e.message}")
    }
  }

  fun triggerImmediatePoll(context: Context, uid: String) {
    if (uid.isBlank()) return
    val appContext = context.applicationContext
    InboundNotificationHelper.ensureMessageNotificationChannel(appContext)
    val constraints =
      Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    val request =
      OneTimeWorkRequestBuilder<InboundNotificationWorker>()
        .setConstraints(constraints)
        .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
        .addTag(InboundNotificationHelper.WORK_TAG_INBOUND)
        .setInputData(workDataOf(InboundNotificationHelper.KEY_EXPECTED_UID to uid))
        .build()

    try {
      WorkManager.getInstance(appContext).enqueueUniqueWork(
        uniqueImmediateWorkNameForUid(uid),
        ExistingWorkPolicy.REPLACE,
        request,
      )
    } catch (e: Exception) {
      Log.w(TAG, "Failed to enqueue immediate inbound poll: ${e.message}")
    }
  }

  fun cancelAll(context: Context) {
    val appContext = context.applicationContext
    try {
      WorkManager.getInstance(appContext).cancelAllWorkByTag(InboundNotificationHelper.WORK_TAG_INBOUND)
    } catch (e: Exception) {
      Log.w(TAG, "Failed to cancel inbound notification work: ${e.message}")
    }
    InboundNotificationHelper.clearInboundNotifications(appContext)
  }
}
