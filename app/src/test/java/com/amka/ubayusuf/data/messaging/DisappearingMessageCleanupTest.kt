package com.amka.ubayusuf.data.messaging

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.crypto.SignalMessagingEngine
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.local.PendingInboundEntity
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DisappearingMessageCleanupTest {

  private class InMemoryTestKeyWrapping : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        ciphertextB64 = Base64.encodeToString(plaintext, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(7, 8, 9), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  private fun offlineRemotePort(): ChatRelayRemotePort =
    object : ChatRelayRemotePort {
      override val isAvailable: Boolean = false
      override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? = null
      override suspend fun fetchAndClaimPeerPreKeyMaterial(selfUid: String, peerUid: String): PeerPreKeyMaterial =
        error("Offline")
      override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) = error("Offline")
      override suspend fun uploadChunkedRelayAttachment(payload: OutboundRelayUpload, chunks: List<ByteArray>) =
        error("Offline")
      override suspend fun downloadRelayChunks(recipientUid: String, docId: String, chunkCount: Int): List<ByteArray> =
        error("Offline")
      override suspend fun deleteRelayMessage(recipientUid: String, docId: String, chunkCount: Int) = Unit
      override suspend fun sendDeliveryAck(senderUid: String, fromUid: String, messageId: String, ackType: String) = Unit
      override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) = Unit
      override suspend fun uploadPreKeyBatch(
        selfUid: String,
        keyVersion: Int,
        batch: List<com.amka.ubayusuf.core.crypto.GeneratedPreKey>,
      ) = Unit
      override fun observeReadyRelayInbox(uid: String, onItems: (List<InboundRelayItem>) -> Unit): AutoCloseable =
        AutoCloseable {}
      override fun observeDeliveryAcks(uid: String, onAcks: (List<InboundAckItem>) -> Unit): AutoCloseable =
        AutoCloseable {}
      override suspend fun setTypingState(
        selfUid: String,
        peerUid: String,
        conversationId: String,
        isTyping: Boolean,
      ) = Unit
      override fun observePeerTyping(selfUid: String, peerUid: String, conversationId: String): Flow<Boolean> =
        flowOf(false)
    }

  @Test
  fun `expired attachment deletes local media file while keeping non-expired shared-reference and other user files`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_b02_expiry").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_b02.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val dbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val storage = LocalAttachmentStorage(context)
      val repo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(context),
          databaseProvider = dbProvider,
          signalIdentityManager = SignalIdentityManager(),
          signalEngine = SignalMessagingEngine(),
          remotePort = offlineRemotePort(),
          attachmentStorage = storage,
        )

      val aliceUid = "alice_b02_1"
      val bobUid = "bob_b02_1"
      val peerUid = "peer_carol"
      val convId = ConversationEntity.canonicalConversationId(aliceUid, peerUid)

      try {
        val expiredPath =
          storage.saveAttachmentBytes(
            uid = aliceUid,
            messageId = "msg_exp_1",
            fileName = "secret_expired.jpg",
            bytes = byteArrayOf(1, 2, 3, 4),
          )
        val freshPath =
          storage.saveAttachmentBytes(
            uid = aliceUid,
            messageId = "msg_fresh_1",
            fileName = "kept_photo.jpg",
            bytes = byteArrayOf(5, 6, 7, 8),
          )
        val sharedPath =
          storage.saveAttachmentBytes(
            uid = aliceUid,
            messageId = "msg_shared",
            fileName = "shared_doc.pdf",
            bytes = byteArrayOf(9, 10, 11, 12),
          )
        val bobPath =
          storage.saveAttachmentBytes(
            uid = bobUid,
            messageId = "msg_exp_bob",
            fileName = "bob_only.jpg",
            bytes = byteArrayOf(13, 14, 15, 16),
          )

        val aliceDb = dbProvider.getDatabaseForUser(aliceUid)
        val nowMs = 10_000L

        aliceDb.conversationDao().upsert(
          ConversationEntity(
            conversationId = convId,
            peerUid = peerUid,
            peerNameSnapshot = "Carol",
            lastMessagePreview = "Expired attachment caption",
            lastMessageAtMs = 5_000L,
            unreadCount = 2,
          )
        )

        // Expired unique attachment
        aliceDb.messageDao().upsert(
          MessageEntity(
            messageId = "msg_exp_1",
            conversationId = convId,
            senderUid = peerUid,
            recipientUid = aliceUid,
            bodyText = "Expired attachment caption",
            mediaType = "image/jpeg",
            localMediaPath = expiredPath,
            deliveryStatus = MessageEntity.STATUS_DELIVERED,
            sentAtMs = 5_000L,
            expiresAtMs = 9_000L,
            isRead = false,
          )
        )
        // Expired row referencing sharedPath + a non-expired row referencing same sharedPath
        aliceDb.messageDao().upsert(
          MessageEntity(
            messageId = "msg_exp_shared",
            conversationId = convId,
            senderUid = aliceUid,
            recipientUid = peerUid,
            bodyText = "Expired copy",
            mediaType = "application/pdf",
            localMediaPath = sharedPath,
            deliveryStatus = MessageEntity.STATUS_SENT,
            sentAtMs = 3_000L,
            expiresAtMs = 8_000L,
            isRead = true,
          )
        )
        aliceDb.messageDao().upsert(
          MessageEntity(
            messageId = "msg_fresh_shared",
            conversationId = convId,
            senderUid = aliceUid,
            recipientUid = peerUid,
            bodyText = "Active shared copy",
            mediaType = "application/pdf",
            localMediaPath = sharedPath,
            deliveryStatus = MessageEntity.STATUS_SENT,
            sentAtMs = 4_000L,
            expiresAtMs = 20_000L,
            isRead = true,
          )
        )
        // Non-expired unique attachment (oldest, wait — make it newer or check newest remaining!)
        aliceDb.messageDao().upsert(
          MessageEntity(
            messageId = "msg_fresh_1",
            conversationId = convId,
            senderUid = aliceUid,
            recipientUid = peerUid,
            bodyText = "",
            mediaType = "image/jpeg",
            localMediaPath = freshPath,
            deliveryStatus = MessageEntity.STATUS_SENT,
            sentAtMs = 4_500L,
            expiresAtMs = 25_000L,
            isRead = true,
          )
        )
        // Cross-user path guard: even if a DB row pointed at bob's path, alice's cleanup must NEVER delete bob's file.
        aliceDb.messageDao().upsert(
          MessageEntity(
            messageId = "msg_cross_user_spoof",
            conversationId = convId,
            senderUid = peerUid,
            recipientUid = aliceUid,
            bodyText = "Spoofed",
            mediaType = "image/jpeg",
            localMediaPath = bobPath,
            deliveryStatus = MessageEntity.STATUS_DELIVERED,
            sentAtMs = 2_000L,
            expiresAtMs = 7_000L,
            isRead = true,
          )
        )

        val deletedCount = repo.cleanupExpiredMessages(aliceUid, nowMs = nowMs, includeOrphanSweep = false)
        assertEquals(3, deletedCount)

        // Unique expired file and its empty message folder must be deleted.
        assertFalse("Expired attachment file must be removed from disk", File(expiredPath).exists())
        assertFalse("Empty message folder should be cleaned up", File(expiredPath).parentFile!!.exists())

        // Shared file still referenced by msg_fresh_shared and freshPath must remain intact.
        assertTrue("Shared file still referenced by remaining message must remain", File(sharedPath).exists())
        assertTrue("Non-expired message file must remain", File(freshPath).exists())

        // Cross-user file belonging to Bob must NEVER be touched by Alice's cleanup.
        assertTrue("Other user's media file must never be deleted", File(bobPath).exists())

        // Conversation preview must no longer show "Expired attachment caption"; should reflect newest remaining (msg_fresh_1).
        val updatedConv = aliceDb.conversationDao().getConversation(convId)
        assertNotNull(updatedConv)
        assertEquals("📷 kept_photo.jpg", updatedConv!!.lastMessagePreview)
        assertEquals(4_500L, updatedConv.lastMessageAtMs)
        assertEquals(0, updatedConv.unreadCount)

        dbProvider.closeAndWipe(aliceUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        storage.wipeUserMedia(bobUid)
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `conversation with no remaining messages clears lastMessagePreview and triggers on openConversation`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_b02_preview_clear").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_b02_prev.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val dbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val storage = LocalAttachmentStorage(context)
      val repo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(context),
          databaseProvider = dbProvider,
          signalIdentityManager = SignalIdentityManager(),
          signalEngine = SignalMessagingEngine(),
          remotePort = offlineRemotePort(),
          attachmentStorage = storage,
        )

      val aliceUid = "alice_b02_prev"
      val bobUid = "bob_b02_prev"
      val convId = ConversationEntity.canonicalConversationId(aliceUid, bobUid)

      try {
        val pastMs = System.currentTimeMillis() - 10_000L
        val mediaPath =
          storage.saveAttachmentBytes(
            uid = aliceUid,
            messageId = "msg_gone",
            fileName = "ephemeral.pdf",
            bytes = byteArrayOf(1, 2, 3),
          )
        val db = dbProvider.getDatabaseForUser(aliceUid)
        db.conversationDao().upsert(
          ConversationEntity(
            conversationId = convId,
            peerUid = bobUid,
            peerNameSnapshot = "Bob",
            lastMessagePreview = "Vanish soon",
            lastMessageAtMs = pastMs - 1_000L,
            unreadCount = 1,
          )
        )
        db.messageDao().upsert(
          MessageEntity(
            messageId = "msg_gone",
            conversationId = convId,
            senderUid = bobUid,
            recipientUid = aliceUid,
            bodyText = "Vanish soon",
            mediaType = "application/pdf",
            localMediaPath = mediaPath,
            deliveryStatus = MessageEntity.STATUS_DELIVERED,
            sentAtMs = pastMs - 1_000L,
            expiresAtMs = pastMs,
            isRead = false,
          )
        )

        // Opening the conversation offline triggers expiry + media + preview cleanup.
        repo.openConversation(aliceUid, bobUid, "Bob")

        assertTrue(db.messageDao().observeMessages(convId).first().isEmpty())
        assertFalse(File(mediaPath).exists())
        val conv = db.conversationDao().getConversation(convId)!!
        assertEquals("", conv.lastMessagePreview)
        assertEquals(0L, conv.lastMessageAtMs)
        assertEquals(0, conv.unreadCount)

        dbProvider.closeAndWipe(aliceUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `offline startup orphan sweep removes unreferenced files while protecting pending_inbound and active media`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_b02_orphan").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(scope = scope, produceFile = { File(tmpDir, "prefs_b02_orp.preferences_pb") })
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val dbProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val storage = LocalAttachmentStorage(context)
      val repo =
        ChatRelayRepository(
          sparkProvider = FirebaseSparkProvider(context),
          databaseProvider = dbProvider,
          signalIdentityManager = SignalIdentityManager(),
          signalEngine = SignalMessagingEngine(),
          remotePort = offlineRemotePort(),
          attachmentStorage = storage,
        )

      val aliceUid = "alice_b02_orphan"
      val otherUid = "other_b02_orphan"
      val peerUid = "peer_x"
      val convId = ConversationEntity.canonicalConversationId(aliceUid, peerUid)

      try {
        val activePath =
          storage.saveAttachmentBytes(aliceUid, "msg_active", "active.jpg", byteArrayOf(1, 2, 3))
        val orphanPath =
          storage.saveAttachmentBytes(aliceUid, "msg_orphan", "orphan.jpg", byteArrayOf(4, 5, 6))
        val pendingPath =
          storage.saveAttachmentBytes(aliceUid, "msg_pending_b01", "staged.bin", byteArrayOf(7, 8, 9))
        val otherUserOrphan =
          storage.saveAttachmentBytes(otherUid, "msg_other", "other.jpg", byteArrayOf(10, 11))

        val db = dbProvider.getDatabaseForUser(aliceUid)
        db.conversationDao().upsert(
          ConversationEntity(
            conversationId = convId,
            peerUid = peerUid,
            peerNameSnapshot = "Peer",
            lastMessagePreview = "Stale preview from older version",
            lastMessageAtMs = 1_000L,
            unreadCount = 3,
          )
        )
        db.messageDao().upsert(
          MessageEntity(
            messageId = "msg_active",
            conversationId = convId,
            senderUid = aliceUid,
            recipientUid = peerUid,
            bodyText = "Still active",
            mediaType = "image/jpeg",
            localMediaPath = activePath,
            deliveryStatus = MessageEntity.STATUS_SENT,
            sentAtMs = 2_000L,
            expiresAtMs = System.currentTimeMillis() + 60_000L,
            isRead = true,
          )
        )
        db.pendingInboundDao().insertIfAbsent(
          PendingInboundEntity(
            messageId = "msg_pending_b01",
            relayDocId = "msg_pending_b01",
            senderUid = peerUid,
            recipientUid = aliceUid,
            conversationId = convId,
            signalMsgType = 3,
            bodyText = "",
            sentAtMs = 3_000L,
            expiresAtEpochMs = System.currentTimeMillis() + 60_000L,
            expiresInMs = 60_000L,
            identityChanged = false,
            keyVersion = 1,
            hasAttachment = true,
            attachmentFileName = "staged.bin",
            attachmentMimeType = "application/octet-stream",
            attachmentSizeBytes = 3L,
            attachmentAesKeyB64 = "stubKey==",
            attachmentChunkCount = 1,
            receivedAtMs = 3_000L,
          )
        )

        // Start sync completely offline (remotePort.isAvailable == false); initial sweep must clean orphan & reconcile preview.
        repo.startSyncForUser(aliceUid, scope)
        withContext(Dispatchers.IO) {
          val deadline = System.currentTimeMillis() + 5_000L
          while (System.currentTimeMillis() < deadline && File(orphanPath).exists()) {
            delay(25L)
          }
        }
        repo.stopSync()

        assertFalse("Orphaned media file in user directory must be deleted", File(orphanPath).exists())
        assertTrue("Active message attachment must be kept", File(activePath).exists())
        assertTrue("Pending inbound file protected by B01 must be kept", File(pendingPath).exists())
        assertTrue("Other user's media directory must stay untouched", File(otherUserOrphan).exists())

        val conv = db.conversationDao().getConversation(convId)!!
        assertEquals("Still active", conv.lastMessagePreview)
        assertEquals(2_000L, conv.lastMessageAtMs)
        assertEquals(0, conv.unreadCount)

        dbProvider.closeAndWipe(aliceUid)
      } finally {
        storage.wipeUserMedia(aliceUid)
        storage.wipeUserMedia(otherUid)
        tmpDir.deleteRecursively()
      }
    }
}
