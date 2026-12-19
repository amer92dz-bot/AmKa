package com.amka.ubayusuf.data.backup

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.amka.ubayusuf.core.backup.BackupConversationRecord
import com.amka.ubayusuf.core.backup.BackupCrypto
import com.amka.ubayusuf.core.backup.BackupErrorKind
import com.amka.ubayusuf.core.backup.BackupException
import com.amka.ubayusuf.core.backup.BackupFormatConstants
import com.amka.ubayusuf.core.backup.BackupLocalContactRecord
import com.amka.ubayusuf.core.backup.BackupManifest
import com.amka.ubayusuf.core.backup.BackupMediaEntry
import com.amka.ubayusuf.core.backup.BackupMessageRecord
import com.amka.ubayusuf.core.backup.BackupPreferencesRecord
import com.amka.ubayusuf.core.backup.BackupPreviewSummary
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.messaging.LocalAttachmentStorage
import com.amka.ubayusuf.data.messaging.UserMediaFileEntry
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.ByteArrayInputStream
import java.io.DataInputStream
import java.io.EOFException
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.InputStream
import java.io.SequenceInputStream
import java.nio.ByteBuffer
import java.security.MessageDigest
import java.util.Collections
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

data class BackupRestoreResult(
  val summary: BackupPreviewSummary,
  val privacySettings: Pair<Boolean?, Boolean?>,
  val needsLocalIdentityRecovery: Boolean,
)

data class BackupCreationResult(
  val summary: BackupPreviewSummary,
  val encryptedSizeBytes: Long,
  val driveMetadata: DriveBackupMetadata? = null,
)

/**
 * Orchestrates encrypted local backup creation, inspection, and atomic restore for both
 * Google Drive `appDataFolder` and manual SAF export/import.
 *
 * Security invariants:
 * - Zero plaintext ever hits disk during backup creation (streamed directly into AES-256-GCM).
 * - Signal keys/sessions/prekeys, Android Keystore keys, tokens, passwords, and other users'
 *   media are strictly excluded.
 * - Restore verifies every chunk's AES-GCM tag, header AAD, owner UID match, schema bounds,
 *   media path confinement, and SHA-256 before mutating live database, preferences, or media.
 */
