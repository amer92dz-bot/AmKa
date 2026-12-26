package com.amka.ubayusuf.chatheads

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.ui.chat.MessageBubble
import com.amka.ubayusuf.ui.components.AmKaAvatar

/**
 * Polished Messenger/Telegram-style floating conversation overlay hosted in [ChatHeadService].
 * Text-only because a Service overlay has no ActivityResultRegistry for attachment picking;
 * tapping the notification opens the full app for attachments.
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
  onHeaderDrag: (Float, Float) -> Unit,
  onClearError: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  var draft by rememberSaveable(uiState.peerUid) { mutableStateOf("") }
  val listState = rememberLazyListState()

  val fallbackName = stringResource(R.string.chat_overlay_family_member)
  val displayPeerName =
    uiState.peerName
      .takeUnless { PeerDisplayNameResolver.isLikelyRawIdentifier(it, uiState.peerUid) }
      ?.let(PeerDisplayNameResolver::normalize)
      ?: fallbackName

  LaunchedEffect(uiState.messages.size) {
    if (uiState.messages.isNotEmpty()) {
      listState.animateScrollToItem(uiState.messages.lastIndex)
    }
  }

  Surface(
    modifier = modifier.fillMaxSize().testTag("chat_overlay_root"),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.background,
    tonalElevation = 4.dp,
    shadowElevation = 14.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      val dragDesc = stringResource(R.string.chat_overlay_drag_desc)
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier =
          Modifier.fillMaxWidth()
            .semantics { contentDescription = dragDesc }
            .pointerInput(Unit) {
              detectDragGestures { change, dragAmount ->
                change.consume()
                onHeaderDrag(dragAmount.x, dragAmount.y)
              }
            }
            .testTag("overlay_drag_header"),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          // Compact visual drag handle pill
          Box(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 2.dp),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier.size(width = 32.dp, height = 3.5.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f))
            )
          }
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .padding(start = 12.dp, end = 2.dp, top = 2.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            AmKaAvatar(
              uid = uiState.peerUid,
              displayName = displayPeerName,
              firstName = uiState.peerFirstName,
              photoUrl = uiState.peerPhotoUrl,
              size = 38.dp,
              modifier = Modifier.testTag("overlay_header_avatar"),
            )
            Spacer(Modifier.width(10.dp))
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.Center,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = displayPeerName,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false).testTag("overlay_header_name"),
                )
                Icon(
                  imageVector = Icons.Rounded.Lock,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                  modifier = Modifier.size(12.dp).testTag("overlay_header_lock_icon"),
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
              onClick = onMinimize,
              modifier = Modifier.size(48.dp).testTag("overlay_minimize_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = stringResource(R.string.chat_overlay_minimize_desc),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = onClose,
              modifier = Modifier.size(48.dp).testTag("overlay_close_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.chat_overlay_close_desc),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }
      }

      HorizontalDivider(
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f),
      )

      if (uiState.isIncomingRequest) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
          shape = MaterialTheme.shapes.medium,
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .testTag("overlay_request_banner"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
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
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .testTag("overlay_outgoing_pending_banner"),
        ) {
          Text(
            text = stringResource(R.string.chat_outgoing_pending_banner, displayPeerName),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }
      }

      if (!uiState.errorMessage.isNullOrBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = MaterialTheme.shapes.small,
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 4.dp)
              .testTag("overlay_error_banner"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = uiState.errorMessage,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.weight(1f).padding(vertical = 6.dp),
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
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Box(
              modifier =
                Modifier.size(44.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
              )
            }
            Spacer(Modifier.height(8.dp))
            Text(
              text = stringResource(R.string.chat_empty_subtitle, displayPeerName),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
            )
          }
        } else {
          LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().testTag("overlay_message_list"),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            items(uiState.messages, key = { it.messageId }) { msg ->
              MessageBubble(
                message = msg,
                isMine = msg.senderUid == uiState.selfUid,
              )
            }
          }
        }
      }

      HorizontalDivider(
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f),
      )

      if (uiState.isIncomingRequest) {
        Surface(color = MaterialTheme.colorScheme.surface) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("overlay_request_actions"),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = stringResource(R.string.chat_incoming_request_prompt),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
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
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 7.dp),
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
              maxLines = 3,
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
}
