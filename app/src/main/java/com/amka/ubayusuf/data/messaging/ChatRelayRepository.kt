package com.amka.ubayusuf.data.messaging

import android.util.Base64
import android.util.Log
import androidx.room.withTransaction
import com.amka.ubayusuf.core.crypto.AttachmentCodec
import com.amka.ubayusuf.core.crypto.EncryptedWirePayload
import com.amka.ubayusuf.core.crypto.GeneratedPreKey
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.crypto.SignalMessagingEngine
import com.amka.ubayusuf.core.crypto.SqlCipherSignalProtocolStore
import com.amka.ubayusuf.core.crypto.WireAttachmentMetadata
import com.amka.ubayusuf.core.crypto.WireMessageEnvelope
import com.amka.ubayusuf.core.diagnostics.DiagnosticLog
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.firebase.OperationType
import com.amka.ubayusuf.core.firebase.handleFirestoreError
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.local.AmKaDatabase
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.local.PendingInboundEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.remote.DeliveryAckDoc
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import com.amka.ubayusuf.data.remote.OneTimePreKeyDoc
import com.amka.ubayusuf.data.remote.PreKeyLeaseDoc
import com.amka.ubayusuf.data.remote.RelayMessageDoc
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.signal.libsignal.protocol.DuplicateMessageException
import org.signal.libsignal.protocol.IdentityKey
import org.signal.libsignal.protocol.SignalProtocolAddress
import org.signal.libsignal.protocol.UntrustedIdentityException
import org.signal.libsignal.protocol.state.PreKeyRecord

data class SafetyNumberInfo(
  val formattedNumber: String,
  val identityChanged: Boolean,
  val verified: Boolean,
)

data class InboundRelayItem(
  val docId: String,
  val messageId: String,
  val senderUid: String,
  val recipientUid: String,
  val conversationId: String,
  val senderDeviceId: String,
  val signalMsgType: Int,
  val ciphertext: ByteArray,
  val expiresAtEpochMs: Long,
  val chunkCount: Int = 0,
)

data class InboundAckItem(
  val ackId: String,
  val messageId: String,
  val fromUid: String,
  val toUid: String,
  val ackType: String,
)

data class OutboundRelayUpload(
  val messageId: String,
  val senderUid: String,
  val recipientUid: String,
  val conversationId: String,
  val senderDeviceId: String,
  val signalMsgType: Int,
  val ciphertext: ByteArray,
  val chunkCount: Int,
  val status: String,
  val expiresAtEpochMs: Long,
)

/**
 * Abstraction over Firestore Spark relay operations so production Firestore SDK calls and
 * deterministic end-to-end verification tests exercise identical repository logic.
 */
interface ChatRelayRemotePort {
  val isAvailable: Boolean

  suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc?

  suspend fun fetchAndClaimPeerPreKeyMaterial(selfUid: String, peerUid: String): PeerPreKeyMaterial

  suspend fun uploadRelayMessage(payload: OutboundRelayUpload)

  suspend fun uploadChunkedRelayAttachment(
    payload: OutboundRelayUpload,
    chunks: List<ByteArray>,
  )

  suspend fun downloadRelayChunks(
    recipientUid: String,
    docId: String,
    chunkCount: Int,
  ): List<ByteArray>

  suspend fun deleteRelayMessage(
    recipientUid: String,
    docId: String,
    chunkCount: Int = 0,
  )

  suspend fun sendDeliveryAck(
    senderUid: String,
    fromUid: String,
    messageId: String,
    ackType: String,
  )

  suspend fun deleteDeliveryAck(ownerUid: String, ackId: String)

  suspend fun uploadPreKeyBatch(
    selfUid: String,
    keyVersion: Int,
    batch: List<com.amka.ubayusuf.core.crypto.GeneratedPreKey>,
  )

  fun observeReadyRelayInbox(
    uid: String,
    onItems: (List<InboundRelayItem>) -> Unit,
  ): AutoCloseable

  fun observeReadyRelayInbox(
    uid: String,
    onItems: (List<InboundRelayItem>) -> Unit,
    onError: (Throwable) -> Unit,
  ): AutoCloseable = observeReadyRelayInbox(uid, onItems)

  fun observeDeliveryAcks(
    uid: String,
    onAcks: (List<InboundAckItem>) -> Unit,
  ): AutoCloseable

  fun observeDeliveryAcks(
    uid: String,
    onAcks: (List<InboundAckItem>) -> Unit,
    onError: (Throwable) -> Unit,
  ): AutoCloseable = observeDeliveryAcks(uid, onAcks)

  suspend fun setTypingState(
    selfUid: String,
    peerUid: String,
    conversationId: String,
    isTyping: Boolean,
  )

  fun observePeerTyping(
    selfUid: String,
    peerUid: String,
    conversationId: String,
  ): Flow<Boolean>
}

