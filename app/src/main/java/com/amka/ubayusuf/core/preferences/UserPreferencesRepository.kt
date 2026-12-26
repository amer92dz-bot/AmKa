package com.amka.ubayusuf.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.security.MessageDigest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class LocalContact(
  val uid: String,
  val username: String,
  val firstName: String,
  val lastName: String,
  val photoUrl: String? = null,
  val addedAtMs: Long = 0L,
) {
  val fullName: String
    get() = "$firstName $lastName".trim().ifBlank { "@$username" }
}

enum class ThemeMode {
  SYSTEM,
  LIGHT,
  DARK,
}

enum class AppLanguage(val tag: String?) {
  SYSTEM(null),
  ENGLISH("en"),
  ARABIC("ar"),
}

data class UserPreferences(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val language: AppLanguage = AppLanguage.SYSTEM,
  val pendingDeletionUid: String? = null,
  val lastUpdateCheckAtMs: Long = 0L,
  val snoozedUpdateVersionCode: Int = 0,
  val snoozedUpdateAtMs: Long = 0L,
  val notificationPermissionPrompted: Boolean = false,
)

data class UserSecurityCredentials(
  val wrappedDbKeyB64: String? = null,
  val wrappedDbIvB64: String? = null,
  val deviceId: String? = null,
)

fun vaultScopeForUid(uid: String): String {
  val digest = MessageDigest.getInstance("SHA-256").digest(uid.toByteArray(Charsets.UTF_8))
  return digest.take(12).joinToString("") { "%02x".format(it) }
}

