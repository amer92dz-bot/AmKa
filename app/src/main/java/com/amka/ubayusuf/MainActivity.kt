package com.amka.ubayusuf

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.amka.ubayusuf.chatheads.ChatHeadConstants
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.data.auth.AccountGateState
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.notifications.ConnectionKeepAliveService
import com.amka.ubayusuf.notifications.InboundNotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import com.amka.ubayusuf.ui.AppUiState
import com.amka.ubayusuf.ui.AppViewModel
import com.amka.ubayusuf.ui.auth.AuthScreen
import com.amka.ubayusuf.ui.auth.ProfileCompletionCard
import com.amka.ubayusuf.ui.chat.ConversationScreen
import com.amka.ubayusuf.ui.gate.GateScreenKind
import com.amka.ubayusuf.ui.gate.GateStatusScreen
import com.amka.ubayusuf.ui.shell.BackupOperationState
import com.amka.ubayusuf.ui.shell.MainShellScreen
import com.amka.ubayusuf.ui.theme.AmKaTheme

class MainActivity : ComponentActivity() {
  private val pendingChatHeadTarget = MutableStateFlow<Pair<String, String?>?>(null)

  private fun extractChatHeadTarget(intent: Intent?) {
    val peerUid = intent?.getStringExtra(ChatHeadConstants.EXTRA_OPEN_PEER_UID)?.takeIf { it.isNotBlank() }
      ?: return
    val peerName = intent.getStringExtra(ChatHeadConstants.EXTRA_OPEN_PEER_NAME)
    pendingChatHeadTarget.value = peerUid to peerName
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    extractChatHeadTarget(intent)
  }

  override fun onStart() {
    super.onStart()
    val container = (application as? AmKaApplication)?.container ?: return
    val uid = container.currentApprovedUid ?: return
    container.applicationScope.launch {
      val enabled =
        runCatching { container.preferencesRepository.isKeepConnectedEnabled(uid) }
          .getOrDefault(true)
      if (enabled) {
        ConnectionKeepAliveService.startSafely(applicationContext)
      }
    }
  }

