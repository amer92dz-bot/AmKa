package com.amka.ubayusuf.ui

import android.content.Context
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.unwrapFirebaseException
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferences
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.auth.AccountGateState
import com.amka.ubayusuf.data.auth.AuthAndAccountRepository
import com.amka.ubayusuf.data.auth.SearchQueryClassification
import com.amka.ubayusuf.data.auth.UserSearchNormalization
import com.amka.ubayusuf.data.auth.UserSearchOutcome
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.messaging.AttachmentReadOutcome
import com.amka.ubayusuf.data.messaging.ChatRelayRepository
import com.amka.ubayusuf.data.messaging.LocalAttachmentStorage
import com.amka.ubayusuf.data.messaging.MissingLocalSignalIdentityException
import com.amka.ubayusuf.data.messaging.PeerKeyBundleUnavailableException
import com.amka.ubayusuf.data.messaging.SafetyNumberInfo
import com.amka.ubayusuf.data.messaging.SyncHealthStatus
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.data.update.ApkPrepareAndInstallOutcome
import com.amka.ubayusuf.data.update.AppUpdateCheckOutcome
import com.amka.ubayusuf.data.update.AppUpdateInstallState
import com.amka.ubayusuf.core.backup.BackupErrorKind
import com.amka.ubayusuf.core.backup.BackupException
import com.amka.ubayusuf.data.backup.BackupRepository
import com.amka.ubayusuf.data.update.AppUpdateMetadata
import com.amka.ubayusuf.data.update.AppUpdateRepository
import com.amka.ubayusuf.ui.chat.PendingAttachmentPreview
import com.amka.ubayusuf.ui.shell.BackupOperationKind
import com.amka.ubayusuf.ui.shell.BackupOperationState
import com.amka.ubayusuf.ui.shell.BackupSource
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.File
import java.io.IOException
import java.util.Arrays
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.signal.libsignal.protocol.UntrustedIdentityException

enum class ContactLookupErrorReason {
  NOT_FOUND,
  UNAPPROVED,
  SELF_NOT_ALLOWED,
  BLOCKED_OR_UNAUTHORIZED,
  OWN_USERNAME_REQUIRED,
  INVALID_FORMAT,
  QUERY_TOO_SHORT,
  GENERIC,
}

sealed interface ContactLookupUiState {
  data object Idle : ContactLookupUiState
  data object Searching : ContactLookupUiState
  data class Found(val profile: UserProfileDoc) : ContactLookupUiState
  data class Results(val candidates: List<UserProfileDoc>) : ContactLookupUiState
  data class Error(
    val reason: ContactLookupErrorReason,
    val detail: String? = null,
  ) : ContactLookupUiState
}

data class ActiveConversationTarget(
  val conversationId: String,
  val peerUid: String,
  val peerName: String,
)

data class ActiveConversationUi(
  val conversationId: String,
  val peerUid: String,
  val peerName: String,
  val conversation: ConversationEntity?,
  val messages: List<MessageEntity>,
  val safetyNumberInfo: SafetyNumberInfo?,
  val isPeerTyping: Boolean = false,
)

data class AppUiState(
  val preferences: UserPreferences = UserPreferences(),
  val gateState: AccountGateState = AccountGateState.Loading,
  val isFirebaseConfigured: Boolean = false,
  val isLocalVaultReady: Boolean = false,
  val isBusy: Boolean = false,
  val isSyncDegraded: Boolean = false,
  val errorMessage: String? = null,
  @StringRes val errorMessageRes: Int? = null,
  val statusMessage: String? = null,
  val familyOverviews: List<FamilyMemberOverview> = emptyList(),
  val localContacts: List<LocalContact> = emptyList(),
  val contactLookupState: ContactLookupUiState = ContactLookupUiState.Idle,
  val adminDirectory: List<UserProfileDoc> = emptyList(),
  val conversations: List<ConversationEntity> = emptyList(),
  val messageRequests: List<ConversationEntity> = emptyList(),
  val activeConversation: ActiveConversationUi? = null,
  val pendingAttachment: PendingAttachmentPreview? = null,
  val updateInstallState: AppUpdateInstallState = AppUpdateInstallState.Idle,
  val showUpdateDialog: Boolean = false,
  val backupState: BackupOperationState = BackupOperationState.Idle,
  val chatHeadsEnabled: Boolean = false,
  val chatHeadsShowName: Boolean = false,
  val keepConnectedEnabled: Boolean = true,
)

private data class FeedbackState(
  val errorMessage: String? = null,
  @StringRes val errorMessageRes: Int? = null,
  val statusMessage: String? = null,
)

