package com.amka.ubayusuf.chatheads

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.messaging.MessageActionPolicy
import com.amka.ubayusuf.ui.chat.MessageBubble
import com.amka.ubayusuf.ui.components.AmKaAvatar

/**
 * Fullscreen Messenger-style floating conversation overlay hosted in [ChatHeadService].
 * Uses in-window action sheets and edit cards (instead of nested Android Dialog/Popup windows)
 * so long-press Edit/Delete works reliably across all Android versions inside a Service overlay.
 */
@Composable
fun ChatOverlayContent(
  uiState: ChatOverlayUiState,
  onMinimize: () -> Unit,
  onClose: () -> Unit,
  onSendMessage: (String) -> Unit,
  onDraftChanged: (String) -> Unit,
  onAcceptRequest: () -> Unit,
  onDeclineRequest: () -> Unit,
  onBlockRequest: () -> Unit,
  onHeaderDrag: (Float, Float) -> Unit = { _, _ -> },
  onClearError: () -> Unit = {},
  onEditMessage: (String, String) -> Unit = { _, _ -> },
  onDeleteForMe: (String) -> Unit = {},
  onDeleteForBoth: (String) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var draft by rememberSaveable(uiState.peerUid) { mutableStateOf(uiState.draft) }
  LaunchedEffect(uiState.peerUid, uiState.draft) {
    if (draft != uiState.draft) {
      draft = uiState.draft
    }
  }

  var actionMenuMessage by remember(uiState.peerUid) { mutableStateOf<MessageEntity?>(null) }
  var editingMessage by remember(uiState.peerUid) { mutableStateOf<MessageEntity?>(null) }

  val listState = rememberLazyListState()
  val fallbackName = stringResource(R.string.chat_overlay_family_member)
  val displayPeerName =
    uiState.peerName
      .takeUnless { PeerDisplayNameResolver.isLikelyRawIdentifier(it, uiState.peerUid) }
      ?.let(PeerDisplayNameResolver::normalize)
      ?: fallbackName

  LaunchedEffect(uiState.peerUid, uiState.messages.size) {
    if (uiState.messages.isNotEmpty()) {
      listState.animateScrollToItem(uiState.messages.lastIndex)
    }
  }

  val sheetShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
  val bottomInsets = WindowInsets.navigationBars.union(WindowInsets.ime)

  Box(
    modifier =
      modifier.fillMaxSize()
        .background(Color.Black.copy(alpha = 0.28f))
        .testTag("chat_overlay_root"),
  ) {
    Surface(
      modifier =
        Modifier.fillMaxSize()
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(top = 6.dp)
          .testTag("chat_overlay_sheet"),
      shape = sheetShape,
      color = MaterialTheme.colorScheme.background,
      tonalElevation = 2.dp,
      shadowElevation = 16.dp,
    ) {
      Column(modifier = Modifier.fillMaxSize()) {
        // Header: Avatar on start minimizes back to bubble, peer name + subtle lock, Close (X) on end.
        // No separate minimize button (Messenger-exact behavior).
        val minimizeDesc = stringResource(R.string.chat_overlay_minimize_desc)
        Surface(
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 2.dp,
          modifier = Modifier.fillMaxWidth().testTag("overlay_header"),
        ) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(48.dp)
                  .clip(CircleShape)
                  .clickable(
                    role = Role.Button,
                    onClickLabel = minimizeDesc,
                    onClick = onMinimize,
                  )
                  .semantics { contentDescription = minimizeDesc }
                  .testTag("overlay_header_avatar"),
              contentAlignment = Alignment.Center,
            ) {
              AmKaAvatar(
                uid = uiState.peerUid,
                displayName = displayPeerName,
                firstName = uiState.peerFirstName,
                photoUrl = uiState.peerPhotoUrl,
                size = 40.dp,
              )
            }
            Spacer(Modifier.width(8.dp))
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.Center,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Text(
                  text = displayPeerName,
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false).testTag("overlay_header_name"),
                )
                Icon(
                  imageVector = Icons.Rounded.Lock,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                  modifier = Modifier.size(13.dp).testTag("overlay_header_lock_icon"),
                )
              }
              if (uiState.isPeerTyping) {
                Text(
                  text = stringResource(R.string.chat_typing),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.testTag("overlay_header_subtitle"),
                )
              }
            }
            IconButton(
              onClick = onClose,
              modifier = Modifier.size(48.dp).testTag("overlay_close_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.chat_overlay_close_desc),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
              )
            }
          }
        }

        HorizontalDivider(
          thickness = 0.5.dp,
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
        )

        if (uiState.isIncomingRequest) {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            shape = MaterialTheme.shapes.medium,
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("overlay_request_banner"),
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = stringResource(R.string.chat_incoming_request_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
              Text(
                text = stringResource(R.string.chat_incoming_request_body, displayPeerName),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        } else if (uiState.isOutgoingPending) {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = MaterialTheme.shapes.small,
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("overlay_outgoing_pending_banner"),
          ) {
            Text(
              text = stringResource(R.string.chat_outgoing_pending_banner, displayPeerName),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }

        if (!uiState.errorMessage.isNullOrBlank()) {
          Surface(
            color = MaterialTheme.colorScheme.errorContainer,
            shape = MaterialTheme.shapes.small,
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("overlay_error_banner"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = uiState.errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f).padding(vertical = 8.dp),
              )
              IconButton(
                onClick = onClearError,
                modifier = Modifier.size(48.dp).testTag("overlay_error_dismiss"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Close,
                  contentDescription = stringResource(R.string.chat_overlay_close_desc),
                  tint = MaterialTheme.colorScheme.onErrorContainer,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          if (uiState.messages.isEmpty()) {
            Column(
              modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              Box(
                modifier =
                  Modifier.size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Lock,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp),
                )
              }
              Spacer(Modifier.height(10.dp))
              Text(
                text = stringResource(R.string.chat_empty_subtitle, displayPeerName),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          } else {
            LazyColumn(
              state = listState,
              modifier = Modifier.fillMaxSize().testTag("overlay_message_list"),
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              items(uiState.messages, key = { it.messageId }) { msg ->
                MessageBubble(
                  message = msg,
                  isMine = msg.senderUid == uiState.selfUid,
                  selfUid = uiState.selfUid,
                  isIncomingRequest = uiState.isIncomingRequest,
                  onLongPressOverride = { selected ->
                    actionMenuMessage = selected
                  },
                )
              }
            }
          }
        }

        HorizontalDivider(
          thickness = 0.5.dp,
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
        )

        if (uiState.isIncomingRequest) {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth().windowInsetsPadding(bottomInsets),
          ) {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 10.dp)
                  .testTag("overlay_request_actions"),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(
                text = stringResource(R.string.chat_incoming_request_prompt),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                TextButton(
                  onClick = onBlockRequest,
                  enabled = !uiState.isBusy,
                  colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                  modifier = Modifier.height(48.dp).testTag("overlay_request_block_button"),
                ) {
                  Text(text = stringResource(R.string.chat_request_block), maxLines = 1)
                }
                OutlinedButton(
                  onClick = onDeclineRequest,
                  enabled = !uiState.isBusy,
                  modifier = Modifier.weight(1f).height(48.dp).testTag("overlay_request_decline_button"),
                ) {
                  Text(text = stringResource(R.string.chat_request_decline), maxLines = 1)
                }
                Button(
                  onClick = onAcceptRequest,
                  enabled = !uiState.isBusy,
                  modifier = Modifier.weight(1f).height(48.dp).testTag("overlay_request_accept_button"),
                ) {
                  Text(text = stringResource(R.string.chat_request_accept), maxLines = 1)
                }
              }
            }
          }
        } else {
          Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth().windowInsetsPadding(bottomInsets),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = draft,
                onValueChange = { next ->
                  draft = next
                  onDraftChanged(next)
                },
                placeholder = {
                  Text(
                    text = stringResource(R.string.chat_overlay_input_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                singleLine = false,
                maxLines = 4,
                shape = RoundedCornerShape(24.dp),
                colors =
                  OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f),
                  ),
                keyboardOptions =
                  KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Send,
                  ),
                keyboardActions =
                  KeyboardActions(
                    onSend = {
                      val toSend = draft.trim()
                      if (toSend.isNotEmpty() && !uiState.isBusy) {
                        draft = ""
                        onDraftChanged("")
                        onSendMessage(toSend)
                      }
                    }
                  ),
                modifier = Modifier.weight(1f).testTag("overlay_message_input"),
              )
              FilledIconButton(
                onClick = {
                  val toSend = draft.trim()
                  if (toSend.isNotEmpty() && !uiState.isBusy) {
                    draft = ""
                    onDraftChanged("")
                    onSendMessage(toSend)
                  }
                },
                enabled = draft.isNotBlank() && !uiState.isBusy,
                shape = CircleShape,
                colors =
                  IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                  ),
                modifier = Modifier.size(48.dp).testTag("overlay_send_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Send,
                  contentDescription = stringResource(R.string.chat_send),
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }
    }

    // In-window message action menu card (safe inside Service overlay without nested Popup window)
    actionMenuMessage?.let { targetMsg ->
      val caps =
        remember(targetMsg, uiState.selfUid, uiState.isIncomingRequest) {
          MessageActionPolicy.evaluate(
            message = targetMsg,
            selfUid = uiState.selfUid,
            isIncomingRequest = uiState.isIncomingRequest,
          )
        }
      if (!caps.hasAnyAction) {
        actionMenuMessage = null
      } else {
        Box(
          modifier =
            Modifier.fillMaxSize()
              .background(Color.Black.copy(alpha = 0.38f))
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { actionMenuMessage = null },
              )
              .testTag("overlay_message_action_scrim"),
          contentAlignment = Alignment.Center,
        ) {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 12.dp,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
            modifier =
              Modifier.widthIn(min = 220.dp, max = 300.dp)
                .padding(horizontal = 24.dp)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = null,
                  onClick = {},
                )
                .testTag("overlay_message_action_menu_${targetMsg.messageId}"),
          ) {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
              if (caps.canEdit) {
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(48.dp)
                      .clickable {
                        actionMenuMessage = null
                        editingMessage = targetMsg
                      }
                      .padding(horizontal = 16.dp)
                      .testTag("overlay_action_edit_${targetMsg.messageId}"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                  )
                  Text(
                    text = stringResource(R.string.chat_action_edit),
                    style = MaterialTheme.typography.bodyLarge,
                  )
                }
              }
              if (caps.canDeleteForMe) {
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(48.dp)
                      .clickable {
                        actionMenuMessage = null
                        onDeleteForMe(targetMsg.messageId)
                      }
                      .padding(horizontal = 16.dp)
                      .testTag("overlay_action_delete_for_me_${targetMsg.messageId}"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                  )
                  Text(
                    text = stringResource(R.string.chat_action_delete_for_me),
                    style = MaterialTheme.typography.bodyLarge,
                  )
                }
              }
              if (caps.canDeleteForBoth) {
                Row(
                  modifier =
                    Modifier.fillMaxWidth()
                      .height(48.dp)
                      .clickable {
                        actionMenuMessage = null
                        onDeleteForBoth(targetMsg.messageId)
                      }
                      .padding(horizontal = 16.dp)
                      .testTag("overlay_action_delete_for_both_${targetMsg.messageId}"),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp),
                  )
                  Text(
                    text = stringResource(R.string.chat_action_delete_for_both),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                  )
                }
              }
            }
          }
        }
      }
    }

    // In-window edit message card (safe inside Service overlay without nested Dialog window)
    editingMessage?.let { msgToEdit ->
      var editedText by remember(msgToEdit.messageId) { mutableStateOf(msgToEdit.bodyText) }
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .windowInsetsPadding(WindowInsets.ime)
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = { editingMessage = null },
            )
            .testTag("overlay_edit_scrim"),
        contentAlignment = Alignment.Center,
      ) {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 6.dp,
          shadowElevation = 14.dp,
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 20.dp)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
              )
              .testTag("overlay_edit_dialog"),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = stringResource(R.string.chat_edit_dialog_title),
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            )
            OutlinedTextField(
              value = editedText,
              onValueChange = { editedText = it },
              maxLines = 5,
              modifier = Modifier.fillMaxWidth().testTag("overlay_edit_input"),
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              TextButton(
                onClick = { editingMessage = null },
                modifier = Modifier.height(48.dp).testTag("overlay_edit_cancel_button"),
              ) {
                Text(stringResource(R.string.common_cancel))
              }
              Spacer(Modifier.width(8.dp))
              Button(
                onClick = {
                  val trimmed = editedText.trim()
                  if (trimmed.isNotEmpty()) {
                    editingMessage = null
                    onEditMessage(msgToEdit.messageId, trimmed)
                  }
                },
                enabled = editedText.isNotBlank(),
                modifier = Modifier.height(48.dp).testTag("overlay_edit_save_button"),
              ) {
                Text(stringResource(R.string.chat_edit_dialog_save))
              }
            }
          }
        }
      }
    }
  }
}
