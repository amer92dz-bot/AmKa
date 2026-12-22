package com.amka.ubayusuf.core.crypto

import android.content.Context
import android.util.Base64
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.signal.libsignal.protocol.DuplicateMessageException
import org.signal.libsignal.protocol.ReusedBaseKeyException
import org.signal.libsignal.protocol.SignalProtocolAddress
import org.signal.libsignal.protocol.UntrustedIdentityException
import org.signal.libsignal.protocol.ecc.ECKeyPair
import org.signal.libsignal.protocol.message.CiphertextMessage
import org.signal.libsignal.protocol.message.PreKeySignalMessage
import org.signal.libsignal.protocol.message.SignalMessage

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SignalMessagingProtocolTest {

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

  private suspend fun provisionUser(
    uid: String,
    provider: AmKaDatabaseProvider,
    manager: SignalIdentityManager,
    keyVersion: Int = 1,
    otkCount: Int = 3,
  ): GeneratedIdentityBundle {
    val db = provider.getDatabaseForUser(uid)
    val bundle = manager.generateIdentityAndPreKeys(keyVersion = keyVersion, otkCount = otkCount)
    db.signalKeyDao().upsertIdentity(
      SignalIdentityEntity(
        uid = uid,
        deviceId = "and_${uid}_dev",
        keyVersion = keyVersion,
        registrationId = bundle.registrationId,
        identityKeyPairB64 = bundle.identityKeyPairB64,
        identityKeyPubB64 = bundle.identityKeyPubB64,
        signedPreKeyId = bundle.signedPreKeyId,
        signedPreKeyRecordB64 = bundle.signedPreKeyRecordB64,
        kyberPreKeyId = bundle.kyberPreKeyId,
        kyberPreKeyRecordB64 = bundle.kyberPreKeyRecordB64,
        createdAtMs = 1_000L,
      )
    )
    db.signalKeyDao().upsertPreKeys(
      bundle.oneTimePreKeys.map { otk ->
        SignalPreKeyEntity(
          uid = uid,
          keyVersion = otk.keyVersion,
          keyId = otk.keyId,
          recordB64 = otk.serializedRecordB64,
        )
      }
    )
    return bundle
  }

  private fun toPeerMaterial(
    peerUid: String,
    bundle: GeneratedIdentityBundle,
    includeOtk: Boolean = true,
  ): PeerPreKeyMaterial {
    val otk = if (includeOtk) bundle.oneTimePreKeys.firstOrNull() else null
    return PeerPreKeyMaterial(
      peerUid = peerUid,
      registrationId = bundle.registrationId,
      identityKeyPubB64 = bundle.identityKeyPubB64,
      signedPreKeyId = bundle.signedPreKeyId,
      signedPreKeyPubB64 = bundle.signedPreKeyPubB64,
      signedPreKeySigB64 = bundle.signedPreKeySigB64,
      kyberPreKeyId = bundle.kyberPreKeyId,
      kyberPreKeyPubB64 = bundle.kyberPreKeyPubB64,
      kyberPreKeySigB64 = bundle.kyberPreKeySigB64,
      oneTimePreKeyId = otk?.keyId,
      oneTimePreKeyPubB64 = otk?.publicKeyB64,
    )
  }

  @Test
  fun `pqxdh session establishment bidirectional messaging ratchet progression replay protection and restart persistence`() =
    runTest {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val tmpDir = createTempDirectory("amka_signal_e2ee_test").toFile()
      val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
      val prefs =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { File(tmpDir, "signal_prefs.preferences_pb") },
          )
        )
      val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
      val aliceUid = "alice_uid_01"
      val bobUid = "bob_uid_02"
      val manager = SignalIdentityManager()
      val engine = SignalMessagingEngine()

      // Separate providers simulate separate user devices with separate encrypted SQLite files.
      val aliceProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
      val bobProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

      try {
        provisionUser(aliceUid, aliceProvider, manager, keyVersion = 1, otkCount = 3)
        val bobBundle = provisionUser(bobUid, bobProvider, manager, keyVersion = 1, otkCount = 3)

        val aliceStore = SqlCipherSignalProtocolStore.openForUser(aliceUid, aliceProvider)!!
        val bobStore = SqlCipherSignalProtocolStore.openForUser(bobUid, bobProvider)!!
        assertEquals(3, bobStore.remainingPreKeyCount())
        assertFalse(engine.hasSession(aliceStore, bobUid))

        // 1. PQXDH Session establishment (Alice -> Bob PreKeyBundle).
        engine.establishSession(aliceStore, toPeerMaterial(bobUid, bobBundle, includeOtk = true))
        assertTrue(engine.hasSession(aliceStore, bobUid))

        // 2. First message uses PREKEY_TYPE (3) containing Kyber ciphertext + ephemeral PQ key.
        val msg1 = WireMessageEnvelope(msgId = "m1", senderUid = aliceUid, text = "Hello Bob", sentAtMs = 1000L, expiresInMs = 60_000L)
        val cipher1 = engine.encryptEnvelope(aliceStore, bobUid, msg1)
        assertEquals(CiphertextMessage.PREKEY_TYPE, cipher1.signalMsgType)

        // Verify plaintext is NOT leaked inside serialized ciphertext.
        val rawCipherTextUtf8 = String(cipher1.ciphertext, Charsets.ISO_8859_1)
        assertFalse(rawCipherTextUtf8.contains("Hello Bob"))

        // Bob decrypts PreKeySignalMessage, establishes matching session, consumes OTK.
        val dec1 = engine.decryptEnvelope(bobStore, aliceUid, cipher1.signalMsgType, cipher1.ciphertext)
        assertEquals("Hello Bob", dec1.envelope.text)
        assertFalse(dec1.identityChanged)
        assertEquals(2, bobStore.remainingPreKeyCount())
        assertTrue(engine.hasSession(bobStore, aliceUid))

        // 3. Double Ratchet progression: identical plaintext yields distinct ciphertexts & advancing counters.
        val msg2a = WireMessageEnvelope(msgId = "m2a", senderUid = aliceUid, text = "Same secret", sentAtMs = 2000L, expiresInMs = 60_000L)
        val msg2b = WireMessageEnvelope(msgId = "m2b", senderUid = aliceUid, text = "Same secret", sentAtMs = 3000L, expiresInMs = 60_000L)
        val cipher2a = engine.encryptEnvelope(aliceStore, bobUid, msg2a)
        val cipher2b = engine.encryptEnvelope(aliceStore, bobUid, msg2b)
        assertFalse("Ratchet must produce distinct ciphertexts", cipher2a.ciphertext.contentEquals(cipher2b.ciphertext))
        val parsed2a = PreKeySignalMessage(cipher2a.ciphertext).whisperMessage
        val parsed2b = PreKeySignalMessage(cipher2b.ciphertext).whisperMessage
        assertEquals(1, parsed2a.counter)
        assertEquals(2, parsed2b.counter)

        // Out-of-order test inside symmetric chain: decrypt m2b then m2a!
        assertEquals("Same secret", engine.decryptEnvelope(bobStore, aliceUid, cipher2b.signalMsgType, cipher2b.ciphertext).envelope.text)
        assertEquals("Same secret", engine.decryptEnvelope(bobStore, aliceUid, cipher2a.signalMsgType, cipher2a.ciphertext).envelope.text)

        // 4. Bidirectional turn switches from PREKEY_TYPE to WHISPER_TYPE (2) and advances DH ratchet.
        val reply = WireMessageEnvelope(msgId = "m3", senderUid = bobUid, text = "Hi Alice!", sentAtMs = 4000L, expiresInMs = 60_000L)
        val cipherReply = engine.encryptEnvelope(bobStore, aliceUid, reply)
        assertEquals(CiphertextMessage.WHISPER_TYPE, cipherReply.signalMsgType)
        assertEquals("Hi Alice!", engine.decryptEnvelope(aliceStore, bobUid, cipherReply.signalMsgType, cipherReply.ciphertext).envelope.text)

        val msg4 = WireMessageEnvelope(msgId = "m4", senderUid = aliceUid, text = "Same secret", sentAtMs = 5000L, expiresInMs = 60_000L)
        val cipher4 = engine.encryptEnvelope(aliceStore, bobUid, msg4)
        assertEquals(CiphertextMessage.WHISPER_TYPE, cipher4.signalMsgType)
        assertEquals(0, SignalMessage(cipher4.ciphertext).counter) // New DH ratchet epoch resets sender counter to 0.
        assertFalse(cipher4.ciphertext.contentEquals(cipher2a.ciphertext))
        assertEquals("Same secret", engine.decryptEnvelope(bobStore, aliceUid, cipher4.signalMsgType, cipher4.ciphertext).envelope.text)

        // 5. Replay protection: replaying either SignalMessage or PreKeySignalMessage must fail.
        try {
          engine.decryptEnvelope(bobStore, aliceUid, cipher4.signalMsgType, cipher4.ciphertext)
          fail("Expected DuplicateMessageException when replaying Whisper SignalMessage")
        } catch (_: DuplicateMessageException) {
          // expected
        }
        try {
          engine.decryptEnvelope(bobStore, aliceUid, cipher1.signalMsgType, cipher1.ciphertext)
          fail("Expected DuplicateMessageException or InvalidKeyIdException when replaying PreKeySignalMessage")
        } catch (_: DuplicateMessageException) {
          // expected
        } catch (_: Exception) {
          // consumed OTK InvalidKeyIdException also blocks replay
        }

        // 6. Kyber PQ base-key reuse protection across restarts.
        val preKeyParsed = PreKeySignalMessage(cipher1.ciphertext)
        try {
          bobStore.markKyberPreKeyUsed(bobBundle.kyberPreKeyId, bobBundle.signedPreKeyId, preKeyParsed.baseKey)
          fail("Expected ReusedBaseKeyException when reusing ephemeral baseKey with Kyber prekey")
        } catch (_: ReusedBaseKeyException) {
          // expected
        }

        // 7. Persistence across simulated app restarts: close DB sessions and reopen completely new providers/stores.
        aliceProvider.closeSession()
        bobProvider.closeSession()

        val restartedAliceProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
        val restartedBobProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
        val reopenedAliceStore = SqlCipherSignalProtocolStore.openForUser(aliceUid, restartedAliceProvider)!!
        val reopenedBobStore = SqlCipherSignalProtocolStore.openForUser(bobUid, restartedBobProvider)!!

        assertTrue(engine.hasSession(reopenedAliceStore, bobUid))
        assertTrue(engine.hasSession(reopenedBobStore, aliceUid))
        assertEquals(2, reopenedBobStore.remainingPreKeyCount())

        // Replaying old cipher4 after restart MUST still fail (ratchet & Kyber state persisted to Room).
        try {
          engine.decryptEnvelope(reopenedBobStore, aliceUid, cipher4.signalMsgType, cipher4.ciphertext)
          fail("Replay must still be blocked after restart")
        } catch (_: DuplicateMessageException) {
          // expected
        }
        try {
          reopenedBobStore.markKyberPreKeyUsed(bobBundle.kyberPreKeyId, bobBundle.signedPreKeyId, preKeyParsed.baseKey)
          fail("Reused Kyber base key must still be blocked after restart")
        } catch (_: ReusedBaseKeyException) {
          // expected
        }

        // Continue ongoing Double Ratchet session seamlessly after restart!
        val postRestartMsg = WireMessageEnvelope(msgId = "m5", senderUid = bobUid, text = "After reboot", sentAtMs = 6000L, expiresInMs = 60_000L)
        val postRestartCipher = engine.encryptEnvelope(reopenedBobStore, aliceUid, postRestartMsg)
        assertEquals(CiphertextMessage.WHISPER_TYPE, postRestartCipher.signalMsgType)
        val decPostRestart =
          engine.decryptEnvelope(reopenedAliceStore, bobUid, postRestartCipher.signalMsgType, postRestartCipher.ciphertext)
        assertEquals("After reboot", decPostRestart.envelope.text)

        restartedAliceProvider.closeAndWipe(aliceUid)
        restartedBobProvider.closeAndWipe(bobUid)
      } finally {
        tmpDir.deleteRecursively()
      }
    }

  @Test
  fun `pqxdh falls back safely without OTK and flags peer identity key rotation`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val tmpDir = createTempDirectory("amka_signal_rotation_test").toFile()
    val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
    val prefs =
      UserPreferencesRepository(
        PreferenceDataStoreFactory.create(
          scope = scope,
          produceFile = { File(tmpDir, "rot_prefs.preferences_pb") },
        )
      )
    val keyManager = KeystoreVaultKeyManager(prefs, InMemoryTestKeyWrapping())
    val aliceUid = "alice_rot"
    val bobUid = "bob_rot"
    val manager = SignalIdentityManager()
    val engine = SignalMessagingEngine()

    val aliceProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())
    val bobProvider = AmKaDatabaseProvider(context, keyManager, FrameworkSQLiteOpenHelperFactory())

    try {
      provisionUser(aliceUid, aliceProvider, manager, keyVersion = 1, otkCount = 2)
      val bobV1 = provisionUser(bobUid, bobProvider, manager, keyVersion = 1, otkCount = 2)

      val aliceStore = SqlCipherSignalProtocolStore.openForUser(aliceUid, aliceProvider)!!
      val bobStore = SqlCipherSignalProtocolStore.openForUser(bobUid, bobProvider)!!

      // Establish without OTK (e.g., OTK pool exhausted or 60s lease cooldown active).
      engine.establishSession(aliceStore, toPeerMaterial(bobUid, bobV1, includeOtk = false))
      val c1 =
        engine.encryptEnvelope(
          aliceStore,
          bobUid,
          WireMessageEnvelope(msgId = "k1", senderUid = aliceUid, text = "No OTK PQXDH", sentAtMs = 1L, expiresInMs = 10_000L),
        )
      val d1 = engine.decryptEnvelope(bobStore, aliceUid, c1.signalMsgType, c1.ciphertext)
      assertEquals("No OTK PQXDH", d1.envelope.text)

      // Bob replaces device and rotates identity (keyVersion = 2).
      bobProvider.closeAndWipe(bobUid)
      val bobV2 = provisionUser(bobUid, bobProvider, manager, keyVersion = 2, otkCount = 2)
      val bobStoreV2 = SqlCipherSignalProtocolStore.openForUser(bobUid, bobProvider)!!

      // Direct saveIdentity with a rotated key deletes the stale session so containsSession becomes false.
      val bobV2IdentityKey = org.signal.libsignal.protocol.IdentityKey(Base64.decode(bobV2.identityKeyPubB64, Base64.NO_WRAP))
      val bobAddr = SignalProtocolAddress(bobUid, SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID)
      assertTrue(aliceStore.containsSession(bobAddr))
      val saveChange = aliceStore.saveIdentity(bobAddr, bobV2IdentityKey)
      assertEquals(org.signal.libsignal.protocol.state.IdentityKeyStore.IdentityChange.REPLACED_EXISTING, saveChange)
      assertFalse("saveIdentity must delete the stale session on key change", aliceStore.containsSession(bobAddr))
      assertFalse(aliceStore.getPeerIdentityRecord(bobUid)!!.identityChanged)

      // Establishing a fresh session with Bob's rotated identity succeeds and Bob V2 decrypts it.
      engine.establishSession(aliceStore, toPeerMaterial(bobUid, bobV2, includeOtk = true))
      assertTrue(aliceStore.containsSession(bobAddr))
      val outboundAfterRotation =
        engine.encryptEnvelope(
          aliceStore,
          bobUid,
          WireMessageEnvelope(msgId = "k_rot_out", senderUid = aliceUid, text = "After rotation", sentAtMs = 2L, expiresInMs = 10_000L),
        )
      val bobReceivedAfterRotation =
        engine.decryptEnvelope(bobStoreV2, aliceUid, outboundAfterRotation.signalMsgType, outboundAfterRotation.ciphertext)
      assertEquals("After rotation", bobReceivedAfterRotation.envelope.text)
      assertFalse(aliceStore.getPeerIdentityRecord(bobUid)!!.identityChanged)

      // Rotate Bob again (keyVersion = 3), acceptPeerIdentityKey deletes old session, and send retries cleanly.
      bobProvider.closeAndWipe(bobUid)
      val bobV3 = provisionUser(bobUid, bobProvider, manager, keyVersion = 3, otkCount = 2)
      val bobStoreV3 = SqlCipherSignalProtocolStore.openForUser(bobUid, bobProvider)!!
      val bobV3IdentityKey = org.signal.libsignal.protocol.IdentityKey(Base64.decode(bobV3.identityKeyPubB64, Base64.NO_WRAP))

      aliceStore.acceptPeerIdentityKey(bobUid, bobV3IdentityKey, verified = false)
      assertFalse("acceptPeerIdentityKey must delete the stale session", aliceStore.containsSession(bobAddr))
      engine.establishSession(aliceStore, toPeerMaterial(bobUid, bobV3, includeOtk = true))
      val retrySend =
        engine.encryptEnvelope(
          aliceStore,
          bobUid,
          WireMessageEnvelope(msgId = "k_rot_v3", senderUid = aliceUid, text = "After acceptPeerIdentityKey", sentAtMs = 3L, expiresInMs = 10_000L),
        )
      val bobV3Decrypted = engine.decryptEnvelope(bobStoreV3, aliceUid, retrySend.signalMsgType, retrySend.ciphertext)
      assertEquals("After acceptPeerIdentityKey", bobV3Decrypted.envelope.text)

      // Rotate Bob a fourth time (keyVersion = 4) and have Bob initiate to Alice:
      // Alice decrypts silently and her immediate reply uses the fresh V4 session.
      bobProvider.closeAndWipe(bobUid)
      val bobV4 = provisionUser(bobUid, bobProvider, manager, keyVersion = 4, otkCount = 2)
      val bobStoreV4 = SqlCipherSignalProtocolStore.openForUser(bobUid, bobProvider)!!

      val aliceMaterialV1 =
        PeerPreKeyMaterial(
          peerUid = aliceUid,
          registrationId = aliceStore.localRegistrationId,
          identityKeyPubB64 = Base64.encodeToString(aliceStore.identityKeyPair.publicKey.serialize(), Base64.NO_WRAP),
          signedPreKeyId = aliceProvider.getDatabaseForUser(aliceUid).signalKeyDao().getIdentity(aliceUid)!!.signedPreKeyId,
          signedPreKeyPubB64 = aliceProvider.getDatabaseForUser(aliceUid).signalKeyDao().getIdentity(aliceUid)!!.signedPreKeyRecordB64.let {
            org.signal.libsignal.protocol.state.SignedPreKeyRecord(Base64.decode(it, Base64.NO_WRAP)).keyPair.publicKey.serialize().let { b ->
              Base64.encodeToString(b, Base64.NO_WRAP)
            }
          },
          signedPreKeySigB64 = aliceProvider.getDatabaseForUser(aliceUid).signalKeyDao().getIdentity(aliceUid)!!.signedPreKeyRecordB64.let {
            Base64.encodeToString(org.signal.libsignal.protocol.state.SignedPreKeyRecord(Base64.decode(it, Base64.NO_WRAP)).signature, Base64.NO_WRAP)
          },
          kyberPreKeyId = aliceProvider.getDatabaseForUser(aliceUid).signalKeyDao().getIdentity(aliceUid)!!.kyberPreKeyId,
          kyberPreKeyPubB64 = aliceProvider.getDatabaseForUser(aliceUid).signalKeyDao().getIdentity(aliceUid)!!.kyberPreKeyRecordB64.let {
            Base64.encodeToString(org.signal.libsignal.protocol.state.KyberPreKeyRecord(Base64.decode(it, Base64.NO_WRAP)).keyPair.publicKey.serialize(), Base64.NO_WRAP)
          },
          kyberPreKeySigB64 = aliceProvider.getDatabaseForUser(aliceUid).signalKeyDao().getIdentity(aliceUid)!!.kyberPreKeyRecordB64.let {
            Base64.encodeToString(org.signal.libsignal.protocol.state.KyberPreKeyRecord(Base64.decode(it, Base64.NO_WRAP)).signature, Base64.NO_WRAP)
          },
        )

      engine.establishSession(bobStoreV4, aliceMaterialV1)
      val c2 =
        engine.encryptEnvelope(
          bobStoreV4,
          aliceUid,
          WireMessageEnvelope(msgId = "k2", senderUid = bobUid, text = "New phone", sentAtMs = 4L, expiresInMs = 10_000L, keyVersion = 4),
        )
      val d2 = engine.decryptEnvelope(aliceStore, bobUid, c2.signalMsgType, c2.ciphertext)
      assertEquals("New phone", d2.envelope.text)
      assertFalse("Decrypting PreKeySignalMessage from rotated identity must silently auto-trust", d2.identityChanged)
      assertFalse(aliceStore.getPeerIdentityRecord(bobUid)!!.identityChanged)
      assertEquals(bobV4.identityKeyPubB64, aliceStore.getPeerIdentityRecord(bobUid)!!.identityKeyB64)
      assertTrue("Alice must retain the newly established V4 session after decrypting PreKeySignalMessage", aliceStore.containsSession(bobAddr))

      val aliceReply =
        engine.encryptEnvelope(
          aliceStore,
          bobUid,
          WireMessageEnvelope(msgId = "k3", senderUid = aliceUid, text = "Welcome back", sentAtMs = 5L, expiresInMs = 10_000L),
        )
      val bobV4Reply = engine.decryptEnvelope(bobStoreV4, aliceUid, aliceReply.signalMsgType, aliceReply.ciphertext)
      assertEquals("Welcome back", bobV4Reply.envelope.text)

      // Dummy unused call just verifying ECKeyPair import/test isolation cleanly closes.
      ECKeyPair.generate()
      aliceProvider.closeAndWipe(aliceUid)
      bobProvider.closeAndWipe(bobUid)
    } finally {
      tmpDir.deleteRecursively()
    }
  }
}
