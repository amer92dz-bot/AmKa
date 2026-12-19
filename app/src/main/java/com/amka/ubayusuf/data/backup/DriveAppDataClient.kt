package com.amka.ubayusuf.data.backup

import com.amka.ubayusuf.core.backup.BackupErrorKind
import com.amka.ubayusuf.core.backup.BackupException
import com.amka.ubayusuf.core.backup.BackupFormatConstants
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

data class DriveBackupMetadata(
  val fileId: String,
  val name: String,
  val sizeBytes: Long,
  val modifiedTimeIso: String?,
)

interface DriveAppDataPort {
  suspend fun listBackups(accessToken: String): List<DriveBackupMetadata>
  suspend fun findLatestBackup(accessToken: String): DriveBackupMetadata? =
    listBackups(accessToken).firstOrNull()
  suspend fun uploadNewBackupAndPruneOld(
    accessToken: String,
    sourceFile: File,
    onProgress: (bytesUploaded: Long, totalBytes: Long) -> Unit = { _, _ -> },
  ): DriveBackupMetadata
  suspend fun downloadBackup(
    accessToken: String,
    fileId: String,
    targetFile: File,
    onProgress: (bytesDownloaded: Long, totalBytes: Long) -> Unit = { _, _ -> },
  )
  suspend fun deleteBackup(accessToken: String, fileId: String)
}

@Serializable
private data class DriveFilesListResponse(
  val files: List<DriveFileItem> = emptyList(),
)

@Serializable
private data class DriveFileItem(
  val id: String = "",
  val name: String = "",
  val size: String? = null,
  val modifiedTime: String? = null,
)

@Serializable
private data class DriveFileCreateMetadata(
  val name: String,
  val parents: List<String>,
)

/**
 * Lightweight Google Drive REST v3 client strictly scoped to `appDataFolder`.
 *
 * Uses `HttpURLConnection` with strict timeouts, streaming I/O, and zero extra heavy SDKs.
 * Never logs OAuth access tokens, file contents, or response payloads.
 */
