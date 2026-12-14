package com.amka.ubayusuf.core.crypto

import android.util.Base64
import java.security.SecureRandom
import org.signal.libsignal.protocol.IdentityKey
import org.signal.libsignal.protocol.IdentityKeyPair
import org.signal.libsignal.protocol.ecc.ECKeyPair
import org.signal.libsignal.protocol.fingerprint.NumericFingerprintGenerator
import org.signal.libsignal.protocol.kem.KEMKeyPair
import org.signal.libsignal.protocol.kem.KEMKeyType
import org.signal.libsignal.protocol.state.KyberPreKeyRecord
import org.signal.libsignal.protocol.state.PreKeyRecord
import org.signal.libsignal.protocol.state.SignedPreKeyRecord
import org.signal.libsignal.protocol.util.KeyHelper

data class GeneratedPreKey(
  val keyId: Int,
  val keyVersion: Int,
  val publicKeyB64: String,
  val serializedRecordB64: String,
)

data class GeneratedIdentityBundle(
  val registrationId: Int,
  val keyVersion: Int,
  val identityKeyPairB64: String,
  val identityKeyPubB64: String,
  val signedPreKeyId: Int,
  val signedPreKeyPubB64: String,
  val signedPreKeySigB64: String,
  val signedPreKeyRecordB64: String,
  val kyberPreKeyId: Int,
  val kyberPreKeyPubB64: String,
  val kyberPreKeySigB64: String,
  val kyberPreKeyRecordB64: String,
  val oneTimePreKeys: List<GeneratedPreKey>,
)

class SignalIdentityManager(
  private val secureRandom: SecureRandom = SecureRandom(),
) {

  fun generateIdentityAndPreKeys(
    keyVersion: Int,
    otkStartId: Int = keyVersion * 100_000 + 1,
    otkCount: Int = DEFAULT_OTK_BATCH_SIZE,
  ): GeneratedIdentityBundle {
    val identityKeyPair = IdentityKeyPair.generate()
    val registrationId = KeyHelper.generateRegistrationId(false)
    val nowMs = System.currentTimeMillis()

    val signedPreKeyId = keyVersion
    val spkPair = ECKeyPair.generate()
    val spkSig = identityKeyPair.privateKey.calculateSignature(spkPair.publicKey.serialize())
    val signedPreKeyRecord =
      SignedPreKeyRecord(
        signedPreKeyId,
        nowMs,
        spkPair,
        spkSig,
      )

    val kyberPreKeyId = keyVersion
    val kyberPair = KEMKeyPair.generate(KEMKeyType.KYBER_1024)
    val kyberSig = identityKeyPair.privateKey.calculateSignature(kyberPair.publicKey.serialize())
    val kyberPreKeyRecord =
      KyberPreKeyRecord(
        kyberPreKeyId,
        nowMs,
        kyberPair,
        kyberSig,
      )

    val preKeys =
      generatePreKeyBatch(
        keyVersion = keyVersion,
        startId = otkStartId,
        count = otkCount,
      )

    return GeneratedIdentityBundle(
      registrationId = registrationId,
      keyVersion = keyVersion,
      identityKeyPairB64 = encodeB64(identityKeyPair.serialize()),
      identityKeyPubB64 = encodeB64(identityKeyPair.publicKey.serialize()),
      signedPreKeyId = signedPreKeyId,
      signedPreKeyPubB64 = encodeB64(spkPair.publicKey.serialize()),
      signedPreKeySigB64 = encodeB64(spkSig),
      signedPreKeyRecordB64 = encodeB64(signedPreKeyRecord.serialize()),
      kyberPreKeyId = kyberPreKeyId,
      kyberPreKeyPubB64 = encodeB64(kyberPair.publicKey.serialize()),
      kyberPreKeySigB64 = encodeB64(kyberSig),
      kyberPreKeyRecordB64 = encodeB64(kyberPreKeyRecord.serialize()),
      oneTimePreKeys = preKeys,
    )
  }

  fun generatePreKeyBatch(
    keyVersion: Int,
    startId: Int,
    count: Int = DEFAULT_OTK_BATCH_SIZE,
  ): List<GeneratedPreKey> =
    (0 until count).map { offset ->
      val id = startId + offset
      val kp = ECKeyPair.generate()
      val record = PreKeyRecord(id, kp)
      GeneratedPreKey(
        keyId = id,
        keyVersion = keyVersion,
        publicKeyB64 = encodeB64(kp.publicKey.serialize()),
        serializedRecordB64 = encodeB64(record.serialize()),
      )
    }

  fun computeSafetyNumber(
    localUid: String,
    localIdentityKey: IdentityKey,
    remoteUid: String,
    remoteIdentityKey: IdentityKey,
  ): String {
    val generator = NumericFingerprintGenerator(FINGERPRINT_ITERATIONS)
    val fingerprint =
      generator.createFor(
        FINGERPRINT_VERSION,
        localUid.toByteArray(Charsets.UTF_8),
        localIdentityKey,
        remoteUid.toByteArray(Charsets.UTF_8),
        remoteIdentityKey,
      )
    return fingerprint.displayableFingerprint.displayText
  }

  fun generateDeviceId(): String {
    val bytes = ByteArray(16).also { secureRandom.nextBytes(it) }
    return "and_${bytes.joinToString("") { "%02x".format(it) }}"
  }

  private fun encodeB64(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)

  companion object {
    const val DEFAULT_OTK_BATCH_SIZE = 10
    private const val FINGERPRINT_VERSION = 2
    private const val FINGERPRINT_ITERATIONS = 5200
  }
}
