package com.amka.ubayusuf.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
  @Query("SELECT * FROM members WHERE status = 'approved' ORDER BY firstName ASC")
  fun observeApprovedMembers(): Flow<List<MemberEntity>>

  @Query("SELECT * FROM members WHERE uid = :uid LIMIT 1")
  fun observeMember(uid: String): Flow<MemberEntity?>

  @Query("SELECT * FROM members")
  suspend fun getAllMembersOnce(): List<MemberEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMembers(members: List<MemberEntity>)

  @Query("DELETE FROM members")
  suspend fun clearAll()
}

@Dao
interface ConversationDao {
  @Query("SELECT * FROM conversations ORDER BY lastMessageAtMs DESC")
  fun observeConversations(): Flow<List<ConversationEntity>>

  @Query("SELECT * FROM conversations WHERE conversationId = :conversationId LIMIT 1")
  fun observeConversation(conversationId: String): Flow<ConversationEntity?>

  @Query("SELECT * FROM conversations WHERE conversationId = :conversationId LIMIT 1")
  suspend fun getConversation(conversationId: String): ConversationEntity?

  @Query("SELECT * FROM conversations")
  suspend fun getAllConversationsOnce(): List<ConversationEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(conversation: ConversationEntity)

  @Query(
    "UPDATE conversations SET lastMessagePreview = :preview, lastMessageAtMs = :lastMessageAtMs, unreadCount = :unreadCount WHERE conversationId = :conversationId"
  )
  suspend fun updateConversationSummary(
    conversationId: String,
    preview: String,
    lastMessageAtMs: Long,
    unreadCount: Int,
  )

  @Query("UPDATE conversations SET unreadCount = 0 WHERE conversationId = :conversationId")
  suspend fun markRead(conversationId: String)

  @Query("UPDATE conversations SET peerIdentityChanged = :changed WHERE conversationId = :conversationId")
  suspend fun updateIdentityChanged(conversationId: String, changed: Boolean)

  @Query("UPDATE conversations SET defaultExpiryMs = :expiryMs WHERE conversationId = :conversationId")
  suspend fun updateDefaultExpiry(conversationId: String, expiryMs: Long)

  @Query("UPDATE conversations SET requestStatus = :requestStatus WHERE conversationId = :conversationId")
  suspend fun updateRequestStatus(conversationId: String, requestStatus: String)

  @Query("DELETE FROM conversations WHERE conversationId = :conversationId")
  suspend fun deleteById(conversationId: String)

  @Query("DELETE FROM conversations")
  suspend fun clearAll()
}

@Dao
interface MessageDao {
  @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY sentAtMs ASC")
  fun observeMessages(conversationId: String): Flow<List<MessageEntity>>

  @Query("SELECT * FROM messages WHERE messageId = :messageId LIMIT 1")
  suspend fun getMessage(messageId: String): MessageEntity?

  @Query("SELECT * FROM messages ORDER BY sentAtMs ASC")
  suspend fun getAllMessagesOnce(): List<MessageEntity>

  @Query(
    "SELECT * FROM messages WHERE conversationId = :conversationId AND senderUid != :selfUid AND isRead = 0"
  )
  suspend fun getUnreadInboundMessages(conversationId: String, selfUid: String): List<MessageEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(message: MessageEntity)

  @Query("SELECT * FROM messages WHERE deliveryStatus = :status")
  suspend fun getMessagesByStatus(status: String): List<MessageEntity>

  @Query("UPDATE messages SET deliveryStatus = :newStatus WHERE messageId = :messageId")
  suspend fun updateDeliveryStatus(messageId: String, newStatus: String)

  @Query(
    "UPDATE messages SET deliveryStatus = :newStatus WHERE messageId IN (:messageIds) AND deliveryStatus = :expectedStatus"
  )
  suspend fun updateDeliveryStatusBatch(
    messageIds: List<String>,
    expectedStatus: String,
    newStatus: String,
  ): Int

  @Query("UPDATE messages SET isRead = 1 WHERE conversationId = :conversationId AND isRead = 0")
  suspend fun markConversationMessagesRead(conversationId: String)

  @Query("SELECT * FROM messages WHERE expiresAtMs <= :nowMs")
  suspend fun getExpiredMessages(nowMs: Long): List<MessageEntity>

