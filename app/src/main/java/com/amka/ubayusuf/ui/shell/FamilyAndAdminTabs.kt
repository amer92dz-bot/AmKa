package com.amka.ubayusuf.ui.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.R
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.components.AmKaAvatar

@Composable
fun AdminPanelTab(
  currentUid: String,
  directory: List<UserProfileDoc>,
  isBusy: Boolean,
  onUpdateStatus: (targetUid: String, newStatus: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val otherMembers = directory.filter { it.uid != currentUid }
  val pending = otherMembers.filter { it.status == UserProfileDoc.STATUS_PENDING }
  val others = otherMembers.filter { it.status != UserProfileDoc.STATUS_PENDING }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AdminPanelSettings,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = stringResource(R.string.admin_title),
            style = MaterialTheme.typography.titleLarge,
          )
        }
      }

      item {
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth().testTag("admin_privacy_notice"),
        ) {
          Text(
            text = stringResource(R.string.admin_privacy_notice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(14.dp),
          )
        }
      }

      item {
        Text(
          text = stringResource(R.string.admin_pending_section),
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      if (pending.isEmpty()) {
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth().testTag("admin_empty_pending"),
          ) {
            Text(
              text = stringResource(R.string.admin_empty_pending),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      } else {
        items(pending, key = { "pending_${it.uid}" }) { member ->
          AdminMemberCard(member = member, isBusy = isBusy, onUpdateStatus = onUpdateStatus)
        }
      }

      if (others.isNotEmpty()) {
        item {
          Spacer(Modifier.size(4.dp))
          Text(
            text = stringResource(R.string.admin_members_section),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        items(others, key = { "member_${it.uid}" }) { member ->
          AdminMemberCard(member = member, isBusy = isBusy, onUpdateStatus = onUpdateStatus)
        }
      }
    }
  }
}

@Composable
private fun AdminMemberCard(
  member: UserProfileDoc,
  isBusy: Boolean,
  onUpdateStatus: (targetUid: String, newStatus: String) -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth().testTag("admin_card_${member.uid}"),
  ) {
    Column(
      modifier = Modifier.padding(16.dp).fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        AmKaAvatar(
          uid = member.uid,
          displayName = member.fullName,
          firstName = member.firstName,
          photoUrl = member.photoUrl,
          size = 40.dp,
        )
        Text(
          text = member.fullName,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.weight(1f),
        )
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant,
          shape = MaterialTheme.shapes.small,
        ) {
          Text(
            text = member.status.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (member.status == UserProfileDoc.STATUS_PENDING) {
          Button(
            enabled = !isBusy,
            onClick = { onUpdateStatus(member.uid, UserProfileDoc.STATUS_APPROVED) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_approve_${member.uid}"),
          ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.admin_approve))
          }
          OutlinedButton(
            enabled = !isBusy,
            onClick = { onUpdateStatus(member.uid, UserProfileDoc.STATUS_REJECTED) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_reject_${member.uid}"),
          ) {
            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.admin_reject))
          }
        } else if (member.status == UserProfileDoc.STATUS_APPROVED) {
          OutlinedButton(
            enabled = !isBusy,
            onClick = { onUpdateStatus(member.uid, UserProfileDoc.STATUS_SUSPENDED) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_suspend_${member.uid}"),
          ) {
            Icon(Icons.Rounded.PauseCircle, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.admin_suspend))
          }
        } else {
          Button(
            enabled = !isBusy,
            onClick = { onUpdateStatus(member.uid, UserProfileDoc.STATUS_APPROVED) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("admin_reactivate_${member.uid}"),
          ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(6.dp))
            Text(stringResource(R.string.admin_reactivate))
          }
        }
      }
    }
  }
}
