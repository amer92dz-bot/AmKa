package com.amka.ubayusuf.ui.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.ui.components.AmKaAvatar
import com.amka.ubayusuf.ui.theme.LocalAmKaDarkTheme
import com.amka.ubayusuf.ui.theme.OnlineIndicatorDark
import com.amka.ubayusuf.ui.theme.OnlineIndicatorLight
import com.amka.ubayusuf.ui.theme.ProvideAmKaWindowScope
import com.amka.ubayusuf.ui.theme.rememberAmKaWindowScope
import java.text.DateFormat
import java.util.Date

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.input.ImeAction
import com.amka.ubayusuf.chatheads.PeerDisplayNameResolver
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.ContactLookupErrorReason
import com.amka.ubayusuf.ui.ContactLookupUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsTab(
  isLocalVaultReady: Boolean,
  conversations: List<ConversationEntity>,
  familyOverviews: List<FamilyMemberOverview>,
  onOpenChatWithMember: (peerUid: String, peerName: String) -> Unit,
  modifier: Modifier = Modifier,
  ownUsername: String? = null,
  localContacts: List<LocalContact> = emptyList(),
  contactLookupState: ContactLookupUiState = ContactLookupUiState.Idle,
  onLookupContactByUsername: (String) -> Unit = {},
  onContactSearchQueryChanged: (String) -> Unit = {},
  onConfirmAddContact: (UserProfileDoc) -> Unit = {},
  onClearContactLookup: () -> Unit = {},
  isSyncDegraded: Boolean = false,
  messageRequests: List<ConversationEntity> = emptyList(),
) {
  val membersByUid =
    remember(familyOverviews) {
      familyOverviews.associateBy { it.profile.uid }
    }
  val contactsByUid =
    remember(localContacts) {
      localContacts.associateBy { it.uid }
    }
  val addedContactsWithoutThread =
    remember(localContacts, conversations) {
      val existingPeerUids = conversations.mapTo(HashSet()) { it.peerUid }
      localContacts.filter { it.uid !in existingPeerUids }
    }
  var showAddContactSheet by remember { mutableStateOf(false) }
  var showMessageRequestsSheet by remember { mutableStateOf(false) }
  var usernameQuery by remember { mutableStateOf("") }
  var selectedCandidate by remember { mutableStateOf<UserProfileDoc?>(null) }

  LaunchedEffect(contactLookupState) {
    if (contactLookupState !is ContactLookupUiState.Results) {
      selectedCandidate = null
    } else if (
      selectedCandidate != null &&
        contactLookupState.candidates.none { it.uid == selectedCandidate?.uid }
    ) {
      selectedCandidate = null
    }
  }

  Box(modifier = modifier.fillMaxSize()) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 600.dp).fillMaxSize().testTag("chats_list"),
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        if (isSyncDegraded) {
          item(key = "sync_degraded_banner") {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier.fillMaxWidth().testTag("sync_degraded_banner"),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.WarningAmber,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                  text = stringResource(R.string.chat_sync_retrying),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }
        }
        if (!isLocalVaultReady) {
          item(key = "vault_error_banner") {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier.fillMaxWidth().testTag("vault_error_banner"),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ErrorOutline,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onErrorContainer,
                )
                Text(
                  text = stringResource(R.string.chats_vault_error),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
              }
            }
          }
        }

        if (ownUsername.isNullOrBlank()) {
          item(key = "set_username_hint_banner") {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier.fillMaxWidth().testTag("chats_set_username_banner"),
            ) {
              Text(
                text = stringResource(R.string.chats_add_contact_set_username_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(14.dp),
              )
            }
          }
        }

        if (messageRequests.isNotEmpty()) {
          item(key = "message_requests_entry") {
            MessageRequestsEntryRow(
              requestsCount = messageRequests.size,
              onClick = { showMessageRequestsSheet = true },
            )
          }
        }

        if (conversations.isEmpty() && addedContactsWithoutThread.isEmpty()) {
          item(key = "chats_empty_card") {
            Card(
              modifier = Modifier.fillMaxWidth().padding(top = 24.dp).testTag("chats_vault_card"),
              shape = MaterialTheme.shapes.large,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
              Column(
                modifier = Modifier.padding(28.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Surface(
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.primaryContainer,
                  modifier = Modifier.size(64.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Rounded.Chat,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.size(30.dp),
                    )
                  }
                }
                Text(
                  text = stringResource(R.string.chats_empty_title),
                  style = MaterialTheme.typography.headlineSmall,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = stringResource(R.string.chats_empty_body),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                )
                Text(
                  text = stringResource(R.string.chats_tap_member_hint),
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  textAlign = TextAlign.Center,
                )
              }
            }
          }
        } else {
          if (conversations.isNotEmpty()) {
            items(conversations, key = { it.conversationId }) { conv ->
              val peerOverview = membersByUid[conv.peerUid]
              val peerProfile = peerOverview?.profile
              val localContact = contactsByUid[conv.peerUid]
              val resolved =
                PeerDisplayNameResolver.resolve(
                  peerUid = conv.peerUid,
                  localContact = localContact,
                  profile = peerProfile,
                  conversationNameSnapshot = conv.peerNameSnapshot,
                )
              val displayName =
                resolved.displayName.ifBlank { stringResource(R.string.chat_overlay_family_member) }
              val peerIsOnline =
                peerOverview?.isOnline == true && peerProfile?.hideOnlineStatus == false
              val peerLastSeenAtMs =
                if (peerProfile?.hideLastSeen == false) peerOverview.lastSeenAtMs else null
              ConversationRow(
                conversation = conv,
                displayName = displayName,
                firstName = resolved.firstName ?: peerProfile?.firstName,
                photoUrl = resolved.photoUrl ?: peerProfile?.photoUrl,
                isOnline = peerIsOnline,
                lastSeenAtMs = peerLastSeenAtMs,
                onClick = { onOpenChatWithMember(conv.peerUid, displayName) },
              )
            }
          }

          if (addedContactsWithoutThread.isNotEmpty()) {
            item(key = "added_contacts_header") {
              Text(
                text = stringResource(R.string.chats_add_contact_contacts_header),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp).testTag("chats_added_contacts_header"),
              )
            }
            items(addedContactsWithoutThread, key = { "contact_${it.uid}" }) { contact ->
              val peerOverview = membersByUid[contact.uid]
              val peerProfile = peerOverview?.profile
              val resolved =
                PeerDisplayNameResolver.resolve(
                  peerUid = contact.uid,
                  localContact = contact,
                  profile = peerProfile,
                )
              val displayName =
                resolved.displayName.ifBlank { stringResource(R.string.chat_overlay_family_member) }
              val peerIsOnline =
                peerOverview?.isOnline == true && peerProfile?.hideOnlineStatus == false
              val peerLastSeenAtMs =
                if (peerProfile?.hideLastSeen == false) peerOverview.lastSeenAtMs else null
              AddedContactRow(
                contact = contact,
                displayName = displayName,
                firstName = resolved.firstName ?: peerProfile?.firstName ?: contact.firstName,
                photoUrl = resolved.photoUrl ?: peerProfile?.photoUrl ?: contact.photoUrl,
                isOnline = peerIsOnline,
                lastSeenAtMs = peerLastSeenAtMs,
                onClick = { onOpenChatWithMember(contact.uid, displayName) },
              )
            }
          }
        }
      }
    }

    FloatingActionButton(
      onClick = {
        usernameQuery = ""
        selectedCandidate = null
        onClearContactLookup()
        showAddContactSheet = true
      },
      shape = CircleShape,
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = MaterialTheme.colorScheme.onPrimary,
      modifier =
        Modifier.align(Alignment.BottomEnd)
          .padding(20.dp)
          .testTag("chats_new_chat_fab"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Add,
        contentDescription = stringResource(R.string.chats_add_contact),
      )
    }
  }

  if (showAddContactSheet) {
    val windowScope = rememberAmKaWindowScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ProvideAmKaWindowScope(windowScope) {
      ModalBottomSheet(
        onDismissRequest = {
          showAddContactSheet = false
          selectedCandidate = null
          onClearContactLookup()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
      ) {
        ProvideAmKaWindowScope(windowScope) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
                .testTag("add_contact_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 4.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = stringResource(R.string.chats_add_contact),
                style = MaterialTheme.typography.titleLarge,
              )
              Text(
                text = stringResource(R.string.chats_add_contact_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

            if (ownUsername.isNullOrBlank()) {
              Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth().testTag("add_contact_own_username_warning"),
              ) {
                Text(
                  text = stringResource(R.string.chats_add_contact_set_username_hint),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.padding(12.dp),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = usernameQuery,
                onValueChange = { next ->
                  usernameQuery = next
                  selectedCandidate = null
                  if (next.isBlank() && contactLookupState !is ContactLookupUiState.Idle) {
                    onClearContactLookup()
                  }
                  onContactSearchQueryChanged(next)
                },
                label = { Text(stringResource(R.string.chats_add_contact_username_label)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                  if (usernameQuery.isNotEmpty() && !ownUsername.isNullOrBlank()) {
                    IconButton(
                      onClick = {
                        usernameQuery = ""
                        selectedCandidate = null
                        onClearContactLookup()
                      },
                      modifier = Modifier.testTag("add_contact_clear_button"),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.chats_add_contact_clear),
                      )
                    }
                  }
                },
                singleLine = true,
                enabled = !ownUsername.isNullOrBlank(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions =
                  KeyboardActions(
                    onSearch = {
                      if (!ownUsername.isNullOrBlank() && usernameQuery.isNotBlank()) {
                        onLookupContactByUsername(usernameQuery)
                      }
                    }
                  ),
                modifier = Modifier.weight(1f).testTag("add_contact_username_input"),
              )
              Button(
                enabled =
                  !ownUsername.isNullOrBlank() &&
                    usernameQuery.isNotBlank() &&
                    contactLookupState !is ContactLookupUiState.Searching,
                onClick = { onLookupContactByUsername(usernameQuery) },
                modifier =
                  Modifier.heightIn(min = 52.dp)
                    .testTag("add_contact_search_button"),
              ) {
                Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.chats_add_contact_search))
              }
            }
            Text(
              text = stringResource(R.string.chats_add_contact_search_helper),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 4.dp).testTag("add_contact_search_helper"),
            )

            when (val lookup = contactLookupState) {
              ContactLookupUiState.Idle -> Unit
              ContactLookupUiState.Searching -> {
                Box(
                  modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).testTag("add_contact_loading"),
                  contentAlignment = Alignment.Center,
                ) {
                  CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
              }
              is ContactLookupUiState.Error -> {
                val errorText =
                  when (lookup.reason) {
                    ContactLookupErrorReason.NOT_FOUND ->
                      stringResource(R.string.chats_add_contact_err_not_found)
                    ContactLookupErrorReason.UNAPPROVED ->
                      stringResource(R.string.chats_add_contact_err_unapproved)
                    ContactLookupErrorReason.SELF_NOT_ALLOWED ->
                      stringResource(R.string.chats_add_contact_err_self)
                    ContactLookupErrorReason.BLOCKED_OR_UNAUTHORIZED ->
                      stringResource(R.string.chats_add_contact_err_blocked)
                    ContactLookupErrorReason.OWN_USERNAME_REQUIRED ->
                      stringResource(R.string.chats_add_contact_err_own_username_required)
                    ContactLookupErrorReason.INVALID_FORMAT ->
                      stringResource(R.string.auth_err_invalid_username)
                    ContactLookupErrorReason.QUERY_TOO_SHORT ->
                      stringResource(R.string.chats_add_contact_err_query_too_short)
                    ContactLookupErrorReason.GENERIC ->
                      lookup.detail ?: stringResource(R.string.chats_add_contact_err_not_found)
                  }
                Surface(
                  color = MaterialTheme.colorScheme.errorContainer,
                  shape = MaterialTheme.shapes.medium,
                  modifier = Modifier.fillMaxWidth().testTag("add_contact_error_banner"),
                ) {
                  Text(
                    text = errorText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                  )
                }
              }
              is ContactLookupUiState.Found -> {
                AddContactConfirmPreviewCard(
                  profile = lookup.profile,
                  showBackToResults = false,
                  onBackToResults = {},
                  onConfirm = {
                    showAddContactSheet = false
                    selectedCandidate = null
                    onConfirmAddContact(lookup.profile)
                  },
                )
              }
              is ContactLookupUiState.Results -> {
                val activeSelection = selectedCandidate
                if (activeSelection != null) {
                  AddContactConfirmPreviewCard(
                    profile = activeSelection,
                    showBackToResults = lookup.candidates.size > 1,
                    onBackToResults = { selectedCandidate = null },
                    onConfirm = {
                      showAddContactSheet = false
                      selectedCandidate = null
                      onConfirmAddContact(activeSelection)
                    },
                  )
                } else if (lookup.candidates.isEmpty()) {
                  Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth().testTag("add_contact_empty_state"),
                  ) {
                    Text(
                      text = stringResource(R.string.chats_add_contact_no_results),
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      textAlign = TextAlign.Center,
                      modifier = Modifier.fillMaxWidth().padding(16.dp),
                    )
                  }
                } else {
                  LazyColumn(
                    modifier =
                      Modifier.fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .testTag("add_contact_results_list"),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    items(lookup.candidates, key = { it.uid }) { candidate ->
                      Card(
                        colors =
                          CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                          ),
                        shape = MaterialTheme.shapes.medium,
                        modifier =
                          Modifier.fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clickable { selectedCandidate = candidate }
                            .testTag("add_contact_result_row_${candidate.uid}"),
                      ) {
                        Row(
                          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                          AmKaAvatar(
                            uid = candidate.uid,
                            displayName = candidate.fullName,
                            firstName = candidate.firstName,
                            photoUrl = candidate.photoUrl,
                            size = 44.dp,
                          )
                          Column(modifier = Modifier.weight(1f)) {
                            Text(
                              text = candidate.fullName,
                              style = MaterialTheme.typography.titleMedium,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis,
                            )
                            candidate.username?.takeIf { it.isNotBlank() }?.let { uname ->
                              Text(
                                text = "@$uname",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                              )
                            }
                          }
                          Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showMessageRequestsSheet) {
    val windowScope = rememberAmKaWindowScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ProvideAmKaWindowScope(windowScope) {
      ModalBottomSheet(
        onDismissRequest = { showMessageRequestsSheet = false },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
      ) {
        ProvideAmKaWindowScope(windowScope) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
                .testTag("message_requests_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 4.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = stringResource(R.string.chats_message_requests_title),
                style = MaterialTheme.typography.titleLarge,
              )
              Text(
                text = stringResource(R.string.chats_message_requests_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f))

            if (messageRequests.isEmpty()) {
              Text(
                text = stringResource(R.string.chats_message_requests_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
              )
            } else {
              LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                items(messageRequests, key = { it.conversationId }) { req ->
                  val peerOverview = membersByUid[req.peerUid]
                  val peerProfile = peerOverview?.profile
                  val localContact = contactsByUid[req.peerUid]
                  val resolved =
                    PeerDisplayNameResolver.resolve(
                      peerUid = req.peerUid,
                      localContact = localContact,
                      profile = peerProfile,
                      conversationNameSnapshot = req.peerNameSnapshot,
                    )
                  val displayName =
                    resolved.displayName.ifBlank { stringResource(R.string.chat_overlay_family_member) }
                  MessageRequestRow(
                    conversation = req,
                    displayName = displayName,
                    username = peerProfile?.username,
                    firstName = resolved.firstName ?: peerProfile?.firstName,
                    photoUrl = resolved.photoUrl ?: peerProfile?.photoUrl,
                    onClick = {
                      showMessageRequestsSheet = false
                      onOpenChatWithMember(req.peerUid, displayName)
                    },
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AddContactConfirmPreviewCard(
  profile: UserProfileDoc,
  showBackToResults: Boolean,
  onBackToResults: () -> Unit,
  onConfirm: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth().testTag("add_contact_result_card"),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (showBackToResults) {
        TextButton(
          onClick = onBackToResults,
          modifier = Modifier.heightIn(min = 48.dp).testTag("add_contact_back_to_results_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.size(6.dp))
          Text(stringResource(R.string.chats_add_contact_back_to_results))
        }
      }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        AmKaAvatar(
          uid = profile.uid,
          displayName = profile.fullName,
          firstName = profile.firstName,
          photoUrl = profile.photoUrl,
          size = 48.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = profile.fullName,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          profile.username?.takeIf { it.isNotBlank() }?.let { uname ->
            Text(
              text = "@$uname",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
      Button(
        onClick = onConfirm,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("add_contact_confirm_button"),
      ) {
        Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(8.dp))
        Text(stringResource(R.string.chats_add_contact_confirm))
      }
    }
  }
}

@Composable
private fun AddedContactRow(
  contact: LocalContact,
  displayName: String,
  firstName: String?,
  photoUrl: String?,
  isOnline: Boolean,
  lastSeenAtMs: Long?,
  onClick: () -> Unit,
) {
  val onlineDotColor =
    if (LocalAmKaDarkTheme.current) OnlineIndicatorDark else OnlineIndicatorLight
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = MaterialTheme.shapes.medium,
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag("added_contact_row_${contact.uid}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp).fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(modifier = Modifier.size(46.dp)) {
        AmKaAvatar(
          uid = contact.uid,
          displayName = displayName,
          firstName = firstName,
          photoUrl = photoUrl,
          size = 46.dp,
        )
        if (isOnline) {
          Box(
            modifier =
              Modifier.align(Alignment.BottomEnd)
                .size(12.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(2.dp)
          ) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .clip(CircleShape)
                  .background(onlineDotColor)
            )
          }
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = displayName,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        val subtitle =
          when {
            isOnline -> "@${contact.username} • ${stringResource(R.string.family_status_online)}"
            lastSeenAtMs != null -> "@${contact.username} • ${formatLastSeenText(lastSeenAtMs)}"
            else -> "@${contact.username}"
          }
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = if (isOnline) onlineDotColor else MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun ConversationRow(
  conversation: ConversationEntity,
  displayName: String,
  firstName: String?,
  photoUrl: String?,
  isOnline: Boolean,
  lastSeenAtMs: Long?,
  onClick: () -> Unit,
) {
  val timeText =
    remember(conversation.lastMessageAtMs) {
      if (conversation.lastMessageAtMs <= 0L) ""
      else DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(conversation.lastMessageAtMs))
    }
  val onlineDotColor =
    if (LocalAmKaDarkTheme.current) OnlineIndicatorDark else OnlineIndicatorLight

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = MaterialTheme.shapes.medium,
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .testTag("conversation_row_${conversation.peerUid}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp).fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(modifier = Modifier.size(52.dp)) {
        AmKaAvatar(
          uid = conversation.peerUid,
          displayName = displayName,
          firstName = firstName,
          photoUrl = photoUrl,
          size = 52.dp,
        )
        if (isOnline) {
          Box(
            modifier =
              Modifier.align(Alignment.BottomEnd)
                .size(14.dp)
                .testTag("chats_online_dot_${conversation.peerUid}")
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(2.dp)
          ) {
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .clip(CircleShape)
                  .background(onlineDotColor)
            )
          }
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = displayName,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          if (timeText.isNotEmpty()) {
            Text(
              text = timeText,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val isDeletedPreview =
            conversation.lastMessagePreview == com.amka.ubayusuf.data.local.MessageEntity.DELETED_PREVIEW_SENTINEL
          val previewText =
            when {
              isDeletedPreview -> stringResource(R.string.chat_message_deleted)
              conversation.lastMessagePreview.isNotBlank() -> conversation.lastMessagePreview
              conversation.requestStatus == ConversationEntity.REQUEST_OUTGOING_PENDING ->
                stringResource(R.string.chats_request_sent_badge)
              isOnline -> stringResource(R.string.family_status_online)
              lastSeenAtMs != null -> formatLastSeenText(lastSeenAtMs)
              else -> stringResource(R.string.chats_no_messages_yet)
            }
          val previewColor =
            if (conversation.lastMessagePreview.isBlank() && isOnline) onlineDotColor
            else MaterialTheme.colorScheme.onSurfaceVariant
          Text(
            text = previewText,
            style = MaterialTheme.typography.bodyMedium,
            color = previewColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (conversation.requestStatus == ConversationEntity.REQUEST_OUTGOING_PENDING) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("conversation_pending_badge_${conversation.peerUid}"),
              ) {
                Text(
                  text = stringResource(R.string.chats_request_sent_badge),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
            }
            if (conversation.unreadCount > 0) {
              Badge { Text(conversation.unreadCount.toString()) }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MessageRequestsEntryRow(
  requestsCount: Int,
  onClick: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    shape = MaterialTheme.shapes.medium,
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 56.dp)
        .clickable(onClick = onClick)
        .testTag("chats_message_requests_row"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Rounded.MarkChatUnread,
            contentDescription = stringResource(R.string.chats_message_requests_title),
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(22.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = stringResource(R.string.chats_message_requests_title),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = stringResource(R.string.chats_message_requests_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Badge(modifier = Modifier.testTag("chats_message_requests_badge")) {
        Text(requestsCount.toString())
      }
    }
  }
}

@Composable
private fun MessageRequestRow(
  conversation: ConversationEntity,
  displayName: String,
  username: String?,
  firstName: String?,
  photoUrl: String?,
  onClick: () -> Unit,
) {
  val timeText =
    remember(conversation.lastMessageAtMs) {
      if (conversation.lastMessageAtMs <= 0L) ""
      else DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(conversation.lastMessageAtMs))
    }
  Card(
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
      ),
    shape = MaterialTheme.shapes.medium,
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 56.dp)
        .clickable(onClick = onClick)
        .testTag("message_request_row_${conversation.peerUid}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      AmKaAvatar(
        uid = conversation.peerUid,
        displayName = displayName,
        firstName = firstName,
        photoUrl = photoUrl,
        size = 46.dp,
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = displayName,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          if (timeText.isNotEmpty()) {
            Text(
              text = timeText,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        if (!username.isNullOrBlank()) {
          Text(
            text = "@$username",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        if (conversation.lastMessagePreview.isNotBlank()) {
          val requestPreview =
            if (conversation.lastMessagePreview == com.amka.ubayusuf.data.local.MessageEntity.DELETED_PREVIEW_SENTINEL) {
              stringResource(R.string.chat_message_deleted)
            } else {
              conversation.lastMessagePreview
            }
          Text(
            text = requestPreview,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
      if (conversation.unreadCount > 0) {
        Badge { Text(conversation.unreadCount.toString()) }
      }
    }
  }
}
