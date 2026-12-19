package com.amka.ubayusuf.core.backup

import kotlinx.serialization.Serializable

/**
 * Serializable encrypted backup manifest and typed outcomes.
 *
 * Security invariant: Signal Protocol keys/sessions/prekeys, Android Keystore key material,
 * Firebase/Google tokens, passwords, and other users' data are NEVER included in this schema.
 */
@Serializable
data class BackupManifest(
  val formatVersion: Int = BackupFormatConstants.FORMAT_VERSION,
  val dbSchemaVersion: Int = BackupFormatConstants.CURRENT_DB_SCHEMA_VERSION,
  val ownerUid: String,
  val createdAtMs: Long,
  val conversations: List<BackupConversationRecord> = emptyList(),
  val messages: List<BackupMessageRecord> = emptyList(),
  val localContacts: List<BackupLocalContactRecord> = emptyList(),
  val declinedPeerUids: List<String> = emptyList(),
  val preferences: BackupPreferencesRecord = BackupPreferencesRecord(),
  val mediaIncluded: Boolean = false,
  val mediaEntries: List<BackupMediaEntry> = emptyList(),
)

@Serializable
data class BackupConversationRecord(
  val conversationId: String,
  val peerUid: String,
  val peerNameSnapshot: String = "",
  val defaultExpiryMs: Long,
  val peerIdentityChanged: Boolean = false,
  val requestStatus: String = "none",
)

@Serializable
data class BackupMessageRecord(
  val messageId: String,
  val conversationId: String,
  val senderUid: String,
  val recipientUid: String,
  val bodyText: String,
  val mediaType: String? = null,
  val mediaRelativePath: String? = null,
  val deliveryStatus: String,
  val sentAtMs: Long,
  val expiresAtMs: Long,
  val isRead: Boolean = false,
  val signalMsgType: Int = 2,
)

@Serializable
data class BackupLocalContactRecord(
  val uid: String,
  val username: String,
  val firstName: String,
  val lastName: String,
  val photoUrl: String? = null,
  val addedAtMs: Long = 0L,
)

@Serializable
data class BackupPreferencesRecord(
  val themeMode: String = "SYSTEM",
  val language: String = "SYSTEM",
  val hideOnlineStatus: Boolean? = null,
  val hideLastSeen: Boolean? = null,
)

@Serializable
data class BackupMediaEntry(
  val relativePath: String,
  val sizeBytes: Long,
  val sha256Hex: String,
  val mimeType: String? = null,
)

data class BackupPreviewSummary(
  val ownerUid: String,
  val createdAtMs: Long,
  val conversationCount: Int,
  val messageCount: Int,
  val expiredMessagesSkipped: Int,
  val contactCount: Int,
  val mediaIncluded: Boolean,
  val mediaFileCount: Int,
  val mediaTotalBytes: Long,
)

enum class BackupErrorKind {
  PASSWORD_TOO_SHORT,
  PASSWORD_MISMATCH,
  INVALID_FORMAT,
  UNSUPPORTED_VERSION,
  WRONG_PASSWORD_OR_CORRUPTED,
  CORRUPTED_OR_TRUNCATED,
  UID_MISMATCH,
  UNSAFE_MEDIA_PATH,
  MEDIA_INTEGRITY_FAILED,
  BACKUP_NOT_FOUND,
  DRIVE_AUTH_DENIED,
  DRIVE_AUTH_FAILED,
  DRIVE_NETWORK_ERROR,
  DRIVE_QUOTA_OR_API_ERROR,
  FILE_IO_ERROR,
  UNKNOWN,
}

class BackupException(
  val kind: BackupErrorKind,
  override val message: String,
  override val cause: Throwable? = null,
) : Exception(message, cause)

object BackupFormatConstants {
  val MAGIC: ByteArray = "AMKABKP1".toByteArray(Charsets.US_ASCII)
  const val FORMAT_VERSION: Int = 1
  const val CURRENT_DB_SCHEMA_VERSION: Int = 6
  const val KDF_ID_PBKDF2_HMAC_SHA256: Byte = 1
  const val DEFAULT_PBKDF2_ITERATIONS: Int = 200_000
  const val MIN_PBKDF2_ITERATIONS: Int = 10_000
  const val MAX_PBKDF2_ITERATIONS: Int = 2_000_000
  const val DEFAULT_SALT_BYTES: Int = 32
  const val MIN_SALT_BYTES: Int = 16
  const val MAX_SALT_BYTES: Int = 64
  const val GCM_NONCE_BYTES: Int = 12
  const val GCM_TAG_BITS: Int = 128
  const val GCM_TAG_BYTES: Int = GCM_TAG_BITS / 8
  const val DEFAULT_CHUNK_SIZE_BYTES: Int = 64 * 1024
  const val MIN_CHUNK_SIZE_BYTES: Int = 1024
  const val MAX_CHUNK_SIZE_BYTES: Int = 4 * 1024 * 1024
  const val MAX_MANIFEST_BYTES: Int = 64 * 1024 * 1024
  const val MAX_MEDIA_FILE_BYTES: Long = 50L * 1024L * 1024L
  const val MAX_TOTAL_MEDIA_BYTES: Long = 2L * 1024L * 1024L * 1024L
  const val MIN_PASSWORD_LENGTH: Int = 8
  const val DRIVE_APPDATA_FILE_NAME: String = "amka-backup.enc"
  const val DRIVE_APPDATA_SCOPE: String = "https://www.googleapis.com/auth/drive.appdata"
  const val EXPORT_MIME_TYPE: String = "application/octet-stream"
}
