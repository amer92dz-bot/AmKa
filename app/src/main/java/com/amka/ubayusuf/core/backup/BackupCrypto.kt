package com.amka.ubayusuf.core.backup

import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.EOFException
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Arrays
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class BackupHeader(
  val formatVersion: Int,
  val kdfId: Byte,
  val iterations: Int,
  val salt: ByteArray,
  val baseNonce: ByteArray,
  val chunkSize: Int,
  val rawBytes: ByteArray,
) {
  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (other !is BackupHeader) return false
    return formatVersion == other.formatVersion &&
      kdfId == other.kdfId &&
      iterations == other.iterations &&
      salt.contentEquals(other.salt) &&
      baseNonce.contentEquals(other.baseNonce) &&
      chunkSize == other.chunkSize &&
      rawBytes.contentEquals(other.rawBytes)
  }

  override fun hashCode(): Int {
    var result = formatVersion
    result = 31 * result + kdfId
    result = 31 * result + iterations
    result = 31 * result + salt.contentHashCode()
    result = 31 * result + baseNonce.contentHashCode()
    result = 31 * result + chunkSize
    result = 31 * result + rawBytes.contentHashCode()
    return result
  }
}

/**
 * Streaming authenticated encryption for AmKa backups.
 *
 * - KDF: PBKDF2-HMAC-SHA256 (200,000 iterations, 32-byte random salt, 256-bit key).
 * - AEAD: Chunked AES-256-GCM (12-byte random base nonce XOR big-endian chunkIndex, 128-bit tag).
 * - AAD per chunk: rawHeaderBytes || chunkIndex (8 bytes BE) || isLastFlag (1 byte).
 * - Enforces explicit final-frame marker and clean EOF to reject truncation, reordering, or tampering.
 */
object BackupCrypto {

  private val secureRandom = SecureRandom()

  fun deriveKeyBytes(
    password: CharArray,
    salt: ByteArray,
    iterations: Int,
  ): ByteArray {
    if (password.size < BackupFormatConstants.MIN_PASSWORD_LENGTH) {
      throw BackupException(
        BackupErrorKind.PASSWORD_TOO_SHORT,
        "Backup password must be at least ${BackupFormatConstants.MIN_PASSWORD_LENGTH} characters.",
      )
    }
    val spec = PBEKeySpec(password, salt, iterations, 256)
    return try {
      val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
      factory.generateSecret(spec).encoded
    } catch (e: GeneralSecurityException) {
      throw BackupException(BackupErrorKind.UNKNOWN, "Key derivation failed.", e)
    } finally {
      spec.clearPassword()
    }
  }

  fun createHeader(
    iterations: Int = BackupFormatConstants.DEFAULT_PBKDF2_ITERATIONS,
    chunkSize: Int = BackupFormatConstants.DEFAULT_CHUNK_SIZE_BYTES,
  ): BackupHeader {
    val safeIterations =
      iterations.coerceIn(
        BackupFormatConstants.MIN_PBKDF2_ITERATIONS,
        BackupFormatConstants.MAX_PBKDF2_ITERATIONS,
      )
    val safeChunkSize =
      chunkSize.coerceIn(
        BackupFormatConstants.MIN_CHUNK_SIZE_BYTES,
        BackupFormatConstants.MAX_CHUNK_SIZE_BYTES,
      )
    val salt = ByteArray(BackupFormatConstants.DEFAULT_SALT_BYTES).also { secureRandom.nextBytes(it) }
    val baseNonce = ByteArray(BackupFormatConstants.GCM_NONCE_BYTES).also { secureRandom.nextBytes(it) }

    val baos = ByteArrayOutputStream()
    DataOutputStream(baos).use { out ->
      out.write(BackupFormatConstants.MAGIC)
      out.writeInt(BackupFormatConstants.FORMAT_VERSION)
      out.writeByte(BackupFormatConstants.KDF_ID_PBKDF2_HMAC_SHA256.toInt())
      out.writeInt(safeIterations)
      out.writeInt(salt.size)
      out.write(salt)
      out.write(baseNonce)
      out.writeInt(safeChunkSize)
    }
    return BackupHeader(
      formatVersion = BackupFormatConstants.FORMAT_VERSION,
      kdfId = BackupFormatConstants.KDF_ID_PBKDF2_HMAC_SHA256,
      iterations = safeIterations,
      salt = salt,
      baseNonce = baseNonce,
      chunkSize = safeChunkSize,
      rawBytes = baos.toByteArray(),
    )
  }

