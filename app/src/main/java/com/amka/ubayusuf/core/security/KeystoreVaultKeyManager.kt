package com.amka.ubayusuf.core.security

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import android.util.Base64
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.preferences.vaultScopeForUid
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class WrappedSecret(
  val ciphertextB64: String,
  val ivB64: String,
)

interface KeyWrappingBackend {
  fun encrypt(plaintext: ByteArray, keyAlias: String): WrappedSecret
  fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray
  fun deleteMasterKey(keyAlias: String)
}

class AndroidKeystoreWrappingBackend : KeyWrappingBackend {

  override fun encrypt(plaintext: ByteArray, keyAlias: String): WrappedSecret {
    val secretKey = getOrCreateSecretKey(keyAlias)
    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, secretKey)
    val iv = cipher.iv
    val ciphertext = cipher.doFinal(plaintext)
    return WrappedSecret(
      ciphertextB64 = Base64.encodeToString(ciphertext, Base64.NO_WRAP),
      ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP),
    )
  }

  override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray {
    val secretKey = getExistingSecretKey(keyAlias)
      ?: throw IllegalStateException("Keystore master key missing for alias=$keyAlias")
    val cipher = Cipher.getInstance(TRANSFORMATION)
    val iv = Base64.decode(wrapped.ivB64, Base64.NO_WRAP)
    val ciphertext = Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)
    cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
    return cipher.doFinal(ciphertext)
  }

  override fun deleteMasterKey(keyAlias: String) {
    val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    if (keyStore.containsAlias(keyAlias)) {
      keyStore.deleteEntry(keyAlias)
    }
  }

  private fun getExistingSecretKey(keyAlias: String): SecretKey? {
    val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    return (keyStore.getEntry(keyAlias, null) as? KeyStore.SecretKeyEntry)?.secretKey
  }

  private fun getOrCreateSecretKey(keyAlias: String): SecretKey {
    getExistingSecretKey(keyAlias)?.let { return it }
    return try {
      generateKey(keyAlias = keyAlias, useStrongBox = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P)
    } catch (_: StrongBoxUnavailableException) {
      generateKey(keyAlias = keyAlias, useStrongBox = false)
    }
  }

  private fun generateKey(keyAlias: String, useStrongBox: Boolean): SecretKey {
    val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
    val builder =
      KeyGenParameterSpec.Builder(
          keyAlias,
          KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
        .setKeySize(256)
        .setRandomizedEncryptionRequired(true)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && useStrongBox) {
      builder.setIsStrongBoxBacked(true)
    }
    keyGenerator.init(builder.build())
    return keyGenerator.generateKey()
  }

  companion object {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128
  }
}

class KeystoreVaultKeyManager(
  private val prefsRepo: UserPreferencesRepository,
  private val backend: KeyWrappingBackend = AndroidKeystoreWrappingBackend(),
  private val secureRandom: SecureRandom = SecureRandom(),
) {
  private val mutex = Mutex()

  suspend fun getOrCreateDatabasePassphrase(uid: String): ByteArray =
    mutex.withLock {
      val alias = aliasForUid(uid)
      val creds = prefsRepo.getUserSecurityCredentials(uid)
      val existingCipher = creds.wrappedDbKeyB64
      val existingIv = creds.wrappedDbIvB64
      if (!existingCipher.isNullOrBlank() && !existingIv.isNullOrBlank()) {
        return@withLock backend.decrypt(WrappedSecret(existingCipher, existingIv), alias)
      }
      val freshKey = ByteArray(32).also { secureRandom.nextBytes(it) }
      val wrapped = backend.encrypt(freshKey, alias)
      prefsRepo.saveWrappedDbKey(uid, wrapped.ciphertextB64, wrapped.ivB64)
      freshKey
    }

  suspend fun wipeVaultKey(uid: String) {
    mutex.withLock {
      prefsRepo.clearUserSecurityData(uid)
      runCatching { backend.deleteMasterKey(aliasForUid(uid)) }
    }
  }

  companion object {
    fun aliasForUid(uid: String): String = "amka_sqlcipher_master_v1_${vaultScopeForUid(uid)}"
  }
}
