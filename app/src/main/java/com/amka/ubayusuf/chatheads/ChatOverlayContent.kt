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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material.icons.rounded.Forum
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.i18n.LocalResolvedLocaleState
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.messaging.MessageActionPolicy
import com.amka.ubayusuf.ui.chat.MessageBubble
import com.amka.ubayusuf.ui.chat.formatLastSeenText
import com.amka.ubayusuf.ui.components.AmKaAvatar
import com.amka.ubayusuf.ui.theme.LocalAmKaDarkTheme
import com.amka.ubayusuf.ui.theme.OnlineIndicatorDark
import com.amka.ubayusuf.ui.theme.OnlineIndicatorLight
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Represents one circular floating chat-head bubble shown in the top strip above the
 * expanded Messenger-style chat sheet.
 */
data class OverlayStripBubble(
  val id: String,
  val peerUid: String,
  val displayName: String,
  val firstName: String? = null,
  val photoUrl: String? = null,
  val unreadCount: Int = 0,
  val isOnline: Boolean = false,
  val isActive: Boolean = false,
)

private sealed interface OverlayListItem {
  val key: String

  data class DateSeparator(
    override val key: String,
    val dayKey: String,
    val timestampMs: Long,
  ) : OverlayListItem

  data class MessageRow(
    override val key: String,
    val message: MessageEntity,
    val topSpacing: Dp,
    val groupedWithPrevious: Boolean,
    val groupedWithNext: Boolean,
  ) : OverlayListItem
}

private fun dayKeyForTimestamp(timestampMs: Long): String {
  val cal = Calendar.getInstance().apply { timeInMillis = timestampMs }
  return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
}

private fun buildOverlayListItems(messages: List<MessageEntity>): List<OverlayListItem> {
  if (messages.isEmpty()) return emptyList()
  val result = ArrayList<OverlayListItem>(messages.size + 4)
  var lastDayKey: String? = null
  for (i in messages.indices) {
    val msg = messages[i]
    val dayKey = dayKeyForTimestamp(msg.sentAtMs)
    val isNewDay = dayKey != lastDayKey
    if (isNewDay) {
      result.add(
        OverlayListItem.DateSeparator(
          key = "date_$dayKey",
          dayKey = dayKey,
          timestampMs = msg.sentAtMs,
        )
      )
      lastDayKey = dayKey
    }
    val prev = messages.getOrNull(i - 1)
    val next = messages.getOrNull(i + 1)
    val groupedWithPrev =
      !isNewDay && prev != null && prev.senderUid == msg.senderUid &&
        prev.isDeleted == 0 && msg.isDeleted == 0
    val nextSameDay = next != null && dayKeyForTimestamp(next.sentAtMs) == dayKey
    val groupedWithNext =
      nextSameDay && next.senderUid == msg.senderUid &&
        next.isDeleted == 0 && msg.isDeleted == 0
    val topSpacing =
      when {
        isNewDay -> 6.dp
        prev != null && prev.senderUid == msg.senderUid -> 4.dp
        else -> 10.dp
      }
    result.add(
      OverlayListItem.MessageRow(
        key = msg.messageId,
        message = msg,
        topSpacing = topSpacing,
        groupedWithPrevious = groupedWithPrev,
        groupedWithNext = groupedWithNext,
      )
    )
  }
  return result
}

@Composable
private fun formatOverlayDateSeparator(timestampMs: Long): String {
  val nowMs = System.currentTimeMillis()
  val targetCal = Calendar.getInstance().apply { timeInMillis = timestampMs }
  val todayCal = Calendar.getInstance().apply { timeInMillis = nowMs }
  val yesterdayCal =
    Calendar.getInstance().apply {
      timeInMillis = nowMs
      add(Calendar.DAY_OF_YEAR, -1)
    }
  val locale = LocalResolvedLocaleState.current?.locale ?: Locale.getDefault()
  return when {
    targetCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
      targetCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR) ->
      stringResource(R.string.chat_date_today)
    targetCal.get(Calendar.YEAR) == yesterdayCal.get(Calendar.YEAR) &&
      targetCal.get(Calendar.DAY_OF_YEAR) == yesterdayCal.get(Calendar.DAY_OF_YEAR) ->
      stringResource(R.string.chat_date_yesterday)
    else ->
      remember(timestampMs, locale) {
        DateFormat.getDateInstance(DateFormat.MEDIUM, locale).format(Date(timestampMs))
      }
  }
}

