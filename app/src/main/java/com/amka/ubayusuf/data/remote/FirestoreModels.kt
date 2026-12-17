package com.amka.ubayusuf.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
  val uid: String = "",
  val firstName: String = "",
  val lastName: String = "",
  val username: String? = null,
  val photoUrl: String? = null,
  val searchFirstName: String = "",
  val searchLastName: String = "",
  val searchFullName: String = "",
  val emailHash: String = "",
  val status: String = STATUS_PENDING,
  val hideOnlineStatus: Boolean = false,
  val hideLastSeen: Boolean = false,
  val registeredAt: Timestamp? = null,
  val lastActivityAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
  val deletedAt: Timestamp? = null,
) {
  val fullName: String
    get() = "$firstName $lastName".trim()

  companion object {
    const val STATUS_PENDING = "pending"
    const val STATUS_APPROVED = "approved"
    const val STATUS_REJECTED = "rejected"
    const val STATUS_SUSPENDED = "suspended"
    const val STATUS_DELETED = "deleted"
  }
}

@Keep
@IgnoreExtraProperties
data class UserPrivateInfoDoc(
  val email: String = "",
  val phoneNumber: String = "",
  val phoneVerified: Boolean = false,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SecurityStateDoc(
  val uid: String = "",
  val bindingSeq: Long = 0L,
  val keyVersion: Long = 0L,
  val activeDeviceId: String = "",
  val previousDeviceId: String? = null,
  val accountDeleted: Boolean = false,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class DeviceBindingDoc(
  val activeDeviceId: String = "",
  val deviceLabel: String = "",
  val bindingSeq: Long = 0L,
  val previousDeviceId: String? = null,
  val boundAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class SecurityAlertDoc(
  val id: String = "",
  val type: String = "",
  val bindingSeq: Long = 0L,
  val newDeviceId: String = "",
  val newDeviceLabel: String = "",
  val acknowledged: Boolean = false,
  val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class KeyBundleDoc(
  val uid: String = "",
  val deviceId: String = "",
  val registrationId: Int = 0,
  val identityKeyPubB64: String = "",
  val signedPreKeyId: Int = 0,
  val signedPreKeyPubB64: String = "",
  val signedPreKeySigB64: String = "",
  val kyberPreKeyId: Int = 0,
  val kyberPreKeyPubB64: String = "",
  val kyberPreKeySigB64: String = "",
  val keyVersion: Int = 1,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class OneTimePreKeyDoc(
  val keyId: Int = 0,
  val keyVersion: Int = 1,
  val publicKeyB64: String = "",
  val status: String = STATUS_AVAILABLE,
  val claimedByUid: String? = null,
  val claimLeaseSeq: Long? = null,
  val createdAt: Timestamp? = null,
  val claimedAt: Timestamp? = null,
) {
  companion object {
    const val STATUS_AVAILABLE = "available"
    const val STATUS_CLAIMED = "claimed"
  }
}

@Keep
@IgnoreExtraProperties
data class PreKeyLeaseDoc(
  val senderUid: String = "",
  val activePreKeyId: Int = 0,
  val claimSeq: Long = 0L,
  val lastClaimedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class RelayMessageDoc(
  val messageId: String = "",
  val senderUid: String = "",
  val recipientUid: String = "",
  val conversationId: String = "",
  val senderDeviceId: String = "",
  val signalMsgType: Int = 2,
  val ciphertext: Blob? = null,
  val chunkCount: Int = 0,
  val status: String = STATUS_READY,
  val sentAt: Timestamp? = null,
  val expiresAtEpochMs: Long = 0L,
) {
  companion object {
    const val STATUS_READY = "ready"
    const val STATUS_UPLOADING = "uploading"
  }
}

@Keep
@IgnoreExtraProperties
data class RelayChunkDoc(
  val chunkIndex: Int = 0,
  val senderUid: String = "",
  val recipientUid: String = "",
  val data: Blob? = null,
  val expiresAtEpochMs: Long = 0L,
)

@Keep
@IgnoreExtraProperties
data class DeliveryAckDoc(
  val messageId: String = "",
  val fromUid: String = "",
  val toUid: String = "",
  val ackType: String = ACK_DELIVERED,
  val createdAt: Timestamp? = null,
) {
  companion object {
    const val ACK_DELIVERED = "delivered"
    const val ACK_READ = "read"
    const val ACK_EXPIRED_SYNC = "expired_sync"
  }
}

@Keep
@IgnoreExtraProperties
data class PresenceOnlineDoc(
  @get:com.google.firebase.firestore.PropertyName("isOnline")
  @field:com.google.firebase.firestore.PropertyName("isOnline")
  val isOnline: Boolean = false,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PresenceLastSeenDoc(
  val lastSeenAt: Timestamp? = null,
  val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TypingStateDoc(
  val senderUid: String = "",
  val recipientUid: String = "",
  @get:com.google.firebase.firestore.PropertyName("isTyping")
  @field:com.google.firebase.firestore.PropertyName("isTyping")
  val isTyping: Boolean = false,
  val updatedAt: Timestamp? = null,
)

data class FamilyMemberOverview(
  val profile: UserProfileDoc,
  val isOnline: Boolean? = null,
  val lastSeenAtMs: Long? = null,
)
