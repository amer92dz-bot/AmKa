package com.amka.ubayusuf.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class MemberEntity(
  @PrimaryKey val uid: String,
  val firstName: String,
  val lastName: String,
  val photoUrl: String? = null,
  val status: String,
  val hideOnlineStatus: Boolean = false,
  val hideLastSeen: Boolean = false,
  val isOnline: Boolean = false,
  val lastSeenAtMs: Long? = null,
  val isBlocked: Boolean = false,
  val updatedAtMs: Long = 0L,
)

@Entity(tableName = "conversations")
data class ConversationEntity(
  @PrimaryKey val conversationId: String,
  val peerUid: String,
  val peerNameSnapshot: String = "",
  val lastMessagePreview: String = "",
  val lastMessageAtMs: Long = 0L,
  val unreadCount: Int = 0,
  val peerIdentityChanged: Boolean = false,
  val defaultExpiryMs: Long = DEFAULT_EPHEMERAL_MS,
  @ColumnInfo(defaultValue = REQUEST_NONE) val requestStatus: String = REQUEST_NONE,
) {
  companion object {
    const val DEFAULT_EPHEMERAL_MS = 7L * 24L * 60L * 60L * 1000L
    const val MAX_SPARK_RELAY_MS = 29L * 24L * 60L * 60L * 1000L
    const val MIN_SPARK_RELAY_MS = 120_000L
    const val REQUEST_NONE = "none"
    const val REQUEST_INCOMING_PENDING = "incoming_pending"
    const val REQUEST_OUTGOING_PENDING = "outgoing_pending"
    const val REQUEST_DECLINED = "declined"

    fun canonicalConversationId(uidA: String, uidB: String): String {
      val sorted = listOf(uidA.trim(), uidB.trim()).sorted()
      val candidate = "${sorted[0]}_${sorted[1]}"
      return if (candidate.length <= 128 && candidate.matches(Regex("^[a-zA-Z0-9_\\-]+$"))) {
        candidate
      } else {
        val digest =
          java.security.MessageDigest.getInstance("SHA-256")
            .digest(candidate.toByteArray(Charsets.UTF_8))
            .take(24)
            .joinToString("") { "%02x".format(it) }
        "dm_$digest"
      }
    }
  }
}

@Entity(
  tableName = "messages",
  indices = [Index(value = ["conversationId", "sentAtMs"]), Index(value = ["expiresAtMs"])],
)
data class MessageEntity(
  @PrimaryKey val messageId: String,
  val conversationId: String,
  val senderUid: String,
  val recipientUid: String,
  val bodyText: String,
  val mediaType: String? = null,
  val localMediaPath: String? = null,
  val deliveryStatus: String,
  val sentAtMs: Long,
  val expiresAtMs: Long,
  val isRead: Boolean = false,
  val signalMsgType: Int = 2,
  val editedAtMs: Long? = null,
  @ColumnInfo(defaultValue = "0") val isDeleted: Int = 0,
) {
  companion object {
    const val STATUS_SENDING = "sending"
    const val STATUS_SENT = "sent"
    const val STATUS_DELIVERED = "delivered"
    const val STATUS_READ = "read"
    const val STATUS_FAILED = "failed"
    const val DELETED_PREVIEW_SENTINEL = "__amka_msg_deleted__"
  }
}

@Entity(tableName = "signal_identities")
data class SignalIdentityEntity(
  @PrimaryKey val uid: String,
  val deviceId: String,
  val keyVersion: Int,
  val registrationId: Int,
  val identityKeyPairB64: String,
  val identityKeyPubB64: String,
  val signedPreKeyId: Int,
  val signedPreKeyRecordB64: String,
  val kyberPreKeyId: Int,
  val kyberPreKeyRecordB64: String,
  val createdAtMs: Long,
)

@Entity(
  tableName = "signal_prekeys",
  primaryKeys = ["uid", "keyVersion", "keyId"],
)
data class SignalPreKeyEntity(
  val uid: String,
  val keyVersion: Int,
  val keyId: Int,
  val recordB64: String,
  val isUploaded: Boolean = true,
)

@Entity(
  tableName = "signal_kyber_used_base_keys",
  primaryKeys = ["uid", "kyberPreKeyId", "baseKeyB64"],
)
data class SignalKyberBaseKeyEntity(
  val uid: String,
  val kyberPreKeyId: Int,
  val signedPreKeyId: Int,
  val baseKeyB64: String,
  val usedAtMs: Long,
)

@Entity(
  tableName = "signal_sessions",
  primaryKeys = ["uid", "remoteName", "deviceId"],
)
data class SignalSessionEntity(
  val uid: String,
  val remoteName: String,
  val deviceId: Int,
  val recordB64: String,
  val updatedAtMs: Long,
)

@Entity(
  tableName = "signal_peer_identities",
  primaryKeys = ["uid", "remoteName", "deviceId"],
)
data class SignalPeerIdentityEntity(
  val uid: String,
  val remoteName: String,
  val deviceId: Int,
  val identityKeyB64: String,
  val identityChanged: Boolean = false,
  val verified: Boolean = false,
  val updatedAtMs: Long,
)

@Entity(
  tableName = "signal_sender_keys",
  primaryKeys = ["uid", "remoteName", "deviceId", "distributionId"],
)
data class SignalSenderKeyEntity(
  val uid: String,
  val remoteName: String,
  val deviceId: Int,
  val distributionId: String,
  val recordB64: String,
  val updatedAtMs: Long,
)

@Entity(tableName = "security_events")
data class SecurityEventEntity(
  @PrimaryKey val alertId: String,
  val type: String,
  val bindingSeq: Int,
  val newDeviceId: String,
  val newDeviceLabel: String,
  val acknowledged: Boolean,
  val createdAtMs: Long,
)

@Entity(tableName = "pending_deletions")
data class PendingDeletionEntity(
  @PrimaryKey val uid: String,
  val phase: String,
  val knownPeerUidsCsv: String,
  val startedAtMs: Long,
  val lastError: String? = null,
)

@Entity(
  tableName = "pending_inbound",
  indices = [Index(value = ["recipientUid", "receivedAtMs"])],
)
data class PendingInboundEntity(
  @PrimaryKey val messageId: String,
  val relayDocId: String,
  val senderUid: String,
  val recipientUid: String,
  val conversationId: String,
  val signalMsgType: Int,
  val bodyText: String,
  val sentAtMs: Long,
  val expiresAtEpochMs: Long,
  val expiresInMs: Long,
  val identityChanged: Boolean,
  val keyVersion: Int,
  val hasAttachment: Boolean,
  val attachmentFileName: String? = null,
  val attachmentMimeType: String? = null,
  val attachmentSizeBytes: Long = 0L,
  val attachmentAesKeyB64: String? = null,
  val attachmentChunkCount: Int = 0,
  val receivedAtMs: Long,
  val attemptCount: Int = 0,
  val lastAttemptAtMs: Long = 0L,
)
