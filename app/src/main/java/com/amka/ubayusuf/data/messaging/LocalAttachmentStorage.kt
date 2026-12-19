package com.amka.ubayusuf.data.messaging

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import com.amka.ubayusuf.core.crypto.AttachmentCodec
import com.amka.ubayusuf.core.preferences.vaultScopeForUid
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LoadedAttachmentFile(
  val uriString: String,
  val fileName: String,
  val mimeType: String,
  val sizeBytes: Long,
  val isImage: Boolean,
  val bytes: ByteArray,
) {
  override fun equals(other: Any?): Boolean {
    if (this === other) return true
    if (other !is LoadedAttachmentFile) return false
    return uriString == other.uriString &&
      fileName == other.fileName &&
      mimeType == other.mimeType &&
      sizeBytes == other.sizeBytes &&
      isImage == other.isImage &&
      bytes.contentEquals(other.bytes)
  }

  override fun hashCode(): Int {
    var result = uriString.hashCode()
    result = 31 * result + fileName.hashCode()
    result = 31 * result + mimeType.hashCode()
    result = 31 * result + sizeBytes.hashCode()
    result = 31 * result + isImage.hashCode()
    result = 31 * result + bytes.contentHashCode()
    return result
  }
}

data class UserMediaFileEntry(
  val relativePath: String,
  val file: File,
  val sizeBytes: Long,
)

sealed class AttachmentReadOutcome {
  data class Success(val file: LoadedAttachmentFile) : AttachmentReadOutcome()
  data object TooLarge : AttachmentReadOutcome()
  data object EmptyOrUnreadable : AttachmentReadOutcome()
}

data class CompressedImagePayload(
  val bytes: ByteArray,
  val mimeType: String,
  val fileName: String,
  val wasCompressed: Boolean,
)

object ImageAttachmentCompressor {
  const val MAX_DIMENSION_PX: Int = 2048
  const val JPEG_QUALITY: Int = 85

