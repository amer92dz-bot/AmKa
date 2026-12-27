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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.ui.chat.formatLastSeenText
import com.amka.ubayusuf.ui.components.AmKaAvatar
import com.amka.ubayusuf.ui.theme.LocalAmKaDarkTheme
import com.amka.ubayusuf.ui.theme.OnlineIndicatorDark
import com.amka.ubayusuf.ui.theme.OnlineIndicatorLight
import java.text.DateFormat
import java.util.Date

/**
 * Messenger-style floating conversations picker hosted directly inside the fullscreen
 * overlay window (never launches MainActivity). Inherits the resolved app LayoutDirection
 * (RTL in Arabic, LTR in English) and theme colors.
 */
@Composable
internal fun ChatOverlayConversationsPanel(
  conversations: List<OverlayConversationSummary>,
  activePeerUid: String,
  onSelectConversation: (OverlayConversationSummary) -> Unit,
  onDismiss: () -> Unit,
  navigationInsets: WindowInsets = WindowInsets.navigationBars,
  imeInsets: WindowInsets = WindowInsets.ime,
) {
  var searchQuery by rememberSaveable { mutableStateOf("") }
  val fallbackName = stringResource(R.string.chat_overlay_family_member)
  val totalUnread = remember(conversations) { conversations.count { it.conversation.unreadCount > 0 } }
  val filteredConversations =
    remember(conversations, searchQuery, fallbackName) {
      val trimmed = searchQuery.trim()
      val base = conversations.sortedByDescending { it.conversation.lastMessageAtMs }
      if (trimmed.isEmpty()) {
        base
      } else {
        base.filter { item ->
          val resolvedName = item.displayName.ifBlank { fallbackName }
          resolvedName.contains(trimmed, ignoreCase = true) ||
            item.conversation.lastMessagePreview.contains(trimmed, ignoreCase = true)
        }
      }
    }

  val containerInsets = WindowInsets.statusBars.union(navigationInsets).union(imeInsets)

  Box(
    modifier =
      Modifier.fillMaxSize()
        .windowInsetsPadding(containerInsets),
    contentAlignment = Alignment.TopCenter,
  ) {
    Box(
      modifier =
        Modifier.matchParentSize()
          .background(Color.Black.copy(alpha = 0.44f))
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onDismiss,
          )
          .testTag("overlay_conversations_panel_scrim"),
    )
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
      shadowElevation = 16.dp,
      border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
      modifier =
        Modifier.padding(horizontal = 14.dp, vertical = 18.dp)
          .fillMaxWidth()
          .widthIn(max = 520.dp)
          .heightIn(max = 560.dp)
          .testTag("overlay_conversations_panel"),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(start = 18.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(R.string.nav_chats),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f).testTag("overlay_conversations_panel_title"),
          )
          if (totalUnread > 0) {
            Badge(modifier = Modifier.testTag("overlay_conversations_panel_unread")) {
              Text(if (totalUnread > 99) "99+" else totalUnread.toString())
            }
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.size(48.dp).testTag("overlay_conversations_panel_close"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.common_close),
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(22.dp),
            )
          }
        }

        if (conversations.isNotEmpty()) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
              Text(
                text = stringResource(R.string.chat_overlay_search_chats_hint),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(
                  onClick = { searchQuery = "" },
                  modifier = Modifier.size(48.dp).testTag("overlay_conversations_search_clear"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.chats_add_contact_clear),
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                unfocusedBorderColor = Color.Transparent,
              ),
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(bottom = 10.dp)
                .testTag("overlay_conversations_search_input"),
          )
        }

        HorizontalDivider(
          thickness = 0.5.dp,
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
        )

        when {
          conversations.isEmpty() -> {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(horizontal = 24.dp, vertical = 32.dp)
                  .testTag("overlay_conversations_empty"),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(26.dp),
                  )
                }
              }
              Text(
                text = stringResource(R.string.chats_empty_title),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
              )
              Text(
                text = stringResource(R.string.chats_empty_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
          filteredConversations.isEmpty() -> {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(horizontal = 24.dp, vertical = 28.dp)
                  .testTag("overlay_conversations_search_empty"),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(R.string.chat_overlay_search_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
          else -> {
            LazyColumn(
              modifier = Modifier.fillMaxWidth().testTag("overlay_conversations_panel_list"),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              items(filteredConversations, key = { it.conversation.conversationId }) { item ->
                OverlayConversationRow(
                  item = item,
                  displayName = item.displayName.ifBlank { fallbackName },
                  isActive = item.peerUid == activePeerUid,
                  onClick = { onSelectConversation(item) },
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun OverlayConversationRow(
  item: OverlayConversationSummary,
  displayName: String,
  isActive: Boolean,
  onClick: () -> Unit,
) {
  val conversation = item.conversation
  val timeText =
    remember(conversation.lastMessageAtMs) {
      if (conversation.lastMessageAtMs <= 0L) ""
      else DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(conversation.lastMessageAtMs))
    }
  val onlineDotColor =
    if (LocalAmKaDarkTheme.current) OnlineIndicatorDark else OnlineIndicatorLight
  val rowBg =
    if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    else Color.Transparent

  Surface(
    color = rowBg,
    shape = RoundedCornerShape(14.dp),
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 64.dp)
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClick = onClick)
        .testTag("overlay_conv_row_${item.peerUid}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(modifier = Modifier.size(46.dp)) {
        AmKaAvatar(
          uid = item.peerUid,
          displayName = displayName,
          firstName = item.firstName,
          photoUrl = item.photoUrl,
          size = 46.dp,
        )
        if (!item.isIncomingRequest && item.isOnline) {
          Box(
            modifier =
              Modifier.align(Alignment.BottomEnd)
                .size(12.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(2.dp)
                .testTag("overlay_conv_online_dot_${item.peerUid}"),
          ) {
            Box(
              modifier = Modifier.fillMaxSize().clip(CircleShape).background(onlineDotColor),
            )
          }
        }
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = displayName,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          if (timeText.isNotEmpty()) {
            Spacer(Modifier.width(8.dp))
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
            conversation.lastMessagePreview == MessageEntity.DELETED_PREVIEW_SENTINEL
          val previewText =
            when {
              isDeletedPreview -> stringResource(R.string.chat_message_deleted)
              conversation.lastMessagePreview.isNotBlank() -> conversation.lastMessagePreview
              item.isIncomingRequest -> stringResource(R.string.chat_incoming_request_title)
              conversation.requestStatus == ConversationEntity.REQUEST_OUTGOING_PENDING ->
                stringResource(R.string.chats_request_sent_badge)
              item.isOnline -> stringResource(R.string.family_status_online)
              item.lastSeenAtMs != null -> formatLastSeenText(item.lastSeenAtMs)
              else -> stringResource(R.string.chats_no_messages_yet)
            }
          val previewColor =
            if (conversation.lastMessagePreview.isBlank() && item.isOnline && !item.isIncomingRequest) {
              onlineDotColor
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            }
          Text(
            text = previewText,
            style = MaterialTheme.typography.bodySmall,
            color = previewColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (item.isIncomingRequest) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
              ) {
                Text(
                  text = stringResource(R.string.chat_incoming_request_title),
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            } else if (conversation.requestStatus == ConversationEntity.REQUEST_OUTGOING_PENDING) {
              Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.small,
              ) {
                Text(
                  text = stringResource(R.string.chats_request_sent_badge),
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
              }
            }
            if (conversation.unreadCount > 0) {
              Badge(modifier = Modifier.testTag("overlay_conv_unread_${item.peerUid}")) {
                Text(if (conversation.unreadCount > 99) "99+" else conversation.unreadCount.toString())
              }
            }
          }
        }
      }
    }
  }
}
