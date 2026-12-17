package com.amka.ubayusuf.core.crypto

import android.util.Base64
import com.amka.ubayusuf.data.local.AmKaDatabase
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalKyberBaseKeyEntity
import com.amka.ubayusuf.data.local.SignalPeerIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.local.SignalSenderKeyEntity
import com.amka.ubayusuf.data.local.SignalSessionEntity
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.signal.libsignal.protocol.IdentityKey
import org.signal.libsignal.protocol.IdentityKeyPair
import org.signal.libsignal.protocol.InvalidKeyIdException
import org.signal.libsignal.protocol.NoSessionException
import org.signal.libsignal.protocol.ReusedBaseKeyException
import org.signal.libsignal.protocol.SignalProtocolAddress
import org.signal.libsignal.protocol.ecc.ECPublicKey
import org.signal.libsignal.protocol.groups.state.SenderKeyRecord
import org.signal.libsignal.protocol.state.IdentityKeyStore
import org.signal.libsignal.protocol.state.KyberPreKeyRecord
import org.signal.libsignal.protocol.state.PreKeyRecord
import org.signal.libsignal.protocol.state.SessionRecord
import org.signal.libsignal.protocol.state.SignalProtocolStore
import org.signal.libsignal.protocol.state.SignedPreKeyRecord

/**
 * Thread-safe [SignalProtocolStore] backed synchronously/durably by the user's isolated
 * SQLCipher-encrypted Room vault ([AmKaDatabase]).
 *
 * Hydrated from Room on open, every ratchet step, OTK consumption, PQ base-key usage, and peer
 * identity key record is flushed directly to SQLCipher inside [storeLock] so state survives app
 * restarts with zero custom cryptography.
 */