  override fun onResume() {
    super.onResume()
    // Close any open floating overlay window when the full app resumes to avoid duplicate UI.
    (application as? AmKaApplication)?.container?.chatHeadController?.closeOverlayOnly()
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    if (savedInstanceState == null) {
      extractChatHeadTarget(intent)
    }
    enableEdgeToEdge()
    val container = (application as AmKaApplication).container
    setContent {
      val appViewModel: AppViewModel =
        viewModel(
          factory =
            AppViewModel.factory(
              prefsRepo = container.preferencesRepository,
              authRepo = container.authAndAccountRepository,
              chatRepo = container.chatRelayRepository,
              isAppForegroundFlow = container.isAppForeground,
              attachmentStorage = container.localAttachmentStorage,
              updateRepo = container.appUpdateRepository,
              backupRepo = container.backupRepository,
              onScheduleBackgroundNotifications = { uid ->
                runCatching {
                  InboundNotificationScheduler.scheduleForApprovedUser(applicationContext, uid)
                }
              },
              onCancelBackgroundNotifications = {
                runCatching { InboundNotificationScheduler.cancelAll(applicationContext) }
                ConnectionKeepAliveService.stopSafely(applicationContext)
              },
              onDismissChatHeadForPeer = container.chatHeadController::dismissForPeer,
              onStopAndClearChatHeads = container.chatHeadController::clearAllAndStop,
              onStartKeepAlive = { uid ->
                container.applicationScope.launch {
                  val enabled =
                    runCatching { container.preferencesRepository.isKeepConnectedEnabled(uid) }
                      .getOrDefault(true)
                  if (enabled && container.isAppForeground.value) {
                    ConnectionKeepAliveService.startSafely(applicationContext)
                  }
                }
              },
              onStopKeepAlive = {
                ConnectionKeepAliveService.stopSafely(applicationContext)
              },
              onApprovedUidChanged = { uid ->
                container.currentApprovedUid = uid
              },
              onActiveDeviceIdChanged = { deviceId ->
                container.currentActiveDeviceId = deviceId
              },
              backgroundSyncScope = container.applicationScope,
            )
        )
      val uiState by appViewModel.uiState.collectAsStateWithLifecycle()
      val chatHeadStartResult by container.chatHeadController.lastStartResult.collectAsStateWithLifecycle()
      val bubbleTarget by pendingChatHeadTarget.collectAsStateWithLifecycle()

      LaunchedEffect(bubbleTarget) {
        val target = bubbleTarget ?: return@LaunchedEffect
        pendingChatHeadTarget.value = null
        appViewModel.handleOpenConversationIntent(target.first, target.second)
      }

      LocalizedLayoutProvider(appLanguage = uiState.preferences.language) { localeState ->
        AmKaTheme(
          themeMode = uiState.preferences.themeMode,
          isArabic = localeState.isArabic,
        ) {
          CompositionLocalProvider(LocalTextStyle provides MaterialTheme.typography.bodyLarge) {
            AmKaRootContent(
              uiState = uiState,
              onSelectTheme = appViewModel::setThemeMode,
              onSelectLanguage = appViewModel::setLanguage,
              onSignInEmail = appViewModel::signInWithEmail,
              onRegisterEmail = appViewModel::registerWithEmail,
              onSignInGoogle = { appViewModel.signInWithGoogle(this@MainActivity) },
              onCompleteProfile = appViewModel::completePendingProfile,
              onReclaimDevice = appViewModel::reclaimDevice,
              onReinitializeEncryptionKeys = appViewModel::reinitializeEncryptionKeys,
              onForgotPassword = { email ->
                appViewModel.sendPasswordReset(
                  email = email,
                  successMsg = getString(R.string.auth_reset_sent),
                )
              },
              onSignOut = appViewModel::signOut,
              onAcknowledgeAlert = appViewModel::acknowledgeSecurityAlert,
              onUpdatePrivacy = appViewModel::updatePrivacy,
              onUpdateUsername = appViewModel::updateUsername,
              onLookupContactByUsername = appViewModel::lookupContactByUsername,
              onContactSearchQueryChanged = appViewModel::onContactSearchQueryChanged,
              onConfirmAddContact = appViewModel::confirmAddContact,
              onClearContactLookup = appViewModel::clearContactLookup,
              onAdminUpdateStatus = appViewModel::adminUpdateStatus,
              onDeleteAccount = appViewModel::deleteMyAccount,
              onOpenConversation = appViewModel::openConversation,
              onCloseConversation = appViewModel::closeConversation,
              onSendMessage = appViewModel::sendEncryptedMessage,
              onDraftChanged = appViewModel::onComposerDraftChanged,
              onPickAttachmentUri = { uri, isImage ->
                appViewModel.selectAttachmentFromUri(this@MainActivity, uri, isImage)
              },
              onClearPendingAttachment = appViewModel::clearPendingAttachment,
              onOpenDocument = { path, mime ->
                appViewModel.openDocumentAttachment(this@MainActivity, path, mime)
              },
              onSelectExpiryMs = appViewModel::selectConversationExpiry,
              onRefreshSafetyNumber = appViewModel::refreshSafetyNumber,
              onVerifyOrAcceptIdentity = appViewModel::verifyOrAcceptPeerIdentity,
              onClearFeedback = appViewModel::clearFeedback,
              onCheckForUpdates = { appViewModel.checkForUpdates(manual = true) },
              onStartAppUpdate = { appViewModel.startAppUpdate(this@MainActivity) },
              onSnoozeUpdate = appViewModel::snoozeCurrentUpdate,
              onCancelUpdateDownload = appViewModel::cancelAppUpdateDownload,
              onOpenUnknownSourcesSettings = {
                appViewModel.openUnknownSourcesSettings(this@MainActivity)
              },
              onRetryInstallAfterPermission = {
                appViewModel.retryInstallAfterPermission(this@MainActivity)
              },
              onMarkNotificationPermissionPrompted = {
                appViewModel.markNotificationPermissionPrompted()
              },
              onAcceptMessageRequest = appViewModel::acceptMessageRequest,
              onDeclineMessageRequest = appViewModel::declineMessageRequest,
              onBlockMessageRequest = appViewModel::blockMessageRequest,
              driveAuthorizationHelper = container.driveAuthorizationHelper,
              onPrepareDriveBackup = appViewModel::prepareDriveBackup,
              onPrepareDriveRestore = appViewModel::prepareDriveRestore,
              onPrepareFileExport = appViewModel::prepareFileExport,
              onPrepareFileImport = appViewModel::prepareFileImport,
              onDriveAuthorized = appViewModel::onDriveAuthorized,
              onDriveAuthDenied = appViewModel::onDriveAuthDenied,
              onDriveAuthFailed = appViewModel::onDriveAuthFailed,
              onExportBackupToUri = appViewModel::exportBackupToUri,
              onInspectImportFromUri = appViewModel::inspectImportFromUri,
              onCancelPendingFileAction = appViewModel::cancelPendingFileAction,
              onConfirmRestore = appViewModel::confirmPendingRestore,
              onCancelRestore = appViewModel::cancelPendingRestore,
              onDismissBackupStatus = appViewModel::dismissBackupStatus,
              onSetChatHeadsEnabled = appViewModel::setChatHeadsEnabled,
              onSetChatHeadsShowName = appViewModel::setChatHeadsShowName,
              chatHeadStartResult = chatHeadStartResult,
              onSetKeepConnectedEnabled = appViewModel::setKeepConnectedEnabled,
              onEditMessage = appViewModel::editMessage,
              onDeleteForMe = appViewModel::deleteMessageForMe,
              onDeleteForBoth = appViewModel::deleteMessageForBoth,
              onOpenInFloatingWindow = { peerUid, peerName, photoUrl ->
                if (!com.amka.ubayusuf.chatheads.OverlayPermissionHelper.canDrawOverlays(this@MainActivity)) {
                  appViewModel.showErrorMessage(getString(R.string.chat_overlay_permission_required))
                } else {
                  val bubble =
                    com.amka.ubayusuf.chatheads.ChatHeadBubble(
                      id = container.chatHeadController.resolveBubbleId(peerUid, isGeneric = false),
                      peerUid = peerUid,
                      displayName = peerName,
                      photoUrl = photoUrl,
                      unreadCount = 1,
                      showName = uiState.chatHeadsShowName,
                    )
                  container.chatHeadController.openOverlay(bubble)
                }
              },
            )
          }
        }
      }
    }
  }
}

