package com.amka.ubayusuf.data.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import com.amka.ubayusuf.BuildConfig
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.google.firebase.firestore.DocumentSnapshot
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface ApkPrepareAndInstallOutcome {
  data object InstallerLaunched : ApkPrepareAndInstallOutcome
  data object UnknownSourcesPermissionRequired : ApkPrepareAndInstallOutcome
  data class Failed(
    val reason: AppUpdateErrorReason,
    val detail: String? = null,
  ) : ApkPrepareAndInstallOutcome
}

class AppUpdateRepository(
  private val appContext: Context,
  private val sparkProvider: FirebaseSparkProvider,
  private val prefsRepo: UserPreferencesRepository,
  private val installedVersionCode: Int = BuildConfig.VERSION_CODE,
  private val clockMs: () -> Long = { System.currentTimeMillis() },
) {

  private val updatesDir: File
    get() = File(appContext.cacheDir, UPDATES_CACHE_DIR_NAME)

  @Volatile
  private var launchedApkPath: String? = null

  suspend fun checkForUpdates(manual: Boolean): AppUpdateCheckOutcome =
    withContext(Dispatchers.IO) {
      val nowMs = clockMs()
      val prefs = prefsRepo.preferences.first()
      if (!AppUpdatePolicy.shouldRunCheck(nowMs, prefs.lastUpdateCheckAtMs, manual)) {
        return@withContext AppUpdateCheckOutcome.Throttled
      }

      val db = sparkProvider.firestore
      if (db == null) {
        return@withContext AppUpdateCheckOutcome.Error("Firebase is not configured.")
      }

      try {
        val snap =
          db.collection(COLLECTION_APP_CONFIG)
            .document(DOC_LATEST)
            .get()
            .await()

        prefsRepo.recordUpdateCheck(nowMs)

        if (!snap.exists()) {
          return@withContext AppUpdateCheckOutcome.UpToDate
        }

        val metadata = parseAndValidateSnapshot(snap)
          ?: return@withContext AppUpdateCheckOutcome.UpToDate

        if (!AppUpdatePolicy.isNewerVersion(metadata.versionCode, installedVersionCode)) {
          return@withContext AppUpdateCheckOutcome.UpToDate
        }

        val snoozed =
          if (manual) false
          else {
            AppUpdatePolicy.isVersionSnoozed(
              versionCode = metadata.versionCode,
              snoozedVersionCode = prefs.snoozedUpdateVersionCode,
              snoozedAtMs = prefs.snoozedUpdateAtMs,
              nowMs = nowMs,
            )
          }

        AppUpdateCheckOutcome.UpdateAvailable(metadata = metadata, isSnoozed = snoozed)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.w(TAG, "Update check failed: ${e.message}", e)
        AppUpdateCheckOutcome.Error(e.message ?: "Update check failed.")
      }
    }

  suspend fun snoozeVersion(versionCode: Int) {
    prefsRepo.snoozeUpdateVersion(versionCode = versionCode, timestampMs = clockMs())
  }

  suspend fun cleanupStaleUpdates() =
    withContext(Dispatchers.IO) {
      launchedApkPath = null
      runCatching {
        val dir = updatesDir
        if (dir.exists()) {
          dir.deleteRecursively()
        }
      }
      Unit
    }

  suspend fun cleanupLaunchedApkIfReturned() =
    withContext(Dispatchers.IO) {
      val path = launchedApkPath ?: return@withContext
      launchedApkPath = null
      runCatching { File(path).delete() }
      Unit
    }

  suspend fun downloadVerifyAndInstall(
    metadata: AppUpdateMetadata,
    activityContext: Context,
    onProgress: (downloadedBytes: Long, totalBytes: Long, progress: Float?) -> Unit,
    onVerifying: () -> Unit,
  ): ApkPrepareAndInstallOutcome =
    withContext(Dispatchers.IO) {
      if (!AppUpdatePolicy.isValidHttpsUrl(metadata.downloadUrl)) {
        return@withContext ApkPrepareAndInstallOutcome.Failed(
          AppUpdateErrorReason.DOWNLOAD_FAILED,
          "Download URL must use HTTPS.",
        )
      }

      val targetDir = updatesDir.apply { mkdirs() }
      val apkFile = File(targetDir, "amka-${metadata.versionCode}.apk")

      // If this exact APK was already downloaded and still passes full verification
      // (e.g., user just returned from granting Unknown App Sources permission), reuse it.
      val alreadyVerified = apkFile.exists() && apkFile.isFile &&
        apkFile.length() == metadata.sizeBytes &&
        AppUpdatePolicy.computeFileSha256(apkFile) == metadata.sha256

      if (!alreadyVerified) {
        cleanupDirExcept(targetDir, keepFile = null)
        val partFile = File(targetDir, "amka-${metadata.versionCode}.apk.part")
        try {
          downloadHttpsFile(
            urlStr = metadata.downloadUrl,
            expectedSizeBytes = metadata.sizeBytes,
            destFile = partFile,
            onProgress = onProgress,
          )
          if (partFile.length() != metadata.sizeBytes) {
            partFile.delete()
            return@withContext ApkPrepareAndInstallOutcome.Failed(
              AppUpdateErrorReason.SIZE_MISMATCH,
              "Expected ${metadata.sizeBytes} bytes but received ${partFile.length()} bytes.",
            )
          }
          if (!partFile.renameTo(apkFile)) {
            partFile.copyTo(apkFile, overwrite = true)
            partFile.delete()
          }
        } catch (e: CancellationException) {
          partFile.delete()
          apkFile.delete()
          throw e
        } catch (e: Exception) {
          partFile.delete()
          apkFile.delete()
          Log.w(TAG, "APK download failed: ${e.message}", e)
          return@withContext ApkPrepareAndInstallOutcome.Failed(
            AppUpdateErrorReason.DOWNLOAD_FAILED,
            e.message,
          )
        }
      }

      onVerifying()

      return@withContext verifyAndLaunchInstaller(apkFile = apkFile, metadata = metadata, activityContext = activityContext)
    }

  suspend fun retryInstallExistingApk(
    metadata: AppUpdateMetadata,
    activityContext: Context,
  ): ApkPrepareAndInstallOutcome =
    withContext(Dispatchers.IO) {
      val apkFile = File(updatesDir, "amka-${metadata.versionCode}.apk")
      if (!apkFile.exists() || !apkFile.isFile) {
        return@withContext ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.DOWNLOAD_FAILED)
      }
      verifyAndLaunchInstaller(apkFile = apkFile, metadata = metadata, activityContext = activityContext)
    }

  private suspend fun verifyAndLaunchInstaller(
    apkFile: File,
    metadata: AppUpdateMetadata,
    activityContext: Context,
  ): ApkPrepareAndInstallOutcome {
    try {
      if (apkFile.length() != metadata.sizeBytes) {
        apkFile.delete()
        return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.SIZE_MISMATCH)
      }

      if (!AppUpdatePolicy.verifyFileSha256OrDelete(apkFile, metadata.sha256)) {
        Log.w(TAG, "APK SHA-256 mismatch; cached file deleted.")
        return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.SHA256_MISMATCH)
      }

      val pm = appContext.packageManager
      val archiveInfo = getArchivePackageInfo(pm, apkFile.absolutePath)
      if (archiveInfo == null) {
        apkFile.delete()
        return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.INVALID_APK)
      }

      if (archiveInfo.packageName != appContext.packageName) {
        apkFile.delete()
        Log.w(TAG, "APK packageName mismatch: ${archiveInfo.packageName} != ${appContext.packageName}")
        return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.PACKAGE_MISMATCH)
      }

      val installedInfo = getInstalledPackageInfo(pm, appContext.packageName)
      val installedDigests = installedInfo?.let(::extractSigningCertSha256Digests).orEmpty()
      val archiveDigests = extractSigningCertSha256Digests(archiveInfo)

      if (installedDigests.isEmpty() || archiveDigests.isEmpty() || installedDigests != archiveDigests) {
        apkFile.delete()
        Log.w(TAG, "APK signing certificate mismatch; aborting update install.")
        return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.SIGNING_KEY_MISMATCH)
      }

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !pm.canRequestPackageInstalls()) {
        withContext(Dispatchers.Main) {
          openUnknownSourcesSettings(activityContext)
        }
        return ApkPrepareAndInstallOutcome.UnknownSourcesPermissionRequired
      }

      val launched =
        withContext(Dispatchers.Main) {
          runCatching {
            val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", apkFile)
            val installIntent =
              Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, APK_MIME_TYPE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
              }
            activityContext.startActivity(installIntent)
            true
          }.onFailure { err ->
            Log.w(TAG, "Failed to launch system APK installer: ${err.message}", err)
          }.getOrDefault(false)
        }

      if (!launched) {
        apkFile.delete()
        return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.INSTALL_LAUNCH_FAILED)
      }

      // Defer deletion until the user returns from the system installer (or next check/startup)
      // so PackageInstaller can stream the APK via FileProvider without hitting ENOENT.
      launchedApkPath = apkFile.absolutePath
      return ApkPrepareAndInstallOutcome.InstallerLaunched
    } catch (e: CancellationException) {
      apkFile.delete()
      throw e
    } catch (e: Exception) {
      apkFile.delete()
      Log.w(TAG, "APK verification/install failed: ${e.message}", e)
      return ApkPrepareAndInstallOutcome.Failed(AppUpdateErrorReason.INVALID_APK, e.message)
    }
  }

  fun openUnknownSourcesSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val intent =
        Intent(
          Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
          Uri.parse("package:${appContext.packageName}"),
        ).apply {
          if (context !is android.app.Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
        }
      runCatching { context.startActivity(intent) }
        .onFailure { Log.w(TAG, "Unable to open unknown sources settings: ${it.message}", it) }
    }
  }

  private suspend fun downloadHttpsFile(
    urlStr: String,
    expectedSizeBytes: Long,
    destFile: File,
    onProgress: (downloadedBytes: Long, totalBytes: Long, progress: Float?) -> Unit,
  ) {
    var currentUrl = urlStr
    var redirects = 0
    var connection: HttpURLConnection? = null

    try {
      while (true) {
        coroutineContext.ensureActive()
        if (!AppUpdatePolicy.isValidHttpsUrl(currentUrl)) {
          throw IOException("Refused non-HTTPS URL during download.")
        }
        val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
          instanceFollowRedirects = false
          connectTimeout = CONNECT_TIMEOUT_MS
          readTimeout = READ_TIMEOUT_MS
          requestMethod = "GET"
          setRequestProperty("Accept", "application/vnd.android.package-archive, application/octet-stream")
        }
        connection = conn
        conn.connect()

        val code = conn.responseCode
        if (code in 300..399) {
          val location = conn.getHeaderField("Location")?.trim()
          conn.disconnect()
          if (location.isNullOrBlank() || redirects >= MAX_REDIRECTS) {
            throw IOException("Invalid or too many HTTP redirects ($code).")
          }
          val resolved = URL(URL(currentUrl), location).toString()
          if (!resolved.startsWith("https://")) {
            throw IOException("Blocked redirect to non-HTTPS URL.")
          }
          currentUrl = resolved
          redirects++
          continue
        }

        if (code !in 200..299) {
          throw IOException("HTTP $code while downloading update.")
        }

        val contentLength = conn.contentLengthLong.takeIf { it > 0L } ?: expectedSizeBytes
        var totalDownloaded = 0L
        var lastReportedBytes = -1L

        conn.inputStream.use { input ->
          FileOutputStream(destFile).use { output ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
              coroutineContext.ensureActive()
              val read = input.read(buffer)
              if (read <= 0) break
              totalDownloaded += read
              if (totalDownloaded > AppUpdatePolicy.MAX_APK_DOWNLOAD_BYTES) {
                throw IOException("Downloaded APK exceeds maximum allowed size.")
              }
              output.write(buffer, 0, read)

              if (totalDownloaded - lastReportedBytes >= PROGRESS_STEP_BYTES || totalDownloaded == contentLength) {
                lastReportedBytes = totalDownloaded
                val progress =
                  if (contentLength > 0L) (totalDownloaded.toFloat() / contentLength.toFloat()).coerceIn(0f, 1f)
                  else null
                onProgress(totalDownloaded, contentLength, progress)
              }
            }
            output.fd.sync()
          }
        }
        break
      }
    } finally {
      connection?.disconnect()
    }
  }

  private fun parseAndValidateSnapshot(snap: DocumentSnapshot): AppUpdateMetadata? {
    val data = snap.data ?: return null
    val versionCode = (data["versionCode"] as? Number)?.toLong()
    val versionName = data["versionName"] as? String
    val downloadUrl = data["downloadUrl"] as? String
    val sha256 = data["sha256"] as? String
    val sizeBytes = (data["sizeBytes"] as? Number)?.toLong()
    val changelog = data["changelog"] as? String

    return when (
      val res =
        AppUpdatePolicy.validateRawFields(
          versionCode = versionCode,
          versionName = versionName,
          downloadUrl = downloadUrl,
          sha256 = sha256,
          sizeBytes = sizeBytes,
          changelog = changelog,
        )
    ) {
      is UpdateMetadataValidationResult.Valid -> res.metadata
      is UpdateMetadataValidationResult.Invalid -> {
        Log.w(TAG, "Ignoring malformed /appConfig/latest document: ${res.reason}")
        null
      }
    }
  }

  private fun cleanupDirExcept(dir: File, keepFile: File?) {
    dir.listFiles()?.forEach { child ->
      if (keepFile == null || child.absolutePath != keepFile.absolutePath) {
        runCatching { child.deleteRecursively() }
      }
    }
  }

  @Suppress("DEPRECATION")
  private fun getInstalledPackageInfo(pm: PackageManager, packageName: String): PackageInfo? =
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
      } else {
        pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
      }
    }.getOrNull()

  @Suppress("DEPRECATION")
  private fun getArchivePackageInfo(pm: PackageManager, apkPath: String): PackageInfo? =
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.getPackageArchiveInfo(
          apkPath,
          PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong()),
        )
      } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        pm.getPackageArchiveInfo(apkPath, PackageManager.GET_SIGNING_CERTIFICATES)
      } else {
        pm.getPackageArchiveInfo(apkPath, PackageManager.GET_SIGNATURES)
      }
    }.getOrNull()

  @Suppress("DEPRECATION")
  private fun extractSigningCertSha256Digests(info: PackageInfo): Set<String> {
    val signatures =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val signingInfo = info.signingInfo ?: return emptySet()
        val active = signingInfo.apkContentsSigners
        if (active != null && active.isNotEmpty()) active
        else signingInfo.signingCertificateHistory
      } else {
        info.signatures
      } ?: return emptySet()
    return signatures.map { sig -> AppUpdatePolicy.sha256Hex(sig.toByteArray()) }.toSet()
  }

  companion object {
    private const val TAG = "AmKaUpdate"
    private const val COLLECTION_APP_CONFIG = "appConfig"
    private const val DOC_LATEST = "latest"
    private const val UPDATES_CACHE_DIR_NAME = "updates"
    private const val APK_MIME_TYPE = "application/vnd.android.package-archive"
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 30_000
    private const val MAX_REDIRECTS = 5
    private const val PROGRESS_STEP_BYTES = 32L * 1024L
  }
}
