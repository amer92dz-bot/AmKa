package com.amka.ubayusuf.core.backup

import com.amka.ubayusuf.data.messaging.LocalAttachmentStorage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class BackupCryptoAndFormatTest {

  private val fastIterations = BackupFormatConstants.MIN_PBKDF2_ITERATIONS
  private val smallChunkSize = 1024

  private fun encryptBytes(
    plaintext: ByteArray,
    password: String = "StrongPass123!",
    chunkSize: Int = smallChunkSize,
  ): ByteArray {
    val out = ByteArrayOutputStream()
    BackupCrypto.encryptStream(
      plaintextInput = ByteArrayInputStream(plaintext),
      encryptedOutput = out,
      password = password.toCharArray(),
      iterations = fastIterations,
      chunkSize = chunkSize,
    )
    return out.toByteArray()
  }

  private fun decryptBytes(
    ciphertext: ByteArray,
    password: String = "StrongPass123!",
  ): ByteArray {
    val out = ByteArrayOutputStream()
    BackupCrypto.decryptStream(
      encryptedInput = ByteArrayInputStream(ciphertext),
      plaintextOutput = out,
      password = password.toCharArray(),
    )
    return out.toByteArray()
  }

  @Test
  fun `encrypt and decrypt roundtrip succeeds for empty single and multi chunk streams`() {
    val samples =
      listOf(
        ByteArray(0),
        "hello encrypted family vault".toByteArray(Charsets.UTF_8),
        ByteArray(smallChunkSize) { (it % 251).toByte() },
        ByteArray(smallChunkSize * 3 + 137) { ((it * 31) % 253).toByte() },
      )
    for (sample in samples) {
      val encrypted = encryptBytes(sample)
      val decrypted = decryptBytes(encrypted)
      assertArrayEquals(sample, decrypted)
    }
  }

  @Test
  fun `header contains expected magic version kdf and random salt`() {
    val enc1 = encryptBytes(byteArrayOf(1, 2, 3))
    val enc2 = encryptBytes(byteArrayOf(1, 2, 3))
    val header1 = BackupCrypto.readAndValidateHeader(ByteArrayInputStream(enc1))
    val header2 = BackupCrypto.readAndValidateHeader(ByteArrayInputStream(enc2))

    assertEquals(BackupFormatConstants.FORMAT_VERSION, header1.formatVersion)
    assertEquals(BackupFormatConstants.KDF_ID_PBKDF2_HMAC_SHA256, header1.kdfId)
    assertEquals(fastIterations, header1.iterations)
    assertEquals(BackupFormatConstants.DEFAULT_SALT_BYTES, header1.salt.size)
    assertEquals(BackupFormatConstants.GCM_NONCE_BYTES, header1.baseNonce.size)
    assertFalse(header1.salt.contentEquals(header2.salt))
    assertFalse(header1.baseNonce.contentEquals(header2.baseNonce))
  }

  @Test
  fun `short password is rejected on encryption`() {
    try {
      encryptBytes(byteArrayOf(1, 2, 3), password = "short")
      fail("Expected BackupException(PASSWORD_TOO_SHORT)")
    } catch (e: BackupException) {
      assertEquals(BackupErrorKind.PASSWORD_TOO_SHORT, e.kind)
    }
  }

  @Test
  fun `wrong password is rejected cleanly`() {
    val encrypted = encryptBytes("secret message payload".toByteArray(Charsets.UTF_8))
    try {
      decryptBytes(encrypted, password = "WrongPassword99!")
      fail("Expected BackupException(WRONG_PASSWORD_OR_CORRUPTED)")
    } catch (e: BackupException) {
      assertEquals(BackupErrorKind.WRONG_PASSWORD_OR_CORRUPTED, e.kind)
    }
  }

  @Test
  fun `tampered header byte fails GCM AAD authentication`() {
    val encrypted = encryptBytes("payload data".toByteArray(Charsets.UTF_8))
    val tampered = encrypted.copyOf()
    // Flip a byte inside the salt in the authenticated header.
    tampered[BackupFormatConstants.MAGIC.size + 4 + 1 + 4 + 4 + 2] =
      (tampered[BackupFormatConstants.MAGIC.size + 4 + 1 + 4 + 4 + 2].toInt() xor 0xFF).toByte()
    try {
      decryptBytes(tampered)
      fail("Expected BackupException(WRONG_PASSWORD_OR_CORRUPTED)")
    } catch (e: BackupException) {
      assertEquals(BackupErrorKind.WRONG_PASSWORD_OR_CORRUPTED, e.kind)
    }
  }

  @Test
  fun `tampered ciphertext byte fails authentication`() {
    val encrypted = encryptBytes(ByteArray(smallChunkSize * 2 + 10) { 0x42 })
    val tampered = encrypted.copyOf()
    tampered[tampered.size - 5] = (tampered[tampered.size - 5].toInt() xor 0x01).toByte()
    try {
      decryptBytes(tampered)
      fail("Expected BackupException(WRONG_PASSWORD_OR_CORRUPTED)")
    } catch (e: BackupException) {
      assertEquals(BackupErrorKind.WRONG_PASSWORD_OR_CORRUPTED, e.kind)
    }
  }

  @Test
  fun `truncated backup without final frame is rejected`() {
    val encrypted = encryptBytes(ByteArray(smallChunkSize * 2 + 50) { 0x11 })
    val truncated = encrypted.copyOf(encrypted.size - 30)
    try {
      decryptBytes(truncated)
      fail("Expected BackupException(CORRUPTED_OR_TRUNCATED)")
    } catch (e: BackupException) {
      assertEquals(BackupErrorKind.CORRUPTED_OR_TRUNCATED, e.kind)
    }
  }

  @Test
  fun `trailing garbage bytes after final frame are rejected`() {
    val encrypted = encryptBytes("clean backup".toByteArray(Charsets.UTF_8))
    val withTrailing = encrypted + byteArrayOf(0x00, 0x01)
    try {
      decryptBytes(withTrailing)
      fail("Expected BackupException(CORRUPTED_OR_TRUNCATED)")
    } catch (e: BackupException) {
      assertEquals(BackupErrorKind.CORRUPTED_OR_TRUNCATED, e.kind)
    }
  }

  @Test
  fun `swapped multi-chunk frames are rejected`() {
    val encrypted = encryptBytes(ByteArray(smallChunkSize * 2 + 100) { it.toByte() })
    val header = BackupCrypto.readAndValidateHeader(ByteArrayInputStream(encrypted))
    val headerLen = header.rawBytes.size

    // Parse frame 0, frame 1, frame 2
    val frames = mutableListOf<Triple<Int, Int, ByteArray>>()
    var offset = headerLen
    while (offset < encrypted.size) {
      val flag = encrypted[offset].toInt() and 0xFF
      val len =
        ((encrypted[offset + 1].toInt() and 0xFF) shl 24) or
          ((encrypted[offset + 2].toInt() and 0xFF) shl 16) or
          ((encrypted[offset + 3].toInt() and 0xFF) shl 8) or
          (encrypted[offset + 4].toInt() and 0xFF)
      val body = encrypted.copyOfRange(offset + 5, offset + 5 + len)
      frames.add(Triple(flag, len, body))
      offset += 5 + len
    }
    assertEquals(3, frames.size)

    // Swap frame 0 and frame 1
    val reorderedOut = ByteArrayOutputStream()
    reorderedOut.write(header.rawBytes)
    DataOutputStream(reorderedOut).use { dos ->
      for (f in listOf(frames[1], frames[0], frames[2])) {
        dos.writeByte(f.first)
        dos.writeInt(f.second)
        dos.write(f.third)
      }
    }
    try {
      decryptBytes(reorderedOut.toByteArray())
      fail("Expected BackupException(WRONG_PASSWORD_OR_CORRUPTED)")
    } catch (e: BackupException) {
      assertEquals(BackupErrorKind.WRONG_PASSWORD_OR_CORRUPTED, e.kind)
    }
  }

  @Test
  fun `invalid magic header is rejected`() {
    val garbage = "NOT_AMKA_BACKUP_DATA_123456".toByteArray(Charsets.UTF_8)
    try {
      decryptBytes(garbage)
      fail("Expected BackupException(INVALID_FORMAT)")
    } catch (e: BackupException) {
      assertEquals(BackupErrorKind.INVALID_FORMAT, e.kind)
    }
  }

  @Test
  fun `safe relative media path check rejects traversal and absolute paths`() {
    assertTrue(LocalAttachmentStorage.isSafeRelativeMediaPath("msg_1/photo.jpg"))
    assertTrue(LocalAttachmentStorage.isSafeRelativeMediaPath("a/b/c.pdf"))
    assertFalse(LocalAttachmentStorage.isSafeRelativeMediaPath(""))
    assertFalse(LocalAttachmentStorage.isSafeRelativeMediaPath("../secret.db"))
    assertFalse(LocalAttachmentStorage.isSafeRelativeMediaPath("msg_1/../../secret.db"))
    assertFalse(LocalAttachmentStorage.isSafeRelativeMediaPath("/etc/passwd"))
    assertFalse(LocalAttachmentStorage.isSafeRelativeMediaPath("msg_1\\photo.jpg"))
    assertFalse(LocalAttachmentStorage.isSafeRelativeMediaPath("msg_1/./photo.jpg"))
    assertFalse(LocalAttachmentStorage.isSafeRelativeMediaPath("msg_1/photo\u0000.jpg"))
  }
}
