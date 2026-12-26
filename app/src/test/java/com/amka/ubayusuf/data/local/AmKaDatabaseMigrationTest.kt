package com.amka.ubayusuf.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AmKaDatabaseMigrationTest {

  @get:Rule
  val helper =
    MigrationTestHelper(
      InstrumentationRegistry.getInstrumentation(),
      AmKaDatabase::class.java,
    )

  private class NoOpBackend : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        Base64.encodeToString(plaintext, Base64.NO_WRAP),
        Base64.encodeToString(byteArrayOf(1), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String) =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  private fun seedV3Database(dbName: String) {
    helper.createDatabase(dbName, 3).apply {
      execSQL(
        """
        INSERT INTO signal_identities (
          uid, deviceId, keyVersion, registrationId, identityKeyPairB64, identityKeyPubB64,
          signedPreKeyId, signedPreKeyRecordB64, kyberPreKeyId, kyberPreKeyRecordB64, createdAtMs
        ) VALUES (
          'uid_alice', 'dev_alice_1', 2, 4242, 'idPairB64==', 'idPubB64==',
          7, 'spkRecB64==', 99, 'kyberRecB64==', 1700000001000
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO signal_prekeys (uid, keyVersion, keyId, recordB64, isUploaded)
        VALUES ('uid_alice', 2, 101, 'otkRec101==', 1)
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO signal_sessions (uid, remoteName, deviceId, recordB64, updatedAtMs)
        VALUES ('uid_alice', 'uid_bob', 1, 'sessionRecB64==', 1700000002000)
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO conversations (
          conversationId, peerUid, peerNameSnapshot, lastMessagePreview,
          lastMessageAtMs, unreadCount, peerIdentityChanged, defaultExpiryMs
        ) VALUES (
          'uid_alice_uid_bob', 'uid_bob', 'Bob Karim', 'Salam alaikum',
          1700000003000, 1, 0, 604800000
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO messages (
          messageId, conversationId, senderUid, recipientUid, bodyText,
          mediaType, localMediaPath, deliveryStatus, sentAtMs, expiresAtMs, isRead, signalMsgType
        ) VALUES (
          'msg_1', 'uid_alice_uid_bob', 'uid_bob', 'uid_alice', 'Salam alaikum',
          'image/jpeg', '/data/vault/img_1.jpg', 'delivered', 1700000003000, 1700604803000, 0, 3
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO pending_deletions (uid, phase, knownPeerUidsCsv, startedAtMs, lastError)
        VALUES ('uid_alice', 'TOMBSTONE_PENDING', 'uid_bob,uid_carol', 1700000004000, 'network timeout')
        """.trimIndent()
      )
      close()
    }
  }

  private fun seedV4Database(dbName: String) {
    helper.createDatabase(dbName, 4).apply {
      execSQL(
        """
        INSERT INTO signal_identities (
          uid, deviceId, keyVersion, registrationId, identityKeyPairB64, identityKeyPubB64,
          signedPreKeyId, signedPreKeyRecordB64, kyberPreKeyId, kyberPreKeyRecordB64, createdAtMs
        ) VALUES (
          'uid_alice', 'dev_alice_1', 2, 4242, 'idPairB64==', 'idPubB64==',
          7, 'spkRecB64==', 99, 'kyberRecB64==', 1700000001000
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO signal_prekeys (uid, keyVersion, keyId, recordB64, isUploaded)
        VALUES ('uid_alice', 2, 101, 'otkRec101==', 1)
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO signal_sessions (uid, remoteName, deviceId, recordB64, updatedAtMs)
        VALUES ('uid_alice', 'uid_bob', 1, 'sessionRecB64==', 1700000002000)
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO conversations (
          conversationId, peerUid, peerNameSnapshot, lastMessagePreview,
          lastMessageAtMs, unreadCount, peerIdentityChanged, defaultExpiryMs
        ) VALUES (
          'uid_alice_uid_bob', 'uid_bob', 'Bob Karim', 'Salam alaikum',
          1700000003000, 1, 0, 604800000
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO messages (
          messageId, conversationId, senderUid, recipientUid, bodyText,
          mediaType, localMediaPath, deliveryStatus, sentAtMs, expiresAtMs, isRead, signalMsgType
        ) VALUES (
          'msg_1', 'uid_alice_uid_bob', 'uid_bob', 'uid_alice', 'Salam alaikum',
          'image/jpeg', '/data/vault/img_1.jpg', 'delivered', 1700000003000, 1700604803000, 0, 3
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO pending_deletions (uid, phase, knownPeerUidsCsv, startedAtMs, lastError)
        VALUES ('uid_alice', 'TOMBSTONE_PENDING', 'uid_bob,uid_carol', 1700000004000, 'network timeout')
        """.trimIndent()
      )
      close()
    }
  }

  private fun seedV5Database(dbName: String) {
    helper.createDatabase(dbName, 5).apply {
      execSQL(
        """
        INSERT INTO signal_identities (
          uid, deviceId, keyVersion, registrationId, identityKeyPairB64, identityKeyPubB64,
          signedPreKeyId, signedPreKeyRecordB64, kyberPreKeyId, kyberPreKeyRecordB64, createdAtMs
        ) VALUES (
          'uid_alice', 'dev_alice_1', 2, 4242, 'idPairB64==', 'idPubB64==',
          7, 'spkRecB64==', 99, 'kyberRecB64==', 1700000001000
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO signal_prekeys (uid, keyVersion, keyId, recordB64, isUploaded)
        VALUES ('uid_alice', 2, 101, 'otkRec101==', 1)
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO signal_sessions (uid, remoteName, deviceId, recordB64, updatedAtMs)
        VALUES ('uid_alice', 'uid_bob', 1, 'sessionRecB64==', 1700000002000)
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO conversations (
          conversationId, peerUid, peerNameSnapshot, lastMessagePreview,
          lastMessageAtMs, unreadCount, peerIdentityChanged, defaultExpiryMs
        ) VALUES (
          'uid_alice_uid_bob', 'uid_bob', 'Bob Karim', 'Salam alaikum',
          1700000003000, 1, 0, 604800000
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO messages (
          messageId, conversationId, senderUid, recipientUid, bodyText,
          mediaType, localMediaPath, deliveryStatus, sentAtMs, expiresAtMs, isRead, signalMsgType
        ) VALUES (
          'msg_1', 'uid_alice_uid_bob', 'uid_bob', 'uid_alice', 'Salam alaikum',
          'image/jpeg', '/data/vault/img_1.jpg', 'delivered', 1700000003000, 1700604803000, 0, 3
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO pending_deletions (uid, phase, knownPeerUidsCsv, startedAtMs, lastError)
        VALUES ('uid_alice', 'TOMBSTONE_PENDING', 'uid_bob,uid_carol', 1700000004000, 'network timeout')
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO pending_inbound (
          messageId, relayDocId, senderUid, recipientUid, conversationId, signalMsgType,
          bodyText, sentAtMs, expiresAtEpochMs, expiresInMs, identityChanged, keyVersion,
          hasAttachment, attachmentFileName, attachmentMimeType, attachmentSizeBytes,
          attachmentAesKeyB64, attachmentChunkCount, receivedAtMs, attemptCount, lastAttemptAtMs
        ) VALUES (
          'pending_v5', 'pending_v5', 'uid_bob', 'uid_alice', 'uid_alice_uid_bob', 3,
          'Staged v5 payload', 1700000005000, 1700604805000, 604800000, 0, 2,
          0, NULL, NULL, 0, NULL, 0, 1700000005100, 1, 1700000005200
        )
        """.trimIndent()
      )
      close()
    }
  }

  @Test
  fun `migrate 3 to 4 validates schema and preserves all key tables and rows`() = runTest {
    val dbName = "migration_test_3_4.db"
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.deleteDatabase(dbName)

    seedV3Database(dbName)

    helper.runMigrationsAndValidate(dbName, 4, true, MIGRATION_3_4).close()

    val migratedDb =
      Room.databaseBuilder(context, AmKaDatabase::class.java, dbName)
        .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
        .allowMainThreadQueries()
        .build()

    try {
      val identity = migratedDb.signalKeyDao().getIdentity("uid_alice")
      assertNotNull(identity)
      assertEquals("dev_alice_1", identity?.deviceId)
      assertEquals(4242, identity?.registrationId)
      assertEquals("idPubB64==", identity?.identityKeyPubB64)

      val preKeys = migratedDb.signalKeyDao().getPreKeys("uid_alice", 2)
      assertEquals(1, preKeys.size)
      assertEquals(101, preKeys.single().keyId)
      assertEquals("otkRec101==", preKeys.single().recordB64)

      val sessions = migratedDb.signalSessionDao().getAllSessions("uid_alice")
      assertEquals(1, sessions.size)
      assertEquals("uid_bob", sessions.single().remoteName)
      assertEquals(1, sessions.single().deviceId)
      assertEquals("sessionRecB64==", sessions.single().recordB64)

      val conversations = migratedDb.conversationDao().observeConversations().first()
      assertEquals(1, conversations.size)
      assertEquals("uid_alice_uid_bob", conversations.single().conversationId)
      assertEquals("Bob Karim", conversations.single().peerNameSnapshot)
      assertEquals(1, conversations.single().unreadCount)
      assertEquals(ConversationEntity.REQUEST_NONE, conversations.single().requestStatus)

      val messages = migratedDb.messageDao().observeMessages("uid_alice_uid_bob").first()
      assertEquals(1, messages.size)
      assertEquals("msg_1", messages.single().messageId)
      assertEquals("Salam alaikum", messages.single().bodyText)
      assertEquals("image/jpeg", messages.single().mediaType)
      assertEquals("/data/vault/img_1.jpg", messages.single().localMediaPath)

      val pendingDeletion = migratedDb.pendingDeletionDao().getByUid("uid_alice")
      assertNotNull(pendingDeletion)
      assertEquals("TOMBSTONE_PENDING", pendingDeletion?.phase)
      assertEquals("uid_bob,uid_carol", pendingDeletion?.knownPeerUidsCsv)
    } finally {
      migratedDb.close()
      context.deleteDatabase(dbName)
    }
  }

  @Test
  fun `migrate 4 to 5 validates schema creates pending_inbound and preserves existing rows`() =
    runTest {
      val dbName = "migration_test_4_5.db"
      val context = ApplicationProvider.getApplicationContext<Context>()
      context.deleteDatabase(dbName)

      seedV4Database(dbName)

      helper.runMigrationsAndValidate(dbName, 5, true, MIGRATION_4_5).close()

      val migratedDb =
        Room.databaseBuilder(context, AmKaDatabase::class.java, dbName)
          .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
          .allowMainThreadQueries()
          .build()

      try {
        assertEquals(7, migratedDb.openHelper.readableDatabase.version)
        assertNotNull(migratedDb.signalKeyDao().getIdentity("uid_alice"))
        assertEquals(1, migratedDb.messageDao().observeMessages("uid_alice_uid_bob").first().size)
        assertNotNull(migratedDb.pendingDeletionDao().getByUid("uid_alice"))

        // Verify pending_inbound supports insert, lookup, attempt tracking, and delete
        val pending =
          PendingInboundEntity(
            messageId = "pending_1",
            relayDocId = "pending_1",
            senderUid = "uid_bob",
            recipientUid = "uid_alice",
            conversationId = "uid_alice_uid_bob",
            signalMsgType = 3,
            bodyText = "Photo caption",
            sentAtMs = 1700000005000L,
            expiresAtEpochMs = 1700604805000L,
            expiresInMs = 604800000L,
            identityChanged = false,
            keyVersion = 2,
            hasAttachment = true,
            attachmentFileName = "pic.jpg",
            attachmentMimeType = "image/jpeg",
            attachmentSizeBytes = 1024L,
            attachmentAesKeyB64 = "aesKeyStub==",
            attachmentChunkCount = 2,
            receivedAtMs = 1700000005100L,
            attemptCount = 0,
            lastAttemptAtMs = 0L,
          )
        migratedDb.pendingInboundDao().insertIfAbsent(pending)
        migratedDb.pendingInboundDao().recordAttempt("pending_1", attemptCount = 2, lastAttemptAtMs = 1700000006000L)

        val stored = migratedDb.pendingInboundDao().getById("pending_1")
        assertNotNull(stored)
        assertEquals("pic.jpg", stored?.attachmentFileName)
        assertEquals(2, stored?.attemptCount)
        assertEquals(1700000006000L, stored?.lastAttemptAtMs)

        migratedDb.pendingInboundDao().deleteById("pending_1")
        assertNull(migratedDb.pendingInboundDao().getById("pending_1"))
      } finally {
        migratedDb.close()
        context.deleteDatabase(dbName)
      }
    }

  @Test
  fun `migrate 5 to 6 validates schema adds requestStatus and preserves existing rows`() =
    runTest {
      val dbName = "migration_test_5_6.db"
      val context = ApplicationProvider.getApplicationContext<Context>()
      context.deleteDatabase(dbName)

      seedV5Database(dbName)

      helper.runMigrationsAndValidate(dbName, 6, true, MIGRATION_5_6).close()

      val migratedDb =
        Room.databaseBuilder(context, AmKaDatabase::class.java, dbName)
          .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
          .allowMainThreadQueries()
          .build()

      try {
        assertEquals(7, migratedDb.openHelper.readableDatabase.version)
        val convs = migratedDb.conversationDao().observeConversations().first()
        assertEquals(1, convs.size)
        assertEquals("uid_alice_uid_bob", convs.single().conversationId)
        assertEquals("Bob Karim", convs.single().peerNameSnapshot)
        assertEquals(ConversationEntity.REQUEST_NONE, convs.single().requestStatus)

        assertNotNull(migratedDb.signalKeyDao().getIdentity("uid_alice"))
        assertEquals(1, migratedDb.signalKeyDao().getPreKeys("uid_alice", 2).size)
        assertEquals(1, migratedDb.signalSessionDao().getAllSessions("uid_alice").size)
        assertEquals(1, migratedDb.messageDao().observeMessages("uid_alice_uid_bob").first().size)
        assertNotNull(migratedDb.pendingDeletionDao().getByUid("uid_alice"))
        val pendingInbound = migratedDb.pendingInboundDao().getById("pending_v5")
        assertNotNull(pendingInbound)
        assertEquals("Staged v5 payload", pendingInbound?.bodyText)
      } finally {
        migratedDb.close()
        context.deleteDatabase(dbName)
      }
    }

  private fun seedV6Database(dbName: String) {
    helper.createDatabase(dbName, 6).apply {
      execSQL(
        """
        INSERT INTO conversations (
          conversationId, peerUid, peerNameSnapshot, lastMessagePreview,
          lastMessageAtMs, unreadCount, peerIdentityChanged, defaultExpiryMs, requestStatus
        ) VALUES (
          'uid_alice_uid_bob', 'uid_bob', 'Bob Karim', 'Salam alaikum',
          1700000003000, 1, 0, 604800000, 'none'
        )
        """.trimIndent()
      )
      execSQL(
        """
        INSERT INTO messages (
          messageId, conversationId, senderUid, recipientUid, bodyText,
          mediaType, localMediaPath, deliveryStatus, sentAtMs, expiresAtMs, isRead, signalMsgType
        ) VALUES (
          'msg_v6', 'uid_alice_uid_bob', 'uid_bob', 'uid_alice', 'Original v6 message',
          'image/jpeg', '/data/vault/img_v6.jpg', 'delivered', 1700000003000, 1700604803000, 0, 3
        )
        """.trimIndent()
      )
      close()
    }
  }

  @Test
  fun `migrate 6 to 7 validates schema adds editedAtMs and isDeleted and preserves existing rows`() =
    runTest {
      val dbName = "migration_test_6_7.db"
      val context = ApplicationProvider.getApplicationContext<Context>()
      context.deleteDatabase(dbName)

      seedV6Database(dbName)

      helper.runMigrationsAndValidate(dbName, 7, true, MIGRATION_6_7).close()

      val migratedDb =
        Room.databaseBuilder(context, AmKaDatabase::class.java, dbName)
          .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
          .allowMainThreadQueries()
          .build()

      try {
        assertEquals(7, migratedDb.openHelper.readableDatabase.version)
        val msg = migratedDb.messageDao().getMessage("msg_v6")
        assertNotNull(msg)
        assertEquals("Original v6 message", msg?.bodyText)
        assertEquals("image/jpeg", msg?.mediaType)
        assertEquals("/data/vault/img_v6.jpg", msg?.localMediaPath)
        assertNull(msg?.editedAtMs)
        assertEquals(0, msg?.isDeleted)
        val convs = migratedDb.conversationDao().observeConversations().first()
        assertEquals(1, convs.size)
        assertEquals("Bob Karim", convs.single().peerNameSnapshot)
      } finally {
        migratedDb.close()
        context.deleteDatabase(dbName)
      }
    }

  @Test
  fun `AmKaDatabaseProvider opens existing v3 vault at v6 via MIGRATION_3_4 MIGRATION_4_5 and MIGRATION_5_6 without data loss`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val uid = "uid_alice"
      val dbName = AmKaDatabaseProvider.dbNameForUid(uid)
      context.deleteDatabase(dbName)

      seedV3Database(dbName)

      val tmpDir = createTempDirectory("amka_migration_provider").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val dataStore =
        PreferenceDataStoreFactory.create(
          scope = scope,
          produceFile = { File(tmpDir, "prefs.preferences_pb") },
        )
      val prefsRepo = UserPreferencesRepository(dataStore)
      val keyManager = KeystoreVaultKeyManager(prefsRepo, NoOpBackend())
      val provider =
        AmKaDatabaseProvider(
          context = context,
          keyManager = keyManager,
          testHelperFactory = FrameworkSQLiteOpenHelperFactory(),
        )

      try {
        val db = provider.getDatabaseForUser(uid)
        assertEquals(7, db.openHelper.readableDatabase.version)
        assertNotNull(db.signalKeyDao().getIdentity(uid))
        assertEquals(1, db.signalSessionDao().getAllSessions(uid).size)
        val convs = db.conversationDao().observeConversations().first()
        assertEquals(1, convs.size)
        assertEquals(ConversationEntity.REQUEST_NONE, convs.single().requestStatus)
        assertEquals(1, db.messageDao().observeMessages("uid_alice_uid_bob").first().size)
        assertNotNull(db.pendingDeletionDao().getByUid(uid))
        assertTrue(db.pendingInboundDao().getPendingForRecipient(uid).isEmpty())
      } finally {
        provider.closeAndWipe(uid)
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `opening v3 database without MIGRATION_3_4 throws instead of wiping data`() {
    val dbName = "migration_missing_throws.db"
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.deleteDatabase(dbName)

    seedV3Database(dbName)

    val unmigratedDb =
      Room.databaseBuilder(context, AmKaDatabase::class.java, dbName)
        .allowMainThreadQueries()
        .build()

    try {
      val error = assertThrows(IllegalStateException::class.java) {
        unmigratedDb.openHelper.writableDatabase
      }
      val msg = error.message.orEmpty()
      assertTrue(
        msg.contains("Migration didn't properly handle") ||
          msg.contains("was required but not found")
      )
    } finally {
      runCatching { unmigratedDb.close() }
      context.deleteDatabase(dbName)
    }
  }
}