  fun readAndValidateHeader(input: InputStream): BackupHeader {
    val rawOut = ByteArrayOutputStream()
    val dataIn =
      DataInputStream(
        object : InputStream() {
          override fun read(): Int {
            val b = input.read()
            if (b >= 0) rawOut.write(b)
            return b
          }

          override fun read(b: ByteArray, off: Int, len: Int): Int {
            val count = input.read(b, off, len)
            if (count > 0) rawOut.write(b, off, count)
            return count
          }
        }
      )
    return try {
      val magic = ByteArray(BackupFormatConstants.MAGIC.size)
      dataIn.readFully(magic)
      if (!magic.contentEquals(BackupFormatConstants.MAGIC)) {
        throw BackupException(BackupErrorKind.INVALID_FORMAT, "Not a valid AmKa encrypted backup file.")
      }
      val formatVersion = dataIn.readInt()
      if (formatVersion != BackupFormatConstants.FORMAT_VERSION) {
        throw BackupException(
          BackupErrorKind.UNSUPPORTED_VERSION,
          "Unsupported backup format version: $formatVersion.",
        )
      }
      val kdfId = dataIn.readByte()
      if (kdfId != BackupFormatConstants.KDF_ID_PBKDF2_HMAC_SHA256) {
        throw BackupException(BackupErrorKind.UNSUPPORTED_VERSION, "Unsupported key derivation algorithm.")
      }
      val iterations = dataIn.readInt()
      if (
        iterations < BackupFormatConstants.MIN_PBKDF2_ITERATIONS ||
          iterations > BackupFormatConstants.MAX_PBKDF2_ITERATIONS
      ) {
        throw BackupException(BackupErrorKind.INVALID_FORMAT, "Backup key derivation parameters are invalid.")
      }
      val saltLen = dataIn.readInt()
      if (
        saltLen < BackupFormatConstants.MIN_SALT_BYTES ||
          saltLen > BackupFormatConstants.MAX_SALT_BYTES
      ) {
        throw BackupException(BackupErrorKind.INVALID_FORMAT, "Backup salt length is invalid.")
      }
      val salt = ByteArray(saltLen)
      dataIn.readFully(salt)
      val baseNonce = ByteArray(BackupFormatConstants.GCM_NONCE_BYTES)
      dataIn.readFully(baseNonce)
      val chunkSize = dataIn.readInt()
      if (
        chunkSize < BackupFormatConstants.MIN_CHUNK_SIZE_BYTES ||
          chunkSize > BackupFormatConstants.MAX_CHUNK_SIZE_BYTES
      ) {
        throw BackupException(BackupErrorKind.INVALID_FORMAT, "Backup chunk size is invalid.")
      }
      BackupHeader(
        formatVersion = formatVersion,
        kdfId = kdfId,
        iterations = iterations,
        salt = salt,
        baseNonce = baseNonce,
        chunkSize = chunkSize,
        rawBytes = rawOut.toByteArray(),
      )
    } catch (e: BackupException) {
      throw e
    } catch (e: EOFException) {
      throw BackupException(BackupErrorKind.CORRUPTED_OR_TRUNCATED, "Backup file header is truncated.", e)
    } catch (e: IOException) {
      throw BackupException(BackupErrorKind.FILE_IO_ERROR, "Unable to read backup header.", e)
    }
  }