  @Query(
    "SELECT DISTINCT localMediaPath FROM messages WHERE localMediaPath IS NOT NULL AND localMediaPath != ''"
  )
  suspend fun getAllReferencedMediaPaths(): List<String>

  @Query("SELECT COUNT(*) FROM messages WHERE localMediaPath = :mediaPath")
  suspend fun countMessagesReferencingMedia(mediaPath: String): Int

  @Query(
    "SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY sentAtMs DESC LIMIT 1"
  )
  suspend fun getLatestMessageForConversation(conversationId: String): MessageEntity?

  @Query(
    "SELECT COUNT(*) FROM messages WHERE conversationId = :conversationId AND senderUid != :selfUid AND isRead = 0"
  )
  suspend fun countUnreadInbound(conversationId: String, selfUid: String): Int

  @Query(
    "SELECT localMediaPath FROM messages WHERE conversationId = :conversationId AND localMediaPath IS NOT NULL AND localMediaPath != ''"
  )
  suspend fun getMediaPathsForConversation(conversationId: String): List<String>

  @Query("UPDATE messages SET bodyText = :newBodyText, editedAtMs = :editedAtMs WHERE messageId = :messageId")
  suspend fun updateMessageEdited(
    messageId: String,
    newBodyText: String,
    editedAtMs: Long,
  ): Int

  @Query(
    "UPDATE messages SET isDeleted = 1, bodyText = '', mediaType = NULL, localMediaPath = NULL WHERE messageId = :messageId"
  )
  suspend fun markMessageDeleted(messageId: String): Int

  @Query("DELETE FROM messages WHERE messageId = :messageId")
  suspend fun deleteById(messageId: String): Int

  @Query("DELETE FROM messages WHERE conversationId = :conversationId")
  suspend fun deleteByConversationId(conversationId: String): Int

  @Query("DELETE FROM messages WHERE expiresAtMs <= :nowMs")
  suspend fun deleteExpired(nowMs: Long): Int

  @Query("DELETE FROM messages")
  suspend fun clearAll()
}

@Dao
interface SignalKeyDao {
  @Query("SELECT * FROM signal_identities WHERE uid = :uid LIMIT 1")
  suspend fun getIdentity(uid: String): SignalIdentityEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertIdentity(identity: SignalIdentityEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPreKeys(preKeys: List<SignalPreKeyEntity>)

  @Query("SELECT * FROM signal_prekeys WHERE uid = :uid AND keyVersion = :keyVersion ORDER BY keyId ASC")
  suspend fun getPreKeys(uid: String, keyVersion: Int): List<SignalPreKeyEntity>

  @Query("SELECT * FROM signal_prekeys WHERE uid = :uid ORDER BY keyVersion DESC, keyId ASC")
  suspend fun getAllPreKeys(uid: String): List<SignalPreKeyEntity>

  @Query("DELETE FROM signal_prekeys WHERE uid = :uid AND keyId = :keyId")
  suspend fun deletePreKeyById(uid: String, keyId: Int)

  @Query("SELECT * FROM signal_prekeys WHERE uid = :uid AND keyVersion = :keyVersion AND isUploaded = 0 ORDER BY keyId ASC")
  suspend fun getPendingUploadPreKeys(uid: String, keyVersion: Int): List<SignalPreKeyEntity>

  @Query("UPDATE signal_prekeys SET isUploaded = 1 WHERE uid = :uid AND keyVersion = :keyVersion AND keyId IN (:keyIds)")
  suspend fun markPreKeysUploaded(uid: String, keyVersion: Int, keyIds: List<Int>)

  @Query("DELETE FROM signal_prekeys WHERE uid = :uid AND keyVersion < :minKeyVersion")
  suspend fun deleteStalePreKeys(uid: String, minKeyVersion: Int)

  @Query("SELECT * FROM signal_kyber_used_base_keys WHERE uid = :uid")
  suspend fun getAllUsedKyberBaseKeys(uid: String): List<SignalKyberBaseKeyEntity>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertUsedKyberBaseKey(entity: SignalKyberBaseKeyEntity)

  @Query("DELETE FROM signal_kyber_used_base_keys WHERE uid = :uid AND kyberPreKeyId < :minKyberPreKeyId")
  suspend fun deleteStaleUsedKyberBaseKeys(uid: String, minKyberPreKeyId: Int)

  @Query("DELETE FROM signal_identities")
  suspend fun clearIdentities()

  @Query("DELETE FROM signal_prekeys")
  suspend fun clearPreKeys()
}

@Dao
interface SignalSessionDao {
  @Query("SELECT * FROM signal_sessions WHERE uid = :uid")
  suspend fun getAllSessions(uid: String): List<SignalSessionEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSession(entity: SignalSessionEntity)

