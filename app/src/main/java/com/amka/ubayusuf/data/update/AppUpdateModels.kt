package com.amka.ubayusuf.data.update

import java.io.File
import java.io.InputStream
import java.net.URL
import java.security.MessageDigest

data class AppUpdateMetadata(
  val versionCode: Int,
  val versionName: String,
  val downloadUrl: String,
  val sha256: String,
  val sizeBytes: Long,
  val changelog: String?,
)

sealed interface UpdateMetadataValidationResult {
  data class Valid(val metadata: AppUpdateMetadata) : UpdateMetadataValidationResult
  data class Invalid(val reason: String) : UpdateMetadataValidationResult
}

sealed interface AppUpdateCheckOutcome {
  data object Throttled : AppUpdateCheckOutcome
  data object UpToDate : AppUpdateCheckOutcome
  data class UpdateAvailable(
    val metadata: AppUpdateMetadata,
    val isSnoozed: Boolean,
  ) : AppUpdateCheckOutcome
  data class Error(val message: String) : AppUpdateCheckOutcome
}

enum class AppUpdateErrorReason {
  DOWNLOAD_FAILED,
  SIZE_MISMATCH,
  SHA256_MISMATCH,
  INVALID_APK,
  PACKAGE_MISMATCH,
  SIGNING_KEY_MISMATCH,
  INSTALL_LAUNCH_FAILED,
}

sealed interface AppUpdateInstallState {
  data object Idle : AppUpdateInstallState
  data object Checking : AppUpdateInstallState
  data object UpToDate : AppUpdateInstallState
  data class Available(val metadata: AppUpdateMetadata) : AppUpdateInstallState
  data class Downloading(
    val metadata: AppUpdateMetadata,
    val progress: Float?,
    val downloadedBytes: Long,
    val totalBytes: Long,
  ) : AppUpdateInstallState
  data class Verifying(val metadata: AppUpdateMetadata) : AppUpdateInstallState
  data class PermissionRequired(val metadata: AppUpdateMetadata) : AppUpdateInstallState
  data class Error(
    val reason: AppUpdateErrorReason? = null,
    val detail: String? = null,
    val metadata: AppUpdateMetadata? = null,
  ) : AppUpdateInstallState
}

object AppUpdatePolicy {
  const val UPDATE_CHECK_INTERVAL_MS: Long = 24L * 60L * 60L * 1000L
  const val MAX_URL_LENGTH: Int = 500
  const val MAX_VERSION_NAME_LENGTH: Int = 64
  const val MAX_CHANGELOG_LENGTH: Int = 2000
  const val MAX_APK_DOWNLOAD_BYTES: Long = 500L * 1024L * 1024L

  private val SHA256_REGEX = Regex("^[0-9a-f]{64}$")

  fun isNewerVersion(remoteVersionCode: Int, installedVersionCode: Int): Boolean =
    remoteVersionCode > 0 && remoteVersionCode > installedVersionCode

  fun shouldRunCheck(nowMs: Long, lastCheckAtMs: Long, manual: Boolean): Boolean {
    if (manual) return true
    if (lastCheckAtMs <= 0L) return true
    val elapsed = nowMs - lastCheckAtMs
    return elapsed < 0L || elapsed >= UPDATE_CHECK_INTERVAL_MS
  }

  fun isVersionSnoozed(
    versionCode: Int,
    snoozedVersionCode: Int,
    snoozedAtMs: Long,
    nowMs: Long,
  ): Boolean {
    if (versionCode <= 0 || snoozedVersionCode != versionCode || snoozedAtMs <= 0L) return false
    val elapsed = nowMs - snoozedAtMs
    return elapsed in 0L until UPDATE_CHECK_INTERVAL_MS
  }

  fun isValidHttpsUrl(url: String?): Boolean {
    if (url.isNullOrBlank()) return false
    val trimmed = url.trim()
    if (trimmed.length > MAX_URL_LENGTH) return false
    if (!trimmed.startsWith("https://")) return false
    val parsed = runCatching { URL(trimmed) }.getOrNull() ?: return false
    return parsed.protocol.equals("https", ignoreCase = true) && parsed.host.isNotBlank()
  }

  fun validateRawFields(
    versionCode: Long?,
    versionName: String?,
    downloadUrl: String?,
    sha256: String?,
    sizeBytes: Long?,
    changelog: String?,
  ): UpdateMetadataValidationResult {
    if (versionCode == null || versionCode <= 0L || versionCode > Int.MAX_VALUE) {
      return UpdateMetadataValidationResult.Invalid("Invalid versionCode=$versionCode")
    }
    val trimmedVersionName = versionName?.trim().orEmpty()
    if (trimmedVersionName.isEmpty() || trimmedVersionName.length > MAX_VERSION_NAME_LENGTH) {
      return UpdateMetadataValidationResult.Invalid("Invalid versionName='$versionName'")
    }
    val trimmedUrl = downloadUrl?.trim().orEmpty()
    if (!isValidHttpsUrl(trimmedUrl)) {
      return UpdateMetadataValidationResult.Invalid("Invalid or non-HTTPS downloadUrl='$downloadUrl'")
    }
    val rawSha256 = sha256.orEmpty()
    if (!SHA256_REGEX.matches(rawSha256)) {
      return UpdateMetadataValidationResult.Invalid("Invalid sha256 digest format")
    }
    if (sizeBytes == null || sizeBytes <= 0L || sizeBytes > MAX_APK_DOWNLOAD_BYTES) {
      return UpdateMetadataValidationResult.Invalid("Invalid sizeBytes=$sizeBytes")
    }
    if (changelog != null && changelog.length > MAX_CHANGELOG_LENGTH) {
      return UpdateMetadataValidationResult.Invalid("Changelog exceeds $MAX_CHANGELOG_LENGTH chars")
    }
    val normalizedChangelog = changelog?.trim()?.takeIf { it.isNotEmpty() }
    return UpdateMetadataValidationResult.Valid(
      AppUpdateMetadata(
        versionCode = versionCode.toInt(),
        versionName = trimmedVersionName,
        downloadUrl = trimmedUrl,
        sha256 = rawSha256,
        sizeBytes = sizeBytes,
        changelog = normalizedChangelog,
      )
    )
  }

  fun sha256Hex(bytes: ByteArray): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
    return digest.joinToString("") { "%02x".format(it) }
  }

  fun computeFileSha256(file: File): String =
    file.inputStream().use { input -> computeStreamSha256(input) }

  fun verifyFileSha256OrDelete(file: File, expectedSha256: String): Boolean {
    if (!file.exists() || !file.isFile) return false
    val actual = runCatching { computeFileSha256(file) }.getOrNull()
    val matches = actual != null && actual == expectedSha256
    if (!matches) {
      file.delete()
    }
    return matches
  }

  fun computeStreamSha256(input: InputStream): String {
    val md = MessageDigest.getInstance("SHA-256")
    val buffer = ByteArray(16 * 1024)
    while (true) {
      val read = input.read(buffer)
      if (read <= 0) break
      md.update(buffer, 0, read)
    }
    return md.digest().joinToString("") { "%02x".format(it) }
  }
}
