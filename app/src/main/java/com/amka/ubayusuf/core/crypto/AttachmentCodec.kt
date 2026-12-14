package com.amka.ubayusuf.core.crypto

import android.util.Base64
import java.io.ByteArrayOutputStream
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

data class ChunkedEncryptedAttachment(
  val aesKeyB64: String,
  val chunks: List<ByteArray>,
  val totalEncryptedBytes: Int,
)

/**
 * Symmetric AES-256-GCM encryption + deterministic chunking aligned strictly with
 * firestore.rules temporary relay limits:
 * - chunks subcollection indices: 0..23 (max 24 chunks)
 * - per-chunk `data` Blob max size: 600,000 bytes (using 550,000 bytes headroom)
 * - max plaintext file size: 12,000,000 bytes (~11.44 MiB / 12 MB), producing <= 12,000,028
 *   encrypted bytes (12-byte IV + plaintext + 16-byte GCM tag), fitting cleanly inside 22 chunks (<= 24).
 */
object AttachmentCodec {
  const val MAX_ATTACHMENT_BYTES: Long = 12_000_000L
  const val MAX_CHUNKS_PER_MESSAGE: Int = 24
  const val MAX_RULE_CHUNK_BYTES: Int = 600_000
  const val DEFAULT_CHUNK_SIZE_BYTES: Int = 550_000

  private const val TRANSFORMATION = "AES/GCM/NoPadding"
  private const val AES_KEY_BYTES = 32
  private const val GCM_IV_BYTES = 12
  private const val GCM_TAG_BITS = 128
  private const val GCM_TAG_BYTES = GCM_TAG_BITS / 8

  private val secureRandom = SecureRandom()

  fun encryptAndChunk(
    plaintextBytes: ByteArray,
    chunkSizeBytes: Int = DEFAULT_CHUNK_SIZE_BYTES,
  ): ChunkedEncryptedAttachment {
    require(plaintextBytes.isNotEmpty()) { "Attachment file cannot be empty." }
    require(plaintextBytes.size.toLong() <= MAX_ATTACHMENT_BYTES) {
      "Attachment exceeds the 12 MB encrypted relay limit."
    }

    val keyBytes = ByteArray(AES_KEY_BYTES).also { secureRandom.nextBytes(it) }
    val iv = ByteArray(GCM_IV_BYTES).also { secureRandom.nextBytes(it) }

    val cipher = Cipher.getInstance(TRANSFORMATION)
    cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
    val ciphertextWithTag = cipher.doFinal(plaintextBytes)

    val encryptedPayload = ByteArray(iv.size + ciphertextWithTag.size)
    System.arraycopy(iv, 0, encryptedPayload, 0, iv.size)
    System.arraycopy(ciphertextWithTag, 0, encryptedPayload, iv.size, ciphertextWithTag.size)

    val chunks = splitIntoChunks(encryptedPayload, chunkSizeBytes)
    val aesKeyB64 = Base64.encodeToString(keyBytes, Base64.NO_WRAP)
    keyBytes.fill(0)

    return ChunkedEncryptedAttachment(
      aesKeyB64 = aesKeyB64,
      chunks = chunks,
      totalEncryptedBytes = encryptedPayload.size,
    )
  }

  fun reassembleAndDecrypt(
    chunks: List<ByteArray>,
    aesKeyB64: String,
  ): ByteArray {
    val encryptedPayload = reassembleChunks(chunks)
    require(encryptedPayload.size >= GCM_IV_BYTES + GCM_TAG_BYTES) {
      "Encrypted attachment payload is truncated."
    }

    val keyBytes = Base64.decode(aesKeyB64, Base64.NO_WRAP)
    require(keyBytes.size == AES_KEY_BYTES) { "Invalid AES-256 attachment key length." }

    return try {
      val iv = encryptedPayload.copyOfRange(0, GCM_IV_BYTES)
      val cipherBytes = encryptedPayload.copyOfRange(GCM_IV_BYTES, encryptedPayload.size)
      val cipher = Cipher.getInstance(TRANSFORMATION)
      cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(keyBytes, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
      cipher.doFinal(cipherBytes)
    } finally {
      keyBytes.fill(0)
    }
  }

  fun splitIntoChunks(
    bytes: ByteArray,
    chunkSizeBytes: Int = DEFAULT_CHUNK_SIZE_BYTES,
  ): List<ByteArray> {
    require(bytes.isNotEmpty()) { "Cannot split an empty payload into chunks." }
    require(chunkSizeBytes in 1..MAX_RULE_CHUNK_BYTES) {
      "Chunk size must be between 1 and $MAX_RULE_CHUNK_BYTES bytes."
    }
    val expectedChunks = (bytes.size + chunkSizeBytes - 1) / chunkSizeBytes
    require(expectedChunks <= MAX_CHUNKS_PER_MESSAGE) {
      "Payload requires $expectedChunks chunks, exceeding the $MAX_CHUNKS_PER_MESSAGE-chunk relay limit."
    }

    val out = ArrayList<ByteArray>(expectedChunks)
    var offset = 0
    while (offset < bytes.size) {
      val end = minOf(offset + chunkSizeBytes, bytes.size)
      out.add(bytes.copyOfRange(offset, end))
      offset = end
    }
    return out
  }

  fun reassembleChunks(chunks: List<ByteArray>): ByteArray {
    require(chunks.isNotEmpty()) { "Attachment chunk list cannot be empty." }
    require(chunks.size <= MAX_CHUNKS_PER_MESSAGE) {
      "Chunk count ${chunks.size} exceeds max $MAX_CHUNKS_PER_MESSAGE."
    }
    val totalSize = chunks.sumOf { it.size }
    require(totalSize > 0) { "Reassembled attachment cannot be empty." }
    val stream = ByteArrayOutputStream(totalSize)
    for (chunk in chunks) {
      require(chunk.isNotEmpty()) { "Attachment chunk cannot be empty." }
      stream.write(chunk)
    }
    return stream.toByteArray()
  }
}
