package com.amka.ubayusuf.data.messaging

import android.app.Application
import android.util.Base64
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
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
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import com.amka.ubayusuf.ui.chat.ConversationScreen
import com.amka.ubayusuf.ui.theme.AmKaTheme
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class MessageEditDeleteTest {

  @get:Rule val tempFolder = TemporaryFolder()
  @get:Rule val composeRule = createComposeRule()

  private lateinit var app: Application
  private lateinit var dataStoreScope: CoroutineScope
  private lateinit var prefsRepo: UserPreferencesRepository
  private lateinit var storage: LocalAttachmentStorage
  private lateinit var idMgr: SignalIdentityManager

  @Before
  fun setUp() {
    app = ApplicationProvider.getApplicationContext()
    dataStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val dataStore =
      PreferenceDataStoreFactory.create(
        scope = dataStoreScope,
        produceFile = { File(tempFolder.root, "edit_delete_prefs.preferences_pb") },
      )
    prefsRepo = UserPreferencesRepository(dataStore)
    storage = LocalAttachmentStorage(app)
    idMgr = SignalIdentityManager()
  }

  @After
  fun tearDown() {
    dataStoreScope.cancel()
  }

  private suspend fun seedUser(
    provider: AmKaDatabaseProvider,
    uid: String,
    deviceId: String,
  ): PeerPreKeyMaterial {
    val generated = idMgr.generateIdentityAndPreKeys(keyVersion = 1, otkCount = 2)
    val db = provider.getDatabaseForUser(uid)
    db.signalKeyDao().upsertIdentity(
      SignalIdentityEntity(
        uid = uid,
        deviceId = deviceId,
        keyVersion = 1,
        registrationId = generated.registrationId,
        identityKeyPairB64 = generated.identityKeyPairB64,
        identityKeyPubB64 = generated.identityKeyPubB64,
        signedPreKeyId = generated.signedPreKeyId,
        signedPreKeyRecordB64 = generated.signedPreKeyRecordB64,
        kyberPreKeyId = generated.kyberPreKeyId,
        kyberPreKeyRecordB64 = generated.kyberPreKeyRecordB64,
        createdAtMs = System.currentTimeMillis(),
      )
    )
    return PeerPreKeyMaterial(
      peerUid = uid,
      registrationId = generated.registrationId,
      identityKeyPubB64 = generated.identityKeyPubB64,
      signedPreKeyId = generated.signedPreKeyId,
      signedPreKeyPubB64 = generated.signedPreKeyPubB64,
      signedPreKeySigB64 = generated.signedPreKeySigB64,
      kyberPreKeyId = generated.kyberPreKeyId,
      kyberPreKeyPubB64 = generated.kyberPreKeyPubB64,
      kyberPreKeySigB64 = generated.kyberPreKeySigB64,
    )
  }

  @Test
  fun `edit flow updates sender locally, sends KIND_EDIT_MESSAGE, receiver applies edit, and rejects incoming edit`() =
    runBlocking {
      val aliceProvider = AmKaDatabaseProvider(app, KeystoreVaultKeyManager(prefsRepo, InMemoryKeyWrapping()), FrameworkSQLiteOpenHelperFactory())
      val bobProvider = AmKaDatabaseProvider(app, KeystoreVaultKeyManager(prefsRepo, InMemoryKeyWrapping()), FrameworkSQLiteOpenHelperFactory())
      val aliceMaterial = seedUser(aliceProvider, "uid_alice", "dev_a")
      val bobMaterial = seedUser(bobProvider, "uid_bob", "dev_b")
      prefsRepo.upsertLocalContact("uid_alice", LocalContact(uid = "uid_bob", username = "bob", firstName = "Bob", lastName = "B"))
      prefsRepo.upsertLocalContact("uid_bob", LocalContact(uid = "uid_alice", username = "alice", firstName = "Alice", lastName = "A"))

      val aliceUploads = CopyOnWriteArrayList<OutboundRelayUpload>()
      val aliceRepo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(app),
          databaseProvider = aliceProvider,
          signalIdentityManager = idMgr,
          remotePort = FakeRelayPort(mapOf("uid_bob" to bobMaterial)) { aliceUploads.add(it) },
          prefsRepo = prefsRepo,
          attachmentStorage = storage,
        )
      val bobRepo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(app),
          databaseProvider = bobProvider,
          signalIdentityManager = idMgr,
          remotePort = FakeRelayPort(mapOf("uid_alice" to aliceMaterial)),
          prefsRepo = prefsRepo,
          attachmentStorage = storage,
        )

      try {
        // Alice sends original message -> Bob receives it
        assertTrue(aliceRepo.sendEncryptedMessage("uid_alice", "dev_a", "uid_bob", "Bob", "Original text") is AmKaResult.Success)
        val sentUpload = aliceUploads.removeAt(0)
        val convId = ConversationEntity.canonicalConversationId("uid_alice", "uid_bob")
        bobRepo.processInboundRelayItem("uid_bob", sentUpload.toInbound())

        val msgId = sentUpload.messageId
        assertEquals("Original text", bobProvider.getDatabaseForUser("uid_bob").messageDao().getMessage(msgId)?.bodyText)

        // Alice edits her message
        val editRes = aliceRepo.editMessage("uid_alice", "dev_a", msgId, "Updated text")
        assertTrue(editRes is AmKaResult.Success)
        val aliceDb = aliceProvider.getDatabaseForUser("uid_alice")
        val aliceMsg = aliceDb.messageDao().getMessage(msgId)!!
        assertEquals("Updated text", aliceMsg.bodyText)
        assertNotNull(aliceMsg.editedAtMs)
        assertEquals("Updated text", aliceDb.conversationDao().getConversation(convId)?.lastMessagePreview)

        // Relay edit envelope must be encrypted (no plaintext)
        assertEquals(1, aliceUploads.size)
        val editUpload = aliceUploads.removeAt(0)
        assertFalse(String(editUpload.ciphertext, Charsets.UTF_8).contains("Updated text"))

        // Bob decrypts & applies KIND_EDIT_MESSAGE
        bobRepo.processInboundRelayItem("uid_bob", editUpload.toInbound())
        val bobDb = bobProvider.getDatabaseForUser("uid_bob")
        val bobMsg = bobDb.messageDao().getMessage(msgId)!!
        assertEquals("Updated text", bobMsg.bodyText)
        assertNotNull(bobMsg.editedAtMs)
        assertEquals("Updated text", bobDb.conversationDao().getConversation(convId)?.lastMessagePreview)
        // Control envelope must NOT create an extra chat row
        assertEquals(1, bobDb.messageDao().getAllMessagesOnce().size)

        // Bob cannot edit Alice's incoming message
        val bobEditAttempt = bobRepo.editMessage("uid_bob", "dev_b", msgId, "Tampered")
        assertTrue(bobEditAttempt is AmKaResult.Error)
        assertEquals("Updated text", bobDb.messageDao().getMessage(msgId)?.bodyText)
      } finally {
        aliceProvider.closeSession()
        bobProvider.closeSession()
      }
    }

  @Test
  fun `delete for me removes row, deletes unreferenced media only, and recomputes conversation summary`() =
    runBlocking {
      val dbProvider = AmKaDatabaseProvider(app, KeystoreVaultKeyManager(prefsRepo, InMemoryKeyWrapping()), FrameworkSQLiteOpenHelperFactory())
      val db = dbProvider.getDatabaseForUser("uid_alice")
      val repo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(app),
          databaseProvider = dbProvider,
          signalIdentityManager = idMgr,
          remotePort = FakeRelayPort(),
          prefsRepo = prefsRepo,
          attachmentStorage = storage,
        )
      try {
        val convId = ConversationEntity.canonicalConversationId("uid_alice", "uid_bob")
        val now = System.currentTimeMillis()
        val mediaPath = storage.saveAttachmentBytes("uid_alice", "m1", "doc.txt", "secret bytes".toByteArray())
        val mediaFile = File(mediaPath)
        assertTrue(mediaFile.exists())

        db.conversationDao().upsert(
          ConversationEntity(
            conversationId = convId,
            peerUid = "uid_bob",
            peerNameSnapshot = "Bob",
            lastMessagePreview = "Latest",
            lastMessageAtMs = now + 1000L,
            requestStatus = ConversationEntity.REQUEST_INCOMING_PENDING,
            unreadCount = 1,
          )
        )
        db.messageDao().upsert(
          MessageEntity(
            messageId = "m1",
            conversationId = convId,
            senderUid = "uid_bob",
            recipientUid = "uid_alice",
            bodyText = "Earlier",
            mediaType = "text/plain",
            localMediaPath = mediaFile.absolutePath,
            deliveryStatus = MessageEntity.STATUS_DELIVERED,
            sentAtMs = now,
            expiresAtMs = now + 60_000L,
            isRead = true,
          )
        )
        db.messageDao().upsert(
          MessageEntity(
            messageId = "m2",
            conversationId = convId,
            senderUid = "uid_bob",
            recipientUid = "uid_alice",
            bodyText = "Latest",
            deliveryStatus = MessageEntity.STATUS_DELIVERED,
            sentAtMs = now + 1000L,
            expiresAtMs = now + 60_000L,
            isRead = false,
          )
        )

        // Delete m2 (allowed even for REQUEST_INCOMING_PENDING)
        assertTrue(repo.deleteMessageForMe("uid_alice", "m2") is AmKaResult.Success)
        assertNull(db.messageDao().getMessage("m2"))
        val afterM2 = db.conversationDao().getConversation(convId)!!
        assertEquals("Earlier", afterM2.lastMessagePreview)
        assertEquals(now, afterM2.lastMessageAtMs)
        assertEquals(0, afterM2.unreadCount)

        // Delete m1 -> unreferenced media file must be deleted & summary cleared
        assertTrue(repo.deleteMessageForMe("uid_alice", "m1") is AmKaResult.Success)
        assertNull(db.messageDao().getMessage("m1"))
        assertFalse(mediaFile.exists())
        val afterM1 = db.conversationDao().getConversation(convId)!!
        assertEquals("", afterM1.lastMessagePreview)
        assertEquals(0L, afterM1.lastMessageAtMs)
      } finally {
        dbProvider.closeSession()
      }
    }

  @Test
  fun `delete for both marks placeholder locally, sends KIND_DELETE_MESSAGE, receiver marks placeholder, and unknown id ignored`() =
    runBlocking {
      val aliceProvider = AmKaDatabaseProvider(app, KeystoreVaultKeyManager(prefsRepo, InMemoryKeyWrapping()), FrameworkSQLiteOpenHelperFactory())
      val bobProvider = AmKaDatabaseProvider(app, KeystoreVaultKeyManager(prefsRepo, InMemoryKeyWrapping()), FrameworkSQLiteOpenHelperFactory())
      val aliceMaterial = seedUser(aliceProvider, "uid_alice", "dev_a")
      val bobMaterial = seedUser(bobProvider, "uid_bob", "dev_b")
      prefsRepo.upsertLocalContact("uid_alice", LocalContact(uid = "uid_bob", username = "bob", firstName = "Bob", lastName = "B"))
      prefsRepo.upsertLocalContact("uid_bob", LocalContact(uid = "uid_alice", username = "alice", firstName = "Alice", lastName = "A"))

      val aliceUploads = CopyOnWriteArrayList<OutboundRelayUpload>()
      val aliceRepo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(app),
          databaseProvider = aliceProvider,
          signalIdentityManager = idMgr,
          remotePort = FakeRelayPort(mapOf("uid_bob" to bobMaterial)) { aliceUploads.add(it) },
          prefsRepo = prefsRepo,
          attachmentStorage = storage,
        )
      val bobRepo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(app),
          databaseProvider = bobProvider,
          signalIdentityManager = idMgr,
          remotePort = FakeRelayPort(mapOf("uid_alice" to aliceMaterial)),
          prefsRepo = prefsRepo,
          attachmentStorage = storage,
        )

      try {
        assertTrue(aliceRepo.sendEncryptedMessage("uid_alice", "dev_a", "uid_bob", "Bob", "Secret note") is AmKaResult.Success)
        val sentUpload = aliceUploads.removeAt(0)
        val convId = ConversationEntity.canonicalConversationId("uid_alice", "uid_bob")
        bobRepo.processInboundRelayItem("uid_bob", sentUpload.toInbound())

        val msgId = sentUpload.messageId
        // Bob cannot delete Alice's message for both
        assertTrue(bobRepo.deleteMessageForBoth("uid_bob", "dev_b", msgId) is AmKaResult.Error)

        // Alice deletes for both
        assertTrue(aliceRepo.deleteMessageForBoth("uid_alice", "dev_a", msgId) is AmKaResult.Success)
        val aliceDb = aliceProvider.getDatabaseForUser("uid_alice")
        val aliceMsg = aliceDb.messageDao().getMessage(msgId)!!
        assertEquals(1, aliceMsg.isDeleted)
        assertEquals("", aliceMsg.bodyText)
        assertNull(aliceMsg.mediaType)
        assertNull(aliceMsg.localMediaPath)
        assertEquals(MessageEntity.DELETED_PREVIEW_SENTINEL, aliceDb.conversationDao().getConversation(convId)?.lastMessagePreview)

        val delUpload = aliceUploads.removeAt(0)
        bobRepo.processInboundRelayItem("uid_bob", delUpload.toInbound())

        val bobDb = bobProvider.getDatabaseForUser("uid_bob")
        val bobMsg = bobDb.messageDao().getMessage(msgId)!!
        assertEquals(1, bobMsg.isDeleted)
        assertEquals("", bobMsg.bodyText)
        assertEquals(MessageEntity.DELETED_PREVIEW_SENTINEL, bobDb.conversationDao().getConversation(convId)?.lastMessagePreview)
        assertEquals(1, bobDb.messageDao().getAllMessagesOnce().size)

        // Unknown target messageId in KIND_DELETE_MESSAGE is ignored safely without creating rows
        val aliceStore = com.amka.ubayusuf.core.crypto.SqlCipherSignalProtocolStore.openForUser("uid_alice", aliceProvider)!!
        val unknownEnc =
          SignalMessagingEngine().encryptEnvelope(
            aliceStore,
            "uid_bob",
            WireMessageEnvelope(
              msgId = "del_unknown",
              senderUid = "uid_alice",
              text = "",
              sentAtMs = System.currentTimeMillis(),
              expiresInMs = ConversationEntity.MIN_SPARK_RELAY_MS,
              kind = WireMessageEnvelope.KIND_DELETE_MESSAGE,
              targetMsgId = "non_existent_msg_id",
              deleteScope = WireMessageEnvelope.DELETE_SCOPE_BOTH,
            ),
          )
        bobRepo.processInboundRelayItem(
          "uid_bob",
          InboundRelayItem(
            docId = "del_unknown",
            messageId = "del_unknown",
            senderUid = "uid_alice",
            recipientUid = "uid_bob",
            conversationId = convId,
            senderDeviceId = "dev_a",
            signalMsgType = unknownEnc.signalMsgType,
            ciphertext = unknownEnc.ciphertext,
            chunkCount = 0,
            expiresAtEpochMs = System.currentTimeMillis() + 120_000L,
          ),
        )
        assertEquals(1, bobDb.messageDao().getAllMessagesOnce().size)
      } finally {
        aliceProvider.closeSession()
        bobProvider.closeSession()
      }
    }

  @Test
  fun `long-press menu differs for own text, own attachment, incoming, deleted, and overflow menu opens floating window`() {
    val now = System.currentTimeMillis()
    val future = now + 600_000L
    val ownText =
      MessageEntity("m_own_text", "c1", "uid_self", "uid_peer", "My text", sentAtMs = now, expiresAtMs = future, deliveryStatus = MessageEntity.STATUS_SENT, editedAtMs = now + 5000L)
    val ownAttachment =
      MessageEntity("m_own_img", "c1", "uid_self", "uid_peer", "Caption", mediaType = "image/jpeg", sentAtMs = now + 100L, expiresAtMs = future, deliveryStatus = MessageEntity.STATUS_SENT)
    val incomingText =
      MessageEntity("m_in_text", "c1", "uid_peer", "uid_self", "Peer text", sentAtMs = now + 200L, expiresAtMs = future, deliveryStatus = MessageEntity.STATUS_DELIVERED)
    val deletedMsg =
      MessageEntity("m_deleted", "c1", "uid_self", "uid_peer", "", sentAtMs = now + 300L, expiresAtMs = future, deliveryStatus = MessageEntity.STATUS_SENT, isDeleted = 1)
    val expiredMsg =
      MessageEntity("m_expired", "c1", "uid_self", "uid_peer", "Expired", sentAtMs = now - 10_000L, expiresAtMs = now - 1_000L, deliveryStatus = MessageEntity.STATUS_SENT)

    var floatingClicked = false
    var editClicked = false
    var deleteForMeId: String? = null
    var deleteForBothId: String? = null

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(isArabic = false) {
          ConversationScreen(
            selfUid = "uid_self",
            peerName = "Bob",
            conversation = ConversationEntity("c1", "uid_peer", "Bob"),
            messages = listOf(ownText, ownAttachment, incomingText, deletedMsg, expiredMsg),
            safetyNumberInfo = null,
            isBusy = false,
            errorMessage = null,
            onBack = {},
            onSendMessage = {},
            onSelectExpiryMs = {},
            onOpenSafetyDialog = {},
            onAcceptOrVerifyIdentity = {},
            onClearFeedback = {},
            onEditMessage = { _, _ -> editClicked = true },
            onDeleteForMe = { deleteForMeId = it },
            onDeleteForBoth = { deleteForBothId = it },
            onOpenInFloatingWindow = { floatingClicked = true },
          )
        }
      }
    }

    // Edited label and deleted placeholder render properly
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("messages_list").performScrollToNode(hasTestTag("message_bubble_m_own_text"))
    composeRule.onNodeWithTag("message_edited_m_own_text", useUnmergedTree = true).assertIsDisplayed()

    // Overflow menu has "Open in floating window"
    composeRule.onNodeWithTag("conversation_more_button").performClick()
    composeRule.onNodeWithTag("menu_open_floating_window").assertIsDisplayed().performClick()
    assertTrue(floatingClicked)

    // Own text: Edit + Delete for me + Delete for both
    composeRule.onNodeWithText("My text").performTouchInput { longClick() }
    composeRule.onNodeWithTag("action_edit_m_own_text").assertIsDisplayed()
    composeRule.onNodeWithTag("action_delete_for_me_m_own_text").assertIsDisplayed()
    composeRule.onNodeWithTag("action_delete_for_both_m_own_text").assertIsDisplayed()
    composeRule.onNodeWithTag("action_edit_m_own_text").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("edit_message_save_button").performClick()
    assertTrue(editClicked)

    // Own attachment: NO Edit, has Delete for me + Delete for both
    composeRule.onNodeWithTag("messages_list").performScrollToNode(hasTestTag("message_bubble_m_own_img"))
    composeRule.onNodeWithText("Caption").performTouchInput { longClick() }
    composeRule.onNodeWithTag("action_edit_m_own_img").assertDoesNotExist()
    composeRule.onNodeWithTag("action_delete_for_me_m_own_img").assertIsDisplayed()
    composeRule.onNodeWithTag("action_delete_for_both_m_own_img").performClick()
    assertEquals("m_own_img", deleteForBothId)

    // Incoming text: Delete for me ONLY
    composeRule.onNodeWithTag("messages_list").performScrollToNode(hasTestTag("message_bubble_m_in_text"))
    composeRule.onNodeWithText("Peer text").performTouchInput { longClick() }
    composeRule.onNodeWithTag("action_edit_m_in_text").assertDoesNotExist()
    composeRule.onNodeWithTag("action_delete_for_both_m_in_text").assertDoesNotExist()
    composeRule.onNodeWithTag("action_delete_for_me_m_in_text").performClick()
    assertEquals("m_in_text", deleteForMeId)

    // Deleted placeholder renders & NO menu actions
    composeRule.onNodeWithTag("messages_list").performScrollToNode(hasTestTag("message_bubble_m_deleted"))
    composeRule.onNodeWithText("This message was deleted").assertIsDisplayed()
    composeRule.onNodeWithText("This message was deleted").performTouchInput { longClick() }
    composeRule.onNodeWithTag("message_action_menu_m_deleted").assertDoesNotExist()

    // Expired: NO menu actions
    composeRule.onNodeWithTag("messages_list").performScrollToNode(hasTestTag("message_bubble_m_expired"))
    composeRule.onNodeWithText("Expired").performTouchInput { longClick() }
    composeRule.onNodeWithTag("message_action_menu_m_expired").assertDoesNotExist()
  }

  private fun OutboundRelayUpload.toInbound(): InboundRelayItem =
    InboundRelayItem(
      docId = messageId,
      messageId = messageId,
      senderUid = senderUid,
      recipientUid = recipientUid,
      conversationId = conversationId,
      senderDeviceId = senderDeviceId,
      signalMsgType = signalMsgType,
      ciphertext = ciphertext,
      chunkCount = chunkCount,
      expiresAtEpochMs = expiresAtEpochMs,
    )

  private class InMemoryKeyWrapping : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String): WrappedSecret =
      WrappedSecret(
        ciphertextB64 = Base64.encodeToString(plaintext, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(1, 2, 3), Base64.NO_WRAP),
      )
    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)
    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  private class FakeRelayPort(
    private val bundles: Map<String, PeerPreKeyMaterial> = emptyMap(),
    private val onUpload: (OutboundRelayUpload) -> Unit = {},
  ) : ChatRelayRemotePort {
    override val isAvailable: Boolean = true
    override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? = null
    override suspend fun fetchAndClaimPeerPreKeyMaterial(selfUid: String, peerUid: String): PeerPreKeyMaterial =
      bundles[peerUid] ?: throw IllegalStateException("No bundle for $peerUid")
    override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) = onUpload(payload)
    override suspend fun uploadChunkedRelayAttachment(payload: OutboundRelayUpload, chunks: List<ByteArray>) = onUpload(payload)
    override suspend fun downloadRelayChunks(recipientUid: String, docId: String, chunkCount: Int): List<ByteArray> = emptyList()
    override suspend fun deleteRelayMessage(recipientUid: String, docId: String, chunkCount: Int) = Unit
    override suspend fun sendDeliveryAck(senderUid: String, fromUid: String, messageId: String, ackType: String) = Unit
    override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) = Unit
    override suspend fun uploadPreKeyBatch(selfUid: String, keyVersion: Int, batch: List<GeneratedPreKey>) = Unit
    override fun observeReadyRelayInbox(uid: String, onItems: (List<InboundRelayItem>) -> Unit): AutoCloseable = AutoCloseable {}
    override fun observeDeliveryAcks(uid: String, onAcks: (List<InboundAckItem>) -> Unit): AutoCloseable = AutoCloseable {}
    override suspend fun setTypingState(selfUid: String, peerUid: String, conversationId: String, isTyping: Boolean) = Unit
    override fun observePeerTyping(selfUid: String, peerUid: String, conversationId: String): Flow<Boolean> = emptyFlow()
  }
}
