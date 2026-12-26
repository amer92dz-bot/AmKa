package com.amka.ubayusuf

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.util.Log
import com.amka.ubayusuf.chatheads.AndroidChatHeadServicePort
import com.amka.ubayusuf.chatheads.ChatHeadController
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.diagnostics.DiagnosticLog
import com.amka.ubayusuf.core.firebase.CredentialAuthHelper
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.preferences.UserPreferences
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.data.auth.AccountDeletionCoordinator
import com.amka.ubayusuf.data.auth.AuthAndAccountRepository
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.notifications.BackgroundInboundNotifier
import com.amka.ubayusuf.notifications.ConnectionKeepAliveService
import com.amka.ubayusuf.notifications.InboundNotificationHelper
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppContainer(
  application: Application,
  val applicationScope: CoroutineScope =
    CoroutineScope(
      SupervisorJob() +
        Dispatchers.IO +
        CoroutineExceptionHandler { _, t ->
          Log.w("AmKaApp", "Uncaught coroutine error", t)
          DiagnosticLog.log(DiagnosticLog.TAG_SYNC_ERR, "app:${t::class.java.simpleName}")
        },
    ),
) {
  private val _isAppForeground = MutableStateFlow(false)
  val isAppForeground: StateFlow<Boolean> = _isAppForeground.asStateFlow()

  @Volatile var currentApprovedUid: String? = null
  @Volatile var currentActiveDeviceId: String = ""

  internal fun setAppForeground(isForeground: Boolean) {
    _isAppForeground.value = isForeground
  }

  val preferencesRepository = UserPreferencesRepository(application)
  val userPreferencesState: StateFlow<UserPreferences> =
    preferencesRepository.preferences.stateIn(
      scope = applicationScope,
      started = SharingStarted.Eagerly,
      initialValue = UserPreferences(),
    )
  val chatHeadController = ChatHeadController(AndroidChatHeadServicePort(application))
  val backgroundInboundNotifier =
    BackgroundInboundNotifier(
      context = application,
      prefsRepo = preferencesRepository,
      chatHeadController = chatHeadController,
      isAppForeground = { _isAppForeground.value },
    )
  val vaultKeyManager = KeystoreVaultKeyManager(preferencesRepository)
  val databaseProvider = AmKaDatabaseProvider(application, vaultKeyManager)
  val signalIdentityManager = SignalIdentityManager()
  val firebaseSparkProvider = FirebaseSparkProvider(application)
  val credentialAuthHelper = CredentialAuthHelper(firebaseSparkProvider)
  val deletionCoordinator =
    AccountDeletionCoordinator(
      appContext = application,
      sparkProvider = firebaseSparkProvider,
      prefsRepo = preferencesRepository,
      databaseProvider = databaseProvider,
      credentialAuthHelper = credentialAuthHelper,
    )
  val authAndAccountRepository =
    AuthAndAccountRepository(
      appContext = application,
      sparkProvider = firebaseSparkProvider,
      prefsRepo = preferencesRepository,
      databaseProvider = databaseProvider,
      signalIdentityManager = signalIdentityManager,
      credentialAuthHelper = credentialAuthHelper,
      deletionCoordinator = deletionCoordinator,
    )
  val localAttachmentStorage =
    com.amka.ubayusuf.data.messaging.LocalAttachmentStorage(application)
  private val bgNotifyExceptionHandler =
    CoroutineExceptionHandler { _, t ->
      Log.w("AmKaApp", "Background notify coroutine failed", t)
      DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_SKIPPED, "scope_err:${t::class.java.simpleName}")
    }
  val chatRelayRepository =
    com.amka.ubayusuf.data.messaging.ChatRelayRepository(
      sparkProvider = firebaseSparkProvider,
      databaseProvider = databaseProvider,
      signalIdentityManager = signalIdentityManager,
      attachmentStorage = localAttachmentStorage,
      prefsRepo = preferencesRepository,
      onBackgroundInboundMessage = { selfUid, peerUid, peerName, messageId, isMessageRequest ->
        if (!_isAppForeground.value) {
          applicationScope.launch(bgNotifyExceptionHandler) {
            backgroundInboundNotifier.handleInboundMessage(
              selfUid = selfUid,
              peerUid = peerUid,
              peerName = peerName,
              messageId = messageId,
              isMessageRequest = isMessageRequest,
            )
          }
        }
      },
      onRelayItemsArrived = { selfUid, items ->
        if (!_isAppForeground.value && items.isNotEmpty()) {
          applicationScope.launch(bgNotifyExceptionHandler) {
            backgroundInboundNotifier.handleRelayItemsArrived(
              selfUid = selfUid,
              items = items,
            )
          }
        }
      },
    )
  val appUpdateRepository =
    com.amka.ubayusuf.data.update.AppUpdateRepository(
      appContext = application,
      sparkProvider = firebaseSparkProvider,
      prefsRepo = preferencesRepository,
    )
  val driveAuthorizationHelper =
    com.amka.ubayusuf.data.backup.DriveAuthorizationHelper()
  val backupRepository =
    com.amka.ubayusuf.data.backup.BackupRepository(
      appContext = application,
      databaseProvider = databaseProvider,
      prefsRepo = preferencesRepository,
      attachmentStorage = localAttachmentStorage,
    )
}

