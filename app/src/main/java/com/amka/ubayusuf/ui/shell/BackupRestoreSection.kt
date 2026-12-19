package com.amka.ubayusuf.ui.shell

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.backup.BackupErrorKind
import com.amka.ubayusuf.core.backup.BackupFormatConstants
import com.amka.ubayusuf.core.backup.BackupPreviewSummary
import com.amka.ubayusuf.data.messaging.LocalAttachmentStorage
import com.amka.ubayusuf.ui.theme.AmKaAlertDialog
import java.util.Date

enum class BackupSource {
  GOOGLE_DRIVE,
  LOCAL_FILE,
}

enum class BackupOperationKind {
  BACKUP_TO_DRIVE,
  EXPORT_FILE,
  RESTORE_FROM_DRIVE,
  IMPORT_FILE,
}

sealed interface BackupOperationState {
  data object Idle : BackupOperationState
  data class Working(
    val kind: BackupOperationKind,
    val progress: Float? = null,
    val stageLabelRes: Int = R.string.backup_working_creating,
  ) : BackupOperationState

  data class AwaitingRestoreConfirm(
    val source: BackupSource,
    val summary: BackupPreviewSummary,
  ) : BackupOperationState

  data class Success(
    val kind: BackupOperationKind,
    val summary: BackupPreviewSummary? = null,
    val needsIdentityRecovery: Boolean = false,
  ) : BackupOperationState

  data class Error(
    val errorKind: BackupErrorKind,
    val detail: String? = null,
  ) : BackupOperationState
}

@Composable
fun BackupRestoreSection(
  backupState: BackupOperationState,
  isBusy: Boolean,
  onStartDriveBackup: (password: CharArray, includeMedia: Boolean) -> Unit,
  onStartFileExport: (password: CharArray, includeMedia: Boolean) -> Unit,
  onStartDriveRestore: (password: CharArray) -> Unit,
  onStartFileImport: (password: CharArray) -> Unit,
  onConfirmRestore: () -> Unit,
  onCancelRestore: () -> Unit,
  onDismissStatus: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var includeMedia by rememberSaveable { mutableStateOf(true) }
  var pendingPasswordDialog by remember { mutableStateOf<BackupOperationKind?>(null) }

  val isWorking = backupState is BackupOperationState.Working
  val controlsEnabled = !isBusy && !isWorking

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = MaterialTheme.shapes.large,
    modifier = modifier.fillMaxWidth().testTag("settings_backup_card"),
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
          imageVector = Icons.Rounded.Backup,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = stringResource(R.string.settings_backup_section),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Text(
        text = stringResource(R.string.settings_backup_summary),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.settings_backup_include_media),
            style = MaterialTheme.typography.titleSmall,
          )
          Text(
            text = stringResource(R.string.settings_backup_include_media_desc),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = includeMedia,
          enabled = controlsEnabled,
          onCheckedChange = { includeMedia = it },
          modifier = Modifier.testTag("settings_backup_include_media_switch"),
        )
      }

      BackupStatusBanner(
        backupState = backupState,
        onDismiss = onDismissStatus,
      )

      Button(
        enabled = controlsEnabled,
        onClick = { pendingPasswordDialog = BackupOperationKind.BACKUP_TO_DRIVE },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_backup_drive_button"),
      ) {
        Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(8.dp))
        Text(stringResource(R.string.settings_backup_drive_btn))
      }

      OutlinedButton(
        enabled = controlsEnabled,
        onClick = { pendingPasswordDialog = BackupOperationKind.RESTORE_FROM_DRIVE },
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("settings_restore_drive_button"),
      ) {
        Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.size(8.dp))
        Text(stringResource(R.string.settings_restore_drive_btn))
      }

      HorizontalDivider()

      Text(
        text = stringResource(R.string.settings_backup_manual_label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedButton(
          enabled = controlsEnabled,
          onClick = { pendingPasswordDialog = BackupOperationKind.EXPORT_FILE },
          modifier =
            Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_backup_export_button"),
        ) {
          Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.size(6.dp))
          Text(stringResource(R.string.settings_backup_export_btn))
        }
        OutlinedButton(
          enabled = controlsEnabled,
          onClick = { pendingPasswordDialog = BackupOperationKind.IMPORT_FILE },
          modifier =
            Modifier.weight(1f).heightIn(min = 48.dp).testTag("settings_backup_import_button"),
        ) {
          Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.size(6.dp))
          Text(stringResource(R.string.settings_backup_import_btn))
        }
      }

      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 2.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Info,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(16.dp).padding(top = 2.dp),
        )
        Text(
          text = stringResource(R.string.settings_backup_identity_note),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }

  pendingPasswordDialog?.let { kind ->
    val isCreate =
      kind == BackupOperationKind.BACKUP_TO_DRIVE || kind == BackupOperationKind.EXPORT_FILE
    BackupPasswordDialog(
      isCreate = isCreate,
      onDismiss = { pendingPasswordDialog = null },
      onSubmit = { password ->
        pendingPasswordDialog = null
        when (kind) {
          BackupOperationKind.BACKUP_TO_DRIVE -> onStartDriveBackup(password, includeMedia)
          BackupOperationKind.EXPORT_FILE -> onStartFileExport(password, includeMedia)
          BackupOperationKind.RESTORE_FROM_DRIVE -> onStartDriveRestore(password)
          BackupOperationKind.IMPORT_FILE -> onStartFileImport(password)
        }
      },
    )
  }

  if (backupState is BackupOperationState.AwaitingRestoreConfirm) {
    BackupRestoreConfirmDialog(
      summary = backupState.summary,
      onConfirm = onConfirmRestore,
      onDismiss = onCancelRestore,
    )
  }
}

