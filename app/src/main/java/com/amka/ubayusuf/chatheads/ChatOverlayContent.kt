package com.amka.ubayusuf.chatheads

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.ui.chat.MessageBubble
import com.amka.ubayusuf.ui.components.AmKaAvatar

/**
 * Text-only Messenger-style floating conversation overlay hosted in [ChatHeadService].
 * Attachment picking is intentionally omitted here because a Service overlay has no
 * ActivityResultRegistry; users can tap the notification to open the full app for attachments.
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

  LaunchedEffect(uiState.messages.size) {
    if (uiState.messages.isNotEmpty()) {
      listState.animateScrollToItem(uiState.messages.lastIndex)
    }
  }

  Surface(
    modifier = modifier.fillMaxSize().testTag("chat_overlay_root"),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.background,
    tonalElevation = 6.dp,
    shadowElevation = 12.dp,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      val dragDesc = stringResource(R.string.chat_overlay_drag_desc)
      Surface(
        color = MaterialTheme.colorScheme.surface,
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
        Row(
          modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          AmKaAvatar(
            uid = uiState.peerUid,
            displayName = uiState.peerName,
            photoUrl = uiState.peerPhotoUrl,
            size = 38.dp,
          )
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = uiState.peerName.ifBlank { uiState.peerUid },
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("overlay_header_name"),
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text =
                  if (uiState.isPeerTyping) {
                    stringResource(R.string.chat_typing)
                  } else {
                    stringResource(R.string.chat_e2ee_badge)
                  },
                style = MaterialTheme.typography.labelSmall,
                color =
                  if (uiState.isPeerTyping) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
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
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
          IconButton(
            onClick = onClose,
            modifier = Modifier.size(48.dp).testTag("overlay_close_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.chat_overlay_close_desc),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      HorizontalDivider(
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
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
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = stringResource(R.string.chat_incoming_request_title),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
              text = stringResource(R.string.chat_incoming_request_body, uiState.peerName),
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
            text = stringResource(R.string.chat_outgoing_pending_banner, uiState.peerName),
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
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
              modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(
              text = stringResource(R.string.chat_empty_subtitle, uiState.peerName),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        } else {
          LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().testTag("overlay_message_list"),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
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
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
      )

      if (uiState.isIncomingRequest) {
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
      } else {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          OutlinedTextField(
            value = draft,
            onValueChange = { next ->
              draft = next
              onDraftChanged(next)
            },
            placeholder = {
              Text(
                text = stringResource(R.string.chat_input_hint),
                style = MaterialTheme.typography.bodyMedium,
              )
            },
            singleLine = false,
            maxLines = 3,
            shape = RoundedCornerShape(22.dp),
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
              ),
            modifier = Modifier.size(48.dp).testTag("overlay_send_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Send,
              contentDescription = stringResource(R.string.chat_send),
            )
          }
        }
      }
    }
  }
}
