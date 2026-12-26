package com.amka.ubayusuf.chatheads

import android.Manifest
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.ServiceInfo
import android.util.Base64
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.crypto.GeneratedPreKey
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.messaging.ChatRelayRemotePort
import com.amka.ubayusuf.data.messaging.ChatRelayRepository
import com.amka.ubayusuf.data.messaging.InboundAckItem
import com.amka.ubayusuf.data.messaging.InboundRelayItem
import com.amka.ubayusuf.data.messaging.OutboundRelayUpload
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import com.amka.ubayusuf.notifications.ConnectionKeepAliveService
import com.amka.ubayusuf.notifications.InboundNotificationHelper
import com.amka.ubayusuf.ui.theme.AmKaTheme
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FloatingOverlayAndSoundTest {

  @get:Rule val tempFolder = TemporaryFolder()
  @get:Rule val composeRule = createComposeRule()

  private lateinit var app: Application
  private lateinit var notificationManager: NotificationManager
  private lateinit var dataStoreScope: CoroutineScope
  private lateinit var prefsRepo: UserPreferencesRepository

  @Before
  fun setUp() {
    app = ApplicationProvider.getApplicationContext()
    notificationManager = app.getSystemService(NotificationManager::class.java)
    notificationManager.cancelAll()
    Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    Shadows.shadowOf(notificationManager).setNotificationsEnabled(true)

    dataStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val dataStore =
      PreferenceDataStoreFactory.create(
        scope = dataStoreScope,
        produceFile = { File(tempFolder.root, "overlay_sound_prefs.preferences_pb") },
      )
    prefsRepo = UserPreferencesRepository(dataStore)
  }

  @After
  fun tearDown() {
    dataStoreScope.cancel()
  }

  @Test
  fun `bubble openOverlay hides duplicate bubble, minimize restores it, close removes both`() {
    val port = FakeServicePort(canDraw = true)
    val controller = ChatHeadController(port)

    val alice = ChatHeadBubble(id = "alice", peerUid = "alice", displayName = "Alice", unreadCount = 2)
    val bob = ChatHeadBubble(id = "bob", peerUid = "bob", displayName = "Bob", unreadCount = 1)
    assertTrue(controller.showOrUpdateBubble(alice))
    assertTrue(controller.showOrUpdateBubble(bob))
    assertEquals(2, controller.bubbles.value.size)

    // Opening overlay for Alice hides Alice's bubble (no duplicate) while keeping Bob's
    assertTrue(controller.openOverlay(alice))
    assertEquals("alice", controller.activeOverlay.value?.peerUid)
    assertEquals(listOf("bob"), controller.bubbles.value.map { it.id })

    // Minimize closes overlay and restores Alice's bubble
    controller.minimizeOverlay()
    assertNull(controller.activeOverlay.value)
    assertEquals(setOf("alice", "bob"), controller.bubbles.value.map { it.id }.toSet())

    // Re-open Alice then close(removeBubble = true) removes both overlay and Alice's bubble
    assertTrue(controller.openOverlay(alice))
    controller.closeOverlay(removeBubble = true)
    assertNull(controller.activeOverlay.value)
    assertEquals(listOf("bob"), controller.bubbles.value.map { it.id })
    assertEquals(0, port.stopCount)

    // Closing last bubble stops service
    assertTrue(controller.openOverlay(bob))
    controller.closeOverlay(removeBubble = true)
    assertNull(controller.activeOverlay.value)
    assertTrue(controller.bubbles.value.isEmpty())
    assertEquals(1, port.stopCount)
  }

  @Test
  fun `generic bubble returns false from openOverlay and overlay closes on signout, permission loss, and resume`() {
    val port = FakeServicePort(canDraw = true)
    val controller = ChatHeadController(port)

    val generic = ChatHeadBubble(id = ChatHeadController.GENERIC_BUBBLE_ID, isGeneric = true)
    assertFalse(controller.openOverlay(generic))
    assertNull(controller.activeOverlay.value)

    val alice = ChatHeadBubble(id = "alice", peerUid = "alice", displayName = "Alice")
    assertTrue(controller.showOrUpdateBubble(alice))
    assertTrue(controller.openOverlay(alice))

    // MainActivity resumed -> closeOverlayOnly closes overlay window
    controller.closeOverlayOnly()
    assertNull(controller.activeOverlay.value)
    assertTrue(controller.bubbles.value.isEmpty())

    // Sign-out / non-approved -> clearAllAndStop clears both bubble and overlay
    assertTrue(controller.showOrUpdateBubble(alice))
    assertTrue(controller.openOverlay(alice))
    controller.clearAllAndStop()
    assertNull(controller.activeOverlay.value)
    assertTrue(controller.bubbles.value.isEmpty())

    // Overlay permission revoked -> openOverlay clears and returns false
    assertTrue(controller.showOrUpdateBubble(alice))
    assertTrue(controller.openOverlay(alice))
    port.canDraw = false
    assertFalse(controller.openOverlay(alice))
    assertNull(controller.activeOverlay.value)
    assertTrue(controller.bubbles.value.isEmpty())
  }

  @Test
  fun `coordinator sends through encrypted ChatRelayRepository and ignores blank text`() =
    runBlocking {
      val keyManager = KeystoreVaultKeyManager(prefsRepo, InMemoryKeyWrapping())
      val dbProvider = AmKaDatabaseProvider(app, keyManager, FrameworkSQLiteOpenHelperFactory())
      val idMgr = SignalIdentityManager()

      val selfIdentity = idMgr.generateIdentityAndPreKeys(keyVersion = 1, otkCount = 2)
      val peerIdentity = idMgr.generateIdentityAndPreKeys(keyVersion = 1, otkCount = 2)
      val selfDb = dbProvider.getDatabaseForUser("uid_self")
      selfDb.signalKeyDao().upsertIdentity(
        SignalIdentityEntity(
          uid = "uid_self",
          deviceId = "dev_self",
          keyVersion = 1,
          registrationId = selfIdentity.registrationId,
          identityKeyPairB64 = selfIdentity.identityKeyPairB64,
          identityKeyPubB64 = selfIdentity.identityKeyPubB64,
          signedPreKeyId = selfIdentity.signedPreKeyId,
          signedPreKeyRecordB64 = selfIdentity.signedPreKeyRecordB64,
          kyberPreKeyId = selfIdentity.kyberPreKeyId,
          kyberPreKeyRecordB64 = selfIdentity.kyberPreKeyRecordB64,
          createdAtMs = System.currentTimeMillis(),
        )
      )

      val uploads = CopyOnWriteArrayList<OutboundRelayUpload>()
      val peerMaterial =
        PeerPreKeyMaterial(
          peerUid = "uid_peer",
          registrationId = peerIdentity.registrationId,
          identityKeyPubB64 = peerIdentity.identityKeyPubB64,
          signedPreKeyId = peerIdentity.signedPreKeyId,
          signedPreKeyPubB64 = peerIdentity.signedPreKeyPubB64,
          signedPreKeySigB64 = peerIdentity.signedPreKeySigB64,
          kyberPreKeyId = peerIdentity.kyberPreKeyId,
          kyberPreKeyPubB64 = peerIdentity.kyberPreKeyPubB64,
          kyberPreKeySigB64 = peerIdentity.kyberPreKeySigB64,
        )
      val fakePort = FakeRelayPort(peerMaterial = peerMaterial, onUpload = { uploads.add(it) })
      val repo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(app),
          databaseProvider = dbProvider,
          signalIdentityManager = idMgr,
          remotePort = fakePort,
          prefsRepo = prefsRepo,
        )

      val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
      val overlayFlow =
        MutableStateFlow<ActiveOverlayState?>(
          ActiveOverlayState(bubbleId = "uid_peer", peerUid = "uid_peer", peerName = "Peer")
        )
      val visibleFlow = MutableStateFlow(true)
      val coordinator =
        ChatOverlayCoordinator(
          chatRepo = repo,
          prefsRepo = prefsRepo,
          selfUidProvider = { "uid_self" },
          selfDeviceIdProvider = { "dev_self" },
          overlayState = overlayFlow,
          isOverlayVisible = visibleFlow,
          scope = scope,
        )
      try {
        coordinator.start()
        delay(200)

        coordinator.sendMessage("   ")
        delay(150)
        assertTrue(uploads.isEmpty())

        coordinator.sendMessage("Secret overlay hello")
        val deadline = System.currentTimeMillis() + 3_000L
        while (uploads.isEmpty() && System.currentTimeMillis() < deadline) {
          delay(50)
        }
        assertEquals(1, uploads.size)
        val ciphertextStr = String(uploads.single().ciphertext, Charsets.UTF_8)
        assertFalse(ciphertextStr.contains("Secret overlay hello"))
      } finally {
        coordinator.stop()
        scope.cancel()
        dbProvider.closeSession()
      }
    }

  @Test
  fun `coordinator marks read only when visible and never for REQUEST_INCOMING_PENDING`() =
    runBlocking {
      val keyManager = KeystoreVaultKeyManager(prefsRepo, InMemoryKeyWrapping())
      val dbProvider = AmKaDatabaseProvider(app, keyManager, FrameworkSQLiteOpenHelperFactory())
      val db = dbProvider.getDatabaseForUser("uid_self")
      val convId = ConversationEntity.canonicalConversationId("uid_self", "uid_peer")
      val now = System.currentTimeMillis()

      db.conversationDao().upsert(
        ConversationEntity(
          conversationId = convId,
          peerUid = "uid_peer",
          peerNameSnapshot = "Stranger",
          requestStatus = ConversationEntity.REQUEST_INCOMING_PENDING,
          unreadCount = 1,
        )
      )
      db.messageDao().upsert(
        MessageEntity(
          messageId = "m1",
          conversationId = convId,
          senderUid = "uid_peer",
          recipientUid = "uid_self",
          bodyText = "Request message",
          sentAtMs = now,
          expiresAtMs = now + 60_000L,
          isRead = false,
          deliveryStatus = MessageEntity.STATUS_DELIVERED,
        )
      )

      val fakePort = FakeRelayPort()
      val repo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(app),
          databaseProvider = dbProvider,
          signalIdentityManager = SignalIdentityManager(),
          remotePort = fakePort,
          prefsRepo = prefsRepo,
        )

      val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
      val overlayFlow =
        MutableStateFlow<ActiveOverlayState?>(
          ActiveOverlayState(bubbleId = "uid_peer", peerUid = "uid_peer", peerName = "Stranger")
        )
      val visibleFlow = MutableStateFlow(true)
      val coordinator =
        ChatOverlayCoordinator(
          chatRepo = repo,
          prefsRepo = prefsRepo,
          selfUidProvider = { "uid_self" },
          selfDeviceIdProvider = { "dev_self" },
          overlayState = overlayFlow,
          isOverlayVisible = visibleFlow,
          scope = scope,
        )
      try {
        coordinator.start()
        delay(200)
        // Pending incoming request MUST remain unread even when overlay is visible
        assertFalse(db.messageDao().getMessage("m1")!!.isRead)
        assertTrue(coordinator.uiState.value.isIncomingRequest)

        // Transition to accepted while overlay is hidden -> still unread
        visibleFlow.value = false
        db.conversationDao().upsert(
          ConversationEntity(
            conversationId = convId,
            peerUid = "uid_peer",
            peerNameSnapshot = "Friend",
            requestStatus = ConversationEntity.REQUEST_NONE,
            unreadCount = 1,
          )
        )
        delay(200)
        assertFalse(db.messageDao().getMessage("m1")!!.isRead)

        // Now mark overlay visible -> message gets marked read
        visibleFlow.value = true
        val deadline = System.currentTimeMillis() + 2_000L
        while (!db.messageDao().getMessage("m1")!!.isRead && System.currentTimeMillis() < deadline) {
          delay(50)
        }
        assertTrue(db.messageDao().getMessage("m1")!!.isRead)
      } finally {
        coordinator.stop()
        scope.cancel()
        dbProvider.closeSession()
      }
    }

  @Test
  fun `overlay UI shows request actions and hides composer for REQUEST_INCOMING_PENDING`() {
    val state =
      ChatOverlayUiState(
        selfUid = "uid_self",
        peerUid = "uid_peer",
        peerName = "Stranger",
        isIncomingRequest = true,
        messages =
          listOf(
            MessageEntity(
              messageId = "m1",
              conversationId = "c1",
              senderUid = "uid_peer",
              recipientUid = "uid_self",
              bodyText = "Hi there",
              sentAtMs = System.currentTimeMillis(),
              expiresAtMs = System.currentTimeMillis() + 60_000L,
              deliveryStatus = MessageEntity.STATUS_DELIVERED,
            )
          ),
      )

    composeRule.setContent {
      AmKaTheme(isArabic = false) {
        ChatOverlayContent(
          uiState = state,
          onMinimize = {},
          onClose = {},
          onSendMessage = {},
          onDraftChanged = {},
          onAcceptRequest = {},
          onDeclineRequest = {},
          onBlockRequest = {},
          onHeaderDrag = { _, _ -> },
        )
      }
    }

    composeRule.onNodeWithTag("overlay_request_banner").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_request_accept_button").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_request_decline_button").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_request_block_button").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_message_input").assertDoesNotExist()
    composeRule.onNodeWithText("Hi there").assertIsDisplayed()
  }

  @Test
  fun `messages_v3 uses bundled custom sound, deletes v1 and v2, and keeps connection channel silent low`() {
    notificationManager.createNotificationChannel(
      NotificationChannel("messages", "v1", NotificationManager.IMPORTANCE_DEFAULT)
    )
    notificationManager.createNotificationChannel(
      NotificationChannel("messages_v2", "v2", NotificationManager.IMPORTANCE_HIGH)
    )

    InboundNotificationHelper.ensureMessageNotificationChannel(app)
    InboundNotificationHelper.ensureConnectionNotificationChannel(app)

    assertNull(notificationManager.getNotificationChannel("messages"))
    assertNull(notificationManager.getNotificationChannel("messages_v2"))

    val msgChannel = notificationManager.getNotificationChannel("messages_v3")
    assertNotNull(msgChannel)
    assertEquals(NotificationManager.IMPORTANCE_HIGH, msgChannel.importance)
    assertNotNull(msgChannel.sound)
    assertTrue(msgChannel.sound.toString().contains(R.raw.amka_message.toString()))

    val rawStream = app.resources.openRawResource(R.raw.amka_message)
    val bytes = rawStream.use { it.readBytes() }
    assertTrue("Expected non-empty WAV header", bytes.size > 44)
    assertEquals("RIFF", String(bytes, 0, 4, Charsets.US_ASCII))

    val connChannel = notificationManager.getNotificationChannel(ConnectionKeepAliveService.CHANNEL_ID_CONNECTION)
    assertNotNull(connChannel)
    assertEquals(NotificationManager.IMPORTANCE_LOW, connChannel.importance)
    assertNull(connChannel.sound)
  }

  @Test
  fun `manifest keeps ChatHeadService non-exported with specialUse and no risky permissions`() {
    val info =
      app.packageManager.getPackageInfo(
        app.packageName,
        android.content.pm.PackageManager.GET_SERVICES or android.content.pm.PackageManager.GET_PERMISSIONS,
      )
    val chatHeadService = info.services?.firstOrNull { it.name == ChatHeadService::class.java.name }
    assertNotNull(chatHeadService)
    assertFalse(chatHeadService!!.exported)
    assertEquals(ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE, chatHeadService.foregroundServiceType)

    val permissions = info.requestedPermissions?.toSet().orEmpty()
    assertTrue(Manifest.permission.SYSTEM_ALERT_WINDOW in permissions)
    assertFalse(Manifest.permission.READ_EXTERNAL_STORAGE in permissions)
    assertFalse(Manifest.permission.READ_MEDIA_IMAGES in permissions)
  }

  private class FakeServicePort(var canDraw: Boolean) : ChatHeadServicePort {
    var startCount = 0
    var stopCount = 0
    override fun canDrawOverlays(): Boolean = canDraw
    override fun ensureServiceRunning(): ChatHeadStartResult {
      startCount++
      return ChatHeadStartResult.Started
    }
    override fun stopService() {
      stopCount++
    }
  }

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
    private val peerMaterial: PeerPreKeyMaterial? = null,
    private val onUpload: (OutboundRelayUpload) -> Unit = {},
  ) : ChatRelayRemotePort {
    override val isAvailable: Boolean = true
    override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? = null
    override suspend fun fetchAndClaimPeerPreKeyMaterial(
      selfUid: String,
      peerUid: String,
    ): PeerPreKeyMaterial = peerMaterial ?: throw UnsupportedOperationException()
    override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) = onUpload(payload)
    override suspend fun uploadChunkedRelayAttachment(
      payload: OutboundRelayUpload,
      chunks: List<ByteArray>,
    ) = onUpload(payload)
    override suspend fun downloadRelayChunks(
      recipientUid: String,
      docId: String,
      chunkCount: Int,
    ): List<ByteArray> = emptyList()
    override suspend fun deleteRelayMessage(
      recipientUid: String,
      docId: String,
      chunkCount: Int,
    ) = Unit
    override suspend fun sendDeliveryAck(
      senderUid: String,
      fromUid: String,
      messageId: String,
      ackType: String,
    ) = Unit
    override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) = Unit
    override suspend fun uploadPreKeyBatch(
      selfUid: String,
      keyVersion: Int,
      batch: List<GeneratedPreKey>,
    ) = Unit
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
    ) = Unit
    override fun observePeerTyping(
      selfUid: String,
      peerUid: String,
      conversationId: String,
    ): Flow<Boolean> = emptyFlow()
  }
}
