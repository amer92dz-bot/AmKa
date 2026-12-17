package com.amka.ubayusuf.data.messaging

import android.content.Context
import android.os.Looper
import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.crypto.GeneratedIdentityBundle
import com.amka.ubayusuf.core.crypto.GeneratedPreKey
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.crypto.SignalMessagingEngine
import com.amka.ubayusuf.core.crypto.SqlCipherSignalProtocolStore
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.CredentialAuthHelper
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.auth.AccountDeletionCoordinator
import com.amka.ubayusuf.data.auth.AccountGatePort
import com.amka.ubayusuf.data.auth.AccountGateState
import com.amka.ubayusuf.data.auth.AuthAndAccountRepository
import com.amka.ubayusuf.data.auth.ContactLookupOutcome
import com.amka.ubayusuf.data.auth.UsernameDirectoryPort
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import com.amka.ubayusuf.data.remote.SecurityAlertDoc
import com.amka.ubayusuf.data.remote.SecurityStateDoc
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.AppViewModel
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ChatRelayAndViewModelResilienceTest {

  private class InMemoryTestKeyWrapping : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        ciphertextB64 = Base64.encodeToString(plaintext, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(5, 6, 7), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  private class FaultInjectableRelayPort : ChatRelayRemotePort {
    override val isAvailable: Boolean = true

    val keyBundles = ConcurrentHashMap<String, KeyBundleDoc>()
    val otks = ConcurrentHashMap<String, MutableMap<Int, String>>()
    val relayBoxes = ConcurrentHashMap<String, MutableMap<String, OutboundRelayUpload>>()
    val ackBoxes = ConcurrentHashMap<String, MutableMap<String, InboundAckItem>>()
    val uploadedPreKeyBatches = CopyOnWriteArrayList<List<GeneratedPreKey>>()

    var preKeyClaimStarted: CompletableDeferred<Unit>? = null
    var preKeyClaimGate: CompletableDeferred<Unit>? = null
    var uploadStarted: CompletableDeferred<Unit>? = null
    var uploadGate: CompletableDeferred<Unit>? = null

    var nextPreKeyClaimError: Throwable? = null
    var nextUploadError: Throwable? = null
    var failNextPreKeyUpload: Boolean = false
    var timeoutNextUpload: Boolean = false

    val inboxAttachCount = AtomicInteger(0)
    val ackAttachCount = AtomicInteger(0)
    private val inboxCallbacks =
      ConcurrentHashMap<String, Pair<(List<InboundRelayItem>) -> Unit, (Throwable) -> Unit>>()
    private val ackCallbacks =
      ConcurrentHashMap<String, Pair<(List<InboundAckItem>) -> Unit, (Throwable) -> Unit>>()

    fun registerUserBundle(uid: String, deviceId: String, bundle: GeneratedIdentityBundle) {
      keyBundles[uid] =
        KeyBundleDoc(
          uid = uid,
          deviceId = deviceId,
          registrationId = bundle.registrationId,
          identityKeyPubB64 = bundle.identityKeyPubB64,
          signedPreKeyId = bundle.signedPreKeyId,
          signedPreKeyPubB64 = bundle.signedPreKeyPubB64,
          signedPreKeySigB64 = bundle.signedPreKeySigB64,
          kyberPreKeyId = bundle.kyberPreKeyId,
          kyberPreKeyPubB64 = bundle.kyberPreKeyPubB64,
          kyberPreKeySigB64 = bundle.kyberPreKeySigB64,
          keyVersion = bundle.keyVersion,
        )
      val map = otks.getOrPut(uid) { ConcurrentHashMap() }
      bundle.oneTimePreKeys.forEach { map[it.keyId] = it.publicKeyB64 }
    }

    fun emitInboxSnapshot(uid: String) {
      val items =
        relayBoxes[uid]?.values?.map {
          InboundRelayItem(
            docId = it.messageId,
            messageId = it.messageId,
            senderUid = it.senderUid,
            recipientUid = it.recipientUid,
            conversationId = it.conversationId,
            senderDeviceId = it.senderDeviceId,
            signalMsgType = it.signalMsgType,
            ciphertext = it.ciphertext,
            expiresAtEpochMs = it.expiresAtEpochMs,
            chunkCount = it.chunkCount,
          )
        }.orEmpty()
      inboxCallbacks[uid]?.first?.invoke(items)
    }

    fun emitInboxError(uid: String, error: Throwable) {
      inboxCallbacks[uid]?.second?.invoke(error)
    }

    fun emitAckSnapshot(uid: String) {
      val items = ackBoxes[uid]?.values?.toList().orEmpty()
      ackCallbacks[uid]?.first?.invoke(items)
    }

    fun emitAckError(uid: String, error: Throwable) {
      ackCallbacks[uid]?.second?.invoke(error)
    }

    override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? = keyBundles[peerUid]

    override suspend fun fetchAndClaimPeerPreKeyMaterial(
      selfUid: String,
      peerUid: String,
    ): PeerPreKeyMaterial {
      preKeyClaimStarted?.complete(Unit)
      preKeyClaimGate?.await()
      nextPreKeyClaimError?.let {
        nextPreKeyClaimError = null
        throw it
      }
      val bundle = keyBundles[peerUid] ?: throw PeerKeyBundleUnavailableException()
      val peerOtks = otks[peerUid]
      val claimedEntry = peerOtks?.entries?.firstOrNull()
      if (claimedEntry != null) {
        peerOtks.remove(claimedEntry.key)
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
        oneTimePreKeyId = claimedEntry?.key,
        oneTimePreKeyPubB64 = claimedEntry?.value,
      )
    }

    override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) {
      uploadStarted?.complete(Unit)
      uploadGate?.await()
      if (timeoutNextUpload) {
        timeoutNextUpload = false
        withTimeout(10L) {
          delay(500L)
        }
      }
      nextUploadError?.let {
        nextUploadError = null
        throw it
      }
      relayBoxes.getOrPut(payload.recipientUid) { ConcurrentHashMap() }[payload.messageId] = payload
    }

    override suspend fun uploadChunkedRelayAttachment(
      payload: OutboundRelayUpload,
      chunks: List<ByteArray>,
    ) = Unit

    override suspend fun downloadRelayChunks(
      recipientUid: String,
      docId: String,
      chunkCount: Int,
    ): List<ByteArray> = emptyList()

    override suspend fun deleteRelayMessage(
      recipientUid: String,
      docId: String,
      chunkCount: Int,
    ) {
      relayBoxes[recipientUid]?.remove(docId)
    }

    override suspend fun sendDeliveryAck(
      senderUid: String,
      fromUid: String,
      messageId: String,
      ackType: String,
    ) {
      val ackId = "${messageId}_${fromUid}_${ackType}"
      ackBoxes.getOrPut(senderUid) { ConcurrentHashMap() }[ackId] =
        InboundAckItem(
          ackId = ackId,
          messageId = messageId,
          fromUid = fromUid,
          toUid = senderUid,
          ackType = ackType,
        )
    }

    override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) {
      ackBoxes[ownerUid]?.remove(ackId)
    }

    override suspend fun uploadPreKeyBatch(
      selfUid: String,
      keyVersion: Int,
      batch: List<GeneratedPreKey>,
    ) {
      if (failNextPreKeyUpload) {
        failNextPreKeyUpload = false
        throw IOException("Simulated OTK upload outage")
      }
      uploadedPreKeyBatches += batch
      val map = otks.getOrPut(selfUid) { ConcurrentHashMap() }
      batch.forEach { map[it.keyId] = it.publicKeyB64 }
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
      inboxAttachCount.incrementAndGet()
      inboxCallbacks[uid] = onItems to onError
      return AutoCloseable { inboxCallbacks.remove(uid) }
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
      ackAttachCount.incrementAndGet()
      ackCallbacks[uid] = onAcks to onError
      return AutoCloseable { ackCallbacks.remove(uid) }
    }

    override suspend fun setTypingState(
      selfUid: String,
      peerUid: String,
      conversationId: String,
      isTyping: Boolean,
    ) = Unit

    override fun observePeerTyping(
      selfUid: String,
      peerUid: String,
      conversationId: String,
    ): Flow<Boolean> = MutableStateFlow(false)
  }

  private class FakeAccountGatePort(
    private val testUid: String,
    private val initialDeviceId: String,
  ) : AccountGatePort {
    override val authUidFlow: Flow<String?> = MutableStateFlow(testUid)
    override fun currentUid(): String = testUid
    override fun currentUserDisplayName(): String = "Alice"
    override fun currentUserEmail(): String = "alice@example.com"

    override fun observeUserDoc(uid: String): Flow<AmKaResult<UserProfileDoc?>> =
      MutableStateFlow(
        AmKaResult.Success(
          UserProfileDoc(
            uid = testUid,
            firstName = "Alice",
            lastName = "Karim",
            username = "alice_k",
            status = UserProfileDoc.STATUS_APPROVED,
          )
        )
      )

    override fun observeSecurityState(uid: String): Flow<AmKaResult<SecurityStateDoc?>> =
      MutableStateFlow(
        AmKaResult.Success(
          SecurityStateDoc(
            uid = testUid,
            bindingSeq = 1L,
            keyVersion = 1L,
            activeDeviceId = initialDeviceId,
            accountDeleted = false,
          )
        )
      )

    override fun observeAdminStatus(uid: String): Flow<Boolean> = MutableStateFlow(false)
    override fun observeUnackedAlerts(uid: String): Flow<List<SecurityAlertDoc>> = MutableStateFlow(emptyList())

    override suspend fun performIdentityAndDeviceReinitialization(
      uid: String,
      localDeviceId: String,
    ): AmKaResult<Unit> = AmKaResult.Success(Unit)

    override suspend fun signOut() = Unit
  }

  private fun createProvider(context: Context, tag: String): AmKaDatabaseProvider {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    val prefs =
      UserPreferencesRepository(
        PreferenceDataStoreFactory.create(
          scope = scope,
          produceFile = { context.filesDir.resolve("${tag}_${System.nanoTime()}.preferences_pb") },
        )
      )
    val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
    return AmKaDatabaseProvider(
      context = context,
      keyManager = keyManager,
      testHelperFactory = FrameworkSQLiteOpenHelperFactory(),
    )
  }

  private suspend fun seedIdentity(
    dbProvider: AmKaDatabaseProvider,
    manager: SignalIdentityManager,
    uid: String,
    deviceId: String,
    otkCount: Int = SignalIdentityManager.DEFAULT_OTK_BATCH_SIZE,
  ): GeneratedIdentityBundle {
    val bundle = manager.generateIdentityAndPreKeys(keyVersion = 1, otkCount = otkCount)
    val db = dbProvider.getDatabaseForUser(uid)
    db.signalKeyDao().upsertIdentity(
      SignalIdentityEntity(
        uid = uid,
        deviceId = deviceId,
        keyVersion = bundle.keyVersion,
        registrationId = bundle.registrationId,
        identityKeyPairB64 = bundle.identityKeyPairB64,
        identityKeyPubB64 = bundle.identityKeyPubB64,
        signedPreKeyId = bundle.signedPreKeyId,
        signedPreKeyRecordB64 = bundle.signedPreKeyRecordB64,
        kyberPreKeyId = bundle.kyberPreKeyId,
        kyberPreKeyRecordB64 = bundle.kyberPreKeyRecordB64,
        createdAtMs = System.currentTimeMillis(),
      )
    )
    db.signalKeyDao().upsertPreKeys(
      bundle.oneTimePreKeys.map {
        SignalPreKeyEntity(
          uid = uid,
          keyVersion = it.keyVersion,
          keyId = it.keyId,
          recordB64 = it.serializedRecordB64,
          isUploaded = true,
        )
      }
    )
    return bundle
  }

  private suspend fun awaitMainCondition(
    timeoutMs: Long = 5_000L,
    condition: () -> Boolean,
  ) {
    withTimeout(timeoutMs) {
      while (!condition()) {
        shadowOf(Looper.getMainLooper()).idle()
        delay(20L)
      }
    }
  }

  @Test
  fun sendingToNewContactFetchesPreKeyOutsideCryptoMutexAndDeliversEndToEnd() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val sparkProvider = FirebaseSparkProvider(context)
    val signalIdentityManager = SignalIdentityManager()
    val remote = FaultInjectableRelayPort()

    val aliceUid = "alice_new_contact"
    val bobUid = "bob_new_contact"
    val aliceDbProvider = createProvider(context, "alice_nc")
    val bobDbProvider = createProvider(context, "bob_nc")

    val aliceBundle = seedIdentity(aliceDbProvider, signalIdentityManager, aliceUid, "dev_alice")
    val bobBundle = seedIdentity(bobDbProvider, signalIdentityManager, bobUid, "dev_bob")
    remote.registerUserBundle(aliceUid, "dev_alice", aliceBundle)
    remote.registerUserBundle(bobUid, "dev_bob", bobBundle)

    val aliceRepo =
      ChatRelayRepository(sparkProvider, aliceDbProvider, signalIdentityManager, SignalMessagingEngine(), remote)
    val bobRepo =
      ChatRelayRepository(sparkProvider, bobDbProvider, signalIdentityManager, SignalMessagingEngine(), remote)

    val claimStarted = CompletableDeferred<Unit>()
    val claimGate = CompletableDeferred<Unit>()
    remote.preKeyClaimStarted = claimStarted
    remote.preKeyClaimGate = claimGate

    val sendDeferred = async(Dispatchers.IO) {
      aliceRepo.sendEncryptedMessage(
        selfUid = aliceUid,
        selfDeviceId = "dev_alice",
        peerUid = bobUid,
        peerName = "Bob",
        bodyText = "Hello brand new contact!",
      )
    }

    withTimeout(5_000L) { claimStarted.await() }

    val safetyInfo = withTimeout(2_000L) {
      aliceRepo.getSafetyNumberInfo(aliceUid, bobUid)
    }
    assertNull(safetyInfo)

    claimGate.complete(Unit)
    val sendResult = withTimeout(5_000L) { sendDeferred.await() }
    assertTrue("Expected send success, got $sendResult", sendResult is AmKaResult.Success)

    val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)
    val aliceMsgs = aliceDbProvider.getDatabaseForUser(aliceUid).messageDao().observeMessages(convId).first()
    assertEquals(1, aliceMsgs.size)
    assertEquals(MessageEntity.STATUS_SENT, aliceMsgs.first().deliveryStatus)

    val relayItems =
      remote.relayBoxes[bobUid]?.values?.map {
        InboundRelayItem(
          docId = it.messageId,
          messageId = it.messageId,
          senderUid = it.senderUid,
          recipientUid = it.recipientUid,
          conversationId = it.conversationId,
          senderDeviceId = it.senderDeviceId,
          signalMsgType = it.signalMsgType,
          ciphertext = it.ciphertext,
          expiresAtEpochMs = it.expiresAtEpochMs,
          chunkCount = it.chunkCount,
        )
      }.orEmpty()
    assertEquals(1, relayItems.size)

    bobRepo.processInboundRelayItem(bobUid, relayItems.first())
    val bobMsgs = bobDbProvider.getDatabaseForUser(bobUid).messageDao().observeMessages(convId).first()
    assertEquals(1, bobMsgs.size)
    assertEquals("Hello brand new contact!", bobMsgs.first().bodyText)
    assertEquals(MessageEntity.STATUS_DELIVERED, bobMsgs.first().deliveryStatus)

    aliceDbProvider.closeSession()
    bobDbProvider.closeSession()
  }

  @Test
  fun sendTimeoutNetworkErrorCancellationAndOrphanStartupLeaveZeroStuckSendingRows() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val sparkProvider = FirebaseSparkProvider(context)
    val signalIdentityManager = SignalIdentityManager()
    val remote = FaultInjectableRelayPort()

    val aliceUid = "alice_stuck"
    val bobUid = "bob_stuck"
    val dbProvider = createProvider(context, "alice_stuck_db")
    val bobDbProvider = createProvider(context, "bob_stuck_db")

    val aliceBundle = seedIdentity(dbProvider, signalIdentityManager, aliceUid, "dev_a")
    val bobBundle = seedIdentity(bobDbProvider, signalIdentityManager, bobUid, "dev_b")
    remote.registerUserBundle(aliceUid, "dev_a", aliceBundle)
    remote.registerUserBundle(bobUid, "dev_b", bobBundle)

    val repo = ChatRelayRepository(sparkProvider, dbProvider, signalIdentityManager, SignalMessagingEngine(), remote)
    val convId = repo.openConversation(aliceUid, bobUid, "Bob")
    val db = dbProvider.getDatabaseForUser(aliceUid)

    // 1. Timeout during relay upload marks STATUS_FAILED (not STATUS_SENDING) and keeps bodyText.
    remote.timeoutNextUpload = true
    val timeoutRes = repo.sendEncryptedMessage(aliceUid, "dev_a", bobUid, "Bob", "Timed out msg")
    assertTrue(timeoutRes is AmKaResult.Error)
    assertTrue((timeoutRes as AmKaResult.Error).cause is TimeoutCancellationException)

    // 2. Peer bundle missing marks STATUS_FAILED and exposes PeerKeyBundleUnavailableException.
    remote.nextPreKeyClaimError = PeerKeyBundleUnavailableException()
    val bundleRes = repo.sendEncryptedMessage(aliceUid, "dev_a", "missing_peer_uid", "Ghost", "Missing bundle")
    assertTrue(bundleRes is AmKaResult.Error)
    assertTrue((bundleRes as AmKaResult.Error).cause is PeerKeyBundleUnavailableException)

    // 3. Coroutine cancellation mid-upload marks STATUS_FAILED under NonCancellable before rethrowing.
    val started = CompletableDeferred<Unit>()
    val gate = CompletableDeferred<Unit>()
    remote.uploadStarted = started
    remote.uploadGate = gate
    val job = launch(Dispatchers.IO) {
      repo.sendEncryptedMessage(aliceUid, "dev_a", bobUid, "Bob", "Cancelled msg")
    }
    withTimeout(5_000L) { started.await() }
    job.cancelAndJoin()
    remote.uploadStarted = null
    remote.uploadGate = null

    val aliceMsgs = db.messageDao().observeMessages(convId).first()
    assertEquals(2, aliceMsgs.size)
    assertTrue(aliceMsgs.all { it.deliveryStatus == MessageEntity.STATUS_FAILED })
    assertEquals(setOf("Timed out msg", "Cancelled msg"), aliceMsgs.map { it.bodyText }.toSet())

    val ghostConvId = ConversationEntity.canonicalConversationId(aliceUid, "missing_peer_uid")
    val ghostMsgs = db.messageDao().observeMessages(ghostConvId).first()
    assertEquals(1, ghostMsgs.size)
    assertEquals(MessageEntity.STATUS_FAILED, ghostMsgs.first().deliveryStatus)

    // 4. Orphaned STATUS_SENDING row left by a hard kill is reconciled on startSyncForUser.
    db.messageDao().upsert(
      MessageEntity(
        messageId = "orphan_sending_id",
        conversationId = convId,
        senderUid = aliceUid,
        recipientUid = bobUid,
        bodyText = "Orphan crash msg",
        deliveryStatus = MessageEntity.STATUS_SENDING,
        sentAtMs = System.currentTimeMillis(),
        expiresAtMs = System.currentTimeMillis() + 60_000L,
        isRead = true,
      )
    )
    repo.startSyncForUser(aliceUid, CoroutineScope(SupervisorJob() + Dispatchers.IO))
    withTimeout(5_000L) {
      while (db.messageDao().getMessage("orphan_sending_id")?.deliveryStatus == MessageEntity.STATUS_SENDING) {
        delay(25L)
      }
    }
    assertEquals(MessageEntity.STATUS_FAILED, db.messageDao().getMessage("orphan_sending_id")?.deliveryStatus)

    repo.stopSync()
    dbProvider.closeSession()
    bobDbProvider.closeSession()
  }

  @Test
  fun listenerErrorDegradesSyncStateAndAutomaticallyRecoversAndDelivers() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val sparkProvider = FirebaseSparkProvider(context)
    val signalIdentityManager = SignalIdentityManager()
    val remote = FaultInjectableRelayPort()

    val aliceUid = "alice_sync"
    val bobUid = "bob_sync"
    val aliceDbProvider = createProvider(context, "alice_sync_db")
    val bobDbProvider = createProvider(context, "bob_sync_db")

    val aliceBundle = seedIdentity(aliceDbProvider, signalIdentityManager, aliceUid, "dev_a")
    val bobBundle = seedIdentity(bobDbProvider, signalIdentityManager, bobUid, "dev_b")
    remote.registerUserBundle(aliceUid, "dev_a", aliceBundle)
    remote.registerUserBundle(bobUid, "dev_b", bobBundle)

    val aliceRepo = ChatRelayRepository(sparkProvider, aliceDbProvider, signalIdentityManager, SignalMessagingEngine(), remote)
    val bobRepo = ChatRelayRepository(sparkProvider, bobDbProvider, signalIdentityManager, SignalMessagingEngine(), remote)

    val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    aliceRepo.startSyncForUser(aliceUid, syncScope)

    withTimeout(5_000L) {
      while (remote.inboxAttachCount.get() < 1 || remote.ackAttachCount.get() < 1) {
        delay(20L)
      }
    }
    assertEquals(SyncHealthStatus.SYNCING, aliceRepo.syncState.value.status)

    remote.emitInboxError(
      aliceUid,
      FirebaseFirestoreException("Transient outage", FirebaseFirestoreException.Code.UNAVAILABLE),
    )

    withTimeout(5_000L) {
      while (aliceRepo.syncState.value.status != SyncHealthStatus.DEGRADED) {
        delay(20L)
      }
    }

    withTimeout(7_000L) {
      while (remote.inboxAttachCount.get() < 2) {
        delay(50L)
      }
    }

    val sendRes = bobRepo.sendEncryptedMessage(bobUid, "dev_b", aliceUid, "Alice", "Recovered after error")
    assertTrue(sendRes is AmKaResult.Success)
    remote.emitInboxSnapshot(aliceUid)

    withTimeout(5_000L) {
      while (aliceRepo.syncState.value.status != SyncHealthStatus.SYNCING) {
        delay(25L)
      }
    }

    val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)
    withTimeout(5_000L) {
      while (aliceDbProvider.getDatabaseForUser(aliceUid).messageDao().observeMessages(convId).first().isEmpty()) {
        delay(25L)
      }
    }
    val aliceMsgs = aliceDbProvider.getDatabaseForUser(aliceUid).messageDao().observeMessages(convId).first()
    assertEquals("Recovered after error", aliceMsgs.first().bodyText)

    bobRepo.startSyncForUser(bobUid, syncScope)
    withTimeout(5_000L) {
      while (remote.ackAttachCount.get() < 2) {
        delay(25L)
      }
    }
    val initialBobAckAttach = remote.ackAttachCount.get()
    remote.emitAckError(
      bobUid,
      FirebaseFirestoreException("Ack channel interrupted", FirebaseFirestoreException.Code.UNAVAILABLE),
    )
    withTimeout(7_000L) {
      while (remote.ackAttachCount.get() <= initialBobAckAttach) {
        delay(50L)
      }
    }
    remote.emitAckSnapshot(bobUid)
    withTimeout(5_000L) {
      val msgDao = bobDbProvider.getDatabaseForUser(bobUid).messageDao()
      while (msgDao.observeMessages(convId).first().firstOrNull()?.deliveryStatus != MessageEntity.STATUS_DELIVERED) {
        delay(25L)
      }
    }

    aliceRepo.stopSync()
    bobRepo.stopSync()
    aliceDbProvider.closeSession()
    bobDbProvider.closeSession()
  }

  @Test
  fun prekeyReplenishmentPersistsUnuploadedAndRetriesOnNextAttempt() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val sparkProvider = FirebaseSparkProvider(context)
    val signalIdentityManager = SignalIdentityManager()
    val remote = FaultInjectableRelayPort()

    val uid = "alice_prekeys"
    val dbProvider = createProvider(context, "alice_prekeys_db")
    seedIdentity(dbProvider, signalIdentityManager, uid, "dev_pk", otkCount = 2)

    val repo = ChatRelayRepository(sparkProvider, dbProvider, signalIdentityManager, SignalMessagingEngine(), remote)
    val dao = dbProvider.getDatabaseForUser(uid).signalKeyDao()

    assertEquals(2, dao.getAllPreKeys(uid).size)
    assertTrue(dao.getPendingUploadPreKeys(uid, 1).isEmpty())

    remote.failNextPreKeyUpload = true
    repo.replenishPreKeysIfNeeded(uid)

    val pendingAfterFailure = dao.getPendingUploadPreKeys(uid, 1)
    assertEquals(SignalIdentityManager.DEFAULT_OTK_BATCH_SIZE, pendingAfterFailure.size)
    assertEquals(0, remote.uploadedPreKeyBatches.size)

    repo.replenishPreKeysIfNeeded(uid)
    assertTrue(dao.getPendingUploadPreKeys(uid, 1).isEmpty())
    assertEquals(1, remote.uploadedPreKeyBatches.size)
    assertEquals(
      pendingAfterFailure.map { it.keyId }.toSet(),
      remote.uploadedPreKeyBatches.first().map { it.keyId }.toSet(),
    )

    dbProvider.closeSession()
  }

  @Test
  fun viewModelGuardsExceptionsRefCountsIsBusyAndReflectsSyncDegradedState() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val uid = "alice_vm"
    val deviceId = "dev_vm"
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    val prefsRepo =
      UserPreferencesRepository(
        PreferenceDataStoreFactory.create(
          scope = scope,
          produceFile = { context.filesDir.resolve("vm_res_${System.nanoTime()}.preferences_pb") },
        )
      )
    prefsRepo.saveDeviceId(uid, deviceId)
    prefsRepo.upsertLocalContact(
      uid,
      LocalContact(
        uid = "bob_vm",
        username = "bob_vm",
        firstName = "Bob",
        lastName = "Test",
      ),
    )

    val keyManager = KeystoreVaultKeyManager(prefsRepo, InMemoryTestKeyWrapping())
    val dbProvider =
      AmKaDatabaseProvider(
        context = context,
        keyManager = keyManager,
        testHelperFactory = FrameworkSQLiteOpenHelperFactory(),
      )
    val signalIdentityManager = SignalIdentityManager()
    val bobDbProvider = createProvider(context, "bob_vm")

    val aliceBundle = seedIdentity(dbProvider, signalIdentityManager, uid, deviceId)
    val bobBundle = seedIdentity(bobDbProvider, signalIdentityManager, "bob_vm", "dev_bob_vm")
    val remote = FaultInjectableRelayPort()
    remote.registerUserBundle(uid, deviceId, aliceBundle)
    remote.registerUserBundle("bob_vm", "dev_bob_vm", bobBundle)

    val sparkProvider = FirebaseSparkProvider(context)
    val credHelper = CredentialAuthHelper(sparkProvider)
    val authRepo =
      AuthAndAccountRepository(
        appContext = context,
        sparkProvider = sparkProvider,
        prefsRepo = prefsRepo,
        databaseProvider = dbProvider,
        signalIdentityManager = signalIdentityManager,
        credentialAuthHelper = credHelper,
        deletionCoordinator =
          AccountDeletionCoordinator(context, sparkProvider, prefsRepo, dbProvider, credHelper),
        usernameDirectoryPort =
          object : UsernameDirectoryPort {
            override suspend fun updateUsername(uid: String, rawNewUsername: String) =
              AmKaResult.Success(rawNewUsername)

            override suspend fun lookupApprovedContactByUsername(
              selfUid: String,
              selfUsername: String?,
              rawTargetUsername: String,
            ) = ContactLookupOutcome.NotFound
          },
        gatePort = FakeAccountGatePort(uid, deviceId),
      )
    val chatRepo = ChatRelayRepository(sparkProvider, dbProvider, signalIdentityManager, SignalMessagingEngine(), remote)
    val viewModel = AppViewModel(prefsRepo = prefsRepo, authRepo = authRepo, chatRepo = chatRepo)
    val uiSubscription = launch { viewModel.uiState.collect {} }

    awaitMainCondition { viewModel.uiState.value.gateState is AccountGateState.Approved }
    awaitMainCondition { remote.inboxAttachCount.get() >= 1 }
    assertFalse(viewModel.uiState.value.isSyncDegraded)

    remote.emitInboxError(
      uid,
      FirebaseFirestoreException("Offline", FirebaseFirestoreException.Code.UNAVAILABLE),
    )
    awaitMainCondition { viewModel.uiState.value.isSyncDegraded }

    viewModel.openConversation(peerUid = "bob_vm", peerName = "Bob Test")
    awaitMainCondition { viewModel.uiState.value.activeConversation != null }

    val send1Started = CompletableDeferred<Unit>()
    val send1Gate = CompletableDeferred<Unit>()
    remote.uploadStarted = send1Started
    remote.uploadGate = send1Gate
    viewModel.sendEncryptedMessage("First concurrent send")
    awaitMainCondition { send1Started.isCompleted }
    assertTrue(viewModel.uiState.value.isBusy)

    remote.uploadStarted = null
    remote.uploadGate = null
    remote.nextUploadError = RuntimeException("Unexpected failure")
    viewModel.sendEncryptedMessage("Failing concurrent send")

    awaitMainCondition {
      viewModel.uiState.value.errorMessageRes != null || viewModel.uiState.value.errorMessage != null
    }
    assertTrue(viewModel.uiState.value.isBusy)

    send1Gate.complete(Unit)
    awaitMainCondition { !viewModel.uiState.value.isBusy }

    viewModel.clearFeedback()
    remote.timeoutNextUpload = true
    viewModel.sendEncryptedMessage("Timeout feedback check")
    awaitMainCondition { viewModel.uiState.value.errorMessageRes == R.string.chat_err_send_timeout }

    uiSubscription.cancel()
    chatRepo.stopSync()
    dbProvider.closeSession()
    bobDbProvider.closeSession()
  }
}
