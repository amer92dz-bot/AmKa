package com.amka.ubayusuf.data.auth

import android.content.Context
import android.util.Log
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.CredentialAuthHelper
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.firebase.OperationType
import com.amka.ubayusuf.core.firebase.handleFirestoreError
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.PendingDeletionEntity
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Coordinates Stage A crash-safe resumable account deletion under zero-cost Firebase Spark rules,
 * operating strictly on the user's isolated SQLCipher database and Keystore alias.
 */
class AccountDeletionCoordinator(
  private val appContext: Context,
  private val sparkProvider: FirebaseSparkProvider,
  private val prefsRepo: UserPreferencesRepository,
  private val databaseProvider: AmKaDatabaseProvider,
  private val credentialAuthHelper: CredentialAuthHelper,
) {

  suspend fun deleteCurrentAccount(knownPeerUids: List<String>): AmKaResult<Unit> {
    val auth = sparkProvider.auth
      ?: return AmKaResult.Error("Firebase backend is not configured.")
    val db = sparkProvider.firestore
      ?: return AmKaResult.Error("Firestore backend is not configured.")
    val user = auth.currentUser
      ?: return AmKaResult.Error("No active user session.")
    val uid = user.uid

    // Owner-admin cannot self-delete via client rules (!isAdmin()).
    val isAdmin =
      runCatching { db.collection("admins").document(uid).get().await().exists() }.getOrDefault(false)
    if (isAdmin) {
      return AmKaResult.Error("Owner administrator account cannot be deleted from the client app.")
    }

    return try {
      val dbInstance = databaseProvider.getDatabaseForUser(uid)
      val cachedPeerUids = runCatching { dbInstance.memberDao().getAllMembersOnce().map { it.uid } }.getOrDefault(emptyList())
      val contactPeerUids = runCatching { prefsRepo.getLocalContacts(uid).map { it.uid } }.getOrDefault(emptyList())
      val allPeerUids = (knownPeerUids + cachedPeerUids + contactPeerUids).filter { it.isNotBlank() && it != uid }.distinct()

      prefsRepo.setPendingDeletionUid(uid)
      dbInstance
        .pendingDeletionDao()
        .upsert(
          PendingDeletionEntity(
            uid = uid,
            phase = PHASE_TOMBSTONE,
            knownPeerUidsCsv = allPeerUids.joinToString(","),
            startedAtMs = System.currentTimeMillis(),
          )
        )

      val secSnap = db.collection("securityState").document(uid).get().await()
      val userSnap = db.collection("users").document(uid).get().await()
      val existingUsername = userSnap.getString("username")?.trim()?.takeIf { it.isNotBlank() }
      val alreadyTombstoned = secSnap.getBoolean("accountDeleted") == true
      if (!alreadyTombstoned) {
        val currentSeq = secSnap.getLong("bindingSeq") ?: 1L
        val currentKeyVersion = secSnap.getLong("keyVersion") ?: 1L
        val currentDeviceId = secSnap.getString("activeDeviceId") ?: "unknown"

        val tombstoneBatch = db.batch()
        tombstoneBatch.update(
          db.collection("securityState").document(uid),
          mapOf(
            "uid" to uid,
            "bindingSeq" to currentSeq + 1L,
            "keyVersion" to currentKeyVersion + 1L,
            "activeDeviceId" to "REVOKED",
            "previousDeviceId" to currentDeviceId,
            "accountDeleted" to true,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        tombstoneBatch.update(
          db.collection("users").document(uid),
          mapOf(
            "firstName" to "[Deleted]",
            "lastName" to "[Deleted]",
            "username" to null,
            "photoUrl" to null,
            "status" to "deleted",
            "hideOnlineStatus" to true,
            "hideLastSeen" to true,
            "deletedAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
        if (existingUsername != null) {
          tombstoneBatch.delete(db.collection("usernames").document(existingUsername))
        }
        tombstoneBatch.delete(db.collection("users").document(uid).collection("private").document("info"))
        tombstoneBatch.delete(db.collection("users").document(uid).collection("private").document("deviceBinding"))
        tombstoneBatch.delete(db.collection("keyBundles").document(uid))
        tombstoneBatch.commit().await()
      }

      dbInstance
        .pendingDeletionDao()
        .upsert(
          PendingDeletionEntity(
            uid = uid,
            phase = PHASE_SCRUB,
            knownPeerUidsCsv = allPeerUids.joinToString(","),
            startedAtMs = System.currentTimeMillis(),
          )
        )

      scrubRemainingRemoteData(db, uid, allPeerUids)
      finalizeAuthAndLocalWipe(uid)
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      val msg = handleFirestoreError(e, OperationType.DELETE, "users/$uid", uid)
      runCatching {
        databaseProvider
          .getDatabaseForUser(uid)
          .pendingDeletionDao()
          .upsert(
            PendingDeletionEntity(
              uid = uid,
              phase = PHASE_TOMBSTONE,
              knownPeerUidsCsv = knownPeerUids.joinToString(","),
              startedAtMs = System.currentTimeMillis(),
              lastError = msg,
            )
          )
      }
      AmKaResult.Error(msg, e)
    }
  }

  suspend fun resumePendingDeletionIfNeeded(pendingUid: String) {
    val auth = sparkProvider.auth ?: return
    val db = sparkProvider.firestore ?: return
    val currentUser = auth.currentUser
    if (currentUser == null || currentUser.uid != pendingUid) {
      if (currentUser == null) {
        withContext(NonCancellable) {
          databaseProvider.closeAndWipe(pendingUid)
          prefsRepo.setPendingDeletionUid(null)
        }
      }
      return
    }

    runCatching {
        val secSnap = db.collection("securityState").document(pendingUid).get().await()
        if (secSnap.getBoolean("accountDeleted") == true) {
          val dbInstance = databaseProvider.getDatabaseForUser(pendingUid)
          val savedPeers =
            dbInstance
              .pendingDeletionDao()
              .getByUid(pendingUid)
              ?.knownPeerUidsCsv
              ?.split(",")
              ?.filter { it.isNotBlank() }
              .orEmpty()
          scrubRemainingRemoteData(db, pendingUid, savedPeers)
          finalizeAuthAndLocalWipe(pendingUid)
        }
      }
      .onFailure { Log.w("AmKaDeletion", "Resumable deletion paused: ${it.message}") }
  }

  private suspend fun scrubRemainingRemoteData(
    db: FirebaseFirestore,
    uid: String,
    knownPeerUids: List<String>,
  ) {
    val inboxDocs = runCatching {
      db.collection("relay").document(uid).collection("inbox").get().await().documents
    }.getOrDefault(emptyList())
    for (msgDoc in inboxDocs) {
      for (chunkIdx in 0 until com.amka.ubayusuf.core.crypto.AttachmentCodec.MAX_CHUNKS_PER_MESSAGE) {
        runCatching { msgDoc.reference.collection("chunks").document(chunkIdx.toString()).delete().await() }
      }
      runCatching { msgDoc.reference.delete().await() }
    }

    for (peerUid in knownPeerUids.distinct()) {
      val outbound = runCatching {
        db.collection("relay")
          .document(peerUid)
          .collection("inbox")
          .whereEqualTo("senderUid", uid)
          .get()
          .await()
          .documents
      }.getOrDefault(emptyList())
      for (msgDoc in outbound) {
        for (chunkIdx in 0 until com.amka.ubayusuf.core.crypto.AttachmentCodec.MAX_CHUNKS_PER_MESSAGE) {
          runCatching { msgDoc.reference.collection("chunks").document(chunkIdx.toString()).delete().await() }
        }
        runCatching { msgDoc.reference.delete().await() }
      }
    }

    deleteCollectionDocs(db.collection("keyBundles").document(uid).collection("oneTimePreKeys"))
    deleteCollectionDocs(db.collection("keyBundles").document(uid).collection("preKeyLeases"))
    deleteCollectionDocs(db.collection("users").document(uid).collection("securityAlerts"))
    deleteCollectionDocs(db.collection("users").document(uid).collection("blocked"))
    deleteCollectionDocs(db.collection("deliveryAcks").document(uid).collection("acks"))
    runCatching { db.collection("presenceOnline").document(uid).delete().await() }
    runCatching { db.collection("presenceLastSeen").document(uid).delete().await() }
  }

  private suspend fun deleteCollectionDocs(
    colRef: com.google.firebase.firestore.CollectionReference,
  ) {
    val docs = runCatching { colRef.get().await().documents }.getOrDefault(emptyList())
    if (docs.isEmpty()) return
    docs.chunked(200).forEach { chunk ->
      val batch = colRef.firestore.batch()
      chunk.forEach { batch.delete(it.reference) }
      runCatching { batch.commit().await() }
    }
  }

  private suspend fun finalizeAuthAndLocalWipe(uid: String) {
    withContext(NonCancellable) {
      val currentUser = sparkProvider.auth?.currentUser
      if (currentUser != null && currentUser.uid == uid) {
        runCatching { currentUser.delete().await() }
          .onFailure { Log.w("AmKaDeletion", "FirebaseAuth.delete deferred/requires re-auth: ${it.message}") }
        runCatching { sparkProvider.auth?.signOut() }
      }
      credentialAuthHelper.clearCredentialState(appContext)
      com.amka.ubayusuf.data.messaging.LocalAttachmentStorage(appContext).wipeUserMedia(uid)
      prefsRepo.clearLocalContacts(uid)
      databaseProvider.closeAndWipe(uid)
      prefsRepo.setPendingDeletionUid(null)
    }
  }

  companion object {
    private const val PHASE_TOMBSTONE = "TOMBSTONE"
    private const val PHASE_SCRUB = "SCRUB"
  }
}