@Composable
private fun BackupStatusBanner(
  backupState: BackupOperationState,
  onDismiss: () -> Unit,
) {
  when (backupState) {
    is BackupOperationState.Working -> {
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("settings_backup_progress_banner"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = stringResource(backupState.stageLabelRes),
            style = MaterialTheme.typography.bodySmall,
          )
          val progress = backupState.progress
          if (progress != null) {
            LinearProgressIndicator(
              progress = { progress.coerceIn(0f, 1f) },
              modifier = Modifier.fillMaxWidth(),
            )
          } else {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
          }
        }
      }
    }

    is BackupOperationState.Success -> {
      val summary = backupState.summary
      val message =
        when (backupState.kind) {
          BackupOperationKind.BACKUP_TO_DRIVE ->
            stringResource(
              R.string.backup_success_drive,
              summary?.messageCount ?: 0,
              summary?.contactCount ?: 0,
            )
          BackupOperationKind.EXPORT_FILE ->
            stringResource(
              R.string.backup_success_export,
              summary?.messageCount ?: 0,
              summary?.contactCount ?: 0,
            )
          BackupOperationKind.RESTORE_FROM_DRIVE,
          BackupOperationKind.IMPORT_FILE ->
            stringResource(
              R.string.backup_success_restore,
              summary?.conversationCount ?: 0,
              summary?.messageCount ?: 0,
              summary?.contactCount ?: 0,
            )
        }
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("settings_backup_success_banner"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = message,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.weight(1f),
            )
          }
          if (backupState.needsIdentityRecovery) {
            Text(
              text = stringResource(R.string.backup_success_restore_reinit_note),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
              Text(stringResource(R.string.common_close))
            }
          }
        }
      }
    }

    is BackupOperationState.Error -> {
      Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().testTag("settings_backup_error_banner"),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ErrorOutline,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = backupErrorText(backupState.errorKind),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer,
              modifier = Modifier.weight(1f),
            )
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
              Text(stringResource(R.string.common_close))
            }
          }
        }
      }
    }

    BackupOperationState.Idle,
    is BackupOperationState.AwaitingRestoreConfirm -> Unit
  }
}

@Composable
private fun BackupPasswordDialog(
  isCreate: Boolean,
  onDismiss: () -> Unit,
  onSubmit: (CharArray) -> Unit,
) {
  var password by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var showPassword by remember { mutableStateOf(false) }
  var errorRes by remember { mutableStateOf<Int?>(null) }

  AmKaAlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        stringResource(
          if (isCreate) R.string.backup_dialog_create_title
          else R.string.backup_dialog_restore_title
        )
      )
    },
    text = {
      Column(
        modifier =
          Modifier.width(268.dp)
            .verticalScroll(rememberScrollState())
            .testTag("backup_password_dialog"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text =
            stringResource(
              if (isCreate) R.string.backup_dialog_create_body
              else R.string.backup_dialog_restore_body
            ),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
          value = password,
          onValueChange = {
            password = it
            errorRes = null
          },
          label = { Text(stringResource(R.string.backup_password_label)) },
          singleLine = true,
          visualTransformation =
            if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(
              onClick = { showPassword = !showPassword },
              modifier = Modifier.testTag("backup_password_visibility_toggle"),
            ) {
              Icon(
                imageVector =
                  if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                contentDescription =
                  stringResource(
                    if (showPassword) R.string.backup_password_hide else R.string.backup_password_show
                  ),
              )
            }
          },
          modifier = Modifier.fillMaxWidth().testTag("backup_password_input"),
        )
        if (isCreate) {
          OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
              confirmPassword = it
              errorRes = null
            },
            label = { Text(stringResource(R.string.backup_password_confirm_label)) },
            singleLine = true,
            visualTransformation =
              if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth().testTag("backup_password_confirm_input"),
          )
        }
        errorRes?.let { resId ->
          Text(
            text = stringResource(resId),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.testTag("backup_password_error"),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          when {
            password.length < BackupFormatConstants.MIN_PASSWORD_LENGTH -> {
              errorRes = R.string.backup_password_err_short
            }
            isCreate && password != confirmPassword -> {
              errorRes = R.string.backup_password_err_mismatch
            }
            else -> {
              val chars = password.toCharArray()
              password = ""
              confirmPassword = ""
              onSubmit(chars)
            }
          }
        },
        modifier = Modifier.heightIn(min = 48.dp).testTag("backup_password_submit_button"),
      ) {
        Text(
          stringResource(if (isCreate) R.string.backup_action_start else R.string.backup_action_continue)
        )
      }
    },
    dismissButton = {
      TextButton(
        onClick = {
          password = ""
          confirmPassword = ""
          onDismiss()
        },
        modifier = Modifier.heightIn(min = 48.dp).testTag("backup_password_cancel_button"),
      ) {
        Text(stringResource(R.string.common_cancel))
      }
    },
  )
}

