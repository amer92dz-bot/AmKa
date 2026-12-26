package com.amka.ubayusuf.core.crypto

import android.util.Base64
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.signal.libsignal.protocol.IdentityKey
import org.signal.libsignal.protocol.SessionBuilder
import org.signal.libsignal.protocol.SessionCipher
import org.signal.libsignal.protocol.SignalProtocolAddress
import org.signal.libsignal.protocol.ecc.ECPublicKey
import org.signal.libsignal.protocol.kem.KEMPublicKey
import org.signal.libsignal.protocol.message.CiphertextMessage
import org.signal.libsignal.protocol.message.PreKeySignalMessage
import org.signal.libsignal.protocol.message.SignalMessage
import org.signal.libsignal.protocol.state.PreKeyBundle

@Serializable
data class WireAttachmentMetadata(
  val fileName: String,
  val mimeType: String,
  val fileSizeBytes: Long,
  val aesKeyB64: String,
  val chunkCount: Int,
)

@Serializable
data class WireMessageEnvelope(
  val v: Int = 1,
  val msgId: String,
  val senderUid: String,
  val text: String,
  val sentAtMs: Long,
  val expiresInMs: Long,
  val keyVersion: Int = 1,
  val attachment: WireAttachmentMetadata? = null,
  val kind: String = KIND_CHAT,
  val targetMsgId: String? = null,
  val deleteScope: String? = null,
) {
  companion object {
    const val KIND_CHAT = "chat"
    const val KIND_CONTACT_ACCEPT = "contact_accept"
    const val KIND_EDIT_MESSAGE = "edit_message"
    const val KIND_DELETE_MESSAGE = "delete_message"
    const val DELETE_SCOPE_BOTH = "both"
  }
}

data class PeerPreKeyMaterial(
  val peerUid: String,
  val registrationId: Int,
  val deviceId: Int = SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID,
  val identityKeyPubB64: String,
  val signedPreKeyId: Int,
  val signedPreKeyPubB64: String,
  val signedPreKeySigB64: String,
  val kyberPreKeyId: Int,
  val kyberPreKeyPubB64: String,
  val kyberPreKeySigB64: String,
  val oneTimePreKeyId: Int? = null,
  val oneTimePreKeyPubB64: String? = null,
)

data class EncryptedWirePayload(
  val signalMsgType: Int,
  val ciphertext: ByteArray,
) {
  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (other !is EncryptedWirePayload) return false
    return signalMsgType == other.signalMsgType && ciphertext.contentEquals(other.ciphertext)
  }

  override fun hashCode(): Int = 31 * signalMsgType + ciphertext.contentHashCode()
}

data class DecryptedWirePayload(
  val envelope: WireMessageEnvelope,
  val identityChanged: Boolean,
)

/**
 * Pure Signal Protocol (libsignal 0.86.5) PQXDH + Double Ratchet engine.
 * All cryptographic primitives, key agreement, ratchet progression, and replay detection
 * delegate strictly to official libsignal APIs.
 */
class SignalMessagingEngine(
  private val json: Json = Json { ignoreUnknownKeys = true },
) {

  fun buildPreKeyBundle(material: PeerPreKeyMaterial): PreKeyBundle {
    val identityKey = IdentityKey(decodeB64(material.identityKeyPubB64))
    val signedPreKey = ECPublicKey(decodeB64(material.signedPreKeyPubB64))
    val signedPreKeySig = decodeB64(material.signedPreKeySigB64)
    val kyberPreKey = KEMPublicKey(decodeB64(material.kyberPreKeyPubB64))
    val kyberPreKeySig = decodeB64(material.kyberPreKeySigB64)
    val otkId = material.oneTimePreKeyId ?: PreKeyBundle.NULL_PRE_KEY_ID
    val otkKey = material.oneTimePreKeyPubB64?.takeIf { it.isNotBlank() }?.let { ECPublicKey(decodeB64(it)) }

    return PreKeyBundle(
      material.registrationId,
      material.deviceId,
      otkId,
      otkKey,
      material.signedPreKeyId,
      signedPreKey,
      signedPreKeySig,
      identityKey,
      material.kyberPreKeyId,
      kyberPreKey,
      kyberPreKeySig,
    )
  }

  fun hasSession(
    store: SqlCipherSignalProtocolStore,
    peerUid: String,
    deviceId: Int = SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID,
  ): Boolean =
    store.runExclusive { lockedStore ->
      lockedStore.containsSession(SignalProtocolAddress(peerUid, deviceId))
    }

  fun establishSession(
    store: SqlCipherSignalProtocolStore,
    material: PeerPreKeyMaterial,
  ) {
    val bundle = buildPreKeyBundle(material)
    val remoteAddr = SignalProtocolAddress(material.peerUid, material.deviceId)
    store.runExclusive { lockedStore ->
      SessionBuilder(lockedStore, remoteAddr).process(bundle)
    }
  }

  fun encryptEnvelope(
    store: SqlCipherSignalProtocolStore,
    recipientUid: String,
    envelope: WireMessageEnvelope,
    deviceId: Int = SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID,
  ): EncryptedWirePayload {
    val remoteAddr = SignalProtocolAddress(recipientUid, deviceId)
    val plaintextBytes = json.encodeToString(envelope).toByteArray(Charsets.UTF_8)
    return store.runExclusive { lockedStore ->
      val cipher = SessionCipher(lockedStore, remoteAddr)
      val ciphertextMessage = cipher.encrypt(plaintextBytes)
      EncryptedWirePayload(
        signalMsgType = ciphertextMessage.type,
        ciphertext = ciphertextMessage.serialize(),
      )
    }
  }

  fun decryptEnvelope(
    store: SqlCipherSignalProtocolStore,
    senderUid: String,
    signalMsgType: Int,
    ciphertext: ByteArray,
    deviceId: Int = SqlCipherSignalProtocolStore.DEFAULT_SIGNAL_DEVICE_ID,
  ): DecryptedWirePayload {
    val remoteAddr = SignalProtocolAddress(senderUid, deviceId)
    return store.runExclusive { lockedStore ->
      lockedStore.clearReplacedPeerNotification()
      val cipher = SessionCipher(lockedStore, remoteAddr)
      val plaintext =
        when (signalMsgType) {
          CiphertextMessage.PREKEY_TYPE -> cipher.decrypt(PreKeySignalMessage(ciphertext))
          CiphertextMessage.WHISPER_TYPE -> cipher.decrypt(SignalMessage(ciphertext))
          else -> throw IllegalArgumentException("Unsupported Signal ciphertext type: $signalMsgType")
        }
      lockedStore.clearReplacedPeerNotification()
      val envelope = json.decodeFromString(WireMessageEnvelope.serializer(), plaintext.toString(Charsets.UTF_8))
      DecryptedWirePayload(envelope = envelope, identityChanged = false)
    }
  }

  private fun decodeB64(b64: String): ByteArray = Base64.decode(b64, Base64.NO_WRAP)
}
