package com.amka.ubayusuf.chatheads

import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.auth.AuthAndAccountRepository
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MemberEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.messaging.ChatRelayRepository
import com.amka.ubayusuf.data.remote.UserProfileDoc
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OverlayConversationSummary(
  val conversation: ConversationEntity,
  val peerUid: String,
  val displayName: String,
  val firstName: String? = null,
  val photoUrl: String? = null,
  val isOnline: Boolean = false,
  val lastSeenAtMs: Long? = null,
  val isIncomingRequest: Boolean = false,
)

data class ChatOverlayUiState(
  val selfUid: String = "",
  val peerUid: String = "",
  val peerName: String = "",
  val peerFirstName: String? = null,
  val peerPhotoUrl: String? = null,
  val peerIsOnline: Boolean = false,
  val peerLastSeenAtMs: Long? = null,
  val conversationId: String = "",
  val conversation: ConversationEntity? = null,
  val messages: List<MessageEntity> = emptyList(),
  val isPeerTyping: Boolean = false,
  val isIncomingRequest: Boolean = false,
  val isOutgoingPending: Boolean = false,
  val isBusy: Boolean = false,
  val errorMessage: String? = null,
  val draft: String = "",
  val allConversations: List<OverlayConversationSummary> = emptyList(),
  val totalUnreadConversations: Int = 0,
)

