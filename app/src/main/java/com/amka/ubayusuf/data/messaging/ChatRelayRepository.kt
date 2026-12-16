package com.amka.ubayusuf.data.messaging

import android.util.Base64
import android.util.Log
import androidx.room.withTransaction
import com.amka.ubayusuf.core.crypto.AttachmentCodec
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.crypto.SignalMessagingEngine
import com.amka.ubayusuf.core.crypto.SqlCipherSignalProtocolStore
import com.amka.ubayusuf.core.crypto.WireAttachmentMetadata
import com.amka.ubayusuf.core.crypto.WireMessageEnvelope
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.firebase.OperationType
import com.amka.ubayusuf.core.firebase.handleFirestoreError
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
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
import org.signal.libsignal.protocol.DuplicateMessageException
import org.signal.libsignal.protocol.IdentityKey
import org.signal.libsignal.protocol.UntrustedIdentityException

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

  fun observeDeliveryAcks(
    uid: String,
    onAcks: (List<InboundAckItem>) -> Unit,
  ): AutoCloseable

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

  override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? {
    val db = sparkProvider.firestore ?: return null
    return runCatching {
      db.collection("keyBundles").document(peerUid).get().await().toObject(KeyBundleDoc::class.java)
    }.getOrNull()
  }

  override suspend fun fetchAndClaimPeerPreKeyMaterial(
    selfUid: String,
    peerUid: String,
  ): PeerPreKeyMaterial {
    val db = requireDb()
    val bundleRef = db.collection("keyBundles").document(peerUid)
    val bundle =
      bundleRef.get().await().toObject(KeyBundleDoc::class.java)
        ?: throw IllegalStateException("Peer encryption key bundle is unavailable.")

    var claimedOtkId: Int? = null
    var claimedOtkPubB64: String? = null

    val leaseRef = bundleRef.collection("preKeyLeases").document(selfUid)
    val existingLease =
      runCatching { leaseRef.get().await().toObject(PreKeyLeaseDoc::class.java) }.getOrNull()
    val cooldownElapsed =
      existingLease?.lastClaimedAt?.toDate()?.time?.let { System.currentTimeMillis() - it >= 62_000L } ?: true

    if (cooldownElapsed) {
      // Strictly adheres to firestore.rules limit <= 2 on oneTimePreKeys list queries.
      val availableOtks =
        runCatching {
            bundleRef
              .collection("oneTimePreKeys")
              .whereEqualTo("status", OneTimePreKeyDoc.STATUS_AVAILABLE)
              .whereEqualTo("keyVersion", bundle.keyVersion)
              .limit(2)
              .get()
              .await()
              .documents
          }
          .getOrDefault(emptyList())

      val candidateDoc = availableOtks.firstOrNull()
      if (candidateDoc != null) {
        val claimed =
          runCatching {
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
          }.getOrNull()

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
    db.collection("relay")
      .document(payload.recipientUid)
      .collection("inbox")
      .document(payload.messageId)
      .set(relayPayload)
      .await()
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

    var uploadedCount = 0
    try {
      // Step 2: Upload chunks 0..(N-1) under 600KB rule limit.
      for ((idx, chunkBytes) in chunks.withIndex()) {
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
        uploadedCount = idx + 1
      }

      // Step 3: Publish manifest ('uploading' -> 'ready') once all chunks exist.
      msgRef
        .update(
          mapOf(
            "status" to RelayMessageDoc.STATUS_READY,
            "sentAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
    } catch (e: Exception) {
      withContext(NonCancellable) {
        runCatching {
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
      val snap = chunksCol.document(idx.toString()).get().await()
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
      msgRef.delete().await()
      return
    }
    val batch = db.batch()
    for (idx in 0 until chunkCount.coerceAtMost(AttachmentCodec.MAX_CHUNKS_PER_MESSAGE)) {
      batch.delete(msgRef.collection("chunks").document(idx.toString()))
    }
    batch.delete(msgRef)
    batch.commit().await()
  }

  override suspend fun sendDeliveryAck(
    senderUid: String,
    fromUid: String,
    messageId: String,
    ackType: String,
  ) {
    val db = sparkProvider.firestore ?: return
    val ackId = "${messageId}_${fromUid}_${ackType}"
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

  override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) {
    val db = sparkProvider.firestore ?: return
    db.collection("deliveryAcks").document(ownerUid).collection("acks").document(ackId).delete().await()
  }

  override suspend fun uploadPreKeyBatch(
    selfUid: String,
    keyVersion: Int,
    batch: List<com.amka.ubayusuf.core.crypto.GeneratedPreKey>,
  ) {
    val db = sparkProvider.firestore ?: return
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
    fsBatch.commit().await()
  }

  override fun observeReadyRelayInbox(
    uid: String,
    onItems: (List<InboundRelayItem>) -> Unit,
  ): AutoCloseable {
    val db = sparkProvider.firestore ?: return AutoCloseable {}
    val reg: ListenerRegistration =
      db.collection("relay")
        .document(uid)
        .collection("inbox")
        .whereEqualTo("status", RelayMessageDoc.STATUS_READY)
        .addSnapshotListener { snap, error ->
          if (error != null || snap == null) return@addSnapshotListener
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
  ): AutoCloseable {
    val db = sparkProvider.firestore ?: return AutoCloseable {}
    val reg: ListenerRegistration =
      db.collection("deliveryAcks")
        .document(uid)
        .collection("acks")
        .addSnapshotListener { snap, error ->
          if (error != null || snap == null) return@addSnapshotListener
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
  }
}

class MissingLocalSignalIdentityException :
  IllegalStateException("MISSING_LOCAL_SIGNAL_IDENTITY")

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
) {
  private val cryptoMutex = Mutex()
  private val storesByUid = ConcurrentHashMap<String, SqlCipherSignalProtocolStore>()
  private val inFlightInboundIds = ConcurrentHashMap.newKeySet<String>()
  private val inFlightMediaWriteIds = ConcurrentHashMap.newKeySet<String>()
  private val _missingLocalIdentityUid = MutableStateFlow<String?>(null)
  val missingLocalIdentityUid: StateFlow<String?> = _missingLocalIdentityUid.asStateFlow()
  private var syncUid: String? = null
  private var syncScopeJob: Job? = null
  private var relayReg: AutoCloseable? = null
  private var ackReg: AutoCloseable? = null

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

  suspend fun openConversation(
    selfUid: String,
    peerUid: String,
    peerName: String,
  ): String {
    val conversationId = ConversationEntity.canonicalConversationId(selfUid, peerUid)
    val db = databaseProvider.getDatabaseForUser(selfUid)
    cleanupExpiredMessages(selfUid, includeOrphanSweep = false)
    val existing = db.conversationDao().getConversation(conversationId)
    if (existing == null) {
      db.conversationDao().upsert(
        ConversationEntity(
          conversationId = conversationId,
          peerUid = peerUid,
          peerNameSnapshot = peerName,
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
  ) {
    val db = runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull() ?: return
    val unread = db.messageDao().getUnreadInboundMessages(conversationId, selfUid)
    db.conversationDao().markRead(conversationId)
    db.messageDao().markConversationMessagesRead(conversationId)

    if (!remotePort.isAvailable) return
    unread.forEach { msg ->
      emitDeliveryAck(
        senderUid = msg.senderUid,
        fromUid = selfUid,
        messageId = msg.messageId,
        ackType = DeliveryAckDoc.ACK_READ,
      )
    }
  }

  suspend fun updateConversationExpiry(
    selfUid: String,
    conversationId: String,
    expiryMs: Long,
  ) {
    val clamped =
      expiryMs.coerceIn(ConversationEntity.MIN_SPARK_RELAY_MS, ConversationEntity.MAX_SPARK_RELAY_MS)
    val db = runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull() ?: return
    db.conversationDao().updateDefaultExpiry(conversationId, clamped)
  }

  suspend fun getSafetyNumberInfo(
    selfUid: String,
    peerUid: String,
  ): SafetyNumberInfo? =
    cryptoMutex.withLock {
      val store = getOrOpenStoreLocked(selfUid) ?: return null
      val peerRecord = store.getPeerIdentityRecord(peerUid) ?: return null
      val remoteIdentity =
        runCatching { IdentityKey(Base64.decode(peerRecord.identityKeyB64, Base64.NO_WRAP)) }.getOrNull()
          ?: return null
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

  suspend fun verifyOrAcceptPeerIdentity(
    selfUid: String,
    peerUid: String,
    conversationId: String,
    fetchLatestRemoteIfNeeded: Boolean = true,
  ): AmKaResult<Unit> =
    cryptoMutex.withLock {
      val store =
        getOrOpenStoreLocked(selfUid)
          ?: run {
            _missingLocalIdentityUid.value = selfUid
            return@withLock AmKaResult.Error("", MissingLocalSignalIdentityException())
          }
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
          ?: run {
            _missingLocalIdentityUid.value = selfUid
            return@withLock AmKaResult.Error("", MissingLocalSignalIdentityException())
          }

      if (fetchLatestRemoteIfNeeded && remotePort.isAvailable) {
        val bundleDoc = remotePort.fetchPeerKeyBundle(peerUid)
        if (bundleDoc != null && bundleDoc.identityKeyPubB64.isNotBlank()) {
          val remoteIdentity =
            runCatching { IdentityKey(Base64.decode(bundleDoc.identityKeyPubB64, Base64.NO_WRAP)) }
              .getOrNull()
          if (remoteIdentity != null) {
            store.acceptPeerIdentityKey(
              remoteName = peerUid,
              newIdentityKey = remoteIdentity,
              verified = true,
            )
            localDb.conversationDao().updateIdentityChanged(conversationId, false)
            return AmKaResult.Success(Unit)
          }
        }
      }

      store.markPeerIdentityVerified(peerUid, verified = true)
      localDb.conversationDao().updateIdentityChanged(conversationId, false)
      AmKaResult.Success(Unit)
    }

  suspend fun sendEncryptedMessage(
    selfUid: String,
    selfDeviceId: String,
    peerUid: String,
    peerName: String,
    bodyText: String,
    expiryMsOverride: Long? = null,
  ): AmKaResult<Unit> {
    val trimmed = bodyText.trim()
    if (trimmed.isEmpty()) return AmKaResult.Error("Message cannot be empty.")

    if (!remotePort.isAvailable) {
      return AmKaResult.Error("Firebase backend is not configured.")
    }
    val localDb =
      runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
        ?: run {
          _missingLocalIdentityUid.value = selfUid
          return AmKaResult.Error("", MissingLocalSignalIdentityException())
        }
    val conversationId = openConversation(selfUid, peerUid, peerName)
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
    localDb.messageDao().upsert(pendingMsg)

    return try {
      val encrypted =
        cryptoMutex.withLock {
          val store =
            getOrOpenStoreLocked(selfUid)
              ?: throw MissingLocalSignalIdentityException()
          if (!signalEngine.hasSession(store, peerUid)) {
            val peerMaterial = remotePort.fetchAndClaimPeerPreKeyMaterial(selfUid, peerUid)
            signalEngine.establishSession(store, peerMaterial)
          }
          val envelope =
            WireMessageEnvelope(
              msgId = messageId,
              senderUid = selfUid,
              text = trimmed,
              sentAtMs = nowMs,
              expiresInMs = ttlMs,
              keyVersion = store.activeKeyVersion,
            )
          signalEngine.encryptEnvelope(store, peerUid, envelope)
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
          )
        )
      }
      AmKaResult.Success(Unit)
    } catch (e: MissingLocalSignalIdentityException) {
      _missingLocalIdentityUid.value = selfUid
      localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
      AmKaResult.Error("", e)
    } catch (e: UntrustedIdentityException) {
      localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
      localDb.conversationDao().updateIdentityChanged(conversationId, true)
      AmKaResult.Error("Peer safety number changed. Confirm the new identity key before sending.", e)
    } catch (e: Exception) {
      localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
      AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "relay/$peerUid/inbox/$messageId", selfUid), e)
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
  ): AmKaResult<Unit> {
    if (rawBytes.isEmpty()) return AmKaResult.Error("Attachment cannot be empty.")
    if (rawBytes.size.toLong() > AttachmentCodec.MAX_ATTACHMENT_BYTES) {
      return AmKaResult.Error("Attachment exceeds the 12 MB encrypted relay limit.")
    }
    if (!remotePort.isAvailable) {
      return AmKaResult.Error("Firebase backend is not configured.")
    }

    val safeName = LocalAttachmentStorage.sanitizeFileName(fileName)
    val safeMime = mimeType.ifBlank { "application/octet-stream" }
    val trimmedCaption = captionText.trim()
    val localDb =
      runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
        ?: run {
          _missingLocalIdentityUid.value = selfUid
          return AmKaResult.Error("", MissingLocalSignalIdentityException())
        }
    val conversationId = openConversation(selfUid, peerUid, peerName)
    val conv = localDb.conversationDao().getConversation(conversationId)
    val ttlMs =
      (expiryMsOverride ?: conv?.defaultExpiryMs ?: ConversationEntity.DEFAULT_EPHEMERAL_MS)
        .coerceIn(ConversationEntity.MIN_SPARK_RELAY_MS, ConversationEntity.MAX_SPARK_RELAY_MS)
    val nowMs = System.currentTimeMillis()
    val messageId = UUID.randomUUID().toString()
    inFlightMediaWriteIds.add(messageId)
    try {
      val savedPath =
        attachmentStorage?.saveAttachmentBytes(
          uid = selfUid,
          messageId = messageId,
          fileName = safeName,
          bytes = rawBytes,
        )

      val pendingMsg =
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
      localDb.messageDao().upsert(pendingMsg)

      return try {
        val chunked = AttachmentCodec.encryptAndChunk(rawBytes)
        val encrypted =
          cryptoMutex.withLock {
            val store =
              getOrOpenStoreLocked(selfUid)
                ?: throw MissingLocalSignalIdentityException()
            if (!signalEngine.hasSession(store, peerUid)) {
              val peerMaterial = remotePort.fetchAndClaimPeerPreKeyMaterial(selfUid, peerUid)
              signalEngine.establishSession(store, peerMaterial)
            }
            val envelope =
              WireMessageEnvelope(
                msgId = messageId,
                senderUid = selfUid,
                text = trimmedCaption,
                sentAtMs = nowMs,
                expiresInMs = ttlMs,
                keyVersion = store.activeKeyVersion,
                attachment =
                  WireAttachmentMetadata(
                    fileName = safeName,
                    mimeType = safeMime,
                    fileSizeBytes = rawBytes.size.toLong(),
                    aesKeyB64 = chunked.aesKeyB64,
                    chunkCount = chunked.chunks.size,
                  ),
              )
            signalEngine.encryptEnvelope(store, peerUid, envelope)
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
          pendingMsg.copy(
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
            )
          )
        }
        AmKaResult.Success(Unit)
      } catch (e: MissingLocalSignalIdentityException) {
        _missingLocalIdentityUid.value = selfUid
        localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
        AmKaResult.Error("", e)
      } catch (e: UntrustedIdentityException) {
        localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
        localDb.conversationDao().updateIdentityChanged(conversationId, true)
        AmKaResult.Error("Peer safety number changed. Confirm the new identity key before sending.", e)
      } catch (e: Exception) {
        localDb.messageDao().upsert(pendingMsg.copy(deliveryStatus = MessageEntity.STATUS_FAILED))
        AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "relay/$peerUid/inbox/$messageId", selfUid), e)
      }
    } finally {
      inFlightMediaWriteIds.remove(messageId)
    }
  }

  fun startSyncForUser(uid: String, scope: CoroutineScope) {
    if (syncUid == uid && syncScopeJob?.isActive == true) return
    stopSync()
    syncUid = uid
    val job = Job()
    syncScopeJob = job
    val childScope = CoroutineScope(scope.coroutineContext + job + Dispatchers.IO)

    if (remotePort.isAvailable) {
      relayReg =
        remotePort.observeReadyRelayInbox(uid) { items ->
          if (items.isEmpty()) return@observeReadyRelayInbox
          childScope.launch {
            for (item in items) {
              processInboundRelayItem(uid, item)
            }
          }
        }

      ackReg =
        remotePort.observeDeliveryAcks(uid) { acks ->
          if (acks.isEmpty()) return@observeDeliveryAcks
          childScope.launch {
            processInboundAcks(uid, acks)
          }
        }
    }

    childScope.launch {
      runCatching { cleanupExpiredMessages(uid, includeOrphanSweep = true) }
      if (remotePort.isAvailable) {
        retryPendingInboundItems(uid, respectBackoff = false)
      }
      var tickCount = 0
      while (true) {
        delay(PENDING_RETRY_POLL_INTERVAL_MS)
        tickCount++
        val runOrphanSweep = tickCount % ORPHAN_SWEEP_EVERY_N_TICKS == 0
        runCatching { cleanupExpiredMessages(uid, includeOrphanSweep = runOrphanSweep) }
        if (remotePort.isAvailable) {
          retryPendingInboundItems(uid, respectBackoff = true)
        }
      }
    }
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

  suspend fun retryPendingInboundNow(uid: String) {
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
  ) {
    val senderUid = item.senderUid
    val messageId = item.messageId.ifBlank { item.docId }
    if (!inFlightInboundIds.add(messageId)) return
    try {
      val localDb =
        runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull()
          ?: run {
            _missingLocalIdentityUid.value = selfUid
            return
          }

      // Idempotency guard if duplicate snapshot arrives after local persistence when relay delete was interrupted.
      if (localDb.messageDao().getMessage(messageId) != null) {
        localDb.pendingInboundDao().deleteById(messageId)
        runCatching { remotePort.deleteRelayMessage(selfUid, item.docId, item.chunkCount) }
        return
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
        return
      }

      val stagedPending: PendingInboundEntity? =
        cryptoMutex.withLock {
          // Re-check inside crypto lock before consuming ratchet state.
          localDb.pendingInboundDao().getById(messageId)?.let { return@withLock it }
          if (localDb.messageDao().getMessage(messageId) != null) {
            runCatching { remotePort.deleteRelayMessage(selfUid, item.docId, item.chunkCount) }
            return@withLock null
          }

          val store =
            getOrOpenStoreLocked(selfUid)
              ?: run {
                _missingLocalIdentityUid.value = selfUid
                return@withLock null
              }

          val decrypted =
            try {
              signalEngine.decryptEnvelope(
                store = store,
                senderUid = senderUid,
                signalMsgType = item.signalMsgType,
                ciphertext = item.ciphertext,
              )
            } catch (_: DuplicateMessageException) {
              val pendingOnDup = localDb.pendingInboundDao().getById(messageId)
              if (pendingOnDup != null) {
                return@withLock pendingOnDup
              }
              // Only delete relay doc if pending_inbound has nothing awaiting completion.
              runCatching { remotePort.deleteRelayMessage(selfUid, item.docId, item.chunkCount) }
              return@withLock null
            } catch (e: Exception) {
              Log.w("AmKaRelay", "Failed decrypting inbound relay message $messageId: ${e.message}")
              return@withLock null
            }

          val env = decrypted.envelope
          if (env.senderUid != senderUid) {
            Log.w("AmKaRelay", "Rejected envelope sender mismatch: ${env.senderUid} != $senderUid")
            return@withLock null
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
              return@withLock null
            }
          }

          val nowMs = System.currentTimeMillis()
          val conversationId = ConversationEntity.canonicalConversationId(selfUid, senderUid)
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
              identityChanged = decrypted.identityChanged,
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
          runCatching { replenishPreKeysIfLowLocked(selfUid, store) }
          localDb.pendingInboundDao().getById(messageId) ?: pending
        }

      if (stagedPending != null) {
        finalizePendingInboundItem(
          selfUid = selfUid,
          localDb = localDb,
          pending = stagedPending,
          relayDocIdOverride = item.docId,
        )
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
          AttachmentCodec.reassembleAndDecrypt(chunks, aesKeyB64)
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

    localDb.withTransaction {
      if (localDb.messageDao().getMessage(messageId) == null) {
        val existingConv = localDb.conversationDao().getConversation(conversationId)
        val peerName =
          existingConv?.peerNameSnapshot?.ifBlank { null }
            ?: localDb.memberDao().getAllMembersOnce().firstOrNull { it.uid == pending.senderUid }
              ?.let { "${it.firstName} ${it.lastName}".trim() }
            ?: pending.senderUid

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

        val unread = (existingConv?.unreadCount ?: 0) + 1
        localDb.conversationDao().upsert(
          ConversationEntity(
            conversationId = conversationId,
            peerUid = pending.senderUid,
            peerNameSnapshot = peerName,
            lastMessagePreview = previewText.take(80),
            lastMessageAtMs = pending.sentAtMs,
            unreadCount = unread,
            peerIdentityChanged = (existingConv?.peerIdentityChanged == true) || pending.identityChanged,
            defaultExpiryMs = existingConv?.defaultExpiryMs ?: ConversationEntity.DEFAULT_EPHEMERAL_MS,
          )
        )
      }
      localDb.pendingInboundDao().deleteById(messageId)
    }

    emitDeliveryAck(
      senderUid = pending.senderUid,
      fromUid = selfUid,
      messageId = messageId,
      ackType = DeliveryAckDoc.ACK_DELIVERED,
    )
    runCatching {
      remotePort.deleteRelayMessage(selfUid, relayDocId, pending.attachmentChunkCount)
    }
    return true
  }

  suspend fun processInboundAcks(
    selfUid: String,
    acks: List<InboundAckItem>,
  ) {
    val localDb = runCatching { databaseProvider.getDatabaseForUser(selfUid) }.getOrNull() ?: return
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
    runCatching { relayReg?.close() }
    relayReg = null
    runCatching { ackReg?.close() }
    ackReg = null
    syncScopeJob?.cancel()
    syncScopeJob = null
    syncUid = null
    storesByUid.clear()
    inFlightInboundIds.clear()
  }

  private suspend fun replenishPreKeysIfLowLocked(
    selfUid: String,
    store: SqlCipherSignalProtocolStore,
  ) {
    if (store.remainingPreKeyCount() >= OTK_REPLENISH_THRESHOLD) return
    val keyVersion = store.activeKeyVersion
    val localDb = databaseProvider.getDatabaseForUser(selfUid)
    val existingMaxId = localDb.signalKeyDao().getAllPreKeys(selfUid).maxOfOrNull { it.keyId } ?: (keyVersion * 100_000)
    val batch =
      signalIdentityManager.generatePreKeyBatch(
        keyVersion = keyVersion,
        startId = existingMaxId + 1,
        count = SignalIdentityManager.DEFAULT_OTK_BATCH_SIZE,
      )
    localDb.signalKeyDao().upsertPreKeys(
      batch.map { otk ->
        SignalPreKeyEntity(
          uid = selfUid,
          keyVersion = keyVersion,
          keyId = otk.keyId,
          recordB64 = otk.serializedRecordB64,
          isUploaded = true,
        )
      }
    )
    batch.forEach { otk ->
      val record = org.signal.libsignal.protocol.state.PreKeyRecord(Base64.decode(otk.serializedRecordB64, Base64.NO_WRAP))
      store.storePreKey(otk.keyId, record)
    }
    runCatching { remotePort.uploadPreKeyBatch(selfUid, keyVersion, batch) }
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
    private const val ORPHAN_SWEEP_EVERY_N_TICKS = 6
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
