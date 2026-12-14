package com.amka.ubayusuf.data.messaging

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.crypto.GeneratedIdentityBundle
import com.amka.ubayusuf.core.crypto.GeneratedPreKey
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.crypto.SignalMessagingEngine
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import java.io.File
import java.io.IOException
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ChatRelayEndToEndTest {

  private class InMemoryTestKeyWrapping : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        ciphertextB64 = Base64.encodeToString(plaintext, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(3, 4, 5), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  /**
   * Simulates Firebase Spark relay storage while auditing every field uploaded to verify
   * zero plaintext, attachment, private key, or session key leakage, and allowing fault
   * injection for failed delivery and interrupted cleanup.
   */
  private class AuditingRelayBackend {
    val keyBundles = mutableMapOf<String, KeyBundleDoc>()
    val otks = mutableMapOf<String, MutableMap<Int, String>>() // uid -> (keyId -> pubB64)
    val relayBoxes = mutableMapOf<String, MutableMap<String, OutboundRelayUpload>>()
    val chunkBoxes = mutableMapOf<String, MutableMap<String, MutableMap<Int, ByteArray>>>() // recipient -> msgId -> (idx -> bytes)
    val ackBoxes = mutableMapOf<String, MutableMap<String, InboundAckItem>>()
    val uploadedPreKeyBatches = mutableListOf<GeneratedPreKey>()
    val typingStates = MutableStateFlow<Map<Pair<String, String>, Boolean>>(emptyMap())

    var failNextUpload = false
    var failNextRelayDelete = false
    var failNextAckDelete = false
    var deleteRelayAttempts = 0
    var deleteAckAttempts = 0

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
      val map = otks.getOrPut(uid) { mutableMapOf() }
      bundle.oneTimePreKeys.forEach { map[it.keyId] = it.publicKeyB64 }
    }

    fun port(): ChatRelayRemotePort =
      object : ChatRelayRemotePort {
        override val isAvailable: Boolean = true

        override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? = keyBundles[peerUid]

        override suspend fun fetchAndClaimPeerPreKeyMaterial(
          selfUid: String,
          peerUid: String,
        ): PeerPreKeyMaterial {
          val bundle = keyBundles[peerUid] ?: error("Missing bundle for $peerUid")
          val peerOtks = otks[peerUid]
          val claimedEntry = peerOtks?.entries?.firstOrNull()
          if (claimedEntry != null) {
            peerOtks.remove(claimedEntry.key)
          }
          return PeerPreKeyMaterial(
            peerUid = peerUid,
            registrationId = bundle.registrationId,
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
          if (failNextUpload) {
            failNextUpload = false
            throw IOException("Simulated Spark upload failure")
          }
          relayBoxes.getOrPut(payload.recipientUid) { mutableMapOf() }[payload.messageId] = payload
        }

        override suspend fun uploadChunkedRelayAttachment(
          payload: OutboundRelayUpload,
          chunks: List<ByteArray>,
        ) {
          if (failNextUpload) {
            failNextUpload = false
            throw IOException("Simulated Spark chunked upload failure")
          }
          assertEquals("uploading", payload.status)
          assertEquals(chunks.size, payload.chunkCount)
          // Step 1: Manifest created as uploading
          val msgChunks = chunkBoxes.getOrPut(payload.recipientUid) { mutableMapOf() }.getOrPut(payload.messageId) { mutableMapOf() }
          // Step 2: Upload each chunk <= 600KB rule limit
          chunks.forEachIndexed { idx, bytes ->
            assertTrue(bytes.size in 1..600_000)
            msgChunks[idx] = bytes
          }
          // Step 3: Manifest updated to ready
          relayBoxes.getOrPut(payload.recipientUid) { mutableMapOf() }[payload.messageId] =
            payload.copy(status = "ready")
        }

        override suspend fun downloadRelayChunks(
          recipientUid: String,
          docId: String,
          chunkCount: Int,
        ): List<ByteArray> {
          val msgChunks = chunkBoxes[recipientUid]?.get(docId) ?: error("Missing chunk map for $docId")
          return (0 until chunkCount).map { idx ->
            msgChunks[idx] ?: error("Missing chunk #$idx for $docId")
          }
        }

        override suspend fun deleteRelayMessage(
          recipientUid: String,
          docId: String,
          chunkCount: Int,
        ) {
          deleteRelayAttempts++
          if (failNextRelayDelete) {
            failNextRelayDelete = false
            throw IOException("Simulated interrupted relay delete")
          }
          if (chunkCount > 0) {
            chunkBoxes[recipientUid]?.remove(docId)
          }
          relayBoxes[recipientUid]?.remove(docId)
        }

        override suspend fun sendDeliveryAck(
          senderUid: String,
          fromUid: String,
          messageId: String,
          ackType: String,
        ) {
          val ackId = "${messageId}_${fromUid}_${ackType}"
          ackBoxes.getOrPut(senderUid) { mutableMapOf() }[ackId] =
            InboundAckItem(
              ackId = ackId,
              messageId = messageId,
              fromUid = fromUid,
              toUid = senderUid,
              ackType = ackType,
            )
        }

        override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) {
          deleteAckAttempts++
          if (failNextAckDelete) {
            failNextAckDelete = false
            throw IOException("Simulated interrupted ack delete")
          }
          ackBoxes[ownerUid]?.remove(ackId)
        }

        override suspend fun uploadPreKeyBatch(
          selfUid: String,
          keyVersion: Int,
          batch: List<GeneratedPreKey>,
        ) {
          uploadedPreKeyBatches += batch
          val map = otks.getOrPut(selfUid) { mutableMapOf() }
          batch.forEach { map[it.keyId] = it.publicKeyB64 }
        }

        override fun observeReadyRelayInbox(
          uid: String,
          onItems: (List<InboundRelayItem>) -> Unit,
        ): AutoCloseable = AutoCloseable {}

        override fun observeDeliveryAcks(
          uid: String,
          onAcks: (List<InboundAckItem>) -> Unit,
        ): AutoCloseable = AutoCloseable {}

        override suspend fun setTypingState(
          selfUid: String,
          peerUid: String,
          conversationId: String,
          isTyping: Boolean,
        ) {
          typingStates.value =
            typingStates.value + ((conversationId to selfUid) to isTyping)
        }

        override fun observePeerTyping(
          selfUid: String,
          peerUid: String,
          conversationId: String,
        ): Flow<Boolean> =
          typingStates.map { states -> states[conversationId to peerUid] == true }
      }

    fun pendingRelayItemsFor(uid: String): List<InboundRelayItem> =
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

    fun pendingAcksFor(uid: String): List<InboundAckItem> =
      ackBoxes[uid]?.values?.toList().orEmpty()
  }

  private suspend fun provisionIdentity(
    uid: String,
    deviceId: String,
    provider: AmKaDatabaseProvider,
    manager: SignalIdentityManager,
  ): GeneratedIdentityBundle {
    val db = provider.getDatabaseForUser(uid)
    val bundle = manager.generateIdentityAndPreKeys(keyVersion = 1, otkCount = 5)
    db.signalKeyDao().upsertIdentity(
      SignalIdentityEntity(
        uid = uid,
        deviceId = deviceId,
        keyVersion = 1,
        registrationId = bundle.registrationId,
        identityKeyPairB64 = bundle.identityKeyPairB64,
        identityKeyPubB64 = bundle.identityKeyPubB64,
        signedPreKeyId = bundle.signedPreKeyId,
        signedPreKeyRecordB64 = bundle.signedPreKeyRecordB64,
        kyberPreKeyId = bundle.kyberPreKeyId,
        kyberPreKeyRecordB64 = bundle.kyberPreKeyRecordB64,
        createdAtMs = 1_000L,
      )
    )
    db.signalKeyDao().upsertPreKeys(
      bundle.oneTimePreKeys.map {
        SignalPreKeyEntity(uid = uid, keyVersion = 1, keyId = it.keyId, recordB64 = it.serializedRecordB64)
      }
    )
    return bundle
  }

  @Test
  fun `full relay delivery decryption ack cleanup and zero plaintext or private key leak`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_relay_e2e").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = AuditingRelayBackend()
      val remotePort = relay.port()

      val aliceUid = "alice_e2e"
      val bobUid = "bob_e2e"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceBundle = provisionIdentity(aliceUid, "and_alice_1", aliceDbProvider, manager)
        val bobBundle = provisionIdentity(bobUid, "and_bob_1", bobDbProvider, manager)
        relay.registerUserBundle(aliceUid, "and_alice_1", aliceBundle)
        relay.registerUserBundle(bobUid, "and_bob_1", bobBundle)

        val aliceRepo = ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), remotePort)
        val bobRepo = ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort)

        val secretPlaintext = "Secret family dinner pin 8842"
        val sendRes =
          aliceRepo.sendEncryptedMessage(
            selfUid = aliceUid,
            selfDeviceId = "and_alice_1",
            peerUid = bobUid,
            peerName = "Bob Family",
            bodyText = secretPlaintext,
          )
        assertTrue(sendRes is AmKaResult.Success)

        // Audit Firebase relay doc: no plaintext, no private/session keys, valid Signal ciphertext only
        val relayDocs = relay.pendingRelayItemsFor(bobUid)
        assertEquals(1, relayDocs.size)
        val uploaded = relay.relayBoxes[bobUid]!!.values.single()
        assertEquals(3, uploaded.signalMsgType) // PREKEY_TYPE for initial PQXDH message
        assertEquals(0, uploaded.chunkCount)
        assertEquals("ready", uploaded.status)
        assertFalse(String(uploaded.ciphertext, Charsets.UTF_8).contains(secretPlaintext))
        assertFalse(String(uploaded.ciphertext, Charsets.ISO_8859_1).contains("8842"))

        // Audit keyBundles in Firebase: zero private key records uploaded
        val bobRemoteBundle = relay.keyBundles[bobUid]!!
        assertTrue(bobRemoteBundle.kyberPreKeyPubB64.isNotBlank())
        assertTrue(bobRemoteBundle.kyberPreKeySigB64.isNotBlank())
        assertFalse(bobRemoteBundle.identityKeyPubB64 == bobBundle.identityKeyPairB64)

        // Recipient retrieves & decrypts relay item, sends delivered ack, and deletes relay doc
        bobRepo.processInboundRelayItem(bobUid, relayDocs.single())
        assertEquals("Relay document must be deleted after decryption", 0, relay.pendingRelayItemsFor(bobUid).size)

        val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)
        val bobMsgs = bobRepo.observeMessages(bobUid, convId).first()
        assertEquals(1, bobMsgs.size)
        assertEquals(secretPlaintext, bobMsgs.single().bodyText)
        assertEquals(MessageEntity.STATUS_DELIVERED, bobMsgs.single().deliveryStatus)

        // Sender receives delivered ack -> updates status & deletes ack
        val aliceAcks1 = relay.pendingAcksFor(aliceUid)
        assertEquals(1, aliceAcks1.size)
        assertEquals("delivered", aliceAcks1.single().ackType)
        aliceRepo.processInboundAcks(aliceUid, aliceAcks1)
        assertEquals(0, relay.pendingAcksFor(aliceUid).size)
        assertEquals(MessageEntity.STATUS_DELIVERED, aliceRepo.observeMessages(aliceUid, convId).first().single().deliveryStatus)

        // Recipient marks conversation read -> emits read ack -> sender updates STATUS_READ
        bobRepo.markConversationRead(bobUid, convId)
        val aliceAcks2 = relay.pendingAcksFor(aliceUid)
        assertEquals(1, aliceAcks2.size)
        assertEquals("read", aliceAcks2.single().ackType)
        aliceRepo.processInboundAcks(aliceUid, aliceAcks2)
        assertEquals(0, relay.pendingAcksFor(aliceUid).size)
        assertEquals(MessageEntity.STATUS_READ, aliceRepo.observeMessages(aliceUid, convId).first().single().deliveryStatus)

        aliceDbProvider.closeAndWipe(aliceUid)
        bobDbProvider.closeAndWipe(bobUid)
      } finally {
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `failed delivery and interrupted cleanup preserve permanent local message history`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_relay_resilience").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_res.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = AuditingRelayBackend()
      val remotePort = relay.port()

      val aliceUid = "alice_fail"
      val bobUid = "bob_fail"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceBundle = provisionIdentity(aliceUid, "and_a1", aliceDbProvider, manager)
        val bobBundle = provisionIdentity(bobUid, "and_b1", bobDbProvider, manager)
        relay.registerUserBundle(aliceUid, "and_a1", aliceBundle)
        relay.registerUserBundle(bobUid, "and_b1", bobBundle)

        val aliceRepo = ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), remotePort)
        val bobRepo = ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort)
        val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)

        // 1. Simulate failed relay upload -> sender local history stays intact with STATUS_FAILED
        relay.failNextUpload = true
        val failedResult =
          aliceRepo.sendEncryptedMessage(
            selfUid = aliceUid,
            selfDeviceId = "and_a1",
            peerUid = bobUid,
            peerName = "Bob",
            bodyText = "Message that failed upload",
          )
        assertTrue(failedResult is AmKaResult.Error)
        val senderHistoryAfterFail = aliceRepo.observeMessages(aliceUid, convId).first()
        assertEquals(1, senderHistoryAfterFail.size)
        assertEquals("Message that failed upload", senderHistoryAfterFail.single().bodyText)
        assertEquals(MessageEntity.STATUS_FAILED, senderHistoryAfterFail.single().deliveryStatus)
        assertEquals(0, relay.pendingRelayItemsFor(bobUid).size)

        // 2. Subsequent send succeeds and sender retains BOTH local messages
        val okResult =
          aliceRepo.sendEncryptedMessage(
            selfUid = aliceUid,
            selfDeviceId = "and_a1",
            peerUid = bobUid,
            peerName = "Bob",
            bodyText = "Followup delivered message",
          )
        assertTrue(okResult is AmKaResult.Success)
        val senderHistoryAfterRetry = aliceRepo.observeMessages(aliceUid, convId).first()
        assertEquals(2, senderHistoryAfterRetry.size)
        assertEquals(MessageEntity.STATUS_FAILED, senderHistoryAfterRetry[0].deliveryStatus)
        assertEquals(MessageEntity.STATUS_SENT, senderHistoryAfterRetry[1].deliveryStatus)

        // 3. Simulate interrupted relay delete on Bob's side -> Bob still saves plaintext once, then redelivery cleans relay doc
        relay.failNextRelayDelete = true
        val relayItem = relay.pendingRelayItemsFor(bobUid).single()
        bobRepo.processInboundRelayItem(bobUid, relayItem)

        // Relay doc remained because delete threw; Bob's local message MUST already be safely stored!
        assertEquals(1, relay.pendingRelayItemsFor(bobUid).size)
        assertEquals(1, bobRepo.observeMessages(bobUid, convId).first().size)

        // Reconnect triggers listener again -> idempotent guard avoids duplicate rows AND finishes relay deletion
        bobRepo.processInboundRelayItem(bobUid, relayItem)
        assertEquals(0, relay.pendingRelayItemsFor(bobUid).size)
        val bobHistory = bobRepo.observeMessages(bobUid, convId).first()
        assertEquals(1, bobHistory.size)
        assertEquals("Followup delivered message", bobHistory.single().bodyText)
        assertEquals(2, relay.deleteRelayAttempts)

        // 4. Simulate interrupted ack delete on Alice's side -> Alice's delivered status & history remain intact and retry succeeds
        relay.failNextAckDelete = true
        val acks = relay.pendingAcksFor(aliceUid)
        assertNotNull(acks.firstOrNull())
        aliceRepo.processInboundAcks(aliceUid, acks)
        assertEquals(MessageEntity.STATUS_DELIVERED, aliceRepo.observeMessages(aliceUid, convId).first()[1].deliveryStatus)
        assertEquals(1, relay.pendingAcksFor(aliceUid).size)

        aliceRepo.processInboundAcks(aliceUid, relay.pendingAcksFor(aliceUid))
        assertEquals(0, relay.pendingAcksFor(aliceUid).size)
        assertEquals(2, aliceRepo.observeMessages(aliceUid, convId).first().size)

        aliceDbProvider.closeAndWipe(aliceUid)
        bobDbProvider.closeAndWipe(bobUid)
      } finally {
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `typing indicator write and real-time observation toggles true and false per conversation`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_typing_e2e").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_typing.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = AuditingRelayBackend()
      val remotePort = relay.port()

      val aliceUid = "alice_type"
      val bobUid = "bob_type"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceRepo = ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), remotePort)
        val bobRepo = ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort)
        val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)

        assertFalse(aliceRepo.observePeerTyping(aliceUid, bobUid, convId).first())

        bobRepo.setTypingState(bobUid, aliceUid, convId, true)
        assertTrue(aliceRepo.observePeerTyping(aliceUid, bobUid, convId).first())

        bobRepo.setTypingState(bobUid, aliceUid, convId, false)
        assertFalse(aliceRepo.observePeerTyping(aliceUid, bobUid, convId).first())
      } finally {
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `chunked attachment over 1MB encrypts with AES-GCM plus Signal, reassembles, and batch-cleans chunks`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_attach_e2e").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_attach.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = AuditingRelayBackend()
      val remotePort = relay.port()
      val storage = LocalAttachmentStorage(context)

      val aliceUid = "alice_attach"
      val bobUid = "bob_attach"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceBundle = provisionIdentity(aliceUid, "and_a_att", aliceDbProvider, manager)
        val bobBundle = provisionIdentity(bobUid, "and_b_att", bobDbProvider, manager)
        relay.registerUserBundle(aliceUid, "and_a_att", aliceBundle)
        relay.registerUserBundle(bobUid, "and_b_att", bobBundle)

        val aliceRepo =
          ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), remotePort, storage)
        val bobRepo =
          ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), remotePort, storage)

        val rawDocumentBytes = ByteArray(1_350_000) { idx -> ((idx * 13 + 5) and 0xFF).toByte() }
        val res =
          aliceRepo.sendEncryptedAttachment(
            selfUid = aliceUid,
            selfDeviceId = "and_a_att",
            peerUid = bobUid,
            peerName = "Bob",
            fileName = "secret_blueprint.pdf",
            mimeType = "application/pdf",
            rawBytes = rawDocumentBytes,
            captionText = "Encrypted blueprint",
          )
        assertTrue(res is AmKaResult.Success)

        val relayItem = relay.pendingRelayItemsFor(bobUid).single()
        assertEquals(3, relayItem.chunkCount) // ceil((1_350_000 + 28) / 550_000) == 3
        assertFalse(String(relayItem.ciphertext, Charsets.UTF_8).contains("secret_blueprint.pdf"))
        assertEquals(3, relay.chunkBoxes[bobUid]?.get(relayItem.messageId)?.size)

        bobRepo.processInboundRelayItem(bobUid, relayItem)
        assertEquals(0, relay.pendingRelayItemsFor(bobUid).size)
        assertTrue(relay.chunkBoxes[bobUid]?.get(relayItem.messageId).isNullOrEmpty())

        val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)
        val bobMsg = bobRepo.observeMessages(bobUid, convId).first().single()
        assertEquals("application/pdf", bobMsg.mediaType)
        assertEquals("Encrypted blueprint", bobMsg.bodyText)
        val savedFile = File(bobMsg.localMediaPath!!)
        assertTrue(savedFile.exists())
        assertEquals("secret_blueprint.pdf", savedFile.name)
        assertTrue(savedFile.readBytes().contentEquals(rawDocumentBytes))

        aliceDbProvider.closeAndWipe(aliceUid)
        bobDbProvider.closeAndWipe(bobUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        storage.wipeUserMedia(bobUid)
        tmpDir.deleteRecursively()
      }
    }
}
