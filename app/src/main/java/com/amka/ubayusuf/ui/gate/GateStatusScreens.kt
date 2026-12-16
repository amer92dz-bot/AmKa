package com.amka.ubayusuf.ui.gate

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.data.remote.SecurityAlertDoc
import com.amka.ubayusuf.ui.components.AmKaAvatar

@Composable
fun NewDeviceAlertBanner(
  alert: SecurityAlertDoc,
  onAcknowledge: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.errorContainer,
    shape = MaterialTheme.shapes.medium,
    modifier = modifier.fillMaxWidth().testTag("new_device_alert_banner"),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Rounded.Security,
        contentDescription = stringResource(R.string.alert_new_device_title),
        tint = MaterialTheme.colorScheme.onErrorContainer,
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = stringResource(R.string.alert_new_device_title),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onErrorContainer,
        )
        Text(
          text =
            stringResource(
              R.string.alert_new_device_body,
              alert.newDeviceLabel,
              alert.bindingSeq.toInt(),
            ),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onErrorContainer,
        )
      }
      TextButton(
        onClick = { onAcknowledge(alert.id) },
        modifier = Modifier.heightIn(min = 48.dp).testTag("ack_alert_button"),
      ) {
        Text(
          text = stringResource(R.string.alert_acknowledge),
          color = MaterialTheme.colorScheme.onErrorContainer,
        )
      }
    }
  }
}

@Composable
fun GateStatusScreen(
  kind: GateScreenKind,
  memberName: String?,
  bindingSeq: Long = 1L,
  unackedAlerts: List<SecurityAlertDoc> = emptyList(),
  onAcknowledgeAlert: (String) -> Unit = {},
  onPrimaryAction: (() -> Unit)? = null,
  onSignOut: () -> Unit,
  errorMessage: String? = null,
  isBusy: Boolean = false,
  modifier: Modifier = Modifier,
  uid: String = "",
  firstName: String? = null,
  photoUrl: String? = null,
) {
  val (icon, titleRes, bodyText) =
    when (kind) {
      GateScreenKind.PENDING ->
        Triple(
          Icons.Rounded.HourglassTop,
          R.string.gate_pending_title,
          stringResource(R.string.gate_pending_body),
        )
      GateScreenKind.REJECTED ->
        Triple(
          Icons.Rounded.Block,
          R.string.gate_rejected_title,
          stringResource(R.string.gate_rejected_body),
        )
      GateScreenKind.SUSPENDED ->
        Triple(
          Icons.Rounded.PauseCircle,
          R.string.gate_suspended_title,
          stringResource(R.string.gate_suspended_body),
        )
      GateScreenKind.DELETED ->
        Triple(
          Icons.Rounded.DeleteForever,
          R.string.gate_deleted_title,
          stringResource(R.string.gate_deleted_body),
        )
      GateScreenKind.SUPERSEDED ->
        Triple(
          Icons.Rounded.PhonelinkLock,
          R.string.gate_superseded_title,
          stringResource(R.string.gate_superseded_body, bindingSeq.toInt()),
        )
      GateScreenKind.LOCAL_IDENTITY_RECOVERY ->
        Triple(
          Icons.Rounded.Security,
          R.string.gate_local_identity_title,
          stringResource(R.string.gate_local_identity_body),
        )
      GateScreenKind.ERROR ->
        Triple(
          Icons.Rounded.WarningAmber,
          R.string.gate_suspended_title,
          errorMessage ?: stringResource(R.string.gate_suspended_body),
        )
    }

  Box(
    modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      unackedAlerts.firstOrNull()?.let { alert ->
        NewDeviceAlertBanner(alert = alert, onAcknowledge = onAcknowledgeAlert)
      }

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("gate_status_card"),
      ) {
        Column(
          modifier = Modifier.padding(24.dp).fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint =
              if (kind == GateScreenKind.PENDING) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.error,
            modifier = Modifier.size(48.dp),
          )
          if (!memberName.isNullOrBlank()) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              AmKaAvatar(
                uid = uid.ifBlank { memberName },
                displayName = memberName,
                firstName = firstName,
                photoUrl = photoUrl,
                size = 40.dp,
                modifier = Modifier.testTag("gate_member_avatar"),
              )
              Text(
                text = memberName,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
          Text(
            text = stringResource(titleRes),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
          )
          val preservesBodyOnError =
            kind == GateScreenKind.LOCAL_IDENTITY_RECOVERY || kind == GateScreenKind.SUPERSEDED
          Text(
            text = if (preservesBodyOnError) bodyText else (errorMessage ?: bodyText),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
          if (kind == GateScreenKind.LOCAL_IDENTITY_RECOVERY) {
            Text(
              text = stringResource(R.string.gate_local_identity_note),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              modifier = Modifier.testTag("gate_local_identity_note"),
            )
          }
          if (preservesBodyOnError && !errorMessage.isNullOrBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer,
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth().testTag("gate_error_message"),
            ) {
              Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(12.dp),
              )
            }
          }
          Spacer(Modifier.size(4.dp))
          if (kind == GateScreenKind.SUPERSEDED && onPrimaryAction != null) {
            Button(
              onClick = onPrimaryAction,
              enabled = !isBusy,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("gate_reclaim_device_button"),
            ) {
              if (isBusy) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(Modifier.size(8.dp))
              }
              Text(stringResource(R.string.gate_reclaim_device))
            }
          }
          if (kind == GateScreenKind.LOCAL_IDENTITY_RECOVERY && onPrimaryAction != null) {
            Button(
              onClick = onPrimaryAction,
              enabled = !isBusy,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("gate_reinit_keys_button"),
            ) {
              if (isBusy) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(Modifier.size(8.dp))
              }
              Text(stringResource(R.string.gate_reinit_keys))
            }
          }
          if (
            kind == GateScreenKind.PENDING ||
              kind == GateScreenKind.SUPERSEDED ||
              kind == GateScreenKind.LOCAL_IDENTITY_RECOVERY
          ) {
            OutlinedButton(
              onClick = onSignOut,
              enabled = !isBusy,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("gate_sign_out_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.size(8.dp))
              Text(stringResource(R.string.gate_sign_out))
            }
          } else {
            Button(
              onClick = onSignOut,
              enabled = !isBusy,
              modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("gate_sign_out_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.size(8.dp))
              Text(stringResource(R.string.gate_sign_out))
            }
          }
        }
      }
    }
  }
}

enum class GateScreenKind {
  PENDING,
  REJECTED,
  SUSPENDED,
  DELETED,
  SUPERSEDED,
  LOCAL_IDENTITY_RECOVERY,
  ERROR,
}
