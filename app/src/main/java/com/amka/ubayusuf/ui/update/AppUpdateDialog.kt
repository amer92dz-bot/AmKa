package com.amka.ubayusuf.ui.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.amka.ubayusuf.R
import com.amka.ubayusuf.data.messaging.LocalAttachmentStorage
import com.amka.ubayusuf.data.update.AppUpdateErrorReason
import com.amka.ubayusuf.data.update.AppUpdateInstallState
import com.amka.ubayusuf.data.update.AppUpdateMetadata
import com.amka.ubayusuf.ui.theme.AmKaAlertDialog
import kotlin.math.roundToInt

@Composable
fun appUpdateErrorMessage(
  reason: AppUpdateErrorReason?,
  detail: String?,
): String =
  when (reason) {
    AppUpdateErrorReason.DOWNLOAD_FAILED -> stringResource(R.string.update_error_download_failed)
    AppUpdateErrorReason.SIZE_MISMATCH -> stringResource(R.string.update_error_size_mismatch)
    AppUpdateErrorReason.SHA256_MISMATCH -> stringResource(R.string.update_error_sha256_mismatch)
    AppUpdateErrorReason.INVALID_APK -> stringResource(R.string.update_error_invalid_apk)
    AppUpdateErrorReason.PACKAGE_MISMATCH -> stringResource(R.string.update_error_package_mismatch)
    AppUpdateErrorReason.SIGNING_KEY_MISMATCH -> stringResource(R.string.update_error_signing_mismatch)
    AppUpdateErrorReason.INSTALL_LAUNCH_FAILED -> stringResource(R.string.update_error_install_launch)
    null -> detail?.takeIf { it.isNotBlank() } ?: stringResource(R.string.update_error_download_failed)
  }

@Composable
fun AppUpdateDialog(
  metadata: AppUpdateMetadata,
  installState: AppUpdateInstallState,
  onUpdateNow: () -> Unit,
  onLater: () -> Unit,
  onCancelDownload: () -> Unit,
  onOpenUnknownSourcesSettings: () -> Unit,
  onRetryInstall: () -> Unit,
) {
  val isDownloadingOrVerifying =
    installState is AppUpdateInstallState.Downloading || installState is AppUpdateInstallState.Verifying
  val isPermissionNeeded = installState is AppUpdateInstallState.PermissionRequired
  val errorState = installState as? AppUpdateInstallState.Error

  AmKaAlertDialog(
    onDismissRequest = {
      if (!isDownloadingOrVerifying) {
        onLater()
      }
    },
    properties =
      DialogProperties(
        dismissOnBackPress = !isDownloadingOrVerifying,
        dismissOnClickOutside = !isDownloadingOrVerifying,
      ),
    icon = {
      Icon(
        imageVector = Icons.Rounded.SystemUpdate,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
      )
    },
    title = {
      Text(
        text = stringResource(R.string.update_dialog_title),
        modifier = Modifier.testTag("update_dialog_title"),
      )
    },
    text = {
      Column(
        modifier = Modifier.fillMaxWidth().testTag("update_dialog_content"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text =
            stringResource(
              R.string.update_dialog_version_size,
              metadata.versionName,
              LocalAttachmentStorage.formatFileSize(metadata.sizeBytes),
            ),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
        )

        if (!metadata.changelog.isNullOrBlank()) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = stringResource(R.string.update_dialog_changelog_label),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Box(
                modifier =
                  Modifier.fillMaxWidth()
                    .heightIn(max = 160.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
              ) {
                Text(
                  text = metadata.changelog,
                  style = MaterialTheme.typography.bodySmall,
                  modifier = Modifier.testTag("update_dialog_changelog"),
                )
              }
            }
          }
        }

        when (installState) {
          is AppUpdateInstallState.Downloading -> {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              if (installState.progress != null) {
                LinearProgressIndicator(
                  progress = { installState.progress },
                  modifier = Modifier.fillMaxWidth().testTag("update_download_progress"),
                )
                Text(
                  text =
                    stringResource(
                      R.string.update_dialog_downloading,
                      (installState.progress * 100f).roundToInt().coerceIn(0, 100),
                    ),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              } else {
                LinearProgressIndicator(
                  modifier = Modifier.fillMaxWidth().testTag("update_download_progress"),
                )
                Text(
                  text = stringResource(R.string.update_dialog_downloading_indeterminate),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          is AppUpdateInstallState.Verifying -> {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
              Text(
                text = stringResource(R.string.update_dialog_verifying),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          is AppUpdateInstallState.PermissionRequired -> {
            Text(
              text = stringResource(R.string.update_dialog_permission_needed),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedButton(
              onClick = onOpenUnknownSourcesSettings,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("update_open_settings_button"),
            ) {
              Text(stringResource(R.string.update_dialog_open_settings))
            }
          }

          is AppUpdateInstallState.Error -> {
            Text(
              text = appUpdateErrorMessage(errorState?.reason, errorState?.detail),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error,
              modifier = Modifier.testTag("update_dialog_error"),
            )
          }

          else -> Unit
        }
      }
    },
    confirmButton = {
      when {
        isDownloadingOrVerifying -> Unit
        isPermissionNeeded -> {
          Button(
            onClick = onRetryInstall,
            modifier = Modifier.heightIn(min = 48.dp).testTag("update_retry_install_button"),
          ) {
            Text(stringResource(R.string.update_dialog_retry_install))
          }
        }
        else -> {
          Button(
            onClick = onUpdateNow,
            modifier = Modifier.heightIn(min = 48.dp).testTag("update_dialog_confirm_button"),
          ) {
            Text(stringResource(R.string.update_dialog_update_now))
          }
        }
      }
    },
    dismissButton = {
      if (isDownloadingOrVerifying) {
        TextButton(
          onClick = onCancelDownload,
          modifier = Modifier.heightIn(min = 48.dp).testTag("update_dialog_cancel_button"),
        ) {
          Text(stringResource(R.string.common_cancel))
        }
      } else {
        TextButton(
          onClick = onLater,
          modifier = Modifier.heightIn(min = 48.dp).testTag("update_dialog_later_button"),
        ) {
          Text(stringResource(R.string.update_dialog_later))
        }
      }
    },
  )
}
