package com.amka.ubayusuf

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.firebase.CredentialAuthHelper
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.data.auth.AccountDeletionCoordinator
import com.amka.ubayusuf.data.auth.AuthAndAccountRepository
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.notifications.InboundNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
  private val _isAppForeground = MutableStateFlow(false)
  val isAppForeground: StateFlow<Boolean> = _isAppForeground.asStateFlow()

  internal fun setAppForeground(isForeground: Boolean) {
    _isAppForeground.value = isForeground
  }

  val preferencesRepository = UserPreferencesRepository(application)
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
  val chatRelayRepository =
    com.amka.ubayusuf.data.messaging.ChatRelayRepository(
      sparkProvider = firebaseSparkProvider,
      databaseProvider = databaseProvider,
      signalIdentityManager = signalIdentityManager,
      attachmentStorage = localAttachmentStorage,
      prefsRepo = preferencesRepository,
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

  private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
    container.firebaseSparkProvider.initializeDefaultInstances()
    InboundNotificationHelper.ensureMessageNotificationChannel(this)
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
            applicationScope.launch {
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
