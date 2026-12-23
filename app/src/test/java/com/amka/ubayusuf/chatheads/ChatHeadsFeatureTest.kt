package com.amka.ubayusuf.chatheads

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.notifications.InboundRelayNotificationRunner
import com.amka.ubayusuf.notifications.RelayInboxNotificationPort
import com.amka.ubayusuf.notifications.RelayNotificationMeta
import com.amka.ubayusuf.ui.shell.SettingsTab
import com.amka.ubayusuf.ui.theme.AmKaTheme
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
class ChatHeadsFeatureTest {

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
    dataStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val dataStore =
      PreferenceDataStoreFactory.create(
        scope = dataStoreScope,
        produceFile = { File(tempFolder.root, "chat_heads_prefs.preferences_pb") },
      )
    prefsRepo = UserPreferencesRepository(dataStore)
  }

  @After
  fun tearDown() {
    dataStoreScope.cancel()
  }

  @Test
  fun `per-UID chat head preferences are isolated, default false, and cleared on cleanup`() =
    runBlocking {
      assertFalse(prefsRepo.isChatHeadsEnabled("uid_alice"))
      assertFalse(prefsRepo.isChatHeadsShowName("uid_alice"))

      prefsRepo.setChatHeadsEnabled("uid_alice", true)
      prefsRepo.setChatHeadsShowName("uid_alice", true)

      assertTrue(prefsRepo.observeChatHeadsEnabled("uid_alice").first())
      assertTrue(prefsRepo.observeChatHeadsShowName("uid_alice").first())
      assertFalse(prefsRepo.isChatHeadsEnabled("uid_bob"))
      assertFalse(prefsRepo.isChatHeadsShowName("uid_bob"))

      prefsRepo.clearChatHeadPreferences("uid_alice")
      assertFalse(prefsRepo.isChatHeadsEnabled("uid_alice"))
      assertFalse(prefsRepo.isChatHeadsShowName("uid_alice"))

      prefsRepo.setChatHeadsEnabled("uid_bob", true)
      prefsRepo.setChatHeadsShowName("uid_bob", true)
      prefsRepo.clearUserSecurityData("uid_bob")
      assertFalse(prefsRepo.isChatHeadsEnabled("uid_bob"))
      assertFalse(prefsRepo.isChatHeadsShowName("uid_bob"))
    }

  @Test
  fun `controller returns false and never starts service when overlay permission is missing`() {
    val fakePort = FakeChatHeadServicePort(overlayGranted = false)
    val controller = ChatHeadController(fakePort)

    val shown =
      controller.showOrUpdateBubble(
        ChatHeadBubble(id = "peer_1", peerUid = "peer_1", displayName = "Alice")
      )

    assertFalse(shown)
    assertEquals(0, fakePort.startCount)
    assertTrue(fakePort.stopCount >= 1)
    assertTrue(controller.bubbles.value.isEmpty())
  }

  @Test
  fun `controller merges unread count, caps at 5 bubbles, and stops service when empty`() {
    val fakePort = FakeChatHeadServicePort(overlayGranted = true)
    val controller = ChatHeadController(fakePort)

    for (i in 1..6) {
      assertTrue(
        controller.showOrUpdateBubble(
          ChatHeadBubble(id = "peer_$i", peerUid = "peer_$i", unreadCount = 1)
        )
      )
    }

    assertEquals(5, controller.bubbles.value.size)
    assertEquals("peer_6", controller.bubbles.value.first().id)
    assertFalse(controller.bubbles.value.any { it.id == "peer_1" })

    // Re-trigger peer_6 with unreadCount = 0 to increment existing count
    assertTrue(
      controller.showOrUpdateBubble(
        ChatHeadBubble(id = "peer_6", peerUid = "peer_6", unreadCount = 0)
      )
    )
    assertEquals(2, controller.bubbles.value.first { it.id == "peer_6" }.unreadCount)

    controller.dismissForPeer("peer_6")
    assertEquals(4, controller.bubbles.value.size)

    val stopsBeforeClear = fakePort.stopCount
    controller.clearAllAndStop()
    assertTrue(controller.bubbles.value.isEmpty())
    assertEquals(stopsBeforeClear + 1, fakePort.stopCount)
  }

  @Test
  fun `worker triggers chat heads with privacy defaults when enabled and overlay granted`() =
    runBlocking {
      Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
      Shadows.shadowOf(notificationManager).setNotificationsEnabled(true)

      prefsRepo.setChatHeadsEnabled("uid_self", true)
      prefsRepo.setChatHeadsShowName("uid_self", false)
      prefsRepo.upsertLocalContact(
        "uid_self",
        LocalContact(
          uid = "uid_friend",
          username = "sara",
          firstName = "Sara",
          lastName = "Yusuf",
          photoUrl = "https://example.com/sara.png",
        ),
      )

      val triggered = mutableListOf<ChatHeadBubble>()
      val port =
        object : RelayInboxNotificationPort {
          override suspend fun fetchReadyMessageMeta(
            uid: String,
            limit: Int,
          ): List<RelayNotificationMeta> =
            listOf(
              RelayNotificationMeta("m1", sentAtMs = 1_700_000_001_000L, senderUid = "uid_friend"),
              RelayNotificationMeta("m2", sentAtMs = 1_700_000_002_000L, senderUid = "uid_friend"),
              RelayNotificationMeta("m3", sentAtMs = 1_700_000_003_000L, senderUid = "uid_stranger"),
            )
        }

      val runner =
        InboundRelayNotificationRunner(
          context = app,
          isAppForeground = { false },
          currentUidProvider = { "uid_self" },
          inboxPort = port,
          prefsRepo = prefsRepo,
          overlayPermissionChecker = { true },
          onTriggerChatHead = { triggered.add(it) },
        )

      val result = runner.execute()
      assertEquals(ListenableWorker.Result.success(), result)
      assertEquals(2, triggered.size)

      val friendBubble = triggered.first { it.id == "uid_friend" }
      assertEquals(2, friendBubble.unreadCount)
      assertFalse(friendBubble.showName)
      assertNull(friendBubble.displayName)
      assertEquals("https://example.com/sara.png", friendBubble.photoUrl)

      val strangerBubble = triggered.first { it.id == ChatHeadController.GENERIC_BUBBLE_ID }
      assertTrue(strangerBubble.isGeneric)
      assertFalse(strangerBubble.showName)
      assertNull(strangerBubble.displayName)

      // Generic notification is also posted
      assertEquals(1, Shadows.shadowOf(notificationManager).allNotifications.size)
    }

  @Test
  fun `worker shows sender name on known contact bubble when showName preference is true`() =
    runBlocking {
      Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
      Shadows.shadowOf(notificationManager).setNotificationsEnabled(true)

      prefsRepo.setChatHeadsEnabled("uid_self", true)
      prefsRepo.setChatHeadsShowName("uid_self", true)
      prefsRepo.upsertLocalContact(
        "uid_self",
        LocalContact(uid = "uid_friend", username = "omar", firstName = "Omar", lastName = "Ali"),
      )

      val triggered = mutableListOf<ChatHeadBubble>()
      val runner =
        InboundRelayNotificationRunner(
          context = app,
          isAppForeground = { false },
          currentUidProvider = { "uid_self" },
          inboxPort =
            object : RelayInboxNotificationPort {
              override suspend fun fetchReadyMessageMeta(uid: String, limit: Int) =
                listOf(RelayNotificationMeta("m1", sentAtMs = 1_700_000_005_000L, senderUid = "uid_friend"))
            },
          prefsRepo = prefsRepo,
          overlayPermissionChecker = { true },
          onTriggerChatHead = { triggered.add(it) },
        )

      runner.execute()
      assertEquals(1, triggered.size)
      assertTrue(triggered.single().showName)
      assertEquals("Omar Ali", triggered.single().displayName)
    }

  @Test
  fun `worker posts normal notification without crashing when overlay permission is missing`() =
    runBlocking {
      Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
      Shadows.shadowOf(notificationManager).setNotificationsEnabled(true)
      prefsRepo.setChatHeadsEnabled("uid_self", true)

      val triggered = mutableListOf<ChatHeadBubble>()
      val runner =
        InboundRelayNotificationRunner(
          context = app,
          isAppForeground = { false },
          currentUidProvider = { "uid_self" },
          inboxPort =
            object : RelayInboxNotificationPort {
              override suspend fun fetchReadyMessageMeta(uid: String, limit: Int) =
                listOf(RelayNotificationMeta("m1", sentAtMs = 1_700_000_005_000L, senderUid = "uid_friend"))
            },
          prefsRepo = prefsRepo,
          overlayPermissionChecker = { false },
          onTriggerChatHead = { triggered.add(it) },
        )

      val result = runner.execute()
      assertEquals(ListenableWorker.Result.success(), result)
      assertTrue(triggered.isEmpty())
      assertEquals(1, Shadows.shadowOf(notificationManager).allNotifications.size)
    }

  @Test
  fun `settings tab shows notification enable button and overlay grant button when permissions denied`() {
    Shadows.shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
    Shadows.shadowOf(notificationManager).setNotificationsEnabled(false)

    var notifButtonClicked = false
    var toggledChatHeads: Boolean? = null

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
          onRequestNotificationPermission = { notifButtonClicked = true },
          chatHeadsEnabled = false,
          chatHeadsShowName = false,
          onSetChatHeadsEnabled = { toggledChatHeads = it },
        )
      }
    }

    composeRule.onNodeWithTag("settings_notifications_enable_button")
      .performScrollTo()
      .assertIsDisplayed()
      .performClick()
    assertTrue(notifButtonClicked)

    composeRule.onNodeWithTag("settings_chat_heads_permission_status")
      .performScrollTo()
      .assertIsDisplayed()

    composeRule.onNodeWithTag("settings_chat_heads_grant_button")
      .performScrollTo()
      .assertIsDisplayed()
      .assertIsEnabled()

    // Privacy name toggle stays disabled until chat heads are enabled
    composeRule.onNodeWithTag("settings_chat_heads_show_name_toggle")
      .performScrollTo()
      .assertIsNotEnabled()

    composeRule.onNodeWithTag("settings_chat_heads_toggle")
      .performScrollTo()
      .performClick()
    assertEquals(true, toggledChatHeads)
  }

  @Test
  fun `inbound message in background posts immediate notification with Show bubble action and survives FGS block`() =
    runBlocking {
      Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
      Shadows.shadowOf(notificationManager).setNotificationsEnabled(true)

      prefsRepo.setChatHeadsEnabled("uid_self", true)
      prefsRepo.setChatHeadsShowName("uid_self", false)
      prefsRepo.upsertLocalContact(
        "uid_self",
        LocalContact(uid = "uid_alice", username = "alice", firstName = "Alice", lastName = "Smith"),
      )

      val fakePort =
        FakeChatHeadServicePort(
          overlayGranted = true,
          nextResult = ChatHeadStartResult.ForegroundServiceBlocked("background start denied"),
        )
      val controller = ChatHeadController(fakePort)
      val notifier =
        com.amka.ubayusuf.notifications.BackgroundInboundNotifier(
          context = app,
          prefsRepo = prefsRepo,
          chatHeadController = controller,
          isAppForeground = { false },
          overlayPermissionChecker = { true },
        )

      val outcome =
        notifier.handleInboundMessage(
          selfUid = "uid_self",
          peerUid = "uid_alice",
          peerName = "Alice Smith",
          messageId = "msg_bg_1",
          isMessageRequest = false,
        )

      assertTrue(outcome.notificationPosted)
      assertTrue(outcome.chatHeadResult is ChatHeadStartResult.ForegroundServiceBlocked)
      assertTrue(controller.lastStartResult.value is ChatHeadStartResult.ForegroundServiceBlocked)
      // Bubble stays queued so tapping "Show bubble" or opening app shows it
      assertEquals(1, controller.bubbles.value.size)
      assertEquals("uid_alice", controller.bubbles.value.single().id)
      // Relay ID recorded so WorkManager won't duplicate-notify
      assertTrue("msg_bg_1" in prefsRepo.getNotifiedRelayIds("uid_self"))

      // Normal NotificationCompat notification posted with "Show bubble" action and no plaintext
      val posted = Shadows.shadowOf(notificationManager).allNotifications
      assertEquals(1, posted.size)
      val notif = posted.single()
      val actions = notif.actions.orEmpty()
      assertTrue(actions.any { it.title?.toString() == app.getString(R.string.chat_heads_action_show_bubble) })
      val body = notif.extras.getCharSequence(android.app.Notification.EXTRA_TEXT)?.toString().orEmpty()
      assertFalse(body.contains("Alice"))
      assertEquals(app.getString(R.string.notif_new_message_body), body)

      // Returning to foreground retries pending blocked bubble successfully
      fakePort.nextResult = ChatHeadStartResult.Started
      val retryRes = controller.retryStartIfPending()
      assertTrue(retryRes is ChatHeadStartResult.Started)
      assertEquals(2, fakePort.startCount)
      // Subsequent foreground check is a no-op
      assertNull(controller.retryStartIfPending())
    }

  @Test
  fun `background notifier skips notification when app is in foreground`() = runBlocking {
    Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    Shadows.shadowOf(notificationManager).setNotificationsEnabled(true)

    val fakePort = FakeChatHeadServicePort(overlayGranted = true)
    val controller = ChatHeadController(fakePort)
    val notifier =
      com.amka.ubayusuf.notifications.BackgroundInboundNotifier(
        context = app,
        prefsRepo = prefsRepo,
        chatHeadController = controller,
        isAppForeground = { true },
        overlayPermissionChecker = { true },
      )

    val outcome =
      notifier.handleInboundMessage(
        selfUid = "uid_self",
        peerUid = "uid_alice",
        peerName = "Alice",
        messageId = "msg_fg_1",
        isMessageRequest = false,
      )

    assertFalse(outcome.notificationPosted)
    assertNull(outcome.chatHeadResult)
    assertEquals(0, Shadows.shadowOf(notificationManager).allNotifications.size)
    assertEquals(0, fakePort.startCount)
  }

  @Test
  fun `worker skips notification when permission denied or app is foreground`() = runBlocking {
    // 1. Permission denied
    Shadows.shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
    Shadows.shadowOf(notificationManager).setNotificationsEnabled(false)
    val port =
      object : RelayInboxNotificationPort {
        override suspend fun fetchReadyMessageMeta(uid: String, limit: Int) =
          listOf(RelayNotificationMeta("m_perm", sentAtMs = 1_700_000_010_000L, senderUid = "uid_friend"))
      }
    val deniedRunner =
      InboundRelayNotificationRunner(
        context = app,
        isAppForeground = { false },
        currentUidProvider = { "uid_self" },
        inboxPort = port,
        prefsRepo = prefsRepo,
        overlayPermissionChecker = { false },
      )
    assertEquals(ListenableWorker.Result.success(), deniedRunner.execute())
    assertEquals(0, Shadows.shadowOf(notificationManager).allNotifications.size)
    assertFalse("m_perm" in prefsRepo.getNotifiedRelayIds("uid_self"))

    // 2. App in foreground
    Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    Shadows.shadowOf(notificationManager).setNotificationsEnabled(true)
    val fgRunner =
      InboundRelayNotificationRunner(
        context = app,
        isAppForeground = { true },
        currentUidProvider = { "uid_self" },
        inboxPort = port,
        prefsRepo = prefsRepo,
        overlayPermissionChecker = { false },
      )
    assertEquals(ListenableWorker.Result.success(), fgRunner.execute())
    assertEquals(0, Shadows.shadowOf(notificationManager).allNotifications.size)
  }

  @Test
  fun `settings tab shows test notification button and FGS blocked warning note`() {
    Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
    Shadows.shadowOf(notificationManager).setNotificationsEnabled(true)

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
          chatHeadsEnabled = true,
          chatHeadStartResult = ChatHeadStartResult.ForegroundServiceBlocked("blocked"),
        )
      }
    }

    composeRule.onNodeWithTag("settings_notifications_test_button")
      .performScrollTo()
      .assertIsDisplayed()
      .performClick()

    composeRule.onNodeWithTag("settings_notifications_test_status")
      .performScrollTo()
      .assertIsDisplayed()

    composeRule.onNodeWithTag("settings_chat_heads_fgs_blocked_note")
      .performScrollTo()
      .assertIsDisplayed()

    assertEquals(1, Shadows.shadowOf(notificationManager).allNotifications.size)
  }

  private class FakeChatHeadServicePort(
    var overlayGranted: Boolean,
    var nextResult: ChatHeadStartResult = ChatHeadStartResult.Started,
  ) : ChatHeadServicePort {
    var startCount = 0
    var stopCount = 0

    override fun canDrawOverlays(): Boolean = overlayGranted

    override fun ensureServiceRunning(): ChatHeadStartResult {
      startCount++
      return nextResult
    }

    override fun stopService() {
      stopCount++
    }
  }
}
