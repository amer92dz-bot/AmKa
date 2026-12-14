package com.amka.ubayusuf.core.crypto

import android.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.signal.libsignal.protocol.IdentityKeyPair
import org.signal.libsignal.protocol.kem.KEMPublicKey
import org.signal.libsignal.protocol.state.KyberPreKeyRecord
import org.signal.libsignal.protocol.state.PreKeyRecord
import org.signal.libsignal.protocol.state.SignedPreKeyRecord

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SignalIdentityManagerTest {

  @Test
  fun `generates valid libsignal identity signed prekey kyber PQ prekey and otk batch`() {
    val manager = SignalIdentityManager()
    val bundle = manager.generateIdentityAndPreKeys(keyVersion = 2, otkCount = 5)

    assertEquals(2, bundle.keyVersion)
    assertEquals(2, bundle.signedPreKeyId)
    assertEquals(2, bundle.kyberPreKeyId)
    assertEquals(5, bundle.oneTimePreKeys.size)
    assertEquals(200_001, bundle.oneTimePreKeys.first().keyId)

    val identityPair = IdentityKeyPair(Base64.decode(bundle.identityKeyPairB64, Base64.NO_WRAP))
    val spkRecord = SignedPreKeyRecord(Base64.decode(bundle.signedPreKeyRecordB64, Base64.NO_WRAP))
    val sigBytes = Base64.decode(bundle.signedPreKeySigB64, Base64.NO_WRAP)

    val validSignature =
      identityPair.publicKey.publicKey.verifySignature(
        spkRecord.keyPair.publicKey.serialize(),
        sigBytes,
      )
    assertTrue("SignedPreKey signature must verify against IdentityKeyPair", validSignature)

    val kyberRecord = KyberPreKeyRecord(Base64.decode(bundle.kyberPreKeyRecordB64, Base64.NO_WRAP))
    val kyberPub = KEMPublicKey(Base64.decode(bundle.kyberPreKeyPubB64, Base64.NO_WRAP))
    val kyberSig = Base64.decode(bundle.kyberPreKeySigB64, Base64.NO_WRAP)
    assertEquals(2, kyberRecord.id)
    assertTrue(
      "Kyber prekey signature must verify against IdentityKeyPair",
      identityPair.publicKey.publicKey.verifySignature(kyberPub.serialize(), kyberSig),
    )

    bundle.oneTimePreKeys.forEach { otk ->
      val parsed = PreKeyRecord(Base64.decode(otk.serializedRecordB64, Base64.NO_WRAP))
      assertEquals(otk.keyId, parsed.id)
      assertEquals(2, otk.keyVersion)
    }

    // Safety number computation must be deterministic and symmetric.
    val bundleBob = manager.generateIdentityAndPreKeys(keyVersion = 1, otkCount = 2)
    val bobIdentity = IdentityKeyPair(Base64.decode(bundleBob.identityKeyPairB64, Base64.NO_WRAP)).publicKey
    val fpA = manager.computeSafetyNumber("alice", identityPair.publicKey, "bob", bobIdentity)
    val fpB = manager.computeSafetyNumber("bob", bobIdentity, "alice", identityPair.publicKey)
    assertEquals(60, fpA.length)
    assertEquals(fpA, fpB)

    val devId = manager.generateDeviceId()
    assertTrue(devId.startsWith("and_"))
    assertEquals(36, devId.length)
  }
}
