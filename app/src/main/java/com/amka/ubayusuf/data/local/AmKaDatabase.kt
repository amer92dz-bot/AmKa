package com.amka.ubayusuf.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import com.amka.ubayusuf.core.preferences.vaultScopeForUid
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@Database(
  entities = [
    MemberEntity::class,
    ConversationEntity::class,
    MessageEntity::class,
    SignalIdentityEntity::class,
    SignalPreKeyEntity::class,
    SignalKyberBaseKeyEntity::class,
    SignalSessionEntity::class,
    SignalPeerIdentityEntity::class,
    SignalSenderKeyEntity::class,
    SecurityEventEntity::class,
    PendingDeletionEntity::class,
    PendingInboundEntity::class,
  ],
  version = 7,
  exportSchema = true,
)
abstract class AmKaDatabase : RoomDatabase() {
  abstract fun memberDao(): MemberDao
  abstract fun conversationDao(): ConversationDao
  abstract fun messageDao(): MessageDao
  abstract fun signalKeyDao(): SignalKeyDao
  abstract fun signalSessionDao(): SignalSessionDao
  abstract fun signalPeerIdentityDao(): SignalPeerIdentityDao
  abstract fun signalSenderKeyDao(): SignalSenderKeyDao
  abstract fun securityEventDao(): SecurityEventDao
  abstract fun pendingDeletionDao(): PendingDeletionDao
  abstract fun pendingInboundDao(): PendingInboundDao
}

val MIGRATION_3_4 = object : Migration(3, 4) {
  override fun migrate(db: SupportSQLiteDatabase) {
    // Baseline no-op migration from v3 to v4 preserving all existing tables and rows.
  }
}

val MIGRATION_4_5 = object : Migration(4, 5) {
  override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS `pending_inbound` (
        `messageId` TEXT NOT NULL,
        `relayDocId` TEXT NOT NULL,
        `senderUid` TEXT NOT NULL,
        `recipientUid` TEXT NOT NULL,
        `conversationId` TEXT NOT NULL,
        `signalMsgType` INTEGER NOT NULL,
        `bodyText` TEXT NOT NULL,
        `sentAtMs` INTEGER NOT NULL,
        `expiresAtEpochMs` INTEGER NOT NULL,
        `expiresInMs` INTEGER NOT NULL,
        `identityChanged` INTEGER NOT NULL,
        `keyVersion` INTEGER NOT NULL,
        `hasAttachment` INTEGER NOT NULL,
        `attachmentFileName` TEXT,
        `attachmentMimeType` TEXT,
        `attachmentSizeBytes` INTEGER NOT NULL,
        `attachmentAesKeyB64` TEXT,
        `attachmentChunkCount` INTEGER NOT NULL,
        `receivedAtMs` INTEGER NOT NULL,
        `attemptCount` INTEGER NOT NULL,
        `lastAttemptAtMs` INTEGER NOT NULL,
        PRIMARY KEY(`messageId`)
      )
      """.trimIndent()
    )
    db.execSQL(
      "CREATE INDEX IF NOT EXISTS `index_pending_inbound_recipientUid_receivedAtMs` ON `pending_inbound` (`recipientUid`, `receivedAtMs`)"
    )
  }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
  override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL(
      "ALTER TABLE `conversations` ADD COLUMN `requestStatus` TEXT NOT NULL DEFAULT 'none'"
    )
  }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
  override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("ALTER TABLE `messages` ADD COLUMN `editedAtMs` INTEGER")
    db.execSQL("ALTER TABLE `messages` ADD COLUMN `isDeleted` INTEGER NOT NULL DEFAULT 0")
  }
}

/**
 * Provides strictly per-user isolated Room + SQLCipher encrypted vaults.
 *
 * Each authenticated `uid` maps to an isolated DB file (`amka_vault_<scope>.db`), an isolated
 * Android Keystore AES-256-GCM master key, and an isolated 256-bit wrapped SQLCipher passphrase.
 * The in-memory `activePassphrase` is retained ONLY while its DB handle is open (since SQLCipher's
 * `SupportOpenHelperFactory` references the byte array lazily) and is zeroed on `closeSession()`
 * and `closeAndWipe(uid)`.
 */
class AmKaDatabaseProvider(
  private val context: Context,
  private val keyManager: KeystoreVaultKeyManager,
  private val testHelperFactory: SupportSQLiteOpenHelper.Factory? = null,
) {
  private val lock = Any()
  @Volatile private var activeUid: String? = null
  @Volatile private var instance: AmKaDatabase? = null
  @Volatile private var activePassphrase: ByteArray? = null

  suspend fun getDatabaseForUser(uid: String): AmKaDatabase {
    require(uid.isNotBlank()) { "Authenticated UID is required to open encrypted vault." }
    synchronized(lock) {
      if (activeUid == uid && instance?.isOpen == true) {
        return instance!!
      }
      // Close any previous user's open vault before opening the new user's vault.
      closeSessionLocked()
    }

    val passphrase = keyManager.getOrCreateDatabasePassphrase(uid)
    val dbName = dbNameForUid(uid)
    return try {
      val factory =
        testHelperFactory
          ?: run {
            System.loadLibrary("sqlcipher")
            SupportOpenHelperFactory(passphrase)
          }
      synchronized(lock) {
        if (activeUid == uid && instance?.isOpen == true) {
          passphrase.fill(0)
          return@synchronized instance!!
        }
        closeSessionLocked()
        val built =
          Room.databaseBuilder(context.applicationContext, AmKaDatabase::class.java, dbName)
            .openHelperFactory(factory)
            .addMigrations(MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
            .build()
        // Trigger immediate SQLite/SQLCipher key verification while passphrase is live.
        built.openHelper.writableDatabase
        activeUid = uid
        instance = built
        activePassphrase = passphrase
        built
      }
    } catch (t: Throwable) {
      passphrase.fill(0)
      throw t
    }
  }

  fun closeSession() {
    synchronized(lock) { closeSessionLocked() }
  }

  suspend fun closeAndWipe(uid: String) {
    synchronized(lock) {
      if (activeUid == uid) {
        closeSessionLocked()
      }
    }
    val appCtx = context.applicationContext
    val dbName = dbNameForUid(uid)
    appCtx.deleteDatabase(dbName)
    appCtx.getDatabasePath("$dbName-wal")?.delete()
    appCtx.getDatabasePath("$dbName-shm")?.delete()
    keyManager.wipeVaultKey(uid)
  }

  private fun closeSessionLocked() {
    runCatching { instance?.close() }
    instance = null
    activeUid = null
    activePassphrase?.fill(0)
    activePassphrase = null
  }

  companion object {
    fun dbNameForUid(uid: String): String = "amka_vault_${vaultScopeForUid(uid)}.db"
  }
}