  fun compressPickedImageIfBeneficial(
    rawBytes: ByteArray,
    originalMimeType: String,
    originalFileName: String,
  ): CompressedImagePayload {
    if (rawBytes.isEmpty()) {
      return CompressedImagePayload(rawBytes, originalMimeType, originalFileName, wasCompressed = false)
    }
    val bounds =
      android.graphics.BitmapFactory.Options().apply {
        inJustDecodeBounds = true
      }
    android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
    val srcWidth = bounds.outWidth
    val srcHeight = bounds.outHeight
    if (srcWidth <= 0 || srcHeight <= 0) {
      return CompressedImagePayload(rawBytes, originalMimeType, originalFileName, wasCompressed = false)
    }

    val orientation =
      runCatching {
        java.io.ByteArrayInputStream(rawBytes).use { input ->
          android.media.ExifInterface(input).getAttributeInt(
            android.media.ExifInterface.TAG_ORIENTATION,
            android.media.ExifInterface.ORIENTATION_NORMAL,
          )
        }
      }.getOrDefault(android.media.ExifInterface.ORIENTATION_NORMAL)

    val decodeOpts =
      android.graphics.BitmapFactory.Options().apply {
        inSampleSize = computeInSampleSize(srcWidth, srcHeight, MAX_DIMENSION_PX)
      }
    var bitmap =
      android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
        ?: return CompressedImagePayload(rawBytes, originalMimeType, originalFileName, wasCompressed = false)

    try {
      bitmap = applyExifOrientation(bitmap, orientation)
      bitmap = scaleDownIfNeeded(bitmap, MAX_DIMENSION_PX)

      val baos = ByteArrayOutputStream()
      val encoded = bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, JPEG_QUALITY, baos)
      if (!encoded) {
        return CompressedImagePayload(rawBytes, originalMimeType, originalFileName, wasCompressed = false)
      }
      val compressedBytes = baos.toByteArray()
      val exceedsOriginalDim = maxOf(srcWidth, srcHeight) > MAX_DIMENSION_PX
      return if (compressedBytes.isNotEmpty() && (compressedBytes.size < rawBytes.size || (exceedsOriginalDim && rawBytes.size.toLong() > AttachmentCodec.MAX_ATTACHMENT_BYTES))) {
        val baseName = originalFileName.substringBeforeLast('.', originalFileName).ifBlank { "photo" }
        val jpegName =
          if (originalFileName.endsWith(".jpg", ignoreCase = true) ||
            originalFileName.endsWith(".jpeg", ignoreCase = true)
          ) {
            originalFileName
          } else {
            "$baseName.jpg"
          }
        CompressedImagePayload(
          bytes = compressedBytes,
          mimeType = "image/jpeg",
          fileName = jpegName,
          wasCompressed = true,
        )
      } else {
        CompressedImagePayload(
          bytes = rawBytes,
          mimeType = originalMimeType,
          fileName = originalFileName,
          wasCompressed = false,
        )
      }
    } finally {
      if (!bitmap.isRecycled) {
        bitmap.recycle()
      }
    }
  }

  internal fun computeInSampleSize(width: Int, height: Int, maxDim: Int): Int {
    var inSample = 1
    var longest = maxOf(width, height)
    while (longest / 2 >= maxDim) {
      longest /= 2
      inSample *= 2
    }
    return inSample
  }

  private fun applyExifOrientation(
    src: android.graphics.Bitmap,
    orientation: Int,
  ): android.graphics.Bitmap {
    val matrix = android.graphics.Matrix()
    when (orientation) {
      android.media.ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.setScale(-1f, 1f)
      android.media.ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
      android.media.ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
        matrix.setRotate(180f)
        matrix.postScale(-1f, 1f)
      }
      android.media.ExifInterface.ORIENTATION_TRANSPOSE -> {
        matrix.setRotate(90f)
        matrix.postScale(-1f, 1f)
      }
      android.media.ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
      android.media.ExifInterface.ORIENTATION_TRANSVERSE -> {
        matrix.setRotate(270f)
        matrix.postScale(-1f, 1f)
      }
      android.media.ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(270f)
      else -> return src
    }
    val rotated = android.graphics.Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
    if (rotated !== src) {
      src.recycle()
    }
    return rotated
  }

  private fun scaleDownIfNeeded(
    src: android.graphics.Bitmap,
    maxDim: Int,
  ): android.graphics.Bitmap {
    val longest = maxOf(src.width, src.height)
    if (longest <= maxDim) return src
    val scale = maxDim.toFloat() / longest.toFloat()
    val targetW = (src.width * scale).toInt().coerceAtLeast(1)
    val targetH = (src.height * scale).toInt().coerceAtLeast(1)
    val scaled = android.graphics.Bitmap.createScaledBitmap(src, targetW, targetH, true)
    if (scaled !== src) {
      src.recycle()
    }
    return scaled
  }
}