@Composable
private fun BackupRestoreConfirmDialog(
  summary: BackupPreviewSummary,
  onConfirm: () -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val formattedDate =
    remember(summary.createdAtMs) {
      val date = Date(summary.createdAtMs)
      "${DateFormat.getMediumDateFormat(context).format(date)} ${DateFormat.getTimeFormat(context).format(date)}"
    }

  AmKaAlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(R.string.backup_confirm_title)) },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().testTag("backup_restore_confirm_dialog"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text(
          text = stringResource(R.string.backup_confirm_warning),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.error,
        )
        Text(
          text = stringResource(R.string.backup_confirm_date, formattedDate),
          style = MaterialTheme.typography.bodySmall,
        )
        Text(
          text =
            stringResource(
              R.string.backup_confirm_counts,
              summary.conversationCount,
              summary.messageCount,
              summary.contactCount,
            ),
          style = MaterialTheme.typography.bodySmall,
        )
        if (summary.expiredMessagesSkipped > 0) {
          Text(
            text =
              stringResource(
                R.string.backup_confirm_expired_skipped,
                summary.expiredMessagesSkipped,
              ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Text(
          text =
            if (summary.mediaIncluded) {
              stringResource(
                R.string.backup_confirm_media_included,
                summary.mediaFileCount,
                LocalAttachmentStorage.formatFileSize(summary.mediaTotalBytes),
              )
            } else {
              stringResource(R.string.backup_confirm_media_excluded)
            },
          style = MaterialTheme.typography.bodySmall,
        )
        Text(
          text = stringResource(R.string.settings_backup_identity_note),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onConfirm,
        modifier = Modifier.heightIn(min = 48.dp).testTag("backup_restore_confirm_button"),
      ) {
        Text(stringResource(R.string.backup_action_restore_now))
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.heightIn(min = 48.dp).testTag("backup_restore_cancel_button"),
      ) {
        Text(stringResource(R.string.common_cancel))
      }
    },
  )
}

@Composable
private fun backupErrorText(kind: BackupErrorKind): String =
  stringResource(
    when (kind) {
      BackupErrorKind.PASSWORD_TOO_SHORT -> R.string.backup_password_err_short
      BackupErrorKind.PASSWORD_MISMATCH -> R.string.backup_password_err_mismatch
      BackupErrorKind.INVALID_FORMAT -> R.string.backup_err_invalid_format
      BackupErrorKind.UNSUPPORTED_VERSION -> R.string.backup_err_unsupported_version
      BackupErrorKind.WRONG_PASSWORD_OR_CORRUPTED -> R.string.backup_err_wrong_password
      BackupErrorKind.CORRUPTED_OR_TRUNCATED -> R.string.backup_err_corrupted
      BackupErrorKind.UID_MISMATCH -> R.string.backup_err_uid_mismatch
      BackupErrorKind.UNSAFE_MEDIA_PATH -> R.string.backup_err_unsafe_media
      BackupErrorKind.MEDIA_INTEGRITY_FAILED -> R.string.backup_err_media_integrity
      BackupErrorKind.BACKUP_NOT_FOUND -> R.string.backup_err_not_found
      BackupErrorKind.DRIVE_AUTH_DENIED -> R.string.backup_err_drive_denied
      BackupErrorKind.DRIVE_AUTH_FAILED -> R.string.backup_err_drive_auth_failed
      BackupErrorKind.DRIVE_NETWORK_ERROR -> R.string.backup_err_drive_network
      BackupErrorKind.DRIVE_QUOTA_OR_API_ERROR -> R.string.backup_err_drive_api
      BackupErrorKind.FILE_IO_ERROR -> R.string.backup_err_file_io
      BackupErrorKind.UNKNOWN -> R.string.backup_err_generic
    }
  )