private data class PendingAttachmentDraft(
  val preview: PendingAttachmentPreview,
  val bytes: ByteArray,
)

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
  private val prefsRepo: UserPreferencesRepository,
  private val authRepo: AuthAndAccountRepository,
  private val chatRepo: ChatRelayRepository,
  private val isAppForegroundFlow: StateFlow<Boolean> = MutableStateFlow(true),
  private val attachmentStorage: LocalAttachmentStorage? = null,
  private val updateRepo: AppUpdateRepository? = null,
  private val backupRepo: BackupRepository? = null,
  private val onScheduleBackgroundNotifications: (String) -> Unit = {},
  private val onCancelBackgroundNotifications: () -> Unit = {},
  private val onDismissChatHeadForPeer: (String) -> Unit = {},
  private val onStopAndClearChatHeads: () -> Unit = {},
  private val onStartKeepAlive: (String) -> Unit = {},
  private val onStopKeepAlive: () -> Unit = {},
  private val onApprovedUidChanged: (String?) -> Unit = {},
  private val onActiveDeviceIdChanged: (String) -> Unit = {},
  private val backgroundSyncScope: CoroutineScope? = null,
) : ViewModel() {

  private val feedback = MutableStateFlow(FeedbackState())
  private val activeActionCount = MutableStateFlow(0)
  private val activeTarget = MutableStateFlow<ActiveConversationTarget?>(null)
  private val safetyNumberState = MutableStateFlow<SafetyNumberInfo?>(null)
  private val pendingAttachmentDraft = MutableStateFlow<PendingAttachmentDraft?>(null)
  private val contactLookupStateFlow = MutableStateFlow<ContactLookupUiState>(ContactLookupUiState.Idle)
  private val updateInstallStateFlow = MutableStateFlow<AppUpdateInstallState>(AppUpdateInstallState.Idle)
  private val showUpdateDialogFlow = MutableStateFlow(false)
  private val backupStateFlow = MutableStateFlow<BackupOperationState>(BackupOperationState.Idle)
  private val pendingDeepLinkPeer = MutableStateFlow<Pair<String, String>?>(null)

  private var lastOnlineSessionProfile: UserProfileDoc? = null
  private var typingClearJob: Job? = null
  private var activeTypingTarget: ActiveConversationTarget? = null
  private var lastTypingSentAtMs: Long = 0L
  private var updateDownloadJob: Job? = null
  private var autoUpdateCheckedUid: String? = null
  private var contactSearchJob: Job? = null
  private var backupJob: Job? = null
  private var pendingDriveAction: BackupOperationKind? = null
  private var pendingBackupPassword: CharArray? = null
  private var pendingBackupIncludeMedia: Boolean = true
  private var pendingRestorePassword: CharArray? = null
  private var pendingRestoreFile: File? = null
  private var pendingRestoreSource: BackupSource? = null

  private val gateFlow: StateFlow<AccountGateState> =
    authRepo
      .observeGateState()
      .stateIn(viewModelScope, SharingStarted.Lazily, AccountGateState.Loading)

  init {
    viewModelScope.launch {
      chatRepo.missingLocalIdentityUid
        .filterNotNull()
        .collect { _ ->
          chatRepo.clearMissingLocalIdentitySignal()
          chatRepo.stopSync()
          authRepo.notifyLocalIdentityChanged()
        }
    }

    viewModelScope.launch {
      authRepo.authUidFlow
        .distinctUntilChanged()
        .collect { uid ->
          if (uid != null) {
            launch { runCatching { authRepo.refreshCurrentUserPhotoUrlSilently() } }
            launch { runCatching { authRepo.backfillSearchFieldsIfNeeded() } }
          }
        }
    }

    viewModelScope.launch {
      gateFlow
        .collect { gate ->
          if (gate is AccountGateState.Loading) return@collect
          val approved = gate as? AccountGateState.Approved
          val approvedUid = approved?.profile?.uid
          onApprovedUidChanged(approvedUid)
          onActiveDeviceIdChanged(approved?.activeDeviceId.orEmpty())
          if (approvedUid == null) {
            chatRepo.stopSync()
            onCancelBackgroundNotifications()
            onStopAndClearChatHeads()
            onStopKeepAlive()
            autoUpdateCheckedUid = null
            updateDownloadJob?.cancel()
            updateDownloadJob = null
            showUpdateDialogFlow.value = false
            updateInstallStateFlow.value = AppUpdateInstallState.Idle
          } else {
            chatRepo.startSyncForUser(approvedUid, backgroundSyncScope ?: viewModelScope)
            onScheduleBackgroundNotifications(approvedUid)
            onStartKeepAlive(approvedUid)
            if (autoUpdateCheckedUid != approvedUid) {
              autoUpdateCheckedUid = approvedUid
              checkForUpdates(manual = false)
            }
          }
        }
    }

    viewModelScope.launch {
      combine(
        gateFlow.map { it as? AccountGateState.Approved }.distinctUntilChanged(),
        isAppForegroundFlow,
      ) { approved, isForeground ->
        approved?.profile to isForeground
      }
        .distinctUntilChanged()
        .collectLatest { (profile, isForeground) ->
          if (profile != null && isForeground) {
            lastOnlineSessionProfile = profile
            authRepo.setOwnPresence(
              uid = profile.uid,
              isOnline = true,
              hideOnlineStatus = profile.hideOnlineStatus,
              hideLastSeen = profile.hideLastSeen,
            )
            while (true) {
              delay(PRESENCE_HEARTBEAT_MS)
              authRepo.setOwnPresence(
                uid = profile.uid,
                isOnline = true,
                hideOnlineStatus = profile.hideOnlineStatus,
                hideLastSeen = profile.hideLastSeen,
              )
            }
          } else {
            val prevProfile = profile ?: lastOnlineSessionProfile
            if (prevProfile != null) {
              clearTypingIndicator()
              authRepo.setOwnPresence(
                uid = prevProfile.uid,
                isOnline = false,
                hideOnlineStatus = prevProfile.hideOnlineStatus,
                hideLastSeen = prevProfile.hideLastSeen,
              )
              if (profile == null) {
                lastOnlineSessionProfile = null
              }
            }
          }
        }
    }
  }

  private val vaultReadyFlow: StateFlow<Boolean> =
    combine(authRepo.authUidFlow, authRepo.localIdentityRefreshTrigger) { uid, _ -> uid }
      .map { uid ->
        if (uid == null) {
          chatRepo.stopSync()
          authRepo.closeLocalVaultSession()
          false
        } else {
          authRepo.ensureLocalVaultOpenForUser(uid)
        }
      }
      .stateIn(viewModelScope, SharingStarted.Lazily, false)

  private val conversationsFlow =
    combine(gateFlow, vaultReadyFlow) { gate, vaultReady ->
        if (gate is AccountGateState.Approved && vaultReady) gate.profile.uid else null
      }
      .flatMapLatest { uid -> chatRepo.observeConversations(uid) }

  private val localContactsFlow =
    gateFlow
      .map { (it as? AccountGateState.Approved)?.profile?.uid }
      .distinctUntilChanged()
      .flatMapLatest { uid -> prefsRepo.observeLocalContacts(uid) }

  private val adminDirectoryFlow =
    gateFlow
      .map { gate ->
        if (gate is AccountGateState.Approved && gate.isAdmin) gate.profile.uid else null
      }
      .distinctUntilChanged()
      .flatMapLatest { adminUid ->
        if (adminUid == null) flowOf(emptyList())
        else authRepo.observeDirectoryMembers(adminUid, isAdmin = true)
      }

  private val knownPeerOverviewsFlow =
    combine(gateFlow, localContactsFlow, conversationsFlow) { gate, contacts, convs ->
      val uid = (gate as? AccountGateState.Approved)?.profile?.uid
      Triple(uid, contacts, convs)
    }.flatMapLatest { (uid, contacts, convs) ->
      if (uid == null) {
        chatRepo.stopSync()
        activeTarget.value = null
        safetyNumberState.value = null
        contactSearchJob?.cancel()
        contactLookupStateFlow.value = ContactLookupUiState.Idle
        flowOf(emptyList())
      } else {
        chatRepo.startSyncForUser(uid, backgroundSyncScope ?: viewModelScope)
        val peerUids =
          (contacts.map { it.uid } +
            convs
              .filter { it.requestStatus != ConversationEntity.REQUEST_DECLINED }
              .map { it.peerUid })
            .filter { it.isNotBlank() && it != uid }
            .distinct()
        authRepo.observeKnownPeerOverviews(
          currentUid = uid,
          peerUids = peerUids,
          fallbackContacts = contacts.associateBy { it.uid },
        ).map { overviews ->
          authRepo.cacheApprovedMembersLocally(uid, overviews)
          overviews
        }
      }
    }

  private val activeConversationFlow =
    combine(gateFlow, vaultReadyFlow, activeTarget, safetyNumberState) { gate, vaultReady, target, safety ->
        val uid = if (gate is AccountGateState.Approved && vaultReady) gate.profile.uid else null
        Triple(uid, target, safety)
      }
      .flatMapLatest { (uid, target, safety) ->
        if (uid == null || target == null) {
          flowOf(null)
        } else {
          combine(
            chatRepo.observeConversation(uid, target.conversationId),
            chatRepo.observeMessages(uid, target.conversationId),
            chatRepo.observePeerTyping(uid, target.peerUid, target.conversationId),
          ) { conv, msgs, isPeerTyping ->
            val isIncomingPending = conv?.requestStatus == ConversationEntity.REQUEST_INCOMING_PENDING
            if (!isIncomingPending && msgs.any { it.senderUid != uid && !it.isRead }) {
              viewModelScope.launch {
                try {
                  chatRepo.markConversationRead(uid, target.conversationId)
                } catch (ce: CancellationException) {
                  throw ce
                } catch (_: Exception) {
                }
              }
            }
            ActiveConversationUi(
              conversationId = target.conversationId,
              peerUid = target.peerUid,
              peerName = target.peerName,
              conversation = conv,
              messages = msgs,
              safetyNumberInfo = safety,
              isPeerTyping = if (isIncomingPending) false else isPeerTyping,
            )
          }
        }
      }

  private val contactsAndChatsFlow =
    combine(
      knownPeerOverviewsFlow,
      localContactsFlow,
      adminDirectoryFlow,
      conversationsFlow,
      activeConversationFlow,
    ) { overviews, contacts, adminList, conversations, activeConv ->
      ChatsBundleState(
        overviews = overviews,
        contacts = contacts,
        adminList = adminList,
        conversations = conversations,
        activeConversation = activeConv,
      )
    }

  private val feedbackAndBusyFlow =
    combine(feedback, activeActionCount, chatRepo.syncState) { fb, count, sync ->
      Triple(fb, count > 0, sync.status == SyncHealthStatus.DEGRADED)
    }

  private val feedbackAndDraftFlow =
    combine(
      feedbackAndBusyFlow,
      pendingAttachmentDraft,
      contactLookupStateFlow,
      combine(updateInstallStateFlow, showUpdateDialogFlow, backupStateFlow) { upd, show, bkp ->
        Triple(upd, show, bkp)
      },
    ) { fbBusySync, draft, lookup, updAndBackup ->
      FeedbackAndAuxState(
        feedback = fbBusySync.first,
        isBusy = fbBusySync.second,
        isSyncDegraded = fbBusySync.third,
        pendingAttachment = draft?.preview,
        contactLookupState = lookup,
        updateInstallState = updAndBackup.first,
        showUpdateDialog = updAndBackup.second,
        backupState = updAndBackup.third,
      )
    }

  private val chatHeadsPrefsFlow: Flow<Triple<Boolean, Boolean, Boolean>> =
    gateFlow
      .map { (it as? AccountGateState.Approved)?.profile?.uid }
      .distinctUntilChanged()
      .flatMapLatest { uid ->
        combine(
          prefsRepo.observeChatHeadsEnabled(uid),
          prefsRepo.observeChatHeadsShowName(uid),
          prefsRepo.observeKeepConnectedEnabled(uid),
        ) { enabled, showName, keepConnected -> Triple(enabled, showName, keepConnected) }
      }

  val uiState: StateFlow<AppUiState> =
    combine(
        combine(prefsRepo.preferences, chatHeadsPrefsFlow) { prefs, chatHeads -> prefs to chatHeads },
        gateFlow,
        vaultReadyFlow,
        feedbackAndDraftFlow,
        contactsAndChatsFlow,
      ) { prefsAndChatHeads, gate, isVaultOpen, aux, bundle ->
        val (prefs, chatHeads) = prefsAndChatHeads
        AppUiState(
          preferences = prefs,
          gateState = gate,
          isFirebaseConfigured = authRepo.isFirebaseConfigured,
          isLocalVaultReady = isVaultOpen,
          isBusy = aux.isBusy,
          isSyncDegraded = aux.isSyncDegraded,
          errorMessage = aux.feedback.errorMessage,
          errorMessageRes = aux.feedback.errorMessageRes,
          statusMessage = aux.feedback.statusMessage,
          familyOverviews = bundle.overviews,
          localContacts = bundle.contacts,
          contactLookupState = aux.contactLookupState,
          adminDirectory = bundle.adminList,
          conversations =
            bundle.conversations.filter {
              it.requestStatus != ConversationEntity.REQUEST_INCOMING_PENDING &&
                it.requestStatus != ConversationEntity.REQUEST_DECLINED
            },
          messageRequests =
            bundle.conversations.filter {
              it.requestStatus == ConversationEntity.REQUEST_INCOMING_PENDING
            },
          activeConversation = bundle.activeConversation,
          pendingAttachment = aux.pendingAttachment,
          updateInstallState = aux.updateInstallState,
          showUpdateDialog = aux.showUpdateDialog,
          backupState = aux.backupState,
          chatHeadsEnabled = chatHeads.first,
          chatHeadsShowName = chatHeads.second,
          keepConnectedEnabled = chatHeads.third,
        )
      }
      .stateIn(viewModelScope, SharingStarted.Lazily, AppUiState())

  init {
    viewModelScope.launch {
      combine(
        pendingDeepLinkPeer,
        gateFlow,
        localContactsFlow,
        conversationsFlow,
      ) { pending, gate, contacts, convs ->
        Triple(pending, gate as? AccountGateState.Approved, contacts to convs)
      }.collect { (pending, approved, lists) ->
        if (pending == null || approved == null) return@collect
        val (peerUid, requestedName) = pending
        val (contacts, convs) = lists
        val contact = contacts.firstOrNull { it.uid == peerUid }
        val conv = convs.firstOrNull { it.peerUid == peerUid }
        if (contact != null || conv != null) {
          val resolvedName =
            requestedName.ifBlank { null }
              ?: contact?.fullName?.ifBlank { null }
              ?: conv?.peerNameSnapshot?.ifBlank { null }
              ?: peerUid
          pendingDeepLinkPeer.value = null
          openConversation(peerUid, resolvedName)
        }
      }
    }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch { prefsRepo.setThemeMode(mode) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { prefsRepo.setLanguage(language) }
  }

  fun clearFeedback() {
    feedback.value =
      feedback.value.copy(errorMessage = null, errorMessageRes = null, statusMessage = null)
  }

  fun signInWithEmail(email: String, password: String) {
    runAction { authRepo.signInWithEmail(email, password) }
  }

  fun registerWithEmail(
    firstName: String,
    lastName: String,
    username: String,
    email: String,
    password: String,
    phoneNumber: String,
  ) {
    runAction { authRepo.registerWithEmail(firstName, lastName, username, email, password, phoneNumber) }
  }

  fun signInWithGoogle(activityContext: Context) {
    runAction {
      authRepo.signInWithGoogle(activityContext).also { res ->
        if (res is AmKaResult.Success) {
          viewModelScope.launch { authRepo.refreshCurrentUserPhotoUrlSilently() }
        }
      }
    }
  }

  fun reclaimDevice() {
    runAction { authRepo.reclaimDeviceForCurrentAccount() }
  }

  fun reinitializeEncryptionKeys() {
    val recoveryUid = (uiState.value.gateState as? AccountGateState.NeedsLocalIdentityRecovery)?.profile?.uid
    runAction {
      authRepo.reinitializeLocalEncryptionKeys().also { res ->
        if (res is AmKaResult.Success) {
          chatRepo.clearMissingLocalIdentitySignal()
          if (recoveryUid != null) {
            chatRepo.invalidateCachedStore(recoveryUid)
          }
        }
      }
    }
  }

  fun completePendingProfile(
    firstName: String,
    lastName: String,
    username: String,
    phoneNumber: String,
  ) {
    runAction { authRepo.completePendingProfile(firstName, lastName, username, phoneNumber) }
  }

  fun updateUsername(newUsername: String, successMsg: String) {
    runAction(successMessage = successMsg) {
      when (val res = authRepo.updateUsername(newUsername)) {
        is AmKaResult.Success -> AmKaResult.Success(Unit)
        is AmKaResult.Error -> AmKaResult.Error(res.message, res.cause)
      }
    }
  }

  fun onContactSearchQueryChanged(rawQuery: String) {
    contactSearchJob?.cancel()
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    if (approved.profile.username.isNullOrBlank()) {
      contactLookupStateFlow.value = ContactLookupUiState.Idle
      return
    }
    val classification = UserSearchNormalization.classifyQuery(rawQuery)
    if (
      classification is SearchQueryClassification.TooShort ||
        classification is SearchQueryClassification.IncompleteEmail
    ) {
      contactLookupStateFlow.value = ContactLookupUiState.Idle
      return
    }
    contactSearchJob =
      viewModelScope.launch {
        delay(CONTACT_SEARCH_DEBOUNCE_MS)
        executeContactSearch(approved = approved, rawQuery = rawQuery)
      }
  }

  fun lookupContactByUsername(rawUsername: String) {
    contactSearchJob?.cancel()
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    contactSearchJob =
      viewModelScope.launch {
        executeContactSearch(approved = approved, rawQuery = rawUsername)
      }
  }

  private suspend fun executeContactSearch(
    approved: AccountGateState.Approved,
    rawQuery: String,
  ) {
    contactLookupStateFlow.value = ContactLookupUiState.Searching
    try {
      contactLookupStateFlow.value =
        when (
          val outcome =
            authRepo.searchUsers(
              selfUid = approved.profile.uid,
              selfUsername = approved.profile.username,
              rawQuery = rawQuery,
            )
        ) {
          is UserSearchOutcome.Results ->
            ContactLookupUiState.Results(outcome.candidates.map { it.toUserProfileDoc() })
          UserSearchOutcome.OwnUsernameRequired ->
            ContactLookupUiState.Error(ContactLookupErrorReason.OWN_USERNAME_REQUIRED)
          UserSearchOutcome.SelfNotAllowed ->
            ContactLookupUiState.Error(ContactLookupErrorReason.SELF_NOT_ALLOWED)
          UserSearchOutcome.Unapproved ->
            ContactLookupUiState.Error(ContactLookupErrorReason.UNAPPROVED)
          UserSearchOutcome.BlockedOrUnauthorized ->
            ContactLookupUiState.Error(ContactLookupErrorReason.BLOCKED_OR_UNAUTHORIZED)
          UserSearchOutcome.QueryTooShort ->
            ContactLookupUiState.Error(ContactLookupErrorReason.QUERY_TOO_SHORT)
          is UserSearchOutcome.Error ->
            ContactLookupUiState.Error(ContactLookupErrorReason.GENERIC, outcome.message)
        }
    } catch (ce: CancellationException) {
      throw ce
    } catch (t: Throwable) {
      contactLookupStateFlow.value =
        ContactLookupUiState.Error(ContactLookupErrorReason.GENERIC, t.localizedMessage)
    }
  }

  fun confirmAddContact(profile: UserProfileDoc) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val selfUid = approved.profile.uid
    if (profile.uid.isBlank() || profile.uid == selfUid) return
    val normalizedUsername = profile.username?.trim().orEmpty()
    viewModelScope.launch {
      activeActionCount.update { it + 1 }
      try {
        prefsRepo.upsertLocalContact(
          uid = selfUid,
          contact =
            LocalContact(
              uid = profile.uid,
              username = normalizedUsername,
              firstName = profile.firstName,
              lastName = profile.lastName,
              photoUrl = profile.photoUrl,
              addedAtMs = System.currentTimeMillis(),
            ),
        )
        contactLookupStateFlow.value = ContactLookupUiState.Idle
        val (convId, wasIncomingPending) =
          chatRepo.prepareAddedContactConversation(selfUid, profile.uid, profile.fullName)
        if (wasIncomingPending) {
          chatRepo.acceptMessageRequest(
            selfUid = selfUid,
            selfDeviceId = approved.activeDeviceId,
            peerUid = profile.uid,
            peerName = profile.fullName,
          )
        } else {
          chatRepo.markConversationRead(selfUid, convId)
        }
        activeTarget.value =
          ActiveConversationTarget(
            conversationId = convId,
            peerUid = profile.uid,
            peerName = profile.fullName,
          )
        safetyNumberState.value = chatRepo.getSafetyNumberInfo(selfUid, profile.uid)
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        feedback.value = resolveErrorFeedback(AmKaResult.Error(t.localizedMessage ?: "", t))
      } finally {
        activeActionCount.update { (it - 1).coerceAtLeast(0) }
      }
    }
  }

  fun clearContactLookup() {
    contactSearchJob?.cancel()
    contactLookupStateFlow.value = ContactLookupUiState.Idle
  }

  fun sendPasswordReset(email: String, successMsg: String) {
    runAction(successMessage = successMsg) { authRepo.sendPasswordReset(email) }
  }

  fun markNotificationPermissionPrompted() {
    viewModelScope.launch { prefsRepo.setNotificationPermissionPrompted(true) }
  }

  fun setChatHeadsEnabled(enabled: Boolean) {
    val uid = (uiState.value.gateState as? AccountGateState.Approved)?.profile?.uid ?: return
    viewModelScope.launch {
      prefsRepo.setChatHeadsEnabled(uid, enabled)
      if (!enabled) {
        onStopAndClearChatHeads()
      }
    }
  }

  fun setChatHeadsShowName(showName: Boolean) {
    val uid = (uiState.value.gateState as? AccountGateState.Approved)?.profile?.uid ?: return
    viewModelScope.launch { prefsRepo.setChatHeadsShowName(uid, showName) }
  }

  fun setKeepConnectedEnabled(enabled: Boolean) {
    val uid = (uiState.value.gateState as? AccountGateState.Approved)?.profile?.uid ?: return
    viewModelScope.launch {
      prefsRepo.setKeepConnectedEnabled(uid, enabled)
      if (enabled) {
        onStartKeepAlive(uid)
      } else {
        onStopKeepAlive()
      }
    }
  }

  fun handleOpenConversationIntent(peerUid: String, peerName: String?) {
    val trimmedUid = peerUid.trim()
    if (trimmedUid.isBlank()) return
    pendingDeepLinkPeer.value = trimmedUid to peerName?.trim().orEmpty()
  }

  fun signOut() {
    viewModelScope.launch {
      activeActionCount.update { it + 1 }
      try {
        val currentUid =
          (uiState.value.gateState as? AccountGateState.Approved)?.profile?.uid
            ?: authRepo.authUidFlow.firstOrNull()
        feedback.value = FeedbackState()
        onCancelBackgroundNotifications()
        onStopAndClearChatHeads()
        onStopKeepAlive()
        onApprovedUidChanged(null)
        if (!currentUid.isNullOrBlank()) {
          runCatching { prefsRepo.clearChatHeadPreferences(currentUid) }
        }
        clearTypingIndicator()
        pendingAttachmentDraft.value = null
        pendingDeepLinkPeer.value = null
        contactSearchJob?.cancel()
        contactLookupStateFlow.value = ContactLookupUiState.Idle
        clearBackupSecretsAndStaging()
        backupStateFlow.value = BackupOperationState.Idle
        chatRepo.stopSync()
        activeTarget.value = null
        safetyNumberState.value = null
        authRepo.signOut()
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        feedback.value = resolveErrorFeedback(AmKaResult.Error(t.localizedMessage ?: "", t))
      } finally {
        activeActionCount.update { (it - 1).coerceAtLeast(0) }
      }
    }
  }

  fun acknowledgeSecurityAlert(alertId: String) {
    runAction { authRepo.acknowledgeSecurityAlert(alertId) }
  }

  fun updatePrivacy(hideOnlineStatus: Boolean, hideLastSeen: Boolean) {
    runAction { authRepo.updatePrivacy(hideOnlineStatus, hideLastSeen) }
  }

  fun adminUpdateStatus(targetUid: String, newStatus: String) {
    runAction { authRepo.adminUpdateMemberStatus(targetUid, newStatus) }
  }

  fun deleteMyAccount() {
    val peers =
      (uiState.value.localContacts.map { it.uid } +
        uiState.value.conversations.map { it.peerUid } +
        uiState.value.messageRequests.map { it.peerUid } +
        uiState.value.familyOverviews.map { it.profile.uid })
        .distinct()
    val currentUid = (uiState.value.gateState as? AccountGateState.Approved)?.profile?.uid
    onCancelBackgroundNotifications()
    onStopAndClearChatHeads()
    onStopKeepAlive()
    onApprovedUidChanged(null)
    onActiveDeviceIdChanged("")
    pendingDeepLinkPeer.value = null
    chatRepo.stopSync()
    runAction {
      if (!currentUid.isNullOrBlank()) {
        runCatching { prefsRepo.clearChatHeadPreferences(currentUid) }
      }
      authRepo.deleteCurrentAccount(peers)
    }
  }

  fun openConversation(peerUid: String, peerName: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val selfUid = approved.profile.uid
    val matchingConv =
      uiState.value.conversations.firstOrNull { it.peerUid == peerUid }
        ?: uiState.value.messageRequests.firstOrNull { it.peerUid == peerUid }
    val isAllowedPeer =
      uiState.value.localContacts.any { it.uid == peerUid } || matchingConv != null
    if (!isAllowedPeer) return
    onDismissChatHeadForPeer(peerUid)
    viewModelScope.launch {
      try {
        val convId = chatRepo.openConversation(selfUid, peerUid, peerName)
        if (matchingConv?.requestStatus != ConversationEntity.REQUEST_INCOMING_PENDING) {
          chatRepo.markConversationRead(selfUid, convId)
        }
        activeTarget.value =
          ActiveConversationTarget(
            conversationId = convId,
            peerUid = peerUid,
            peerName = peerName,
          )
        safetyNumberState.value = chatRepo.getSafetyNumberInfo(selfUid, peerUid)
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        feedback.value = resolveErrorFeedback(AmKaResult.Error(t.localizedMessage ?: "", t))
      }
    }
  }

  fun acceptMessageRequest(peerUid: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val selfUid = approved.profile.uid
    if (peerUid.isBlank() || peerUid == selfUid) return
    runAction {
      val overviewProfile =
        uiState.value.familyOverviews.firstOrNull { it.profile.uid == peerUid }?.profile
      val fetchedProfile = overviewProfile ?: authRepo.fetchUserProfile(peerUid)
      val existingName =
        fetchedProfile?.fullName?.ifBlank { null }
          ?: activeTarget.value?.takeIf { it.peerUid == peerUid }?.peerName?.ifBlank { null }
          ?: uiState.value.messageRequests.firstOrNull { it.peerUid == peerUid }?.peerNameSnapshot?.ifBlank { null }
          ?: peerUid
      prefsRepo.upsertLocalContact(
        uid = selfUid,
        contact =
          LocalContact(
            uid = peerUid,
            username = fetchedProfile?.username?.trim().orEmpty(),
            firstName = fetchedProfile?.firstName?.ifBlank { null } ?: existingName,
            lastName = fetchedProfile?.lastName.orEmpty(),
            photoUrl = fetchedProfile?.photoUrl,
            addedAtMs = System.currentTimeMillis(),
          ),
      )
      val res =
        chatRepo.acceptMessageRequest(
          selfUid = selfUid,
          selfDeviceId = approved.activeDeviceId,
          peerUid = peerUid,
          peerName = existingName,
        )
      safetyNumberState.value = chatRepo.getSafetyNumberInfo(selfUid, peerUid)
      res
    }
  }

  fun declineMessageRequest(peerUid: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val selfUid = approved.profile.uid
    if (peerUid.isBlank() || peerUid == selfUid) return
    viewModelScope.launch {
      activeActionCount.update { it + 1 }
      try {
        chatRepo.declineMessageRequest(selfUid, peerUid)
        if (activeTarget.value?.peerUid == peerUid) {
          closeConversation()
        }
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        feedback.value = resolveErrorFeedback(AmKaResult.Error(t.localizedMessage ?: "", t))
      } finally {
        activeActionCount.update { (it - 1).coerceAtLeast(0) }
      }
    }
  }

  fun blockMessageRequest(peerUid: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val selfUid = approved.profile.uid
    if (peerUid.isBlank() || peerUid == selfUid) return
    runAction {
      val res = authRepo.blockUser(selfUid, peerUid)
      if (res is AmKaResult.Success) {
        chatRepo.declineMessageRequest(selfUid, peerUid)
        if (activeTarget.value?.peerUid == peerUid) {
          closeConversation()
        }
      }
      res
    }
  }

  fun closeConversation() {
    clearTypingIndicator()
    pendingAttachmentDraft.value = null
    activeTarget.value = null
    safetyNumberState.value = null
  }

  fun onComposerDraftChanged(draftText: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val target = activeTarget.value ?: return
    if (uiState.value.activeConversation?.conversation?.requestStatus == ConversationEntity.REQUEST_INCOMING_PENDING) {
      clearTypingIndicator()
      return
    }
    if (draftText.isBlank()) {
      clearTypingIndicator()
      return
    }
    val now = System.currentTimeMillis()
    if (activeTypingTarget != target || (now - lastTypingSentAtMs) >= TYPING_THROTTLE_MS) {
      activeTypingTarget = target
      lastTypingSentAtMs = now
      viewModelScope.launch {
        try {
          chatRepo.setTypingState(
            selfUid = approved.profile.uid,
            peerUid = target.peerUid,
            conversationId = target.conversationId,
            isTyping = true,
          )
        } catch (ce: CancellationException) {
          throw ce
        } catch (_: Exception) {
        }
      }
    }
    typingClearJob?.cancel()
    typingClearJob =
      viewModelScope.launch {
        delay(TYPING_IDLE_CLEAR_MS)
        clearTypingIndicator()
      }
  }

  private fun clearTypingIndicator() {
    typingClearJob?.cancel()
    typingClearJob = null
    val typingTarget = activeTypingTarget ?: return
    activeTypingTarget = null
    lastTypingSentAtMs = 0L
    val selfUid =
      (uiState.value.gateState as? AccountGateState.Approved)?.profile?.uid
        ?: lastOnlineSessionProfile?.uid
        ?: return
    viewModelScope.launch {
      try {
        chatRepo.setTypingState(
          selfUid = selfUid,
          peerUid = typingTarget.peerUid,
          conversationId = typingTarget.conversationId,
          isTyping = false,
        )
      } catch (ce: CancellationException) {
        throw ce
      } catch (_: Exception) {
      }
    }
  }

  fun selectAttachmentFromUri(
    context: Context,
    uri: Uri,
    expectImage: Boolean,
  ) {
    val storage = attachmentStorage ?: LocalAttachmentStorage(context.applicationContext)
    viewModelScope.launch {
      try {
        when (val outcome = storage.readFromContentUri(uri, expectImage)) {
          is AttachmentReadOutcome.Success -> {
            val file = outcome.file
            pendingAttachmentDraft.value =
              PendingAttachmentDraft(
                preview =
                  PendingAttachmentPreview(
                    fileName = file.fileName,
                    mimeType = file.mimeType,
                    sizeBytes = file.sizeBytes,
                    isImage = file.isImage,
                    previewUri = file.uriString,
                  ),
                bytes = file.bytes,
              )
          }
          AttachmentReadOutcome.TooLarge -> {
            feedback.value =
              feedback.value.copy(errorMessage = context.getString(R.string.chat_attachment_too_large))
          }
          AttachmentReadOutcome.EmptyOrUnreadable -> {
            feedback.value =
              feedback.value.copy(errorMessage = context.getString(R.string.chat_attachment_read_error))
          }
        }
      } catch (ce: CancellationException) {
        throw ce
      } catch (_: Throwable) {
        feedback.value =
          feedback.value.copy(errorMessageRes = R.string.chat_attachment_read_error)
      }
    }
  }

  fun clearPendingAttachment() {
    pendingAttachmentDraft.value = null
  }

  fun openDocumentAttachment(
    context: Context,
    localMediaPath: String,
    mimeType: String?,
  ) {
    val storage = attachmentStorage ?: LocalAttachmentStorage(context.applicationContext)
    if (!storage.openDocumentWithIntent(context, localMediaPath, mimeType)) {
      feedback.value =
        feedback.value.copy(errorMessage = context.getString(R.string.chat_attachment_no_viewer))
    }
  }

  fun sendEncryptedMessage(bodyText: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val target = activeTarget.value ?: return
    val pendingDraft = pendingAttachmentDraft.value
    clearTypingIndicator()
    if (pendingDraft != null) {
      pendingAttachmentDraft.value = null
      runAction {
        val res =
          chatRepo.sendEncryptedAttachment(
            selfUid = approved.profile.uid,
            selfDeviceId = approved.activeDeviceId,
            peerUid = target.peerUid,
            peerName = target.peerName,
            fileName = pendingDraft.preview.fileName,
            mimeType = pendingDraft.preview.mimeType,
            rawBytes = pendingDraft.bytes,
            captionText = bodyText,
          )
        safetyNumberState.value = chatRepo.getSafetyNumberInfo(approved.profile.uid, target.peerUid)
        res
      }
    } else {
      runAction {
        val res =
          chatRepo.sendEncryptedMessage(
            selfUid = approved.profile.uid,
            selfDeviceId = approved.activeDeviceId,
            peerUid = target.peerUid,
            peerName = target.peerName,
            bodyText = bodyText,
          )
        safetyNumberState.value = chatRepo.getSafetyNumberInfo(approved.profile.uid, target.peerUid)
        res
      }
    }
  }

  fun editMessage(messageId: String, newText: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    runAction {
      chatRepo.editMessage(
        selfUid = approved.profile.uid,
        selfDeviceId = approved.activeDeviceId,
        messageId = messageId,
        newText = newText,
      )
    }
  }

  fun deleteMessageForMe(messageId: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    runAction {
      chatRepo.deleteMessageForMe(
        selfUid = approved.profile.uid,
        messageId = messageId,
      )
    }
  }

  fun deleteMessageForBoth(messageId: String) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    runAction {
      chatRepo.deleteMessageForBoth(
        selfUid = approved.profile.uid,
        selfDeviceId = approved.activeDeviceId,
        messageId = messageId,
      )
    }
  }

  fun showErrorMessage(message: String) {
    feedback.value = feedback.value.copy(errorMessage = message)
  }

  fun selectConversationExpiry(expiryMs: Long) {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val target = activeTarget.value ?: return
    viewModelScope.launch {
      try {
        chatRepo.updateConversationExpiry(approved.profile.uid, target.conversationId, expiryMs)
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        feedback.value = resolveErrorFeedback(AmKaResult.Error(t.localizedMessage ?: "", t))
      }
    }
  }

  fun refreshSafetyNumber() {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val target = activeTarget.value ?: return
    viewModelScope.launch {
      try {
        safetyNumberState.value = chatRepo.getSafetyNumberInfo(approved.profile.uid, target.peerUid)
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        feedback.value = resolveErrorFeedback(AmKaResult.Error(t.localizedMessage ?: "", t))
      }
    }
  }

  fun verifyOrAcceptPeerIdentity() {
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: return
    val target = activeTarget.value ?: return
    runAction {
      val res =
        chatRepo.verifyOrAcceptPeerIdentity(
          selfUid = approved.profile.uid,
          peerUid = target.peerUid,
          conversationId = target.conversationId,
        )
      safetyNumberState.value = chatRepo.getSafetyNumberInfo(approved.profile.uid, target.peerUid)
      res
    }
  }

  fun checkForUpdates(manual: Boolean) {
    val repo = updateRepo ?: return
    if (uiState.value.gateState !is AccountGateState.Approved) return
    val current = updateInstallStateFlow.value
    if (current is AppUpdateInstallState.Downloading || current is AppUpdateInstallState.Verifying) {
      if (manual) {
        showUpdateDialogFlow.value = true
      }
      return
    }
    if (manual) {
      updateInstallStateFlow.value = AppUpdateInstallState.Checking
    }
    viewModelScope.launch {
      when (val outcome = repo.checkForUpdates(manual = manual)) {
        AppUpdateCheckOutcome.Throttled -> Unit
        AppUpdateCheckOutcome.UpToDate -> {
          if (manual) {
            updateInstallStateFlow.value = AppUpdateInstallState.UpToDate
            showUpdateDialogFlow.value = false
          }
        }
        is AppUpdateCheckOutcome.UpdateAvailable -> {
          updateInstallStateFlow.value = AppUpdateInstallState.Available(outcome.metadata)
          if (manual || !outcome.isSnoozed) {
            showUpdateDialogFlow.value = true
          }
        }
        is AppUpdateCheckOutcome.Error -> {
          if (manual) {
            updateInstallStateFlow.value = AppUpdateInstallState.Error(detail = outcome.message)
          }
        }
      }
    }
  }

  fun openAvailableUpdateDialog() {
    if (currentUpdateMetadata() != null) {
      showUpdateDialogFlow.value = true
    }
  }

  fun snoozeCurrentUpdate() {
    val metadata = currentUpdateMetadata()
    updateDownloadJob?.cancel()
    updateDownloadJob = null
    showUpdateDialogFlow.value = false
    if (metadata != null) {
      updateInstallStateFlow.value = AppUpdateInstallState.Available(metadata)
      viewModelScope.launch {
        updateRepo?.snoozeVersion(metadata.versionCode)
      }
    }
  }

  fun cancelAppUpdateDownload() {
    val metadata = currentUpdateMetadata()
    updateDownloadJob?.cancel()
    updateDownloadJob = null
    updateInstallStateFlow.value =
      if (metadata != null) AppUpdateInstallState.Available(metadata) else AppUpdateInstallState.Idle
  }

  fun startAppUpdate(activityContext: Context) {
    val repo = updateRepo ?: return
    val metadata = currentUpdateMetadata() ?: return
    updateDownloadJob?.cancel()
    updateDownloadJob =
      viewModelScope.launch {
        updateInstallStateFlow.value =
          AppUpdateInstallState.Downloading(
            metadata = metadata,
            progress = null,
            downloadedBytes = 0L,
            totalBytes = metadata.sizeBytes,
          )
        try {
          val outcome =
            repo.downloadVerifyAndInstall(
              metadata = metadata,
              activityContext = activityContext,
              onProgress = { downloaded, total, progress ->
                updateInstallStateFlow.value =
                  AppUpdateInstallState.Downloading(
                    metadata = metadata,
                    progress = progress,
                    downloadedBytes = downloaded,
                    totalBytes = total,
                  )
              },
              onVerifying = {
                updateInstallStateFlow.value = AppUpdateInstallState.Verifying(metadata)
              },
            )
          applyInstallOutcome(metadata, outcome)
        } catch (e: CancellationException) {
          throw e
        }
      }
  }

  fun openUnknownSourcesSettings(activityContext: Context) {
    updateRepo?.openUnknownSourcesSettings(activityContext)
  }

  fun retryInstallAfterPermission(activityContext: Context) {
    val repo = updateRepo ?: return
    val metadata = currentUpdateMetadata() ?: return
    viewModelScope.launch {
      updateInstallStateFlow.value = AppUpdateInstallState.Verifying(metadata)
      val outcome = repo.retryInstallExistingApk(metadata, activityContext)
      applyInstallOutcome(metadata, outcome)
    }
  }

  private fun applyInstallOutcome(
    metadata: AppUpdateMetadata,
    outcome: ApkPrepareAndInstallOutcome,
  ) {
    when (outcome) {
      ApkPrepareAndInstallOutcome.InstallerLaunched -> {
        showUpdateDialogFlow.value = false
        updateInstallStateFlow.value = AppUpdateInstallState.Idle
      }
      ApkPrepareAndInstallOutcome.UnknownSourcesPermissionRequired -> {
        showUpdateDialogFlow.value = true
        updateInstallStateFlow.value = AppUpdateInstallState.PermissionRequired(metadata)
      }
      is ApkPrepareAndInstallOutcome.Failed -> {
        showUpdateDialogFlow.value = true
        updateInstallStateFlow.value =
          AppUpdateInstallState.Error(
            reason = outcome.reason,
            detail = outcome.detail,
            metadata = metadata,
          )
      }
    }
  }

  private fun currentUpdateMetadata(): AppUpdateMetadata? =
    when (val state = updateInstallStateFlow.value) {
      is AppUpdateInstallState.Available -> state.metadata
      is AppUpdateInstallState.Downloading -> state.metadata
      is AppUpdateInstallState.Verifying -> state.metadata
      is AppUpdateInstallState.PermissionRequired -> state.metadata
      is AppUpdateInstallState.Error -> state.metadata
      AppUpdateInstallState.Idle,
      AppUpdateInstallState.Checking,
      AppUpdateInstallState.UpToDate -> null
    }

  fun prepareDriveBackup(password: CharArray, includeMedia: Boolean) {
    wipeBackupPassword()
    pendingBackupPassword = password
    pendingBackupIncludeMedia = includeMedia
    pendingDriveAction = BackupOperationKind.BACKUP_TO_DRIVE
  }

  fun prepareDriveRestore(password: CharArray) {
    wipeRestoreState(clearFile = true)
    pendingRestorePassword = password
    pendingDriveAction = BackupOperationKind.RESTORE_FROM_DRIVE
  }

  fun prepareFileExport(password: CharArray, includeMedia: Boolean) {
    wipeBackupPassword()
    pendingBackupPassword = password
    pendingBackupIncludeMedia = includeMedia
  }

  fun prepareFileImport(password: CharArray) {
    wipeRestoreState(clearFile = true)
    pendingRestorePassword = password
  }

  fun cancelPendingFileAction() {
    wipeBackupPassword()
    wipeRestoreState(clearFile = true)
    if (backupStateFlow.value is BackupOperationState.Working) {
      backupStateFlow.value = BackupOperationState.Idle
    }
  }

  fun onDriveAuthDenied() {
    pendingDriveAction = null
    wipeBackupPassword()
    wipeRestoreState(clearFile = true)
    backupStateFlow.value = BackupOperationState.Error(BackupErrorKind.DRIVE_AUTH_DENIED)
  }

  fun onDriveAuthFailed(message: String?) {
    pendingDriveAction = null
    wipeBackupPassword()
    wipeRestoreState(clearFile = true)
    backupStateFlow.value = BackupOperationState.Error(BackupErrorKind.DRIVE_AUTH_FAILED, message)
  }

  fun onDriveAuthorized(accessToken: String) {
    val action = pendingDriveAction ?: return
    pendingDriveAction = null
    val repo = backupRepo ?: run {
      wipeBackupPassword()
      wipeRestoreState(clearFile = true)
      backupStateFlow.value = BackupOperationState.Error(BackupErrorKind.UNKNOWN)
      return
    }
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: run {
      wipeBackupPassword()
      wipeRestoreState(clearFile = true)
      return
    }
    when (action) {
      BackupOperationKind.BACKUP_TO_DRIVE -> {
        val password = pendingBackupPassword ?: return
        pendingBackupPassword = null
        val includeMedia = pendingBackupIncludeMedia
        backupJob?.cancel()
        backupJob =
          viewModelScope.launch {
            backupStateFlow.value =
              BackupOperationState.Working(
                kind = BackupOperationKind.BACKUP_TO_DRIVE,
                progress = 0f,
                stageLabelRes = R.string.backup_working_creating,
              )
            try {
              val res =
                repo.backupToGoogleDrive(
                  uid = approved.profile.uid,
                  password = password,
                  includeMedia = includeMedia,
                  hideOnlineStatus = approved.profile.hideOnlineStatus,
                  hideLastSeen = approved.profile.hideLastSeen,
                  accessToken = accessToken,
                  onProgress = { progress ->
                    val stageRes =
                      if (progress < 0.55f) R.string.backup_working_creating
                      else R.string.backup_working_uploading
                    backupStateFlow.value =
                      BackupOperationState.Working(
                        kind = BackupOperationKind.BACKUP_TO_DRIVE,
                        progress = progress,
                        stageLabelRes = stageRes,
                      )
                  },
                )
              backupStateFlow.value =
                BackupOperationState.Success(
                  kind = BackupOperationKind.BACKUP_TO_DRIVE,
                  summary = res.summary,
                )
            } catch (ce: CancellationException) {
              throw ce
            } catch (be: BackupException) {
              backupStateFlow.value = BackupOperationState.Error(be.kind, be.message)
            } catch (t: Throwable) {
              backupStateFlow.value = BackupOperationState.Error(BackupErrorKind.UNKNOWN, t.localizedMessage)
            } finally {
              Arrays.fill(password, '\u0000')
            }
          }
      }
      BackupOperationKind.RESTORE_FROM_DRIVE -> {
        val password = pendingRestorePassword ?: return
        backupJob?.cancel()
        backupJob =
          viewModelScope.launch {
            backupStateFlow.value =
              BackupOperationState.Working(
                kind = BackupOperationKind.RESTORE_FROM_DRIVE,
                progress = 0f,
                stageLabelRes = R.string.backup_working_downloading,
              )
            try {
              val (_, downloadedFile) =
                repo.downloadDriveBackupToManagedFile(
                  accessToken = accessToken,
                  onProgress = { progress ->
                    backupStateFlow.value =
                      BackupOperationState.Working(
                        kind = BackupOperationKind.RESTORE_FROM_DRIVE,
                        progress = progress,
                        stageLabelRes = R.string.backup_working_downloading,
                      )
                  },
                )
              pendingRestoreFile = downloadedFile
              pendingRestoreSource = BackupSource.GOOGLE_DRIVE
              backupStateFlow.value =
                BackupOperationState.Working(
                  kind = BackupOperationKind.RESTORE_FROM_DRIVE,
                  progress = null,
                  stageLabelRes = R.string.backup_working_verifying,
                )
              val summary =
                repo.inspectEncryptedBackupFile(
                  expectedUid = approved.profile.uid,
                  password = password,
                  encryptedFile = downloadedFile,
                )
              backupStateFlow.value =
                BackupOperationState.AwaitingRestoreConfirm(
                  source = BackupSource.GOOGLE_DRIVE,
                  summary = summary,
                )
            } catch (ce: CancellationException) {
              wipeRestoreState(clearFile = true)
              throw ce
            } catch (be: BackupException) {
              wipeRestoreState(clearFile = true)
              backupStateFlow.value = BackupOperationState.Error(be.kind, be.message)
            } catch (t: Throwable) {
              wipeRestoreState(clearFile = true)
              backupStateFlow.value = BackupOperationState.Error(BackupErrorKind.UNKNOWN, t.localizedMessage)
            }
          }
      }
      else -> {
        wipeBackupPassword()
        wipeRestoreState(clearFile = true)
      }
    }
  }

  fun exportBackupToUri(destinationUri: Uri) {
    val repo = backupRepo ?: run {
      wipeBackupPassword()
      backupStateFlow.value = BackupOperationState.Error(BackupErrorKind.UNKNOWN)
      return
    }
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: run {
      wipeBackupPassword()
      return
    }
    val password = pendingBackupPassword ?: return
    pendingBackupPassword = null
    val includeMedia = pendingBackupIncludeMedia
    backupJob?.cancel()
    backupJob =
      viewModelScope.launch {
        backupStateFlow.value =
          BackupOperationState.Working(
            kind = BackupOperationKind.EXPORT_FILE,
            progress = 0f,
            stageLabelRes = R.string.backup_working_creating,
          )
        try {
          val res =
            repo.exportEncryptedBackupToUri(
              uid = approved.profile.uid,
              password = password,
              includeMedia = includeMedia,
              hideOnlineStatus = approved.profile.hideOnlineStatus,
              hideLastSeen = approved.profile.hideLastSeen,
              destinationUri = destinationUri,
              onProgress = { progress ->
                backupStateFlow.value =
                  BackupOperationState.Working(
                    kind = BackupOperationKind.EXPORT_FILE,
                    progress = progress,
                    stageLabelRes = R.string.backup_working_creating,
                  )
              },
            )
          backupStateFlow.value =
            BackupOperationState.Success(
              kind = BackupOperationKind.EXPORT_FILE,
              summary = res.summary,
            )
        } catch (ce: CancellationException) {
          throw ce
        } catch (be: BackupException) {
          backupStateFlow.value = BackupOperationState.Error(be.kind, be.message)
        } catch (t: Throwable) {
          backupStateFlow.value = BackupOperationState.Error(BackupErrorKind.FILE_IO_ERROR, t.localizedMessage)
        } finally {
          Arrays.fill(password, '\u0000')
        }
      }
  }

  fun inspectImportFromUri(sourceUri: Uri) {
    val repo = backupRepo ?: run {
      wipeRestoreState(clearFile = true)
      backupStateFlow.value = BackupOperationState.Error(BackupErrorKind.UNKNOWN)
      return
    }
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: run {
      wipeRestoreState(clearFile = true)
      return
    }
    val password = pendingRestorePassword ?: return
    backupJob?.cancel()
    backupJob =
      viewModelScope.launch {
        backupStateFlow.value =
          BackupOperationState.Working(
            kind = BackupOperationKind.IMPORT_FILE,
            progress = null,
            stageLabelRes = R.string.backup_working_verifying,
          )
        try {
          val localCopy = repo.copyUriToManagedEncryptedFile(sourceUri)
          pendingRestoreFile = localCopy
          pendingRestoreSource = BackupSource.LOCAL_FILE
          val summary =
            repo.inspectEncryptedBackupFile(
              expectedUid = approved.profile.uid,
              password = password,
              encryptedFile = localCopy,
            )
          backupStateFlow.value =
            BackupOperationState.AwaitingRestoreConfirm(
              source = BackupSource.LOCAL_FILE,
              summary = summary,
            )
        } catch (ce: CancellationException) {
          wipeRestoreState(clearFile = true)
          throw ce
        } catch (be: BackupException) {
          wipeRestoreState(clearFile = true)
          backupStateFlow.value = BackupOperationState.Error(be.kind, be.message)
        } catch (t: Throwable) {
          wipeRestoreState(clearFile = true)
          backupStateFlow.value = BackupOperationState.Error(BackupErrorKind.FILE_IO_ERROR, t.localizedMessage)
        }
      }
  }

  fun confirmPendingRestore() {
    val repo = backupRepo ?: return
    val approved = uiState.value.gateState as? AccountGateState.Approved ?: run {
      wipeRestoreState(clearFile = true)
      backupStateFlow.value = BackupOperationState.Idle
      return
    }
    val file = pendingRestoreFile ?: run {
      wipeRestoreState(clearFile = true)
      backupStateFlow.value = BackupOperationState.Error(BackupErrorKind.BACKUP_NOT_FOUND)
      return
    }
    val password = pendingRestorePassword ?: run {
      wipeRestoreState(clearFile = true)
      backupStateFlow.value = BackupOperationState.Error(BackupErrorKind.WRONG_PASSWORD_OR_CORRUPTED)
      return
    }
    val source = pendingRestoreSource ?: BackupSource.LOCAL_FILE
    val kind =
      if (source == BackupSource.GOOGLE_DRIVE) BackupOperationKind.RESTORE_FROM_DRIVE
      else BackupOperationKind.IMPORT_FILE

    // Detach ownership immediately so cleanup always runs safely.
    pendingRestoreFile = null
    pendingRestorePassword = null
    pendingRestoreSource = null

    backupJob?.cancel()
    backupJob =
      viewModelScope.launch {
        backupStateFlow.value =
          BackupOperationState.Working(
            kind = kind,
            progress = 0f,
            stageLabelRes = R.string.backup_working_restoring,
          )
        try {
          val result =
            repo.restoreFromEncryptedFile(
              expectedUid = approved.profile.uid,
              password = password,
              encryptedFile = file,
              onProgress = { progress ->
                backupStateFlow.value =
                  BackupOperationState.Working(
                    kind = kind,
                    progress = progress,
                    stageLabelRes = R.string.backup_working_restoring,
                  )
              },
            )
          chatRepo.invalidateCachedStore(approved.profile.uid)
          val (hideOnline, hideLastSeen) = result.privacySettings
          if (hideOnline != null || hideLastSeen != null) {
            runCatching {
              authRepo.updatePrivacy(
                hideOnlineStatus = hideOnline ?: approved.profile.hideOnlineStatus,
                hideLastSeen = hideLastSeen ?: approved.profile.hideLastSeen,
              )
            }
          }
          if (result.needsLocalIdentityRecovery) {
            authRepo.notifyLocalIdentityChanged()
          }
          backupStateFlow.value =
            BackupOperationState.Success(
              kind = kind,
              summary = result.summary,
              needsIdentityRecovery = result.needsLocalIdentityRecovery,
            )
        } catch (ce: CancellationException) {
          throw ce
        } catch (be: BackupException) {
          backupStateFlow.value = BackupOperationState.Error(be.kind, be.message)
        } catch (t: Throwable) {
          backupStateFlow.value = BackupOperationState.Error(BackupErrorKind.UNKNOWN, t.localizedMessage)
        } finally {
          Arrays.fill(password, '\u0000')
          runCatching { file.delete() }
        }
      }
  }

  fun cancelPendingRestore() {
    wipeRestoreState(clearFile = true)
    backupStateFlow.value = BackupOperationState.Idle
  }

  fun dismissBackupStatus() {
    backupStateFlow.value = BackupOperationState.Idle
  }

  private fun wipeBackupPassword() {
    pendingBackupPassword?.let { Arrays.fill(it, '\u0000') }
    pendingBackupPassword = null
  }

  private fun wipeRestoreState(clearFile: Boolean) {
    pendingRestorePassword?.let { Arrays.fill(it, '\u0000') }
    pendingRestorePassword = null
    if (clearFile) {
      pendingRestoreFile?.let { runCatching { it.delete() } }
      pendingRestoreFile = null
      pendingRestoreSource = null
    }
  }

  private fun clearBackupSecretsAndStaging() {
    backupJob?.cancel()
    backupJob = null
    pendingDriveAction = null
    wipeBackupPassword()
    wipeRestoreState(clearFile = true)
    backupRepo?.clearStagingArtifacts()
  }

  override fun onCleared() {
    clearBackupSecretsAndStaging()
    super.onCleared()
  }

  private fun runAction(
    successMessage: String? = null,
    block: suspend () -> AmKaResult<Unit>,
  ) {
    viewModelScope.launch {
      activeActionCount.update { it + 1 }
      try {
        when (val res = block()) {
          is AmKaResult.Success ->
            feedback.value = FeedbackState(statusMessage = successMessage)
          is AmKaResult.Error ->
            feedback.value = resolveErrorFeedback(res)
        }
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        feedback.value = resolveErrorFeedback(AmKaResult.Error(t.localizedMessage ?: "", t))
      } finally {
        activeActionCount.update { (it - 1).coerceAtLeast(0) }
      }
    }
  }

  private fun resolveErrorFeedback(err: AmKaResult.Error): FeedbackState {
    val rawCause = err.cause
    if (rawCause is TimeoutCancellationException) {
      return FeedbackState(errorMessageRes = R.string.chat_err_send_timeout)
    }
    val cause = rawCause?.let { unwrapFirebaseException(it) } ?: rawCause
    return when {
      cause is MissingLocalSignalIdentityException -> {
        authRepo.notifyLocalIdentityChanged()
        FeedbackState(errorMessageRes = R.string.gate_local_identity_missing_error)
      }
      cause is PeerKeyBundleUnavailableException ->
        FeedbackState(errorMessageRes = R.string.chat_err_peer_bundle_unavailable)
      cause is FirebaseAuthRecentLoginRequiredException ||
        (cause is FirebaseFirestoreException &&
          cause.code == FirebaseFirestoreException.Code.PERMISSION_DENIED &&
          uiState.value.gateState.let {
            it is AccountGateState.NeedsLocalIdentityRecovery || it is AccountGateState.DeviceSuperseded
          }) ->
        FeedbackState(errorMessageRes = R.string.gate_err_recent_auth_required)
      cause is FirebaseFirestoreException &&
        (cause.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
          cause.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED) ->
        FeedbackState(errorMessageRes = R.string.chat_err_network_unavailable)
      cause is IOException ->
        FeedbackState(errorMessageRes = R.string.chat_err_network_unavailable)
      err.message.isNotBlank() ->
        FeedbackState(errorMessage = err.message)
      cause is FirebaseFirestoreException &&
        cause.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
        FeedbackState(errorMessageRes = R.string.chat_err_permission_denied)
      else ->
        FeedbackState(errorMessageRes = R.string.chat_err_send_generic)
    }
  }

  companion object {
    const val PRESENCE_HEARTBEAT_MS = 45_000L
    const val TYPING_THROTTLE_MS = 2_500L
    const val TYPING_IDLE_CLEAR_MS = 4_000L
    const val CONTACT_SEARCH_DEBOUNCE_MS = 300L

    fun factory(
      prefsRepo: UserPreferencesRepository,
      authRepo: AuthAndAccountRepository,
      chatRepo: ChatRelayRepository,
      isAppForegroundFlow: StateFlow<Boolean> = MutableStateFlow(true),
      attachmentStorage: LocalAttachmentStorage? = null,
      updateRepo: AppUpdateRepository? = null,
      backupRepo: BackupRepository? = null,
      onScheduleBackgroundNotifications: (String) -> Unit = {},
      onCancelBackgroundNotifications: () -> Unit = {},
      onDismissChatHeadForPeer: (String) -> Unit = {},
      onStopAndClearChatHeads: () -> Unit = {},
      onStartKeepAlive: (String) -> Unit = {},
      onStopKeepAlive: () -> Unit = {},
      onApprovedUidChanged: (String?) -> Unit = {},
      onActiveDeviceIdChanged: (String) -> Unit = {},
      backgroundSyncScope: CoroutineScope? = null,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return AppViewModel(
            prefsRepo = prefsRepo,
            authRepo = authRepo,
            chatRepo = chatRepo,
            isAppForegroundFlow = isAppForegroundFlow,
            attachmentStorage = attachmentStorage,
            updateRepo = updateRepo,
            backupRepo = backupRepo,
            onScheduleBackgroundNotifications = onScheduleBackgroundNotifications,
            onCancelBackgroundNotifications = onCancelBackgroundNotifications,
            onDismissChatHeadForPeer = onDismissChatHeadForPeer,
            onStopAndClearChatHeads = onStopAndClearChatHeads,
            onStartKeepAlive = onStartKeepAlive,
            onStopKeepAlive = onStopKeepAlive,
            onApprovedUidChanged = onApprovedUidChanged,
            onActiveDeviceIdChanged = onActiveDeviceIdChanged,
            backgroundSyncScope = backgroundSyncScope,
          ) as T
        }
      }
  }
}

private data class FeedbackAndAuxState(
  val feedback: FeedbackState,
  val isBusy: Boolean,
  val isSyncDegraded: Boolean,
  val pendingAttachment: PendingAttachmentPreview?,
  val contactLookupState: ContactLookupUiState,
  val updateInstallState: AppUpdateInstallState,
  val showUpdateDialog: Boolean,
  val backupState: BackupOperationState,
)

private data class ChatsBundleState(
  val overviews: List<FamilyMemberOverview>,
  val contacts: List<LocalContact>,
  val adminList: List<UserProfileDoc>,
  val conversations: List<ConversationEntity>,
  val activeConversation: ActiveConversationUi?,
)