class SqlCipherSignalProtocolStore private constructor(
  val uid: String,
  private val db: AmKaDatabase,
  private val initialIdentity: SignalIdentityEntity,
  preKeys: List<SignalPreKeyEntity>,
  usedBaseKeys: List<SignalKyberBaseKeyEntity>,
  sessions: List<SignalSessionEntity>,
  peerIdentities: List<SignalPeerIdentityEntity>,
  senderKeys: List<SignalSenderKeyEntity>,
) : SignalProtocolStore {

  private data class AddrKey(val name: String, val deviceId: Int)
  private data class SenderKeyMapKey(val name: String, val deviceId: Int, val distId: String)

  private val storeLock = Any()

  private var identityEntity: SignalIdentityEntity = initialIdentity
  private val identityKeyPair: IdentityKeyPair =
    IdentityKeyPair(decodeB64(initialIdentity.identityKeyPairB64))
  private val localRegistrationId: Int = initialIdentity.registrationId

  private val preKeyMap = mutableMapOf<Int, ByteArray>()
  private val preKeyVersionMap = mutableMapOf<Int, Int>()
  private val signedPreKeyMap = mutableMapOf<Int, ByteArray>()
  private val kyberPreKeyMap = mutableMapOf<Int, ByteArray>()
  private val usedKyberBaseKeys = mutableMapOf<Int, MutableSet<String>>()
  private val sessionMap = mutableMapOf<AddrKey, ByteArray>()
  private val peerIdentityMap = mutableMapOf<AddrKey, SignalPeerIdentityEntity>()
  private val senderKeyMap = mutableMapOf<SenderKeyMapKey, ByteArray>()

  @Volatile
  var lastReplacedPeerName: String? = null
    private set

  init {
    val spk = SignedPreKeyRecord(decodeB64(initialIdentity.signedPreKeyRecordB64))
    signedPreKeyMap[spk.id] = spk.serialize()

    val kpk = KyberPreKeyRecord(decodeB64(initialIdentity.kyberPreKeyRecordB64))
    kyberPreKeyMap[kpk.id] = kpk.serialize()

    preKeys.forEach { entity ->
      preKeyMap[entity.keyId] = decodeB64(entity.recordB64)
      preKeyVersionMap[entity.keyId] = entity.keyVersion
    }

    usedBaseKeys.forEach { entity ->
      usedKyberBaseKeys.getOrPut(entity.kyberPreKeyId) { mutableSetOf() }.add(entity.baseKeyB64)
    }

    sessions.forEach { entity ->
      sessionMap[AddrKey(entity.remoteName, entity.deviceId)] = decodeB64(entity.recordB64)
    }

    peerIdentities.forEach { entity ->
      peerIdentityMap[AddrKey(entity.remoteName, entity.deviceId)] = entity
    }

    senderKeys.forEach { entity ->
      senderKeyMap[SenderKeyMapKey(entity.remoteName, entity.deviceId, entity.distributionId)] =
        decodeB64(entity.recordB64)
    }
  }

  val activeKeyVersion: Int
    get() = identityEntity.keyVersion

  val localDeviceIdString: String
    get() = identityEntity.deviceId

  fun clearReplacedPeerNotification() {
    synchronized(storeLock) { lastReplacedPeerName = null }
  }

  fun remainingPreKeyCount(): Int = synchronized(storeLock) { preKeyMap.size }

  fun getPeerIdentityRecord(remoteName: String, deviceId: Int = DEFAULT_SIGNAL_DEVICE_ID): SignalPeerIdentityEntity? =
    synchronized(storeLock) { peerIdentityMap[AddrKey(remoteName, deviceId)] }

  fun acceptPeerIdentityKey(
    remoteName: String,
    newIdentityKey: IdentityKey,
    verified: Boolean = false,
    deviceId: Int = DEFAULT_SIGNAL_DEVICE_ID,
  ) {
    synchronized(storeLock) {
      val key = AddrKey(remoteName, deviceId)
      val entity =
        SignalPeerIdentityEntity(
          uid = uid,
          remoteName = remoteName,
          deviceId = deviceId,
          identityKeyB64 = encodeB64(newIdentityKey.serialize()),
          identityChanged = false,
          verified = verified,
          updatedAtMs = System.currentTimeMillis(),
        )
      peerIdentityMap[key] = entity
      sessionMap.remove(key)
      runBlocking(Dispatchers.IO) {
        db.signalPeerIdentityDao().upsertPeerIdentity(entity)
        db.signalSessionDao().deleteSession(uid, remoteName, deviceId)
      }
    }
  }

  fun markPeerIdentityVerified(
    remoteName: String,
    verified: Boolean,
    deviceId: Int = DEFAULT_SIGNAL_DEVICE_ID,
  ) {
    synchronized(storeLock) {
      val key = AddrKey(remoteName, deviceId)
      val existing = peerIdentityMap[key] ?: return
      val updated = existing.copy(identityChanged = false, verified = verified, updatedAtMs = System.currentTimeMillis())
      peerIdentityMap[key] = updated
      runBlocking(Dispatchers.IO) {
        db.signalPeerIdentityDao().acknowledgeIdentityChange(uid, remoteName, deviceId, verified, updated.updatedAtMs)
      }
    }
  }

  fun <T> runExclusive(block: (SqlCipherSignalProtocolStore) -> T): T =
    synchronized(storeLock) { block(this) }

  // --- IdentityKeyStore ---

  override fun getIdentityKeyPair(): IdentityKeyPair = identityKeyPair

  override fun getLocalRegistrationId(): Int = localRegistrationId

  override fun saveIdentity(address: SignalProtocolAddress, identityKey: IdentityKey): IdentityKeyStore.IdentityChange =
    synchronized(storeLock) {
      val key = AddrKey(address.name, address.deviceId)
      val newB64 = encodeB64(identityKey.serialize())
      val existing = peerIdentityMap[key]
      val now = System.currentTimeMillis()
      val changed = existing != null && existing.identityKeyB64 != newB64

      if (existing != null && existing.identityKeyB64 == newB64) {
        return@synchronized IdentityKeyStore.IdentityChange.NEW_OR_UNCHANGED
      }

      val entity =
        SignalPeerIdentityEntity(
          uid = uid,
          remoteName = address.name,
          deviceId = address.deviceId,
          identityKeyB64 = newB64,
          identityChanged = changed,
          verified = false,
          updatedAtMs = now,
        )
      peerIdentityMap[key] = entity
      if (changed) {
        lastReplacedPeerName = address.name
      }
      runBlocking(Dispatchers.IO) { db.signalPeerIdentityDao().upsertPeerIdentity(entity) }

      if (changed) IdentityKeyStore.IdentityChange.REPLACED_EXISTING
      else IdentityKeyStore.IdentityChange.NEW_OR_UNCHANGED
    }

  override fun isTrustedIdentity(
    address: SignalProtocolAddress,
    identityKey: IdentityKey,
    direction: IdentityKeyStore.Direction,
  ): Boolean =
    synchronized(storeLock) {
      val existing = peerIdentityMap[AddrKey(address.name, address.deviceId)] ?: return@synchronized true
      val incomingB64 = encodeB64(identityKey.serialize())
      return@synchronized when (direction) {
        IdentityKeyStore.Direction.RECEIVING -> true
        IdentityKeyStore.Direction.SENDING -> existing.identityKeyB64 == incomingB64
      }
    }

  override fun getIdentity(address: SignalProtocolAddress): IdentityKey? =
    synchronized(storeLock) {
      peerIdentityMap[AddrKey(address.name, address.deviceId)]?.let {
        IdentityKey(decodeB64(it.identityKeyB64))
      }
    }

  // --- PreKeyStore ---

  override fun loadPreKey(preKeyId: Int): PreKeyRecord =
    synchronized(storeLock) {
      val bytes = preKeyMap[preKeyId] ?: throw InvalidKeyIdException("No local preKey $preKeyId")
      PreKeyRecord(bytes)
    }

  fun storeGeneratedPreKey(
    preKeyId: Int,
    record: PreKeyRecord,
    keyVersion: Int = identityEntity.keyVersion,
    isUploaded: Boolean,
  ) {
    synchronized(storeLock) {
      val bytes = record.serialize()
      preKeyMap[preKeyId] = bytes
      preKeyVersionMap[preKeyId] = keyVersion
      val entity =
        SignalPreKeyEntity(
          uid = uid,
          keyVersion = keyVersion,
          keyId = preKeyId,
          recordB64 = encodeB64(bytes),
          isUploaded = isUploaded,
        )
      runBlocking(Dispatchers.IO) { db.signalKeyDao().upsertPreKeys(listOf(entity)) }
    }
  }

  override fun storePreKey(preKeyId: Int, record: PreKeyRecord) {
    val keyVersion = synchronized(storeLock) { preKeyVersionMap[preKeyId] ?: identityEntity.keyVersion }
    storeGeneratedPreKey(
      preKeyId = preKeyId,
      record = record,
      keyVersion = keyVersion,
      isUploaded = true,
    )
  }

  override fun containsPreKey(preKeyId: Int): Boolean =
    synchronized(storeLock) { preKeyMap.containsKey(preKeyId) }

  override fun removePreKey(preKeyId: Int) {
    synchronized(storeLock) {
      preKeyMap.remove(preKeyId)
      preKeyVersionMap.remove(preKeyId)
      runBlocking(Dispatchers.IO) { db.signalKeyDao().deletePreKeyById(uid, preKeyId) }
    }
  }

  // --- SignedPreKeyStore ---

  override fun loadSignedPreKey(signedPreKeyId: Int): SignedPreKeyRecord =
    synchronized(storeLock) {
      val bytes =
        signedPreKeyMap[signedPreKeyId]
          ?: throw InvalidKeyIdException("No signed preKey $signedPreKeyId")
      SignedPreKeyRecord(bytes)
    }

  override fun loadSignedPreKeys(): MutableList<SignedPreKeyRecord> =
    synchronized(storeLock) { signedPreKeyMap.values.map { SignedPreKeyRecord(it) }.toMutableList() }

  override fun storeSignedPreKey(signedPreKeyId: Int, record: SignedPreKeyRecord) {
    synchronized(storeLock) {
      val bytes = record.serialize()
      signedPreKeyMap[signedPreKeyId] = bytes
      if (signedPreKeyId >= identityEntity.signedPreKeyId) {
        val updated =
          identityEntity.copy(
            signedPreKeyId = signedPreKeyId,
            signedPreKeyRecordB64 = encodeB64(bytes),
          )
        identityEntity = updated
        runBlocking(Dispatchers.IO) { db.signalKeyDao().upsertIdentity(updated) }
      }
    }
  }

  override fun containsSignedPreKey(signedPreKeyId: Int): Boolean =
    synchronized(storeLock) { signedPreKeyMap.containsKey(signedPreKeyId) }

  override fun removeSignedPreKey(signedPreKeyId: Int) {
    synchronized(storeLock) { signedPreKeyMap.remove(signedPreKeyId) }
  }

  // --- KyberPreKeyStore (PQXDH) ---

  override fun loadKyberPreKey(kyberPreKeyId: Int): KyberPreKeyRecord =
    synchronized(storeLock) {
      val bytes =
        kyberPreKeyMap[kyberPreKeyId]
          ?: throw InvalidKeyIdException("No Kyber preKey $kyberPreKeyId")
      KyberPreKeyRecord(bytes)
    }

  override fun loadKyberPreKeys(): MutableList<KyberPreKeyRecord> =
    synchronized(storeLock) { kyberPreKeyMap.values.map { KyberPreKeyRecord(it) }.toMutableList() }

  override fun storeKyberPreKey(kyberPreKeyId: Int, record: KyberPreKeyRecord) {
    synchronized(storeLock) {
      val bytes = record.serialize()
      kyberPreKeyMap[kyberPreKeyId] = bytes
      if (kyberPreKeyId >= identityEntity.kyberPreKeyId) {
        val updated =
          identityEntity.copy(
            kyberPreKeyId = kyberPreKeyId,
            kyberPreKeyRecordB64 = encodeB64(bytes),
          )
        identityEntity = updated
        runBlocking(Dispatchers.IO) { db.signalKeyDao().upsertIdentity(updated) }
      }
    }
  }

  override fun containsKyberPreKey(kyberPreKeyId: Int): Boolean =
    synchronized(storeLock) { kyberPreKeyMap.containsKey(kyberPreKeyId) }

  override fun markKyberPreKeyUsed(
    kyberPreKeyId: Int,
    signedPreKeyId: Int,
    baseKey: ECPublicKey,
  ) {
    synchronized(storeLock) {
      if (!kyberPreKeyMap.containsKey(kyberPreKeyId)) {
        throw InvalidKeyIdException("Unknown Kyber preKey $kyberPreKeyId")
      }
      val baseKeyB64 = encodeB64(baseKey.serialize())
      val set = usedKyberBaseKeys.getOrPut(kyberPreKeyId) { mutableSetOf() }
      if (!set.add(baseKeyB64)) {
        throw ReusedBaseKeyException("Ephemeral PQ base key already used for Kyber preKey $kyberPreKeyId")
      }
      val entity =
        SignalKyberBaseKeyEntity(
          uid = uid,
          kyberPreKeyId = kyberPreKeyId,
          signedPreKeyId = signedPreKeyId,
          baseKeyB64 = baseKeyB64,
          usedAtMs = System.currentTimeMillis(),
        )
      runBlocking(Dispatchers.IO) { db.signalKeyDao().insertUsedKyberBaseKey(entity) }
    }
  }

  // --- SessionStore ---

  override fun loadSession(address: SignalProtocolAddress): SessionRecord =
    synchronized(storeLock) {
      val bytes = sessionMap[AddrKey(address.name, address.deviceId)]
      if (bytes == null) SessionRecord() else SessionRecord(bytes)
    }

  override fun loadExistingSessions(addresses: MutableList<SignalProtocolAddress>): MutableList<SessionRecord> =
    synchronized(storeLock) {
      addresses.map { addr ->
        val bytes =
          sessionMap[AddrKey(addr.name, addr.deviceId)]
            ?: throw NoSessionException("No active session for ${addr.name}:${addr.deviceId}")
        SessionRecord(bytes)
      }.toMutableList()
    }

  override fun getSubDeviceSessions(name: String): MutableList<Int> =
    synchronized(storeLock) {
      sessionMap.keys
        .filter { it.name == name && it.deviceId != DEFAULT_SIGNAL_DEVICE_ID }
        .map { it.deviceId }
        .toMutableList()
    }

  override fun storeSession(address: SignalProtocolAddress, record: SessionRecord) {
    synchronized(storeLock) {
      val bytes = record.serialize()
      sessionMap[AddrKey(address.name, address.deviceId)] = bytes
      val entity =
        SignalSessionEntity(
          uid = uid,
          remoteName = address.name,
          deviceId = address.deviceId,
          recordB64 = encodeB64(bytes),
          updatedAtMs = System.currentTimeMillis(),
        )
      runBlocking(Dispatchers.IO) { db.signalSessionDao().upsertSession(entity) }
    }
  }

  override fun containsSession(address: SignalProtocolAddress): Boolean =
    synchronized(storeLock) {
      val bytes = sessionMap[AddrKey(address.name, address.deviceId)] ?: return@synchronized false
      SessionRecord(bytes).hasSenderChain()
    }

  override fun deleteSession(address: SignalProtocolAddress) {
    synchronized(storeLock) {
      sessionMap.remove(AddrKey(address.name, address.deviceId))
      runBlocking(Dispatchers.IO) {
        db.signalSessionDao().deleteSession(uid, address.name, address.deviceId)
      }
    }
  }

  override fun deleteAllSessions(name: String) {
    synchronized(storeLock) {
      val keys = sessionMap.keys.filter { it.name == name }
      keys.forEach { sessionMap.remove(it) }
      runBlocking(Dispatchers.IO) { db.signalSessionDao().deleteSessionsForName(uid, name) }
    }
  }

  // --- SenderKeyStore ---

  override fun storeSenderKey(
    sender: SignalProtocolAddress,
    distributionId: UUID,
    record: SenderKeyRecord,
  ) {
    synchronized(storeLock) {
      val bytes = record.serialize()
      val key = SenderKeyMapKey(sender.name, sender.deviceId, distributionId.toString())
      senderKeyMap[key] = bytes
      val entity =
        SignalSenderKeyEntity(
          uid = uid,
          remoteName = sender.name,
          deviceId = sender.deviceId,
          distributionId = key.distId,
          recordB64 = encodeB64(bytes),
          updatedAtMs = System.currentTimeMillis(),
        )
      runBlocking(Dispatchers.IO) { db.signalSenderKeyDao().upsertSenderKey(entity) }
    }
  }

  override fun loadSenderKey(
    sender: SignalProtocolAddress,
    distributionId: UUID,
  ): SenderKeyRecord? =
    synchronized(storeLock) {
      val bytes = senderKeyMap[SenderKeyMapKey(sender.name, sender.deviceId, distributionId.toString())]
      bytes?.let { SenderKeyRecord(it) }
    }

  private fun encodeB64(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)

  private fun decodeB64(b64: String): ByteArray = Base64.decode(b64, Base64.NO_WRAP)

  companion object {
    const val DEFAULT_SIGNAL_DEVICE_ID = 1

    suspend fun openForUser(
      uid: String,
      databaseProvider: AmKaDatabaseProvider,
    ): SqlCipherSignalProtocolStore? {
      val db = databaseProvider.getDatabaseForUser(uid)
      val identity = db.signalKeyDao().getIdentity(uid) ?: return null
      val preKeys = db.signalKeyDao().getAllPreKeys(uid)
      val usedBaseKeys = db.signalKeyDao().getAllUsedKyberBaseKeys(uid)
      val sessions = db.signalSessionDao().getAllSessions(uid)
      val peerIdentities = db.signalPeerIdentityDao().getAllPeerIdentities(uid)
      val senderKeys = db.signalSenderKeyDao().getAllSenderKeys(uid)
      return SqlCipherSignalProtocolStore(
        uid = uid,
        db = db,
        initialIdentity = identity,
        preKeys = preKeys,
        usedBaseKeys = usedBaseKeys,
        sessions = sessions,
        peerIdentities = peerIdentities,
        senderKeys = senderKeys,
      )
    }
  }
}
