package com.amka.ubayusuf.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ListenableWorker
import androidx.work.WorkerParameters
import com.amka.ubayusuf.AmKaApplication
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.firebase.unwrapFirebaseException
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.remote.RelayMessageDoc
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

data class RelayNotificationMeta(
  val messageId: String,
  val sentAtMs: Long = 0L,
  val senderUid: String = "",
)

interface RelayInboxNotificationPort {
  suspend fun fetchReadyMessageMeta(
    uid: String,
    limit: Int = InboundNotificationHelper.MAX_INBOX_QUERY_LIMIT,
  ): List<RelayNotificationMeta>
}

class FirestoreRelayInboxNotificationPort(
  private val sparkProvider: FirebaseSparkProvider,
) : RelayInboxNotificationPort {

  override suspend fun fetchReadyMessageMeta(uid: String, limit: Int): List<RelayNotificationMeta> {
    val db = sparkProvider.firestore ?: return emptyList()
    val snapshot = buildReadyInboxQuery(db, uid, limit).get().await()
    return snapshot.documents.map { doc ->
      RelayNotificationMeta(
        messageId = doc.id,
        sentAtMs = doc.getTimestamp(FIELD_SENT_AT)?.toDate()?.time ?: 0L,
        senderUid = doc.getString(FIELD_SENDER_UID).orEmpty(),
      )
    }
  }

  companion object {
    const val COLLECTION_RELAY = "relay"
    const val SUBCOLLECTION_INBOX = "inbox"
    const val FIELD_STATUS = "status"
    const val FIELD_SENT_AT = "sentAt"
    const val FIELD_SENDER_UID = "senderUid"

    fun buildReadyInboxQuery(db: FirebaseFirestore, uid: String, limit: Int): Query {
      return db.collection(COLLECTION_RELAY)
        .document(uid)
        .collection(SUBCOLLECTION_INBOX)
        .whereEqualTo(FIELD_STATUS, RelayMessageDoc.STATUS_READY)
        .limit(limit.toLong())
    }
  }
}

class InboundRelayNotificationRunner(
  private val context: Context,
  private val isAppForeground: () -> Boolean,
  private val currentUidProvider: () -> String?,
  private val inboxPort: RelayInboxNotificationPort,
  private val prefsRepo: UserPreferencesRepository,
  private val expectedUid: String? = null,
) {
  suspend fun execute(runAttemptCount: Int = 0): ListenableWorker.Result {
    val signedInUid = currentUidProvider()?.takeIf { it.isNotBlank() }
      ?: return ListenableWorker.Result.success()

    if (!expectedUid.isNullOrBlank() && signedInUid != expectedUid) {
      return ListenableWorker.Result.success()
    }

    if (isAppForeground()) {
      return ListenableWorker.Result.success()
    }

    val readyItems =
      try {
        inboxPort.fetchReadyMessageMeta(signedInUid, InboundNotificationHelper.MAX_INBOX_QUERY_LIMIT)
      } catch (ce: CancellationException) {
        throw ce
      } catch (e: Exception) {
        val unwrapped = unwrapFirebaseException(e)
        if (unwrapped is FirebaseFirestoreException &&
          (unwrapped.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
            unwrapped.code == FirebaseFirestoreException.Code.UNAUTHENTICATED)
        ) {
          return ListenableWorker.Result.success()
        }
        return if (runAttemptCount < MAX_TRANSIENT_RETRIES) {
          ListenableWorker.Result.retry()
        } else {
          ListenableWorker.Result.success()
        }
      }

    if (readyItems.isEmpty()) {
      return ListenableWorker.Result.success()
    }

    val previouslyNotified = prefsRepo.getNotifiedRelayIds(signedInUid)
    val unseen = readyItems.filter { it.messageId !in previouslyNotified }
    if (unseen.isEmpty()) {
      return ListenableWorker.Result.success()
    }

    val knownContacts = prefsRepo.getLocalContacts(signedInUid).mapTo(HashSet()) { it.uid }
    val declinedPeers = prefsRepo.getDeclinedPeerUids(signedInUid)
    val filteredUnseen =
      unseen.filter { item ->
        if (item.messageId.startsWith("accept_")) {
          false
        } else {
          val sender = item.senderUid
          sender.isBlank() || sender in knownContacts || sender !in declinedPeers
        }
      }
    if (filteredUnseen.isEmpty()) {
      prefsRepo.recordNotifiedRelayIds(signedInUid, unseen.map { it.messageId })
      return ListenableWorker.Result.success()
    }

    val requestCount =
      filteredUnseen.count { item ->
        item.senderUid.isNotBlank() && item.senderUid !in knownContacts
      }

    val posted =
      InboundNotificationHelper.postGenericInboundNotification(
        context = context,
        unseenCount = filteredUnseen.size,
        requestCount = requestCount,
      )
    if (posted) {
      prefsRepo.recordNotifiedRelayIds(signedInUid, unseen.map { it.messageId })
    }

    return ListenableWorker.Result.success()
  }

  companion object {
    const val MAX_TRANSIENT_RETRIES = 2
  }
}

class InboundNotificationWorker(
  appContext: Context,
  workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

  override suspend fun doWork(): Result {
    val expectedUid = inputData.getString(InboundNotificationHelper.KEY_EXPECTED_UID)
    val overrideRunner = testRunnerProvider?.invoke(applicationContext, expectedUid)
    if (overrideRunner != null) {
      return overrideRunner.execute(runAttemptCount)
    }

    val app = applicationContext as? AmKaApplication ?: return Result.success()
    val container = app.container
    val runner =
      InboundRelayNotificationRunner(
        context = applicationContext,
        isAppForeground = { container.isAppForeground.value },
        currentUidProvider = { container.firebaseSparkProvider.auth?.currentUser?.uid },
        inboxPort = FirestoreRelayInboxNotificationPort(container.firebaseSparkProvider),
        prefsRepo = container.preferencesRepository,
        expectedUid = expectedUid,
      )
    return runner.execute(runAttemptCount)
  }

  companion object {
    internal var testRunnerProvider: ((Context, String?) -> InboundRelayNotificationRunner)? = null
  }
}