/**
 * Messenger-exact floating conversation overlay hosted in [ChatHeadService]:
 *  - Top translucent strip holding floating circular chat-head bubbles above the sheet.
 *  - Rounded-top solid theme-aware chat sheet filling the rest of the screen.
 *  - Dedicated opaque non-overlapping header bar (no scrim over messages, no floating X overlap).
 *  - Clipped scrolling message list placed strictly between header bottom and composer top.
 *  - Elevated pill-shaped composer lifted above navigation bar and IME insets.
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
  stripBubbles: List<OverlayStripBubble> = emptyList(),
  onSelectBubble: (OverlayStripBubble) -> Unit = {},
  conversations: List<OverlayConversationSummary> = uiState.allConversations,
  totalUnreadConversations: Int = uiState.totalUnreadConversations,
  isConversationsPanelOpen: Boolean? = null,
  onConversationsPanelOpenChanged: (Boolean) -> Unit = {},
  onSelectConversation: (OverlayConversationSummary) -> Unit = {},
  navigationInsets: WindowInsets = WindowInsets.navigationBars,
  imeInsets: WindowInsets = WindowInsets.ime,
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
  var internalPanelOpen by remember { mutableStateOf(false) }
  val panelOpen = isConversationsPanelOpen ?: internalPanelOpen
  val setPanelOpen: (Boolean) -> Unit = { open ->
    if (isConversationsPanelOpen == null) {
      internalPanelOpen = open
    }
    onConversationsPanelOpenChanged(open)
  }

  val listState = rememberLazyListState()
  val fallbackName = stringResource(R.string.chat_overlay_family_member)
  val displayPeerName =
    uiState.peerName
      .takeUnless { PeerDisplayNameResolver.isLikelyRawIdentifier(it, uiState.peerUid) }
      ?.let(PeerDisplayNameResolver::normalize)
      ?: fallbackName

  val effectiveIsOnline = !uiState.isIncomingRequest && uiState.peerIsOnline
  val effectiveLastSeenMs = if (uiState.isIncomingRequest) null else uiState.peerLastSeenAtMs
  val effectiveIsTyping = !uiState.isIncomingRequest && uiState.isPeerTyping

  val isDark = LocalAmKaDarkTheme.current
  val onlineDotColor = if (isDark) OnlineIndicatorDark else OnlineIndicatorLight
  val displayItems = remember(uiState.messages) { buildOverlayListItems(uiState.messages) }

  LaunchedEffect(uiState.peerUid, displayItems.size) {
    if (displayItems.isNotEmpty()) {
      listState.animateScrollToItem(displayItems.lastIndex)
    }
  }

  val bottomInsets = navigationInsets.union(imeInsets)
  val surfaceColor = MaterialTheme.colorScheme.surface
  val sheetBackgroundColor = MaterialTheme.colorScheme.background
  val scrimColor = if (isDark) Color.Black.copy(alpha = 0.48f) else Color.Black.copy(alpha = 0.34f)
  val minimizeDesc = stringResource(R.string.chat_overlay_minimize_desc)
  val launcherDesc = stringResource(R.string.chat_overlay_launcher_desc)
  // Hide the currently active peer's bubble from the top strip (its avatar remains in the sheet header only).
  val inactiveStripBubbles =
    remember(stripBubbles, uiState.peerUid) {
      stripBubbles
        .filter { it.peerUid.isNotBlank() && it.peerUid != uiState.peerUid && !it.isActive }
        .distinctBy { it.peerUid }
        .take((ChatHeadConstants.MAX_VISIBLE_BUBBLES - 1).coerceAtLeast(0))
        .map { it.copy(isActive = false) }
    }

  Box(
    modifier =
      modifier.fillMaxSize()
        .background(scrimColor)
        .testTag("chat_overlay_root"),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // 1. Top floating chat-head bubble strip physically anchored to the RIGHT edge regardless of LTR/RTL.
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .windowInsetsPadding(WindowInsets.statusBars)
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onMinimize,
              )
              .testTag("overlay_bubble_strip"),
          contentAlignment = Alignment.CenterEnd,
        ) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
          ) {
            if (inactiveStripBubbles.isNotEmpty()) {
              LazyRow(
                modifier = Modifier.weight(1f, fill = false),
                reverseLayout = true,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                items(inactiveStripBubbles, key = { it.peerUid }) { bubble ->
                  val bubbleDesc = bubble.displayName.ifBlank { fallbackName }
                  Box(
                    modifier =
                      Modifier.minimumInteractiveComponentSize()
                        .size(52.dp)
                        .clickable(
                          role = Role.Button,
                          onClickLabel = bubbleDesc,
                          onClick = {
                            setPanelOpen(false)
                            onSelectBubble(bubble)
                          },
                        )
                        .semantics { contentDescription = bubbleDesc }
                        .testTag("overlay_strip_bubble_${bubble.peerUid}"),
                    contentAlignment = Alignment.Center,
                  ) {
                    Surface(
                      shape = CircleShape,
                      color = surfaceColor,
                      shadowElevation = 4.dp,
                      border = BorderStroke(1.5.dp, surfaceColor.copy(alpha = 0.9f)),
                      modifier = Modifier.size(52.dp),
                    ) {
                      Box(contentAlignment = Alignment.Center) {
                        AmKaAvatar(
                          uid = bubble.peerUid,
                          displayName = bubble.displayName.ifBlank { fallbackName },
                          firstName = bubble.firstName,
                          photoUrl = bubble.photoUrl,
                          size = 46.dp,
                        )
                      }
                    }
                    if (bubble.isOnline) {
                      Box(
                        modifier =
                          Modifier.align(Alignment.BottomEnd)
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(surfaceColor)
                            .padding(2.dp)
                            .testTag("overlay_strip_online_dot_${bubble.peerUid}"),
                      ) {
                        Box(
                          modifier =
                            Modifier.fillMaxSize()
                              .clip(CircleShape)
                              .background(onlineDotColor),
                        )
                      }
                    } else if (bubble.unreadCount > 0) {
                      Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.error,
                        border = BorderStroke(1.5.dp, surfaceColor),
                        modifier =
                          Modifier.align(Alignment.TopEnd)
                            .heightIn(min = 18.dp)
                            .widthIn(min = 18.dp)
                            .testTag("overlay_strip_unread_${bubble.peerUid}"),
                      ) {
                        Box(
                          contentAlignment = Alignment.Center,
                          modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                        ) {
                          Text(
                            text = if (bubble.unreadCount > 9) "9+" else bubble.unreadCount.toString(),
                            style =
                              MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                lineHeight = 12.sp,
                                fontWeight = FontWeight.Bold,
                              ),
                            color = MaterialTheme.colorScheme.onError,
                          )
                        }
                      }
                    }
                  }
                }
              }
              Spacer(Modifier.width(10.dp))
            }

            // Main launcher bubble anchored at the physical far-right edge.
            Box(
              modifier =
                Modifier.minimumInteractiveComponentSize()
                  .size(52.dp)
                  .clickable(
                    role = Role.Button,
                    onClickLabel = launcherDesc,
                    onClick = { setPanelOpen(!panelOpen) },
                  )
                  .semantics { contentDescription = launcherDesc }
                  .testTag("overlay_launcher_bubble"),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                shadowElevation = 6.dp,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier.size(52.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Forum,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp),
                  )
                }
              }
              if (totalUnreadConversations > 0) {
                Surface(
                  shape = CircleShape,
                  color = MaterialTheme.colorScheme.error,
                  border = BorderStroke(1.5.dp, surfaceColor),
                  modifier =
                    Modifier.align(Alignment.TopEnd)
                      .heightIn(min = 18.dp)
                      .widthIn(min = 18.dp)
                      .testTag("overlay_launcher_unread_badge"),
                ) {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                  ) {
                    Text(
                      text = if (totalUnreadConversations > 9) "9+" else totalUnreadConversations.toString(),
                      style =
                        MaterialTheme.typography.labelSmall.copy(
                          fontSize = 10.sp,
                          lineHeight = 12.sp,
                          fontWeight = FontWeight.Bold,
                        ),
                      color = MaterialTheme.colorScheme.onError,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // 2. Solid rounded-top theme-aware chat sheet floating below the top bubble strip.
      Surface(
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = sheetBackgroundColor,
        tonalElevation = 2.dp,
        shadowElevation = 16.dp,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        modifier =
          Modifier.weight(1f)
            .fillMaxWidth()
            .testTag("chat_overlay_sheet"),
      ) {
        Column(modifier = Modifier.fillMaxSize()) {
          // 3. Dedicated solid opaque header bar (strictly above message list; zero overlap).
          Surface(
            color = surfaceColor,
            tonalElevation = 3.dp,
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 64.dp)
                .testTag("overlay_header"),
          ) {
            Column(modifier = Modifier.fillMaxWidth()) {
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Box(
                  modifier =
                    Modifier.minimumInteractiveComponentSize()
                      .size(48.dp)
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
                    size = 44.dp,
                  )
                  if (effectiveIsOnline) {
                    Box(
                      modifier =
                        Modifier.align(Alignment.BottomEnd)
                          .size(13.dp)
                          .clip(CircleShape)
                          .background(surfaceColor)
                          .padding(2.dp)
                          .testTag("overlay_peer_online_dot"),
                    ) {
                      Box(
                        modifier =
                          Modifier.fillMaxSize()
                            .clip(CircleShape)
                            .background(onlineDotColor),
                      )
                    }
                  }
                }
                Spacer(Modifier.width(10.dp))
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.Center,
                ) {
                  Text(
                    text = displayPeerName,
                    style =
                      MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold,
                      ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("overlay_header_name"),
                  )
                  val subtitleText =
                    when {
                      effectiveIsTyping -> stringResource(R.string.chat_typing)
                      effectiveIsOnline -> stringResource(R.string.chat_overlay_active_now)
                      effectiveLastSeenMs != null -> formatLastSeenText(effectiveLastSeenMs)
                      else -> null
                    }
                  if (subtitleText != null) {
                    val subtitleColor =
                      when {
                        effectiveIsTyping -> MaterialTheme.colorScheme.primary
                        effectiveIsOnline -> onlineDotColor
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                      }
                    Text(
                      text = subtitleText,
                      style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                      color = subtitleColor,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.testTag("overlay_header_subtitle"),
                    )
                  }
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                  imageVector = Icons.Rounded.Lock,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                  modifier = Modifier.size(14.dp).testTag("overlay_header_lock_icon"),
                )
                Spacer(Modifier.width(2.dp))
                IconButton(
                  onClick = onClose,
                  modifier = Modifier.size(48.dp).testTag("overlay_close_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.chat_overlay_close_desc),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
              HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
              )
            }
          }

          if (uiState.isIncomingRequest) {
            Card(
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
              shape = MaterialTheme.shapes.medium,
              modifier =
                Modifier.fillMaxWidth()
                  .padding(horizontal = 12.dp, vertical = 6.dp)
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
                  .padding(horizontal = 12.dp, vertical = 6.dp)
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
                  .padding(horizontal = 12.dp, vertical = 4.dp)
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

          // 4. Message list strictly bounded between header bottom and composer top.
          Box(
            modifier =
              Modifier.weight(1f)
                .fillMaxWidth()
                .clipToBounds()
                .testTag("overlay_message_area"),
          ) {
            if (displayItems.isEmpty()) {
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
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
              ) {
                items(displayItems, key = { it.key }) { item ->
                  when (item) {
                    is OverlayListItem.DateSeparator -> {
                      Box(
                        modifier =
                          Modifier.fillMaxWidth()
                            .padding(top = 12.dp, bottom = 6.dp)
                            .testTag("overlay_date_separator_${item.dayKey}"),
                        contentAlignment = Alignment.Center,
                      ) {
                        Surface(
                          shape = RoundedCornerShape(14.dp),
                          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        ) {
                          Text(
                            text = formatOverlayDateSeparator(item.timestampMs),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                          )
                        }
                      }
                    }
                    is OverlayListItem.MessageRow -> {
                      Box(modifier = Modifier.fillMaxWidth().padding(top = item.topSpacing)) {
                        MessageBubble(
                          message = item.message,
                          isMine = item.message.senderUid == uiState.selfUid,
                          selfUid = uiState.selfUid,
                          isIncomingRequest = uiState.isIncomingRequest,
                          onLongPressOverride = { selected ->
                            actionMenuMessage = selected
                          },
                          bubbleHorizontalPadding = 10.dp,
                          bubbleVerticalPadding = 6.dp,
                          groupedWithPrevious = item.groupedWithPrevious,
                          groupedWithNext = item.groupedWithNext,
                        )
                      }
                    }
                  }
                }
              }
            }
          }

          // 5. Elevated pill-shaped composer / request actions bar docked above IME & nav bar.
          if (uiState.isIncomingRequest) {
            Surface(
              color = surfaceColor,
              tonalElevation = 4.dp,
              modifier = Modifier.fillMaxWidth().testTag("overlay_composer_bar"),
            ) {
              Column(modifier = Modifier.fillMaxWidth().windowInsetsPadding(bottomInsets)) {
                HorizontalDivider(
                  thickness = 0.5.dp,
                  color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                )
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
            }
          } else {
            // Messenger-style pill composer bar (text-only: Activity-free Service overlay cannot launch PickVisualMedia directly).
            Surface(
              color = surfaceColor,
              tonalElevation = 4.dp,
              modifier = Modifier.fillMaxWidth().testTag("overlay_composer_bar"),
            ) {
              Column(modifier = Modifier.fillMaxWidth().windowInsetsPadding(bottomInsets)) {
                HorizontalDivider(
                  thickness = 0.5.dp,
                  color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                )
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.Bottom,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  TextField(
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
                      TextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f),
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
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
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("overlay_message_input"),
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

    if (panelOpen) {
      ChatOverlayConversationsPanel(
        conversations = conversations,
        activePeerUid = uiState.peerUid,
        onSelectConversation = { selected ->
          setPanelOpen(false)
          onSelectConversation(selected)
        },
        onDismiss = { setPanelOpen(false) },
        navigationInsets = navigationInsets,
        imeInsets = imeInsets,
      )
    }
  }
}