class FirestoreChatRelayRemotePort(
  private val sparkProvider: FirebaseSparkProvider,
) : ChatRelayRemotePort {

  override val isAvailable: Boolean
    get() = sparkProvider.firestore != null

  private fun requireDb(): FirebaseFirestore =
    sparkProvider.firestore ?: throw IllegalStateException("Firebase backend is not configured.")

  private suspend inline fun <T> safeNetworkCallOrNull(crossinline block: suspend () -> T): T? =
    try {
      block()
    } catch (_: TimeoutCancellationException) {
      null
    } catch (ce: CancellationException) {
      throw ce
    } catch (_: Exception) {
      null
    }

  override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? {
    val db = sparkProvider.firestore ?: return null
    return safeNetworkCallOrNull {
      withTimeout(RELAY_NETWORK_TIMEOUT_MS) {
        db.collection("keyBundles").document(peerUid).get().await().toObject(KeyBundleDoc::class.java)
      }
    }
  }

  override suspend fun fetchAndClaimPeerPreKeyMaterial(
    selfUid: String,
    peerUid: String,
  ): PeerPreKeyMaterial {
    val db = requireDb()
    val bundleRef = db.collection("keyBundles").document(peerUid)
    val bundle =
      withTimeout(RELAY_NETWORK_TIMEOUT_MS) {
        bundleRef.get().await().toObject(KeyBundleDoc::class.java)
      } ?: throw PeerKeyBundleUnavailableException()

    var claimedOtkId: Int? = null
    var claimedOtkPubB64: String? = null

    val leaseRef = bundleRef.collection("preKeyLeases").document(selfUid)
    val existingLease =
      safeNetworkCallOrNull {
        withTimeout(RELAY_NETWORK_TIMEOUT_MS) {
          leaseRef.get().await().toObject(PreKeyLeaseDoc::class.java)
        }
      }
    val cooldownElapsed =
      existingLease?.lastClaimedAt?.toDate()?.time?.let { System.currentTimeMillis() - it >= 62_000L } ?: true

    if (cooldownElapsed) {
      // Strictly adheres to firestore.rules limit <= 2 on oneTimePreKeys list queries.
      val availableOtks =
        safeNetworkCallOrNull {
          withTimeout(RELAY_NETWORK_TIMEOUT_MS) {
            bundleRef
              .collection("oneTimePreKeys")
              .whereEqualTo("status", OneTimePreKeyDoc.STATUS_AVAILABLE)
              .whereEqualTo("keyVersion", bundle.keyVersion)
              .limit(2)
              .get()
              .await()
              .documents
          }
        } ?: emptyList()

      val candidateDoc = availableOtks.firstOrNull()
      if (candidateDoc != null) {
        val claimed =
          safeNetworkCallOrNull {
            withTimeout(RELAY_NETWORK_TIMEOUT_MS) {
              db.runTransaction { tx ->
                  val otkSnap = tx.get(candidateDoc.reference)
                  if (otkSnap.getString("status") != OneTimePreKeyDoc.STATUS_AVAILABLE) {
                    return@runTransaction null
                  }
                  val leaseSnap = tx.get(leaseRef)
                  val nextSeq = if (leaseSnap.exists()) (leaseSnap.getLong("claimSeq") ?: 0L) + 1L else 1L
                  val keyId = (otkSnap.getLong("keyId") ?: return@runTransaction null).toInt()
                  val pubB64 = otkSnap.getString("publicKeyB64") ?: return@runTransaction null

                  if (leaseSnap.exists()) {
                    tx.update(
                      leaseRef,
                      mapOf(
                        "senderUid" to selfUid,
                        "activePreKeyId" to keyId,
                        "claimSeq" to nextSeq,
                        "lastClaimedAt" to FieldValue.serverTimestamp(),
                      ),
                    )
                  } else {
                    tx.set(
                      leaseRef,
                      mapOf(
                        "senderUid" to selfUid,
                        "activePreKeyId" to keyId,
                        "claimSeq" to 1L,
                        "lastClaimedAt" to FieldValue.serverTimestamp(),
                      ),
                    )
                  }

                  tx.update(
                    candidateDoc.reference,
                    mapOf(
                      "status" to OneTimePreKeyDoc.STATUS_CLAIMED,
                      "claimedByUid" to selfUid,
                      "claimLeaseSeq" to nextSeq,
                      "claimedAt" to FieldValue.serverTimestamp(),
                    ),
                  )
                  keyId to pubB64
                }
                .await()
            }
          }

        if (claimed != null) {
          claimedOtkId = claimed.first
          claimedOtkPubB64 = claimed.second
        }
      }
    }

    return PeerPreKeyMaterial(
      peerUid = peerUid,
      registrationId = bundle.registrationId,
      deviceId = SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID,
      identityKeyPubB64 = bundle.identityKeyPubB64,
      signedPreKeyId = bundle.signedPreKeyId,
      signedPreKeyPubB64 = bundle.signedPreKeyPubB64,
      signedPreKeySigB64 = bundle.signedPreKeySigB64,
      kyberPreKeyId = bundle.kyberPreKeyId,
      kyberPreKeyPubB64 = bundle.kyberPreKeyPubB64,
      kyberPreKeySigB64 = bundle.kyberPreKeySigB64,
      oneTimePreKeyId = claimedOtkId,
      oneTimePreKeyPubB64 = claimedOtkPubB64,
    )
  }

  override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) {
    val db = requireDb()
    val relayPayload =
      mapOf(
        "messageId" to payload.messageId,
        "senderUid" to payload.senderUid,
        "recipientUid" to payload.recipientUid,
        "conversationId" to payload.conversationId,
        "senderDeviceId" to payload.senderDeviceId,
        "signalMsgType" to payload.signalMsgType,
        "ciphertext" to Blob.fromBytes(payload.ciphertext),
        "chunkCount" to payload.chunkCount,
        "status" to payload.status,
        "sentAt" to FieldValue.serverTimestamp(),
        "expiresAtEpochMs" to payload.expiresAtEpochMs,
      )
    withTimeout(RELAY_NETWORK_TIMEOUT_MS) {
      db.collection("relay")
        .document(payload.recipientUid)
        .collection("inbox")
        .document(payload.messageId)
        .set(relayPayload)
        .await()
    }
  }

  override suspend fun uploadChunkedRelayAttachment(
    payload: OutboundRelayUpload,
    chunks: List<ByteArray>,
  ) {
    require(chunks.size == payload.chunkCount && chunks.size in 1..AttachmentCodec.MAX_CHUNKS_PER_MESSAGE) {
      "Invalid attachment chunk count: ${chunks.size}"
    }
    val db = requireDb()
    val msgRef =
      db.collection("relay")
        .document(payload.recipientUid)
        .collection("inbox")
        .document(payload.messageId)

    // Step 1: Create parent manifest in 'uploading' state before creating child chunks.
    withTimeout(RELAY_NETWORK_TIMEOUT_MS) {
      msgRef
        .set(
          mapOf(
            "messageId" to payload.messageId,
            "senderUid" to payload.senderUid,
            "recipientUid" to payload.recipientUid,
            "conversationId" to payload.conversationId,
            "senderDeviceId" to payload.senderDeviceId,
            "signalMsgType" to payload.signalMsgType,
            "ciphertext" to Blob.fromBytes(payload.ciphertext),
            "chunkCount" to chunks.size,
            "status" to RelayMessageDoc.STATUS_UPLOADING,
            "sentAt" to FieldValue.serverTimestamp(),
            "expiresAtEpochMs" to payload.expiresAtEpochMs,
          )
        )
        .await()
    }

    var uploadedCount = 0
    try {
      // Step 2: Upload chunks 0..(N-1) under 600KB rule limit.
      for ((idx, chunkBytes) in chunks.withIndex()) {
        withTimeout(RELAY_NETWORK_TIMEOUT_MS) {
          msgRef
            .collection("chunks")
            .document(idx.toString())
            .set(
              mapOf(
                "chunkIndex" to idx,
                "senderUid" to payload.senderUid,
                "recipientUid" to payload.recipientUid,
                "data" to Blob.fromBytes(chunkBytes),
                "expiresAtEpochMs" to payload.expiresAtEpochMs,
              )
            )
            .await()
        }
        uploadedCount = idx + 1
      }

      // Step 3: Publish manifest ('uploading' -> 'ready') once all chunks exist.
      withTimeout(RELAY_NETWORK_TIMEOUT_MS) {
        msgRef
          .update(
            mapOf(
              "status" to RelayMessageDoc.STATUS_READY,
              "sentAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
    } catch (e: Exception) {
      withContext(NonCancellable) {
        runCatching {
          withTimeout(RELAY_CLEANUP_TIMEOUT_MS) {
            // Delete uploaded chunks in small batches first so sender rules stay well below the 20-lookup batch cap.
            val chunkIndices = (0 until uploadedCount).toList()
            chunkIndices.chunked(8).forEach { group ->
              val chunkBatch = db.batch()
              group.forEach { idx ->
                chunkBatch.delete(msgRef.collection("chunks").document(idx.toString()))
              }
              chunkBatch.commit().await()
            }
            msgRef.delete().await()
          }
        }
      }
      throw e
    }
  }

  override suspend fun downloadRelayChunks(
    recipientUid: String,
    docId: String,
    chunkCount: Int,
  ): List<ByteArray> {
    val db = requireDb()
    val chunksCol =
      db.collection("relay").document(recipientUid).collection("inbox").document(docId).collection("chunks")
    val out = ArrayList<ByteArray>(chunkCount)
    for (idx in 0 until chunkCount) {
      val snap =
        withTimeout(RELAY_NETWORK_TIMEOUT_MS) {
          chunksCol.document(idx.toString()).get().await()
        }
      val blob = snap.getBlob("data") ?: throw IllegalStateException("Missing attachment chunk #$idx")
      out.add(blob.toBytes())
    }
    return out
  }

  override suspend fun deleteRelayMessage(
    recipientUid: String,
    docId: String,
    chunkCount: Int,
  ) {
    val db = sparkProvider.firestore ?: return
    val msgRef = db.collection("relay").document(recipientUid).collection("inbox").document(docId)
    if (chunkCount <= 0) {
      withTimeout(RELAY_CLEANUP_TIMEOUT_MS) { msgRef.delete().await() }
      return
    }
    val batch = db.batch()
    for (idx in 0 until chunkCount.coerceAtMost(AttachmentCodec.MAX_CHUNKS_PER_MESSAGE)) {
      batch.delete(msgRef.collection("chunks").document(idx.toString()))
    }
    batch.delete(msgRef)
    withTimeout(RELAY_CLEANUP_TIMEOUT_MS) { batch.commit().await() }
  }

  override suspend fun sendDeliveryAck(
    senderUid: String,
    fromUid: String,
    messageId: String,
    ackType: String,
  ) {
    val db = sparkProvider.firestore ?: return
    val ackId = "${messageId}_${fromUid}_${ackType}"
    withTimeout(RELAY_CLEANUP_TIMEOUT_MS) {
      db.collection("deliveryAcks")
        .document(senderUid)
        .collection("acks")
        .document(ackId)
        .set(
          mapOf(
            "messageId" to messageId,
            "fromUid" to fromUid,
            "toUid" to senderUid,
            "ackType" to ackType,
            "createdAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
    }
  }

  override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) {
    val db = sparkProvider.firestore ?: return
    withTimeout(RELAY_CLEANUP_TIMEOUT_MS) {
      db.collection("deliveryAcks").document(ownerUid).collection("acks").document(ackId).delete().await()
    }
  }

  override suspend fun uploadPreKeyBatch(
    selfUid: String,
    keyVersion: Int,
    batch: List<com.amka.ubayusuf.core.crypto.GeneratedPreKey>,
  ) {
    if (batch.isEmpty()) return
    val db = requireDb()
    val fsBatch = db.batch()
    val otksCol = db.collection("keyBundles").document(selfUid).collection("oneTimePreKeys")
    batch.forEach { otk ->
      fsBatch.set(
        otksCol.document(otk.keyId.toString()),
        mapOf(
          "keyId" to otk.keyId,
          "keyVersion" to otk.keyVersion,
          "publicKeyB64" to otk.publicKeyB64,
          "status" to OneTimePreKeyDoc.STATUS_AVAILABLE,
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
    }
    withTimeout(RELAY_NETWORK_TIMEOUT_MS) { fsBatch.commit().await() }
  }

  override fun observeReadyRelayInbox(
    uid: String,
    onItems: (List<InboundRelayItem>) -> Unit,
  ): AutoCloseable = observeReadyRelayInbox(uid, onItems) {}

  override fun observeReadyRelayInbox(
    uid: String,
    onItems: (List<InboundRelayItem>) -> Unit,
    onError: (Throwable) -> Unit,
  ): AutoCloseable {
    val db = sparkProvider.firestore ?: return AutoCloseable {}
    val reg: ListenerRegistration =
      db.collection("relay")
        .document(uid)
        .collection("inbox")
        .whereEqualTo("status", RelayMessageDoc.STATUS_READY)
        .addSnapshotListener { snap, error ->
          if (error != null) {
            handleFirestoreError(error, OperationType.LIST, "relay/$uid/inbox", uid)
            onError(error)
            return@addSnapshotListener
          }
          if (snap == null) {
            onError(IllegalStateException("Relay inbox snapshot was null."))
            return@addSnapshotListener
          }
          val items =
            snap.documents.mapNotNull { docSnap ->
              val relayDoc = docSnap.toObject(RelayMessageDoc::class.java) ?: return@mapNotNull null
              val blob = relayDoc.ciphertext ?: return@mapNotNull null
              InboundRelayItem(
                docId = docSnap.id,
                messageId = relayDoc.messageId.ifBlank { docSnap.id },
                senderUid = relayDoc.senderUid,
                recipientUid = relayDoc.recipientUid,
                conversationId = relayDoc.conversationId,
                senderDeviceId = relayDoc.senderDeviceId,
                signalMsgType = relayDoc.signalMsgType,
                ciphertext = blob.toBytes(),
                expiresAtEpochMs = relayDoc.expiresAtEpochMs,
                chunkCount = relayDoc.chunkCount,
              )
            }
          onItems(items)
        }
    return AutoCloseable { reg.remove() }
  }

  override fun observeDeliveryAcks(
    uid: String,
    onAcks: (List<InboundAckItem>) -> Unit,
  ): AutoCloseable = observeDeliveryAcks(uid, onAcks) {}

  override fun observeDeliveryAcks(
    uid: String,
    onAcks: (List<InboundAckItem>) -> Unit,
    onError: (Throwable) -> Unit,
  ): AutoCloseable {
    val db = sparkProvider.firestore ?: return AutoCloseable {}
    val reg: ListenerRegistration =
      db.collection("deliveryAcks")
        .document(uid)
        .collection("acks")
        .addSnapshotListener { snap, error ->
          if (error != null) {
            handleFirestoreError(error, OperationType.LIST, "deliveryAcks/$uid/acks", uid)
            onError(error)
            return@addSnapshotListener
          }
          if (snap == null) {
            onError(IllegalStateException("Delivery acks snapshot was null."))
            return@addSnapshotListener
          }
          val items =
            snap.documents.mapNotNull { ackSnap ->
              val ack = ackSnap.toObject(DeliveryAckDoc::class.java) ?: return@mapNotNull null
              InboundAckItem(
                ackId = ackSnap.id,
                messageId = ack.messageId,
                fromUid = ack.fromUid,
                toUid = ack.toUid,
                ackType = ack.ackType,
              )
            }
          onAcks(items)
        }
    return AutoCloseable { reg.remove() }
  }

  override suspend fun setTypingState(
    selfUid: String,
    peerUid: String,
    conversationId: String,
    isTyping: Boolean,
  ) {
    val db = sparkProvider.firestore ?: return
    withContext(NonCancellable) {
      runCatching {
        withTimeout(RELAY_CLEANUP_TIMEOUT_MS) {
          db.collection("typing")
            .document(conversationId)
            .collection("states")
            .document(selfUid)
            .set(
              mapOf(
                "senderUid" to selfUid,
                "recipientUid" to peerUid,
                "isTyping" to isTyping,
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        }
      }.onFailure { e ->
        handleFirestoreError(e, OperationType.WRITE, "typing/$conversationId/states/$selfUid", selfUid)
      }
    }
  }

  override fun observePeerTyping(
    selfUid: String,
    peerUid: String,
    conversationId: String,
  ): Flow<Boolean> {
    val db = sparkProvider.firestore ?: return flowOf(false)
    return flow {
      while (currentCoroutineContext().isActive) {
        var shouldRetryAfterPermissionDenied = false
        emitAll(
          callbackFlow {
            val docRef =
              db.collection("typing")
                .document(conversationId)
                .collection("states")
                .document(peerUid)
            val listener =
              docRef.addSnapshotListener { snap, error ->
                if (error != null) {
                  trySend(false)
                  if (error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    // firestore.rules requires resource != null on get; if the peer has never
                    // typed in this conversation yet, re-attach after a short backoff.
                    shouldRetryAfterPermissionDenied = true
                    close()
                  }
                  return@addSnapshotListener
                }
                if (snap == null || !snap.exists()) {
                  trySend(false)
                  return@addSnapshotListener
                }
                val isTyping = snap.getBoolean("isTyping") == true
                val updatedAtMs =
                  snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?.toDate()
                    ?.time
                val isFresh =
                  updatedAtMs == null || (System.currentTimeMillis() - updatedAtMs) <= TYPING_STALE_MS
                trySend(isTyping && isFresh)
              }
            awaitClose { listener.remove() }
          }
        )
        if (!shouldRetryAfterPermissionDenied) break
        delay(TYPING_FIRST_DOC_RETRY_MS)
      }
    }
  }

  companion object {
    private const val TYPING_STALE_MS = 12_000L
    private const val TYPING_FIRST_DOC_RETRY_MS = 2_500L
    internal const val RELAY_NETWORK_TIMEOUT_MS = 15_000L
    internal const val RELAY_CLEANUP_TIMEOUT_MS = 10_000L
  }
}

class MissingLocalSignalIdentityException :
  IllegalStateException("MISSING_LOCAL_SIGNAL_IDENTITY")

class PeerKeyBundleUnavailableException :
  IllegalStateException("Peer encryption key bundle is unavailable.")

enum class SyncHealthStatus {
  IDLE,
  SYNCING,
  DEGRADED,
}

data class RelaySyncState(
  val status: SyncHealthStatus = SyncHealthStatus.IDLE,
  val lastError: Throwable? = null,
)

/**
 * Coordinates end-to-end encrypted messaging over Firebase Spark temporary relay + atomic
 * OTK lease transactions, keeping all plaintext and Signal ratchet state strictly inside
 * the local per-user SQLCipher database.
 */
class ChatRelayRepository(
  sparkProvider: FirebaseSparkProvider,
  private val databaseProvider: AmKaDatabaseProvider,
  private val signalIdentityManager: SignalIdentityManager,
  private val signalEngine: SignalMessagingEngine = SignalMessagingEngine(),
  private val remotePort: ChatRelayRemotePort = FirestoreChatRelayRemotePort(sparkProvider),
  private val attachmentStorage: LocalAttachmentStorage? = null,
  private val prefsRepo: UserPreferencesRepository? = null,
  private val onBackgroundInboundMessage: (
    (selfUid: String, peerUid: String, peerName: String, messageId: String, isMessageRequest: Boolean) -> Unit
  )? = null,
  private val onRelayItemsArrived: ((selfUid: String, items: List<InboundRelayItem>) -> Unit)? = null,
) {
  private val cryptoMutex = Mutex()
  private val listenerRegsLock = Any()
  private val storesByUid = ConcurrentHashMap<String, SqlCipherSignalProtocolStore>()
  private val inFlightInboundIds = ConcurrentHashMap.newKeySet<String>()
  private val inFlightOutboundIds = ConcurrentHashMap.newKeySet<String>()
  private val inFlightMediaWriteIds = ConcurrentHashMap.newKeySet<String>()
  private val _missingLocalIdentityUid = MutableStateFlow<String?>(null)
  val missingLocalIdentityUid: StateFlow<String?> = _missingLocalIdentityUid.asStateFlow()
  private val _syncState = MutableStateFlow(RelaySyncState())
  val syncState: StateFlow<RelaySyncState> = _syncState.asStateFlow()
  private var syncUid: String? = null
  private var syncScopeJob: Job? = null
  private var relayLoopJob: Job? = null
  private var ackLoopJob: Job? = null
  private var relayReg: AutoCloseable? = null
  private var ackReg: AutoCloseable? = null
  @Volatile private var relayListenerHealthy = false
  @Volatile private var ackListenerHealthy = false

  fun clearMissingLocalIdentitySignal() {
    _missingLocalIdentityUid.value = null
  }

  fun observeConversations(uid: String?): Flow<List<ConversationEntity>> {
    if (uid.isNullOrBlank()) return flowOf(emptyList())
    return flow {
      val db = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return@flow
      emitAll(db.conversationDao().observeConversations())
    }
  }

  fun observeConversation(uid: String?, conversationId: String?): Flow<ConversationEntity?> {
    if (uid.isNullOrBlank() || conversationId.isNullOrBlank()) return flowOf(null)
    return flow {
      val db = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return@flow
      emitAll(db.conversationDao().observeConversation(conversationId))
    }
  }

  fun observeMessages(uid: String?, conversationId: String?): Flow<List<MessageEntity>> {
    if (uid.isNullOrBlank() || conversationId.isNullOrBlank()) return flowOf(emptyList())
    return flow {
      val db = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return@flow
      emitAll(db.messageDao().observeMessages(conversationId))
    }
  }

  suspend fun setTypingState(
    selfUid: String,
    peerUid: String,
    conversationId: String,
    isTyping: Boolean,
  ) {
    if (!remotePort.isAvailable) return
    runCatching {
      remotePort.setTypingState(
        selfUid = selfUid,
        peerUid = peerUid,
        conversationId = conversationId,
        isTyping = isTyping,
      )
    }
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  fun observePeerTyping(
    selfUid: String?,
    peerUid: String?,
    conversationId: String?,
  ): Flow<Boolean> {
    if (selfUid.isNullOrBlank() || peerUid.isNullOrBlank() || conversationId.isNullOrBlank() || !remotePort.isAvailable) {
      return flowOf(false)
    }
    return remotePort.observePeerTyping(selfUid, peerUid, conversationId)
      .transformLatest { typing ->
        emit(typing)
        if (typing) {
          delay(TYPING_INDICATOR_AUTO_CLEAR_MS)
          emit(false)
        }
      }
      .distinctUntilChanged()
  }

  private sealed interface InboundDecryptionOutcome {
    data class StagedChat(val pending: PendingInboundEntity) : InboundDecryptionOutcome
    data object ConsumedControlOrDeclined : InboundDecryptionOutcome
    data object IgnoredOrFailed : InboundDecryptionOutcome
  }

  private suspend fun isKnownApprovedContact(selfUid: String, peerUid: String): Boolean {
    val repo = prefsRepo ?: return true
    return repo.getLocalContacts(selfUid).any { it.uid == peerUid }
  }

  private suspend fun isPeerDeclined(
    localDb: AmKaDatabase,
    selfUid: String,
    peerUid: String,
    conversationId: String,
  ): Boolean {
    if (prefsRepo?.getDeclinedPeerUids(selfUid)?.contains(peerUid) == true) return true
    return localDb.conversationDao().getConversation(conversationId)?.requestStatus ==
      ConversationEntity.REQUEST_DECLINED
  }

  suspend fun openConversation(
    selfUid: String,
    peerUid: String,
    peerName: String,
  ): String =
    withContext(Dispatchers.IO) {
      val db = databaseProvider.getDatabaseForUser(selfUid)
      cleanupExpiredMessages(selfUid, includeOrphanSweep = false)
      openConversationInternal(db, selfUid, peerUid, peerName)
    }

  suspend fun prepareAddedContactConversation(
    selfUid: String,
    peerUid: String,
    peerName: String,
  ): Pair<String, Boolean> =
    withContext(Dispatchers.IO) {
      val db = databaseProvider.getDatabaseForUser(selfUid)
      cleanupExpiredMessages(selfUid, includeOrphanSweep = false)
      prefsRepo?.removeDeclinedPeerUid(selfUid, peerUid)
      val conversationId = ConversationEntity.canonicalConversationId(selfUid, peerUid)
      val existing = db.conversationDao().getConversation(conversationId)
      when {
        existing == null -> {
          db.conversationDao().upsert(
            ConversationEntity(
              conversationId = conversationId,
              peerUid = peerUid,
              peerNameSnapshot = peerName,
              requestStatus = ConversationEntity.REQUEST_OUTGOING_PENDING,
            )
          )
          conversationId to false
        }
        existing.requestStatus == ConversationEntity.REQUEST_DECLINED -> {
          db.conversationDao().upsert(
            existing.copy(
              peerNameSnapshot = peerName.ifBlank { existing.peerNameSnapshot },
              requestStatus = ConversationEntity.REQUEST_OUTGOING_PENDING,
            )
          )
          conversationId to false
        }
        existing.requestStatus == ConversationEntity.REQUEST_INCOMING_PENDING -> {
          if (peerName.isNotBlank() && existing.peerNameSnapshot != peerName) {
            db.conversationDao().upsert(existing.copy(peerNameSnapshot = peerName))
          }
          conversationId to true
        }
        else -> {
          if (peerName.isNotBlank() && existing.peerNameSnapshot != peerName) {
            db.conversationDao().upsert(existing.copy(peerNameSnapshot = peerName))
          }
          conversationId to false
        }
      }
    }

  private suspend fun openConversationInternal(
    db: AmKaDatabase,
    selfUid: String,
    peerUid: String,
    peerName: String,
    initialRequestStatus: String = ConversationEntity.REQUEST_NONE,
  ): String {
    val conversationId = ConversationEntity.canonicalConversationId(selfUid, peerUid)
    val existing = db.conversationDao().getConversation(conversationId)
    if (existing == null) {
      db.conversationDao().upsert(
        ConversationEntity(
          conversationId = conversationId,
          peerUid = peerUid,
          peerNameSnapshot = peerName,
          requestStatus = initialRequestStatus,
        )
      )
    } else if (peerName.isNotBlank() && existing.peerNameSnapshot != peerName) {
      db.conversationDao().upsert(existing.copy(peerNameSnapshot = peerName))
    }
    return conversationId
  }

  suspend fun markConversationRead(
    selfUid: String,
    conversationId: String,
  ) =
    withContext(Dispatchers.IO) {
      val db = runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull() ?: return@withContext
      val conv = db.conversationDao().getConversation(conversationId)
      if (conv?.requestStatus == ConversationEntity.REQUEST_INCOMING_PENDING ||
        conv?.requestStatus == ConversationEntity.REQUEST_DECLINED
      ) {
        return@withContext
      }
      val unread = db.messageDao().getUnreadInboundMessages(conversationId, selfUid)
      db.conversationDao().markRead(conversationId)
      db.messageDao().markConversationMessagesRead(conversationId)

      if (!remotePort.isAvailable) return@withContext
      unread.forEach { msg ->
        emitDeliveryAck(
          senderUid = msg.senderUid,
          fromUid = selfUid,
          messageId = msg.messageId,
          ackType = DeliveryAckDoc.ACK_READ,
        )
      }
    }

  suspend fun acceptMessageRequest(
    selfUid: String,
    selfDeviceId: String,
    peerUid: String,
    peerName: String,
  ): AmKaResult<Unit> =
    withContext(Dispatchers.IO) {
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
          ?: run {
            _missingLocalIdentityUid.value = selfUid
            return@withContext AmKaResult.Error("", MissingLocalSignalIdentityException())
          }
      prefsRepo?.removeDeclinedPeerUid(selfUid, peerUid)
      val conversationId = ConversationEntity.canonicalConversationId(selfUid, peerUid)
      var unreadInbound: List<MessageEntity> = emptyList()

      localDb.withTransaction {
        val existing = localDb.conversationDao().getConversation(conversationId)
        unreadInbound = localDb.messageDao().getUnreadInboundMessages(conversationId, selfUid)
        if (existing != null) {
          localDb.conversationDao().upsert(
            existing.copy(
              peerNameSnapshot = peerName.ifBlank { existing.peerNameSnapshot },
              requestStatus = ConversationEntity.REQUEST_NONE,
              unreadCount = 0,
            )
          )
        } else {
          localDb.conversationDao().upsert(
            ConversationEntity(
              conversationId = conversationId,
              peerUid = peerUid,
              peerNameSnapshot = peerName,
              requestStatus = ConversationEntity.REQUEST_NONE,
            )
          )
        }
        localDb.messageDao().markConversationMessagesRead(conversationId)
      }

      if (remotePort.isAvailable) {
        unreadInbound.forEach { msg ->
          emitDeliveryAck(
            senderUid = msg.senderUid,
            fromUid = selfUid,
            messageId = msg.messageId,
            ackType = DeliveryAckDoc.ACK_READ,
          )
        }
        runCatching {
          sendContactAcceptSignal(
            selfUid = selfUid,
            selfDeviceId = selfDeviceId,
            peerUid = peerUid,
            conversationId = conversationId,
          )
        }
      }
      AmKaResult.Success(Unit)
    }

  suspend fun declineMessageRequest(
    selfUid: String,
    peerUid: String,
  ) =
    withContext(Dispatchers.IO) {
      prefsRepo?.removeLocalContact(selfUid, peerUid)
      prefsRepo?.addDeclinedPeerUid(selfUid, peerUid)
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull() ?: return@withContext
      val conversationId = ConversationEntity.canonicalConversationId(selfUid, peerUid)
      var mediaPaths: List<String> = emptyList()
      localDb.withTransaction {
        mediaPaths = localDb.messageDao().getMediaPathsForConversation(conversationId)
        localDb.messageDao().deleteByConversationId(conversationId)
        localDb.pendingInboundDao().deleteForPeer(selfUid, peerUid)
        localDb.conversationDao().deleteById(conversationId)
      }
      if (attachmentStorage != null && mediaPaths.isNotEmpty()) {
        for (path in mediaPaths.distinct()) {
          val stillReferenced = localDb.messageDao().countMessagesReferencingMedia(path) > 0
          if (!stillReferenced) {
            attachmentStorage.deleteUserAttachmentFile(selfUid, path)
          }
        }
      }
    }

  private suspend fun sendContactAcceptSignal(
    selfUid: String,
    selfDeviceId: String,
    peerUid: String,
    conversationId: String,
  ) {
    val nowMs = System.currentTimeMillis()
    val controlId = "accept_${UUID.randomUUID()}"
    val ttlMs = ConversationEntity.MIN_SPARK_RELAY_MS
    val encrypted =
      encryptWithSessionEstablishment(selfUid, peerUid) { keyVersion ->
        WireMessageEnvelope(
          msgId = controlId,
          senderUid = selfUid,
          text = "",
          sentAtMs = nowMs,
          expiresInMs = ttlMs,
          keyVersion = keyVersion,
          kind = WireMessageEnvelope.KIND_CONTACT_ACCEPT,
        )
      }
    remotePort.uploadRelayMessage(
      OutboundRelayUpload(
        messageId = controlId,
        senderUid = selfUid,
        recipientUid = peerUid,
        conversationId = conversationId,
        senderDeviceId = selfDeviceId,
        signalMsgType = encrypted.signalMsgType,
        ciphertext = encrypted.ciphertext,
        chunkCount = 0,
        status = RelayMessageDoc.STATUS_READY,
        expiresAtEpochMs = nowMs + ttlMs,
      )
    )
  }

  suspend fun editMessage(
    selfUid: String,
    selfDeviceId: String,
    messageId: String,
    newText: String,
    nowMs: Long = System.currentTimeMillis(),
  ): AmKaResult<Unit> =
    withContext(Dispatchers.IO) {
      val trimmed = newText.trim()
      if (trimmed.isEmpty()) {
        return@withContext AmKaResult.Error("Message cannot be empty.")
      }
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
          ?: return@withContext AmKaResult.Error("Local vault unavailable.")
      val msg =
        localDb.messageDao().getMessage(messageId)
          ?: return@withContext AmKaResult.Error("Message not found.")
      val conv = localDb.conversationDao().getConversation(msg.conversationId)
      val isIncomingRequest =
        conv?.requestStatus == ConversationEntity.REQUEST_INCOMING_PENDING
      val caps =
        MessageActionPolicy.evaluate(
          message = msg,
          selfUid = selfUid,
          isIncomingRequest = isIncomingRequest,
          nowMs = nowMs,
        )
      if (!caps.canEdit) {
        return@withContext AmKaResult.Error("This message cannot be edited.")
      }

      localDb.withTransaction {
        localDb.messageDao().updateMessageEdited(messageId, trimmed, nowMs)
        recomputeConversationSummaryLocked(localDb, selfUid, msg.conversationId)
      }

      if (!remotePort.isAvailable) {
        return@withContext AmKaResult.Success(Unit)
      }
      try {
        val controlId = "edit_${UUID.randomUUID()}"
        val ttlMs = ConversationEntity.MIN_SPARK_RELAY_MS
        val encrypted =
          encryptWithSessionEstablishment(selfUid, msg.recipientUid) { keyVersion ->
            WireMessageEnvelope(
              msgId = controlId,
              senderUid = selfUid,
              text = trimmed,
              sentAtMs = nowMs,
              expiresInMs = ttlMs,
              keyVersion = keyVersion,
              kind = WireMessageEnvelope.KIND_EDIT_MESSAGE,
              targetMsgId = messageId,
            )
          }
        remotePort.uploadRelayMessage(
          OutboundRelayUpload(
            messageId = controlId,
            senderUid = selfUid,
            recipientUid = msg.recipientUid,
            conversationId = msg.conversationId,
            senderDeviceId = selfDeviceId,
            signalMsgType = encrypted.signalMsgType,
            ciphertext = encrypted.ciphertext,
            chunkCount = 0,
            status = RelayMessageDoc.STATUS_READY,
            expiresAtEpochMs = nowMs + ttlMs,
          )
        )
        AmKaResult.Success(Unit)
      } catch (ce: CancellationException) {
        throw ce
      } catch (e: Exception) {
        Log.w("AmKaRelay", "Failed uploading edit control for message")
        AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "relay/${msg.recipientUid}/inbox", selfUid), e)
      }
    }

  suspend fun deleteMessageForMe(
    selfUid: String,
    messageId: String,
    nowMs: Long = System.currentTimeMillis(),
  ): AmKaResult<Unit> =
    withContext(Dispatchers.IO) {
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
          ?: return@withContext AmKaResult.Error("Local vault unavailable.")
      val msg = localDb.messageDao().getMessage(messageId) ?: return@withContext AmKaResult.Success(Unit)
      if (msg.isDeleted != 0 || msg.expiresAtMs <= nowMs) {
        return@withContext AmKaResult.Error("This message cannot be deleted.")
      }
      val mediaPath = msg.localMediaPath
      localDb.withTransaction {
        localDb.messageDao().deleteById(messageId)
        recomputeConversationSummaryLocked(localDb, selfUid, msg.conversationId)
      }
      deleteUnreferencedMedia(localDb, selfUid, mediaPath)
      AmKaResult.Success(Unit)
    }

  suspend fun deleteMessageForBoth(
    selfUid: String,
    selfDeviceId: String,
    messageId: String,
    nowMs: Long = System.currentTimeMillis(),
  ): AmKaResult<Unit> =
    withContext(Dispatchers.IO) {
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
          ?: return@withContext AmKaResult.Error("Local vault unavailable.")
      val msg =
        localDb.messageDao().getMessage(messageId)
          ?: return@withContext AmKaResult.Error("Message not found.")
      val conv = localDb.conversationDao().getConversation(msg.conversationId)
      val isIncomingRequest =
        conv?.requestStatus == ConversationEntity.REQUEST_INCOMING_PENDING
      val caps =
        MessageActionPolicy.evaluate(
          message = msg,
          selfUid = selfUid,
          isIncomingRequest = isIncomingRequest,
          nowMs = nowMs,
        )
      if (!caps.canDeleteForBoth) {
        return@withContext AmKaResult.Error("This message cannot be deleted for both.")
      }
      val mediaPath = msg.localMediaPath
      localDb.withTransaction {
        localDb.messageDao().markMessageDeleted(messageId)
        recomputeConversationSummaryLocked(localDb, selfUid, msg.conversationId)
      }
      deleteUnreferencedMedia(localDb, selfUid, mediaPath)

      if (!remotePort.isAvailable) {
        return@withContext AmKaResult.Success(Unit)
      }
      try {
        val controlId = "del_${UUID.randomUUID()}"
        val ttlMs = ConversationEntity.MIN_SPARK_RELAY_MS
        val encrypted =
          encryptWithSessionEstablishment(selfUid, msg.recipientUid) { keyVersion ->
            WireMessageEnvelope(
              msgId = controlId,
              senderUid = selfUid,
              text = "",
              sentAtMs = nowMs,
              expiresInMs = ttlMs,
              keyVersion = keyVersion,
              kind = WireMessageEnvelope.KIND_DELETE_MESSAGE,
              targetMsgId = messageId,
              deleteScope = WireMessageEnvelope.DELETE_SCOPE_BOTH,
            )
          }
        remotePort.uploadRelayMessage(
          OutboundRelayUpload(
            messageId = controlId,
            senderUid = selfUid,
            recipientUid = msg.recipientUid,
            conversationId = msg.conversationId,
            senderDeviceId = selfDeviceId,
            signalMsgType = encrypted.signalMsgType,
            ciphertext = encrypted.ciphertext,
            chunkCount = 0,
            status = RelayMessageDoc.STATUS_READY,
            expiresAtEpochMs = nowMs + ttlMs,
          )
        )
        AmKaResult.Success(Unit)
      } catch (ce: CancellationException) {
        throw ce
      } catch (e: Exception) {
        Log.w("AmKaRelay", "Failed uploading delete control for message")
        AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "relay/${msg.recipientUid}/inbox", selfUid), e)
      }
    }

  private suspend fun recomputeConversationSummaryLocked(
    localDb: AmKaDatabase,
    selfUid: String,
    conversationId: String,
  ) {
    val conv = localDb.conversationDao().getConversation(conversationId) ?: return
    val latestRemaining = localDb.messageDao().getLatestMessageForConversation(conversationId)
    if (latestRemaining == null) {
      if (conv.lastMessagePreview.isNotBlank() || conv.lastMessageAtMs != 0L || conv.unreadCount != 0) {
        localDb.conversationDao().updateConversationSummary(
          conversationId = conversationId,
          preview = "",
          lastMessageAtMs = 0L,
          unreadCount = 0,
        )
      }
    } else {
      val refreshedPreview = previewForMessage(latestRemaining)
      val refreshedUnread = localDb.messageDao().countUnreadInbound(conversationId, selfUid)
      if (
        conv.lastMessagePreview != refreshedPreview ||
          conv.lastMessageAtMs != latestRemaining.sentAtMs ||
          conv.unreadCount != refreshedUnread
      ) {
        localDb.conversationDao().updateConversationSummary(
          conversationId = conversationId,
          preview = refreshedPreview,
          lastMessageAtMs = latestRemaining.sentAtMs,
          unreadCount = refreshedUnread,
        )
      }
    }
  }

  private suspend fun deleteUnreferencedMedia(
    localDb: AmKaDatabase,
    selfUid: String,
    mediaPath: String?,
  ) {
    val path = mediaPath?.takeIf { it.isNotBlank() } ?: return
    val storage = attachmentStorage ?: return
    val stillReferenced = localDb.messageDao().countMessagesReferencingMedia(path) > 0
    if (!stillReferenced) {
      storage.deleteUserAttachmentFile(selfUid, path)
    }
  }

  suspend fun updateConversationExpiry(
    selfUid: String,
    conversationId: String,
    expiryMs: Long,
  ) =
    withContext(Dispatchers.IO) {
      val clamped =
        expiryMs.coerceIn(ConversationEntity.MIN_SPARK_RELAY_MS, ConversationEntity.MAX_SPARK_RELAY_MS)
      val db = runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull() ?: return@withContext
      db.conversationDao().updateDefaultExpiry(conversationId, clamped)
    }

  suspend fun getSafetyNumberInfo(
    selfUid: String,
    peerUid: String,
  ): SafetyNumberInfo? =
    withContext(Dispatchers.IO) {
      cryptoMutex.withLock {
        val store = getOrOpenStoreLocked(selfUid) ?: return@withContext null
        val peerRecord = store.getPeerIdentityRecord(peerUid) ?: return@withContext null
        val remoteIdentity =
          runCatching { IdentityKey(Base64.decode(peerRecord.identityKeyB64, Base64.NO_WRAP)) }.getOrNull()
            ?: return@withContext null
        val number =
          signalIdentityManager.computeSafetyNumber(
            localUid = selfUid,
            localIdentityKey = store.identityKeyPair.publicKey,
            remoteUid = peerUid,
            remoteIdentityKey = remoteIdentity,
          )
        SafetyNumberInfo(
          formattedNumber = number,
          identityChanged = peerRecord.identityChanged,
          verified = peerRecord.verified,
        )
      }
    }

  suspend fun verifyOrAcceptPeerIdentity(
    selfUid: String,
    peerUid: String,
    conversationId: String,
    fetchLatestRemoteIfNeeded: Boolean = true,
  ): AmKaResult<Unit> =
    withContext(Dispatchers.IO) {
      // Network fetch runs BEFORE acquiring cryptoMutex so Signal operations never stall behind Firestore.
      val remoteBundleDoc =
        if (fetchLatestRemoteIfNeeded && remotePort.isAvailable) {
          remotePort.fetchPeerKeyBundle(peerUid)
        } else {
          null
        }
      val remoteIdentity =
        remoteBundleDoc?.identityKeyPubB64
          ?.takeIf { it.isNotBlank() }
          ?.let { b64 -> runCatching { IdentityKey(Base64.decode(b64, Base64.NO_WRAP)) }.getOrNull() }

      cryptoMutex.withLock {
        val store =
          getOrOpenStoreLocked(selfUid)
            ?: run {
              _missingLocalIdentityUid.value = selfUid
              return@withContext AmKaResult.Error("", MissingLocalSignalIdentityException())
            }
        val localDb =
          runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
            ?: run {
              _missingLocalIdentityUid.value = selfUid
              return@withContext AmKaResult.Error("", MissingLocalSignalIdentityException())
            }

        if (remoteIdentity != null) {
          store.acceptPeerIdentityKey(
            remoteName = peerUid,
            newIdentityKey = remoteIdentity,
            verified = true,
          )
          localDb.conversationDao().updateIdentityChanged(conversationId, false)
          return@withContext AmKaResult.Success(Unit)
        }

        store.markPeerIdentityVerified(peerUid, verified = true)
        localDb.conversationDao().updateIdentityChanged(conversationId, false)
        AmKaResult.Success(Unit)
      }
    }

  private suspend fun encryptWithSessionEstablishment(
    selfUid: String,
    peerUid: String,
    envelopeBuilder: (keyVersion: Int) -> WireMessageEnvelope,
  ): EncryptedWirePayload {
    // Detect peer reinstall / backup restore before reusing an existing Signal session.
    val localIdentityB64 =
      cryptoMutex.withLock {
        val store = getOrOpenStoreLocked(selfUid) ?: throw MissingLocalSignalIdentityException()
        if (signalEngine.hasSession(store, peerUid)) {
          store.getPeerIdentityRecord(peerUid)?.identityKeyB64
        } else {
          null
        }
      }
    if (localIdentityB64 != null && remotePort.isAvailable) {
      val remoteBundleDoc = remotePort.fetchPeerKeyBundle(peerUid)
      val remoteIdentityB64 = remoteBundleDoc?.identityKeyPubB64?.takeIf { it.isNotBlank() }
      if (remoteIdentityB64 != null && remoteIdentityB64 != localIdentityB64) {
        val remoteIdentity =
          runCatching { IdentityKey(Base64.decode(remoteIdentityB64, Base64.NO_WRAP)) }.getOrNull()
        if (remoteIdentity != null) {
          cryptoMutex.withLock {
            val store = getOrOpenStoreLocked(selfUid) ?: throw MissingLocalSignalIdentityException()
            store.saveIdentity(
              SignalProtocolAddress(
                peerUid,
                SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID,
              ),
              remoteIdentity,
            )
          }
        }
      }
    }

    var fetchedMaterial: PeerPreKeyMaterial? = null
    var attempt = 0
    var retriedUntrusted = false
    while (true) {
      val result: Pair<Boolean, EncryptedWirePayload?> =
        cryptoMutex.withLock {
          val store =
            getOrOpenStoreLocked(selfUid) ?: throw MissingLocalSignalIdentityException()
          if (!signalEngine.hasSession(store, peerUid) && fetchedMaterial == null) {
            true to null
          } else {
            try {
              if (!signalEngine.hasSession(store, peerUid)) {
                signalEngine.establishSession(store, fetchedMaterial!!)
              }
              val envelope = envelopeBuilder(store.activeKeyVersion)
              false to signalEngine.encryptEnvelope(store, peerUid, envelope)
            } catch (e: UntrustedIdentityException) {
              if (retriedUntrusted) throw e
              retriedUntrusted = true
              store.acceptPeerIdentityKey(
                remoteName = peerUid,
                newIdentityKey = e.untrustedIdentity,
                verified = false,
              )
              fetchedMaterial = null
              true to null
            }
          }
        }
      val payload = result.second
      if (payload != null) return payload
      if (result.first) {
        check(attempt++ < 3) { "Unable to establish Signal session with peer." }
        fetchedMaterial = remotePort.fetchAndClaimPeerPreKeyMaterial(selfUid, peerUid)
      }
    }
  }

  private suspend fun markOutboundFailedSafely(
    localDb: AmKaDatabase,
    pendingMsg: MessageEntity,
  ) {
    runCatching {
      localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
    }
  }

  suspend fun sendEncryptedMessage(
    selfUid: String,
    selfDeviceId: String,
    peerUid: String,
    peerName: String,
    bodyText: String,
    expiryMsOverride: Long? = null,
  ): AmKaResult<Unit> =
    withContext(Dispatchers.IO) {
      val trimmed = bodyText.trim()
      if (trimmed.isEmpty()) return@withContext AmKaResult.Error("Message cannot be empty.")

      if (!remotePort.isAvailable) {
        return@withContext AmKaResult.Error("Firebase backend is not configured.", IllegalStateException("Firebase backend is not configured."))
      }
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
          ?: run {
            _missingLocalIdentityUid.value = selfUid
            return@withContext AmKaResult.Error("", MissingLocalSignalIdentityException())
          }
      cleanupExpiredMessages(selfUid, includeOrphanSweep = false)
      val initialStatus =
        if (isKnownApprovedContact(selfUid, peerUid)) ConversationEntity.REQUEST_NONE
        else ConversationEntity.REQUEST_OUTGOING_PENDING
      val conversationId = openConversationInternal(localDb, selfUid, peerUid, peerName, initialStatus)
      val conv = localDb.conversationDao().getConversation(conversationId)
      val ttlMs =
        (expiryMsOverride ?: conv?.defaultExpiryMs ?: ConversationEntity.DEFAULT_EPHEMERAL_MS)
          .coerceIn(ConversationEntity.MIN_SPARK_RELAY_MS, ConversationEntity.MAX_SPARK_RELAY_MS)
      val nowMs = System.currentTimeMillis()
      val messageId = UUID.randomUUID().toString()
      val pendingMsg =
        MessageEntity(
          messageId = messageId,
          conversationId = conversationId,
          senderUid = selfUid,
          recipientUid = peerUid,
          bodyText = trimmed,
          deliveryStatus = MessageEntity.STATUS_SENDING,
          sentAtMs = nowMs,
          expiresAtMs = nowMs + ttlMs,
          isRead = true,
        )
      inFlightOutboundIds.add(messageId)
      try {
        localDb.messageDao().upsert(pendingMsg)

        val encrypted =
          encryptWithSessionEstablishment(selfUid, peerUid) { keyVersion ->
            WireMessageEnvelope(
              msgId = messageId,
              senderUid = selfUid,
              text = trimmed,
              sentAtMs = nowMs,
              expiresInMs = ttlMs,
              keyVersion = keyVersion,
            )
          }

        // Upload ONLY Signal ciphertext bytes + bounded metadata to Spark relay.
        remotePort.uploadRelayMessage(
          OutboundRelayUpload(
            messageId = messageId,
            senderUid = selfUid,
            recipientUid = peerUid,
            conversationId = conversationId,
            senderDeviceId = selfDeviceId,
            signalMsgType = encrypted.signalMsgType,
            ciphertext = encrypted.ciphertext,
            chunkCount = 0,
            status = RelayMessageDoc.STATUS_READY,
            expiresAtEpochMs = nowMs + ttlMs,
          )
        )

        localDb.messageDao().upsert(
          pendingMsg.copy(
            deliveryStatus = MessageEntity.STATUS_SENT,
            signalMsgType = encrypted.signalMsgType,
          )
        )
        val latestConv = localDb.conversationDao().getConversation(conversationId) ?: conv
        if (latestConv != null) {
          localDb.conversationDao().upsert(
            latestConv.copy(
              peerNameSnapshot = peerName.ifBlank { latestConv.peerNameSnapshot },
              lastMessagePreview = trimmed.take(80),
              lastMessageAtMs = nowMs,
              peerIdentityChanged = false,
            )
          )
        }
        AmKaResult.Success(Unit)
      } catch (e: MissingLocalSignalIdentityException) {
        _missingLocalIdentityUid.value = selfUid
        markOutboundFailedSafely(localDb, pendingMsg)
        AmKaResult.Error("", e)
      } catch (e: UntrustedIdentityException) {
        markOutboundFailedSafely(localDb, pendingMsg)
        AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "relay/$peerUid/inbox/$messageId", selfUid), e)
      } catch (ce: CancellationException) {
        withContext(NonCancellable) {
          markOutboundFailedSafely(localDb, pendingMsg)
        }
        if (ce is TimeoutCancellationException) {
          AmKaResult.Error(handleFirestoreError(ce, OperationType.WRITE, "relay/$peerUid/inbox/$messageId", selfUid), ce)
        } else {
          throw ce
        }
      } catch (e: Exception) {
        markOutboundFailedSafely(localDb, pendingMsg)
        AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "relay/$peerUid/inbox/$messageId", selfUid), e)
      } finally {
        inFlightOutboundIds.remove(messageId)
      }
    }

  suspend fun sendEncryptedAttachment(
    selfUid: String,
    selfDeviceId: String,
    peerUid: String,
    peerName: String,
    fileName: String,
    mimeType: String,
    rawBytes: ByteArray,
    captionText: String = "",
    expiryMsOverride: Long? = null,
  ): AmKaResult<Unit> =
    withContext(Dispatchers.IO) {
      if (rawBytes.isEmpty()) return@withContext AmKaResult.Error("Attachment cannot be empty.")
      if (rawBytes.size.toLong() > AttachmentCodec.MAX_ATTACHMENT_BYTES) {
        return@withContext AmKaResult.Error("Attachment exceeds the 12 MB encrypted relay limit.")
      }
      if (!remotePort.isAvailable) {
        return@withContext AmKaResult.Error("Firebase backend is not configured.", IllegalStateException("Firebase backend is not configured."))
      }

      val safeName = LocalAttachmentStorage.sanitizeFileName(fileName)
      val safeMime = mimeType.ifBlank { "application/octet-stream" }
      val trimmedCaption = captionText.trim()
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
          ?: run {
            _missingLocalIdentityUid.value = selfUid
            return@withContext AmKaResult.Error("", MissingLocalSignalIdentityException())
          }
      cleanupExpiredMessages(selfUid, includeOrphanSweep = false)
      val initialStatus =
        if (isKnownApprovedContact(selfUid, peerUid)) ConversationEntity.REQUEST_NONE
        else ConversationEntity.REQUEST_OUTGOING_PENDING
      val conversationId = openConversationInternal(localDb, selfUid, peerUid, peerName, initialStatus)
      val conv = localDb.conversationDao().getConversation(conversationId)
      val ttlMs =
        (expiryMsOverride ?: conv?.defaultExpiryMs ?: ConversationEntity.DEFAULT_EPHEMERAL_MS)
          .coerceIn(ConversationEntity.MIN_SPARK_RELAY_MS, ConversationEntity.MAX_SPARK_RELAY_MS)
      val nowMs = System.currentTimeMillis()
      val messageId = UUID.randomUUID().toString()
      inFlightOutboundIds.add(messageId)
      inFlightMediaWriteIds.add(messageId)
      var pendingMsg: MessageEntity? = null
      try {
        val savedPath =
          attachmentStorage?.saveAttachmentBytes(
            uid = selfUid,
            messageId = messageId,
            fileName = safeName,
            bytes = rawBytes,
          )

        val initialMsg =
          MessageEntity(
            messageId = messageId,
            conversationId = conversationId,
            senderUid = selfUid,
            recipientUid = peerUid,
            bodyText = trimmedCaption,
            mediaType = safeMime,
            localMediaPath = savedPath,
            deliveryStatus = MessageEntity.STATUS_SENDING,
            sentAtMs = nowMs,
            expiresAtMs = nowMs + ttlMs,
            isRead = true,
          )
        pendingMsg = initialMsg
        localDb.messageDao().upsert(initialMsg)

        val chunked = withContext(Dispatchers.Default) { AttachmentCodec.encryptAndChunk(rawBytes) }
        val encrypted =
          encryptWithSessionEstablishment(selfUid, peerUid) { keyVersion ->
            WireMessageEnvelope(
              msgId = messageId,
              senderUid = selfUid,
              text = trimmedCaption,
              sentAtMs = nowMs,
              expiresInMs = ttlMs,
              keyVersion = keyVersion,
              attachment =
                WireAttachmentMetadata(
                  fileName = safeName,
                  mimeType = safeMime,
                  fileSizeBytes = rawBytes.size.toLong(),
                  aesKeyB64 = chunked.aesKeyB64,
                  chunkCount = chunked.chunks.size,
                ),
            )
          }

        remotePort.uploadChunkedRelayAttachment(
          payload =
            OutboundRelayUpload(
              messageId = messageId,
              senderUid = selfUid,
              recipientUid = peerUid,
              conversationId = conversationId,
              senderDeviceId = selfDeviceId,
              signalMsgType = encrypted.signalMsgType,
              ciphertext = encrypted.ciphertext,
              chunkCount = chunked.chunks.size,
              status = RelayMessageDoc.STATUS_UPLOADING,
              expiresAtEpochMs = nowMs + ttlMs,
            ),
          chunks = chunked.chunks,
        )

        localDb.messageDao().upsert(
          initialMsg.copy(
            deliveryStatus = MessageEntity.STATUS_SENT,
            signalMsgType = encrypted.signalMsgType,
          )
        )
        val previewText =
          trimmedCaption.ifBlank {
            attachmentPreviewText(fileName = safeName, mimeType = safeMime)
          }
        val latestConv = localDb.conversationDao().getConversation(conversationId) ?: conv
        if (latestConv != null) {
          localDb.conversationDao().upsert(
            latestConv.copy(
              peerNameSnapshot = peerName.ifBlank { latestConv.peerNameSnapshot },
              lastMessagePreview = previewText.take(80),
              lastMessageAtMs = nowMs,
              peerIdentityChanged = false,
            )
          )
        }
        AmKaResult.Success(Unit)
      } catch (e: MissingLocalSignalIdentityException) {
        _missingLocalIdentityUid.value = selfUid
        pendingMsg?.let { markOutboundFailedSafely(localDb, it) }
        AmKaResult.Error("", e)
      } catch (e: UntrustedIdentityException) {
        pendingMsg?.let { markOutboundFailedSafely(localDb, it) }
        AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "relay/$peerUid/inbox/$messageId", selfUid), e)
      } catch (ce: CancellationException) {
        withContext(NonCancellable) {
          pendingMsg?.let { markOutboundFailedSafely(localDb, it) }
        }
        if (ce is TimeoutCancellationException) {
          AmKaResult.Error(handleFirestoreError(ce, OperationType.WRITE, "relay/$peerUid/inbox/$messageId", selfUid), ce)
        } else {
          throw ce
        }
      } catch (e: Exception) {
        pendingMsg?.let { markOutboundFailedSafely(localDb, it) }
        AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "relay/$peerUid/inbox/$messageId", selfUid), e)
      } finally {
        inFlightOutboundIds.remove(messageId)
        inFlightMediaWriteIds.remove(messageId)
      }
    }

  private fun markListenerHealthy(isRelay: Boolean) {
    if (isRelay) relayListenerHealthy = true else ackListenerHealthy = true
    if (relayListenerHealthy && ackListenerHealthy) {
      _syncState.value = RelaySyncState(status = SyncHealthStatus.SYNCING, lastError = null)
    }
  }

  private fun markListenerDegraded(isRelay: Boolean, error: Throwable) {
    if (isRelay) relayListenerHealthy = false else ackListenerHealthy = false
    _syncState.value = RelaySyncState(status = SyncHealthStatus.DEGRADED, lastError = error)
  }

  private fun launchSupervisedListener(
    parentScope: CoroutineScope,
    isRelay: Boolean,
    attach: (onHealthy: () -> Unit, onFailure: (Throwable) -> Unit) -> AutoCloseable,
  ): Job =
    parentScope.launch {
      var consecutiveFailures = 0
      while (isActive) {
        val errorChannel = Channel<Throwable>(capacity = Channel.CONFLATED)
        var currentReg: AutoCloseable? = null
        try {
          currentReg =
            attach(
              {
                consecutiveFailures = 0
                markListenerHealthy(isRelay = isRelay)
              },
              { err ->
                errorChannel.trySend(err)
              },
            )
          synchronized(listenerRegsLock) {
            if (isRelay) relayReg = currentReg else ackReg = currentReg
          }
          DiagnosticLog.log(
            DiagnosticLog.TAG_LISTENER_ATTACHED,
            if (isRelay) "inbox" else "acks",
          )
          val error = errorChannel.receive()
          consecutiveFailures++
          markListenerDegraded(isRelay = isRelay, error = error)
          Log.w(
            "AmKaRelay",
            "Listener (${if (isRelay) "inbox" else "acks"}) terminated; retrying in ${retryBackoffMsForAttempt(consecutiveFailures)}ms",
            error,
          )
        } catch (ce: CancellationException) {
          throw ce
        } catch (e: Exception) {
          consecutiveFailures++
          markListenerDegraded(isRelay = isRelay, error = e)
          Log.w("AmKaRelay", "Listener attach failed; retrying", e)
        } finally {
          runCatching { currentReg?.close() }
          synchronized(listenerRegsLock) {
            if (isRelay && relayReg === currentReg) relayReg = null
            if (!isRelay && ackReg === currentReg) ackReg = null
          }
        }
        delay(retryBackoffMsForAttempt(consecutiveFailures))
      }
    }

  fun startSyncForUser(uid: String, scope: CoroutineScope) {
    val listenersHealthy =
      !remotePort.isAvailable || (relayLoopJob?.isActive == true && ackLoopJob?.isActive == true)
    if (syncUid == uid && syncScopeJob?.isActive == true && listenersHealthy) return
    stopSync()
    syncUid = uid
    val job = SupervisorJob()
    syncScopeJob = job
    val exceptionHandler =
      CoroutineExceptionHandler { _, throwable ->
        Log.w("AmKaRelay", "Uncaught sync child error", throwable)
        DiagnosticLog.log(DiagnosticLog.TAG_SYNC_ERR, throwable::class.java.simpleName)
      }
    val childScope = CoroutineScope(scope.coroutineContext + job + Dispatchers.IO + exceptionHandler)

    relayListenerHealthy = true
    ackListenerHealthy = true
    _syncState.value = RelaySyncState(status = SyncHealthStatus.SYNCING, lastError = null)

    if (remotePort.isAvailable) {
      relayLoopJob =
        launchSupervisedListener(parentScope = childScope, isRelay = true) { onHealthy, onFailure ->
          remotePort.observeReadyRelayInbox(
            uid = uid,
            onItems = { items ->
              onHealthy()
              if (items.isEmpty()) return@observeReadyRelayInbox
              DiagnosticLog.log(DiagnosticLog.TAG_ITEMS_ARRIVED, "count=${items.size}")
              runCatching { onRelayItemsArrived?.invoke(uid, items) }
                .onFailure { err ->
                  Log.w("AmKaRelay", "onRelayItemsArrived failed: ${err::class.java.simpleName}")
                }
              childScope.launch {
                for (item in items) {
                  try {
                    processInboundRelayItem(uid, item)
                  } catch (ce: CancellationException) {
                    throw ce
                  } catch (e: Exception) {
                    Log.w("AmKaRelay", "Failed processing inbound item ${item.docId}", e)
                    DiagnosticLog.log(
                      DiagnosticLog.TAG_PROCESS_RESULT,
                      "err:${e::class.java.simpleName}",
                    )
                  }
                }
              }
            },
            onError = onFailure,
          )
        }

      ackLoopJob =
        launchSupervisedListener(parentScope = childScope, isRelay = false) { onHealthy, onFailure ->
          remotePort.observeDeliveryAcks(
            uid = uid,
            onAcks = { acks ->
              onHealthy()
              if (acks.isEmpty()) return@observeDeliveryAcks
              childScope.launch {
                try {
                  processInboundAcks(uid, acks)
                } catch (ce: CancellationException) {
                  throw ce
                } catch (e: Exception) {
                  Log.w("AmKaRelay", "Failed processing inbound acks", e)
                  DiagnosticLog.log(
                    DiagnosticLog.TAG_SYNC_ERR,
                    "ack:${e::class.java.simpleName}",
                  )
                }
              }
            },
            onError = onFailure,
          )
        }
    }

    childScope.launch {
      // Immediately reconcile any orphaned STATUS_SENDING rows left by an earlier crash/kill.
      runCatching { reconcileStuckSendingMessages(uid, staleThresholdMs = 0L) }
      runCatching { cleanupExpiredMessages(uid, includeOrphanSweep = true) }
      if (remotePort.isAvailable) {
        runCatching { retryPendingInboundItems(uid, respectBackoff = false) }
          .onFailure { err ->
            Log.w("AmKaRelay", "Initial retryPendingInboundItems failed", err)
          }
        runCatching { replenishPreKeysIfNeeded(uid) }
          .onFailure { err ->
            Log.w("AmKaRelay", "Initial replenishPreKeysIfNeeded failed", err)
          }
      }
      var tickCount = 0
      while (true) {
        delay(PENDING_RETRY_POLL_INTERVAL_MS)
        tickCount++
        val runOrphanSweep = tickCount % ORPHAN_SWEEP_EVERY_N_TICKS == 0
        runCatching { reconcileStuckSendingMessages(uid, staleThresholdMs = SENDING_STALE_TIMEOUT_MS) }
        runCatching { cleanupExpiredMessages(uid, includeOrphanSweep = runOrphanSweep) }
        if (remotePort.isAvailable) {
          runCatching { retryPendingInboundItems(uid, respectBackoff = true) }
            .onFailure { err ->
              Log.w("AmKaRelay", "Periodic retryPendingInboundItems failed", err)
            }
          if (tickCount % PREKEY_REPLENISH_EVERY_N_TICKS == 0) {
            runCatching { replenishPreKeysIfNeeded(uid) }
              .onFailure { err ->
                Log.w("AmKaRelay", "Periodic replenishPreKeysIfNeeded failed", err)
              }
          }
        }
      }
    }
  }

  suspend fun reconcileStuckSendingMessages(
    uid: String,
    nowMs: Long = System.currentTimeMillis(),
    staleThresholdMs: Long = SENDING_STALE_TIMEOUT_MS,
  ): Int =
    withContext(Dispatchers.IO) {
      val localDb = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return@withContext 0
      val sendingRows = localDb.messageDao().getMessagesByStatus(MessageEntity.STATUS_SENDING)
      val staleIds =
        sendingRows
          .filter { msg ->
            msg.messageId !in inFlightOutboundIds && (nowMs - msg.sentAtMs) >= staleThresholdMs
          }
          .map { it.messageId }
      if (staleIds.isEmpty()) return@withContext 0
      localDb.messageDao().updateDeliveryStatusBatch(
        messageIds = staleIds,
        expectedStatus = MessageEntity.STATUS_SENDING,
        newStatus = MessageEntity.STATUS_FAILED,
      )
    }

  suspend fun cleanupExpiredMessages(
    uid: String,
    nowMs: Long = System.currentTimeMillis(),
    includeOrphanSweep: Boolean = false,
  ): Int =
    withContext(Dispatchers.IO) {
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return@withContext 0
      val expiredMessages = localDb.messageDao().getExpiredMessages(nowMs)
      val candidateMediaPaths =
        expiredMessages.mapNotNull { it.localMediaPath?.takeIf(String::isNotBlank) }.distinct()
      val expiredConversationIds = expiredMessages.map { it.conversationId }.distinct()

      val deletedCount =
        localDb.withTransaction {
          val deleted =
            if (expiredMessages.isNotEmpty()) {
              localDb.messageDao().deleteExpired(nowMs)
            } else {
              0
            }

          val candidateConversationIds =
            if (deleted > 0 || includeOrphanSweep) {
              val stalePreviewConvIds =
                localDb.conversationDao()
                  .getAllConversationsOnce()
                  .filter {
                    it.lastMessagePreview.isNotBlank() || it.lastMessageAtMs > 0L || it.unreadCount > 0
                  }
                  .map { it.conversationId }
              (expiredConversationIds + stalePreviewConvIds).distinct()
            } else {
              expiredConversationIds
            }

          for (convId in candidateConversationIds) {
            val conv = localDb.conversationDao().getConversation(convId) ?: continue
            val latestRemaining = localDb.messageDao().getLatestMessageForConversation(convId)
            if (latestRemaining == null) {
              if (conv.lastMessagePreview.isNotBlank() || conv.lastMessageAtMs != 0L || conv.unreadCount != 0) {
                localDb.conversationDao().updateConversationSummary(
                  conversationId = convId,
                  preview = "",
                  lastMessageAtMs = 0L,
                  unreadCount = 0,
                )
              }
            } else {
              val refreshedPreview = previewForMessage(latestRemaining)
              val refreshedUnread = localDb.messageDao().countUnreadInbound(convId, uid)
              if (
                conv.lastMessagePreview != refreshedPreview ||
                  conv.lastMessageAtMs != latestRemaining.sentAtMs ||
                  conv.unreadCount != refreshedUnread
              ) {
                localDb.conversationDao().updateConversationSummary(
                  conversationId = convId,
                  preview = refreshedPreview,
                  lastMessageAtMs = latestRemaining.sentAtMs,
                  unreadCount = refreshedUnread,
                )
              }
            }
          }
          deleted
        }

      if (attachmentStorage != null && candidateMediaPaths.isNotEmpty()) {
        for (mediaPath in candidateMediaPaths) {
          val stillReferenced = localDb.messageDao().countMessagesReferencingMedia(mediaPath) > 0
          if (!stillReferenced) {
            val deletedFile = attachmentStorage.deleteUserAttachmentFile(uid, mediaPath)
            if (!deletedFile) {
              Log.w("AmKaRelay", "Deferred attachment file deletion for expired message")
            }
          }
        }
      }

      if (includeOrphanSweep && attachmentStorage != null) {
        runCatching {
          val referencedPaths = localDb.messageDao().getAllReferencedMediaPaths().toSet()
          val protectedPendingIds =
            localDb.pendingInboundDao().getPendingForRecipient(uid).map { it.messageId }.toSet() +
              inFlightMediaWriteIds.toSet()
          attachmentStorage.cleanupOrphanedMediaFiles(
            uid = uid,
            referencedFilePaths = referencedPaths,
            protectedMessageIds = protectedPendingIds,
          )
        }
      }

      deletedCount
    }

  suspend fun retryPendingInboundNow(uid: String) =
    withContext(Dispatchers.IO) {
      retryPendingInboundItems(uid, respectBackoff = false)
    }

  private suspend fun retryPendingInboundItems(
    uid: String,
    respectBackoff: Boolean,
  ) {
    if (!remotePort.isAvailable) return
    val localDb = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return
    val pendingList =
      runCatching { localDb.pendingInboundDao().getPendingForRecipient(uid) }
        .getOrDefault(emptyList())
    val nowMs = System.currentTimeMillis()
    for (pending in pendingList) {
      if (respectBackoff) {
        if (pending.attemptCount >= MAX_AUTOMATIC_RETRY_ATTEMPTS) continue
        if (pending.attemptCount > 0 && pending.lastAttemptAtMs > 0L) {
          val backoffMs = retryBackoffMsForAttempt(pending.attemptCount)
          if (nowMs - pending.lastAttemptAtMs < backoffMs) continue
        }
      }
      if (!inFlightInboundIds.add(pending.messageId)) continue
      try {
        finalizePendingInboundItem(selfUid = uid, localDb = localDb, pending = pending)
      } finally {
        inFlightInboundIds.remove(pending.messageId)
      }
    }
  }

  suspend fun processInboundRelayItem(
    selfUid: String,
    item: InboundRelayItem,
  ) =
    withContext(Dispatchers.IO) {
      val senderUid = item.senderUid
      val messageId = item.messageId.ifBlank { item.docId }
      if (!inFlightInboundIds.add(messageId)) return@withContext
      try {
        val localDb =
          runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
            ?: run {
              _missingLocalIdentityUid.value = selfUid
              return@withContext
            }

        // Idempotency guard if duplicate snapshot arrives after local persistence when relay delete was interrupted.
        if (localDb.messageDao().getMessage(messageId) != null) {
          localDb.pendingInboundDao().deleteById(messageId)
          runCatching { remotePort.deleteRelayMessage(selfUid, item.docId, item.chunkCount) }
          return@withContext
        }

        // If already decrypted and staged in encrypted Room, complete delivery without re-decrypting.
        val alreadyPending = localDb.pendingInboundDao().getById(messageId)
        if (alreadyPending != null) {
          finalizePendingInboundItem(
            selfUid = selfUid,
            localDb = localDb,
            pending = alreadyPending,
            relayDocIdOverride = item.docId,
          )
          return@withContext
        }

        val outcome: InboundDecryptionOutcome =
          cryptoMutex.withLock {
            // Re-check inside crypto lock before consuming ratchet state.
            localDb.pendingInboundDao().getById(messageId)?.let {
              return@withLock InboundDecryptionOutcome.StagedChat(it)
            }
            if (localDb.messageDao().getMessage(messageId) != null) {
              runCatching { remotePort.deleteRelayMessage(selfUid, item.docId, item.chunkCount) }
              return@withLock InboundDecryptionOutcome.IgnoredOrFailed
            }

            val store =
              getOrOpenStoreLocked(selfUid)
                ?: run {
                  _missingLocalIdentityUid.value = selfUid
                  return@withLock InboundDecryptionOutcome.IgnoredOrFailed
                }

            val decrypted =
              try {
                signalEngine.decryptEnvelope(
                  store = store,
                  senderUid = senderUid,
                  signalMsgType = item.signalMsgType,
                  ciphertext = item.ciphertext,
                )
              } catch (e: UntrustedIdentityException) {
                store.saveIdentity(
                  org.signal.libsignal.protocol.SignalProtocolAddress(
                    senderUid,
                    SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID,
                  ),
                  e.untrustedIdentity,
                )
                try {
                  signalEngine.decryptEnvelope(
                    store = store,
                    senderUid = senderUid,
                    signalMsgType = item.signalMsgType,
                    ciphertext = item.ciphertext,
                  )
                } catch (ce: CancellationException) {
                  throw ce
                } catch (retryError: Exception) {
                  Log.w("AmKaRelay", "Failed decrypting inbound relay message $messageId after auto-trust: ${retryError.message}")
                  DiagnosticLog.log(DiagnosticLog.TAG_PROCESS_RESULT, "decrypt_retry_fail:${retryError::class.java.simpleName}")
                  return@withLock InboundDecryptionOutcome.IgnoredOrFailed
                }
              } catch (_: DuplicateMessageException) {
                val pendingOnDup = localDb.pendingInboundDao().getById(messageId)
                if (pendingOnDup != null) {
                  return@withLock InboundDecryptionOutcome.StagedChat(pendingOnDup)
                }
                // Only delete relay doc if pending_inbound has nothing awaiting completion.
                runCatching { remotePort.deleteRelayMessage(selfUid, item.docId, item.chunkCount) }
                DiagnosticLog.log(DiagnosticLog.TAG_PROCESS_RESULT, "duplicate")
                return@withLock InboundDecryptionOutcome.IgnoredOrFailed
              } catch (ce: CancellationException) {
                throw ce
              } catch (e: Exception) {
                Log.w("AmKaRelay", "Failed decrypting inbound relay message $messageId: ${e.message}")
                DiagnosticLog.log(DiagnosticLog.TAG_PROCESS_RESULT, "decrypt_fail:${e::class.java.simpleName}")
                return@withLock InboundDecryptionOutcome.IgnoredOrFailed
              }

            val env = decrypted.envelope
            if (env.senderUid != senderUid) {
              Log.w("AmKaRelay", "Rejected envelope sender mismatch: ${env.senderUid} != $senderUid")
              return@withLock InboundDecryptionOutcome.IgnoredOrFailed
            }

            val conversationId = ConversationEntity.canonicalConversationId(selfUid, senderUid)
            val isContact = isKnownApprovedContact(selfUid, senderUid)
            val isDeclined = !isContact && isPeerDeclined(localDb, selfUid, senderUid, conversationId)

            if (env.kind == WireMessageEnvelope.KIND_CONTACT_ACCEPT) {
              localDb.withTransaction {
                val existing = localDb.conversationDao().getConversation(conversationId)
                if (!isDeclined && (existing?.requestStatus == ConversationEntity.REQUEST_OUTGOING_PENDING || isContact)) {
                  if (existing != null) {
                    if (existing.requestStatus != ConversationEntity.REQUEST_NONE) {
                      localDb.conversationDao().upsert(
                        existing.copy(requestStatus = ConversationEntity.REQUEST_NONE)
                      )
                    }
                  } else if (isContact) {
                    val peerName =
                      localDb.memberDao().getAllMembersOnce().firstOrNull { it.uid == senderUid }
                        ?.let { "${it.firstName} ${it.lastName}".trim() }
                        ?.ifBlank { null }
                        ?: senderUid
                    localDb.conversationDao().upsert(
                      ConversationEntity(
                        conversationId = conversationId,
                        peerUid = senderUid,
                        peerNameSnapshot = peerName,
                        requestStatus = ConversationEntity.REQUEST_NONE,
                      )
                    )
                  }
                }
              }
              return@withLock InboundDecryptionOutcome.ConsumedControlOrDeclined
            }

            if (env.kind == WireMessageEnvelope.KIND_EDIT_MESSAGE) {
              val targetId = env.targetMsgId?.takeIf { it.isNotBlank() }
              val editedText = env.text.trim()
              val nowMs = System.currentTimeMillis()
              if (!isDeclined && targetId != null && editedText.isNotEmpty()) {
                localDb.withTransaction {
                  val localMsg = localDb.messageDao().getMessage(targetId)
                  if (
                    localMsg != null &&
                      localMsg.senderUid == senderUid &&
                      localMsg.conversationId == conversationId &&
                      localMsg.isDeleted == 0 &&
                      localMsg.expiresAtMs > nowMs &&
                      localMsg.mediaType.isNullOrBlank()
                  ) {
                    localDb.messageDao().updateMessageEdited(targetId, editedText, env.sentAtMs)
                    recomputeConversationSummaryLocked(localDb, selfUid, conversationId)
                  }
                }
              }
              return@withLock InboundDecryptionOutcome.ConsumedControlOrDeclined
            }

            if (env.kind == WireMessageEnvelope.KIND_DELETE_MESSAGE) {
              val targetId = env.targetMsgId?.takeIf { it.isNotBlank() }
              val scopeValid =
                env.deleteScope == null || env.deleteScope == WireMessageEnvelope.DELETE_SCOPE_BOTH
              val nowMs = System.currentTimeMillis()
              if (!isDeclined && targetId != null && scopeValid) {
                var removedMediaPath: String? = null
                localDb.withTransaction {
                  val localMsg = localDb.messageDao().getMessage(targetId)
                  if (
                    localMsg != null &&
                      localMsg.senderUid == senderUid &&
                      localMsg.conversationId == conversationId &&
                      localMsg.isDeleted == 0 &&
                      localMsg.expiresAtMs > nowMs
                  ) {
                    removedMediaPath = localMsg.localMediaPath
                    localDb.messageDao().markMessageDeleted(targetId)
                    recomputeConversationSummaryLocked(localDb, selfUid, conversationId)
                  }
                }
                deleteUnreferencedMedia(localDb, selfUid, removedMediaPath)
              }
              return@withLock InboundDecryptionOutcome.ConsumedControlOrDeclined
            }

            if (isDeclined) {
              Log.i("AmKaRelay", "Dropped inbound message $messageId from declined peer $senderUid")
              return@withLock InboundDecryptionOutcome.ConsumedControlOrDeclined
            }

            val attachmentMeta = env.attachment
            if (attachmentMeta != null) {
              if (
                attachmentMeta.chunkCount !in 1..AttachmentCodec.MAX_CHUNKS_PER_MESSAGE ||
                  item.chunkCount != attachmentMeta.chunkCount ||
                  attachmentMeta.aesKeyB64.isBlank() ||
                  attachmentMeta.fileName.isBlank()
              ) {
                Log.w(
                  "AmKaRelay",
                  "Rejected invalid attachment metadata for $messageId: chunkCount=${item.chunkCount}"
                )
                return@withLock InboundDecryptionOutcome.IgnoredOrFailed
              }
            }

            val nowMs = System.currentTimeMillis()
            val pending =
              PendingInboundEntity(
                messageId = messageId,
                relayDocId = item.docId,
                senderUid = senderUid,
                recipientUid = selfUid,
                conversationId = conversationId,
                signalMsgType = item.signalMsgType,
                bodyText = env.text,
                sentAtMs = env.sentAtMs,
                expiresAtEpochMs = item.expiresAtEpochMs,
                expiresInMs = env.expiresInMs,
                identityChanged = false,
                keyVersion = env.keyVersion,
                hasAttachment = attachmentMeta != null,
                attachmentFileName = attachmentMeta?.fileName,
                attachmentMimeType = attachmentMeta?.mimeType?.ifBlank { "application/octet-stream" },
                attachmentSizeBytes = attachmentMeta?.fileSizeBytes ?: 0L,
                attachmentAesKeyB64 = attachmentMeta?.aesKeyB64,
                attachmentChunkCount = attachmentMeta?.chunkCount ?: 0,
                receivedAtMs = nowMs,
                attemptCount = 0,
                lastAttemptAtMs = 0L,
              )

            // Persist decrypted payload atomically into SQLCipher Room before any chunk download or prekey network I/O.
            localDb.pendingInboundDao().insertIfAbsent(pending)
            val stored = localDb.pendingInboundDao().getById(messageId) ?: pending
            InboundDecryptionOutcome.StagedChat(stored)
          }

        when (outcome) {
          is InboundDecryptionOutcome.StagedChat -> {
            val finalized =
              finalizePendingInboundItem(
                selfUid = selfUid,
                localDb = localDb,
                pending = outcome.pending,
                relayDocIdOverride = item.docId,
              )
            DiagnosticLog.log(
              DiagnosticLog.TAG_PROCESS_RESULT,
              if (finalized) "ok" else "finalize_deferred",
            )
            // Replenish / retry pending OTK uploads outside cryptoMutex after inbound consumption.
            runCatching { replenishPreKeysIfNeeded(selfUid) }
              .onFailure { Log.w("AmKaRelay", "replenishPreKeysIfNeeded failed after inbound", it) }
          }
          InboundDecryptionOutcome.ConsumedControlOrDeclined -> {
            DiagnosticLog.log(DiagnosticLog.TAG_PROCESS_RESULT, "control_or_declined")
            runCatching {
              remotePort.deleteRelayMessage(selfUid, item.docId, item.chunkCount)
            }
            runCatching { replenishPreKeysIfNeeded(selfUid) }
              .onFailure { Log.w("AmKaRelay", "replenishPreKeysIfNeeded failed after control", it) }
          }
          InboundDecryptionOutcome.IgnoredOrFailed -> Unit
        }
      } finally {
        inFlightInboundIds.remove(messageId)
      }
    }

  private suspend fun finalizePendingInboundItem(
    selfUid: String,
    localDb: AmKaDatabase,
    pending: PendingInboundEntity,
    relayDocIdOverride: String? = null,
  ): Boolean {
    val messageId = pending.messageId
    val relayDocId = relayDocIdOverride ?: pending.relayDocId

    if (localDb.messageDao().getMessage(messageId) != null) {
      localDb.pendingInboundDao().deleteById(messageId)
      runCatching { remotePort.deleteRelayMessage(selfUid, relayDocId, pending.attachmentChunkCount) }
      return true
    }

    val isContactPreCheck = isKnownApprovedContact(selfUid, pending.senderUid)
    if (!isContactPreCheck && isPeerDeclined(localDb, selfUid, pending.senderUid, pending.conversationId)) {
      localDb.pendingInboundDao().deleteById(messageId)
      runCatching { remotePort.deleteRelayMessage(selfUid, relayDocId, pending.attachmentChunkCount) }
      return true
    }

    var mediaType: String? = null
    var localMediaPath: String? = null
    if (pending.hasAttachment) {
      val chunkCount = pending.attachmentChunkCount
      val aesKeyB64 = pending.attachmentAesKeyB64
      val fileName = pending.attachmentFileName
      val safeMime =
        pending.attachmentMimeType?.ifBlank { "application/octet-stream" } ?: "application/octet-stream"

      if (chunkCount !in 1..AttachmentCodec.MAX_CHUNKS_PER_MESSAGE || aesKeyB64.isNullOrBlank() || fileName.isNullOrBlank()) {
        Log.w("AmKaRelay", "Discarded malformed pending inbound attachment $messageId")
        localDb.pendingInboundDao().deleteById(messageId)
        return false
      }

      val plainAttachmentBytes =
        try {
          val chunks = remotePort.downloadRelayChunks(selfUid, relayDocId, chunkCount)
          if (chunks.size != chunkCount) {
            throw IllegalStateException("Incomplete chunk download for $messageId")
          }
          withContext(Dispatchers.Default) {
            AttachmentCodec.reassembleAndDecrypt(chunks, aesKeyB64)
          }
        } catch (_: TimeoutCancellationException) {
          Log.w("AmKaRelay", "Timed out downloading attachment for pending message $messageId")
          localDb.pendingInboundDao().recordAttempt(
            messageId = messageId,
            attemptCount = pending.attemptCount + 1,
            lastAttemptAtMs = System.currentTimeMillis(),
          )
          return false
        } catch (ce: CancellationException) {
          throw ce
        } catch (_: Exception) {
          Log.w("AmKaRelay", "Deferred attachment download/decrypt for pending message $messageId")
          localDb.pendingInboundDao().recordAttempt(
            messageId = messageId,
            attemptCount = pending.attemptCount + 1,
            lastAttemptAtMs = System.currentTimeMillis(),
          )
          return false
        }

      if (plainAttachmentBytes.size.toLong() > AttachmentCodec.MAX_ATTACHMENT_BYTES) {
        Log.w("AmKaRelay", "Rejected oversized pending attachment $messageId: ${plainAttachmentBytes.size}")
        localDb.pendingInboundDao().deleteById(messageId)
        return false
      }

      mediaType = safeMime
      localMediaPath =
        try {
          attachmentStorage?.saveAttachmentBytes(
            uid = selfUid,
            messageId = messageId,
            fileName = fileName,
            bytes = plainAttachmentBytes,
          )
        } catch (ce: CancellationException) {
          throw ce
        } catch (_: Exception) {
          Log.w("AmKaRelay", "Deferred local attachment save for pending message $messageId")
          localDb.pendingInboundDao().recordAttempt(
            messageId = messageId,
            attemptCount = pending.attemptCount + 1,
            lastAttemptAtMs = System.currentTimeMillis(),
          )
          return false
        }
    }

    val nowMs = System.currentTimeMillis()
    val conversationId = pending.conversationId
    val expiresAtMs =
      if (pending.expiresAtEpochMs > nowMs) pending.expiresAtEpochMs
      else nowMs + pending.expiresInMs.coerceIn(ConversationEntity.MIN_SPARK_RELAY_MS, ConversationEntity.MAX_SPARK_RELAY_MS)
    val previewText =
      pending.bodyText.ifBlank {
        if (pending.hasAttachment) {
          attachmentPreviewText(
            fileName = pending.attachmentFileName.orEmpty(),
            mimeType = mediaType ?: "application/octet-stream",
          )
        } else {
          pending.bodyText
        }
      }

    val isContactFinal = isKnownApprovedContact(selfUid, pending.senderUid)
    val isDeclinedFinal =
      !isContactFinal && isPeerDeclined(localDb, selfUid, pending.senderUid, conversationId)
    var wasDeclinedInTx = false
    var wasInserted = false
    var resolvedRequestStatus = ConversationEntity.REQUEST_NONE
    var resolvedPeerName = pending.senderUid

    localDb.withTransaction {
      if (isDeclinedFinal) {
        wasDeclinedInTx = true
        localDb.pendingInboundDao().deleteById(messageId)
        return@withTransaction
      }
      if (localDb.messageDao().getMessage(messageId) == null) {
        val existingConv = localDb.conversationDao().getConversation(conversationId)
        resolvedRequestStatus =
          when (existingConv?.requestStatus) {
            ConversationEntity.REQUEST_NONE -> ConversationEntity.REQUEST_NONE
            ConversationEntity.REQUEST_OUTGOING_PENDING -> ConversationEntity.REQUEST_NONE
            else ->
              if (isContactFinal) ConversationEntity.REQUEST_NONE
              else ConversationEntity.REQUEST_INCOMING_PENDING
          }
        val peerName =
          existingConv?.peerNameSnapshot?.ifBlank { null }
            ?: localDb.memberDao().getAllMembersOnce().firstOrNull { it.uid == pending.senderUid }
              ?.let { "${it.firstName} ${it.lastName}".trim() }
            ?: pending.senderUid
        resolvedPeerName = peerName

        localDb.messageDao().upsert(
          MessageEntity(
            messageId = messageId,
            conversationId = conversationId,
            senderUid = pending.senderUid,
            recipientUid = selfUid,
            bodyText = pending.bodyText,
            mediaType = mediaType,
            localMediaPath = localMediaPath,
            deliveryStatus = MessageEntity.STATUS_DELIVERED,
            sentAtMs = pending.sentAtMs,
            expiresAtMs = expiresAtMs,
            isRead = false,
            signalMsgType = pending.signalMsgType,
          )
        )
        wasInserted = true

        val unread = (existingConv?.unreadCount ?: 0) + 1
        localDb.conversationDao().upsert(
          ConversationEntity(
            conversationId = conversationId,
            peerUid = pending.senderUid,
            peerNameSnapshot = peerName,
            lastMessagePreview = previewText.take(80),
            lastMessageAtMs = pending.sentAtMs,
            unreadCount = unread,
            peerIdentityChanged = false,
            defaultExpiryMs = existingConv?.defaultExpiryMs ?: ConversationEntity.DEFAULT_EPHEMERAL_MS,
            requestStatus = resolvedRequestStatus,
          )
        )
      }
      localDb.pendingInboundDao().deleteById(messageId)
    }

    if (wasDeclinedInTx) {
      if (localMediaPath != null && attachmentStorage != null) {
        val stillReferenced = localDb.messageDao().countMessagesReferencingMedia(localMediaPath) > 0
        if (!stillReferenced) {
          attachmentStorage.deleteUserAttachmentFile(selfUid, localMediaPath)
        }
      }
      runCatching { remotePort.deleteRelayMessage(selfUid, relayDocId, pending.attachmentChunkCount) }
      return true
    }

    if (wasInserted && resolvedRequestStatus != ConversationEntity.REQUEST_INCOMING_PENDING) {
      emitDeliveryAck(
        senderUid = pending.senderUid,
        fromUid = selfUid,
        messageId = messageId,
        ackType = DeliveryAckDoc.ACK_DELIVERED,
      )
    }
    if (wasInserted) {
      runCatching {
        onBackgroundInboundMessage?.invoke(
          selfUid,
          pending.senderUid,
          resolvedPeerName,
          messageId,
          resolvedRequestStatus == ConversationEntity.REQUEST_INCOMING_PENDING,
        )
      }
    }
    runCatching {
      remotePort.deleteRelayMessage(selfUid, relayDocId, pending.attachmentChunkCount)
    }
    return true
  }

  suspend fun processInboundAcks(
    selfUid: String,
    acks: List<InboundAckItem>,
  ) =
    withContext(Dispatchers.IO) {
      val localDb = runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull() ?: return@withContext
      for (ack in acks) {
        val existing = localDb.messageDao().getMessage(ack.messageId)
        if (existing != null) {
          val targetStatus =
            when (ack.ackType) {
              DeliveryAckDoc.ACK_READ -> MessageEntity.STATUS_READ
              DeliveryAckDoc.ACK_DELIVERED ->
                if (existing.deliveryStatus == MessageEntity.STATUS_READ) {
                  MessageEntity.STATUS_READ
                } else {
                  MessageEntity.STATUS_DELIVERED
                }
              else -> existing.deliveryStatus
            }
          localDb.messageDao().updateDeliveryStatus(ack.messageId, targetStatus)
        }
        runCatching { remotePort.deleteDeliveryAck(selfUid, ack.ackId) }
      }
    }

  fun stopSync() {
    synchronized(listenerRegsLock) {
      runCatching { relayReg?.close() }
      relayReg = null
      runCatching { ackReg?.close() }
      ackReg = null
    }
    relayLoopJob?.cancel()
    relayLoopJob = null
    ackLoopJob?.cancel()
    ackLoopJob = null
    syncScopeJob?.cancel()
    syncScopeJob = null
    syncUid = null
    relayListenerHealthy = false
    ackListenerHealthy = false
    _syncState.value = RelaySyncState(status = SyncHealthStatus.IDLE, lastError = null)
    storesByUid.clear()
    inFlightInboundIds.clear()
  }

  suspend fun replenishPreKeysIfNeeded(selfUid: String) {
    if (!remotePort.isAvailable) return
    withContext(Dispatchers.IO) {
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull() ?: return@withContext
      val pendingToUpload: Pair<Int, List<GeneratedPreKey>>? =
        cryptoMutex.withLock {
          val store = getOrOpenStoreLocked(selfUid) ?: return@withLock null
          val keyVersion = store.activeKeyVersion
          val preKeyDao = localDb.signalKeyDao()
          val existingPending =
            preKeyDao.getPendingUploadPreKeys(selfUid, keyVersion).mapNotNull { entity ->
              runCatching {
                val recBytes = Base64.decode(entity.recordB64, Base64.NO_WRAP)
                val record = PreKeyRecord(recBytes)
                GeneratedPreKey(
                  keyId = entity.keyId,
                  keyVersion = entity.keyVersion,
                  publicKeyB64 =
                    Base64.encodeToString(record.keyPair.publicKey.serialize(), Base64.NO_WRAP),
                  serializedRecordB64 = entity.recordB64,
                )
              }.getOrNull()
            }

          val newlyGenerated =
            if (store.remainingPreKeyCount() < OTK_REPLENISH_THRESHOLD) {
              val existingMaxId =
                preKeyDao.getAllPreKeys(selfUid).maxOfOrNull { it.keyId } ?: (keyVersion * 100_000)
              val batch =
                signalIdentityManager.generatePreKeyBatch(
                  keyVersion = keyVersion,
                  startId = existingMaxId + 1,
                  count = SignalIdentityManager.DEFAULT_OTK_BATCH_SIZE,
                )
              batch.forEach { otk ->
                val record = PreKeyRecord(Base64.decode(otk.serializedRecordB64, Base64.NO_WRAP))
                store.storeGeneratedPreKey(
                  preKeyId = otk.keyId,
                  record = record,
                  keyVersion = keyVersion,
                  isUploaded = false,
                )
              }
              batch
            } else {
              emptyList()
            }

          val combined = (existingPending + newlyGenerated).distinctBy { it.keyId }
          if (combined.isEmpty()) null else keyVersion to combined
        }

      if (pendingToUpload == null) return@withContext
      val (keyVersion, batch) = pendingToUpload
      batch.chunked(SignalIdentityManager.DEFAULT_OTK_BATCH_SIZE).forEach { chunk ->
        try {
          remotePort.uploadPreKeyBatch(selfUid, keyVersion, chunk)
          localDb.signalKeyDao().markPreKeysUploaded(
            uid = selfUid,
            keyVersion = keyVersion,
            keyIds = chunk.map { it.keyId },
          )
        } catch (ce: CancellationException) {
          throw ce
        } catch (e: Exception) {
          Log.w(
            "AmKaRelay",
            "Deferred prekey batch upload for $selfUid (${chunk.size} keys): ${e.message}",
          )
        }
      }
    }
  }

  private suspend fun emitDeliveryAck(
    senderUid: String,
    fromUid: String,
    messageId: String,
    ackType: String,
  ) {
    if (senderUid == fromUid) return
    runCatching {
      remotePort.sendDeliveryAck(
        senderUid = senderUid,
        fromUid = fromUid,
        messageId = messageId,
        ackType = ackType,
      )
    }
  }

  fun invalidateCachedStore(uid: String) {
    storesByUid.remove(uid)
  }

  private suspend fun getOrOpenStoreLocked(uid: String): SqlCipherSignalProtocolStore? =
    withContext(Dispatchers.IO) {
      val db = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return@withContext null
      val currentVersion = db.signalKeyDao().getIdentity(uid)?.keyVersion
      val cached = storesByUid[uid]
      if (cached != null && currentVersion != null && cached.activeKeyVersion == currentVersion && db.isOpen) {
        return@withContext cached
      }
      val opened = SqlCipherSignalProtocolStore.openForUser(uid, databaseProvider) ?: return@withContext null
      storesByUid[uid] = opened
      opened
    }

  private fun previewForMessage(msg: MessageEntity): String {
    if (msg.isDeleted != 0) return MessageEntity.DELETED_PREVIEW_SENTINEL
    val trimmed = msg.bodyText.trim()
    if (trimmed.isNotEmpty()) return trimmed.take(80)
    val mime = msg.mediaType?.takeIf { it.isNotBlank() } ?: return ""
    val fileName = msg.localMediaPath?.let { java.io.File(it).name }?.takeIf { it.isNotBlank() }
    return if (fileName != null) {
      attachmentPreviewText(fileName, mime).take(80)
    } else if (mime.startsWith("image/", ignoreCase = true)) {
      "📷 Photo"
    } else {
      "📎 Attachment"
    }
  }

  private fun attachmentPreviewText(
    fileName: String,
    mimeType: String,
  ): String =
    if (mimeType.startsWith("image/", ignoreCase = true)) {
      "📷 $fileName"
    } else {
      "📎 $fileName"
    }

  companion object {
    private const val OTK_REPLENISH_THRESHOLD = 4
    private const val TYPING_INDICATOR_AUTO_CLEAR_MS = 12_000L
    private const val PENDING_RETRY_POLL_INTERVAL_MS = 10_000L
    private const val SENDING_STALE_TIMEOUT_MS = 45_000L
    private const val ORPHAN_SWEEP_EVERY_N_TICKS = 6
    private const val PREKEY_REPLENISH_EVERY_N_TICKS = 6
    private const val BASE_RETRY_BACKOFF_MS = 2_000L
    private const val MAX_RETRY_BACKOFF_MS = 60_000L
    private const val MAX_AUTOMATIC_RETRY_ATTEMPTS = 12

    internal fun retryBackoffMsForAttempt(attemptCount: Int): Long {
      if (attemptCount <= 0) return 0L
      val exponent = (attemptCount - 1).coerceAtMost(5)
      return minOf(MAX_RETRY_BACKOFF_MS, BASE_RETRY_BACKOFF_MS shl exponent)
    }
  }
}
