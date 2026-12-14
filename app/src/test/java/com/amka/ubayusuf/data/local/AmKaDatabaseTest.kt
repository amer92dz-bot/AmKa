package com.amka.ubayusuf.data.local

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AmKaDatabaseTest {

  private class NoOpBackend : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(Base64.encodeToString(plaintext, Base64.NO_WRAP), Base64.encodeToString(byteArrayOf(1), Base64.NO_WRAP))
    override fun decrypt(wrapped: WrappedSecret, keyAlias: String) = Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)
    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  @Test
  fun `per-user room vaults isolate data signal keys and wipe independently`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val tmpDir = createTempDirectory("amka_db_test").toFile()
    val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
    val dataStore =
      PreferenceDataStoreFactory.create(
        scope = scope,
        produceFile = { File(tmpDir, "db_prefs.preferences_pb") },
      )
    val prefsRepo = UserPreferencesRepository(dataStore)
    val keyManager = KeystoreVaultKeyManager(prefsRepo, NoOpBackend())
    val provider =
      AmKaDatabaseProvider(
        context = context,
        keyManager = keyManager,
        testHelperFactory = FrameworkSQLiteOpenHelperFactory(),
      )

    assertNotEquals(
      AmKaDatabaseProvider.dbNameForUid("user_a"),
      AmKaDatabaseProvider.dbNameForUid("user_b"),
    )

    val dbA = provider.getDatabaseForUser("user_a")
    assertTrue(dbA.isOpen)

    dbA.memberDao().upsertMembers(
      listOf(
        MemberEntity(uid = "u1", firstName = "Amina", lastName = "Karim", status = "approved"),
        MemberEntity(uid = "u2", firstName = "Tariq", lastName = "Karim", status = "pending"),
      )
    )
    val approvedA = dbA.memberDao().observeApprovedMembers().first()
    assertEquals(listOf("u1"), approvedA.map { it.uid })

    // Signal identity + prekey rotation test
    val bundleV1 = SignalIdentityManager().generateIdentityAndPreKeys(keyVersion = 1, otkCount = 2)
    dbA.signalKeyDao().upsertIdentity(
      SignalIdentityEntity(
        uid = "user_a",
        deviceId = "dev_1",
        keyVersion = 1,
        registrationId = bundleV1.registrationId,
        identityKeyPairB64 = bundleV1.identityKeyPairB64,
        identityKeyPubB64 = bundleV1.identityKeyPubB64,
        signedPreKeyId = bundleV1.signedPreKeyId,
        signedPreKeyRecordB64 = bundleV1.signedPreKeyRecordB64,
        kyberPreKeyId = bundleV1.kyberPreKeyId,
        kyberPreKeyRecordB64 = bundleV1.kyberPreKeyRecordB64,
        createdAtMs = 100L,
      )
    )
    dbA.signalKeyDao().upsertPreKeys(
      bundleV1.oneTimePreKeys.map {
        SignalPreKeyEntity(uid = "user_a", keyVersion = 1, keyId = it.keyId, recordB64 = it.serializedRecordB64)
      }
    )
    assertEquals(2, dbA.signalKeyDao().getPreKeys("user_a", 1).size)
    dbA.signalKeyDao().deleteStalePreKeys("user_a", minKeyVersion = 2)
    assertEquals(0, dbA.signalKeyDao().getPreKeys("user_a", 1).size)

    // Expiring message cleanup
    dbA.messageDao().upsert(
      MessageEntity(
        messageId = "m_expired",
        conversationId = "c1",
        senderUid = "u1",
        recipientUid = "u2",
        bodyText = "old",
        deliveryStatus = "sent",
        sentAtMs = 100L,
        expiresAtMs = 500L,
      )
    )
    dbA.messageDao().upsert(
      MessageEntity(
        messageId = "m_fresh",
        conversationId = "c1",
        senderUid = "u1",
        recipientUid = "u2",
        bodyText = "new",
        deliveryStatus = "sent",
        sentAtMs = 600L,
        expiresAtMs = 2_000L,
      )
    )
    assertEquals(1, dbA.messageDao().deleteExpired(nowMs = 1_000L))
    assertEquals(listOf("m_fresh"), dbA.messageDao().observeMessages("c1").first().map { it.messageId })

    // Switching to user_b closes user_a vault and isolates tables completely
    val dbB = provider.getDatabaseForUser("user_b")
    assertFalse(dbA.isOpen)
    assertTrue(dbB.isOpen)
    assertEquals(0, dbB.memberDao().getAllMembersOnce().size)
    assertNull(dbB.signalKeyDao().getIdentity("user_a"))

    dbB.pendingDeletionDao().upsert(
      PendingDeletionEntity(uid = "user_b", phase = "TOMBSTONE", knownPeerUidsCsv = "u1", startedAtMs = 1000L)
    )
    assertNotNull(dbB.pendingDeletionDao().getByUid("user_b"))

    provider.closeAndWipe("user_b")
    assertNull(prefsRepo.getUserSecurityCredentials("user_b").wrappedDbKeyB64)
    assertNotNull(prefsRepo.getUserSecurityCredentials("user_a").wrappedDbKeyB64)

    provider.closeAndWipe("user_a")
    tmpDir.deleteRecursively()
  }
}
