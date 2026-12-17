package com.amka.ubayusuf.data.messaging

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.util.Base64
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.crypto.GeneratedIdentityBundle
import com.amka.ubayusuf.core.crypto.GeneratedPreKey
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.crypto.SignalMessagingEngine
import com.amka.ubayusuf.core.crypto.WireMessageEnvelope
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.remote.DeliveryAckDoc
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.notifications.InboundRelayNotificationRunner
import com.amka.ubayusuf.notifications.RelayInboxNotificationPort
import com.amka.ubayusuf.notifications.RelayNotificationMeta
import com.amka.ubayusuf.ui.chat.ChatsTab
import com.amka.ubayusuf.ui.chat.ConversationScreen
import com.amka.ubayusuf.ui.theme.AmKaTheme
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class MessageRequestsFlowAndUiTest {

  @get:Rule val composeRule = createComposeRule()

  private class InMemoryTestKeyWrapping : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        ciphertextB64 = Base64.encodeToString(plaintext, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(7, 8, 9), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  private class TestRelayBackend {
    val keyBundles = mutableMapOf<String, KeyBundleDoc>()
    val otks = mutableMapOf<String, MutableMap<Int, String>>()
    val relayBoxes = mutableMapOf<String, MutableMap<String, OutboundRelayUpload>>()
    val chunkBoxes = mutableMapOf<String, MutableMap<String, MutableMap<Int, ByteArray>>>()
    val ackBoxes = mutableMapOf<String, MutableMap<String, InboundAckItem>>()
    val typingStates = MutableStateFlow<Map<Pair<String, String>, Boolean>>(emptyMap())
    var remainingChunkDownloadFailures = 0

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
          val claimed = otks[peerUid]?.entries?.firstOrNull()
          if (claimed != null) otks[peerUid]?.remove(claimed.key)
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
            oneTimePreKeyId = claimed?.key,
            oneTimePreKeyPubB64 = claimed?.value,
          )
        }

        override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) {
          relayBoxes.getOrPut(payload.recipientUid) { mutableMapOf() }[payload.messageId] = payload
        }

        override suspend fun uploadChunkedRelayAttachment(
          payload: OutboundRelayUpload,
          chunks: List<ByteArray>,
        ) {
          val msgChunks =
            chunkBoxes
              .getOrPut(payload.recipientUid) { mutableMapOf() }
              .getOrPut(payload.messageId) { mutableMapOf() }
          chunks.forEachIndexed { idx, bytes -> msgChunks[idx] = bytes }
          relayBoxes.getOrPut(payload.recipientUid) { mutableMapOf() }[payload.messageId] =
            payload.copy(status = "ready")
        }

        override suspend fun downloadRelayChunks(
          recipientUid: String,
          docId: String,
          chunkCount: Int,
        ): List<ByteArray> {
          if (remainingChunkDownloadFailures > 0) {
            remainingChunkDownloadFailures--
            throw IOException("Transient chunk download failure")
          }
          val msgChunks = chunkBoxes[recipientUid]?.get(docId) ?: error("Missing chunks for $docId")
          return (0 until chunkCount).map { idx -> msgChunks[idx]!! }
        }

        override suspend fun deleteRelayMessage(recipientUid: String, docId: String, chunkCount: Int) {
          if (chunkCount > 0) chunkBoxes[recipientUid]?.remove(docId)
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
            InboundAckItem(ackId, messageId, fromUid, senderUid, ackType)
        }

        override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) {
          ackBoxes[ownerUid]?.remove(ackId)
        }

        override suspend fun uploadPreKeyBatch(
          selfUid: String,
          keyVersion: Int,
          batch: List<GeneratedPreKey>,
        ) {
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
          typingStates.value = typingStates.value + ((conversationId to selfUid) to isTyping)
        }

        override fun observePeerTyping(
          selfUid: String,
          peerUid: String,
          conversationId: String,
        ): Flow<Boolean> = typingStates.map { it[conversationId to peerUid] == true }
      }

    fun pendingRelayItemsFor(uid: String): List<InboundRelayItem> =
      relayBoxes[uid]
        ?.values
        ?.map {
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
        }
        .orEmpty()

    fun pendingAcksFor(uid: String): List<InboundAckItem> = ackBoxes[uid]?.values?.toList().orEmpty()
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
  fun `non-contact inbound lands in incoming_pending without ack leak then accept sends contact_accept and promotes sender`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_req_accept").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = TestRelayBackend()
      val storage = LocalAttachmentStorage(context)

      val aliceUid = "alice_req_1"
      val bobUid = "bob_req_1"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceBundle = provisionIdentity(aliceUid, "dev_alice", aliceDbProvider, manager)
        val bobBundle = provisionIdentity(bobUid, "dev_bob", bobDbProvider, manager)
        relay.registerUserBundle(aliceUid, "dev_alice", aliceBundle)
        relay.registerUserBundle(bobUid, "dev_bob", bobBundle)

        // Alice added Bob as a contact, but Bob has NOT added Alice.
        prefs.upsertLocalContact(
          aliceUid,
          LocalContact(bobUid, "bob_u", "Bob", "Karim"),
        )

        val aliceRepo =
          ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), relay.port(), storage, prefs)
        val bobRepo =
          ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), relay.port(), storage, prefs)

        // Alice prepares added contact conversation -> starts as outgoing_pending because Alice has not heard from Bob.
        val (convId, wasIncoming) = aliceRepo.prepareAddedContactConversation(aliceUid, bobUid, "Bob Karim")
        assertFalse(wasIncoming)
        assertEquals(
          ConversationEntity.REQUEST_OUTGOING_PENDING,
          aliceRepo.observeConversation(aliceUid, convId).first()?.requestStatus,
        )

        // Alice sends E2EE message to Bob.
        val sendRes = aliceRepo.sendEncryptedMessage(aliceUid, "dev_alice", bobUid, "Bob Karim", "Salam Bob!")
        assertTrue(sendRes is AmKaResult.Success)
        assertEquals(
          ConversationEntity.REQUEST_OUTGOING_PENDING,
          aliceRepo.observeConversation(aliceUid, convId).first()?.requestStatus,
        )

        // Bob receives the relay item -> lands in REQUEST_INCOMING_PENDING and MUST NOT send delivered ack.
        val inboundItem = relay.pendingRelayItemsFor(bobUid).single()
        bobRepo.processInboundRelayItem(bobUid, inboundItem)
        assertEquals(0, relay.pendingRelayItemsFor(bobUid).size)
        assertEquals(
          "No delivered ACK may leak before request is accepted",
          0,
          relay.pendingAcksFor(aliceUid).size,
        )

        val bobConvBeforeAccept = bobRepo.observeConversation(bobUid, convId).first()
        assertNotNull(bobConvBeforeAccept)
        assertEquals(ConversationEntity.REQUEST_INCOMING_PENDING, bobConvBeforeAccept?.requestStatus)
        assertEquals(1, bobConvBeforeAccept?.unreadCount)
        assertEquals("Salam Bob!", bobRepo.observeMessages(bobUid, convId).first().single().bodyText)

        // Opening incoming request conversation must NOT mark read or emit READ ack.
        bobRepo.markConversationRead(bobUid, convId)
        assertEquals(1, bobRepo.observeConversation(bobUid, convId).first()?.unreadCount)
        assertFalse(bobRepo.observeMessages(bobUid, convId).first().single().isRead)
        assertEquals(0, relay.pendingAcksFor(aliceUid).size)

        // Bob accepts the message request -> promotes to REQUEST_NONE, marks read, emits READ ack + KIND_CONTACT_ACCEPT.
        val acceptRes = bobRepo.acceptMessageRequest(bobUid, "dev_bob", aliceUid, "Alice Karim")
        assertTrue(acceptRes is AmKaResult.Success)

        val bobConvAfterAccept = bobRepo.observeConversation(bobUid, convId).first()
        assertEquals(ConversationEntity.REQUEST_NONE, bobConvAfterAccept?.requestStatus)
        assertEquals(0, bobConvAfterAccept?.unreadCount)
        assertTrue(bobRepo.observeMessages(bobUid, convId).first().single().isRead)

        // Alice receives ACK_READ -> message upgrades to READ; receives KIND_CONTACT_ACCEPT -> conv promotes to REQUEST_NONE with zero new message.
        val aliceAcks = relay.pendingAcksFor(aliceUid)
        assertEquals(1, aliceAcks.size)
        assertEquals(DeliveryAckDoc.ACK_READ, aliceAcks.single().ackType)
        aliceRepo.processInboundAcks(aliceUid, aliceAcks)
        assertEquals(
          MessageEntity.STATUS_READ,
          aliceRepo.observeMessages(aliceUid, convId).first().single().deliveryStatus,
        )

        val acceptRelay = relay.pendingRelayItemsFor(aliceUid).single()
        assertTrue(acceptRelay.messageId.startsWith("accept_"))
        aliceRepo.processInboundRelayItem(aliceUid, acceptRelay)
        assertEquals(0, relay.pendingRelayItemsFor(aliceUid).size)
        assertEquals(
          ConversationEntity.REQUEST_NONE,
          aliceRepo.observeConversation(aliceUid, convId).first()?.requestStatus,
        )
        assertEquals(
          "contact_accept must not create a spurious chat message",
          1,
          aliceRepo.observeMessages(aliceUid, convId).first().size,
        )

        aliceDbProvider.closeAndWipe(aliceUid)
        bobDbProvider.closeAndWipe(bobUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        storage.wipeUserMedia(bobUid)
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `unsolicited contact_accept from stranger cannot create accepted thread, while normal reply promotes outgoing_pending`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_req_stranger").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val engine = SignalMessagingEngine()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = TestRelayBackend()
      val storage = LocalAttachmentStorage(context)

      val aliceUid = "alice_req_2"
      val bobUid = "bob_req_2"
      val strangerUid = "stranger_req_2"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val strangerDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceBundle = provisionIdentity(aliceUid, "dev_alice", aliceDbProvider, manager)
        val bobBundle = provisionIdentity(bobUid, "dev_bob", bobDbProvider, manager)
        val strangerBundle = provisionIdentity(strangerUid, "dev_str", strangerDbProvider, manager)
        relay.registerUserBundle(aliceUid, "dev_alice", aliceBundle)
        relay.registerUserBundle(bobUid, "dev_bob", bobBundle)
        relay.registerUserBundle(strangerUid, "dev_str", strangerBundle)

        val aliceRepo =
          ChatRelayRepository(sparkProvider, aliceDbProvider, manager, engine, relay.port(), storage, prefs)
        val bobRepo =
          ChatRelayRepository(sparkProvider, bobDbProvider, manager, engine, relay.port(), storage, prefs)

        // Stranger crafts an encrypted KIND_CONTACT_ACCEPT toward Alice without Alice having requested/added Stranger.
        val strangerStore =
          com.amka.ubayusuf.core.crypto.SqlCipherSignalProtocolStore.openForUser(strangerUid, strangerDbProvider)!!
        val aliceMaterial = relay.port().fetchAndClaimPeerPreKeyMaterial(strangerUid, aliceUid)
        engine.establishSession(strangerStore, aliceMaterial)
        val spoofed =
          engine.encryptEnvelope(
            strangerStore,
            aliceUid,
            WireMessageEnvelope(
              msgId = "accept_spoof",
              senderUid = strangerUid,
              text = "",
              sentAtMs = 5_000L,
              expiresInMs = ConversationEntity.MIN_SPARK_RELAY_MS,
              keyVersion = 1,
              kind = WireMessageEnvelope.KIND_CONTACT_ACCEPT,
            ),
          )
        aliceRepo.processInboundRelayItem(
          aliceUid,
          InboundRelayItem(
            docId = "accept_spoof",
            messageId = "accept_spoof",
            senderUid = strangerUid,
            recipientUid = aliceUid,
            conversationId = ConversationEntity.canonicalConversationId(aliceUid, strangerUid),
            senderDeviceId = "dev_str",
            signalMsgType = spoofed.signalMsgType,
            ciphertext = spoofed.ciphertext,
            expiresAtEpochMs = System.currentTimeMillis() + 120_000L,
          ),
        )
        assertNull(
          "Unsolicited KIND_CONTACT_ACCEPT from stranger must be ignored",
          aliceRepo.observeConversation(
            aliceUid,
            ConversationEntity.canonicalConversationId(aliceUid, strangerUid),
          ).first(),
        )

        // Normal reply flow: Alice adds Bob (no contact_accept needed if Bob just replies cleanly).
        prefs.upsertLocalContact(aliceUid, LocalContact(bobUid, "bob_u", "Bob", "Karim"))
        val (convId, _) = aliceRepo.prepareAddedContactConversation(aliceUid, bobUid, "Bob Karim")
        assertEquals(
          ConversationEntity.REQUEST_OUTGOING_PENDING,
          aliceRepo.observeConversation(aliceUid, convId).first()?.requestStatus,
        )

        assertTrue(bobRepo.sendEncryptedMessage(bobUid, "dev_bob", aliceUid, "Alice", "Hey back!") is AmKaResult.Success)
        val replyItem = relay.pendingRelayItemsFor(aliceUid).single()
        aliceRepo.processInboundRelayItem(aliceUid, replyItem)
        assertEquals(
          ConversationEntity.REQUEST_NONE,
          aliceRepo.observeConversation(aliceUid, convId).first()?.requestStatus,
        )

        aliceDbProvider.closeAndWipe(aliceUid)
        bobDbProvider.closeAndWipe(bobUid)
        strangerDbProvider.closeAndWipe(strangerUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        storage.wipeUserMedia(bobUid)
        storage.wipeUserMedia(strangerUid)
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `decline wipes messages pending_inbound attachment and suppresses future messages until re-added`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_req_decline").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val manager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val relay = TestRelayBackend()
      val storage = LocalAttachmentStorage(context)

      val aliceUid = "alice_req_3"
      val bobUid = "bob_req_3"
      val aliceDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobDbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        val aliceBundle = provisionIdentity(aliceUid, "dev_alice", aliceDbProvider, manager)
        val bobBundle = provisionIdentity(bobUid, "dev_bob", bobDbProvider, manager)
        relay.registerUserBundle(aliceUid, "dev_alice", aliceBundle)
        relay.registerUserBundle(bobUid, "dev_bob", bobBundle)

        prefs.upsertLocalContact(aliceUid, LocalContact(bobUid, "bob_u", "Bob", "Karim"))
        val aliceRepo =
          ChatRelayRepository(sparkProvider, aliceDbProvider, manager, SignalMessagingEngine(), relay.port(), storage, prefs)
        val bobRepo =
          ChatRelayRepository(sparkProvider, bobDbProvider, manager, SignalMessagingEngine(), relay.port(), storage, prefs)

        // 1. Alice sends attachment request to Bob -> simulate chunk failure first so B01 pending_inbound recovery is also verified.
        val bytes = ByteArray(1024) { (it and 0xFF).toByte() }
        assertTrue(
          aliceRepo.sendEncryptedAttachment(
            aliceUid,
            "dev_alice",
            bobUid,
            "Bob",
            "intro.jpg",
            "image/jpeg",
            bytes,
            "Photo from Alice",
          ) is AmKaResult.Success
        )

        val firstItem = relay.pendingRelayItemsFor(bobUid).single()
        relay.remainingChunkDownloadFailures = 1
        bobRepo.processInboundRelayItem(bobUid, firstItem)
        val bobDb = bobDbProvider.getDatabaseForUser(bobUid)
        assertNotNull(bobDb.pendingInboundDao().getById(firstItem.messageId))
        assertEquals(0, relay.pendingAcksFor(aliceUid).size)

        // Retry recovers pending_inbound attachment into REQUEST_INCOMING_PENDING with zero delivered ack.
        bobRepo.retryPendingInboundNow(bobUid)
        assertEquals(0, relay.pendingAcksFor(aliceUid).size)
        val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)
        assertEquals(ConversationEntity.REQUEST_INCOMING_PENDING, bobRepo.observeConversation(bobUid, convId).first()?.requestStatus)
        val bobMsg = bobRepo.observeMessages(bobUid, convId).first().single()
        val mediaFile = File(bobMsg.localMediaPath!!)
        assertTrue(mediaFile.exists())

        // 2. Bob declines the request -> wipes conversation, messages, pending_inbound, and media file; records declinedPeerUid.
        bobRepo.declineMessageRequest(bobUid, aliceUid)
        assertNull(bobRepo.observeConversation(bobUid, convId).first())
        assertTrue(bobRepo.observeMessages(bobUid, convId).first().isEmpty())
        assertTrue(bobDb.pendingInboundDao().getPendingForRecipient(bobUid).isEmpty())
        assertFalse("Attachment file must be deleted on decline", mediaFile.exists())
        assertTrue(prefs.getDeclinedPeerUids(bobUid).contains(aliceUid))

        // 3. Subsequent message from Alice is silently dropped while advancing ratchet & cleaning relay doc.
        assertTrue(aliceRepo.sendEncryptedMessage(aliceUid, "dev_alice", bobUid, "Bob", "Follow-up after decline") is AmKaResult.Success)
        val followup = relay.pendingRelayItemsFor(bobUid).single()
        bobRepo.processInboundRelayItem(bobUid, followup)
        assertEquals(0, relay.pendingRelayItemsFor(bobUid).size)
        assertNull(bobRepo.observeConversation(bobUid, convId).first())
        assertTrue(bobRepo.observeMessages(bobUid, convId).first().isEmpty())

        // 4. If Bob later explicitly adds Alice via contact search, prepareAddedContactConversation clears declined state.
        prefs.upsertLocalContact(bobUid, LocalContact(aliceUid, "alice_u", "Alice", "Karim"))
        val (_, wasIncoming) = bobRepo.prepareAddedContactConversation(bobUid, aliceUid, "Alice Karim")
        assertFalse(wasIncoming)
        assertFalse(prefs.getDeclinedPeerUids(bobUid).contains(aliceUid))
        assertEquals(ConversationEntity.REQUEST_OUTGOING_PENDING, bobRepo.observeConversation(bobUid, convId).first()?.requestStatus)

        aliceDbProvider.closeAndWipe(aliceUid)
        bobDbProvider.closeAndWipe(bobUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        storage.wipeUserMedia(bobUid)
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `notification runner distinguishes incoming message requests and skips declined peers and accept packets`() =
    runTest {
      val app = ApplicationProvider.getApplicationContext<Application>()
      val notificationManager = app.getSystemService(NotificationManager::class.java)
      notificationManager.cancelAll()
      Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
      Shadows.shadowOf(notificationManager).setNotificationsEnabled(true)

      val tmpDir = createTempDirectory("amka_req_notif").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_notif.preferences_pb") })
        )

      try {
        prefs.upsertLocalContact("alice", LocalContact("friend_1", "friend", "Friend", "One"))
        prefs.addDeclinedPeerUid("alice", "declined_stranger")

        val port =
          object : RelayInboxNotificationPort {
            var items =
              listOf(
                RelayNotificationMeta("accept_ctrl_1", 10L, "friend_1"),
                RelayNotificationMeta("msg_declined", 20L, "declined_stranger"),
                RelayNotificationMeta("msg_request_1", 30L, "new_stranger"),
              )

            override suspend fun fetchReadyMessageMeta(uid: String, limit: Int): List<RelayNotificationMeta> =
              items.take(limit)
          }

        val runner =
          InboundRelayNotificationRunner(
            context = app,
            isAppForeground = { false },
            currentUidProvider = { "alice" },
            inboxPort = port,
            prefsRepo = prefs,
          )

        assertEquals(ListenableWorker.Result.success(), runner.execute())
        val posted = Shadows.shadowOf(notificationManager).allNotifications
        assertEquals(1, posted.size)
        assertEquals(
          app.getString(R.string.notif_new_request_body),
          posted.first().extras.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
        )
        notificationManager.cancelAll()

        // Multiple requests post plural request notification copy without leaking UIDs.
        port.items =
          listOf(
            RelayNotificationMeta("msg_request_2", 40L, "stranger_2"),
            RelayNotificationMeta("msg_request_3", 50L, "stranger_3"),
          )
        assertEquals(ListenableWorker.Result.success(), runner.execute())
        val postedPlural = Shadows.shadowOf(notificationManager).allNotifications
        assertEquals(1, postedPlural.size)
        assertEquals(
          app.getString(R.string.notif_new_requests_body, 2),
          postedPlural.first().extras.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
        )
      } finally {
        notificationManager.cancelAll()
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `ChatsTab displays Message Requests entry row badge sheet without online dot and outgoing pending badge`() {
    var openedUid: String? = null
    val incomingRequest =
      ConversationEntity(
        conversationId = "alice_stranger",
        peerUid = "stranger_1",
        peerNameSnapshot = "Omar Hassan",
        lastMessagePreview = "Salam, can we connect?",
        lastMessageAtMs = 1_700_000_000_000L,
        unreadCount = 2,
        requestStatus = ConversationEntity.REQUEST_INCOMING_PENDING,
      )
    val outgoingPendingConv =
      ConversationEntity(
        conversationId = "alice_bob",
        peerUid = "bob_1",
        peerNameSnapshot = "Bob Karim",
        lastMessagePreview = "Waiting on reply",
        lastMessageAtMs = 1_700_000_001_000L,
        unreadCount = 0,
        requestStatus = ConversationEntity.REQUEST_OUTGOING_PENDING,
      )
    val strangerOverview =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "stranger_1",
            firstName = "Omar",
            lastName = "Hassan",
            username = "omar_h",
            status = UserProfileDoc.STATUS_APPROVED,
            hideOnlineStatus = false,
          ),
        isOnline = true,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          ChatsTab(
            isLocalVaultReady = true,
            conversations = listOf(outgoingPendingConv),
            messageRequests = listOf(incomingRequest),
            familyOverviews = listOf(strangerOverview),
            ownUsername = "alice_k",
            onOpenChatWithMember = { uid, _ -> openedUid = uid },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("chats_message_requests_row").assertIsDisplayed()
    composeRule.onNodeWithTag("chats_message_requests_badge", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithTag("conversation_pending_badge_bob_1", useUnmergedTree = true).assertIsDisplayed()
    // Incoming request must not appear directly in normal chats list
    composeRule.onNodeWithTag("conversation_row_stranger_1").assertDoesNotExist()

    // Open Message Requests sheet and verify request row appears without online status dot
    composeRule.onNodeWithTag("chats_message_requests_row").performClick()
    composeRule.mainClock.advanceTimeBy(600L)
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("message_requests_sheet").assertIsDisplayed()
    composeRule.onNodeWithTag("message_request_row_stranger_1").assertIsDisplayed()
    composeRule.onNodeWithTag("chats_online_dot_stranger_1").assertDoesNotExist()

    composeRule.onNodeWithTag("message_request_row_stranger_1").performClick()
    composeRule.waitForIdle()
    assertEquals("stranger_1", openedUid)
  }

  @Test
  fun `ConversationScreen masks presence shows Accept Decline Block action bar and block confirmation dialog including Arabic Dark RTL`() {
    var acceptCount = 0
    var declineCount = 0
    var blockCount = 0
    var currentStatus = androidx.compose.runtime.mutableStateOf(ConversationEntity.REQUEST_INCOMING_PENDING)
    var currentLang = androidx.compose.runtime.mutableStateOf(AppLanguage.ENGLISH)
    var currentTheme = androidx.compose.runtime.mutableStateOf(ThemeMode.LIGHT)

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = currentLang.value) { locale ->
        AmKaTheme(themeMode = currentTheme.value, isArabic = locale.isArabic) {
          ConversationScreen(
            selfUid = "alice",
            peerName = "Omar Hassan",
            conversation =
              ConversationEntity(
                conversationId = "alice_stranger",
                peerUid = "stranger_1",
                peerNameSnapshot = "Omar Hassan",
                requestStatus = currentStatus.value,
              ),
            messages =
              listOf(
                MessageEntity(
                  messageId = "m1",
                  conversationId = "alice_stranger",
                  senderUid = "stranger_1",
                  recipientUid = "alice",
                  bodyText = "Hello from Omar",
                  deliveryStatus = MessageEntity.STATUS_DELIVERED,
                  sentAtMs = 1_700_000_000_000L,
                  expiresAtMs = 1_700_600_000_000L,
                )
              ),
            safetyNumberInfo = null,
            isBusy = false,
            errorMessage = null,
            onBack = {},
            onSendMessage = {},
            onSelectExpiryMs = {},
            onOpenSafetyDialog = {},
            onAcceptOrVerifyIdentity = {},
            onClearFeedback = {},
            peerUid = "stranger_1",
            peerIsOnline = true,
            isPeerTyping = true,
            onAcceptRequest = { acceptCount++ },
            onDeclineRequest = { declineCount++ },
            onBlockRequest = { blockCount++ },
          )
        }
      }
    }

    composeRule.waitForIdle()
    // Presence & typing masked, request banner + action bar shown, composer hidden
    composeRule.onNodeWithTag("conversation_peer_online_dot").assertDoesNotExist()
    composeRule.onNodeWithText("Online").assertDoesNotExist()
    composeRule.onNodeWithText("Typing…").assertDoesNotExist()
    composeRule.onNodeWithTag("conversation_request_banner").assertIsDisplayed()
    composeRule.onNodeWithTag("conversation_request_action_bar").assertIsDisplayed()
    composeRule.onNodeWithTag("conversation_composer_bar").assertDoesNotExist()
    composeRule.onNodeWithTag("request_accept_button").assertIsDisplayed()
    composeRule.onNodeWithTag("request_decline_button").assertIsDisplayed()
    composeRule.onNodeWithTag("request_block_button").assertIsDisplayed()

    composeRule.onNodeWithTag("request_accept_button").performClick()
    composeRule.onNodeWithTag("request_decline_button").performClick()
    assertEquals(1, acceptCount)
    assertEquals(1, declineCount)

    // Block opens confirmation dialog first
    composeRule.onNodeWithTag("request_block_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("request_block_confirm_dialog").assertIsDisplayed()
    composeRule.onNodeWithTag("request_block_confirm_button").performClick()
    composeRule.waitForIdle()
    assertEquals(1, blockCount)

    // Switch to Arabic + Dark theme RTL and verify localized incoming request controls
    currentLang.value = AppLanguage.ARABIC
    currentTheme.value = ThemeMode.DARK
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("conversation_request_banner").assertIsDisplayed()
    composeRule.onNodeWithTag("request_accept_button").assertIsDisplayed()

    // Switch to outgoing_pending -> shows outgoing pending banner and composer bar
    currentStatus.value = ConversationEntity.REQUEST_OUTGOING_PENDING
    currentLang.value = AppLanguage.ENGLISH
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("conversation_outgoing_pending_banner").assertIsDisplayed()
    composeRule.onNodeWithTag("conversation_composer_bar").assertIsDisplayed()
    composeRule.onNodeWithTag("conversation_request_action_bar").assertDoesNotExist()
  }
}