class AmKaApplication : Application() {
  lateinit var container: AppContainer
    private set

  private val applicationScope =
    CoroutineScope(
      SupervisorJob() +
        Dispatchers.IO +
        CoroutineExceptionHandler { _, t ->
          Log.w("AmKaApp", "Uncaught app coroutine error", t)
          DiagnosticLog.log(DiagnosticLog.TAG_SYNC_ERR, "app:${t::class.java.simpleName}")
        },
    )

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this, applicationScope)
    container.firebaseSparkProvider.initializeDefaultInstances()
    InboundNotificationHelper.ensureMessageNotificationChannel(this)
    InboundNotificationHelper.ensureChatHeadsNotificationChannel(this)
    InboundNotificationHelper.ensureConnectionNotificationChannel(this)
    registerActivityLifecycleCallbacks(
      object : ActivityLifecycleCallbacks {
        private var startedActivities = 0
        private var isChangingConfigurations = false

        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit

        override fun onActivityStarted(activity: Activity) {
          val wasChanging = isChangingConfigurations
          isChangingConfigurations = false
          if (++startedActivities == 1 && !wasChanging) {
            container.setAppForeground(true)
            InboundNotificationHelper.clearInboundNotifications(this@AmKaApplication)
            container.chatHeadController.retryStartIfPending()
            applicationScope.launch {
              val uid = container.currentApprovedUid
              if (!uid.isNullOrBlank()) {
                val keepConnected =
                  runCatching { container.preferencesRepository.isKeepConnectedEnabled(uid) }
                    .getOrDefault(true)
                if (keepConnected) {
                  ConnectionKeepAliveService.startSafely(this@AmKaApplication)
                }
              }
              container.appUpdateRepository.cleanupLaunchedApkIfReturned()
            }
          }
        }

        override fun onActivityResumed(activity: Activity) = Unit

        override fun onActivityPaused(activity: Activity) = Unit

        override fun onActivityStopped(activity: Activity) {
          isChangingConfigurations = activity.isChangingConfigurations
          if (--startedActivities <= 0) {
            startedActivities = 0
            if (!isChangingConfigurations) {
              container.setAppForeground(false)
            }
          }
        }

        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

        override fun onActivityDestroyed(activity: Activity) = Unit
      }
    )
    applicationScope.launch {
      container.authAndAccountRepository.resumePendingDeletionIfNeeded()
      container.appUpdateRepository.cleanupStaleUpdates()
    }
  }
}