class BackupRepository(
  private val appContext: Context,
  private val databaseProvider: AmKaDatabaseProvider,
  private val prefsRepo: UserPreferencesRepository,
  private val attachmentStorage: LocalAttachmentStorage,
  val driveClient: DriveAppDataPort = HttpDriveAppDataClient(),
  private val clockMs: () -> Long = { System.currentTimeMillis() },
  private val pbkdf2Iterations: Int = BackupFormatConstants.DEFAULT_PBKDF2_ITERATIONS,
  private val chunkSizeBytes: Int = BackupFormatConstants.DEFAULT_CHUNK_SIZE_BYTES,
) {
  private val jsonCodec = Json { ignoreUnknownKeys = true }

  private fun stageRootDir(): File = File(appContext.cacheDir, STAGE_DIR_NAME)

  private fun newStageDir(): File =
    File(stageRootDir(), UUID.randomUUID().toString()).apply { mkdirs() }

  fun clearStagingArtifacts() {
    runCatching { stageRootDir().deleteRecursively() }
  }

  /**
   * Builds and encrypts a backup for [uid] directly into [targetFile].
   * Never writes plaintext manifest or unencrypted media copies to disk.
   */
  suspend fun createEncryptedBackupToFile(
    uid: String,
    password: CharArray,
    includeMedia: Boolean,
    hideOnlineStatus: Boolean?,
    hideLastSeen: Boolean?,
    targetFile: File,
    onProgress: (Float) -> Unit = {},
  ): BackupCreationResult =
    withContext(Dispatchers.IO) {
      if (password.size < BackupFormatConstants.MIN_PASSWORD_LENGTH) {
        throw BackupException(
          BackupErrorKind.PASSWORD_TOO_SHORT,
          "Backup password must be at least ${BackupFormatConstants.MIN_PASSWORD_LENGTH} characters.",
        )
      }
      val nowMs = clockMs()
      val db = databaseProvider.getDatabaseForUser(uid)
      val prefs = prefsRepo.preferences.first()
      val conversations = db.conversationDao().getAllConversationsOnce()
      val allMessages = db.messageDao().getAllMessagesOnce()
      val activeMessages = allMessages.filter { it.expiresAtMs > nowMs }
      val expiredSkipped = allMessages.size - activeMessages.size
      val contacts = prefsRepo.getLocalContacts(uid)
      val declinedPeers = prefsRepo.getDeclinedPeerUids(uid)

      val mediaFiles: List<UserMediaFileEntry> =
        if (includeMedia) attachmentStorage.listUserMediaFiles(uid) else emptyList()
      val mediaEntries = mutableListOf<BackupMediaEntry>()
      val mediaRelativeSet = mutableSetOf<String>()
      var totalMediaBytes = 0L

      val mimeByRelativePath = mutableMapOf<String, String>()
      activeMessages.forEach { msg ->
        val rel = attachmentStorage.relativePathForUserMedia(uid, msg.localMediaPath)
        val mime = msg.mediaType?.takeIf { it.isNotBlank() }
        if (rel != null && mime != null) {
          mimeByRelativePath[rel] = mime
        }
      }

      for (entry in mediaFiles) {
        currentCoroutineContext().ensureActive()
        if (entry.sizeBytes > BackupFormatConstants.MAX_MEDIA_FILE_BYTES) {
          throw BackupException(
            BackupErrorKind.MEDIA_INTEGRITY_FAILED,
            "An attachment exceeds the backup file size limit.",
          )
        }
        totalMediaBytes += entry.sizeBytes
        if (totalMediaBytes > BackupFormatConstants.MAX_TOTAL_MEDIA_BYTES) {
          throw BackupException(
            BackupErrorKind.MEDIA_INTEGRITY_FAILED,
            "Total media size exceeds the backup limit.",
          )
        }
        val (readBytes, sha256) =
          BufferedInputStream(entry.file.inputStream(), STREAM_BUF_SIZE).use { input ->
            BackupCrypto.sha256Hex(input)
          }
        if (readBytes != entry.sizeBytes) {
          throw BackupException(
            BackupErrorKind.MEDIA_INTEGRITY_FAILED,
            "Media file changed while creating backup.",
          )
        }
        mediaEntries.add(
          BackupMediaEntry(
            relativePath = entry.relativePath,
            sizeBytes = readBytes,
            sha256Hex = sha256,
            mimeType = mimeByRelativePath[entry.relativePath],
          )
        )
        mediaRelativeSet.add(entry.relativePath)
      }

      val manifest =
        BackupManifest(
          formatVersion = BackupFormatConstants.FORMAT_VERSION,
          dbSchemaVersion = BackupFormatConstants.CURRENT_DB_SCHEMA_VERSION,
          ownerUid = uid,
          createdAtMs = nowMs,
          conversations =
            conversations.map { conv ->
              BackupConversationRecord(
                conversationId = conv.conversationId,
                peerUid = conv.peerUid,
                peerNameSnapshot = conv.peerNameSnapshot,
                defaultExpiryMs = conv.defaultExpiryMs,
                peerIdentityChanged = conv.peerIdentityChanged,
                requestStatus = conv.requestStatus,
              )
            },
          messages =
            activeMessages.map { msg ->
              val relPath =
                if (includeMedia) {
                  attachmentStorage.relativePathForUserMedia(uid, msg.localMediaPath)
                    ?.takeIf { it in mediaRelativeSet }
                } else null
              BackupMessageRecord(
                messageId = msg.messageId,
                conversationId = msg.conversationId,
                senderUid = msg.senderUid,
                recipientUid = msg.recipientUid,
                bodyText = msg.bodyText,
                mediaType = msg.mediaType,
                mediaRelativePath = relPath,
                deliveryStatus = msg.deliveryStatus,
                sentAtMs = msg.sentAtMs,
                expiresAtMs = msg.expiresAtMs,
                isRead = msg.isRead,
                signalMsgType = msg.signalMsgType,
              )
            },
          localContacts =
            contacts.map { contact ->
              BackupLocalContactRecord(
                uid = contact.uid,
                username = contact.username,
                firstName = contact.firstName,
                lastName = contact.lastName,
                photoUrl = contact.photoUrl,
                addedAtMs = contact.addedAtMs,
              )
            },
          declinedPeerUids = declinedPeers.sorted(),
          preferences =
            BackupPreferencesRecord(
              themeMode = prefs.themeMode.name,
              language = prefs.language.name,
              hideOnlineStatus = hideOnlineStatus,
              hideLastSeen = hideLastSeen,
            ),
          mediaIncluded = includeMedia,
          mediaEntries = mediaEntries,
        )

      val manifestBytes = jsonCodec.encodeToString(BackupManifest.serializer(), manifest).toByteArray(Charsets.UTF_8)
      if (manifestBytes.size > BackupFormatConstants.MAX_MANIFEST_BYTES) {
        throw BackupException(BackupErrorKind.INVALID_FORMAT, "Backup metadata exceeds maximum supported size.")
      }
      val manifestLenPrefix = ByteBuffer.allocate(4).putInt(manifestBytes.size).array()
      val totalPlaintextBytes = 4L + manifestBytes.size.toLong() + totalMediaBytes

      val streamList = ArrayList<InputStream>(2 + mediaFiles.size)
      streamList.add(ByteArrayInputStream(manifestLenPrefix))
      streamList.add(ByteArrayInputStream(manifestBytes))
      mediaFiles.forEach { entry ->
        streamList.add(BufferedInputStream(FileInputStream(entry.file), STREAM_BUF_SIZE))
      }

      targetFile.parentFile?.mkdirs()
      var succeeded = false
      try {
        SequenceInputStream(Collections.enumeration(streamList)).use { plainIn ->
          BufferedOutputStream(targetFile.outputStream(), STREAM_BUF_SIZE).use { encOut ->
            BackupCrypto.encryptStream(
              plaintextInput = plainIn,
              encryptedOutput = encOut,
              password = password,
              iterations = pbkdf2Iterations,
              chunkSize = chunkSizeBytes,
              totalPlaintextBytes = totalPlaintextBytes,
              onProgress = { done, total ->
                if (total > 0L) {
                  onProgress((done.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                }
              },
            )
            encOut.flush()
          }
        }
        succeeded = true
      } finally {
        if (!succeeded) {
          runCatching { targetFile.delete() }
        }
      }

      val summary =
        BackupPreviewSummary(
          ownerUid = uid,
          createdAtMs = nowMs,
          conversationCount = manifest.conversations.size,
          messageCount = manifest.messages.size,
          expiredMessagesSkipped = expiredSkipped,
          contactCount = manifest.localContacts.size,
          mediaIncluded = includeMedia,
          mediaFileCount = mediaEntries.size,
          mediaTotalBytes = totalMediaBytes,
        )
      BackupCreationResult(
        summary = summary,
        encryptedSizeBytes = targetFile.length(),
      )
    }

  suspend fun backupToGoogleDrive(
    uid: String,
    password: CharArray,
    includeMedia: Boolean,
    hideOnlineStatus: Boolean?,
    hideLastSeen: Boolean?,
    accessToken: String,
    onProgress: (Float) -> Unit = {},
  ): BackupCreationResult =
    withContext(Dispatchers.IO) {
      val stageDir = newStageDir()
      val encryptedFile = File(stageDir, BackupFormatConstants.DRIVE_APPDATA_FILE_NAME)
      try {
        val created =
          createEncryptedBackupToFile(
            uid = uid,
            password = password,
            includeMedia = includeMedia,
            hideOnlineStatus = hideOnlineStatus,
            hideLastSeen = hideLastSeen,
            targetFile = encryptedFile,
            onProgress = { p -> onProgress(p * 0.55f) },
          )
        val driveMeta =
          driveClient.uploadNewBackupAndPruneOld(
            accessToken = accessToken,
            sourceFile = encryptedFile,
            onProgress = { uploaded, total ->
              val frac = if (total > 0L) uploaded.toFloat() / total.toFloat() else 1f
              onProgress((0.55f + frac * 0.45f).coerceIn(0f, 1f))
            },
          )
        created.copy(driveMetadata = driveMeta)
      } finally {
        runCatching { stageDir.deleteRecursively() }
      }
    }

  suspend fun exportEncryptedBackupToUri(
    uid: String,
    password: CharArray,
    includeMedia: Boolean,
    hideOnlineStatus: Boolean?,
    hideLastSeen: Boolean?,
    destinationUri: Uri,
    onProgress: (Float) -> Unit = {},
  ): BackupCreationResult =
    withContext(Dispatchers.IO) {
      val stageDir = newStageDir()
      val encryptedFile = File(stageDir, BackupFormatConstants.DRIVE_APPDATA_FILE_NAME)
      try {
        val created =
          createEncryptedBackupToFile(
            uid = uid,
            password = password,
            includeMedia = includeMedia,
            hideOnlineStatus = hideOnlineStatus,
            hideLastSeen = hideLastSeen,
            targetFile = encryptedFile,
            onProgress = { p -> onProgress(p * 0.7f) },
          )
        val total = encryptedFile.length().coerceAtLeast(1L)
        val outStream =
          appContext.contentResolver.openOutputStream(destinationUri)
            ?: throw BackupException(BackupErrorKind.FILE_IO_ERROR, "Could not open destination file for writing.")
        val coroutineCtx = currentCoroutineContext()
        outStream.use { rawOut ->
          BufferedOutputStream(rawOut, STREAM_BUF_SIZE).use { out ->
            BufferedInputStream(encryptedFile.inputStream(), STREAM_BUF_SIZE).use { input ->
              val buf = ByteArray(STREAM_BUF_SIZE)
              var copied = 0L
              while (true) {
                coroutineCtx.ensureActive()
                val read = input.read(buf)
                if (read <= 0) break
                out.write(buf, 0, read)
                copied += read
                onProgress((0.7f + (copied.toFloat() / total.toFloat()) * 0.3f).coerceIn(0f, 1f))
              }
              out.flush()
            }
          }
        }
        created
      } catch (e: BackupException) {
        throw e
      } catch (e: CancellationException) {
        throw e
      } catch (e: IOException) {
        throw BackupException(BackupErrorKind.FILE_IO_ERROR, "Failed exporting backup file.", e)
      } finally {
        runCatching { stageDir.deleteRecursively() }
      }
    }

  suspend fun copyUriToManagedEncryptedFile(
    sourceUri: Uri,
    onProgress: (Float) -> Unit = {},
  ): File =
    withContext(Dispatchers.IO) {
      val target = File(stageRootDir(), "import_${UUID.randomUUID()}.enc")
      target.parentFile?.mkdirs()
      var succeeded = false
      try {
        val inStream =
          appContext.contentResolver.openInputStream(sourceUri)
            ?: throw BackupException(BackupErrorKind.FILE_IO_ERROR, "Could not open the selected backup file.")
        val coroutineCtx = currentCoroutineContext()
        inStream.use { rawIn ->
          BufferedInputStream(rawIn, STREAM_BUF_SIZE).use { input ->
            BufferedOutputStream(target.outputStream(), STREAM_BUF_SIZE).use { out ->
              val buf = ByteArray(STREAM_BUF_SIZE)
              while (true) {
                coroutineCtx.ensureActive()
                val read = input.read(buf)
                if (read <= 0) break
                out.write(buf, 0, read)
              }
              out.flush()
            }
          }
        }
        onProgress(1f)
        succeeded = true
        target
      } catch (e: BackupException) {
        throw e
      } catch (e: CancellationException) {
        throw e
      } catch (e: IOException) {
        throw BackupException(BackupErrorKind.FILE_IO_ERROR, "Unable to read the selected backup file.", e)
      } finally {
        if (!succeeded) {
          runCatching { target.delete() }
        }
      }
    }

  suspend fun downloadDriveBackupToManagedFile(
    accessToken: String,
    onProgress: (Float) -> Unit = {},
  ): Pair<DriveBackupMetadata, File> =
    withContext(Dispatchers.IO) {
      val latest =
        driveClient.findLatestBackup(accessToken)
          ?: throw BackupException(
            BackupErrorKind.BACKUP_NOT_FOUND,
            "No encrypted AmKa backup was found in Google Drive.",
          )
      val target = File(stageRootDir(), "drive_${UUID.randomUUID()}.enc")
      target.parentFile?.mkdirs()
      driveClient.downloadBackup(
        accessToken = accessToken,
        fileId = latest.fileId,
        targetFile = target,
        onProgress = { downloaded, total ->
          val denom = if (total > 0L) total else latest.sizeBytes
          if (denom > 0L) {
            onProgress((downloaded.toFloat() / denom.toFloat()).coerceIn(0f, 1f))
          }
        },
      )
      latest to target
    }

  /**
   * Decrypts, authenticates, and validates [encryptedFile] without mutating live app state.
   */
  suspend fun inspectEncryptedBackupFile(
    expectedUid: String,
    password: CharArray,
    encryptedFile: File,
  ): BackupPreviewSummary =
    withContext(Dispatchers.IO) {
      val stageDir = newStageDir()
      val plainFile = File(stageDir, "decrypted.bin")
      try {
        decryptAndVerifyToTempFile(encryptedFile, plainFile, password)
        val manifest = readAndValidateManifestFromFile(plainFile, expectedUid, verifyMediaStream = true)
        val nowMs = clockMs()
        val surviving = manifest.messages.count { it.expiresAtMs > nowMs }
        val skipped = manifest.messages.size - surviving
        val totalMediaBytes = manifest.mediaEntries.sumOf { it.sizeBytes }
        BackupPreviewSummary(
          ownerUid = manifest.ownerUid,
          createdAtMs = manifest.createdAtMs,
          conversationCount = manifest.conversations.size,
          messageCount = surviving,
          expiredMessagesSkipped = skipped,
          contactCount = manifest.localContacts.size,
          mediaIncluded = manifest.mediaIncluded,
          mediaFileCount = manifest.mediaEntries.size,
          mediaTotalBytes = totalMediaBytes,
        )
      } finally {
        runCatching { stageDir.deleteRecursively() }
      }
    }

  /**
   * Decrypts, validates, stages media safely, and atomically restores conversations, messages,
   * contacts, declined peers, and non-secret preferences. Never imports Signal keys/sessions.
   */
  suspend fun restoreFromEncryptedFile(
    expectedUid: String,
    password: CharArray,
    encryptedFile: File,
    onProgress: (Float) -> Unit = {},
  ): BackupRestoreResult =
    withContext(Dispatchers.IO) {
      val stageDir = newStageDir()
      val plainFile = File(stageDir, "decrypted.bin")
      val stagedMediaDir = File(stageDir, "media").apply { mkdirs() }
      try {
        val totalEncBytes = encryptedFile.length().coerceAtLeast(1L)
        decryptAndVerifyToTempFile(
          encryptedFile = encryptedFile,
          plainFile = plainFile,
          password = password,
          onProgress = { readBytes ->
            onProgress(((readBytes.toFloat() / totalEncBytes.toFloat()) * 0.5f).coerceIn(0f, 0.5f))
          },
        )

        val manifest = extractValidatedManifestAndMedia(plainFile, expectedUid, stagedMediaDir)
        onProgress(0.75f)

        val nowMs = clockMs()
        val survivingMessages = manifest.messages.filter { it.expiresAtMs > nowMs }
        val expiredSkipped = manifest.messages.size - survivingMessages.size
        val verifiedMediaPaths = manifest.mediaEntries.map { it.relativePath }
        val verifiedMediaSet = verifiedMediaPaths.toSet()

        if (manifest.mediaIncluded) {
          attachmentStorage.replaceUserMediaFromStaging(
            uid = expectedUid,
            stagingRoot = stagedMediaDir,
            relativePaths = verifiedMediaPaths,
          )
        }

        val mappedMessages =
          survivingMessages.map { rec ->
            val resolvedLocalPath =
              if (manifest.mediaIncluded && rec.mediaRelativePath != null && rec.mediaRelativePath in verifiedMediaSet) {
                attachmentStorage.resolveSafeUserMediaFile(expectedUid, rec.mediaRelativePath)?.absolutePath
              } else null
            MessageEntity(
              messageId = rec.messageId,
              conversationId = rec.conversationId,
              senderUid = rec.senderUid,
              recipientUid = rec.recipientUid,
              bodyText = rec.bodyText,
              mediaType = rec.mediaType,
              localMediaPath = resolvedLocalPath,
              deliveryStatus = rec.deliveryStatus,
              sentAtMs = rec.sentAtMs,
              expiresAtMs = rec.expiresAtMs,
              isRead = rec.isRead,
              signalMsgType = rec.signalMsgType,
            )
          }

        val messagesByConv = mappedMessages.groupBy { it.conversationId }
        val mappedConversations =
          manifest.conversations.map { conv ->
            val convMessages = messagesByConv[conv.conversationId].orEmpty()
            val latest = convMessages.maxByOrNull { it.sentAtMs }
            val unreadCount = convMessages.count { it.senderUid != expectedUid && !it.isRead }
            ConversationEntity(
              conversationId = conv.conversationId,
              peerUid = conv.peerUid,
              peerNameSnapshot = conv.peerNameSnapshot,
              lastMessagePreview = latest?.let { previewForMessage(it) }.orEmpty(),
              lastMessageAtMs = latest?.sentAtMs ?: 0L,
              unreadCount = unreadCount,
              peerIdentityChanged = conv.peerIdentityChanged,
              defaultExpiryMs = conv.defaultExpiryMs,
              requestStatus = conv.requestStatus,
            )
          }

        val db = databaseProvider.getDatabaseForUser(expectedUid)
        db.withTransaction {
          db.messageDao().clearAll()
          db.conversationDao().clearAll()
          mappedConversations.forEach { conv ->
            db.conversationDao().upsert(conv)
          }
          mappedMessages.forEach { msg ->
            db.messageDao().upsert(msg)
          }
        }

        prefsRepo.replaceLocalContactsAndDeclinedPeers(
          uid = expectedUid,
          contacts =
            manifest.localContacts.map { c ->
              LocalContact(
                uid = c.uid,
                username = c.username,
                firstName = c.firstName,
                lastName = c.lastName,
                photoUrl = c.photoUrl,
                addedAtMs = c.addedAtMs,
              )
            },
          declinedPeerUids = manifest.declinedPeerUids.toSet(),
        )

        // Restore non-secret UI preferences.
        enumValues<ThemeMode>().firstOrNull { it.name == manifest.preferences.themeMode }?.let { mode ->
          prefsRepo.setThemeMode(mode)
        }
        enumValues<AppLanguage>().firstOrNull { it.name == manifest.preferences.language }?.let { lang ->
          prefsRepo.setLanguage(lang)
        }

        val localIdentity = db.signalKeyDao().getIdentity(expectedUid)
        val needsIdentityRecovery =
          localIdentity == null ||
            localIdentity.identityKeyPairB64.isBlank() ||
            localIdentity.identityKeyPubB64.isBlank()

        onProgress(1f)

        val summary =
          BackupPreviewSummary(
            ownerUid = manifest.ownerUid,
            createdAtMs = manifest.createdAtMs,
            conversationCount = mappedConversations.size,
            messageCount = mappedMessages.size,
            expiredMessagesSkipped = expiredSkipped,
            contactCount = manifest.localContacts.size,
            mediaIncluded = manifest.mediaIncluded,
            mediaFileCount = manifest.mediaEntries.size,
            mediaTotalBytes = manifest.mediaEntries.sumOf { it.sizeBytes },
          )
        BackupRestoreResult(
          summary = summary,
          privacySettings = manifest.preferences.hideOnlineStatus to manifest.preferences.hideLastSeen,
          needsLocalIdentityRecovery = needsIdentityRecovery,
        )
      } finally {
        runCatching { stageDir.deleteRecursively() }
      }
    }

  private fun decryptAndVerifyToTempFile(
    encryptedFile: File,
    plainFile: File,
    password: CharArray,
    onProgress: (Long) -> Unit = {},
  ) {
    BufferedInputStream(encryptedFile.inputStream(), STREAM_BUF_SIZE).use { encIn ->
      BufferedOutputStream(plainFile.outputStream(), STREAM_BUF_SIZE).use { plainOut ->
        BackupCrypto.decryptStream(
          encryptedInput = encIn,
          plaintextOutput = plainOut,
          password = password,
          onProgress = onProgress,
        )
      }
    }
  }

  private fun readAndValidateManifestFromFile(
    plainFile: File,
    expectedUid: String,
    verifyMediaStream: Boolean,
  ): BackupManifest {
    DataInputStream(BufferedInputStream(plainFile.inputStream(), STREAM_BUF_SIZE)).use { dataIn ->
      val manifest = readAndValidateManifestHeader(dataIn, expectedUid)
      if (verifyMediaStream) {
        verifyAndOptionallyExtractMedia(dataIn, manifest, stagingMediaDir = null)
      }
      return manifest
    }
  }

  private fun extractValidatedManifestAndMedia(
    plainFile: File,
    expectedUid: String,
    stagingMediaDir: File,
  ): BackupManifest {
    DataInputStream(BufferedInputStream(plainFile.inputStream(), STREAM_BUF_SIZE)).use { dataIn ->
      val manifest = readAndValidateManifestHeader(dataIn, expectedUid)
      verifyAndOptionallyExtractMedia(dataIn, manifest, stagingMediaDir = stagingMediaDir)
      return manifest
    }
  }

  private fun readAndValidateManifestHeader(
    dataIn: DataInputStream,
    expectedUid: String,
  ): BackupManifest {
    val manifestLen =
      try {
        dataIn.readInt()
      } catch (e: EOFException) {
        throw BackupException(BackupErrorKind.CORRUPTED_OR_TRUNCATED, "Backup metadata is missing.", e)
      }
    if (manifestLen <= 0 || manifestLen > BackupFormatConstants.MAX_MANIFEST_BYTES) {
      throw BackupException(BackupErrorKind.INVALID_FORMAT, "Backup metadata length is invalid.")
    }
    val manifestBytes = ByteArray(manifestLen)
    try {
      dataIn.readFully(manifestBytes)
    } catch (e: EOFException) {
      throw BackupException(BackupErrorKind.CORRUPTED_OR_TRUNCATED, "Backup metadata is truncated.", e)
    }
    val manifest =
      try {
        jsonCodec.decodeFromString(BackupManifest.serializer(), manifestBytes.toString(Charsets.UTF_8))
      } catch (e: Exception) {
        throw BackupException(BackupErrorKind.INVALID_FORMAT, "Backup metadata could not be decoded.", e)
      }
    if (manifest.formatVersion != BackupFormatConstants.FORMAT_VERSION) {
      throw BackupException(
        BackupErrorKind.UNSUPPORTED_VERSION,
        "Unsupported backup format version: ${manifest.formatVersion}.",
      )
    }
    if (manifest.dbSchemaVersion > BackupFormatConstants.CURRENT_DB_SCHEMA_VERSION) {
      throw BackupException(
        BackupErrorKind.UNSUPPORTED_VERSION,
        "This backup requires a newer version of AmKa.",
      )
    }
    if (manifest.ownerUid.isBlank() || manifest.ownerUid != expectedUid) {
      throw BackupException(
        BackupErrorKind.UID_MISMATCH,
        "This backup belongs to a different account and cannot be restored here.",
      )
    }
    val seenPaths = mutableSetOf<String>()
    var totalMediaSize = 0L
    for (entry in manifest.mediaEntries) {
      if (!LocalAttachmentStorage.isSafeRelativeMediaPath(entry.relativePath)) {
        throw BackupException(BackupErrorKind.UNSAFE_MEDIA_PATH, "Backup contains an unsafe attachment path.")
      }
      if (!seenPaths.add(entry.relativePath)) {
        throw BackupException(BackupErrorKind.INVALID_FORMAT, "Backup contains duplicate attachment entries.")
      }
      if (entry.sizeBytes < 0L || entry.sizeBytes > BackupFormatConstants.MAX_MEDIA_FILE_BYTES) {
        throw BackupException(BackupErrorKind.MEDIA_INTEGRITY_FAILED, "Backup attachment size is out of bounds.")
      }
      totalMediaSize += entry.sizeBytes
      if (totalMediaSize > BackupFormatConstants.MAX_TOTAL_MEDIA_BYTES) {
        throw BackupException(BackupErrorKind.MEDIA_INTEGRITY_FAILED, "Total attachment size exceeds limit.")
      }
    }
    return manifest
  }

  private fun verifyAndOptionallyExtractMedia(
    dataIn: DataInputStream,
    manifest: BackupManifest,
    stagingMediaDir: File?,
  ) {
    val stagingCanonical = stagingMediaDir?.canonicalPath
    val buf = ByteArray(STREAM_BUF_SIZE)
    for (entry in manifest.mediaEntries) {
      val digest = MessageDigest.getInstance("SHA-256")
      val outFile =
        if (stagingMediaDir != null && stagingCanonical != null) {
          val candidate = File(stagingMediaDir, entry.relativePath.replace('/', File.separatorChar))
          val candidateCanonical = candidate.canonicalPath
          if (!candidateCanonical.startsWith("$stagingCanonical${File.separator}")) {
            throw BackupException(BackupErrorKind.UNSAFE_MEDIA_PATH, "Backup attachment escaped staging folder.")
          }
          candidate.parentFile?.mkdirs()
          candidate
        } else null

      val outStream = outFile?.let { BufferedOutputStream(it.outputStream(), STREAM_BUF_SIZE) }
      try {
        var remaining = entry.sizeBytes
        while (remaining > 0L) {
          val toRead = minOf(buf.size.toLong(), remaining).toInt()
          val read = dataIn.read(buf, 0, toRead)
          if (read <= 0) {
            throw BackupException(BackupErrorKind.CORRUPTED_OR_TRUNCATED, "Backup attachment data is truncated.")
          }
          digest.update(buf, 0, read)
          outStream?.write(buf, 0, read)
          remaining -= read.toLong()
        }
        outStream?.flush()
      } finally {
        outStream?.close()
      }

      val actualSha256 = digest.digest().joinToString("") { "%02x".format(it) }
      if (!actualSha256.equals(entry.sha256Hex, ignoreCase = true)) {
        throw BackupException(
          BackupErrorKind.MEDIA_INTEGRITY_FAILED,
          "Backup attachment integrity check failed.",
        )
      }
    }

    // Ensure decrypted stream ends cleanly after all declared media entries.
    if (dataIn.read() != -1) {
      throw BackupException(BackupErrorKind.CORRUPTED_OR_TRUNCATED, "Unexpected trailing data inside backup.")
    }
  }

  private fun previewForMessage(msg: MessageEntity): String {
    val trimmed = msg.bodyText.trim()
    if (trimmed.isNotEmpty()) return trimmed.take(80)
    val mime = msg.mediaType?.takeIf { it.isNotBlank() } ?: return ""
    val fileName = msg.localMediaPath?.let { File(it).name }?.takeIf { it.isNotBlank() }
    return if (fileName != null) {
      if (mime.startsWith("image/", ignoreCase = true)) "📷 $fileName".take(80)
      else "📎 $fileName".take(80)
    } else if (mime.startsWith("image/", ignoreCase = true)) {
      "📷 Photo"
    } else {
      "📎 Attachment"
    }
  }

  companion object {
    private const val STAGE_DIR_NAME = "amka_backup_stage"
    private const val STREAM_BUF_SIZE = 32 * 1024
  }
}
