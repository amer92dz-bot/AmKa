package com.amka.ubayusuf.notifications

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.util.Base64
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.AmKaApplication
import com.amka.ubayusuf.R
import com.amka.ubayusuf.chatheads.ChatHeadController
import com.amka.ubayusuf.chatheads.ChatHeadService
import com.amka.ubayusuf.chatheads.ChatHeadServicePort
import com.amka.ubayusuf.chatheads.ChatHeadStartResult
import com.amka.ubayusuf.core.crypto.GeneratedPreKey
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.diagnostics.DiagnosticLog
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.messaging.ChatRelayRemotePort
import com.amka.ubayusuf.data.messaging.ChatRelayRepository
import com.amka.ubayusuf.data.messaging.InboundAckItem
import com.amka.ubayusuf.data.messaging.InboundRelayItem
import com.amka.ubayusuf.data.messaging.OutboundRelayUpload
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.shell.SettingsTab
import com.amka.ubayusuf.ui.theme.AmKaTheme
import java.io.File
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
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
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NotificationReviewFixesTest {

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
    DiagnosticLog.clear()
    ConnectionKeepAliveService.testUidProvider = null

    dataStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val dataStore =
      PreferenceDataStoreFactory.create(
        scope = dataStoreScope,
        produceFile = { File(tempFolder.root, "review_fixes_prefs.preferences_pb") },
      )
    prefsRepo = UserPreferencesRepository(dataStore)
  }

  @After
  fun tearDown() {
    ConnectionKeepAliveService.testUidProvider = null
    DiagnosticLog.clear()
    dataStoreScope.cancel()
  }

  // --- Fix E + Custom Sound: High-importance messages_v3 channel & legacy deletion ---

  @Test
  fun `fix E - ensureMessageNotificationChannel creates messages_v3 HIGH with custom sound and deletes legacy channels`() {
    notificationManager.createNotificationChannel(
      NotificationChannel(
        InboundNotificationHelper.LEGACY_CHANNEL_ID_MESSAGES,
        "Legacy v1",
        NotificationManager.IMPORTANCE_DEFAULT,
      )
    )
    notificationManager.createNotificationChannel(
      NotificationChannel(
        InboundNotificationHelper.LEGACY_CHANNEL_ID_MESSAGES_V2,
        "Legacy v2",
        NotificationManager.IMPORTANCE_HIGH,
      )
    )
    assertNotNull(notificationManager.getNotificationChannel("messages"))
    assertNotNull(notificationManager.getNotificationChannel("messages_v2"))

    InboundNotificationHelper.ensureMessageNotificationChannel(app)

    assertNull(notificationManager.getNotificationChannel("messages"))
    assertNull(notificationManager.getNotificationChannel("messages_v2"))
    val channel = notificationManager.getNotificationChannel("messages_v3")
    assertNotNull(channel)
    assertEquals(NotificationManager.IMPORTANCE_HIGH, channel.importance)
    assertEquals(InboundNotificationHelper.messageSoundUri(app), channel.sound)

    val posted =
      InboundNotificationHelper.postGenericInboundNotification(
        context = app,
        unseenCount = 1,
        requestCount = 0,
      )
    assertTrue(posted)
    val notif = Shadows.shadowOf(notificationManager).allNotifications.single()
    assertEquals("messages_v3", notif.channelId)
    assertTrue((notif.flags and Notification.FLAG_ONLY_ALERT_ONCE) != 0)
  }

  // --- Fix A & C: Resilient sync scope & decoupled relay-arrival notifications ---

  @Test
  fun `fix A and C - bad item and throwing callback do not kill sync and still trigger background notification`() =
    runBlocking {
      val keyManager = KeystoreVaultKeyManager(prefsRepo, InMemoryKeyWrapping())
      val dbProvider = AmKaDatabaseProvider(app, keyManager, FrameworkSQLiteOpenHelperFactory())
      val db = dbProvider.getDatabaseForUser("uid_bob")
      val idMgr = SignalIdentityManager()
      val identity = idMgr.generateIdentityAndPreKeys(keyVersion = 1, otkCount = 2)
      db.signalKeyDao().upsertIdentity(
        com.amka.ubayusuf.data.local.SignalIdentityEntity(
          uid = "uid_bob",
          deviceId = "dev_bob",
          keyVersion = 1,
          registrationId = identity.registrationId,
          identityKeyPairB64 = identity.identityKeyPairB64,
          identityKeyPubB64 = identity.identityKeyPubB64,
          signedPreKeyId = identity.signedPreKeyId,
          signedPreKeyRecordB64 = identity.signedPreKeyRecordB64,
          kyberPreKeyId = identity.kyberPreKeyId,
          kyberPreKeyRecordB64 = identity.kyberPreKeyRecordB64,
          createdAtMs = System.currentTimeMillis(),
        )
      )

      val arrivedBatches = CopyOnWriteArrayList<List<InboundRelayItem>>()
      var inboxEmit: ((List<InboundRelayItem>) -> Unit)? = null
      val fakePort =
        MinimalFakeRelayPort(
          onObserveInbox = { onItems -> inboxEmit = onItems },
        )

      val controller = ChatHeadController(NoOpServicePort())
      val notifier =
        BackgroundInboundNotifier(
          context = app,
          prefsRepo = prefsRepo,
          chatHeadController = controller,
          isAppForeground = { false },
          overlayPermissionChecker = { false },
        )

      val repo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(app),
          databaseProvider = dbProvider,
          signalIdentityManager = idMgr,
          remotePort = fakePort,
          prefsRepo = prefsRepo,
          onRelayItemsArrived = { uid, items ->
            arrivedBatches.add(items)
            if (items.any { it.docId == "bad_throw" }) {
              throw RuntimeException("simulated callback failure")
            }
            runBlocking { notifier.handleRelayItemsArrived(uid, items) }
          },
        )

      val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
      try {
        repo.startSyncForUser("uid_bob", syncScope)
        delay(100)
        assertNotNull(inboxEmit)

        // Batch 1: bad ciphertext + throwing onRelayItemsArrived callback must not kill sync
        inboxEmit!!.invoke(
          listOf(
            InboundRelayItem(
              docId = "bad_throw",
              messageId = "bad_throw",
              senderUid = "uid_alice",
              recipientUid = "uid_bob",
              conversationId = "c1",
              senderDeviceId = "dev_alice",
              signalMsgType = 3,
              ciphertext = byteArrayOf(1, 2, 3, 4),
              expiresAtEpochMs = System.currentTimeMillis() + 60_000L,
            )
          )
        )
        delay(150)

        // Batch 2: subsequent item must still arrive, fire notification on messages_v2 despite bad ciphertext
        inboxEmit.invoke(
          listOf(
            InboundRelayItem(
              docId = "msg_arrive_2",
              messageId = "msg_arrive_2",
              senderUid = "uid_alice",
              recipientUid = "uid_bob",
              conversationId = "c1",
              senderDeviceId = "dev_alice",
              signalMsgType = 3,
              ciphertext = byteArrayOf(9, 8, 7, 6),
              expiresAtEpochMs = System.currentTimeMillis() + 60_000L,
            )
          )
        )
        delay(250)

        assertEquals(2, arrivedBatches.size)
        val posted = Shadows.shadowOf(notificationManager).allNotifications
        assertEquals(1, posted.size)
        assertEquals("messages_v3", posted.single().channelId)
        assertTrue("msg_arrive_2" in prefsRepo.getNotifiedRelayIds("uid_bob"))
        val tags = DiagnosticLog.snapshot().map { it.tag }
        assertTrue(DiagnosticLog.TAG_LISTENER_ATTACHED in tags)
        assertTrue(DiagnosticLog.TAG_ITEMS_ARRIVED in tags)
        assertTrue(DiagnosticLog.TAG_NOTIFY_OK in tags)
      } finally {
        repo.stopSync()
        syncScope.cancel()
        dbProvider.closeSession()
      }
    }

  @Test
  fun `fix C - handleRelayItemsArrived filters accept and declined peers and dedupes post-decrypt`() =
    runBlocking {
      prefsRepo.upsertLocalContact(
        "uid_self",
        LocalContact(uid = "uid_friend", username = "omar", firstName = "Omar", lastName = "Ali"),
      )
      prefsRepo.addDeclinedPeerUid("uid_self", "uid_blocked")

      val notifier =
        BackgroundInboundNotifier(
          context = app,
          prefsRepo = prefsRepo,
          chatHeadController = ChatHeadController(NoOpServicePort()),
          isAppForeground = { false },
          overlayPermissionChecker = { false },
        )

      val ignoredOutcome =
        notifier.handleRelayItemsArrived(
          "uid_self",
          listOf(
            makeRelayItem(id = "accept_1", sender = "uid_stranger"),
            makeRelayItem(id = "msg_blocked", sender = "uid_blocked"),
          ),
        )
      assertFalse(ignoredOutcome.notificationPosted)
      assertEquals(0, Shadows.shadowOf(notificationManager).allNotifications.size)

      val validOutcome =
        notifier.handleRelayItemsArrived(
          "uid_self",
          listOf(makeRelayItem(id = "msg_real_1", sender = "uid_friend")),
        )
      assertTrue(validOutcome.notificationPosted)
      assertEquals(1, Shadows.shadowOf(notificationManager).allNotifications.size)
      assertTrue("msg_real_1" in prefsRepo.getNotifiedRelayIds("uid_self"))

      // Post-decrypt path for same messageId must not re-post notification
      notificationManager.cancelAll()
      val postDecryptOutcome =
        notifier.handleInboundMessage(
          selfUid = "uid_self",
          peerUid = "uid_friend",
          peerName = "Omar Ali",
          messageId = "msg_real_1",
          isMessageRequest = false,
        )
      assertFalse(postDecryptOutcome.notificationPosted)
      assertEquals(0, Shadows.shadowOf(notificationManager).allNotifications.size)
    }

  // --- Fix D: ChatHeadService calls startForeground before early stop ---

  @Test
  fun `fix D - ChatHeadService calls startForeground before stopping on empty bubbles`() {
    val controller = Robolectric.buildService(ChatHeadService::class.java).create()
    val service = controller.get()
    val appInstance = app as AmKaApplication
    appInstance.container.chatHeadController.clearAllAndStop()

    service.onStartCommand(Intent(app, ChatHeadService::class.java), 0, 1)

    val shadow = Shadows.shadowOf(service)
    assertEquals(
      com.amka.ubayusuf.chatheads.ChatHeadConstants.NOTIFICATION_ID_CHAT_HEADS,
      shadow.lastForegroundNotificationId,
    )
    assertTrue(shadow.isForegroundStopped)
    assertTrue(shadow.isStoppedBySelf)
    controller.destroy()
  }

  // --- Fix B: ConnectionKeepAliveService & keepConnectedEnabled pref ---

  @Test
  fun `fix B - keepConnectedEnabled defaults true, persists per UID, and clears on security reset`() =
    runBlocking {
      assertTrue(prefsRepo.isKeepConnectedEnabled("uid_alice"))
      assertTrue(prefsRepo.observeKeepConnectedEnabled("uid_alice").first())

      prefsRepo.setKeepConnectedEnabled("uid_alice", false)
      assertFalse(prefsRepo.isKeepConnectedEnabled("uid_alice"))
      assertTrue(prefsRepo.isKeepConnectedEnabled("uid_bob"))

      prefsRepo.clearUserSecurityData("uid_alice")
      assertTrue(prefsRepo.isKeepConnectedEnabled("uid_alice"))
    }

  @Test
  fun `fix B - ConnectionKeepAliveService enters foreground first on ACTION_START and stops cleanly on ACTION_STOP`() {
    val appInstance = app as AmKaApplication
    appInstance.container.currentApprovedUid = "uid_keep_test"
    ConnectionKeepAliveService.testUidProvider = { "uid_keep_test" }

    // ACTION_START keeps service running in foreground on silent amka_connection channel
    val startController = Robolectric.buildService(ConnectionKeepAliveService::class.java).create()
    val startService = startController.get()
    val startResult =
      startService.onStartCommand(
        Intent(app, ConnectionKeepAliveService::class.java).apply {
          action = ConnectionKeepAliveService.ACTION_START
        },
        0,
        1,
      )
    assertEquals(android.app.Service.START_STICKY, startResult)
    val startShadow = Shadows.shadowOf(startService)
    assertNotNull(startShadow.lastForegroundNotification)
    assertEquals(
      ConnectionKeepAliveService.CHANNEL_ID_CONNECTION,
      startShadow.lastForegroundNotification.channelId,
    )
    assertFalse(startShadow.isStoppedBySelf)
    startController.destroy()

    // ACTION_STOP still calls startForeground first, then stops foreground and self
    val stopController = Robolectric.buildService(ConnectionKeepAliveService::class.java).create()
    val stopService = stopController.get()
    val stopResult =
      stopService.onStartCommand(
        Intent(app, ConnectionKeepAliveService::class.java).apply {
          action = ConnectionKeepAliveService.ACTION_STOP
        },
        0,
        2,
      )
    assertEquals(android.app.Service.START_NOT_STICKY, stopResult)
    val stopShadow = Shadows.shadowOf(stopService)
    assertEquals(
      ConnectionKeepAliveService.NOTIFICATION_ID_CONNECTION,
      stopShadow.lastForegroundNotificationId,
    )
    assertTrue(stopShadow.isForegroundStopped)
    assertTrue(stopShadow.isStoppedBySelf)
    stopController.destroy()
    appInstance.container.currentApprovedUid = null
  }

  // --- Fix F: DiagnosticLog ring buffer & SettingsTab UI ---

  @Test
  fun `fix F - DiagnosticLog enforces 200-entry ring buffer cap and preserves order`() {
    for (i in 1..250) {
      DiagnosticLog.log(DiagnosticLog.TAG_ITEMS_ARRIVED, "entry_$i", timestampMs = i.toLong())
    }
    val snap = DiagnosticLog.snapshot()
    assertEquals(DiagnosticLog.MAX_ENTRIES, snap.size)
    assertEquals("entry_51", snap.first().message)
    assertEquals("entry_250", snap.last().message)

    val text = DiagnosticLog.formatAsText()
    assertTrue(text.contains("[ITEMS_ARRIVED] entry_51"))
    assertTrue(text.contains("[ITEMS_ARRIVED] entry_250"))

    DiagnosticLog.clear()
    assertTrue(DiagnosticLog.snapshot().isEmpty())
    assertEquals("", DiagnosticLog.formatAsText())
  }

  @Test
  fun `fix F and B - SettingsTab shows Keep connected toggle and working Diagnostics log buttons`() {
    DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_OK, "seeded_event_42")
    var keepConnectedToggled: Boolean? = null

    composeRule.setContent {
      AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
        SettingsTab(
          profile =
            UserProfileDoc(
              uid = "uid_alice",
              firstName = "Alice",
              lastName = "Test",
              username = "alice",
              status = "approved",
            ),
          isAdmin = false,
          activeDeviceId = "dev_1",
          keyVersion = 1L,
          themeMode = ThemeMode.LIGHT,
          language = AppLanguage.ENGLISH,
          isBusy = false,
          onSelectTheme = {},
          onSelectLanguage = {},
          onUpdatePrivacy = { _, _ -> },
          onSignOut = {},
          onDeleteAccount = {},
          keepConnectedEnabled = true,
          onSetKeepConnectedEnabled = { keepConnectedToggled = it },
        )
      }
    }

    composeRule.onNodeWithTag("settings_keep_connected_toggle")
      .performScrollTo()
      .assertIsDisplayed()
      .assertIsOn()
      .performClick()
    assertEquals(false, keepConnectedToggled)

    composeRule.onNodeWithTag("settings_diagnostics_view_button")
      .performScrollTo()
      .assertIsDisplayed()
      .performClick()
    composeRule.onNodeWithTag("settings_diagnostics_dialog_text").assertIsDisplayed()
    composeRule.onNodeWithText(app.getString(R.string.settings_diagnostics_close_btn))
      .performClick()

    composeRule.onNodeWithTag("settings_diagnostics_copy_button")
      .performScrollTo()
      .performClick()
    val clipboard = app.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clipText = clipboard.primaryClip?.getItemAt(0)?.text?.toString().orEmpty()
    assertTrue(clipText.contains("seeded_event_42"))

    composeRule.onNodeWithTag("settings_diagnostics_clear_button")
      .performScrollTo()
      .performClick()
    assertTrue(DiagnosticLog.snapshot().isEmpty())
  }

  private fun makeRelayItem(id: String, sender: String): InboundRelayItem =
    InboundRelayItem(
      docId = id,
      messageId = id,
      senderUid = sender,
      recipientUid = "uid_self",
      conversationId = "conv_$sender",
      senderDeviceId = "dev_$sender",
      signalMsgType = 3,
      ciphertext = byteArrayOf(1, 2, 3),
      expiresAtEpochMs = System.currentTimeMillis() + 60_000L,
    )

  private class InMemoryKeyWrapping : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        ciphertextB64 = Base64.encodeToString(plaintext, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(1, 2, 3), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  private class NoOpServicePort : ChatHeadServicePort {
    override fun canDrawOverlays(): Boolean = false
    override fun ensureServiceRunning(): ChatHeadStartResult =
      ChatHeadStartResult.MissingOverlayPermission
    override fun stopService() = Unit
  }

  private class MinimalFakeRelayPort(
    private val onObserveInbox: ((List<InboundRelayItem>) -> Unit) -> Unit,
  ) : ChatRelayRemotePort {
    override val isAvailable: Boolean = true
    override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? = null
    override suspend fun fetchAndClaimPeerPreKeyMaterial(
      selfUid: String,
      peerUid: String,
    ): PeerPreKeyMaterial = throw UnsupportedOperationException()
    override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) = Unit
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
    ): AutoCloseable {
      onObserveInbox(onItems)
      return AutoCloseable {}
    }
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