class HttpDriveAppDataClient(
  private val connectTimeoutMs: Int = DEFAULT_CONNECT_TIMEOUT_MS,
  private val readTimeoutMs: Int = DEFAULT_READ_TIMEOUT_MS,
) : DriveAppDataPort {

  private val jsonCodec = Json { ignoreUnknownKeys = true }

  override suspend fun listBackups(accessToken: String): List<DriveBackupMetadata> =
    withContext(Dispatchers.IO) {
      val query = URLEncoder.encode("name='${BackupFormatConstants.DRIVE_APPDATA_FILE_NAME}' and trashed=false", "UTF-8")
      val fields = URLEncoder.encode("files(id,name,size,modifiedTime)", "UTF-8")
      val orderBy = URLEncoder.encode("modifiedTime desc", "UTF-8")
      val endpoint =
        "$DRIVE_FILES_ENDPOINT?spaces=appDataFolder&q=$query&fields=$fields&orderBy=$orderBy&pageSize=10"
      val conn = openAuthorizedConnection(endpoint, method = "GET", accessToken = accessToken)
      try {
        val code = conn.responseCode
        if (code !in 200..299) {
          throw mapHttpError(code, "Unable to query Drive app data.")
        }
        val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val parsed = jsonCodec.decodeFromString<DriveFilesListResponse>(body)
        parsed.files
          .filter { it.id.isNotBlank() }
          .map { item ->
            DriveBackupMetadata(
              fileId = item.id,
              name = item.name.ifBlank { BackupFormatConstants.DRIVE_APPDATA_FILE_NAME },
              sizeBytes = item.size?.toLongOrNull() ?: 0L,
              modifiedTimeIso = item.modifiedTime,
            )
          }
      } catch (e: BackupException) {
        throw e
      } catch (e: CancellationException) {
        throw e
      } catch (e: IOException) {
        throw BackupException(BackupErrorKind.DRIVE_NETWORK_ERROR, "Network error accessing Google Drive.", e)
      } catch (e: Exception) {
        throw BackupException(BackupErrorKind.DRIVE_QUOTA_OR_API_ERROR, "Unable to parse Drive response.", e)
      } finally {
        conn.disconnect()
      }
    }

  override suspend fun uploadNewBackupAndPruneOld(
    accessToken: String,
    sourceFile: File,
    onProgress: (bytesUploaded: Long, totalBytes: Long) -> Unit,
  ): DriveBackupMetadata =
    withContext(Dispatchers.IO) {
      val existing = listBackups(accessToken)
      val totalBytes = sourceFile.length().coerceAtLeast(0L)
      val boundary = "amka_${System.nanoTime()}"
      val metadataJson =
        jsonCodec.encodeToString(
          DriveFileCreateMetadata.serializer(),
          DriveFileCreateMetadata(
            name = BackupFormatConstants.DRIVE_APPDATA_FILE_NAME,
            parents = listOf("appDataFolder"),
          ),
        )
      val preamble =
        (
          "--$boundary\r\n" +
            "Content-Type: application/json; charset=UTF-8\r\n\r\n" +
            "$metadataJson\r\n" +
            "--$boundary\r\n" +
            "Content-Type: ${BackupFormatConstants.EXPORT_MIME_TYPE}\r\n\r\n"
          ).toByteArray(Charsets.UTF_8)
      val closing = "\r\n--$boundary--\r\n".toByteArray(Charsets.UTF_8)
      val requestLength = preamble.size.toLong() + totalBytes + closing.size.toLong()

      val fields = URLEncoder.encode("id,name,size,modifiedTime", "UTF-8")
      val endpoint = "$DRIVE_UPLOAD_ENDPOINT?uploadType=multipart&fields=$fields"
      val conn = openAuthorizedConnection(endpoint, method = "POST", accessToken = accessToken)
      try {
        conn.doOutput = true
        conn.setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
        conn.setFixedLengthStreamingMode(requestLength)

        val coroutineCtx = currentCoroutineContext()
        BufferedOutputStream(conn.outputStream, STREAM_BUFFER_SIZE).use { out ->
          out.write(preamble)
          var uploaded = 0L
          BufferedInputStream(sourceFile.inputStream(), STREAM_BUFFER_SIZE).use { input ->
            val buf = ByteArray(STREAM_BUFFER_SIZE)
            while (true) {
              coroutineCtx.ensureActive()
              val read = input.read(buf)
              if (read <= 0) break
              out.write(buf, 0, read)
              uploaded += read
              onProgress(uploaded, totalBytes)
            }
          }
          out.write(closing)
          out.flush()
        }

        val code = conn.responseCode
        if (code !in 200..299) {
          throw mapHttpError(code, "Google Drive upload failed.")
        }
        val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val item = jsonCodec.decodeFromString<DriveFileItem>(body)
        if (item.id.isBlank()) {
          throw BackupException(BackupErrorKind.DRIVE_QUOTA_OR_API_ERROR, "Drive upload returned no file ID.")
        }

        // Only prune previous backups AFTER the new encrypted backup uploaded cleanly.
        for (old in existing) {
          if (old.fileId != item.id) {
            runCatching { deleteBackup(accessToken, old.fileId) }
          }
        }

        DriveBackupMetadata(
          fileId = item.id,
          name = item.name.ifBlank { BackupFormatConstants.DRIVE_APPDATA_FILE_NAME },
          sizeBytes = item.size?.toLongOrNull() ?: totalBytes,
          modifiedTimeIso = item.modifiedTime,
        )
      } catch (e: BackupException) {
        throw e
      } catch (e: CancellationException) {
        throw e
      } catch (e: IOException) {
        throw BackupException(BackupErrorKind.DRIVE_NETWORK_ERROR, "Network error uploading to Google Drive.", e)
      } catch (e: Exception) {
        throw BackupException(BackupErrorKind.DRIVE_QUOTA_OR_API_ERROR, "Google Drive upload error.", e)
      } finally {
        conn.disconnect()
      }
    }

  override suspend fun downloadBackup(
    accessToken: String,
    fileId: String,
    targetFile: File,
    onProgress: (bytesDownloaded: Long, totalBytes: Long) -> Unit,
  ) {
    withContext(Dispatchers.IO) {
      val safeId = URLEncoder.encode(fileId.trim(), "UTF-8")
      val endpoint = "$DRIVE_FILES_ENDPOINT/$safeId?alt=media"
      val conn = openAuthorizedConnection(endpoint, method = "GET", accessToken = accessToken)
      var succeeded = false
      try {
        val code = conn.responseCode
        if (code !in 200..299) {
          throw mapHttpError(code, "Google Drive download failed.")
        }
        val totalBytes = conn.contentLengthLong
        val coroutineCtx = currentCoroutineContext()
        targetFile.parentFile?.mkdirs()
        BufferedInputStream(conn.inputStream, STREAM_BUFFER_SIZE).use { input ->
          BufferedOutputStream(targetFile.outputStream(), STREAM_BUFFER_SIZE).use { out ->
            val buf = ByteArray(STREAM_BUFFER_SIZE)
            var downloaded = 0L
            while (true) {
              coroutineCtx.ensureActive()
              val read = input.read(buf)
              if (read <= 0) break
              out.write(buf, 0, read)
              downloaded += read
              onProgress(downloaded, totalBytes)
            }
            out.flush()
          }
        }
        succeeded = true
      } catch (e: BackupException) {
        throw e
      } catch (e: CancellationException) {
        throw e
      } catch (e: IOException) {
        throw BackupException(BackupErrorKind.DRIVE_NETWORK_ERROR, "Network error downloading from Google Drive.", e)
      } catch (e: Exception) {
        throw BackupException(BackupErrorKind.DRIVE_QUOTA_OR_API_ERROR, "Google Drive download error.", e)
      } finally {
        conn.disconnect()
        if (!succeeded) {
          runCatching { targetFile.delete() }
        }
      }
    }
  }

  override suspend fun deleteBackup(accessToken: String, fileId: String) {
    withContext(Dispatchers.IO) {
      val safeId = URLEncoder.encode(fileId.trim(), "UTF-8")
      val endpoint = "$DRIVE_FILES_ENDPOINT/$safeId"
      val conn = openAuthorizedConnection(endpoint, method = "DELETE", accessToken = accessToken)
      try {
        val code = conn.responseCode
        if (code !in 200..299 && code != HttpURLConnection.HTTP_NOT_FOUND) {
          throw mapHttpError(code, "Google Drive delete failed.")
        }
      } finally {
        conn.disconnect()
      }
    }
  }

  private fun openAuthorizedConnection(
    endpoint: String,
    method: String,
    accessToken: String,
  ): HttpURLConnection {
    val conn = URL(endpoint).openConnection() as HttpURLConnection
    conn.requestMethod = method
    conn.connectTimeout = connectTimeoutMs
    conn.readTimeout = readTimeoutMs
    conn.useCaches = false
    conn.instanceFollowRedirects = false
    conn.setRequestProperty("Authorization", "Bearer $accessToken")
    conn.setRequestProperty("Accept", "application/json")
    return conn
  }

  private fun mapHttpError(code: Int, fallback: String): BackupException =
    when (code) {
      HttpURLConnection.HTTP_UNAUTHORIZED, HttpURLConnection.HTTP_FORBIDDEN ->
        BackupException(BackupErrorKind.DRIVE_AUTH_DENIED, "Google Drive access was denied or expired.")
      HttpURLConnection.HTTP_NOT_FOUND ->
        BackupException(BackupErrorKind.BACKUP_NOT_FOUND, "No AmKa backup was found in Google Drive.")
      else ->
        BackupException(BackupErrorKind.DRIVE_QUOTA_OR_API_ERROR, "$fallback (HTTP $code)")
    }

  companion object {
    private const val DRIVE_FILES_ENDPOINT = "https://www.googleapis.com/drive/v3/files"
    private const val DRIVE_UPLOAD_ENDPOINT = "https://www.googleapis.com/upload/drive/v3/files"
    private const val DEFAULT_CONNECT_TIMEOUT_MS = 20_000
    private const val DEFAULT_READ_TIMEOUT_MS = 60_000
    private const val STREAM_BUFFER_SIZE = 32 * 1024
  }
}
