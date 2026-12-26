package com.amka.ubayusuf.ui.shell

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.SecurityAlertDoc
import com.amka.ubayusuf.data.remote.UserProfileDoc
import android.net.Uri
import com.amka.ubayusuf.core.backup.BackupFormatConstants
import com.amka.ubayusuf.data.backup.DriveAuthOutcome
import com.amka.ubayusuf.data.backup.DriveAuthorizationHelper
import com.amka.ubayusuf.data.update.AppUpdateInstallState
import com.amka.ubayusuf.data.update.AppUpdateMetadata
import com.amka.ubayusuf.ui.ContactLookupUiState
import com.amka.ubayusuf.ui.chat.ChatsTab
import com.amka.ubayusuf.ui.components.AmKaAvatar
import com.amka.ubayusuf.ui.theme.LocalAmKaDarkTheme
import com.amka.ubayusuf.ui.update.AppUpdateDialog
import kotlinx.serialization.Serializable

@Serializable data object ChatsRoute
@Serializable data object AdminRoute
@Serializable data object SettingsRoute

enum class ShellTab(
  val route: Any,
  val labelRes: Int,
  val icon: ImageVector,
  val tag: String,
) {
  CHATS(ChatsRoute, R.string.nav_chats, Icons.AutoMirrored.Rounded.Chat, "nav_chats"),
  ADMIN(AdminRoute, R.string.nav_admin, Icons.Rounded.AdminPanelSettings, "nav_admin"),
  SETTINGS(SettingsRoute, R.string.nav_settings, Icons.Rounded.Settings, "nav_settings"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainShellScreen(
  profile: UserProfileDoc,
  isAdmin: Boolean,
  activeDeviceId: String,
  keyVersion: Long,
  unackedAlerts: List<SecurityAlertDoc>,
  isLocalVaultReady: Boolean,
  familyOverviews: List<FamilyMemberOverview>,
  adminDirectory: List<UserProfileDoc>,
  themeMode: ThemeMode,
  language: AppLanguage,
  isBusy: Boolean,
  errorMessage: String?,
  statusMessage: String?,
  onAcknowledgeAlert: (String) -> Unit,
  onSelectTheme: (ThemeMode) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onUpdatePrivacy: (hideOnline: Boolean, hideLastSeen: Boolean) -> Unit,
  onAdminUpdateStatus: (targetUid: String, newStatus: String) -> Unit,
  onSignOut: () -> Unit,
  onDeleteAccount: () -> Unit,
  onClearFeedback: () -> Unit,
  modifier: Modifier = Modifier,
  conversations: List<ConversationEntity> = emptyList(),
  localContacts: List<LocalContact> = emptyList(),
  contactLookupState: ContactLookupUiState = ContactLookupUiState.Idle,
  onLookupContactByUsername: (String) -> Unit = {},
  onContactSearchQueryChanged: (String) -> Unit = {},
  onConfirmAddContact: (UserProfileDoc) -> Unit = {},
  onClearContactLookup: () -> Unit = {},
  onUpdateUsername: (newUsername: String, successMessage: String) -> Unit = { _, _ -> },
  onOpenConversation: (peerUid: String, peerName: String) -> Unit = { _, _ -> },
  updateInstallState: AppUpdateInstallState = AppUpdateInstallState.Idle,
  showUpdateDialog: Boolean = false,
  onCheckForUpdates: () -> Unit = {},
  onStartAppUpdate: () -> Unit = {},
  onSnoozeUpdate: () -> Unit = {},
  onCancelUpdateDownload: () -> Unit = {},
  onOpenUnknownSourcesSettings: () -> Unit = {},
  onRetryInstallAfterPermission: () -> Unit = {},
  shouldPromptNotificationPermission: Boolean = false,
  onNotificationPermissionPrompted: () -> Unit = {},
  isSyncDegraded: Boolean = false,
  messageRequests: List<ConversationEntity> = emptyList(),
  backupState: BackupOperationState = BackupOperationState.Idle,
  driveAuthorizationHelper: DriveAuthorizationHelper? = null,
  onPrepareDriveBackup: (password: CharArray, includeMedia: Boolean) -> Unit = { _, _ -> },
  onPrepareDriveRestore: (password: CharArray) -> Unit = {},
  onPrepareFileExport: (password: CharArray, includeMedia: Boolean) -> Unit = { _, _ -> },
  onPrepareFileImport: (password: CharArray) -> Unit = {},
  onDriveAuthorized: (accessToken: String) -> Unit = {},
  onDriveAuthDenied: () -> Unit = {},
  onDriveAuthFailed: (String?) -> Unit = {},
  onExportBackupToUri: (Uri) -> Unit = {},
  onInspectImportFromUri: (Uri) -> Unit = {},
  onCancelPendingFileAction: () -> Unit = {},
  onConfirmRestore: () -> Unit = {},
  onCancelRestore: () -> Unit = {},
  onDismissBackupStatus: () -> Unit = {},
  chatHeadsEnabled: Boolean = false,
  chatHeadsShowName: Boolean = false,
  onSetChatHeadsEnabled: (Boolean) -> Unit = {},
  onSetChatHeadsShowName: (Boolean) -> Unit = {},
  chatHeadStartResult: com.amka.ubayusuf.chatheads.ChatHeadStartResult? = null,
  keepConnectedEnabled: Boolean = true,
  onSetKeepConnectedEnabled: (Boolean) -> Unit = {},
) {
  val context = LocalContext.current
  val coroutineScope = rememberCoroutineScope()
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val snackbarHostState = remember { SnackbarHostState() }
  var selectedTab by rememberSaveable { mutableStateOf(ShellTab.CHATS) }
  var hasNotificationPermission by remember {
    mutableStateOf(
      Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
    )
  }
  var showNotificationRationale by rememberSaveable { mutableStateOf(false) }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasNotificationPermission = granted
      showNotificationRationale = !granted
    }

  val driveAuthLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
      val helper = driveAuthorizationHelper
      if (helper == null) {
        onDriveAuthFailed(null)
        return@rememberLauncherForActivityResult
      }
      when (val outcome = helper.handleAuthorizationResult(context, result.resultCode, result.data)) {
        is DriveAuthOutcome.Authorized -> onDriveAuthorized(outcome.accessToken)
        DriveAuthOutcome.Denied -> onDriveAuthDenied()
        is DriveAuthOutcome.Failed -> onDriveAuthFailed(outcome.message)
        is DriveAuthOutcome.ResolutionRequired -> onDriveAuthFailed(null)
      }
    }

  val exportBackupLauncher =
    rememberLauncherForActivityResult(
      ActivityResultContracts.CreateDocument(BackupFormatConstants.EXPORT_MIME_TYPE)
    ) { uri ->
      if (uri != null) {
        onExportBackupToUri(uri)
      } else {
        onCancelPendingFileAction()
      }
    }

  val importBackupLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        onInspectImportFromUri(uri)
      } else {
        onCancelPendingFileAction()
      }
    }

  val launchIncrementalDriveAuth: () -> Unit = {
    val helper = driveAuthorizationHelper
    if (helper == null) {
      onDriveAuthFailed(null)
    } else {
      coroutineScope.launch {
        when (val outcome = helper.requestDriveAppDataAccess(context)) {
          is DriveAuthOutcome.Authorized -> onDriveAuthorized(outcome.accessToken)
          is DriveAuthOutcome.ResolutionRequired -> {
            runCatching {
              driveAuthLauncher.launch(IntentSenderRequest.Builder(outcome.pendingIntent).build())
            }.onFailure { err ->
              onDriveAuthFailed(err.localizedMessage)
            }
          }
          DriveAuthOutcome.Denied -> onDriveAuthDenied()
          is DriveAuthOutcome.Failed -> onDriveAuthFailed(outcome.message)
        }
      }
    }
  }

  LaunchedEffect(shouldPromptNotificationPermission, hasNotificationPermission) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      shouldPromptNotificationPermission &&
      !hasNotificationPermission
    ) {
      onNotificationPermissionPrompted()
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  val visibleTabs =
    remember(isAdmin) {
      if (isAdmin) listOf(ShellTab.CHATS, ShellTab.ADMIN, ShellTab.SETTINGS)
      else listOf(ShellTab.CHATS, ShellTab.SETTINGS)
    }

  LaunchedEffect(backStackEntry) {
    val dest = backStackEntry?.destination?.route.orEmpty()
    selectedTab =
      when {
        dest.contains("AdminRoute") && isAdmin -> ShellTab.ADMIN
        dest.contains("SettingsRoute") -> ShellTab.SETTINGS
        else -> ShellTab.CHATS
      }
  }

  LaunchedEffect(errorMessage, statusMessage) {
    val msg = errorMessage ?: statusMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    onClearFeedback()
  }

  val navigateToTab: (ShellTab) -> Unit = { tab ->
    selectedTab = tab
    navController.navigate(tab.route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BackHandler(enabled = selectedTab != ShellTab.CHATS) {
    navigateToTab(ShellTab.CHATS)
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              AmKaAvatar(
                uid = profile.uid,
                displayName = profile.fullName,
                firstName = profile.firstName,
                photoUrl = profile.photoUrl,
                size = 36.dp,
                modifier = Modifier.testTag("shell_user_avatar"),
              )
              Column {
                Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                Text(
                  text = profile.fullName,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        )
      },
      bottomBar = {
        if (!useRail) {
          NavigationBar(modifier = Modifier.testTag("bottom_navigation_bar")) {
            visibleTabs.forEach { tab ->
              NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { navigateToTab(tab) },
                icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                label = { Text(stringResource(tab.labelRes)) },
                modifier = Modifier.testTag(tab.tag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail(modifier = Modifier.fillMaxHeight().testTag("navigation_rail")) {
            visibleTabs.forEach { tab ->
              NavigationRailItem(
                selected = selectedTab == tab,
                onClick = { navigateToTab(tab) },
                icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                label = { Text(stringResource(tab.labelRes)) },
                modifier = Modifier.testTag("${tab.tag}_rail"),
              )
            }
          }
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            showNotificationRationale &&
            !hasNotificationPermission
          ) {
            ElevatedCard(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 8.dp)
                  .testTag("notif_permission_rationale_card"),
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = stringResource(R.string.notif_permission_rationale_title),
                    style = MaterialTheme.typography.titleSmall,
                  )
                }
                Text(
                  text = stringResource(R.string.notif_permission_rationale_body),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.End,
                ) {
                  TextButton(
                    onClick = { showNotificationRationale = false },
                    modifier =
                      Modifier.heightIn(min = 48.dp).testTag("notif_permission_dismiss_button"),
                  ) {
                    Text(stringResource(R.string.notif_permission_dismiss))
                  }
                  Button(
                    onClick = {
                      showNotificationRationale = false
                      val intent =
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                          putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                      runCatching { context.startActivity(intent) }
                    },
                    modifier =
                      Modifier.heightIn(min = 48.dp).testTag("notif_permission_enable_button"),
                  ) {
                    Text(stringResource(R.string.notif_permission_open_settings))
                  }
                }
              }
            }
          }

          NavHost(
            navController = navController,
            startDestination = ChatsRoute,
            modifier = Modifier.weight(1f).fillMaxWidth(),
          ) {
            composable<ChatsRoute> {
              ChatsTab(
                isLocalVaultReady = isLocalVaultReady,
                conversations = conversations,
                familyOverviews = familyOverviews,
                onOpenChatWithMember = onOpenConversation,
                ownUsername = profile.username,
                localContacts = localContacts,
                contactLookupState = contactLookupState,
                onLookupContactByUsername = onLookupContactByUsername,
                onContactSearchQueryChanged = onContactSearchQueryChanged,
                onConfirmAddContact = onConfirmAddContact,
                onClearContactLookup = onClearContactLookup,
                isSyncDegraded = isSyncDegraded,
                messageRequests = messageRequests,
              )
            }
            composable<AdminRoute> {
              if (isAdmin) {
                AdminPanelTab(
                  currentUid = profile.uid,
                  directory = adminDirectory,
                  isBusy = isBusy,
                  onUpdateStatus = onAdminUpdateStatus,
                )
              } else {
                ChatsTab(
                  isLocalVaultReady = isLocalVaultReady,
                  conversations = conversations,
                  familyOverviews = familyOverviews,
                  onOpenChatWithMember = onOpenConversation,
                  ownUsername = profile.username,
                  localContacts = localContacts,
                  contactLookupState = contactLookupState,
                  onLookupContactByUsername = onLookupContactByUsername,
                  onContactSearchQueryChanged = onContactSearchQueryChanged,
                  onConfirmAddContact = onConfirmAddContact,
                  onClearContactLookup = onClearContactLookup,
                  isSyncDegraded = isSyncDegraded,
                  messageRequests = messageRequests,
                )
              }
            }
            composable<SettingsRoute> {
              SettingsTab(
                profile = profile,
                isAdmin = isAdmin,
                activeDeviceId = activeDeviceId,
                keyVersion = keyVersion,
                themeMode = themeMode,
                language = language,
                isBusy = isBusy,
                onSelectTheme = onSelectTheme,
                onSelectLanguage = onSelectLanguage,
                onUpdatePrivacy = onUpdatePrivacy,
                onSignOut = onSignOut,
                onDeleteAccount = onDeleteAccount,
                onUpdateUsername = onUpdateUsername,
                updateInstallState = updateInstallState,
                onCheckForUpdates = onCheckForUpdates,
                backupState = backupState,
                onStartDriveBackup = { password, includeMedia ->
                  onPrepareDriveBackup(password, includeMedia)
                  launchIncrementalDriveAuth()
                },
                onStartFileExport = { password, includeMedia ->
                  onPrepareFileExport(password, includeMedia)
                  exportBackupLauncher.launch(BackupFormatConstants.DRIVE_APPDATA_FILE_NAME)
                },
                onStartDriveRestore = { password ->
                  onPrepareDriveRestore(password)
                  launchIncrementalDriveAuth()
                },
                onStartFileImport = { password ->
                  onPrepareFileImport(password)
                  importBackupLauncher.launch(arrayOf(BackupFormatConstants.EXPORT_MIME_TYPE, "*/*"))
                },
                onConfirmRestore = onConfirmRestore,
                onCancelRestore = onCancelRestore,
                onDismissBackupStatus = onDismissBackupStatus,
                onRequestNotificationPermission = {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(
                      context,
                      Manifest.permission.POST_NOTIFICATIONS,
                    ) != PackageManager.PERMISSION_GRANTED
                  ) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  } else {
                    val intent =
                      Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                      }
                    runCatching { context.startActivity(intent) }
                  }
                },
                chatHeadsEnabled = chatHeadsEnabled,
                chatHeadsShowName = chatHeadsShowName,
                onSetChatHeadsEnabled = onSetChatHeadsEnabled,
                onSetChatHeadsShowName = onSetChatHeadsShowName,
                chatHeadStartResult = chatHeadStartResult,
                keepConnectedEnabled = keepConnectedEnabled,
                onSetKeepConnectedEnabled = onSetKeepConnectedEnabled,
              )
            }
          }
        }
      }
    }
  }

  val dialogMetadata: AppUpdateMetadata? =
    when (updateInstallState) {
      is AppUpdateInstallState.Available -> updateInstallState.metadata
      is AppUpdateInstallState.Downloading -> updateInstallState.metadata
      is AppUpdateInstallState.Verifying -> updateInstallState.metadata
      is AppUpdateInstallState.PermissionRequired -> updateInstallState.metadata
      is AppUpdateInstallState.Error -> updateInstallState.metadata
      AppUpdateInstallState.Idle,
      AppUpdateInstallState.Checking,
      AppUpdateInstallState.UpToDate -> null
    }
  if (showUpdateDialog && dialogMetadata != null) {
    AppUpdateDialog(
      metadata = dialogMetadata,
      installState = updateInstallState,
      onUpdateNow = onStartAppUpdate,
      onLater = onSnoozeUpdate,
      onCancelDownload = onCancelUpdateDownload,
      onOpenUnknownSourcesSettings = onOpenUnknownSourcesSettings,
      onRetryInstall = onRetryInstallAfterPermission,
    )
  }
}