  @Query("DELETE FROM signal_sessions WHERE uid = :uid AND remoteName = :remoteName AND deviceId = :deviceId")
  suspend fun deleteSession(uid: String, remoteName: String, deviceId: Int)

  @Query("DELETE FROM signal_sessions WHERE uid = :uid AND remoteName = :remoteName")
  suspend fun deleteSessionsForName(uid: String, remoteName: String)

  @Query("DELETE FROM signal_sessions")
  suspend fun clearAll()
}

@Dao
interface SignalPeerIdentityDao {
  @Query("SELECT * FROM signal_peer_identities WHERE uid = :uid")
  suspend fun getAllPeerIdentities(uid: String): List<SignalPeerIdentityEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertPeerIdentity(entity: SignalPeerIdentityEntity)

  @Query(
    "UPDATE signal_peer_identities SET identityChanged = 0, verified = :verified, updatedAtMs = :updatedAtMs WHERE uid = :uid AND remoteName = :remoteName AND deviceId = :deviceId"
  )
  suspend fun acknowledgeIdentityChange(
    uid: String,
    remoteName: String,
    deviceId: Int,
    verified: Boolean,
    updatedAtMs: Long,
  )

  @Query("DELETE FROM signal_peer_identities")
  suspend fun clearAll()
}

@Dao
interface SignalSenderKeyDao {
  @Query("SELECT * FROM signal_sender_keys WHERE uid = :uid")
  suspend fun getAllSenderKeys(uid: String): List<SignalSenderKeyEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSenderKey(entity: SignalSenderKeyEntity)

  @Query("DELETE FROM signal_sender_keys")
  suspend fun clearAll()
}

@Dao
interface SecurityEventDao {
  @Query("SELECT * FROM security_events ORDER BY bindingSeq DESC")
  fun observeAll(): Flow<List<SecurityEventEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAll(events: List<SecurityEventEntity>)

  @Query("DELETE FROM security_events")
  suspend fun clearAll()
}

@Dao
interface PendingDeletionDao {
  @Query("SELECT * FROM pending_deletions WHERE uid = :uid LIMIT 1")
  suspend fun getByUid(uid: String): PendingDeletionEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(state: PendingDeletionEntity)

  @Query("DELETE FROM pending_deletions WHERE uid = :uid")
  suspend fun deleteByUid(uid: String)
}

@Dao
interface PendingInboundDao {
  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertIfAbsent(item: PendingInboundEntity): Long

  @Query("SELECT * FROM pending_inbound WHERE messageId = :messageId LIMIT 1")
  suspend fun getById(messageId: String): PendingInboundEntity?

  @Query("SELECT * FROM pending_inbound WHERE recipientUid = :recipientUid ORDER BY receivedAtMs ASC")
  suspend fun getPendingForRecipient(recipientUid: String): List<PendingInboundEntity>

  @Query(
    "UPDATE pending_inbound SET attemptCount = :attemptCount, lastAttemptAtMs = :lastAttemptAtMs WHERE messageId = :messageId"
  )
  suspend fun recordAttempt(messageId: String, attemptCount: Int, lastAttemptAtMs: Long)

  @Query("DELETE FROM pending_inbound WHERE messageId = :messageId")
  suspend fun deleteById(messageId: String): Int

  @Query("DELETE FROM pending_inbound WHERE recipientUid = :recipientUid AND senderUid = :senderUid")
  suspend fun deleteForPeer(recipientUid: String, senderUid: String): Int

  @Query("DELETE FROM pending_inbound")
  suspend fun clearAll()
}
