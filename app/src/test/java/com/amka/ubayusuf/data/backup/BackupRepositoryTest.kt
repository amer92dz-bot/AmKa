package com.amka.ubayusuf.data.backup

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.backup.BackupCrypto
import com.amka.ubayusuf.core.backup.BackupErrorKind
import com.amka.ubayusuf.core.backup.BackupException
import com.amka.ubayusuf.core.backup.BackupFormatConstants
import com.amka.ubayusuf.core.backup.BackupManifest
import com.amka.ubayusuf.core.backup.BackupMediaEntry
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.local.SecurityEventEntity
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalPeerIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.local.SignalSessionEntity
import com.amka.ubayusuf.data.messaging.LocalAttachmentStorage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BackupRepositoryTest {

  private class NoOpKeyWrapping : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        Base64.encodeToString(plaintext, Base64.NO_WRAP),
        Base64.encodeToString(byteArrayOf(1, 2, 3), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String) =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  private class FakeDriveAppDataClient : DriveAppDataPort {
    val files = linkedMapOf<String, Pair<DriveBackupMetadata, ByteArray>>()
    var failNextUpload: Boolean = false
    var nextId = 1

    override suspend fun listBackups(accessToken: String): List<DriveBackupMetadata> =
      files.values.map { it.first }.reversed()

    override suspend fun uploadNewBackupAndPruneOld(
      accessToken: String,
      sourceFile: File,
      onProgress: (Long, Long) -> Unit,
    ): DriveBackupMetadata {
      if (failNextUpload) {
        throw BackupException(BackupErrorKind.DRIVE_NETWORK_ERROR, "Simulated network outage")
      }
      val existingIds = files.keys.toList()
      val bytes = sourceFile.readBytes()
      val id = "drive_file_${nextId++}"
      val meta =
        DriveBackupMetadata(
          fileId = id,
          name = BackupFormatConstants.DRIVE_APPDATA_FILE_NAME,
          sizeBytes = bytes.size.toLong(),
          modifiedTimeIso = "2026-12-19T12:00:00Z",
        )
      files[id] = meta to bytes
      existingIds.forEach { files.remove(it) }
      onProgress(bytes.size.toLong(), bytes.size.toLong())
      return meta
    }

    override suspend fun downloadBackup(
      accessToken: String,
      fileId: String,
      targetFile: File,
      onProgress: (Long, Long) -> Unit,
    ) {
      val pair =
        files[fileId]
          ?: throw BackupException(BackupErrorKind.BACKUP_NOT_FOUND, "Not found")
      targetFile.parentFile?.mkdirs()
      targetFile.writeBytes(pair.second)
      onProgress(pair.second.size.toLong(), pair.second.size.toLong())
    }

    override suspend fun deleteBackup(accessToken: String, fileId: String) {
      files.remove(fileId)
    }
  }

  private data class TestEnv(
    val context: Context,
    val tmpDir: File,
    val prefsRepo: UserPreferencesRepository,
    val dbProvider: AmKaDatabaseProvider,
    val storage: LocalAttachmentStorage,
    val fakeDrive: FakeDriveAppDataClient,
    var nowMs: Long,
    val repo: BackupRepository,
  )

  private fun createEnv(testScope: TestScope): TestEnv {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val tmpDir = createTempDirectory("amka_backup_test").toFile()
    val dataStore =
      PreferenceDataStoreFactory.create(
        scope = testScope,
        produceFile = { File(tmpDir, "backup_prefs.preferences_pb") },
      )
    val prefsRepo = UserPreferencesRepository(dataStore)
    val keyManager = KeystoreVaultKeyManager(prefsRepo, NoOpKeyWrapping())
    val dbProvider =
      AmKaDatabaseProvider(
        context = context,
        keyManager = keyManager,
        testHelperFactory = FrameworkSQLiteOpenHelperFactory(),
      )
    val storage = LocalAttachmentStorage(context)
    val fakeDrive = FakeDriveAppDataClient()
    var envRef: TestEnv? = null
    val initialNow = 1_800_000_000_000L
    val repo =
      BackupRepository(
        appContext = context,
        databaseProvider = dbProvider,
        prefsRepo = prefsRepo,
        attachmentStorage = storage,
        driveClient = fakeDrive,
        clockMs = { envRef?.nowMs ?: initialNow },
        pbkdf2Iterations = BackupFormatConstants.MIN_PBKDF2_ITERATIONS,
        chunkSizeBytes = 2048,
      )
    return TestEnv(context, tmpDir, prefsRepo, dbProvider, storage, fakeDrive, initialNow, repo).also {
      envRef = it
    }
  }

  @Test
  fun `backup and restore roundtrip preserves chats messages requestStatus contacts prefs and media while excluding signal keys`() =
    runTest {
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val env = createEnv(scope)
      val uid = "user_alice"
      val otherUid = "user_bob"
      val db = env.dbProvider.getDatabaseForUser(uid)

      // Seed Signal secrets & sensitive tables that MUST NEVER be exported
      db.signalKeyDao().upsertIdentity(
        SignalIdentityEntity(
          uid = uid,
          deviceId = "dev_alice_1",
          keyVersion = 1,
          registrationId = 1001,
          identityKeyPairB64 = "SUPER_SECRET_IDENTITY_KEYPAIR",
          identityKeyPubB64 = "PUB_KEY",
          signedPreKeyId = 1,
          signedPreKeyRecordB64 = "SECRET_SIGNED_PREKEY",
          kyberPreKeyId = 1,
          kyberPreKeyRecordB64 = "SECRET_KYBER_PREKEY",
          createdAtMs = env.nowMs,
        )
      )
      db.signalKeyDao().upsertPreKeys(
        listOf(SignalPreKeyEntity(uid, 1, 10, "SECRET_OTK_10", true))
      )
      db.signalSessionDao().upsertSession(
        SignalSessionEntity(uid, "peer_1", 1, "SECRET_SESSION_RECORD", env.nowMs)
      )
      db.signalPeerIdentityDao().upsertPeerIdentity(
        SignalPeerIdentityEntity(uid, "peer_1", 1, "PEER_KEY", false, true, env.nowMs)
      )
      db.securityEventDao().upsertAll(
        listOf(SecurityEventEntity("alert_1", "new_device_login", 1, "dev_1", "Phone", false, env.nowMs))
      )

      // Seed media for BOTH Alice and Bob (Bob's file MUST NOT leak into Alice's backup)
      val photoBytes = byteArrayOf(10, 20, 30, 40, 50, 60, 70)
      val alicePhotoPath = env.storage.saveAttachmentBytes(uid, "msg_2", "family.jpg", photoBytes)
      env.storage.saveAttachmentBytes(otherUid, "msg_other", "bob_secret.pdf", byteArrayOf(9, 9, 9))

      // Seed conversations (one normal, one incoming pending request)
      val conv1 =
        ConversationEntity(
          conversationId = "c_alice_carol",
          peerUid = "carol",
          peerNameSnapshot = "Carol",
          lastMessagePreview = "Old",
          lastMessageAtMs = env.nowMs - 5_000L,
          unreadCount = 0,
          defaultExpiryMs = 86_400_000L,
          requestStatus = ConversationEntity.REQUEST_NONE,
        )
      val conv2 =
        ConversationEntity(
          conversationId = "c_alice_dave",
          peerUid = "dave",
          peerNameSnapshot = "Dave",
          requestStatus = ConversationEntity.REQUEST_INCOMING_PENDING,
        )
      db.conversationDao().upsert(conv1)
      db.conversationDao().upsert(conv2)

      // Active text message, active photo message (unread inbound), and EXPIRED message
      db.messageDao().upsert(
        MessageEntity(
          messageId = "msg_1",
          conversationId = conv1.conversationId,
          senderUid = uid,
          recipientUid = "carol",
          bodyText = "Salam Carol",
          deliveryStatus = MessageEntity.STATUS_READ,
          sentAtMs = env.nowMs - 4_000L,
          expiresAtMs = env.nowMs + 60_000L,
          isRead = true,
        )
      )
      db.messageDao().upsert(
        MessageEntity(
          messageId = "msg_2",
          conversationId = conv1.conversationId,
          senderUid = "carol",
          recipientUid = uid,
          bodyText = "",
          mediaType = "image/jpeg",
          localMediaPath = alicePhotoPath,
          deliveryStatus = MessageEntity.STATUS_DELIVERED,
          sentAtMs = env.nowMs - 2_000L,
          expiresAtMs = env.nowMs + 60_000L,
          isRead = false,
        )
      )
      db.messageDao().upsert(
        MessageEntity(
          messageId = "msg_expired",
          conversationId = conv1.conversationId,
          senderUid = "carol",
          recipientUid = uid,
          bodyText = "Should expire",
          deliveryStatus = MessageEntity.STATUS_DELIVERED,
          sentAtMs = env.nowMs - 10_000L,
          expiresAtMs = env.nowMs - 1_000L,
          isRead = false,
        )
      )
      db.messageDao().upsert(
        MessageEntity(
          messageId = "msg_req",
          conversationId = conv2.conversationId,
          senderUid = "dave",
          recipientUid = uid,
          bodyText = "Hi Alice",
          deliveryStatus = MessageEntity.STATUS_DELIVERED,
          sentAtMs = env.nowMs - 1_000L,
          expiresAtMs = env.nowMs + 60_000L,
          isRead = false,
        )
      )

      env.prefsRepo.upsertLocalContact(
        uid,
        LocalContact(uid = "carol", username = "carol_k", firstName = "Carol", lastName = "Karim"),
      )
      env.prefsRepo.addDeclinedPeerUid(uid, "spammer_uid")
      env.prefsRepo.setThemeMode(ThemeMode.DARK)
      env.prefsRepo.setLanguage(AppLanguage.ARABIC)

      val password = "BackupPassword#2026".toCharArray()
      val created =
        env.repo.backupToGoogleDrive(
          uid = uid,
          password = password,
          includeMedia = true,
          hideOnlineStatus = true,
          hideLastSeen = false,
          accessToken = "fake-token",
        )
      assertEquals(2, created.summary.conversationCount)
      assertEquals(3, created.summary.messageCount) // expired skipped
      assertEquals(1, created.summary.expiredMessagesSkipped)
      assertEquals(1, created.summary.contactCount)
      assertEquals(1, created.summary.mediaFileCount)

      // Verify NO Signal secrets or Bob's media exist inside the decrypted backup payload
      val (_, encBytes) = env.fakeDrive.files.values.first()
      val plainOut = ByteArrayOutputStream()
      BackupCrypto.decryptStream(
        ByteArrayInputStream(encBytes),
        plainOut,
        password,
      )
      val plainText = plainOut.toByteArray().toString(Charsets.UTF_8)
      assertFalse(plainText.contains("SUPER_SECRET_IDENTITY_KEYPAIR"))
      assertFalse(plainText.contains("SECRET_SIGNED_PREKEY"))
      assertFalse(plainText.contains("SECRET_KYBER_PREKEY"))
      assertFalse(plainText.contains("SECRET_OTK_10"))
      assertFalse(plainText.contains("SECRET_SESSION_RECORD"))
      assertFalse(plainText.contains("bob_secret.pdf"))
      assertFalse(plainText.contains("alert_1"))

      // Simulate fresh install / wiped local vault for Alice (no Signal identity!)
      env.dbProvider.closeAndWipe(uid)
      env.storage.wipeUserMedia(uid)
      env.prefsRepo.clearLocalContacts(uid)
      env.prefsRepo.setThemeMode(ThemeMode.LIGHT)
      env.prefsRepo.setLanguage(AppLanguage.ENGLISH)

      // Download & inspect via Drive port
      val (_, downloadedFile) = env.repo.downloadDriveBackupToManagedFile("fake-token")
      val preview = env.repo.inspectEncryptedBackupFile(uid, password, downloadedFile)
      assertEquals(2, preview.conversationCount)
      assertEquals(3, preview.messageCount)
      assertEquals(1, preview.mediaFileCount)

      // Restore atomically
      val restoreResult = env.repo.restoreFromEncryptedFile(uid, password, downloadedFile)
      assertTrue(restoreResult.needsLocalIdentityRecovery)
      assertEquals(true to false, restoreResult.privacySettings)

      val restoredDb = env.dbProvider.getDatabaseForUser(uid)
      assertNull(restoredDb.signalKeyDao().getIdentity(uid))
      val restoredConvs = restoredDb.conversationDao().getAllConversationsOnce().associateBy { it.conversationId }
      assertEquals(2, restoredConvs.size)
      assertEquals(ConversationEntity.REQUEST_INCOMING_PENDING, restoredConvs[conv2.conversationId]?.requestStatus)
      assertEquals(1, restoredConvs[conv1.conversationId]?.unreadCount)
      assertTrue(restoredConvs[conv1.conversationId]?.lastMessagePreview?.contains("family.jpg") == true)

      val restoredMessages = restoredDb.messageDao().getAllMessagesOnce()
      assertEquals(3, restoredMessages.size)
      assertNull(restoredMessages.firstOrNull { it.messageId == "msg_expired" })

      val restoredPhotoMsg = restoredMessages.first { it.messageId == "msg_2" }
      assertNotNull(restoredPhotoMsg.localMediaPath)
      val restoredPhotoFile = File(restoredPhotoMsg.localMediaPath!!)
      assertTrue(restoredPhotoFile.exists())
      assertArrayEquals(photoBytes, restoredPhotoFile.readBytes())

      assertEquals(listOf("carol"), env.prefsRepo.getLocalContacts(uid).map { it.uid })
      assertEquals(setOf("spammer_uid"), env.prefsRepo.getDeclinedPeerUids(uid))
      val restoredPrefs = env.prefsRepo.preferences.first()
      assertEquals(ThemeMode.DARK, restoredPrefs.themeMode)
      assertEquals(AppLanguage.ARABIC, restoredPrefs.language)
    }

  @Test
  fun `includeMedia false omits media files and clears restored localMediaPath`() = runTest {
    val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
    val env = createEnv(scope)
    val uid = "user_text_only"
    val db = env.dbProvider.getDatabaseForUser(uid)
    val photoPath = env.storage.saveAttachmentBytes(uid, "m1", "pic.png", byteArrayOf(1, 2, 3, 4))

    db.conversationDao().upsert(ConversationEntity("c1", "peer1", "Peer"))
    db.messageDao().upsert(
      MessageEntity(
        messageId = "m1",
        conversationId = "c1",
        senderUid = uid,
        recipientUid = "peer1",
        bodyText = "Photo caption",
        mediaType = "image/png",
        localMediaPath = photoPath,
        deliveryStatus = MessageEntity.STATUS_SENT,
        sentAtMs = env.nowMs,
        expiresAtMs = env.nowMs + 60_000L,
      )
    )

    val outFile = File(env.tmpDir, "text_only.enc")
    val password = "ValidPassword88".toCharArray()
    val created = env.repo.createEncryptedBackupToFile(uid, password, false, null, null, outFile)
    assertFalse(created.summary.mediaIncluded)
    assertEquals(0, created.summary.mediaFileCount)

    env.repo.restoreFromEncryptedFile(uid, password, outFile)
    val restoredMsg = env.dbProvider.getDatabaseForUser(uid).messageDao().getMessage("m1")
    assertNotNull(restoredMsg)
    assertNull(restoredMsg?.localMediaPath)
  }

  @Test
  fun `uid mismatch and wrong password leave existing data untouched`() = runTest {
    val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
    val env = createEnv(scope)
    val alice = "uid_alice"
    val bob = "uid_bob"
    val password = "SharedPassword12".toCharArray()

    // Seed Bob's DB with data we must protect
    val bobDb = env.dbProvider.getDatabaseForUser(bob)
    bobDb.conversationDao().upsert(ConversationEntity("bob_conv", "carol", "Carol"))
    bobDb.messageDao().upsert(
      MessageEntity("bob_msg", "bob_conv", bob, "carol", "Keep me safe", null, null, MessageEntity.STATUS_SENT, env.nowMs, env.nowMs + 60_000L)
    )

    // Create Alice's backup
    val aliceDb = env.dbProvider.getDatabaseForUser(alice)
    aliceDb.conversationDao().upsert(ConversationEntity("alice_conv", "dave", "Dave"))
    val aliceBackup = File(env.tmpDir, "alice.enc")
    env.repo.createEncryptedBackupToFile(alice, password, false, null, null, aliceBackup)

    // Attempt UID mismatch restore into Bob
    try {
      env.repo.restoreFromEncryptedFile(bob, password, aliceBackup)
      fail("Expected BackupException(UID_MISMATCH)")
    } catch (e: BackupException) {
      assertEquals(BackupErrorKind.UID_MISMATCH, e.kind)
    }

    // Attempt wrong password restore into Alice
    try {
      env.repo.restoreFromEncryptedFile(alice, "WrongPass999!".toCharArray(), aliceBackup)
      fail("Expected BackupException(WRONG_PASSWORD_OR_CORRUPTED)")
    } catch (e: BackupException) {
      assertEquals(BackupErrorKind.WRONG_PASSWORD_OR_CORRUPTED, e.kind)
    }

    // Confirm Bob's DB was untouched
    val stillBobDb = env.dbProvider.getDatabaseForUser(bob)
    assertEquals(listOf("bob_conv"), stillBobDb.conversationDao().getAllConversationsOnce().map { it.conversationId })
    assertEquals("Keep me safe", stillBobDb.messageDao().getMessage("bob_msg")?.bodyText)
  }

  @Test
  fun `crafted backup with path traversal media entry is rejected`() = runTest {
    val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
    val env = createEnv(scope)
    val uid = "uid_safe"
    val password = "SafePassword123".toCharArray()

    val badManifest =
      BackupManifest(
        ownerUid = uid,
        createdAtMs = env.nowMs,
        mediaIncluded = true,
        mediaEntries =
          listOf(
            BackupMediaEntry(
              relativePath = "../../evil.db",
              sizeBytes = 3,
              sha256Hex = BackupCrypto.sha256Hex(byteArrayOf(1, 2, 3)),
            )
          ),
      )
    val manifestBytes = Json.encodeToString(BackupManifest.serializer(), badManifest).toByteArray(Charsets.UTF_8)
    val inner = ByteBuffer.allocate(4 + manifestBytes.size + 3).putInt(manifestBytes.size).put(manifestBytes).put(byteArrayOf(1, 2, 3)).array()
    val encFile = File(env.tmpDir, "evil.enc")
    encFile.outputStream().use { out ->
      BackupCrypto.encryptStream(
        ByteArrayInputStream(inner),
        out,
        password,
        iterations = BackupFormatConstants.MIN_PBKDF2_ITERATIONS,
      )
    }

    try {
      env.repo.restoreFromEncryptedFile(uid, password, encFile)
      fail("Expected BackupException(UNSAFE_MEDIA_PATH)")
    } catch (e: BackupException) {
      assertEquals(BackupErrorKind.UNSAFE_MEDIA_PATH, e.kind)
    }
  }

  @Test
  fun `failed drive upload preserves previous backup in appDataFolder`() = runTest {
    val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
    val env = createEnv(scope)
    val uid = "uid_drive"
    val password = "DrivePassword12".toCharArray()

    val first = env.repo.backupToGoogleDrive(uid, password, false, null, null, "tok")
    assertEquals(1, env.fakeDrive.files.size)
    val firstId = first.driveMetadata!!.fileId

    env.fakeDrive.failNextUpload = true
    try {
      env.repo.backupToGoogleDrive(uid, password, false, null, null, "tok")
      fail("Expected BackupException(DRIVE_NETWORK_ERROR)")
    } catch (e: BackupException) {
      assertEquals(BackupErrorKind.DRIVE_NETWORK_ERROR, e.kind)
    }
    assertEquals(listOf(firstId), env.fakeDrive.files.keys.toList())
  }
}
