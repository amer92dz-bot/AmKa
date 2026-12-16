package com.amka.ubayusuf.notifications

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.util.Log
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.amka.ubayusuf.MainActivity
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
class InboundNotificationWorkerTest {

  @get:Rule val tempFolder = TemporaryFolder()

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
        produceFile = { File(tempFolder.root, "notif_prefs.preferences_pb") },
      )
    prefsRepo = UserPreferencesRepository(dataStore)

    runCatching { WorkManager.getInstance(app) }.onFailure {
      WorkManager.initialize(
        app,
        Configuration.Builder()
          .setMinimumLoggingLevel(Log.DEBUG)
          .setExecutor(Executors.newSingleThreadExecutor())
          .build(),
      )
    }
  }

  @After
  fun tearDown() {
    InboundNotificationWorker.testRunnerProvider = null
    runCatching { InboundNotificationScheduler.cancelAll(app) }
    dataStoreScope.cancel()
  }

  @Test
  fun `no ready messages returns success and posts no notification`() = runBlocking {
    val port = FakeRelayInboxNotificationPort(emptyList())
    val runner =
      InboundRelayNotificationRunner(
        context = app,
        isAppForeground = { false },
        currentUidProvider = { "uid_alice" },
        inboxPort = port,
        prefsRepo = prefsRepo,
        expectedUid = "uid_alice",
      )

    val result = runner.execute()

    assertEquals(ListenableWorker.Result.success(), result)
    assertEquals(1, port.fetchCount)
    assertEquals(0, Shadows.shadowOf(notificationManager).allNotifications.size)
  }

  @Test
  fun `unseen ready messages post generic E2EE-safe notification targeting MainActivity`() =
    runBlocking {
      val port =
        FakeRelayInboxNotificationPort(
          listOf(RelayNotificationMeta(messageId = "secret_msg_1", sentAtMs = 1_700_000_000_000L))
        )
      val runner =
        InboundRelayNotificationRunner(
          context = app,
          isAppForeground = { false },
          currentUidProvider = { "uid_alice" },
          inboxPort = port,
          prefsRepo = prefsRepo,
          expectedUid = "uid_alice",
        )

      val result = runner.execute()

      assertEquals(ListenableWorker.Result.success(), result)
      val posted = Shadows.shadowOf(notificationManager).allNotifications
      assertEquals(1, posted.size)

      val notification = posted.first()
      assertEquals(InboundNotificationHelper.CHANNEL_ID_MESSAGES, notification.channelId)
      assertEquals(Notification.VISIBILITY_PRIVATE, notification.visibility)
      val extras = notification.extras
      assertEquals(
        app.getString(R.string.notif_new_message_title),
        extras.getCharSequence(Notification.EXTRA_TITLE)?.toString(),
      )
      assertEquals(
        app.getString(R.string.notif_new_message_body),
        extras.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
      )
      // Ensure message IDs, UIDs, or ciphertext never appear in notification text
      val renderedText =
        "${extras.getCharSequence(Notification.EXTRA_TITLE)} ${extras.getCharSequence(Notification.EXTRA_TEXT)}"
      assertTrue(!renderedText.contains("secret_msg_1"))
      assertTrue(!renderedText.contains("uid_alice"))

      val shadowPendingIntent = Shadows.shadowOf(notification.contentIntent)
      assertEquals(
        MainActivity::class.java.name,
        shadowPendingIntent.savedIntent.component?.className,
      )
    }

  @Test
  fun `multiple unseen ready messages show generic count without leaking content`() = runBlocking {
    val port =
      FakeRelayInboxNotificationPort(
        listOf(
          RelayNotificationMeta("msg_1", 10L),
          RelayNotificationMeta("msg_2", 20L),
          RelayNotificationMeta("msg_3", 30L),
        )
      )
    val runner =
      InboundRelayNotificationRunner(
        context = app,
        isAppForeground = { false },
        currentUidProvider = { "uid_alice" },
        inboxPort = port,
        prefsRepo = prefsRepo,
      )

    val result = runner.execute()

    assertEquals(ListenableWorker.Result.success(), result)
    val posted = Shadows.shadowOf(notificationManager).allNotifications
    assertEquals(1, posted.size)
    assertEquals(
      app.getString(R.string.notif_new_messages_body, 3),
      posted.first().extras.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
    )
  }

  @Test
  fun `skips Firestore read and notification when app is in foreground or user signed out`() =
    runBlocking {
      val port =
        FakeRelayInboxNotificationPort(listOf(RelayNotificationMeta("msg_fg", 100L)))

      val fgRunner =
        InboundRelayNotificationRunner(
          context = app,
          isAppForeground = { true },
          currentUidProvider = { "uid_alice" },
          inboxPort = port,
          prefsRepo = prefsRepo,
        )
      assertEquals(ListenableWorker.Result.success(), fgRunner.execute())
      assertEquals(0, port.fetchCount)
      assertEquals(0, Shadows.shadowOf(notificationManager).allNotifications.size)

      val signedOutRunner =
        InboundRelayNotificationRunner(
          context = app,
          isAppForeground = { false },
          currentUidProvider = { null },
          inboxPort = port,
          prefsRepo = prefsRepo,
        )
      assertEquals(ListenableWorker.Result.success(), signedOutRunner.execute())
      assertEquals(0, port.fetchCount)
      assertEquals(0, Shadows.shadowOf(notificationManager).allNotifications.size)
    }

  @Test
  fun `duplicate prevention skips repeat notifications until a new message arrives`() = runBlocking {
    val port =
      FakeRelayInboxNotificationPort(listOf(RelayNotificationMeta("msg_a", 100L)))
    val runner =
      InboundRelayNotificationRunner(
        context = app,
        isAppForeground = { false },
        currentUidProvider = { "uid_alice" },
        inboxPort = port,
        prefsRepo = prefsRepo,
      )

    assertEquals(ListenableWorker.Result.success(), runner.execute())
    assertEquals(1, Shadows.shadowOf(notificationManager).allNotifications.size)

    // Clear system tray notification to prove second run does not re-post for same msg_a
    notificationManager.cancelAll()
    assertEquals(ListenableWorker.Result.success(), runner.execute())
    assertEquals(0, Shadows.shadowOf(notificationManager).allNotifications.size)

    // New unseen message msg_b triggers a fresh notification
    port.items =
      listOf(
        RelayNotificationMeta("msg_a", 100L),
        RelayNotificationMeta("msg_b", 200L),
      )
    assertEquals(ListenableWorker.Result.success(), runner.execute())
    val posted = Shadows.shadowOf(notificationManager).allNotifications
    assertEquals(1, posted.size)
    assertEquals(
      app.getString(R.string.notif_new_message_body),
      posted.first().extras.getCharSequence(Notification.EXTRA_TEXT)?.toString(),
    )
  }

  @Test
  fun `denied POST_NOTIFICATIONS skips posting without crashing`() = runBlocking {
    Shadows.shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
    val port =
      FakeRelayInboxNotificationPort(listOf(RelayNotificationMeta("msg_denied", 100L)))
    val runner =
      InboundRelayNotificationRunner(
        context = app,
        isAppForeground = { false },
        currentUidProvider = { "uid_alice" },
        inboxPort = port,
        prefsRepo = prefsRepo,
      )

    val result = runner.execute()

    assertEquals(ListenableWorker.Result.success(), result)
    assertEquals(0, Shadows.shadowOf(notificationManager).allNotifications.size)
  }

  @Test
  fun `scheduler enqueues 15-minute periodic work and cancels cleanly on sign out`() {
    InboundNotificationScheduler.scheduleForApprovedUser(app, "uid_family_1")

    val workManager = WorkManager.getInstance(app)
    val workInfos =
      workManager
        .getWorkInfosForUniqueWork(InboundNotificationScheduler.uniqueWorkNameForUid("uid_family_1"))
        .get(5, TimeUnit.SECONDS)

    assertEquals(1, workInfos.size)
    val info = workInfos.first()
    assertTrue(
      info.state == WorkInfo.State.ENQUEUED || info.state == WorkInfo.State.RUNNING
    )
    assertTrue(info.tags.contains(InboundNotificationHelper.WORK_TAG_INBOUND))
    assertEquals(
      TimeUnit.MINUTES.toMillis(InboundNotificationScheduler.POLL_INTERVAL_MINUTES),
      info.periodicityInfo?.repeatIntervalMillis,
    )
    assertNotNull(notificationManager.getNotificationChannel(InboundNotificationHelper.CHANNEL_ID_MESSAGES))

    InboundNotificationScheduler.cancelAll(app)

    val cancelledInfos =
      workManager
        .getWorkInfosForUniqueWork(InboundNotificationScheduler.uniqueWorkNameForUid("uid_family_1"))
        .get(5, TimeUnit.SECONDS)
    assertEquals(WorkInfo.State.CANCELLED, cancelledInfos.first().state)
  }

  private class FakeRelayInboxNotificationPort(
    var items: List<RelayNotificationMeta>,
  ) : RelayInboxNotificationPort {
    var fetchCount: Int = 0
      private set

    override suspend fun fetchReadyMessageMeta(
      uid: String,
      limit: Int,
    ): List<RelayNotificationMeta> {
      fetchCount++
      return items.take(limit)
    }
  }
}
