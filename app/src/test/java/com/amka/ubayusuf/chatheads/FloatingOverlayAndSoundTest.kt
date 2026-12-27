package com.amka.ubayusuf.chatheads

import android.Manifest
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.util.Base64
import android.view.WindowManager
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.crypto.GeneratedPreKey
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.i18n.createLocalizedContext
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MemberEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.data.messaging.ChatRelayRemotePort
import com.amka.ubayusuf.data.messaging.ChatRelayRepository
import com.amka.ubayusuf.data.messaging.InboundAckItem
import com.amka.ubayusuf.data.messaging.InboundRelayItem
import com.amka.ubayusuf.data.messaging.OutboundRelayUpload
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import com.amka.ubayusuf.notifications.ConnectionKeepAliveService
import com.amka.ubayusuf.notifications.InboundNotificationHelper
import com.amka.ubayusuf.ui.chat.ConversationScreen
import com.amka.ubayusuf.ui.theme.AmKaTheme
import java.io.File
import java.util.Calendar
import java.util.Locale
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
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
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

  @Test
  fun `PeerDisplayNameResolver prioritizes stored profile, cached member, LocalContact, username, and rejects raw UIDs`() {
    val rawUid = "sdWcOgeUJDTt8JBCnAIUXzQZ8Sq1"
    val staleLatinContact =
      LocalContact(
        uid = rawUid,
        username = "amer_contact",
        firstName = "Ämëř",
        lastName = "ŁÄŁÄM",
        photoUrl = "https://example.com/contact.jpg",
      )
    val authoritativeProfile =
      UserProfileDoc(
        uid = rawUid,
        firstName = "  عامر ",
        lastName = " لعلام  ",
        username = "amer92",
        photoUrl = "https://example.com/profile.jpg",
      )
    val cachedMember =
      MemberEntity(
        uid = rawUid,
        firstName = "عامر",
        lastName = "لعلام",
        photoUrl = "https://example.com/member.jpg",
        status = UserProfileDoc.STATUS_APPROVED,
        hideOnlineStatus = false,
        hideLastSeen = false,
        isOnline = false,
        lastSeenAtMs = null,
        updatedAtMs = 1L,
      )

    // 1. Authoritative UserProfileDoc Arabic name wins over stale Latin LocalContact and hint
    val fromProfile =
      PeerDisplayNameResolver.resolve(
        peerUid = rawUid,
        localContact = staleLatinContact,
        profile = authoritativeProfile,
        cachedMember = cachedMember,
        conversationNameSnapshot = rawUid,
        hintDisplayName = "Ämëř ŁÄŁÄM",
      )
    assertEquals("عامر لعلام", fromProfile.displayName)
    assertEquals("عامر", fromProfile.firstName)
    assertEquals("https://example.com/profile.jpg", fromProfile.photoUrl)

    // 2. Cached MemberEntity wins over stale LocalContact when live profile is absent
    val fromCached =
      PeerDisplayNameResolver.resolve(
        peerUid = rawUid,
        localContact = staleLatinContact,
        cachedMember = cachedMember,
        conversationNameSnapshot = rawUid,
      )
    assertEquals("عامر لعلام", fromCached.displayName)

    // 3. Falls back to LocalContact when both profile and cached member are absent
    val fromContact =
      PeerDisplayNameResolver.resolve(
        peerUid = rawUid,
        localContact = staleLatinContact.copy(firstName = "عامر", lastName = "لعلام"),
        conversationNameSnapshot = rawUid,
      )
    assertEquals("عامر لعلام", fromContact.displayName)

    // 4. Falls back to @username when names are blank (profile username preferred)
    val fromUsername =
      PeerDisplayNameResolver.resolve(
        peerUid = rawUid,
        profile = authoritativeProfile.copy(firstName = "", lastName = "", username = "amer92"),
        localContact = LocalContact(uid = rawUid, username = "old_user", firstName = "", lastName = ""),
        conversationNameSnapshot = rawUid,
      )
    assertEquals("@amer92", fromUsername.displayName)

    // 5. Rejects raw UID / dev_ / msg_ / random IDs and returns empty for generic localized fallback
    val fallback =
      PeerDisplayNameResolver.resolve(
        peerUid = rawUid,
        conversationNameSnapshot = rawUid,
        hintDisplayName = "AbCdEfGhIjKlMnOpQrSt1234",
      )
    assertEquals("", fallback.displayName)

    val port = FakeServicePort(canDraw = true)
    val controller = ChatHeadController(port)
    val hiddenNameBubble = ChatHeadBubble(id = rawUid, peerUid = rawUid, displayName = null)
    assertTrue(controller.openOverlay(hiddenNameBubble))
    assertEquals("", controller.activeOverlay.value?.peerName)
  }

  @Test
  fun `coordinator resolves Arabic canonical name from LocalContact and cached member instead of raw UID`() =
    runBlocking {
      val rawUid = "sdWcOgeUJDTt8JBCnAIUXzQZ8Sq1"
      val keyManager = KeystoreVaultKeyManager(prefsRepo, InMemoryKeyWrapping())
      val dbProvider = AmKaDatabaseProvider(app, keyManager, FrameworkSQLiteOpenHelperFactory())
      val db = dbProvider.getDatabaseForUser("uid_self")
      val convId = ConversationEntity.canonicalConversationId("uid_self", rawUid)

      db.conversationDao().upsert(
        ConversationEntity(
          conversationId = convId,
          peerUid = rawUid,
          peerNameSnapshot = rawUid,
          requestStatus = ConversationEntity.REQUEST_NONE,
        )
      )
      db.memberDao().upsertMembers(
        listOf(
          MemberEntity(
            uid = rawUid,
            firstName = "عامر",
            lastName = "لعلام",
            photoUrl = "https://example.com/amer.jpg",
            status = UserProfileDoc.STATUS_APPROVED,
            hideOnlineStatus = false,
            hideLastSeen = false,
            isOnline = false,
            lastSeenAtMs = null,
            updatedAtMs = System.currentTimeMillis(),
          )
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
          ActiveOverlayState(bubbleId = rawUid, peerUid = rawUid, peerName = "")
        )
      val visibleFlow = MutableStateFlow(true)
      val coordinator =
        ChatOverlayCoordinator(
          chatRepo = repo,
          prefsRepo = prefsRepo,
          databaseProvider = dbProvider,
          selfUidProvider = { "uid_self" },
          selfDeviceIdProvider = { "dev_self" },
          overlayState = overlayFlow,
          isOverlayVisible = visibleFlow,
          scope = scope,
        )
      try {
        coordinator.start()
        val deadline = System.currentTimeMillis() + 2_000L
        while (coordinator.uiState.value.peerName != "عامر لعلام" && System.currentTimeMillis() < deadline) {
          delay(50)
        }
        assertEquals("عامر لعلام", coordinator.uiState.value.peerName)
        assertEquals("عامر", coordinator.uiState.value.peerFirstName)
        assertEquals("https://example.com/amer.jpg", coordinator.uiState.value.peerPhotoUrl)

        // Stale Latin LocalContact must NOT override the authoritative stored/cached Arabic profile name
        prefsRepo.upsertLocalContact(
          "uid_self",
          LocalContact(uid = rawUid, username = "amer", firstName = "Ämëř", lastName = "ŁÄŁÄM"),
        )
        delay(250)
        assertEquals("عامر لعلام", coordinator.uiState.value.peerName)

        // When no stored/cached profile exists, LocalContact provides the canonical name
        val peerWithoutProfile = "peer_contact_only"
        prefsRepo.upsertLocalContact(
          "uid_self",
          LocalContact(uid = peerWithoutProfile, username = "abu_yusuf", firstName = "أبو", lastName = "يوسف"),
        )
        overlayFlow.value = ActiveOverlayState(bubbleId = peerWithoutProfile, peerUid = peerWithoutProfile, peerName = "")
        val deadline2 = System.currentTimeMillis() + 2_000L
        while (coordinator.uiState.value.peerName != "أبو يوسف" && System.currentTimeMillis() < deadline2) {
          delay(50)
        }
        assertEquals("أبو يوسف", coordinator.uiState.value.peerName)
      } finally {
        coordinator.stop()
        scope.cancel()
        dbProvider.closeSession()
      }
    }

  @Test
  fun `Arabic overlay renders Arabic placeholder, generic fallback, decluttered header, and RTL mirroring`() {
    val rawUid = "sdWcOgeUJDTt8JBCnAIUXzQZ8Sq1"
    val state =
      ChatOverlayUiState(
        selfUid = "uid_self",
        peerUid = rawUid,
        peerName = rawUid, // must NOT render raw UID
        isIncomingRequest = false,
        messages = emptyList(),
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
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
    }

    composeRule.onNodeWithText("عضو العائلة").assertIsDisplayed()
    composeRule.onNodeWithText(rawUid).assertDoesNotExist()
    composeRule.onNodeWithText("اكتب رسالة...").assertIsDisplayed()
    composeRule.onNodeWithText("Message").assertDoesNotExist()
    composeRule.onNodeWithTag("overlay_header_lock_icon").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_header_subtitle").assertDoesNotExist()
    composeRule.onNodeWithText("End-to-End Encrypted").assertDoesNotExist()

    // In RTL, avatar sits on the RIGHT side (greater left bound) of minimize & close buttons
    val avatarBounds = composeRule.onNodeWithTag("overlay_header_avatar").getUnclippedBoundsInRoot()
    val closeBounds = composeRule.onNodeWithTag("overlay_close_button").getUnclippedBoundsInRoot()
    assertTrue("Expected RTL avatar right of close button: avatar=$avatarBounds close=$closeBounds", avatarBounds.left > closeBounds.left)
  }

  @Test
  fun `English overlay renders English placeholder, generic fallback, decluttered header, and LTR order`() {
    val rawUid = "sdWcOgeUJDTt8JBCnAIUXzQZ8Sq1"
    val state =
      ChatOverlayUiState(
        selfUid = "uid_self",
        peerUid = rawUid,
        peerName = "",
        isIncomingRequest = false,
        messages = emptyList(),
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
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
    }

    composeRule.onNodeWithText("Family member").assertIsDisplayed()
    composeRule.onNodeWithText("Message").assertIsDisplayed()
    composeRule.onNodeWithText("End-to-End Encrypted").assertDoesNotExist()
    composeRule.onNodeWithTag("overlay_header_lock_icon").assertIsDisplayed()

    // In LTR, avatar sits on the LEFT side (smaller left bound) of close button
    val avatarBounds = composeRule.onNodeWithTag("overlay_header_avatar").getUnclippedBoundsInRoot()
    val closeBounds = composeRule.onNodeWithTag("overlay_close_button").getUnclippedBoundsInRoot()
    assertTrue("Expected LTR avatar left of close button: avatar=$avatarBounds close=$closeBounds", avatarBounds.left < closeBounds.left)
  }

  @Test
  fun `multi-session overlays preserve bubble and draft when switching peers and enforce 5-session cap`() {
    val port = FakeServicePort(canDraw = true)
    val controller = ChatHeadController(port)

    val alice = ChatHeadBubble(id = "alice", peerUid = "alice", displayName = "Alice")
    val bob = ChatHeadBubble(id = "bob", peerUid = "bob", displayName = "Bob")

    assertTrue(controller.openOverlay(alice))
    controller.updateSessionDraft("alice", "Draft for Alice")
    assertEquals("alice", controller.activeOverlay.value?.peerUid)
    assertEquals("Draft for Alice", controller.activeOverlay.value?.draft)

    // Opening Bob minimizes Alice back to her bubble, keeps Alice's session & draft, and hides Bob's bubble
    assertTrue(controller.openOverlay(bob))
    assertEquals("bob", controller.activeOverlay.value?.peerUid)
    assertEquals("", controller.activeOverlay.value?.draft)
    assertEquals(listOf("alice"), controller.bubbles.value.map { it.id })
    assertEquals("Draft for Alice", controller.overlaySessions.value["alice"]?.draft)

    controller.updateSessionDraft("bob", "Draft for Bob")

    // Switching back to Alice restores Alice's draft and minimizes Bob back to his bubble
    assertTrue(controller.openOverlay(alice))
    assertEquals("alice", controller.activeOverlay.value?.peerUid)
    assertEquals("Draft for Alice", controller.activeOverlay.value?.draft)
    assertEquals(listOf("bob"), controller.bubbles.value.map { it.id })
    assertEquals("Draft for Bob", controller.overlaySessions.value["bob"]?.draft)

    // Enforce max 5 sessions cap
    for (i in 1..6) {
      val p = ChatHeadBubble(id = "p$i", peerUid = "p$i", displayName = "Peer $i")
      assertTrue(controller.openOverlay(p))
    }
    assertEquals(ChatHeadConstants.MAX_VISIBLE_BUBBLES, controller.overlaySessions.value.size)
    assertEquals("p6", controller.activeOverlay.value?.peerUid)
  }

  @Test
  fun `fullscreen overlay window params use MATCH_PARENT, adjustResize, focusable, and correct API type`() {
    val modern = ChatHeadService.createFullscreenOverlayWindowParams(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    assertEquals(WindowManager.LayoutParams.MATCH_PARENT, modern.width)
    assertEquals(WindowManager.LayoutParams.MATCH_PARENT, modern.height)
    assertEquals(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, modern.type)
    assertEquals(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE, modern.softInputMode)
    assertEquals(0, modern.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)

    val legacy = ChatHeadService.createFullscreenOverlayWindowParams(Build.VERSION_CODES.N_MR1)
    assertEquals(WindowManager.LayoutParams.MATCH_PARENT, legacy.width)
    assertEquals(WindowManager.LayoutParams.MATCH_PARENT, legacy.height)
    @Suppress("DEPRECATION")
    assertEquals(WindowManager.LayoutParams.TYPE_PHONE, legacy.type)
    assertEquals(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE, legacy.softInputMode)
  }

  @Test
  fun `overlay header removes separate minimize button and tapping avatar calls onMinimize`() {
    var minimized = false
    var closed = false
    val state =
      ChatOverlayUiState(
        selfUid = "uid_self",
        peerUid = "uid_alice",
        peerName = "Alice",
        messages =
          listOf(
            MessageEntity(
              messageId = "m_own",
              conversationId = "c1",
              senderUid = "uid_self",
              recipientUid = "uid_alice",
              bodyText = "Editable overlay text",
              sentAtMs = System.currentTimeMillis(),
              expiresAtMs = System.currentTimeMillis() + 60_000L,
              deliveryStatus = MessageEntity.STATUS_SENT,
            )
          ),
      )
    var editedArgs: Pair<String, String>? = null

    composeRule.setContent {
      AmKaTheme(isArabic = false) {
        ChatOverlayContent(
          uiState = state,
          onMinimize = { minimized = true },
          onClose = { closed = true },
          onSendMessage = {},
          onDraftChanged = {},
          onAcceptRequest = {},
          onDeclineRequest = {},
          onBlockRequest = {},
          onEditMessage = { id, text -> editedArgs = id to text },
        )
      }
    }

    composeRule.onNodeWithTag("overlay_minimize_button").assertDoesNotExist()
    composeRule.onNodeWithTag("overlay_header_avatar").assertIsDisplayed().performClick()
    assertTrue(minimized)
    assertFalse(closed)

    // Long-press opens in-window action menu and edit card inside overlay
    composeRule.onNodeWithText("Editable overlay text").performTouchInput { longClick() }
    composeRule.onNodeWithTag("overlay_message_action_menu_m_own").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_action_edit_m_own").performClick()
    composeRule.onNodeWithTag("overlay_edit_dialog").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_edit_save_button").performClick()
    assertEquals("m_own" to "Editable overlay text", editedArgs)
  }

  @Test
  fun `floating overlay renders top bubble strip, rounded sheet, solid non-overlapping header, and clipped message list`() {
    var minimized = false
    var closed = false
    val nowMs = System.currentTimeMillis()
    val messages =
      (1..20).map { i ->
        MessageEntity(
          messageId = "m$i",
          conversationId = "c1",
          senderUid = if (i % 2 == 0) "uid_self" else "uid_amer",
          recipientUid = if (i % 2 == 0) "uid_amer" else "uid_self",
          bodyText = "Message number $i",
          sentAtMs = nowMs - (20 - i) * 60_000L,
          expiresAtMs = nowMs + 86_400_000L,
          deliveryStatus = MessageEntity.STATUS_DELIVERED,
        )
      }
    val state =
      ChatOverlayUiState(
        selfUid = "uid_self",
        peerUid = "uid_amer",
        peerName = "عامر لعلام",
        peerFirstName = "عامر",
        peerIsOnline = true,
        peerLastSeenAtMs = null,
        messages = messages,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
          ChatOverlayContent(
            uiState = state,
            onMinimize = { minimized = true },
            onClose = { closed = true },
            onSendMessage = {},
            onDraftChanged = {},
            onAcceptRequest = {},
            onDeclineRequest = {},
            onBlockRequest = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    val rootBounds = composeRule.onNodeWithTag("chat_overlay_root").getUnclippedBoundsInRoot()
    val stripBounds = composeRule.onNodeWithTag("overlay_bubble_strip").getUnclippedBoundsInRoot()
    val sheetBounds = composeRule.onNodeWithTag("chat_overlay_sheet").getUnclippedBoundsInRoot()
    val headerBounds = composeRule.onNodeWithTag("overlay_header").getUnclippedBoundsInRoot()
    val messageAreaBounds = composeRule.onNodeWithTag("overlay_message_area").getUnclippedBoundsInRoot()
    val listBounds = composeRule.onNodeWithTag("overlay_message_list").getUnclippedBoundsInRoot()
    val composerBounds = composeRule.onNodeWithTag("overlay_composer_bar").getUnclippedBoundsInRoot()

    // Top bubble strip sits strictly above the rounded chat sheet.
    assertTrue("Expected strip above sheet: strip=$stripBounds sheet=$sheetBounds", stripBounds.bottom <= sheetBounds.top)
    assertEquals(rootBounds.left, sheetBounds.left)
    assertEquals(rootBounds.right, sheetBounds.right)
    assertTrue("Expected sheet top below root top: root=$rootBounds sheet=$sheetBounds", sheetBounds.top > rootBounds.top)
    assertEquals(rootBounds.bottom, sheetBounds.bottom)

    // Solid opaque header with zero gradient scrim and strictly non-overlapping message list.
    composeRule.onNodeWithTag("overlay_header_scrim").assertDoesNotExist()
    assertTrue("Expected header height >= 64dp, got $headerBounds", headerBounds.height.value >= 63.5f)
    assertTrue(
      "Expected message area strictly below header: header=$headerBounds area=$messageAreaBounds",
      messageAreaBounds.top >= headerBounds.bottom,
    )
    assertTrue(
      "Expected message list strictly below header: header=$headerBounds list=$listBounds",
      listBounds.top >= headerBounds.bottom,
    )
    assertTrue(
      "Expected message area above composer: area=$messageAreaBounds composer=$composerBounds",
      messageAreaBounds.bottom <= composerBounds.top,
    )

    val closeBounds = composeRule.onNodeWithTag("overlay_close_button").getUnclippedBoundsInRoot()
    val lastBubbleBounds = composeRule.onNodeWithTag("message_bubble_m20").getUnclippedBoundsInRoot()
    assertTrue(
      "Expected message bubble not to overlap header: bubble=$lastBubbleBounds header=$headerBounds",
      lastBubbleBounds.top >= headerBounds.bottom,
    )
    assertTrue(
      "Expected message bubble not to overlap close button: bubble=$lastBubbleBounds close=$closeBounds",
      lastBubbleBounds.top >= closeBounds.bottom,
    )

    val avatarBounds = composeRule.onNodeWithTag("overlay_header_avatar").getUnclippedBoundsInRoot()
    assertTrue("Expected >= 48dp avatar touch target, got $avatarBounds", avatarBounds.width.value >= 47.5f && avatarBounds.height.value >= 47.5f)
    composeRule.onNodeWithTag("overlay_header_name").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_peer_online_dot", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText("Active now").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_header_lock_icon").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_close_button").assertIsDisplayed()

    // Tapping header avatar minimizes; tapping close closes.
    composeRule.onNodeWithTag("overlay_header_avatar").performClick()
    assertTrue(minimized)
    assertFalse(closed)
    composeRule.onNodeWithTag("overlay_close_button").performClick()
    assertTrue(closed)
  }

  @Test
  fun `top floating bubble strip hides active peer, anchors right, shows unread badge, and switches peers`() {
    var selectedPeer: String? = null
    val state =
      ChatOverlayUiState(
        selfUid = "uid_self",
        peerUid = "peer_a",
        peerName = "Alice",
        peerFirstName = "Alice",
        peerIsOnline = true,
      )
    val strip =
      listOf(
        // Active peer passed defensively — UI MUST still hide it from the strip.
        OverlayStripBubble(
          id = "peer_a",
          peerUid = "peer_a",
          displayName = "Alice",
          firstName = "Alice",
          unreadCount = 0,
          isOnline = true,
          isActive = true,
        ),
        OverlayStripBubble(
          id = "peer_b",
          peerUid = "peer_b",
          displayName = "Bob",
          firstName = "Bob",
          unreadCount = 3,
          isOnline = false,
          isActive = false,
        ),
        OverlayStripBubble(
          id = "peer_c",
          peerUid = "peer_c",
          displayName = "Carol",
          firstName = "Carol",
          unreadCount = 0,
          isOnline = true,
          isActive = false,
        ),
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
          ChatOverlayContent(
            uiState = state,
            stripBubbles = strip,
            totalUnreadConversations = 2,
            onSelectBubble = { selectedPeer = it.peerUid },
            onMinimize = {},
            onClose = {},
            onSendMessage = {},
            onDraftChanged = {},
            onAcceptRequest = {},
            onDeclineRequest = {},
            onBlockRequest = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    // Active peer bubble MUST be hidden from the top strip while its sheet is open.
    composeRule.onNodeWithTag("overlay_strip_bubble_peer_a").assertDoesNotExist()
    composeRule.onNodeWithTag("overlay_header_avatar").assertIsDisplayed()

    val rootBounds = composeRule.onNodeWithTag("chat_overlay_root").getUnclippedBoundsInRoot()
    val launcherBounds = composeRule.onNodeWithTag("overlay_launcher_bubble").getUnclippedBoundsInRoot()
    val bobBounds = composeRule.onNodeWithTag("overlay_strip_bubble_peer_b").getUnclippedBoundsInRoot()
    val carolBounds = composeRule.onNodeWithTag("overlay_strip_bubble_peer_c").getUnclippedBoundsInRoot()

    // Anchored to the physical RIGHT edge: launcher farthest right, then most-recent inactive (peer_b), then peer_c.
    assertTrue("Expected launcher at physical right: launcher=$launcherBounds root=$rootBounds", rootBounds.right.value - launcherBounds.right.value <= 20f)
    assertTrue("Expected peer_b left of launcher: bob=$bobBounds launcher=$launcherBounds", bobBounds.right <= launcherBounds.left)
    assertTrue("Expected peer_c left of peer_b: carol=$carolBounds bob=$bobBounds", carolBounds.right <= bobBounds.left)

    composeRule.onNodeWithTag("overlay_launcher_unread_badge", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_strip_unread_peer_b", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_strip_online_dot_peer_c", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithText("3", useUnmergedTree = true).assertIsDisplayed()

    composeRule.onNodeWithTag("overlay_strip_bubble_peer_b").performClick()
    assertEquals("peer_b", selectedPeer)
  }

  @Test
  fun `Arabic RTL overlay still anchors top strip and launcher bubble to the physical right side`() {
    val state =
      ChatOverlayUiState(
        selfUid = "uid_self",
        peerUid = "peer_a",
        peerName = "عامر لعلام",
        peerFirstName = "عامر",
        peerIsOnline = true,
      )
    val strip =
      listOf(
        OverlayStripBubble(id = "peer_b", peerUid = "peer_b", displayName = "سارة", unreadCount = 1),
        OverlayStripBubble(id = "peer_c", peerUid = "peer_c", displayName = "أحمد", unreadCount = 0),
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
          ChatOverlayContent(
            uiState = state,
            stripBubbles = strip,
            onMinimize = {},
            onClose = {},
            onSendMessage = {},
            onDraftChanged = {},
            onAcceptRequest = {},
            onDeclineRequest = {},
            onBlockRequest = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    val rootBounds = composeRule.onNodeWithTag("chat_overlay_root").getUnclippedBoundsInRoot()
    val launcherBounds = composeRule.onNodeWithTag("overlay_launcher_bubble").getUnclippedBoundsInRoot()
    val bobBounds = composeRule.onNodeWithTag("overlay_strip_bubble_peer_b").getUnclippedBoundsInRoot()
    val carolBounds = composeRule.onNodeWithTag("overlay_strip_bubble_peer_c").getUnclippedBoundsInRoot()

    // In Arabic RTL, the top strip MUST NOT mirror to the left; launcher remains pinned to physical RIGHT.
    assertTrue("Expected launcher pinned right in Arabic RTL: launcher=$launcherBounds root=$rootBounds", rootBounds.right.value - launcherBounds.right.value <= 20f)
    assertTrue("Expected peer_b left of launcher in RTL: bob=$bobBounds launcher=$launcherBounds", bobBounds.right <= launcherBounds.left)
    assertTrue("Expected peer_c left of peer_b in RTL: carol=$carolBounds bob=$bobBounds", carolBounds.right <= bobBounds.left)

    // Meanwhile the chat sheet header below still mirrors properly for RTL.
    val avatarBounds = composeRule.onNodeWithTag("overlay_header_avatar").getUnclippedBoundsInRoot()
    val closeBounds = composeRule.onNodeWithTag("overlay_close_button").getUnclippedBoundsInRoot()
    assertTrue("Expected header avatar on RTL right: avatar=$avatarBounds close=$closeBounds", avatarBounds.left > closeBounds.left)
  }

  @Test
  fun `launcher bubble opens floating conversations panel sorted by last activity and switches peer on tap`() {
    val now = System.currentTimeMillis()
    val olderConv =
      OverlayConversationSummary(
        conversation =
          ConversationEntity(
            conversationId = "c_old",
            peerUid = "peer_old",
            peerNameSnapshot = "Old Friend",
            lastMessagePreview = "Earlier note",
            lastMessageAtMs = now - 600_000L,
            unreadCount = 0,
          ),
        peerUid = "peer_old",
        displayName = "Old Friend",
      )
    val newerConv =
      OverlayConversationSummary(
        conversation =
          ConversationEntity(
            conversationId = "c_new",
            peerUid = "peer_new",
            peerNameSnapshot = "New Friend",
            lastMessagePreview = "Latest message",
            lastMessageAtMs = now - 10_000L,
            unreadCount = 4,
          ),
        peerUid = "peer_new",
        displayName = "New Friend",
        isOnline = true,
      )

    var selectedConvPeer: String? = null
    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
          ChatOverlayContent(
            uiState = ChatOverlayUiState(selfUid = "uid_self", peerUid = "peer_old", peerName = "Old Friend"),
            conversations = listOf(olderConv, newerConv), // intentionally unsorted input
            totalUnreadConversations = 1,
            onSelectConversation = { selectedConvPeer = it.peerUid },
            onMinimize = {},
            onClose = {},
            onSendMessage = {},
            onDraftChanged = {},
            onAcceptRequest = {},
            onDeclineRequest = {},
            onBlockRequest = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("overlay_conversations_panel").assertDoesNotExist()
    composeRule.onNodeWithTag("overlay_launcher_bubble").performClick()

    composeRule.onNodeWithTag("overlay_conversations_panel").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_conversations_panel_title").assertIsDisplayed()
    composeRule.onNodeWithText("Chats").assertIsDisplayed()

    val newerBounds = composeRule.onNodeWithTag("overlay_conv_row_peer_new").getUnclippedBoundsInRoot()
    val olderBounds = composeRule.onNodeWithTag("overlay_conv_row_peer_old").getUnclippedBoundsInRoot()
    assertTrue("Expected most recent conversation first: newer=$newerBounds older=$olderBounds", newerBounds.top < olderBounds.top)
    composeRule.onNodeWithTag("overlay_conv_unread_peer_new", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_conv_online_dot_peer_new", useUnmergedTree = true).assertIsDisplayed()

    // Search filters rows live
    composeRule.onNodeWithTag("overlay_conversations_search_input").performTextInput("Old")
    composeRule.onNodeWithTag("overlay_conv_row_peer_old").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_conv_row_peer_new").assertDoesNotExist()
    composeRule.onNodeWithTag("overlay_conversations_search_clear").performClick()
    composeRule.onNodeWithTag("overlay_conv_row_peer_new").assertIsDisplayed()

    // Tapping a row switches peer and closes the panel
    composeRule.onNodeWithTag("overlay_conv_row_peer_new").performClick()
    assertEquals("peer_new", selectedConvPeer)
    composeRule.onNodeWithTag("overlay_conversations_panel").assertDoesNotExist()
  }

  @Test
  fun `launcher conversations panel shows localized Arabic empty state when no conversations exist`() {
    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
          ChatOverlayContent(
            uiState = ChatOverlayUiState(selfUid = "uid_self", peerUid = "peer_a", peerName = "عامر"),
            conversations = emptyList(),
            isConversationsPanelOpen = true,
            onMinimize = {},
            onClose = {},
            onSendMessage = {},
            onDraftChanged = {},
            onAcceptRequest = {},
            onDeclineRequest = {},
            onBlockRequest = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithText("المحادثات").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_conversations_empty").assertIsDisplayed()
    composeRule.onNodeWithText("لا توجد محادثات بعد").assertIsDisplayed()
  }

  @Test
  fun `controller recency ordering moves opened peer to front, hides active, restores on minimize, and enforces cap`() {
    val port = FakeServicePort(canDraw = true)
    val controller = ChatHeadController(port, maxVisibleBubbles = 5)
    val a = ChatHeadBubble(id = "a", peerUid = "a", displayName = "A")
    val b = ChatHeadBubble(id = "b", peerUid = "b", displayName = "B")
    val c = ChatHeadBubble(id = "c", peerUid = "c", displayName = "C")
    val d = ChatHeadBubble(id = "d", peerUid = "d", displayName = "D")
    val e = ChatHeadBubble(id = "e", peerUid = "e", displayName = "E")
    val f = ChatHeadBubble(id = "f", peerUid = "f", displayName = "F")

    assertTrue(controller.openOverlay(a))
    assertEquals(listOf("a"), controller.recentPeerOrder.value)
    assertTrue(controller.bubbles.value.isEmpty())

    // Opening B puts B at front; A moves to inactive strip at front.
    assertTrue(controller.openOverlay(b))
    assertEquals(listOf("b", "a"), controller.recentPeerOrder.value)
    assertEquals(listOf("a"), controller.bubbles.value.map { it.peerUid })

    // Opening C puts C at front; inactive strip is [B, A].
    assertTrue(controller.openOverlay(c))
    assertEquals(listOf("c", "b", "a"), controller.recentPeerOrder.value)
    assertEquals(listOf("b", "a"), controller.bubbles.value.map { it.peerUid })

    // Minimizing C restores C to the front -> [C, B, A].
    controller.minimizeOverlay()
    assertNull(controller.activeOverlay.value)
    assertEquals(listOf("c", "b", "a"), controller.bubbles.value.map { it.peerUid })

    // Reopening A hides A and leaves [C, B].
    assertTrue(controller.openOverlay(a))
    assertEquals(listOf("a", "c", "b"), controller.recentPeerOrder.value)
    assertEquals(listOf("c", "b"), controller.bubbles.value.map { it.peerUid })

    // Cap enforcement: opening D, E, F keeps total active (1) + inactive (4) == 5, dropping oldest.
    assertTrue(controller.openOverlay(d))
    assertTrue(controller.openOverlay(e))
    assertTrue(controller.openOverlay(f))
    assertEquals("f", controller.activeOverlay.value?.peerUid)
    assertEquals(5, controller.recentPeerOrder.value.size)
    assertEquals(listOf("f", "e", "d", "a", "c"), controller.recentPeerOrder.value)
    assertEquals(4, controller.bubbles.value.size)
    assertEquals(listOf("e", "d", "a", "c"), controller.bubbles.value.map { it.peerUid })
    assertEquals(5, controller.overlaySessions.value.size)
    assertFalse("b" in controller.overlaySessions.value)

    // Minimizing F restores all 5 bubbles in exact recency order.
    controller.minimizeOverlay()
    assertEquals(5, controller.bubbles.value.size)
    assertEquals(listOf("f", "e", "d", "a", "c"), controller.bubbles.value.map { it.peerUid })
  }

  @Test
  fun `pill composer disables send when empty, sends trimmed text, and clears draft`() {
    val sentMessages = mutableListOf<String>()
    val state =
      ChatOverlayUiState(
        selfUid = "uid_self",
        peerUid = "peer_a",
        peerName = "Alice",
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
          ChatOverlayContent(
            uiState = state,
            onMinimize = {},
            onClose = {},
            onSendMessage = { sentMessages.add(it) },
            onDraftChanged = {},
            onAcceptRequest = {},
            onDeclineRequest = {},
            onBlockRequest = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithText("Message").assertIsDisplayed()
    composeRule.onNodeWithTag("overlay_send_button").assertIsNotEnabled()

    composeRule.onNodeWithTag("overlay_message_input").performTextInput("   ")
    composeRule.onNodeWithTag("overlay_send_button").assertIsNotEnabled()

    composeRule.onNodeWithTag("overlay_message_input").performTextInput("Salaam")
    composeRule.onNodeWithTag("overlay_send_button").assertIsEnabled().performClick()
    assertEquals(listOf("Salaam"), sentMessages)
    composeRule.onNodeWithTag("overlay_send_button").assertIsNotEnabled()
  }

  @Test
  fun `online dot hidden when offline or incoming message request`() {
    val offlineState =
      ChatOverlayUiState(
        selfUid = "uid_self",
        peerUid = "uid_amer",
        peerName = "Amer",
        peerIsOnline = false,
      )
    val hiddenByRequestState =
      ChatOverlayUiState(
        selfUid = "uid_self",
        peerUid = "uid_amer",
        peerName = "Amer",
        peerIsOnline = true,
        isIncomingRequest = true,
      )
    var currentState = MutableStateFlow(offlineState)

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
          val s = remember { currentState }
          val ui by s.collectAsState()
          ChatOverlayContent(
            uiState = ui,
            onMinimize = {},
            onClose = {},
            onSendMessage = {},
            onDraftChanged = {},
            onAcceptRequest = {},
            onDeclineRequest = {},
            onBlockRequest = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("overlay_peer_online_dot", useUnmergedTree = true).assertDoesNotExist()
    composeRule.onNodeWithTag("overlay_header_subtitle").assertDoesNotExist()

    currentState.value = hiddenByRequestState
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("overlay_peer_online_dot", useUnmergedTree = true).assertDoesNotExist()
    composeRule.onNodeWithTag("overlay_header_subtitle").assertDoesNotExist()
  }

  @Test
  fun `Arabic overlay localizes deleted placeholder, Active now, date separators, and mirrors composer RTL`() {
    val todayMs = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 12); set(Calendar.MINUTE, 0) }.timeInMillis
    val yesterdayMs = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1); set(Calendar.HOUR_OF_DAY, 11) }.timeInMillis
    val olderMs = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -5); set(Calendar.HOUR_OF_DAY, 10) }.timeInMillis

    val messages =
      listOf(
        MessageEntity("m_old", "c1", "uid_peer", "uid_self", "قديمة", sentAtMs = olderMs, expiresAtMs = todayMs + 86_400_000L, deliveryStatus = MessageEntity.STATUS_DELIVERED),
        MessageEntity("m_yest", "c1", "uid_self", "uid_peer", "أهلاً بك", sentAtMs = yesterdayMs, expiresAtMs = todayMs + 86_400_000L, deliveryStatus = MessageEntity.STATUS_SENT),
        MessageEntity("m_del", "c1", "uid_self", "uid_peer", "", sentAtMs = todayMs, expiresAtMs = todayMs + 86_400_000L, deliveryStatus = MessageEntity.STATUS_SENT, isDeleted = 1),
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
          ChatOverlayContent(
            uiState =
              ChatOverlayUiState(
                selfUid = "uid_self",
                peerUid = "uid_peer",
                peerName = "عامر لعلام",
                peerFirstName = "عامر",
                peerIsOnline = true,
                messages = messages,
              ),
            onMinimize = {},
            onClose = {},
            onSendMessage = {},
            onDraftChanged = {},
            onAcceptRequest = {},
            onDeclineRequest = {},
            onBlockRequest = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithText("متصل الآن").assertIsDisplayed()
    composeRule.onNodeWithText("اكتب رسالة...").assertIsDisplayed()
    composeRule.onNodeWithText("Message").assertDoesNotExist()
    composeRule.onNodeWithText("تم حذف هذه الرسالة").assertIsDisplayed()
    composeRule.onNodeWithText("This message was deleted").assertDoesNotExist()

    // Date separators across Today, Yesterday, and older day
    composeRule.onNodeWithTag("overlay_message_list").performScrollToNode(hasTestTag("message_bubble_m_old"))
    composeRule.onNodeWithText("اليوم").assertExists()
    composeRule.onNodeWithText("أمس").assertExists()

    // RTL mirroring: send button sits LEFT of composer input in Arabic RTL; avatar sits RIGHT of close button
    val inputBounds = composeRule.onNodeWithTag("overlay_message_input").getUnclippedBoundsInRoot()
    val sendBounds = composeRule.onNodeWithTag("overlay_send_button").getUnclippedBoundsInRoot()
    assertTrue("Expected RTL send button left of input: send=$sendBounds input=$inputBounds", sendBounds.left < inputBounds.left)
    val avatarBounds = composeRule.onNodeWithTag("overlay_header_avatar").getUnclippedBoundsInRoot()
    val closeBounds = composeRule.onNodeWithTag("overlay_close_button").getUnclippedBoundsInRoot()
    assertTrue("Expected RTL avatar right of close: avatar=$avatarBounds close=$closeBounds", avatarBounds.left > closeBounds.left)
  }

  @Test
  fun `English overlay renders English date separators, deleted placeholder, and LTR composer`() {
    val todayMs = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 12); set(Calendar.MINUTE, 0) }.timeInMillis
    val yesterdayMs = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1); set(Calendar.HOUR_OF_DAY, 11) }.timeInMillis

    val messages =
      listOf(
        MessageEntity("m_yest", "c1", "uid_peer", "uid_self", "Hi yesterday", sentAtMs = yesterdayMs, expiresAtMs = todayMs + 86_400_000L, deliveryStatus = MessageEntity.STATUS_DELIVERED),
        MessageEntity("m_del", "c1", "uid_self", "uid_peer", "", sentAtMs = todayMs, expiresAtMs = todayMs + 86_400_000L, deliveryStatus = MessageEntity.STATUS_SENT, isDeleted = 1),
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
          ChatOverlayContent(
            uiState =
              ChatOverlayUiState(
                selfUid = "uid_self",
                peerUid = "uid_peer",
                peerName = "Amer",
                peerIsOnline = false,
                messages = messages,
              ),
            onMinimize = {},
            onClose = {},
            onSendMessage = {},
            onDraftChanged = {},
            onAcceptRequest = {},
            onDeclineRequest = {},
            onBlockRequest = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithText("Message").assertIsDisplayed()
    composeRule.onNodeWithText("This message was deleted").assertIsDisplayed()
    composeRule.onNodeWithText("Today").assertIsDisplayed()
    composeRule.onNodeWithText("Yesterday").assertIsDisplayed()

    val inputBounds = composeRule.onNodeWithTag("overlay_message_input").getUnclippedBoundsInRoot()
    val sendBounds = composeRule.onNodeWithTag("overlay_send_button").getUnclippedBoundsInRoot()
    assertTrue("Expected LTR send button right of input: send=$sendBounds input=$inputBounds", sendBounds.left > inputBounds.left)
  }

  @Test
  fun `overlay name matches ConversationScreen name when authoritative profile is Arabic and LocalContact is stale Latin`() {
    val rawUid = "sdWcOgeUJDTt8JBCnAIUXzQZ8Sq1"
    val staleLatinContact = LocalContact(uid = rawUid, username = "amer", firstName = "Ämëř", lastName = "ŁÄŁÄM")
    val arabicProfile = UserProfileDoc(uid = rawUid, firstName = "عامر", lastName = "لعلام", username = "amer")
    val resolved =
      PeerDisplayNameResolver.resolve(
        peerUid = rawUid,
        localContact = staleLatinContact,
        profile = arabicProfile,
        conversationNameSnapshot = "Ämëř ŁÄŁÄM",
        hintDisplayName = "Ämëř ŁÄŁÄM",
      )
    assertEquals("عامر لعلام", resolved.displayName)

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
          androidx.compose.foundation.layout.Column {
            ConversationScreen(
              selfUid = "uid_self",
              peerName = resolved.displayName,
              conversation = ConversationEntity("c1", rawUid, rawUid),
              messages = emptyList(),
              safetyNumberInfo = null,
              isBusy = false,
              errorMessage = null,
              onBack = {},
              onSendMessage = {},
              onSelectExpiryMs = {},
              onOpenSafetyDialog = {},
              onAcceptOrVerifyIdentity = {},
              onClearFeedback = {},
              modifier = androidx.compose.ui.Modifier.weight(1f),
            )
            ChatOverlayContent(
              uiState =
                ChatOverlayUiState(
                  selfUid = "uid_self",
                  peerUid = rawUid,
                  peerName = resolved.displayName,
                  peerFirstName = resolved.firstName,
                ),
              onMinimize = {},
              onClose = {},
              onSendMessage = {},
              onDraftChanged = {},
              onAcceptRequest = {},
              onDeclineRequest = {},
              onBlockRequest = {},
              modifier = androidx.compose.ui.Modifier.weight(1f),
            )
          }
        }
      }
    }

    composeRule.waitForIdle()
    val overlayNameNodes = composeRule.onAllNodes(hasTestTag("overlay_header_name")).fetchSemanticsNodes()
    assertEquals(1, overlayNameNodes.size)
    assertEquals("عامر لعلام", overlayNameNodes[0].config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() }.joinToString("") { it.text })
    composeRule.onNodeWithText("Ämëř ŁÄŁÄM").assertDoesNotExist()
  }

  @Test
  fun `createLocalizedContext resolves Arabic and English overlay strings independently of system locale`() {
    val (arCtx, arConfig) = createLocalizedContext(app, app.resources.configuration, Locale.forLanguageTag("ar"))
    assertEquals("ar", arConfig.locales.get(0).language)
    assertEquals("اكتب رسالة...", arCtx.getString(R.string.chat_overlay_input_hint))
    assertEquals("تم حذف هذه الرسالة", arCtx.getString(R.string.chat_message_deleted))
    assertEquals("متصل الآن", arCtx.getString(R.string.chat_overlay_active_now))
    assertEquals("اليوم", arCtx.getString(R.string.chat_date_today))
    assertEquals("أمس", arCtx.getString(R.string.chat_date_yesterday))

    val (enCtx, enConfig) = createLocalizedContext(app, app.resources.configuration, Locale.forLanguageTag("en"))
    assertEquals("en", enConfig.locales.get(0).language)
    assertEquals("Message", enCtx.getString(R.string.chat_overlay_input_hint))
    assertEquals("This message was deleted", enCtx.getString(R.string.chat_message_deleted))
    assertEquals("Active now", enCtx.getString(R.string.chat_overlay_active_now))
    assertEquals("Today", enCtx.getString(R.string.chat_date_today))
    assertEquals("Yesterday", enCtx.getString(R.string.chat_date_yesterday))
  }

  @Test
  fun `multiple overlays show only active fullscreen overlay with its own floating avatar`() {
    val stateFlow =
      MutableStateFlow(
        ChatOverlayUiState(
          selfUid = "uid_self",
          peerUid = "peer_a",
          peerName = "Alice",
          peerFirstName = "Alice",
          peerIsOnline = true,
        )
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
          val ui by stateFlow.collectAsState()
          androidx.compose.runtime.key(ui.peerUid) {
            ChatOverlayContent(
              uiState = ui,
              onMinimize = {},
              onClose = {},
              onSendMessage = {},
              onDraftChanged = {},
              onAcceptRequest = {},
              onDeclineRequest = {},
              onBlockRequest = {},
            )
          }
        }
      }
    }

    composeRule.waitForIdle()
    val rootA = composeRule.onNodeWithTag("chat_overlay_root").getUnclippedBoundsInRoot()
    val stripA = composeRule.onNodeWithTag("overlay_bubble_strip").getUnclippedBoundsInRoot()
    val sheetA = composeRule.onNodeWithTag("chat_overlay_sheet").getUnclippedBoundsInRoot()
    assertTrue(stripA.bottom <= sheetA.top)
    assertTrue(sheetA.top > rootA.top)
    assertEquals(rootA.bottom, sheetA.bottom)
    // Active peer bubble is hidden from the top strip; launcher remains visible on the right.
    composeRule.onNodeWithTag("overlay_strip_bubble_peer_a").assertDoesNotExist()
    composeRule.onNodeWithTag("overlay_launcher_bubble").assertIsDisplayed()
    composeRule.onNodeWithText("Alice").assertIsDisplayed()
    composeRule.onNodeWithText("Bob").assertDoesNotExist()
    composeRule.onNodeWithTag("overlay_peer_online_dot", useUnmergedTree = true).assertIsDisplayed()

    stateFlow.value =
      ChatOverlayUiState(
        selfUid = "uid_self",
        peerUid = "peer_b",
        peerName = "Bob",
        peerFirstName = "Bob",
        peerIsOnline = false,
      )
    composeRule.waitForIdle()
    val rootB = composeRule.onNodeWithTag("chat_overlay_root").getUnclippedBoundsInRoot()
    val stripB = composeRule.onNodeWithTag("overlay_bubble_strip").getUnclippedBoundsInRoot()
    val sheetB = composeRule.onNodeWithTag("chat_overlay_sheet").getUnclippedBoundsInRoot()
    assertTrue(stripB.bottom <= sheetB.top)
    assertTrue(sheetB.top > rootB.top)
    assertEquals(rootB.bottom, sheetB.bottom)
    composeRule.onNodeWithTag("overlay_strip_bubble_peer_b").assertDoesNotExist()
    composeRule.onNodeWithTag("overlay_launcher_bubble").assertIsDisplayed()
    composeRule.onNodeWithText("Bob").assertIsDisplayed()
    composeRule.onNodeWithText("Alice").assertDoesNotExist()
    composeRule.onNodeWithTag("overlay_peer_online_dot", useUnmergedTree = true).assertDoesNotExist()
  }

  @Test
  fun `composer stays above IME when fake bottom insets are visible`() {
    val fakeImePx = MutableStateFlow(0.dp)
    val state =
      ChatOverlayUiState(
        selfUid = "uid_self",
        peerUid = "peer_a",
        peerName = "Alice",
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { localeState ->
        AmKaTheme(isArabic = localeState.isArabic) {
          val imeDp by fakeImePx.collectAsState()
          ChatOverlayContent(
            uiState = state,
            onMinimize = {},
            onClose = {},
            onSendMessage = {},
            onDraftChanged = {},
            onAcceptRequest = {},
            onDeclineRequest = {},
            onBlockRequest = {},
            navigationInsets = WindowInsets(0.dp),
            imeInsets = WindowInsets(bottom = imeDp),
          )
        }
      }
    }

    composeRule.waitForIdle()
    val closedBottom = composeRule.onNodeWithTag("overlay_composer_bar").getUnclippedBoundsInRoot().bottom
    val closedInputTop = composeRule.onNodeWithTag("overlay_message_input").getUnclippedBoundsInRoot().top

    fakeImePx.value = 300.dp
    composeRule.waitForIdle()
    val openInputBottom = composeRule.onNodeWithTag("overlay_message_input").getUnclippedBoundsInRoot().bottom
    val openInputTop = composeRule.onNodeWithTag("overlay_message_input").getUnclippedBoundsInRoot().top

    assertTrue(
      "Expected composer input to lift well above 300dp IME: closedTop=$closedInputTop openTop=$openInputTop openBottom=$openInputBottom closedBarBottom=$closedBottom",
      openInputTop.value < closedInputTop.value - 250f && openInputBottom.value <= closedBottom.value - 290f,
    )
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
