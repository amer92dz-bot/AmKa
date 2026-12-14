package com.amka.ubayusuf.core.crypto

import java.security.GeneralSecurityException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AttachmentCodecTest {

  @Test
  fun `chunking and reassembly preserves byte array larger than 1MB`() {
    val sizeBytes = 1_654_321 // > 1.5 MB
    val original = ByteArray(sizeBytes) { idx -> ((idx * 31 + 7) and 0xFF).toByte() }

    val chunks = AttachmentCodec.splitIntoChunks(original)
    assertEquals(4, chunks.size) // ceil(1_654_321 / 550_000) == 4
    chunks.forEach { chunk ->
      assertTrue(chunk.size <= AttachmentCodec.DEFAULT_CHUNK_SIZE_BYTES)
      assertTrue(chunk.size <= AttachmentCodec.MAX_RULE_CHUNK_BYTES)
    }

    val reassembled = AttachmentCodec.reassembleChunks(chunks)
    assertEquals(original.size, reassembled.size)
    assertArrayEquals(original, reassembled)
  }

  @Test
  fun `aes256 gcm encryptAndChunk and reassembleAndDecrypt works up to 12MB limit`() {
    val sizeBytes = AttachmentCodec.MAX_ATTACHMENT_BYTES.toInt() // exact 12,000,000 bytes
    val original = ByteArray(sizeBytes) { idx -> ((idx * 17 + 3) and 0xFF).toByte() }

    val encrypted = AttachmentCodec.encryptAndChunk(original)
    assertEquals(22, encrypted.chunks.size) // ceil(12_000_000 / 550_000) == 22 (<= 24)
    assertTrue(encrypted.chunks.size <= AttachmentCodec.MAX_CHUNKS_PER_MESSAGE)
    encrypted.chunks.forEach { chunk ->
      assertTrue(chunk.size in 1..AttachmentCodec.MAX_RULE_CHUNK_BYTES)
    }
    assertFalse(encrypted.chunks.first().contentEquals(original.copyOfRange(0, encrypted.chunks.first().size)))

    val decrypted = AttachmentCodec.reassembleAndDecrypt(encrypted.chunks, encrypted.aesKeyB64)
    assertArrayEquals(original, decrypted)
  }

  @Test
  fun `supports up to 24 chunks across 12MB encrypted payload`() {
    val sizeBytes = AttachmentCodec.MAX_ATTACHMENT_BYTES.toInt() // 12,000,000 bytes (+28B AES-GCM overhead)
    val original = ByteArray(sizeBytes) { idx -> ((idx * 13 + 5) and 0xFF).toByte() }

    val encrypted = AttachmentCodec.encryptAndChunk(original, chunkSizeBytes = 505_000)
    assertEquals(AttachmentCodec.MAX_CHUNKS_PER_MESSAGE, encrypted.chunks.size) // exact 24 chunks (0..23)
    encrypted.chunks.forEach { chunk ->
      assertTrue(chunk.size in 1..AttachmentCodec.MAX_RULE_CHUNK_BYTES)
    }

    val decrypted = AttachmentCodec.reassembleAndDecrypt(encrypted.chunks, encrypted.aesKeyB64)
    assertArrayEquals(original, decrypted)
  }

  @Test
  fun `rejects oversized payload and detects GCM authentication tag tampering`() {
    val oversized = ByteArray(AttachmentCodec.MAX_ATTACHMENT_BYTES.toInt() + 1) { 1 }
    assertThrows(IllegalArgumentException::class.java) {
      AttachmentCodec.encryptAndChunk(oversized)
    }

    val sample = ByteArray(1_200_000) { idx -> (idx and 0xFF).toByte() }
    val encrypted = AttachmentCodec.encryptAndChunk(sample)
    val tamperedChunks = encrypted.chunks.map { it.copyOf() }
    tamperedChunks[1][10] = (tamperedChunks[1][10].toInt() xor 0xFF).toByte()

    assertThrows(GeneralSecurityException::class.java) {
      AttachmentCodec.reassembleAndDecrypt(tamperedChunks, encrypted.aesKeyB64)
    }
  }
}