@Composable
fun AmKaRootContent(
  uiState: AppUiState,
  onSelectTheme: (com.amka.ubayusuf.core.preferences.ThemeMode) -> Unit,
  onSelectLanguage: (com.amka.ubayusuf.core.preferences.AppLanguage) -> Unit,
  onSignInEmail: (String, String) -> Unit,
  onRegisterEmail: (String, String, String, String, String, String) -> Unit,
  onSignInGoogle: () -> Unit,
  onCompleteProfile: (String, String, String, String) -> Unit,
  onReclaimDevice: () -> Unit,
  onReinitializeEncryptionKeys: () -> Unit = {},
  onForgotPassword: (String) -> Unit,
  onSignOut: () -> Unit,
  onAcknowledgeAlert: (String) -> Unit,
  onUpdatePrivacy: (Boolean, Boolean) -> Unit,
  onAdminUpdateStatus: (String, String) -> Unit,
  onDeleteAccount: () -> Unit,
  onUpdateUsername: (String, String) -> Unit = { _, _ -> },
  onLookupContactByUsername: (String) -> Unit = {},
  onContactSearchQueryChanged: (String) -> Unit = {},
  onConfirmAddContact: (com.amka.ubayusuf.data.remote.UserProfileDoc) -> Unit = {},
  onClearContactLookup: () -> Unit = {},
  onOpenConversation: (String, String) -> Unit = { _, _ -> },
  onCloseConversation: () -> Unit = {},
  onSendMessage: (String) -> Unit = {},
  onDraftChanged: (String) -> Unit = {},
  onPickAttachmentUri: (Uri, Boolean) -> Unit = { _, _ -> },
  onClearPendingAttachment: () -> Unit = {},
  onOpenDocument: (String, String?) -> Unit = { _, _ -> },
  onSelectExpiryMs: (Long) -> Unit = {},
  onRefreshSafetyNumber: () -> Unit = {},
  onVerifyOrAcceptIdentity: () -> Unit = {},
  onClearFeedback: () -> Unit,
  onCheckForUpdates: () -> Unit = {},
  onStartAppUpdate: () -> Unit = {},
  onSnoozeUpdate: () -> Unit = {},
  onCancelUpdateDownload: () -> Unit = {},
  onOpenUnknownSourcesSettings: () -> Unit = {},
  onRetryInstallAfterPermission: () -> Unit = {},
  onMarkNotificationPermissionPrompted: () -> Unit = {},
  onAcceptMessageRequest: (String) -> Unit = {},
  onDeclineMessageRequest: (String) -> Unit = {},
  onBlockMessageRequest: (String) -> Unit = {},
  driveAuthorizationHelper: com.amka.ubayusuf.data.backup.DriveAuthorizationHelper? = null,
  onPrepareDriveBackup: (CharArray, Boolean) -> Unit = { _, _ -> },
  onPrepareDriveRestore: (CharArray) -> Unit = {},
  onPrepareFileExport: (CharArray, Boolean) -> Unit = { _, _ -> },
  onPrepareFileImport: (CharArray) -> Unit = {},
  onDriveAuthorized: (String) -> Unit = {},
  onDriveAuthDenied: () -> Unit = {},
  onDriveAuthFailed: (String?) -> Unit = {},
  onExportBackupToUri: (Uri) -> Unit = {},
  onInspectImportFromUri: (Uri) -> Unit = {},
  onCancelPendingFileAction: () -> Unit = {},
  onConfirmRestore: () -> Unit = {},
  onCancelRestore: () -> Unit = {},
  onDismissBackupStatus: () -> Unit = {},
  onSetChatHeadsEnabled: (Boolean) -> Unit = {},
  onSetChatHeadsShowName: (Boolean) -> Unit = {},
  chatHeadStartResult: com.amka.ubayusuf.chatheads.ChatHeadStartResult? = null,
  onSetKeepConnectedEnabled: (Boolean) -> Unit = {},
  onEditMessage: (String, String) -> Unit = { _, _ -> },
  onDeleteForMe: (String) -> Unit = {},
  onDeleteForBoth: (String) -> Unit = {},
  onOpenInFloatingWindow: ((String, String, String?) -> Unit)? = null,
) {
  val resolvedErrorMessage =
    uiState.errorMessageRes?.let { stringResource(it) } ?: uiState.errorMessage

  when (val gate = uiState.gateState) {
    is AccountGateState.Approved -> {
      key(gate.profile.uid) {
        val activeConv = uiState.activeConversation
        if (activeConv != null) {
          val peerOverview =
            uiState.familyOverviews.firstOrNull { it.profile.uid == activeConv.peerUid }
          val peerProfile = peerOverview?.profile
          val localContact =
            uiState.localContacts.firstOrNull { it.uid == activeConv.peerUid }
          val resolvedPeer =
            com.amka.ubayusuf.chatheads.PeerDisplayNameResolver.resolve(
              peerUid = activeConv.peerUid,
              localContact = localContact,
              profile = peerProfile,
              conversationNameSnapshot = activeConv.conversation?.peerNameSnapshot,
              hintDisplayName = activeConv.peerName,
            )
          val canonicalPeerName =
            resolvedPeer.displayName.ifBlank { stringResource(R.string.chat_overlay_family_member) }
          val isIncomingRequest =
            activeConv.conversation?.requestStatus == ConversationEntity.REQUEST_INCOMING_PENDING
          ConversationScreen(
            selfUid = gate.profile.uid,
            peerName = canonicalPeerName,
            conversation = activeConv.conversation,
            messages = activeConv.messages,
            safetyNumberInfo = activeConv.safetyNumberInfo,
            isBusy = uiState.isBusy,
            errorMessage = resolvedErrorMessage,
            onBack = onCloseConversation,
            onSendMessage = onSendMessage,
            onDraftChanged = onDraftChanged,
            pendingAttachment = uiState.pendingAttachment,
            onPickAttachmentUri = onPickAttachmentUri,
            onClearPendingAttachment = onClearPendingAttachment,
            onOpenDocument = onOpenDocument,
            onSelectExpiryMs = onSelectExpiryMs,
            onOpenSafetyDialog = onRefreshSafetyNumber,
            onAcceptOrVerifyIdentity = onVerifyOrAcceptIdentity,
            onClearFeedback = onClearFeedback,
            peerUid = activeConv.peerUid,
            peerFirstName = resolvedPeer.firstName ?: peerProfile?.firstName,
            peerPhotoUrl = resolvedPeer.photoUrl ?: peerProfile?.photoUrl,
            peerIsOnline =
              !isIncomingRequest &&
                peerOverview?.isOnline == true &&
                peerOverview.profile.hideOnlineStatus == false,
            peerLastSeenAtMs =
              if (!isIncomingRequest && peerOverview?.profile?.hideLastSeen == false) {
                peerOverview.lastSeenAtMs
              } else {
                null
              },
            isPeerTyping = !isIncomingRequest && activeConv.isPeerTyping,
            isSyncDegraded = uiState.isSyncDegraded,
            onAcceptRequest = { onAcceptMessageRequest(activeConv.peerUid) },
            onDeclineRequest = { onDeclineMessageRequest(activeConv.peerUid) },
            onBlockRequest = { onBlockMessageRequest(activeConv.peerUid) },
            onEditMessage = onEditMessage,
            onDeleteForMe = onDeleteForMe,
            onDeleteForBoth = onDeleteForBoth,
            onOpenInFloatingWindow =
              onOpenInFloatingWindow?.let { callback ->
                { callback(activeConv.peerUid, canonicalPeerName, resolvedPeer.photoUrl ?: peerProfile?.photoUrl) }
              },
          )
        } else {
          MainShellScreen(
            profile = gate.profile,
            isAdmin = gate.isAdmin,
            activeDeviceId = gate.activeDeviceId,
            keyVersion = gate.securityState?.keyVersion ?: 1L,
            unackedAlerts = gate.unackedAlerts,
            isLocalVaultReady = uiState.isLocalVaultReady,
            familyOverviews = uiState.familyOverviews,
            adminDirectory = uiState.adminDirectory,
            themeMode = uiState.preferences.themeMode,
            language = uiState.preferences.language,
            isBusy = uiState.isBusy,
            isSyncDegraded = uiState.isSyncDegraded,
            errorMessage = resolvedErrorMessage,
            statusMessage = uiState.statusMessage,
            onAcknowledgeAlert = onAcknowledgeAlert,
            onSelectTheme = onSelectTheme,
            onSelectLanguage = onSelectLanguage,
            onUpdatePrivacy = onUpdatePrivacy,
            onAdminUpdateStatus = onAdminUpdateStatus,
            onSignOut = onSignOut,
            onDeleteAccount = onDeleteAccount,
            onClearFeedback = onClearFeedback,
            conversations = uiState.conversations,
            localContacts = uiState.localContacts,
            contactLookupState = uiState.contactLookupState,
            onLookupContactByUsername = onLookupContactByUsername,
            onContactSearchQueryChanged = onContactSearchQueryChanged,
            onConfirmAddContact = onConfirmAddContact,
            onClearContactLookup = onClearContactLookup,
            onUpdateUsername = onUpdateUsername,
            onOpenConversation = onOpenConversation,
            updateInstallState = uiState.updateInstallState,
            showUpdateDialog = uiState.showUpdateDialog,
            onCheckForUpdates = onCheckForUpdates,
            onStartAppUpdate = onStartAppUpdate,
            onSnoozeUpdate = onSnoozeUpdate,
            onCancelUpdateDownload = onCancelUpdateDownload,
            onOpenUnknownSourcesSettings = onOpenUnknownSourcesSettings,
            onRetryInstallAfterPermission = onRetryInstallAfterPermission,
            shouldPromptNotificationPermission = !uiState.preferences.notificationPermissionPrompted,
            onNotificationPermissionPrompted = onMarkNotificationPermissionPrompted,
            messageRequests = uiState.messageRequests,
            backupState = uiState.backupState,
            driveAuthorizationHelper = driveAuthorizationHelper,
            onPrepareDriveBackup = onPrepareDriveBackup,
            onPrepareDriveRestore = onPrepareDriveRestore,
            onPrepareFileExport = onPrepareFileExport,
            onPrepareFileImport = onPrepareFileImport,
            onDriveAuthorized = onDriveAuthorized,
            onDriveAuthDenied = onDriveAuthDenied,
            onDriveAuthFailed = onDriveAuthFailed,
            onExportBackupToUri = onExportBackupToUri,
            onInspectImportFromUri = onInspectImportFromUri,
            onCancelPendingFileAction = onCancelPendingFileAction,
            onConfirmRestore = onConfirmRestore,
            onCancelRestore = onCancelRestore,
            onDismissBackupStatus = onDismissBackupStatus,
            chatHeadsEnabled = uiState.chatHeadsEnabled,
            chatHeadsShowName = uiState.chatHeadsShowName,
            onSetChatHeadsEnabled = onSetChatHeadsEnabled,
            onSetChatHeadsShowName = onSetChatHeadsShowName,
            chatHeadStartResult = chatHeadStartResult,
            keepConnectedEnabled = uiState.keepConnectedEnabled,
            onSetKeepConnectedEnabled = onSetKeepConnectedEnabled,
          )
        }
      }
    }

    else -> {
      Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          when (gate) {
            AccountGateState.Loading -> {
              Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
              }
            }

            AccountGateState.Unauthenticated -> {
              AuthScreen(
                isFirebaseConfigured = uiState.isFirebaseConfigured,
                isBusy = uiState.isBusy,
                errorMessage = resolvedErrorMessage,
                statusMessage = uiState.statusMessage,
                currentTheme = uiState.preferences.themeMode,
                currentLanguage = uiState.preferences.language,
                onSelectTheme = onSelectTheme,
                onSelectLanguage = onSelectLanguage,
                onSignInEmail = onSignInEmail,
                onRegisterEmail = onRegisterEmail,
                onSignInGoogle = onSignInGoogle,
                onForgotPassword = onForgotPassword,
                onClearFeedback = onClearFeedback,
              )
            }

            is AccountGateState.NeedsProfileCompletion -> {
              ProfileCompletionCard(
                suggestedFirstName = gate.suggestedFirstName,
                suggestedLastName = gate.suggestedLastName,
                email = gate.email,
                isBusy = uiState.isBusy,
                errorMessage = resolvedErrorMessage,
                onSubmit = onCompleteProfile,
                onSignOut = onSignOut,
              )
            }

            is AccountGateState.DeviceSuperseded -> {
              GateStatusScreen(
                kind = GateScreenKind.SUPERSEDED,
                memberName = gate.profile.fullName,
                bindingSeq = gate.bindingSeq,
                onPrimaryAction = onReclaimDevice,
                errorMessage = resolvedErrorMessage,
                isBusy = uiState.isBusy,
                onSignOut = onSignOut,
                uid = gate.profile.uid,
                firstName = gate.profile.firstName,
                photoUrl = gate.profile.photoUrl,
              )
            }

            is AccountGateState.NeedsLocalIdentityRecovery -> {
              GateStatusScreen(
                kind = GateScreenKind.LOCAL_IDENTITY_RECOVERY,
                memberName = gate.profile.fullName,
                unackedAlerts = gate.unackedAlerts,
                onAcknowledgeAlert = onAcknowledgeAlert,
                onPrimaryAction = onReinitializeEncryptionKeys,
                errorMessage = resolvedErrorMessage,
                isBusy = uiState.isBusy,
                onSignOut = onSignOut,
                uid = gate.profile.uid,
                firstName = gate.profile.firstName,
                photoUrl = gate.profile.photoUrl,
              )
            }

            is AccountGateState.PendingApproval -> {
              GateStatusScreen(
                kind = GateScreenKind.PENDING,
                memberName = gate.profile.fullName,
                unackedAlerts = gate.unackedAlerts,
                onAcknowledgeAlert = onAcknowledgeAlert,
                onSignOut = onSignOut,
                uid = gate.profile.uid,
                firstName = gate.profile.firstName,
                photoUrl = gate.profile.photoUrl,
              )
            }

            is AccountGateState.Rejected -> {
              GateStatusScreen(
                kind = GateScreenKind.REJECTED,
                memberName = gate.profile.fullName,
                onSignOut = onSignOut,
                uid = gate.profile.uid,
                firstName = gate.profile.firstName,
                photoUrl = gate.profile.photoUrl,
              )
            }

            is AccountGateState.Suspended -> {
              GateStatusScreen(
                kind = GateScreenKind.SUSPENDED,
                memberName = gate.profile.fullName,
                onSignOut = onSignOut,
                uid = gate.profile.uid,
                firstName = gate.profile.firstName,
                photoUrl = gate.profile.photoUrl,
              )
            }

            is AccountGateState.DeletedTombstoned -> {
              GateStatusScreen(
                kind = GateScreenKind.DELETED,
                memberName = null,
                onSignOut = onSignOut,
              )
            }

            is AccountGateState.Error -> {
              GateStatusScreen(
                kind = GateScreenKind.ERROR,
                memberName = null,
                errorMessage = gate.message,
                onSignOut = onSignOut,
              )
            }

            is AccountGateState.Approved -> Unit
          }
        }
      }
    }
  }
}
