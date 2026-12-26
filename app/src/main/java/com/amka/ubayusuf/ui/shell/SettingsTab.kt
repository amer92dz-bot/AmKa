package com.amka.ubayusuf.ui.shell

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.amka.ubayusuf.BuildConfig
import com.amka.ubayusuf.R
import com.amka.ubayusuf.chatheads.OverlayPermissionHelper
import com.amka.ubayusuf.core.diagnostics.DiagnosticLog
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.auth.UsernamePolicy
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.data.update.AppUpdateInstallState
import com.amka.ubayusuf.notifications.InboundNotificationHelper
import com.amka.ubayusuf.ui.components.AmKaAvatar
import com.amka.ubayusuf.ui.theme.AmKaAlertDialog
import com.amka.ubayusuf.ui.update.appUpdateErrorMessage

@Composable
fun SettingsTab(
  profile: UserProfileDoc,
  isAdmin: Boolean,
  activeDeviceId: String,
  keyVersion: Long,
  themeMode: ThemeMode,
  language: AppLanguage,
  isBusy: Boolean,
  onSelectTheme: (ThemeMode) -> Unit,
  onSelectLanguage: (AppLanguage) -> Unit,
  onUpdatePrivacy: (hideOnline: Boolean, hideLastSeen: Boolean) -> Unit,
  onSignOut: () -> Unit,
  onDeleteAccount: () -> Unit,
  modifier: Modifier = Modifier,
  onUpdateUsername: (newUsername: String, successMessage: String) -> Unit = { _, _ -> },
  updateInstallState: AppUpdateInstallState = AppUpdateInstallState.Idle,
  onCheckForUpdates: () -> Unit = {},
  onOpenAvailableUpdate: () -> Unit = {},
  backupState: BackupOperationState = BackupOperationState.Idle,
  onStartDriveBackup: (password: CharArray, includeMedia: Boolean) -> Unit = { _, _ -> },
  onStartFileExport: (password: CharArray, includeMedia: Boolean) -> Unit = { _, _ -> },
  onStartDriveRestore: (password: CharArray) -> Unit = {},
  onStartFileImport: (password: CharArray) -> Unit = {},
  onConfirmRestore: () -> Unit = {},
  onCancelRestore: () -> Unit = {},
  onDismissBackupStatus: () -> Unit = {},
  onRequestNotificationPermission: (() -> Unit)? = null,
  chatHeadsEnabled: Boolean = false,
  chatHeadsShowName: Boolean = false,
  onSetChatHeadsEnabled: (Boolean) -> Unit = {},
  onSetChatHeadsShowName: (Boolean) -> Unit = {},
  chatHeadStartResult: com.amka.ubayusuf.chatheads.ChatHeadStartResult? = null,
  keepConnectedEnabled: Boolean = true,
  onSetKeepConnectedEnabled: (Boolean) -> Unit = {},
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  var showDeleteDialog by remember { mutableStateOf(false) }
  var showUsernameDialog by remember { mutableStateOf(false) }
  var showDiagnosticDialog by remember { mutableStateOf(false) }
  var diagnosticStatusRes by remember { mutableStateOf<Int?>(null) }
  val diagnosticEntries by DiagnosticLog.entries.collectAsState()
  var draftUsername by remember(profile.username) { mutableStateOf(profile.username.orEmpty()) }
  var usernameError by remember { mutableStateOf<String?>(null) }
  var notificationsEnabled by remember {
    mutableStateOf(InboundNotificationHelper.canPostNotifications(context))
  }
  var canDrawOverlays by remember {
    mutableStateOf(OverlayPermissionHelper.canDrawOverlays(context))
  }
  var testNotificationStatusRes by remember { mutableStateOf<Int?>(null) }

  DisposableEffect(lifecycleOwner, context) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        notificationsEnabled = InboundNotificationHelper.canPostNotifications(context)
        canDrawOverlays = OverlayPermissionHelper.canDrawOverlays(context)
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier =
        Modifier.widthIn(max = 600.dp)
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        text = stringResource(R.string.settings_title),
        style = MaterialTheme.typography.headlineSmall,
      )

      // Appearance & Language
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.settings_appearance),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = stringResource(R.string.settings_theme),
            style = MaterialTheme.typography.labelLarge,
          )
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val modes = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)
            val labels =
              listOf(
                R.string.settings_theme_system,
                R.string.settings_theme_light,
                R.string.settings_theme_dark,
              )
            modes.forEachIndexed { index, mode ->
              SegmentedButton(
                selected = themeMode == mode,
                onClick = { onSelectTheme(mode) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                modifier = Modifier.heightIn(min = 48.dp).testTag("settings_theme_${mode.name.lowercase()}"),
              ) {
                Text(stringResource(labels[index]), maxLines = 1)
              }
            }
          }

          Text(
            text = stringResource(R.string.settings_language),
            style = MaterialTheme.typography.labelLarge,
          )
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val langs = listOf(AppLanguage.SYSTEM, AppLanguage.ENGLISH, AppLanguage.ARABIC)
            val langLabels =
              listOf(
                R.string.settings_lang_system,
                R.string.settings_lang_english,
                R.string.settings_lang_arabic,
              )
            langs.forEachIndexed { index, lang ->
              SegmentedButton(
                selected = language == lang,
                onClick = { onSelectLanguage(lang) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = langs.size),
                modifier = Modifier.heightIn(min = 48.dp).testTag("settings_lang_${lang.name.lowercase()}"),
              ) {
                Text(stringResource(langLabels[index]), maxLines = 1)
              }
            }
          }
        }
      }

      // Username Identity Card
      val hasUsername = !profile.username.isNullOrBlank()
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("settings_username_card"),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.AlternateEmail,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = stringResource(R.string.settings_username_section),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Text(
            text =
              if (hasUsername) "@${profile.username}"
              else stringResource(R.string.settings_username_unset),
            style = if (hasUsername) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
            color =
              if (hasUsername) MaterialTheme.colorScheme.onSurface
              else MaterialTheme.colorScheme.error,
          )
          OutlinedButton(
            enabled = !isBusy,
            onClick = {
              draftUsername = profile.username.orEmpty()
              usernameError = null
              showUsernameDialog = true
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_username_change_button"),
          ) {
            Text(
              if (hasUsername) stringResource(R.string.settings_username_change)
              else stringResource(R.string.settings_username_set)
            )
          }
        }
      }

      // Privacy Controls
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.settings_privacy),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.settings_hide_online),
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = stringResource(R.string.settings_hide_online_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = profile.hideOnlineStatus,
              enabled = !isBusy,
              onCheckedChange = { checked -> onUpdatePrivacy(checked, profile.hideLastSeen) },
              modifier = Modifier.testTag("settings_hide_online_switch"),
            )
          }

          HorizontalDivider()

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.settings_hide_last_seen),
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = stringResource(R.string.settings_hide_last_seen_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = profile.hideLastSeen,
              enabled = !isBusy,
              onCheckedChange = { checked -> onUpdatePrivacy(profile.hideOnlineStatus, checked) },
              modifier = Modifier.testTag("settings_hide_last_seen_switch"),
            )
          }
        }
      }

      // Notifications Activation Card
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("settings_notifications_card"),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = stringResource(R.string.settings_notifications_section),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Text(
            text =
              if (notificationsEnabled) stringResource(R.string.settings_notifications_status_on)
              else stringResource(R.string.settings_notifications_status_off),
            style = MaterialTheme.typography.titleSmall,
            color =
              if (notificationsEnabled) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.error,
            modifier = Modifier.testTag("settings_notifications_status_text"),
          )
          Text(
            text = stringResource(R.string.settings_notifications_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (!notificationsEnabled) {
            Button(
              onClick = {
                if (onRequestNotificationPermission != null) {
                  onRequestNotificationPermission()
                } else {
                  val intent =
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                      putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    }
                  runCatching { context.startActivity(intent) }
                }
              },
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("settings_notifications_enable_button"),
            ) {
              Text(stringResource(R.string.settings_notifications_enable_btn))
            }
          }
          OutlinedButton(
            onClick = {
              val posted =
                InboundNotificationHelper.postTestNotification(
                  context = context,
                  includeShowBubbleAction = chatHeadsEnabled && OverlayPermissionHelper.canDrawOverlays(context),
                )
              testNotificationStatusRes =
                if (posted) R.string.settings_notifications_test_sent
                else R.string.settings_notifications_test_failed
            },
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("settings_notifications_test_button"),
          ) {
            Text(stringResource(R.string.settings_notifications_test_btn))
          }
          testNotificationStatusRes?.let { statusRes ->
            Text(
              text = stringResource(statusRes),
              style = MaterialTheme.typography.bodySmall,
              color =
                if (statusRes == R.string.settings_notifications_test_sent) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.error
                },
              modifier = Modifier.testTag("settings_notifications_test_status"),
            )
          }
          HorizontalDivider()
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.settings_keep_connected_toggle),
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = stringResource(R.string.settings_keep_connected_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = keepConnectedEnabled,
              enabled = !isBusy,
              onCheckedChange = onSetKeepConnectedEnabled,
              modifier = Modifier.testTag("settings_keep_connected_toggle"),
            )
          }
        }
      }

      // Floating Chat Heads (Bubbles) Card
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("settings_chat_heads_card"),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ChatBubbleOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = stringResource(R.string.settings_chat_heads_section),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.settings_chat_heads_toggle),
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = stringResource(R.string.settings_chat_heads_toggle_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = chatHeadsEnabled,
              enabled = !isBusy,
              onCheckedChange = { checked ->
                onSetChatHeadsEnabled(checked)
                if (checked && !OverlayPermissionHelper.canDrawOverlays(context)) {
                  runCatching {
                    context.startActivity(OverlayPermissionHelper.buildOverlayPermissionIntent(context))
                  }
                }
              },
              modifier = Modifier.testTag("settings_chat_heads_toggle"),
            )
          }

          HorizontalDivider()

          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.settings_chat_heads_show_name),
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = stringResource(R.string.settings_chat_heads_show_name_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = chatHeadsShowName,
              enabled = !isBusy && chatHeadsEnabled,
              onCheckedChange = onSetChatHeadsShowName,
              modifier = Modifier.testTag("settings_chat_heads_show_name_toggle"),
            )
          }

          Text(
            text =
              if (canDrawOverlays) stringResource(R.string.settings_chat_heads_perm_allowed)
              else stringResource(R.string.settings_chat_heads_perm_denied),
            style = MaterialTheme.typography.bodySmall,
            color =
              if (canDrawOverlays) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.error,
            modifier = Modifier.testTag("settings_chat_heads_permission_status"),
          )

          if (!canDrawOverlays) {
            OutlinedButton(
              onClick = {
                runCatching {
                  context.startActivity(OverlayPermissionHelper.buildOverlayPermissionIntent(context))
                }
              },
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 48.dp)
                  .testTag("settings_chat_heads_grant_button"),
            ) {
              Text(stringResource(R.string.settings_chat_heads_grant_btn))
            }
          }

          if (chatHeadStartResult is com.amka.ubayusuf.chatheads.ChatHeadStartResult.ForegroundServiceBlocked) {
            Text(
              text = stringResource(R.string.settings_chat_heads_fgs_blocked),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.testTag("settings_chat_heads_fgs_blocked_note"),
            )
          }

          Text(
            text = stringResource(R.string.settings_chat_heads_privacy_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Security & Local Vault Info
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Lock,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = stringResource(R.string.settings_security_vault),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Text(
            text = "${stringResource(R.string.settings_device_id)}: ${activeDeviceId.ifBlank { "-" }}",
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            text = "${stringResource(R.string.settings_key_version)}: v$keyVersion",
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            text = stringResource(R.string.settings_vault_cipher),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Encrypted Backup & Restore
      BackupRestoreSection(
        backupState = backupState,
        isBusy = isBusy,
        onStartDriveBackup = onStartDriveBackup,
        onStartFileExport = onStartFileExport,
        onStartDriveRestore = onStartDriveRestore,
        onStartFileImport = onStartFileImport,
        onConfirmRestore = onConfirmRestore,
        onCancelRestore = onCancelRestore,
        onDismissStatus = onDismissBackupStatus,
      )

      // Diagnostics Card (on-device ring log, no adb required)
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("settings_diagnostics_card"),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.BugReport,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = stringResource(R.string.settings_diagnostics_section),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Text(
            text = stringResource(R.string.settings_diagnostics_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = { showDiagnosticDialog = true },
              modifier =
                Modifier.weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("settings_diagnostics_view_button"),
            ) {
              Text(
                text = stringResource(R.string.settings_diagnostics_view_btn),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            OutlinedButton(
              onClick = {
                val text = DiagnosticLog.formatAsText()
                val clipboard =
                  context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText("AmKa Diagnostic Log", text))
                diagnosticStatusRes = R.string.settings_diagnostics_copied
              },
              modifier =
                Modifier.weight(1f)
                  .heightIn(min = 48.dp)
                  .testTag("settings_diagnostics_copy_button"),
            ) {
              Text(
                text = stringResource(R.string.settings_diagnostics_copy_btn),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          TextButton(
            onClick = {
              DiagnosticLog.clear()
              diagnosticStatusRes = R.string.settings_diagnostics_cleared
            },
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("settings_diagnostics_clear_button"),
          ) {
            Text(stringResource(R.string.settings_diagnostics_clear_btn))
          }
          diagnosticStatusRes?.let { statusRes ->
            Text(
              text = stringResource(statusRes),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.testTag("settings_diagnostics_status"),
            )
          }
        }
      }

      if (showDiagnosticDialog) {
        val logText =
          remember(diagnosticEntries) {
            DiagnosticLog.formatAsText()
          }
        AmKaAlertDialog(
          onDismissRequest = { showDiagnosticDialog = false },
          title = { Text(stringResource(R.string.settings_diagnostics_dialog_title)) },
          text = {
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(max = 360.dp)
                  .verticalScroll(rememberScrollState()),
            ) {
              Text(
                text =
                  logText.ifEmpty { stringResource(R.string.settings_diagnostics_empty) },
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier.testTag("settings_diagnostics_dialog_text"),
              )
            }
          },
          confirmButton = {
            TextButton(
              onClick = { showDiagnosticDialog = false },
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Text(stringResource(R.string.settings_diagnostics_close_btn))
            }
          },
          dismissButton = {
            TextButton(
              onClick = {
                val clipboard =
                  context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText("AmKa Diagnostic Log", logText))
                diagnosticStatusRes = R.string.settings_diagnostics_copied
              },
              modifier = Modifier.heightIn(min = 48.dp),
            ) {
              Text(stringResource(R.string.settings_diagnostics_copy_btn))
            }
          },
        )
      }

      // App Version & Self-Update
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth().testTag("settings_app_update_card"),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.SystemUpdate,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = stringResource(R.string.settings_updates_section),
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(R.string.settings_app_version_label),
              style = MaterialTheme.typography.bodyMedium,
            )
            Text(
              text =
                stringResource(
                  R.string.settings_app_version_value,
                  BuildConfig.VERSION_NAME,
                  BuildConfig.VERSION_CODE,
                ),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.testTag("settings_app_version_text"),
            )
          }

          when (updateInstallState) {
            AppUpdateInstallState.Checking -> {
              Text(
                text = stringResource(R.string.update_status_checking),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.testTag("settings_update_status_text"),
              )
            }
            AppUpdateInstallState.UpToDate -> {
              Text(
                text = stringResource(R.string.update_status_up_to_date),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("settings_update_status_text"),
              )
            }
            is AppUpdateInstallState.Available -> {
              Text(
                text = stringResource(R.string.update_status_available, updateInstallState.metadata.versionName),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("settings_update_status_text"),
              )
            }
            is AppUpdateInstallState.Error -> {
              Text(
                text = appUpdateErrorMessage(updateInstallState.reason, updateInstallState.detail),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag("settings_update_status_text"),
              )
            }
            else -> Unit
          }

          val isChecking = updateInstallState is AppUpdateInstallState.Checking
          OutlinedButton(
            enabled = !isBusy && !isChecking,
            onClick = { onCheckForUpdates() },
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("settings_check_updates_button"),
          ) {
            Text(stringResource(R.string.settings_check_updates))
          }
        }
      }

      // Account Actions
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = stringResource(R.string.settings_account_actions),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AmKaAvatar(
              uid = profile.uid,
              displayName = profile.fullName,
              firstName = profile.firstName,
              photoUrl = profile.photoUrl,
              size = 56.dp,
              modifier = Modifier.testTag("settings_user_avatar"),
            )
            Column(
              modifier = Modifier.weight(1f),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Text(
                text = profile.fullName.ifBlank { profile.uid },
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text =
                  if (isAdmin) stringResource(R.string.nav_admin)
                  else profile.status.uppercase(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
          HorizontalDivider()
          OutlinedButton(
            enabled = !isBusy,
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_sign_out_button"),
          ) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.gate_sign_out))
          }

          if (!isAdmin) {
            Button(
              enabled = !isBusy,
              onClick = { showDeleteDialog = true },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.error,
                  contentColor = MaterialTheme.colorScheme.onError,
                ),
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_delete_account_button"),
            ) {
              Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.size(8.dp))
              Text(stringResource(R.string.settings_delete_account))
            }
          }
        }
      }
    }
  }

  if (showDeleteDialog) {
    AmKaAlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = {
        Text(stringResource(R.string.settings_delete_confirm_title))
      },
      text = {
        Text(stringResource(R.string.settings_delete_confirm_body))
      },
      confirmButton = {
        Button(
          onClick = {
            showDeleteDialog = false
            onDeleteAccount()
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
          modifier = Modifier.heightIn(min = 48.dp).testTag("settings_confirm_delete_button"),
        ) {
          Text(stringResource(R.string.settings_confirm_delete))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showDeleteDialog = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.common_cancel))
        }
      },
    )
  }

  if (showUsernameDialog) {
    val updatedSuccessMsg = stringResource(R.string.settings_username_updated)
    AmKaAlertDialog(
      onDismissRequest = { showUsernameDialog = false },
      title = {
        Text(stringResource(R.string.settings_username_dialog_title))
      },
      text = {
        Column(
          modifier = Modifier.width(268.dp).testTag("settings_username_dialog"),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedTextField(
            value = draftUsername,
            onValueChange = {
              draftUsername = it
              usernameError = null
            },
            label = { Text(stringResource(R.string.auth_username)) },
            supportingText = { Text(stringResource(R.string.auth_username_hint)) },
            leadingIcon = { Icon(Icons.Outlined.AlternateEmail, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("settings_username_input"),
          )
          usernameError?.let { err ->
            Text(
              text = err,
              color = MaterialTheme.colorScheme.error,
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      },
      confirmButton = {
        Button(
          enabled = !isBusy,
          onClick = {
            val normalized = UsernamePolicy.normalize(draftUsername)
            if (!UsernamePolicy.isValid(normalized)) {
              usernameError = context.getString(R.string.auth_err_invalid_username)
            } else {
              showUsernameDialog = false
              onUpdateUsername(normalized, updatedSuccessMsg)
            }
          },
          modifier = Modifier.heightIn(min = 48.dp).testTag("settings_username_save_button"),
        ) {
          Text(stringResource(R.string.settings_username_save))
        }
      },
      dismissButton = {
        TextButton(
          onClick = { showUsernameDialog = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(stringResource(R.string.common_cancel))
        }
      },
    )
  }
}
