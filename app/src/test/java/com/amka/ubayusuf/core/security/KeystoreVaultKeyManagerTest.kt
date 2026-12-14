package com.amka.ubayusuf.core.security

import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import java.io.File
import java.security.SecureRandom
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class KeystoreVaultKeyManagerTest {

  private class FakeKeyWrappingBackend : KeyWrappingBackend {
    val deletedAliases = mutableSetOf<String>()
    val usedAliases = mutableSetOf<String>()

    override fun encrypt(plaintext: ByteArray, keyAlias: String): WrappedSecret {
      usedAliases += keyAlias
      val mask = keyAlias.hashCode().toByte()
      val xor = plaintext.map { (it.toInt() xor mask.toInt()).toByte() }.toByteArray()
      return WrappedSecret(
        ciphertextB64 = Base64.encodeToString(xor, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(1, 2, 3, 4), Base64.NO_WRAP),
      )
    }

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray {
      usedAliases += keyAlias
      val mask = keyAlias.hashCode().toByte()
      val cipher = Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)
      return cipher.map { (it.toInt() xor mask.toInt()).toByte() }.toByteArray()
    }

    override fun deleteMasterKey(keyAlias: String) {
      deletedAliases += keyAlias
    }
  }

  @Test
  fun `passphrases and keystore aliases are isolated per uid and wiped cleanly`() = runTest {
    val tmpDir = createTempDirectory("amka_key_mgr_test").toFile()
    val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
    val dataStore =
      PreferenceDataStoreFactory.create(
        scope = scope,
        produceFile = { File(tmpDir, "prefs.preferences_pb") },
      )
    val prefsRepo = UserPreferencesRepository(dataStore)
    val backend = FakeKeyWrappingBackend()
    val manager = KeystoreVaultKeyManager(prefsRepo, backend, SecureRandom())

    val passU1 = manager.getOrCreateDatabasePassphrase("uid_alpha")
    val passU2 = manager.getOrCreateDatabasePassphrase("uid_beta")
    assertEquals(32, passU1.size)
    assertEquals(32, passU2.size)
    assertFalse(passU1.contentEquals(passU2))

    val credsU1 = prefsRepo.getUserSecurityCredentials("uid_alpha")
    val credsU2 = prefsRepo.getUserSecurityCredentials("uid_beta")
    assertTrue(!credsU1.wrappedDbKeyB64.isNullOrBlank())
    assertTrue(!credsU2.wrappedDbKeyB64.isNullOrBlank())
    assertArrayEquals(passU1, manager.getOrCreateDatabasePassphrase("uid_alpha"))

    // Wiping uid_alpha must NOT wipe uid_beta's Keystore alias or wrapped DB key
    manager.wipeVaultKey("uid_alpha")
    assertTrue(backend.deletedAliases.contains(KeystoreVaultKeyManager.aliasForUid("uid_alpha")))
    assertFalse(backend.deletedAliases.contains(KeystoreVaultKeyManager.aliasForUid("uid_beta")))
    assertNull(prefsRepo.getUserSecurityCredentials("uid_alpha").wrappedDbKeyB64)
    assertTrue(!prefsRepo.getUserSecurityCredentials("uid_beta").wrappedDbKeyB64.isNullOrBlank())
    assertArrayEquals(passU2, manager.getOrCreateDatabasePassphrase("uid_beta"))

    tmpDir.deleteRecursively()
  }
}