  /**
   * Encrypts [plaintextStream] into [encryptedOutput] using a chunked AES-256-GCM framing stream.
   * Never closes the caller's streams.
   */
  fun encryptStream(
    plaintextInput: InputStream,
    encryptedOutput: OutputStream,
    password: CharArray,
    iterations: Int = BackupFormatConstants.DEFAULT_PBKDF2_ITERATIONS,
    chunkSize: Int = BackupFormatConstants.DEFAULT_CHUNK_SIZE_BYTES,
    totalPlaintextBytes: Long = -1L,
    onProgress: (bytesProcessed: Long, totalBytes: Long) -> Unit = { _, _ -> },
  ): BackupHeader {
    val header = createHeader(iterations = iterations, chunkSize = chunkSize)
    val keyBytes = deriveKeyBytes(password, header.salt, header.iterations)
    val secretKey = SecretKeySpec(keyBytes, "AES")
    try {
      encryptedOutput.write(header.rawBytes)
      val dataOut = DataOutputStream(encryptedOutput)
      val readBuf = ByteArray(header.chunkSize)
      val nextBuf = ByteArray(header.chunkSize)

      var currentLen = readFullyUpTo(plaintextInput, readBuf)
      var chunkIndex = 0L
      var processed = 0L

      while (true) {
        val nextLen = if (currentLen > 0) readFullyUpTo(plaintextInput, nextBuf) else 0
        val isLast = nextLen == 0
        val plainSlice =
          if (currentLen == readBuf.size) readBuf
          else readBuf.copyOf(currentLen.coerceAtLeast(0))

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val nonce = deriveChunkNonce(header.baseNonce, chunkIndex)
        val aad = buildChunkAad(header.rawBytes, chunkIndex, isLast)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(BackupFormatConstants.GCM_TAG_BITS, nonce))
        cipher.updateAAD(aad)
        val ciphertext = cipher.doFinal(plainSlice)

        dataOut.writeByte(if (isLast) 1 else 0)
        dataOut.writeInt(ciphertext.size)
        dataOut.write(ciphertext)

        processed += currentLen.coerceAtLeast(0)
        onProgress(processed, totalPlaintextBytes)

        if (isLast) break
        System.arraycopy(nextBuf, 0, readBuf, 0, nextLen)
        currentLen = nextLen
        chunkIndex++
      }
      dataOut.flush()
      return header
    } catch (e: BackupException) {
      throw e
    } catch (e: GeneralSecurityException) {
      throw BackupException(BackupErrorKind.UNKNOWN, "Encryption failed.", e)
    } catch (e: IOException) {
      throw BackupException(BackupErrorKind.FILE_IO_ERROR, "Failed writing encrypted backup.", e)
    } finally {
      Arrays.fill(keyBytes, 0.toByte())
    }
  }

  /**
   * Decrypts and authenticates [encryptedInput] into [plaintextOutput], verifying every chunk's
   * AES-GCM tag, header AAD, chunk ordering, explicit final-frame marker, and clean EOF.
   */
  fun decryptStream(
    encryptedInput: InputStream,
    plaintextOutput: OutputStream,
    password: CharArray,
    onProgress: (encryptedBytesRead: Long) -> Unit = {},
  ): BackupHeader {
    val header = readAndValidateHeader(encryptedInput)
    val keyBytes = deriveKeyBytes(password, header.salt, header.iterations)
    val secretKey = SecretKeySpec(keyBytes, "AES")
    val dataIn = DataInputStream(encryptedInput)
    val maxCipherLen = header.chunkSize + BackupFormatConstants.GCM_TAG_BYTES
    try {
      var chunkIndex = 0L
      var encryptedRead = header.rawBytes.size.toLong()
      var sawLast = false

      while (!sawLast) {
        val flagByte = dataIn.read()
        if (flagByte < 0) {
          throw BackupException(
            BackupErrorKind.CORRUPTED_OR_TRUNCATED,
            "Backup file ended unexpectedly before the final block.",
          )
        }
        val isLast =
          when (flagByte) {
            0 -> false
            1 -> true
            else ->
              throw BackupException(
                BackupErrorKind.CORRUPTED_OR_TRUNCATED,
                "Backup framing flag is corrupted.",
              )
          }
        val cipherLen = dataIn.readInt()
        if (cipherLen < BackupFormatConstants.GCM_TAG_BYTES || cipherLen > maxCipherLen) {
          throw BackupException(
            BackupErrorKind.CORRUPTED_OR_TRUNCATED,
            "Backup block length is out of valid bounds.",
          )
        }
        val ciphertext = ByteArray(cipherLen)
        dataIn.readFully(ciphertext)
        encryptedRead += 1L + 4L + cipherLen.toLong()

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val nonce = deriveChunkNonce(header.baseNonce, chunkIndex)
        val aad = buildChunkAad(header.rawBytes, chunkIndex, isLast)
        cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(BackupFormatConstants.GCM_TAG_BITS, nonce))
        cipher.updateAAD(aad)
        val plainChunk =
          try {
            cipher.doFinal(ciphertext)
          } catch (e: AEADBadTagException) {
            throw BackupException(
              BackupErrorKind.WRONG_PASSWORD_OR_CORRUPTED,
              "Wrong backup password or corrupted backup file.",
              e,
            )
          }
        plaintextOutput.write(plainChunk)
        onProgress(encryptedRead)

        sawLast = isLast
        chunkIndex++
      }

      // Reject any trailing injected bytes after the authenticated final frame.
      if (encryptedInput.read() != -1) {
        throw BackupException(
          BackupErrorKind.CORRUPTED_OR_TRUNCATED,
          "Unexpected extra data found after end of backup file.",
        )
      }
      plaintextOutput.flush()
      return header
    } catch (e: BackupException) {
      throw e
    } catch (e: EOFException) {
      throw BackupException(
        BackupErrorKind.CORRUPTED_OR_TRUNCATED,
        "Backup file is truncated.",
        e,
      )
    } catch (e: GeneralSecurityException) {
      throw BackupException(
        BackupErrorKind.WRONG_PASSWORD_OR_CORRUPTED,
        "Wrong backup password or corrupted backup file.",
        e,
      )
    } catch (e: IOException) {
      throw BackupException(
        BackupErrorKind.FILE_IO_ERROR,
        "Failed reading encrypted backup.",
        e,
      )
    } finally {
      Arrays.fill(keyBytes, 0.toByte())
    }
  }

  /**
   * Computes a SHA-256 hex digest over [bytes].
   */
  fun sha256Hex(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

  /**
   * Computes a streaming SHA-256 hex digest over [input].
   */
  fun sha256Hex(input: InputStream): Pair<Long, String> {
    val digest = MessageDigest.getInstance("SHA-256")
    val buf = ByteArray(32 * 1024)
    var total = 0L
    while (true) {
      val read = input.read(buf)
      if (read <= 0) break
      digest.update(buf, 0, read)
      total += read
    }
    return total to digest.digest().joinToString("") { "%02x".format(it) }
  }

  internal fun deriveChunkNonce(baseNonce: ByteArray, chunkIndex: Long): ByteArray {
    val out = baseNonce.copyOf(BackupFormatConstants.GCM_NONCE_BYTES)
    val indexBytes = ByteBuffer.allocate(8).putLong(chunkIndex).array()
    val offset = out.size - 8
    for (i in 0 until 8) {
      out[offset + i] = (out[offset + i].toInt() xor indexBytes[i].toInt()).toByte()
    }
    return out
  }

  internal fun buildChunkAad(headerBytes: ByteArray, chunkIndex: Long, isLast: Boolean): ByteArray {
    val buf = ByteBuffer.allocate(headerBytes.size + 8 + 1)
    buf.put(headerBytes)
    buf.putLong(chunkIndex)
    buf.put(if (isLast) 1.toByte() else 0.toByte())
    return buf.array()
  }

  private fun readFullyUpTo(input: InputStream, target: ByteArray): Int {
    var total = 0
    while (total < target.size) {
      val read = input.read(target, total, target.size - total)
      if (read < 0) break
      total += read
    }
    return total
  }
}