private val Context.amkaPrefsDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "amka_user_preferences")

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

  constructor(context: Context) : this(context.applicationContext.amkaPrefsDataStore)

  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LANGUAGE = stringPreferencesKey("language")
    val PENDING_DELETION_UID = stringPreferencesKey("pending_deletion_uid")
    val LAST_UPDATE_CHECK_AT_MS = longPreferencesKey("last_update_check_at_ms")
    val SNOOZED_UPDATE_VERSION_CODE = intPreferencesKey("snoozed_update_version_code")
    val SNOOZED_UPDATE_AT_MS = longPreferencesKey("snoozed_update_at_ms")
    val NOTIFICATION_PERMISSION_PROMPTED = booleanPreferencesKey("notification_permission_prompted")

    fun wrappedDbKey(scope: String) = stringPreferencesKey("wrapped_db_key_$scope")
    fun wrappedDbIv(scope: String) = stringPreferencesKey("wrapped_db_iv_$scope")
    fun deviceId(scope: String) = stringPreferencesKey("device_id_$scope")
    fun localContacts(scope: String) = stringPreferencesKey("local_contacts_$scope")
    fun declinedPeerUids(scope: String) = stringPreferencesKey("declined_peer_uids_$scope")
    fun notifiedRelayIds(scope: String) = stringPreferencesKey("notified_relay_ids_$scope")
    fun chatHeadsEnabled(scope: String) = booleanPreferencesKey("chat_heads_enabled_$scope")
    fun chatHeadsShowName(scope: String) = booleanPreferencesKey("chat_heads_show_name_$scope")
    fun keepConnectedEnabled(scope: String) = booleanPreferencesKey("keep_connected_enabled_$scope")
  }

  private val jsonCodec = Json { ignoreUnknownKeys = true }

  val preferences: Flow<UserPreferences> =
    dataStore.data.map { prefs ->
      UserPreferences(
        themeMode =
          prefs[Keys.THEME_MODE]?.let { raw ->
            enumValues<ThemeMode>().firstOrNull { it.name == raw }
          } ?: ThemeMode.SYSTEM,
        language =
          prefs[Keys.LANGUAGE]?.let { raw ->
            enumValues<AppLanguage>().firstOrNull { it.name == raw }
          } ?: AppLanguage.SYSTEM,
        pendingDeletionUid = prefs[Keys.PENDING_DELETION_UID],
        lastUpdateCheckAtMs = prefs[Keys.LAST_UPDATE_CHECK_AT_MS] ?: 0L,
        snoozedUpdateVersionCode = prefs[Keys.SNOOZED_UPDATE_VERSION_CODE] ?: 0,
        snoozedUpdateAtMs = prefs[Keys.SNOOZED_UPDATE_AT_MS] ?: 0L,
        notificationPermissionPrompted = prefs[Keys.NOTIFICATION_PERMISSION_PROMPTED] ?: false,
      )
    }

  suspend fun setThemeMode(mode: ThemeMode) {
    dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setLanguage(language: AppLanguage) {
    dataStore.edit { it[Keys.LANGUAGE] = language.name }
  }

  suspend fun getUserSecurityCredentials(uid: String): UserSecurityCredentials {
    val scope = vaultScopeForUid(uid)
    val prefs = dataStore.data.first()
    return UserSecurityCredentials(
      wrappedDbKeyB64 = prefs[Keys.wrappedDbKey(scope)],
      wrappedDbIvB64 = prefs[Keys.wrappedDbIv(scope)],
      deviceId = prefs[Keys.deviceId(scope)],
    )
  }

  suspend fun saveWrappedDbKey(uid: String, ciphertextB64: String, ivB64: String) {
    val scope = vaultScopeForUid(uid)
    dataStore.edit {
      it[Keys.wrappedDbKey(scope)] = ciphertextB64
      it[Keys.wrappedDbIv(scope)] = ivB64
    }
  }

  suspend fun clearWrappedDbKey(uid: String) {
    val scope = vaultScopeForUid(uid)
    dataStore.edit {
      it.remove(Keys.wrappedDbKey(scope))
      it.remove(Keys.wrappedDbIv(scope))
    }
  }

  suspend fun getDeviceId(uid: String): String? {
    val scope = vaultScopeForUid(uid)
    return dataStore.data.first()[Keys.deviceId(scope)]
  }

  suspend fun saveDeviceId(uid: String, deviceId: String) {
    val scope = vaultScopeForUid(uid)
    dataStore.edit { it[Keys.deviceId(scope)] = deviceId }
  }

  suspend fun clearUserSecurityData(uid: String) {
    val scope = vaultScopeForUid(uid)
    dataStore.edit {
      it.remove(Keys.wrappedDbKey(scope))
      it.remove(Keys.wrappedDbIv(scope))
      it.remove(Keys.deviceId(scope))
      it.remove(Keys.localContacts(scope))
      it.remove(Keys.declinedPeerUids(scope))
      it.remove(Keys.notifiedRelayIds(scope))
      it.remove(Keys.chatHeadsEnabled(scope))
      it.remove(Keys.chatHeadsShowName(scope))
      it.remove(Keys.keepConnectedEnabled(scope))
    }
  }

  fun observeLocalContacts(uid: String?): Flow<List<LocalContact>> {
    if (uid.isNullOrBlank()) return kotlinx.coroutines.flow.flowOf(emptyList())
    val key = Keys.localContacts(vaultScopeForUid(uid))
    return dataStore.data.map { prefs -> decodeContacts(prefs[key]) }
  }

  suspend fun getLocalContacts(uid: String): List<LocalContact> {
    val key = Keys.localContacts(vaultScopeForUid(uid))
    return decodeContacts(dataStore.data.first()[key])
  }

  suspend fun upsertLocalContact(uid: String, contact: LocalContact) {
    val key = Keys.localContacts(vaultScopeForUid(uid))
    dataStore.edit { prefs ->
      val current = decodeContacts(prefs[key]).filterNot { it.uid == contact.uid }
      val updated = (current + contact).sortedBy { it.fullName.lowercase() }
      prefs[key] = jsonCodec.encodeToString(updated)
    }
  }

  suspend fun removeLocalContact(uid: String, peerUid: String) {
    val key = Keys.localContacts(vaultScopeForUid(uid))
    dataStore.edit { prefs ->
      val updated = decodeContacts(prefs[key]).filterNot { it.uid == peerUid }
      if (updated.isEmpty()) {
        prefs.remove(key)
      } else {
        prefs[key] = jsonCodec.encodeToString(updated)
      }
    }
  }

  suspend fun clearLocalContacts(uid: String) {
    val scope = vaultScopeForUid(uid)
    dataStore.edit {
      it.remove(Keys.localContacts(scope))
      it.remove(Keys.declinedPeerUids(scope))
    }
  }

  fun observeDeclinedPeerUids(uid: String?): Flow<Set<String>> {
    if (uid.isNullOrBlank()) return kotlinx.coroutines.flow.flowOf(emptySet())
    val key = Keys.declinedPeerUids(vaultScopeForUid(uid))
    return dataStore.data.map { prefs -> decodeStringList(prefs[key]).toSet() }
  }

  suspend fun getDeclinedPeerUids(uid: String): Set<String> {
    val key = Keys.declinedPeerUids(vaultScopeForUid(uid))
    return decodeStringList(dataStore.data.first()[key]).toSet()
  }

  suspend fun addDeclinedPeerUid(uid: String, peerUid: String) {
    val trimmed = peerUid.trim()
    if (trimmed.isEmpty()) return
    val key = Keys.declinedPeerUids(vaultScopeForUid(uid))
    dataStore.edit { prefs ->
      val merged = (decodeStringList(prefs[key]) + trimmed).distinct()
      prefs[key] = jsonCodec.encodeToString(merged)
    }
  }

  suspend fun removeDeclinedPeerUid(uid: String, peerUid: String) {
    val trimmed = peerUid.trim()
    if (trimmed.isEmpty()) return
    val key = Keys.declinedPeerUids(vaultScopeForUid(uid))
    dataStore.edit { prefs ->
      val updated = decodeStringList(prefs[key]).filterNot { it == trimmed }
      if (updated.isEmpty()) {
        prefs.remove(key)
      } else {
        prefs[key] = jsonCodec.encodeToString(updated)
      }
    }
  }

  suspend fun replaceLocalContactsAndDeclinedPeers(
    uid: String,
    contacts: List<LocalContact>,
    declinedPeerUids: Set<String>,
  ) {
    val scope = vaultScopeForUid(uid)
    val contactsKey = Keys.localContacts(scope)
    val declinedKey = Keys.declinedPeerUids(scope)
    val cleanedContacts =
      contacts
        .filter { it.uid.isNotBlank() && it.uid != uid }
        .distinctBy { it.uid }
        .sortedBy { it.fullName.lowercase() }
    val cleanedDeclined =
      declinedPeerUids
        .map { it.trim() }
        .filter { it.isNotEmpty() && it != uid }
        .distinct()
    dataStore.edit { prefs ->
      if (cleanedContacts.isEmpty()) {
        prefs.remove(contactsKey)
      } else {
        prefs[contactsKey] = jsonCodec.encodeToString(cleanedContacts)
      }
      if (cleanedDeclined.isEmpty()) {
        prefs.remove(declinedKey)
      } else {
        prefs[declinedKey] = jsonCodec.encodeToString(cleanedDeclined)
      }
    }
  }

  private fun decodeContacts(raw: String?): List<LocalContact> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching { jsonCodec.decodeFromString<List<LocalContact>>(raw) }
      .getOrDefault(emptyList())
  }

  suspend fun setPendingDeletionUid(uid: String?) {
    dataStore.edit {
      if (uid == null) it.remove(Keys.PENDING_DELETION_UID)
      else it[Keys.PENDING_DELETION_UID] = uid
    }
  }

  suspend fun recordUpdateCheck(timestampMs: Long) {
    dataStore.edit { it[Keys.LAST_UPDATE_CHECK_AT_MS] = timestampMs }
  }

  suspend fun snoozeUpdateVersion(versionCode: Int, timestampMs: Long) {
    dataStore.edit {
      it[Keys.SNOOZED_UPDATE_VERSION_CODE] = versionCode
      it[Keys.SNOOZED_UPDATE_AT_MS] = timestampMs
    }
  }

  suspend fun setNotificationPermissionPrompted(prompted: Boolean = true) {
    dataStore.edit { it[Keys.NOTIFICATION_PERMISSION_PROMPTED] = prompted }
  }

  suspend fun getNotifiedRelayIds(uid: String): Set<String> {
    val key = Keys.notifiedRelayIds(vaultScopeForUid(uid))
    return decodeStringList(dataStore.data.first()[key]).toSet()
  }

  suspend fun recordNotifiedRelayIds(uid: String, newMessageIds: Collection<String>, maxRetained: Int = 100) {
    if (newMessageIds.isEmpty()) return
    val key = Keys.notifiedRelayIds(vaultScopeForUid(uid))
    dataStore.edit { prefs ->
      val existing = decodeStringList(prefs[key])
      val merged = (existing + newMessageIds).distinct().takeLast(maxRetained)
      prefs[key] = jsonCodec.encodeToString(merged)
    }
  }

  suspend fun clearNotifiedRelayIds(uid: String) {
    val key = Keys.notifiedRelayIds(vaultScopeForUid(uid))
    dataStore.edit { it.remove(key) }
  }

  fun observeChatHeadsEnabled(uid: String?): Flow<Boolean> {
    if (uid.isNullOrBlank()) return kotlinx.coroutines.flow.flowOf(false)
    val key = Keys.chatHeadsEnabled(vaultScopeForUid(uid))
    return dataStore.data.map { prefs -> prefs[key] ?: false }
  }

  suspend fun isChatHeadsEnabled(uid: String): Boolean {
    val key = Keys.chatHeadsEnabled(vaultScopeForUid(uid))
    return dataStore.data.first()[key] ?: false
  }

  suspend fun setChatHeadsEnabled(uid: String, enabled: Boolean) {
    val key = Keys.chatHeadsEnabled(vaultScopeForUid(uid))
    dataStore.edit { it[key] = enabled }
  }

  fun observeChatHeadsShowName(uid: String?): Flow<Boolean> {
    if (uid.isNullOrBlank()) return kotlinx.coroutines.flow.flowOf(false)
    val key = Keys.chatHeadsShowName(vaultScopeForUid(uid))
    return dataStore.data.map { prefs -> prefs[key] ?: false }
  }

  suspend fun isChatHeadsShowName(uid: String): Boolean {
    val key = Keys.chatHeadsShowName(vaultScopeForUid(uid))
    return dataStore.data.first()[key] ?: false
  }

  suspend fun setChatHeadsShowName(uid: String, showName: Boolean) {
    val key = Keys.chatHeadsShowName(vaultScopeForUid(uid))
    dataStore.edit { it[key] = showName }
  }

  suspend fun clearChatHeadPreferences(uid: String) {
    val scope = vaultScopeForUid(uid)
    dataStore.edit {
      it.remove(Keys.chatHeadsEnabled(scope))
      it.remove(Keys.chatHeadsShowName(scope))
    }
  }

  fun observeKeepConnectedEnabled(uid: String?): Flow<Boolean> {
    if (uid.isNullOrBlank()) return kotlinx.coroutines.flow.flowOf(true)
    val key = Keys.keepConnectedEnabled(vaultScopeForUid(uid))
    return dataStore.data.map { prefs -> prefs[key] ?: true }
  }

  suspend fun isKeepConnectedEnabled(uid: String): Boolean {
    val key = Keys.keepConnectedEnabled(vaultScopeForUid(uid))
    return dataStore.data.first()[key] ?: true
  }

  suspend fun setKeepConnectedEnabled(uid: String, enabled: Boolean) {
    val key = Keys.keepConnectedEnabled(vaultScopeForUid(uid))
    dataStore.edit { it[key] = enabled }
  }

  private fun decodeStringList(raw: String?): List<String> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching { jsonCodec.decodeFromString<List<String>>(raw) }
      .getOrDefault(emptyList())
  }
}