class LocalAttachmentStorage(
  private val appContext: Context,
) {

  suspend fun readFromContentUri(
    uri: Uri,
    expectImage: Boolean,
  ): AttachmentReadOutcome =
    withContext(Dispatchers.IO) {
      val resolver = appContext.contentResolver
      var queriedName: String? = null
      var queriedSize: Long? = null

      runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
          if (cursor.moveToFirst()) {
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (nameIdx >= 0 && !cursor.isNull(nameIdx)) {
              queriedName = cursor.getString(nameIdx)
            }
            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
              queriedSize = cursor.getLong(sizeIdx)
            }
          }
        }
      }

      // Allow reading larger raw photos up to MAX_RAW_IMAGE_READ_BYTES before compression;
      // documents and non-image files remain strictly bounded at MAX_ATTACHMENT_BYTES without re-encoding.
      val readCapBytes =
        if (expectImage) MAX_RAW_IMAGE_READ_BYTES else AttachmentCodec.MAX_ATTACHMENT_BYTES
      val knownSize = queriedSize
      if (knownSize != null && knownSize > readCapBytes) {
        return@withContext AttachmentReadOutcome.TooLarge
      }

      val resolvedMime =
        resolver.getType(uri)?.takeIf { it.isNotBlank() }
          ?: inferMimeFromFileName(queriedName)
          ?: if (expectImage) "image/jpeg" else "application/octet-stream"

      val rawBytes =
        try {
          resolver.openInputStream(uri)?.use { input ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(16 * 1024)
            var total = 0L
            while (true) {
              val read = input.read(buffer)
              if (read <= 0) break
              total += read
              if (total > readCapBytes) {
                return@withContext AttachmentReadOutcome.TooLarge
              }
              out.write(buffer, 0, read)
            }
            out.toByteArray()
          }
        } catch (_: Exception) {
          null
        } ?: return@withContext AttachmentReadOutcome.EmptyOrUnreadable

      if (rawBytes.isEmpty()) {
        return@withContext AttachmentReadOutcome.EmptyOrUnreadable
      }

      val isImage = expectImage || resolvedMime.startsWith("image/", ignoreCase = true)
      val defaultName =
        if (isImage) {
          val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(resolvedMime) ?: "jpg"
          "photo_${System.currentTimeMillis()}.$ext"
        } else {
          "document_${System.currentTimeMillis()}"
        }
      val sanitizedOriginalName = sanitizeFileName(queriedName ?: defaultName)

      val finalPayload =
        if (expectImage) {
          ImageAttachmentCompressor.compressPickedImageIfBeneficial(
            rawBytes = rawBytes,
            originalMimeType = resolvedMime,
            originalFileName = sanitizedOriginalName,
          )
        } else {
          CompressedImagePayload(
            bytes = rawBytes,
            mimeType = resolvedMime,
            fileName = sanitizedOriginalName,
            wasCompressed = false,
          )
        }

      if (finalPayload.bytes.size.toLong() > AttachmentCodec.MAX_ATTACHMENT_BYTES) {
        return@withContext AttachmentReadOutcome.TooLarge
      }

      AttachmentReadOutcome.Success(
        LoadedAttachmentFile(
          uriString = uri.toString(),
          fileName = sanitizeFileName(finalPayload.fileName),
          mimeType = finalPayload.mimeType,
          sizeBytes = finalPayload.bytes.size.toLong(),
          isImage = isImage,
          bytes = finalPayload.bytes,
        )
      )
    }

  suspend fun saveAttachmentBytes(
    uid: String,
    messageId: String,
    fileName: String,
    bytes: ByteArray,
  ): String =
    withContext(Dispatchers.IO) {
      val msgDir = File(userMediaRoot(uid), sanitizePathSegment(messageId))
      msgDir.mkdirs()
      val targetFile = File(msgDir, sanitizeFileName(fileName))
      targetFile.writeBytes(bytes)
      targetFile.absolutePath
    }

  suspend fun deleteAttachmentFile(localMediaPath: String?) =
    withContext(Dispatchers.IO) {
      if (localMediaPath.isNullOrBlank()) return@withContext
      runCatching {
        val target = File(localMediaPath)
        val parent = target.parentFile
        target.delete()
        if (parent != null && parent.isDirectory && parent.listFiles().isNullOrEmpty()) {
          parent.delete()
        }
      }
    }

  suspend fun deleteUserAttachmentFile(
    uid: String,
    localMediaPath: String?,
  ): Boolean =
    withContext(Dispatchers.IO) {
      if (uid.isBlank() || localMediaPath.isNullOrBlank()) return@withContext true
      if (!isPathWithinUserMediaRoot(uid, localMediaPath)) return@withContext false
      deleteAttachmentFile(localMediaPath)
      !runCatching { File(localMediaPath).exists() }.getOrDefault(true)
    }

  suspend fun cleanupOrphanedMediaFiles(
    uid: String,
    referencedFilePaths: Set<String>,
    protectedMessageIds: Set<String>,
  ): Int =
    withContext(Dispatchers.IO) {
      if (uid.isBlank()) return@withContext 0
      val root = userMediaRoot(uid)
      if (!root.exists() || !root.isDirectory) return@withContext 0

      val protectedDirNames = protectedMessageIds.map { sanitizePathSegment(it) }.toSet()
      val canonicalReferenced =
        referencedFilePaths
          .mapNotNull { runCatching { File(it).canonicalPath }.getOrNull() }
          .filter { isPathWithinUserMediaRoot(uid, it) }
          .toSet()

      var deletedCount = 0
      val children = root.listFiles() ?: return@withContext 0
      for (entry in children) {
        if (entry.isDirectory) {
          if (entry.name in protectedDirNames) continue
          val nestedFiles = entry.listFiles().orEmpty()
          for (file in nestedFiles) {
            if (!file.isFile) continue
            val canonical = runCatching { file.canonicalPath }.getOrNull() ?: continue
            if (canonical !in canonicalReferenced && isPathWithinUserMediaRoot(uid, canonical)) {
              if (runCatching { file.delete() }.getOrDefault(false)) {
                deletedCount++
              }
            }
          }
          if (entry.listFiles().isNullOrEmpty()) {
            runCatching { entry.delete() }
          }
        } else if (entry.isFile) {
          val canonical = runCatching { entry.canonicalPath }.getOrNull() ?: continue
          if (canonical !in canonicalReferenced && isPathWithinUserMediaRoot(uid, canonical)) {
            if (runCatching { entry.delete() }.getOrDefault(false)) {
              deletedCount++
            }
          }
        }
      }
      deletedCount
    }

  fun isPathWithinUserMediaRoot(
    uid: String,
    localMediaPath: String,
  ): Boolean =
    runCatching {
      val rootCanonical = userMediaRoot(uid).canonicalPath
      val targetCanonical = File(localMediaPath).canonicalPath
      targetCanonical.startsWith("$rootCanonical${File.separator}")
    }.getOrDefault(false)

  fun relativePathForUserMedia(
    uid: String,
    localMediaPath: String?,
  ): String? {
    if (uid.isBlank() || localMediaPath.isNullOrBlank()) return null
    return runCatching {
      val rootCanonical = userMediaRoot(uid).canonicalPath
      val targetFile = File(localMediaPath)
      val targetCanonical = targetFile.canonicalPath
      val prefix = "$rootCanonical${File.separator}"
      if (!targetCanonical.startsWith(prefix)) return@runCatching null
      val relative = targetCanonical.removePrefix(prefix).replace(File.separatorChar, '/')
      if (!isSafeRelativeMediaPath(relative)) null else relative
    }.getOrNull()
  }

  fun resolveSafeUserMediaFile(
    uid: String,
    relativePath: String,
  ): File? {
    if (uid.isBlank() || !isSafeRelativeMediaPath(relativePath)) return null
    return runCatching {
      val root = userMediaRoot(uid)
      val rootCanonical = root.canonicalPath
      val candidate = File(root, relativePath.replace('/', File.separatorChar))
      val candidateCanonical = candidate.canonicalPath
      if (!candidateCanonical.startsWith("$rootCanonical${File.separator}")) {
        null
      } else {
        candidate
      }
    }.getOrNull()
  }

  suspend fun listUserMediaFiles(uid: String): List<UserMediaFileEntry> =
    withContext(Dispatchers.IO) {
      if (uid.isBlank()) return@withContext emptyList()
      val root = userMediaRoot(uid)
      if (!root.exists() || !root.isDirectory) return@withContext emptyList()
      val rootCanonical = runCatching { root.canonicalPath }.getOrNull() ?: return@withContext emptyList()
      val prefix = "$rootCanonical${File.separator}"
      val results = mutableListOf<UserMediaFileEntry>()
      root.walkTopDown().forEach { file ->
        if (!file.isFile) return@forEach
        val canonical = runCatching { file.canonicalPath }.getOrNull() ?: return@forEach
        if (!canonical.startsWith(prefix)) return@forEach
        val relative = canonical.removePrefix(prefix).replace(File.separatorChar, '/')
        if (!isSafeRelativeMediaPath(relative)) return@forEach
        val size = file.length()
        if (size >= 0L) {
          results.add(
            UserMediaFileEntry(
              relativePath = relative,
              file = file,
              sizeBytes = size,
            )
          )
        }
      }
      results.sortedBy { it.relativePath }
    }

  suspend fun replaceUserMediaFromStaging(
    uid: String,
    stagingRoot: File,
    relativePaths: List<String>,
  ) =
    withContext(Dispatchers.IO) {
      val userRoot = userMediaRoot(uid)
      val stagingCanonical = stagingRoot.canonicalPath
      val userRootCanonical = userRoot.canonicalPath
      userRoot.mkdirs()

      // First verify every staged source file resolves strictly inside stagingRoot.
      val verifiedPairs =
        relativePaths.map { rel ->
          require(isSafeRelativeMediaPath(rel)) { "Unsafe media path in backup." }
          val src = File(stagingRoot, rel.replace('/', File.separatorChar))
          require(src.canonicalPath.startsWith("$stagingCanonical${File.separator}") && src.isFile) {
            "Staged media file missing or escaped staging root."
          }
          val dst = File(userRoot, rel.replace('/', File.separatorChar))
          require(dst.canonicalPath.startsWith("$userRootCanonical${File.separator}")) {
            "Target media file escaped user media root."
          }
          src to dst
        }

      // Clear existing user media only after all staging checks passed.
      if (userRoot.exists()) {
        userRoot.listFiles()?.forEach { child ->
          runCatching { child.deleteRecursively() }
        }
      }
      userRoot.mkdirs()

      for ((src, dst) in verifiedPairs) {
        dst.parentFile?.mkdirs()
        src.inputStream().use { input ->
          dst.outputStream().use { output ->
            input.copyTo(output, bufferSize = 32 * 1024)
          }
        }
      }
    }

  suspend fun wipeUserMedia(uid: String) =
    withContext(Dispatchers.IO) {
      runCatching { userMediaRoot(uid).deleteRecursively() }
    }

  fun openDocumentWithIntent(
    context: Context,
    localMediaPath: String,
    mimeType: String?,
  ): Boolean {
    val file = File(localMediaPath)
    if (!file.exists() || !file.isFile) return false
    return runCatching {
      val authority = "${context.packageName}.fileprovider"
      val contentUri = FileProvider.getUriForFile(context, authority, file)
      val resolvedMime =
        mimeType?.takeIf { it.isNotBlank() && it != "application/octet-stream" }
          ?: inferMimeFromFileName(file.name)
          ?: "*/*"
      val intent =
        Intent(Intent.ACTION_VIEW).apply {
          setDataAndType(contentUri, resolvedMime)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
          if (context !is android.app.Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
        }
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }

  private fun userMediaRoot(uid: String): File =
    File(File(appContext.filesDir, MEDIA_DIR_NAME), vaultScopeForUid(uid))

  companion object {
    private const val MEDIA_DIR_NAME = "amka_media"
    private const val MAX_RAW_IMAGE_READ_BYTES = 50_000_000L

    fun sanitizeFileName(raw: String): String {
      val trimmed = raw.trim().replace('/', '_').replace('\\', '_').replace("..", "_")
      val cleaned = trimmed.filter { ch -> ch >= ' ' && ch != '\u007F' }
      return cleaned.ifBlank { "attachment" }.take(120)
    }

    private fun sanitizePathSegment(raw: String): String =
      raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "msg" }.take(128)

    fun isSafeRelativeMediaPath(relativePath: String): Boolean {
      if (relativePath.isBlank()) return false
      if (relativePath.startsWith("/") || relativePath.startsWith("\\")) return false
      if (relativePath.contains('\\') || relativePath.contains('\u0000')) return false
      val segments = relativePath.split('/')
      if (segments.any { it.isBlank() || it == "." || it == ".." }) return false
      return true
    }

    fun inferMimeFromFileName(fileName: String?): String? {
      val ext = fileName?.substringAfterLast('.', "")?.lowercase()?.takeIf { it.isNotBlank() } ?: return null
      return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
    }

    fun formatFileSize(bytes: Long): String =
      when {
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${(bytes / 1024L).coerceAtLeast(1L)} KB"
        else -> String.format(java.util.Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
      }
  }
}
