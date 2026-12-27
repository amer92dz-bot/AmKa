package com.amka.ubayusuf.ui.chat

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.i18n.LocalResolvedLocaleState
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.messaging.LocalAttachmentStorage
import com.amka.ubayusuf.data.messaging.MessageActionPolicy
import com.amka.ubayusuf.data.messaging.SafetyNumberInfo
import com.amka.ubayusuf.ui.components.AmKaAvatar
import com.amka.ubayusuf.ui.theme.AmKaAlertDialog
import com.amka.ubayusuf.ui.theme.LocalAmKaDarkTheme
import com.amka.ubayusuf.ui.theme.OnlineIndicatorDark
import com.amka.ubayusuf.ui.theme.OnlineIndicatorLight
import com.amka.ubayusuf.ui.theme.ProvideAmKaWindowScope
import com.amka.ubayusuf.ui.theme.rememberAmKaWindowScope
import java.io.File
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class PendingAttachmentPreview(
  val fileName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val isImage: Boolean,
  val previewUri: String? = null,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
  selfUid: String,
  peerName: String,
  conversation: ConversationEntity?,
  messages: List<MessageEntity>,
  safetyNumberInfo: SafetyNumberInfo?,
  isBusy: Boolean,
  errorMessage: String?,
  onBack: () -> Unit,
  onSendMessage: (String) -> Unit,
  onSelectExpiryMs: (Long) -> Unit,
  onOpenSafetyDialog: () -> Unit,
  onAcceptOrVerifyIdentity: () -> Unit,
  onClearFeedback: () -> Unit,
  modifier: Modifier = Modifier,
  onDraftChanged: (String) -> Unit = {},
  pendingAttachment: PendingAttachmentPreview? = null,
  onPickAttachmentUri: (Uri, Boolean) -> Unit = { _, _ -> },
  onClearPendingAttachment: () -> Unit = {},
  onOpenDocument: (String, String?) -> Unit = { _, _ -> },
  peerUid: String = conversation?.peerUid.orEmpty(),
  peerFirstName: String? = null,
  peerPhotoUrl: String? = null,
  peerIsOnline: Boolean = false,
  peerLastSeenAtMs: Long? = null,
  isPeerTyping: Boolean = false,
  isSyncDegraded: Boolean = false,
  navigationInsets: WindowInsets = WindowInsets.navigationBars,
  imeInsets: WindowInsets = WindowInsets.ime,
  onAcceptRequest: () -> Unit = {},
  onDeclineRequest: () -> Unit = {},
  onBlockRequest: () -> Unit = {},
  onEditMessage: (String, String) -> Unit = { _, _ -> },
  onDeleteForMe: (String) -> Unit = {},
  onDeleteForBoth: (String) -> Unit = {},
  onOpenInFloatingWindow: (() -> Unit)? = null,
) {
  BackHandler(onBack = onBack)

  val isIncomingRequest = conversation?.requestStatus == ConversationEntity.REQUEST_INCOMING_PENDING
  val isOutgoingPending = conversation?.requestStatus == ConversationEntity.REQUEST_OUTGOING_PENDING
  val effectivePeerIsOnline = if (isIncomingRequest) false else peerIsOnline
  val effectivePeerLastSeenAtMs = if (isIncomingRequest) null else peerLastSeenAtMs
  val effectiveIsPeerTyping = if (isIncomingRequest) false else isPeerTyping

  var draft by rememberSaveable { mutableStateOf("") }
  var showOverflowMenu by remember { mutableStateOf(false) }
  var showAttachMenu by remember { mutableStateOf(false) }
  var showExpiryDialog by remember { mutableStateOf(false) }
  var showSafetyDialog by remember { mutableStateOf(false) }
  var showBlockConfirmDialog by remember { mutableStateOf(false) }
  var fullscreenImageMessage by remember { mutableStateOf<MessageEntity?>(null) }
  var editingMessage by remember { mutableStateOf<MessageEntity?>(null) }
  val listState = rememberLazyListState()
  val snackbarHostState = remember { SnackbarHostState() }
  val windowScope = rememberAmKaWindowScope()

  val hasActivityResultRegistry = LocalActivityResultRegistryOwner.current != null
  val photoPickerLauncher =
    if (hasActivityResultRegistry) {
      rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
          if (uri != null) {
            onPickAttachmentUri(uri, true)
          }
        },
      )
    } else {
      null
    }

  val documentPickerLauncher =
    if (hasActivityResultRegistry) {
      rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
          if (uri != null) {
            onPickAttachmentUri(uri, false)
          }
        },
      )
    } else {
      null
    }

  val density = LocalDensity.current
  val combinedBottomInsets = navigationInsets.union(imeInsets)
  val imeBottomPx = imeInsets.getBottom(density)
  val isImeOpen = imeBottomPx > 0

  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  LaunchedEffect(isImeOpen) {
    if (isImeOpen && messages.isNotEmpty()) {
      listState.animateScrollToItem(messages.lastIndex)
    }
  }

  LaunchedEffect(errorMessage) {
    val msg = errorMessage ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(msg)
    onClearFeedback()
  }

  val activeExpiryMs = conversation?.defaultExpiryMs ?: ConversationEntity.DEFAULT_EPHEMERAL_MS
  val activeExpiryLabel =
    when (activeExpiryMs) {
      5L * 60L * 1000L -> stringResource(R.string.chat_expiry_5m)
      24L * 60L * 60L * 1000L -> stringResource(R.string.chat_expiry_24h)
      ConversationEntity.MAX_SPARK_RELAY_MS -> stringResource(R.string.chat_expiry_29d)
      else -> stringResource(R.string.chat_expiry_7d)
    }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    // Handle only top & horizontal insets on Scaffold so bottom IME + nav bar are handled
    // once by the composer Spacer below (preventing double-IME padding that pushes the bar up).
    contentWindowInsets =
      WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
    snackbarHost = {
      Box(
        modifier =
          Modifier.windowInsetsPadding(
            combinedBottomInsets.only(WindowInsetsSides.Bottom)
          )
      ) {
        SnackbarHost(snackbarHostState)
      }
    },
    topBar = {
      Column(modifier = Modifier.fillMaxWidth().testTag("conversation_top_bar")) {
        TopAppBar(
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface,
              titleContentColor = MaterialTheme.colorScheme.onSurface,
            ),
          navigationIcon = {
            IconButton(
              onClick = onBack,
              modifier = Modifier.size(48.dp).testTag("conversation_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.chat_back),
              )
            }
          },
          title = {
            val isDark = LocalAmKaDarkTheme.current
            val onlineDotColor = if (isDark) OnlineIndicatorDark else OnlineIndicatorLight
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Box(modifier = Modifier.size(38.dp)) {
                AmKaAvatar(
                  uid = peerUid.ifBlank { peerName },
                  displayName = peerName,
                  firstName = peerFirstName,
                  photoUrl = peerPhotoUrl,
                  size = 38.dp,
                  modifier = Modifier.testTag("conversation_peer_avatar"),
                )
                if (effectivePeerIsOnline) {
                  Box(
                    modifier =
                      Modifier.align(Alignment.BottomEnd)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(1.5.dp)
                        .testTag("conversation_peer_online_dot")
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
              Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(
                    text = peerName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  if (activeExpiryMs > 0L) {
                    Icon(
                      imageVector = Icons.Rounded.Timer,
                      contentDescription = activeExpiryLabel,
                      tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                      modifier = Modifier.size(14.dp).testTag("conversation_header_timer_icon"),
                    )
                  }
                }
                val subtitleText =
                  when {
                    effectiveIsPeerTyping -> stringResource(R.string.chat_typing)
                    effectivePeerIsOnline -> stringResource(R.string.family_status_online)
                    effectivePeerLastSeenAtMs != null -> formatLastSeenText(effectivePeerLastSeenAtMs)
                    safetyNumberInfo?.verified == true -> stringResource(R.string.chat_verified_badge)
                    else -> stringResource(R.string.chat_e2ee_badge)
                  }
                val subtitleColor =
                  when {
                    effectiveIsPeerTyping -> MaterialTheme.colorScheme.primary
                    effectivePeerIsOnline -> onlineDotColor
                    effectivePeerLastSeenAtMs != null -> MaterialTheme.colorScheme.onSurfaceVariant
                    else -> MaterialTheme.colorScheme.primary
                  }
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector =
                      if (safetyNumberInfo?.verified == true) Icons.Rounded.VerifiedUser
                      else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(12.dp),
                  )
                  Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.labelSmall,
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("conversation_header_subtitle"),
                  )
                }
              }
            }
          },
          actions = {
            Box {
              IconButton(
                onClick = { showOverflowMenu = true },
                modifier = Modifier.size(48.dp).testTag("conversation_more_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.MoreVert,
                  contentDescription = stringResource(R.string.chat_more_options),
                )
              }
              DropdownMenu(
                expanded = showOverflowMenu,
                onDismissRequest = { showOverflowMenu = false },
                modifier = Modifier.testTag("conversation_overflow_menu"),
              ) {
                ProvideAmKaWindowScope(windowScope) {
                  DropdownMenuItem(
                    leadingIcon = {
                      Icon(
                        imageVector =
                          if (safetyNumberInfo?.verified == true) Icons.Rounded.VerifiedUser
                          else Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                      )
                    },
                    text = {
                      Text(
                        text = stringResource(R.string.chat_safety_number_menu),
                        style = MaterialTheme.typography.bodyMedium,
                      )
                    },
                    onClick = {
                      showOverflowMenu = false
                      onOpenSafetyDialog()
                      showSafetyDialog = true
                    },
                    modifier = Modifier.testTag("menu_safety_number"),
                  )
                  DropdownMenuItem(
                    leadingIcon = {
                      Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                      )
                    },
                    text = {
                      Column {
                        Text(
                          text = stringResource(R.string.chat_expiry_label),
                          style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                          text = activeExpiryLabel,
                          style = MaterialTheme.typography.labelSmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                      }
                    },
                    onClick = {
                      showOverflowMenu = false
                      showExpiryDialog = true
                    },
                    modifier = Modifier.testTag("menu_disappearing_messages"),
                  )
                  if (onOpenInFloatingWindow != null) {
                    DropdownMenuItem(
                      leadingIcon = {
                        Icon(
                          imageVector = Icons.Rounded.PictureInPictureAlt,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.primary,
                        )
                      },
                      text = {
                        Text(
                          text = stringResource(R.string.chat_open_in_floating_window),
                          style = MaterialTheme.typography.bodyMedium,
                        )
                      },
                      onClick = {
                        showOverflowMenu = false
                        onOpenInFloatingWindow()
                      },
                      modifier = Modifier.testTag("menu_open_floating_window"),
                    )
                  }
                }
              }
            }
          },
        )
        HorizontalDivider(
          thickness = 0.5.dp,
          color = MaterialTheme.colorScheme.outline.copy(alpha = 0.18f),
        )
      }
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .consumeWindowInsets(innerPadding),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (isSyncDegraded) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = MaterialTheme.shapes.medium,
          modifier =
            Modifier.widthIn(max = 600.dp)
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 6.dp)
              .testTag("conversation_sync_degraded_banner"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.WarningAmber,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = stringResource(R.string.chat_sync_retrying),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }
      }
      if (isIncomingRequest) {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
          shape = MaterialTheme.shapes.medium,
          modifier =
            Modifier.widthIn(max = 600.dp)
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 8.dp)
              .testTag("conversation_request_banner"),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = stringResource(R.string.chat_incoming_request_title),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Text(
              text = stringResource(R.string.chat_incoming_request_body, peerName),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }
      } else if (isOutgoingPending) {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
          shape = MaterialTheme.shapes.medium,
          modifier =
            Modifier.widthIn(max = 600.dp)
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 6.dp)
              .testTag("conversation_outgoing_pending_banner"),
        ) {
          Text(
            text = stringResource(R.string.chat_outgoing_pending_banner, peerName),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          )
        }
      }

      LazyColumn(
        state = listState,
        modifier =
          Modifier.weight(1f)
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .testTag("messages_list"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (messages.isEmpty()) {
          item(key = "empty_conversation_state") {
            Box(
              modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
              contentAlignment = Alignment.Center,
            ) {
              Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.widthIn(max = 360.dp).testTag("conversation_empty_card"),
              ) {
                Column(
                  modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Shield,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.onPrimaryContainer,
                      modifier = Modifier.size(22.dp),
                    )
                  }
                  Text(
                    text = stringResource(R.string.chats_no_messages_yet),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                  )
                  Text(
                    text = stringResource(R.string.chat_empty_subtitle, peerName),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                  )
                }
              }
            }
          }
        } else {
            items(messages, key = { it.messageId }) { msg ->
            val isMine = msg.senderUid == selfUid
            MessageBubble(
              message = msg,
              isMine = isMine,
              selfUid = selfUid,
              isIncomingRequest = isIncomingRequest,
              onPreviewImage = { fullscreenImageMessage = msg },
              onOpenDocument = onOpenDocument,
              onEditRequest = { editingMessage = msg },
              onDeleteForMe = { onDeleteForMe(msg.messageId) },
              onDeleteForBoth = { onDeleteForBoth(msg.messageId) },
            )
          }
        }
      }

      // Composer or incoming Message Request decision bar anchored strictly at bottom.
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f),
          )
          if (isIncomingRequest) {
            Column(
              modifier =
                Modifier.widthIn(max = 600.dp)
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 12.dp)
                  .testTag("conversation_request_action_bar"),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = stringResource(R.string.chat_incoming_request_prompt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedButton(
                  enabled = !isBusy,
                  onClick = { showBlockConfirmDialog = true },
                  colors =
                    ButtonDefaults.outlinedButtonColors(
                      contentColor = MaterialTheme.colorScheme.error,
                    ),
                  modifier =
                    Modifier.weight(1f)
                      .heightIn(min = 48.dp)
                      .testTag("request_block_button"),
                ) {
                  Text(
                    text = stringResource(R.string.chat_request_block),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                OutlinedButton(
                  enabled = !isBusy,
                  onClick = onDeclineRequest,
                  modifier =
                    Modifier.weight(1f)
                      .heightIn(min = 48.dp)
                      .testTag("request_decline_button"),
                ) {
                  Text(
                    text = stringResource(R.string.chat_request_decline),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Button(
                  enabled = !isBusy,
                  onClick = onAcceptRequest,
                  modifier =
                    Modifier.weight(1f)
                      .heightIn(min = 48.dp)
                      .testTag("request_accept_button"),
                ) {
                  Text(
                    text = stringResource(R.string.chat_request_accept),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          } else {
            AnimatedVisibility(visible = pendingAttachment != null) {
              pendingAttachment?.let { attachment ->
                ComposerAttachmentPreviewCard(
                  attachment = attachment,
                  onClear = onClearPendingAttachment,
                )
              }
            }
            Row(
              modifier =
                Modifier.widthIn(max = 600.dp)
                  .fillMaxWidth()
                  .testTag("conversation_composer_bar")
                  .padding(horizontal = 10.dp, vertical = 10.dp),
              verticalAlignment = Alignment.Bottom,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box {
                IconButton(
                  enabled = !isBusy,
                  onClick = { showAttachMenu = true },
                  modifier = Modifier.size(48.dp).testTag("attach_file_button"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.AttachFile,
                    contentDescription = stringResource(R.string.chat_attach),
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
                DropdownMenu(
                  expanded = showAttachMenu,
                  onDismissRequest = { showAttachMenu = false },
                  modifier = Modifier.testTag("attachment_picker_menu"),
                ) {
                  ProvideAmKaWindowScope(windowScope) {
                    DropdownMenuItem(
                      leadingIcon = {
                        Icon(
                          imageVector = Icons.Rounded.Image,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.primary,
                        )
                      },
                      text = {
                        Text(
                          text = stringResource(R.string.chat_attach_image),
                          style = MaterialTheme.typography.bodyMedium,
                        )
                      },
                      onClick = {
                        showAttachMenu = false
                        photoPickerLauncher?.launch(
                          PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                      },
                      modifier = Modifier.testTag("attach_option_image"),
                    )
                    DropdownMenuItem(
                      leadingIcon = {
                        Icon(
                          imageVector = Icons.Rounded.Description,
                          contentDescription = null,
                          tint = MaterialTheme.colorScheme.primary,
                        )
                      },
                      text = {
                        Text(
                          text = stringResource(R.string.chat_attach_document),
                          style = MaterialTheme.typography.bodyMedium,
                        )
                      },
                      onClick = {
                        showAttachMenu = false
                        documentPickerLauncher?.launch(arrayOf("*/*"))
                      },
                      modifier = Modifier.testTag("attach_option_document"),
                    )
                  }
                }
              }

              TextField(
                value = draft,
                onValueChange = {
                  draft = it
                  onDraftChanged(it)
                },
                placeholder = {
                  Text(
                    text = stringResource(R.string.chat_input_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                },
                textStyle = MaterialTheme.typography.bodyLarge,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                maxLines = 4,
                shape = RoundedCornerShape(24.dp),
                colors =
                  TextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                  ),
                modifier =
                  Modifier.weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("message_input_field"),
              )
              FilledIconButton(
                enabled = (draft.isNotBlank() || pendingAttachment != null) && !isBusy,
                onClick = {
                  val payload = draft.trim()
                  if (payload.isNotEmpty() || pendingAttachment != null) {
                    draft = ""
                    onSendMessage(payload)
                  }
                },
                shape = CircleShape,
                colors =
                  IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                  ),
                modifier = Modifier.size(48.dp).testTag("send_message_button"),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Send,
                  contentDescription = stringResource(R.string.chat_send),
                )
              }
            }
          }
          Spacer(
            modifier = Modifier.windowInsetsBottomHeight(combinedBottomInsets)
          )
        }
      }
    }
  }

  if (showBlockConfirmDialog) {
    AmKaAlertDialog(
      onDismissRequest = { showBlockConfirmDialog = false },
      title = {
        Text(stringResource(R.string.chat_request_block_confirm_title, peerName))
      },
      text = {
        Text(
          text = stringResource(R.string.chat_request_block_confirm_body, peerName),
          modifier = Modifier.testTag("request_block_confirm_dialog"),
        )
      },
      confirmButton = {
        Button(
          onClick = {
            showBlockConfirmDialog = false
            onBlockRequest()
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
          modifier = Modifier.heightIn(min = 48.dp).testTag("request_block_confirm_button"),
        ) {
          Text(stringResource(R.string.chat_request_block_confirm_action))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showBlockConfirmDialog = false },
          modifier = Modifier.heightIn(min = 48.dp).testTag("request_block_cancel_button"),
        ) {
          Text(stringResource(R.string.common_cancel))
        }
      },
    )
  }

  editingMessage?.let { msgToEdit ->
    EditMessageDialog(
      initialText = msgToEdit.bodyText,
      onDismiss = { editingMessage = null },
      onSave = { updatedText ->
        editingMessage = null
        onEditMessage(msgToEdit.messageId, updatedText)
      },
    )
  }

  if (showExpiryDialog) {
    val options =
      listOf(
        Triple(5L * 60L * 1000L, R.string.chat_expiry_5m, "expiry_option_5m"),
        Triple(24L * 60L * 60L * 1000L, R.string.chat_expiry_24h, "expiry_option_24h"),
        Triple(ConversationEntity.DEFAULT_EPHEMERAL_MS, R.string.chat_expiry_7d, "expiry_option_7d"),
        Triple(ConversationEntity.MAX_SPARK_RELAY_MS, R.string.chat_expiry_29d, "expiry_option_29d"),
      )
    AmKaAlertDialog(
      onDismissRequest = { showExpiryDialog = false },
      title = {
        Text(stringResource(R.string.chat_expiry_label))
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          options.forEach { (ms, labelRes, tag) ->
            val selected = activeExpiryMs == ms
            Surface(
              color =
                if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                else Color.Transparent,
              shape = MaterialTheme.shapes.small,
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .clip(MaterialTheme.shapes.small)
                  .clickable {
                    showExpiryDialog = false
                    onSelectExpiryMs(ms)
                  }
                  .testTag(tag),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text(
                  text = stringResource(labelRes),
                  style =
                    if (selected) MaterialTheme.typography.labelLarge
                    else MaterialTheme.typography.bodyMedium,
                  color =
                    if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface,
                )
                if (selected) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }
        }
      },
      confirmButton = {},
      dismissButton = {
        TextButton(
          onClick = { showExpiryDialog = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.common_close))
        }
      },
    )
  }

  if (showSafetyDialog) {
    AmKaAlertDialog(
      onDismissRequest = { showSafetyDialog = false },
      title = {
        Text(stringResource(R.string.chat_safety_number_title))
      },
      text = {
        Column(
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.testTag("safety_number_dialog"),
        ) {
          Text(
            text = stringResource(R.string.chat_safety_number_body, peerName),
            style = MaterialTheme.typography.bodyMedium,
          )
          if (safetyNumberInfo == null) {
            Text(
              text = stringResource(R.string.chat_safety_number_pending),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          } else {
            val grouped =
              remember(safetyNumberInfo.formattedNumber) {
                safetyNumberInfo.formattedNumber.chunked(5).chunked(4).joinToString("\n") {
                  it.joinToString("  ")
                }
              }
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = grouped,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(14.dp),
              )
            }
          }
        }
      },
      confirmButton = {
        if (safetyNumberInfo != null && !safetyNumberInfo.verified) {
          Button(
            onClick = {
              onAcceptOrVerifyIdentity()
              showSafetyDialog = false
            },
            modifier = Modifier.heightIn(min = 48.dp).testTag("verify_safety_number_button"),
          ) {
            Text(stringResource(R.string.chat_verify_identity))
          }
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showSafetyDialog = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.common_close))
        }
      },
    )
  }

  fullscreenImageMessage?.let { imageMsg ->
    val imageFile = imageMsg.localMediaPath?.let(::File)?.takeIf { it.exists() }
    Dialog(
      onDismissRequest = { fullscreenImageMessage = null },
      properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
      Surface(
        color = Color.Black.copy(alpha = 0.94f),
        modifier = Modifier.fillMaxSize().testTag("fullscreen_image_dialog"),
      ) {
        Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
          if (imageFile != null) {
            AsyncImage(
              model = imageFile,
              contentDescription = stringResource(R.string.chat_attachment_image_preview),
              contentScale = ContentScale.Fit,
              modifier = Modifier.fillMaxSize().align(Alignment.Center),
            )
          }
          IconButton(
            onClick = { fullscreenImageMessage = null },
            modifier =
              Modifier.align(Alignment.TopEnd)
                .padding(top = 12.dp)
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f))
                .testTag("fullscreen_image_close"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.common_close),
              tint = Color.White,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ComposerAttachmentPreviewCard(
  attachment: PendingAttachmentPreview,
  onClear: () -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    shape = MaterialTheme.shapes.medium,
    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    modifier =
      Modifier.widthIn(max = 600.dp)
        .fillMaxWidth()
        .padding(start = 12.dp, end = 12.dp, top = 8.dp)
        .testTag("attachment_preview_card"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      val uriModel = remember(attachment.previewUri) { attachment.previewUri?.let(Uri::parse) }
      if (attachment.isImage && uriModel != null) {
        AsyncImage(
          model = uriModel,
          contentDescription = stringResource(R.string.chat_attachment_image_preview),
          contentScale = ContentScale.Crop,
          modifier =
            Modifier.size(48.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(MaterialTheme.colorScheme.primaryContainer)
              .testTag("attachment_preview_thumbnail"),
        )
      } else {
        Box(
          modifier =
            Modifier.size(48.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = if (attachment.isImage) Icons.Rounded.Image else Icons.Rounded.Description,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        Text(
          text = attachment.fileName,
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("attachment_preview_filename"),
        )
        Text(
          text = LocalAttachmentStorage.formatFileSize(attachment.sizeBytes),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("attachment_preview_size"),
        )
      }

      IconButton(
        onClick = onClear,
        modifier = Modifier.size(48.dp).testTag("attachment_preview_remove"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = stringResource(R.string.chat_attach_remove),
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MessageBubble(
  message: MessageEntity,
  isMine: Boolean,
  onPreviewImage: () -> Unit = {},
  onOpenDocument: (String, String?) -> Unit = { _, _ -> },
  selfUid: String = if (isMine) message.senderUid else "",
  isIncomingRequest: Boolean = false,
  onEditRequest: (() -> Unit)? = null,
  onDeleteForMe: (() -> Unit)? = null,
  onDeleteForBoth: (() -> Unit)? = null,
  onLongPressOverride: ((MessageEntity) -> Unit)? = null,
  bubbleHorizontalPadding: Dp = 12.dp,
  bubbleVerticalPadding: Dp = 10.dp,
  groupedWithPrevious: Boolean = false,
  groupedWithNext: Boolean = false,
) {
  val locale = LocalResolvedLocaleState.current?.locale ?: Locale.getDefault()
  val timeText =
    remember(message.sentAtMs, locale) {
      DateFormat.getTimeInstance(DateFormat.SHORT, locale).format(Date(message.sentAtMs))
    }

  val isDeleted = message.isDeleted != 0
  val capabilities =
    remember(message, selfUid, isIncomingRequest) {
      MessageActionPolicy.evaluate(
        message = message,
        selfUid = selfUid,
        isIncomingRequest = isIncomingRequest,
      )
    }
  val hasMenuCallbacks =
    (capabilities.canEdit && onEditRequest != null) ||
      (capabilities.canDeleteForMe && onDeleteForMe != null) ||
      (capabilities.canDeleteForBoth && onDeleteForBoth != null)
  var showActionMenu by remember { mutableStateOf(false) }

  val containerColor =
    when {
      isDeleted -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
      isMine -> MaterialTheme.colorScheme.primaryContainer
      else -> MaterialTheme.colorScheme.surface
    }
  val contentColor =
    when {
      isDeleted -> MaterialTheme.colorScheme.onSurfaceVariant
      isMine -> MaterialTheme.colorScheme.onPrimaryContainer
      else -> MaterialTheme.colorScheme.onSurface
    }
  val bubbleBorder =
    if (isMine && !isDeleted) null
    else BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
  val bubbleShape =
    RoundedCornerShape(
      topStart = if (!isMine && groupedWithPrevious) 8.dp else 20.dp,
      topEnd = if (isMine && groupedWithPrevious) 8.dp else 20.dp,
      bottomEnd = if (isMine) (if (groupedWithNext) 8.dp else 6.dp) else 20.dp,
      bottomStart = if (isMine) 20.dp else (if (groupedWithNext) 8.dp else 6.dp),
    )

  val hasAttachment = !isDeleted && !message.mediaType.isNullOrBlank()
  val isImage = message.mediaType?.startsWith("image/", ignoreCase = true) == true
  val mediaFile = remember(message.localMediaPath) { message.localMediaPath?.let(::File) }
  val canLongPress =
    !isDeleted &&
      capabilities.hasAnyAction &&
      (onLongPressOverride != null || hasMenuCallbacks)

  Box(
    modifier = Modifier.fillMaxWidth().testTag("message_bubble_${message.messageId}"),
    contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart,
  ) {
    Box {
      Surface(
        color = containerColor,
        contentColor = contentColor,
        tonalElevation = if (isMine || isDeleted) 0.dp else 2.dp,
        shadowElevation = if (isDeleted) 0.dp else 1.dp,
        border = bubbleBorder,
        shape = bubbleShape,
        modifier =
          Modifier.widthIn(min = 96.dp, max = 310.dp)
            .clip(bubbleShape)
            .then(
              if (canLongPress) {
                Modifier.combinedClickable(
                  onClick = {},
                  onLongClick = {
                    if (onLongPressOverride != null) {
                      onLongPressOverride(message)
                    } else {
                      showActionMenu = true
                    }
                  },
                )
              } else {
                Modifier
              }
            ),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = bubbleHorizontalPadding, vertical = bubbleVerticalPadding),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (isDeleted) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.testTag("message_deleted_${message.messageId}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Block,
                contentDescription = null,
                tint = contentColor.copy(alpha = 0.72f),
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = stringResource(R.string.chat_message_deleted),
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = contentColor.copy(alpha = 0.85f),
              )
            }
          } else {
            if (hasAttachment && isImage) {
              if (mediaFile != null && mediaFile.exists()) {
                AsyncImage(
                  model = mediaFile,
                  contentDescription = stringResource(R.string.chat_attachment_photo_label),
                  contentScale = ContentScale.Crop,
                  modifier =
                    Modifier.fillMaxWidth()
                      .heightIn(min = 120.dp, max = 240.dp)
                      .clip(RoundedCornerShape(14.dp))
                      .combinedClickable(
                        onClick = onPreviewImage,
                        onLongClick =
                          if (canLongPress) {
                            {
                              if (onLongPressOverride != null) onLongPressOverride(message)
                              else showActionMenu = true
                            }
                          } else {
                            null
                          },
                      )
                      .testTag("message_image_${message.messageId}"),
                )
              } else {
                Surface(
                  color = contentColor.copy(alpha = 0.08f),
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(imageVector = Icons.Rounded.Image, contentDescription = null)
                    Text(
                      text = stringResource(R.string.chat_attachment_photo_label),
                      style = MaterialTheme.typography.bodyMedium,
                    )
                  }
                }
              }
            } else if (hasAttachment) {
              val fileName = mediaFile?.name ?: stringResource(R.string.chat_attach_document)
              val fileSize =
                mediaFile?.takeIf { it.exists() }?.length()?.let(LocalAttachmentStorage::formatFileSize)
              Surface(
                color = contentColor.copy(alpha = 0.08f),
                shape = RoundedCornerShape(12.dp),
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .combinedClickable(
                      enabled = !message.localMediaPath.isNullOrBlank(),
                      onClick = {
                        message.localMediaPath?.let { path -> onOpenDocument(path, message.mediaType) }
                      },
                      onLongClick =
                        if (canLongPress) {
                          {
                            if (onLongPressOverride != null) onLongPressOverride(message)
                            else showActionMenu = true
                          }
                        } else {
                          null
                        },
                    )
                    .testTag("message_document_${message.messageId}"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  Box(
                    modifier =
                      Modifier.size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Description,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                      text = fileName,
                      style = MaterialTheme.typography.titleSmall,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text =
                        listOfNotNull(fileSize, stringResource(R.string.chat_attachment_open_hint))
                          .joinToString(" • "),
                      style = MaterialTheme.typography.labelSmall,
                      color = contentColor.copy(alpha = 0.72f),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = stringResource(R.string.chat_attachment_open_hint),
                    tint = contentColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }

            if (message.bodyText.isNotBlank()) {
              Text(
                text = message.bodyText,
                style = MaterialTheme.typography.bodyLarge,
              )
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.align(Alignment.End),
          ) {
            if (!isDeleted && message.editedAtMs != null) {
              Text(
                text = stringResource(R.string.chat_message_edited),
                style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic),
                color = contentColor.copy(alpha = 0.68f),
                modifier = Modifier.testTag("message_edited_${message.messageId}"),
              )
              Spacer(Modifier.width(4.dp))
            }
            Text(
              text = timeText,
              style = MaterialTheme.typography.labelSmall,
              color = contentColor.copy(alpha = 0.72f),
            )
            if (isMine && !isDeleted) {
              Spacer(Modifier.width(4.dp))
              val statusIcon =
                when (message.deliveryStatus) {
                  MessageEntity.STATUS_SENDING -> Icons.Rounded.Schedule
                  MessageEntity.STATUS_DELIVERED,
                  MessageEntity.STATUS_READ -> Icons.Rounded.DoneAll
                  MessageEntity.STATUS_FAILED -> Icons.Rounded.ErrorOutline
                  else -> Icons.Rounded.Done
                }
              val statusTint =
                when (message.deliveryStatus) {
                  MessageEntity.STATUS_READ -> MaterialTheme.colorScheme.primary
                  MessageEntity.STATUS_FAILED -> MaterialTheme.colorScheme.error
                  else -> contentColor.copy(alpha = 0.72f)
                }
              Icon(
                imageVector = statusIcon,
                contentDescription = message.deliveryStatus,
                tint = statusTint,
                modifier = Modifier.size(15.dp),
              )
            }
          }
        }
      }

      if (onLongPressOverride == null) {
        DropdownMenu(
          expanded = showActionMenu && canLongPress,
          onDismissRequest = { showActionMenu = false },
          modifier = Modifier.testTag("message_action_menu_${message.messageId}"),
        ) {
          if (capabilities.canEdit && onEditRequest != null) {
            DropdownMenuItem(
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.Edit,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
              },
              text = { Text(stringResource(R.string.chat_action_edit)) },
              onClick = {
                showActionMenu = false
                onEditRequest()
              },
              modifier = Modifier.testTag("action_edit_${message.messageId}"),
            )
          }
          if (capabilities.canDeleteForMe && onDeleteForMe != null) {
            DropdownMenuItem(
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.Delete,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              },
              text = { Text(stringResource(R.string.chat_action_delete_for_me)) },
              onClick = {
                showActionMenu = false
                onDeleteForMe()
              },
              modifier = Modifier.testTag("action_delete_for_me_${message.messageId}"),
            )
          }
          if (capabilities.canDeleteForBoth && onDeleteForBoth != null) {
            DropdownMenuItem(
              leadingIcon = {
                Icon(
                  imageVector = Icons.Rounded.DeleteForever,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error,
                )
              },
              text = {
                Text(
                  text = stringResource(R.string.chat_action_delete_for_both),
                  color = MaterialTheme.colorScheme.error,
                )
              },
              onClick = {
                showActionMenu = false
                onDeleteForBoth()
              },
              modifier = Modifier.testTag("action_delete_for_both_${message.messageId}"),
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun EditMessageDialog(
  initialText: String,
  onDismiss: () -> Unit,
  onSave: (String) -> Unit,
) {
  var text by remember(initialText) { mutableStateOf(initialText) }
  AmKaAlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.chat_edit_dialog_title)) },
    text = {
      Column(modifier = Modifier.width(268.dp)) {
        OutlinedTextField(
          value = text,
          onValueChange = { text = it },
          maxLines = 5,
          modifier = Modifier.fillMaxWidth().testTag("edit_message_input"),
        )
      }
    },
    confirmButton = {
      TextButton(
        onClick = {
          val trimmed = text.trim()
          if (trimmed.isNotEmpty()) {
            onSave(trimmed)
          }
        },
        enabled = text.isNotBlank(),
        modifier = Modifier.heightIn(min = 48.dp).testTag("edit_message_save_button"),
      ) {
        Text(stringResource(R.string.chat_edit_dialog_save))
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp).testTag("edit_message_cancel_button"),
      ) {
        Text(stringResource(R.string.common_cancel))
      }
    },
  )
}

@Composable
internal fun formatLastSeenText(lastSeenAtMs: Long): String {
  val nowMs = System.currentTimeMillis()
  if (nowMs - lastSeenAtMs < 60_000L) {
    return stringResource(R.string.chat_last_seen_just_now)
  }
  val targetCal = Calendar.getInstance().apply { timeInMillis = lastSeenAtMs }
  val todayCal = Calendar.getInstance().apply { timeInMillis = nowMs }
  val yesterdayCal =
    Calendar.getInstance().apply {
      timeInMillis = nowMs
      add(Calendar.DAY_OF_YEAR, -1)
    }
  val locale = LocalResolvedLocaleState.current?.locale ?: Locale.getDefault()
  val timeText =
    remember(lastSeenAtMs, locale) {
      DateFormat.getTimeInstance(DateFormat.SHORT, locale).format(Date(lastSeenAtMs))
    }
  return when {
    targetCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
      targetCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR) ->
      stringResource(R.string.chat_last_seen_at, timeText)
    targetCal.get(Calendar.YEAR) == yesterdayCal.get(Calendar.YEAR) &&
      targetCal.get(Calendar.DAY_OF_YEAR) == yesterdayCal.get(Calendar.DAY_OF_YEAR) ->
      stringResource(R.string.chat_last_seen_yesterday, timeText)
    else -> {
      val dateText =
        remember(lastSeenAtMs, locale) {
          DateFormat.getDateInstance(DateFormat.MEDIUM, locale).format(Date(lastSeenAtMs))
        }
      stringResource(R.string.chat_last_seen_at, dateText)
    }
  }
}