/**
 * Coordinates the floating overlay conversation window using the existing encrypted
 * [ChatRelayRepository], [UserPreferencesRepository], optional [AuthAndAccountRepository],
 * and optional [AmKaDatabaseProvider] (read-only cached member lookup for canonical peer names).
 * Contains no cryptography logic and never logs message plaintext.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ChatOverlayCoordinator(
  private val chatRepo: ChatRelayRepository,
  private val prefsRepo: UserPreferencesRepository,
  private val authRepo: AuthAndAccountRepository? = null,
  private val databaseProvider: AmKaDatabaseProvider? = null,
  private val selfUidProvider: () -> String?,
  private val selfDeviceIdProvider: () -> String,
  private val overlayState: StateFlow<ActiveOverlayState?>,
  private val isOverlayVisible: StateFlow<Boolean>,
  private val scope: CoroutineScope,
  private val onRequestActionClosed: () -> Unit = {},
  private val onDraftSessionChanged: (String, String) -> Unit = { _, _ -> },
) {
  private val _uiState = MutableStateFlow(ChatOverlayUiState())
  val uiState: StateFlow<ChatOverlayUiState> = _uiState.asStateFlow()

  private val _isConversationsPanelOpen = MutableStateFlow(false)
  val isConversationsPanelOpen: StateFlow<Boolean> = _isConversationsPanelOpen.asStateFlow()

  private val draftsByPeer = MutableStateFlow<Map<String, String>>(emptyMap())
  private val fetchedPeerProfile = MutableStateFlow<UserProfileDoc?>(null)
  private var lastFetchedPeerUid: String? = null
  private var observeJob: Job? = null
  private var conversationsObserveJob: Job? = null
  private var typingClearJob: Job? = null
  private var lastTypingSentAtMs: Long = 0L
  private var activeTypingConvId: String? = null
  private var activeTypingPeerUid: String? = null

  fun setConversationsPanelOpen(open: Boolean) {
    _isConversationsPanelOpen.value = open
  }

  private fun observeCachedMember(selfUid: String, peerUid: String): Flow<MemberEntity?> {
    val provider = databaseProvider ?: return flowOf(null)
    return flow {
      val db = runCatching { provider.getDatabaseForUser(selfUid) }.getOrNull()
      if (db == null) {
        emit(null)
        return@flow
      }
      emitAll(db.memberDao().observeMember(peerUid))
    }
  }

  private fun observeCachedMembers(selfUid: String): Flow<List<MemberEntity>> {
    val provider = databaseProvider ?: return flowOf(emptyList())
    return flow {
      val db = runCatching { provider.getDatabaseForUser(selfUid) }.getOrNull()
      if (db == null) {
        emit(emptyList())
        return@flow
      }
      emitAll(db.memberDao().observeApprovedMembers())
    }
  }

  fun start() {
    if (observeJob != null) return
    observeJob =
      scope.launch {
        combine(overlayState, isOverlayVisible) { overlay, visible -> overlay to visible }
          .flatMapLatest { (overlay, visible) ->
            val selfUid = selfUidProvider()?.takeIf { it.isNotBlank() }
            if (overlay == null || selfUid == null) {
              clearTypingIndicator()
              lastFetchedPeerUid = null
              fetchedPeerProfile.value = null
              flowOf(ChatOverlayUiState())
            } else {
              val conversationId = ConversationEntity.canonicalConversationId(selfUid, overlay.peerUid)
              scope.launch {
                runCatching {
                  chatRepo.openConversation(
                    selfUid,
                    overlay.peerUid,
                    overlay.peerName.takeUnless {
                      PeerDisplayNameResolver.isLikelyRawIdentifier(it, overlay.peerUid)
                    }.orEmpty(),
                  )
                }
              }
              if (lastFetchedPeerUid != overlay.peerUid) {
                lastFetchedPeerUid = overlay.peerUid
                fetchedPeerProfile.value = null
                val repo = authRepo
                if (repo != null) {
                  scope.launch {
                    val fetched = runCatching { repo.fetchUserProfile(overlay.peerUid) }.getOrNull()
                    if (lastFetchedPeerUid == overlay.peerUid && fetched != null) {
                      fetchedPeerProfile.value = fetched
                    }
                  }
                }
              }
              val coreFlow =
                combine(
                  chatRepo.observeConversation(selfUid, conversationId).onStart { emit(null) },
                  chatRepo.observeMessages(selfUid, conversationId).onStart { emit(emptyList()) },
                  chatRepo.observePeerTyping(selfUid, overlay.peerUid, conversationId).onStart { emit(false) },
                ) { conv, messages, peerTyping ->
                  Triple(conv, messages, peerTyping)
                }
              val liveOverviewFlow =
                authRepo
                  ?.observeKnownPeerOverviews(
                    currentUid = selfUid,
                    peerUids = listOf(overlay.peerUid),
                    fallbackContacts = emptyMap(),
                  )
                  ?.onStart { emit(emptyList()) }
                  ?: flowOf(emptyList())
              val identityFlow =
                combine(
                  prefsRepo.observeLocalContacts(selfUid).onStart { emit(emptyList()) },
                  observeCachedMember(selfUid, overlay.peerUid).onStart { emit(null) },
                  fetchedPeerProfile,
                  liveOverviewFlow,
                ) { contacts, cachedMember, fetchedProfile, overviews ->
                  val overview = overviews.firstOrNull { it.profile.uid == overlay.peerUid }
                  val effectiveProfile =
                    overview?.profile?.takeIf { it.uid == overlay.peerUid }
                      ?: fetchedProfile?.takeIf { it.uid == overlay.peerUid }
                  Triple(
                    contacts.firstOrNull { it.uid == overlay.peerUid },
                    cachedMember,
                    overview to effectiveProfile,
                  )
                }
              combine(coreFlow, identityFlow) { (conv, messages, peerTyping), (localContact, cachedMember, overviewAndProfile) ->
                val (overview, profile) = overviewAndProfile
                val isIncomingPending =
                  conv?.requestStatus == ConversationEntity.REQUEST_INCOMING_PENDING
                val isOutgoingPending =
                  conv?.requestStatus == ConversationEntity.REQUEST_OUTGOING_PENDING
                if (visible &&
                  !isIncomingPending &&
                  messages.any { it.senderUid != selfUid && !it.isRead }
                ) {
                  scope.launch {
                    try {
                      chatRepo.markConversationRead(selfUid, conversationId)
                    } catch (ce: CancellationException) {
                      throw ce
                    } catch (_: Exception) {
                    }
                  }
                }
                val resolved =
                  PeerDisplayNameResolver.resolve(
                    peerUid = overlay.peerUid,
                    localContact = localContact,
                    profile = profile,
                    cachedMember = cachedMember,
                    conversationNameSnapshot = conv?.peerNameSnapshot,
                    hintDisplayName = overlay.peerName,
                  )
                val peerIsOnline =
                  !isIncomingPending &&
                    overview?.isOnline == true &&
                    overview.profile.hideOnlineStatus == false
                val peerLastSeenAtMs =
                  if (!isIncomingPending && overview?.profile?.hideLastSeen == false) {
                    overview.lastSeenAtMs
                  } else {
                    null
                  }
                val current = _uiState.value
                ChatOverlayUiState(
                  selfUid = selfUid,
                  peerUid = overlay.peerUid,
                  peerName = resolved.displayName,
                  peerFirstName = resolved.firstName,
                  peerPhotoUrl = resolved.photoUrl ?: overlay.photoUrl,
                  peerIsOnline = peerIsOnline,
                  peerLastSeenAtMs = peerLastSeenAtMs,
                  conversationId = conversationId,
                  conversation = conv,
                  messages = messages,
                  isPeerTyping = !isIncomingPending && peerTyping,
                  isIncomingRequest = isIncomingPending,
                  isOutgoingPending = isOutgoingPending,
                  isBusy = current.isBusy,
                  errorMessage = current.errorMessage,
                  draft = draftsByPeer.value[overlay.peerUid] ?: overlay.draft,
                  allConversations = current.allConversations,
                  totalUnreadConversations = current.totalUnreadConversations,
                )
              }
            }
          }
          .collect { next ->
            _uiState.value = next
          }
      }

    conversationsObserveJob =
      scope.launch {
        combine(overlayState, _isConversationsPanelOpen) { overlay, panelOpen ->
          (overlay != null) to panelOpen
        }.flatMapLatest { (overlayActive, panelOpen) ->
          val selfUid = selfUidProvider()?.takeIf { it.isNotBlank() }
          if (!overlayActive || selfUid == null) {
            _isConversationsPanelOpen.value = false
            flowOf(emptyList())
          } else {
            combine(
              chatRepo.observeConversations(selfUid).onStart { emit(emptyList()) },
              prefsRepo.observeLocalContacts(selfUid).onStart { emit(emptyList()) },
              observeCachedMembers(selfUid).onStart { emit(emptyList()) },
            ) { convs, contacts, members ->
              Triple(convs, contacts, members)
            }.flatMapLatest { (convs, contacts, members) ->
              val visibleConvs =
                convs
                  .filter { it.requestStatus != ConversationEntity.REQUEST_DECLINED }
                  .sortedByDescending { it.lastMessageAtMs }
              val liveOverviewsFlow =
                if (panelOpen && visibleConvs.isNotEmpty() && authRepo != null) {
                  authRepo
                    .observeKnownPeerOverviews(
                      currentUid = selfUid,
                      peerUids = visibleConvs.map { it.peerUid },
                      fallbackContacts = contacts.associateBy { it.uid },
                    )
                    .onStart { emit(emptyList()) }
                } else {
                  flowOf(emptyList())
                }
              liveOverviewsFlow.flatMapLatest { overviews ->
                val contactsByUid = contacts.associateBy { it.uid }
                val membersByUid = members.associateBy { it.uid }
                val overviewsByUid = overviews.associateBy { it.profile.uid }
                flowOf(
                  visibleConvs.map { conv ->
                    val overview = overviewsByUid[conv.peerUid]
                    val profile = overview?.profile
                    val resolved =
                      PeerDisplayNameResolver.resolve(
                        peerUid = conv.peerUid,
                        localContact = contactsByUid[conv.peerUid],
                        profile = profile,
                        cachedMember = membersByUid[conv.peerUid],
                        conversationNameSnapshot = conv.peerNameSnapshot,
                      )
                    val isIncomingPending =
                      conv.requestStatus == ConversationEntity.REQUEST_INCOMING_PENDING
                    OverlayConversationSummary(
                      conversation = conv,
                      peerUid = conv.peerUid,
                      displayName = resolved.displayName,
                      firstName = resolved.firstName ?: profile?.firstName,
                      photoUrl = resolved.photoUrl ?: profile?.photoUrl,
                      isOnline =
                        !isIncomingPending &&
                          overview?.isOnline == true &&
                          profile?.hideOnlineStatus == false,
                      lastSeenAtMs =
                        if (!isIncomingPending && profile?.hideLastSeen == false) {
                          overview.lastSeenAtMs
                        } else {
                          null
                        },
                      isIncomingRequest = isIncomingPending,
                    )
                  }
                )
              }
            }
          }
        }.collect { summaries ->
          _uiState.update { current ->
            current.copy(
              allConversations = summaries,
              totalUnreadConversations = summaries.count { it.conversation.unreadCount > 0 },
            )
          }
        }
      }
  }

  fun stop() {
    clearTypingIndicator()
    observeJob?.cancel()
    observeJob = null
    conversationsObserveJob?.cancel()
    conversationsObserveJob = null
    _isConversationsPanelOpen.value = false
  }

  fun sendMessage(rawText: String) {
    val trimmed = rawText.trim()
    if (trimmed.isEmpty()) return
    val selfUid = selfUidProvider()?.takeIf { it.isNotBlank() } ?: return
    val current = _uiState.value
    if (current.peerUid.isBlank() || current.isIncomingRequest) return

    clearTypingIndicator()
    if (current.peerUid.isNotBlank()) {
      draftsByPeer.update { it + (current.peerUid to "") }
      _uiState.update { if (it.peerUid == current.peerUid) it.copy(draft = "") else it }
      onDraftSessionChanged(current.peerUid, "")
    }
    scope.launch {
      _uiState.update { it.copy(isBusy = true, errorMessage = null) }
      try {
        val result =
          chatRepo.sendEncryptedMessage(
            selfUid = selfUid,
            selfDeviceId = selfDeviceIdProvider(),
            peerUid = current.peerUid,
            peerName = current.peerName.ifBlank { current.peerUid },
            bodyText = trimmed,
          )
        if (result is AmKaResult.Error) {
          _uiState.update {
            it.copy(errorMessage = result.message.ifBlank { "Unable to send message." })
          }
        }
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        _uiState.update { it.copy(errorMessage = t.localizedMessage ?: "Unable to send message.") }
      } finally {
        _uiState.update { it.copy(isBusy = false) }
      }
    }
  }

  fun editMessage(messageId: String, newText: String) {
    val selfUid = selfUidProvider()?.takeIf { it.isNotBlank() } ?: return
    val trimmed = newText.trim()
    if (trimmed.isEmpty()) return
    scope.launch {
      _uiState.update { it.copy(isBusy = true, errorMessage = null) }
      try {
        val result =
          chatRepo.editMessage(
            selfUid = selfUid,
            selfDeviceId = selfDeviceIdProvider(),
            messageId = messageId,
            newText = trimmed,
          )
        if (result is AmKaResult.Error) {
          _uiState.update {
            it.copy(errorMessage = result.message.ifBlank { "Unable to edit message." })
          }
        }
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        _uiState.update { it.copy(errorMessage = t.localizedMessage ?: "Unable to edit message.") }
      } finally {
        _uiState.update { it.copy(isBusy = false) }
      }
    }
  }

  fun deleteMessageForMe(messageId: String) {
    val selfUid = selfUidProvider()?.takeIf { it.isNotBlank() } ?: return
    scope.launch {
      _uiState.update { it.copy(isBusy = true, errorMessage = null) }
      try {
        val result = chatRepo.deleteMessageForMe(selfUid = selfUid, messageId = messageId)
        if (result is AmKaResult.Error) {
          _uiState.update {
            it.copy(errorMessage = result.message.ifBlank { "Unable to delete message." })
          }
        }
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        _uiState.update { it.copy(errorMessage = t.localizedMessage ?: "Unable to delete message.") }
      } finally {
        _uiState.update { it.copy(isBusy = false) }
      }
    }
  }

  fun deleteMessageForBoth(messageId: String) {
    val selfUid = selfUidProvider()?.takeIf { it.isNotBlank() } ?: return
    scope.launch {
      _uiState.update { it.copy(isBusy = true, errorMessage = null) }
      try {
        val result =
          chatRepo.deleteMessageForBoth(
            selfUid = selfUid,
            selfDeviceId = selfDeviceIdProvider(),
            messageId = messageId,
          )
        if (result is AmKaResult.Error) {
          _uiState.update {
            it.copy(errorMessage = result.message.ifBlank { "Unable to delete message." })
          }
        }
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        _uiState.update { it.copy(errorMessage = t.localizedMessage ?: "Unable to delete message.") }
      } finally {
        _uiState.update { it.copy(isBusy = false) }
      }
    }
  }

  fun onDraftChanged(text: String) {
    val current = _uiState.value
    if (current.peerUid.isNotBlank()) {
      draftsByPeer.update { it + (current.peerUid to text) }
      _uiState.update { if (it.peerUid == current.peerUid) it.copy(draft = text) else it }
      onDraftSessionChanged(current.peerUid, text)
    }
    val selfUid = selfUidProvider()?.takeIf { it.isNotBlank() } ?: return
    if (current.peerUid.isBlank() || current.conversationId.isBlank() || current.isIncomingRequest) {
      return
    }
    if (text.isBlank()) {
      clearTypingIndicator()
      return
    }
    val now = System.currentTimeMillis()
    val changedTarget =
      activeTypingConvId != current.conversationId || activeTypingPeerUid != current.peerUid
    if (changedTarget || now - lastTypingSentAtMs >= TYPING_THROTTLE_MS) {
      lastTypingSentAtMs = now
      activeTypingConvId = current.conversationId
      activeTypingPeerUid = current.peerUid
      scope.launch {
        runCatching {
          chatRepo.setTypingState(
            selfUid = selfUid,
            peerUid = current.peerUid,
            conversationId = current.conversationId,
            isTyping = true,
          )
        }
      }
    }
    typingClearJob?.cancel()
    typingClearJob =
      scope.launch {
        delay(TYPING_IDLE_CLEAR_MS)
        clearTypingIndicator()
      }
  }

  fun clearTypingIndicator() {
    typingClearJob?.cancel()
    typingClearJob = null
    val convId = activeTypingConvId
    val peerUid = activeTypingPeerUid
    activeTypingConvId = null
    activeTypingPeerUid = null
    lastTypingSentAtMs = 0L
    val selfUid = selfUidProvider()?.takeIf { it.isNotBlank() } ?: return
    if (convId.isNullOrBlank() || peerUid.isNullOrBlank()) return
    scope.launch {
      runCatching {
        chatRepo.setTypingState(
          selfUid = selfUid,
          peerUid = peerUid,
          conversationId = convId,
          isTyping = false,
        )
      }
    }
  }

  fun acceptRequest() {
    val selfUid = selfUidProvider()?.takeIf { it.isNotBlank() } ?: return
    val current = _uiState.value
    if (current.peerUid.isBlank()) return
    scope.launch {
      _uiState.update { it.copy(isBusy = true, errorMessage = null) }
      try {
        val fetchedProfile = runCatching { authRepo?.fetchUserProfile(current.peerUid) }.getOrNull()
        val resolvedName = fetchedProfile?.fullName?.ifBlank { null } ?: current.peerName
        runCatching {
          prefsRepo.upsertLocalContact(
            uid = selfUid,
            contact =
              LocalContact(
                uid = current.peerUid,
                username = fetchedProfile?.username?.trim().orEmpty(),
                firstName = fetchedProfile?.firstName?.ifBlank { null } ?: resolvedName,
                lastName = fetchedProfile?.lastName.orEmpty(),
                photoUrl = fetchedProfile?.photoUrl ?: current.peerPhotoUrl,
                addedAtMs = System.currentTimeMillis(),
              ),
          )
        }
        val res =
          chatRepo.acceptMessageRequest(
            selfUid = selfUid,
            selfDeviceId = selfDeviceIdProvider(),
            peerUid = current.peerUid,
            peerName = resolvedName.ifBlank { current.peerUid },
          )
        if (res is AmKaResult.Error) {
          _uiState.update {
            it.copy(errorMessage = res.message.ifBlank { "Unable to accept request." })
          }
        }
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        _uiState.update { it.copy(errorMessage = t.localizedMessage ?: "Unable to accept request.") }
      } finally {
        _uiState.update { it.copy(isBusy = false) }
      }
    }
  }

  fun declineRequest() {
    val selfUid = selfUidProvider()?.takeIf { it.isNotBlank() } ?: return
    val peerUid = _uiState.value.peerUid
    if (peerUid.isBlank()) return
    clearTypingIndicator()
    scope.launch {
      _uiState.update { it.copy(isBusy = true, errorMessage = null) }
      try {
        chatRepo.declineMessageRequest(selfUid, peerUid)
        onRequestActionClosed()
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        _uiState.update { it.copy(errorMessage = t.localizedMessage ?: "Unable to decline request.") }
      } finally {
        _uiState.update { it.copy(isBusy = false) }
      }
    }
  }

  fun blockRequest() {
    val selfUid = selfUidProvider()?.takeIf { it.isNotBlank() } ?: return
    val peerUid = _uiState.value.peerUid
    if (peerUid.isBlank()) return
    clearTypingIndicator()
    scope.launch {
      _uiState.update { it.copy(isBusy = true, errorMessage = null) }
      try {
        val repo = authRepo
        if (repo != null) {
          val res = repo.blockUser(selfUid, peerUid)
          if (res is AmKaResult.Error) {
            _uiState.update {
              it.copy(errorMessage = res.message.ifBlank { "Unable to block user." })
            }
            return@launch
          }
        }
        chatRepo.declineMessageRequest(selfUid, peerUid)
        onRequestActionClosed()
      } catch (ce: CancellationException) {
        throw ce
      } catch (t: Throwable) {
        _uiState.update { it.copy(errorMessage = t.localizedMessage ?: "Unable to block user.") }
      } finally {
        _uiState.update { it.copy(isBusy = false) }
      }
    }
  }

  fun clearError() {
    _uiState.update { it.copy(errorMessage = null) }
  }

  companion object {
    const val TYPING_THROTTLE_MS = 2_500L
    const val TYPING_IDLE_CLEAR_MS = 4_000L
  }
}
