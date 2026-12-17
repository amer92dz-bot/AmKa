package com.amka.ubayusuf.data.auth

import android.content.Context
import android.os.Build
import com.amka.ubayusuf.core.crypto.GeneratedIdentityBundle
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.CredentialAuthHelper
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.firebase.GoogleSignInOutcome
import com.amka.ubayusuf.core.firebase.OperationType
import com.amka.ubayusuf.core.firebase.handleFirestoreError
import com.amka.ubayusuf.core.firebase.unwrapFirebaseException
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.MemberEntity
import com.amka.ubayusuf.data.local.SecurityEventEntity
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.SecurityAlertDoc
import com.amka.ubayusuf.data.remote.SecurityStateDoc
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface AccountGateState {
  data object Unauthenticated : AccountGateState
  data object Loading : AccountGateState
  data class NeedsProfileCompletion(
    val uid: String,
    val email: String,
    val suggestedFirstName: String,
    val suggestedLastName: String,
  ) : AccountGateState

  data class DeviceSuperseded(
    val profile: UserProfileDoc,
    val remoteDeviceId: String,
    val bindingSeq: Long,
  ) : AccountGateState

  data class PendingApproval(
    val profile: UserProfileDoc,
    val isAdmin: Boolean,
    val unackedAlerts: List<SecurityAlertDoc>,
  ) : AccountGateState

  data class Rejected(val profile: UserProfileDoc) : AccountGateState
  data class Suspended(val profile: UserProfileDoc) : AccountGateState
  data class DeletedTombstoned(val uid: String) : AccountGateState
  data class NeedsLocalIdentityRecovery(
    val profile: UserProfileDoc,
    val isAdmin: Boolean,
    val securityState: SecurityStateDoc?,
    val unackedAlerts: List<SecurityAlertDoc>,
    val activeDeviceId: String,
    val localVaultCorrupted: Boolean = false,
  ) : AccountGateState

  data class Approved(
    val profile: UserProfileDoc,
    val isAdmin: Boolean,
    val securityState: SecurityStateDoc?,
    val unackedAlerts: List<SecurityAlertDoc>,
    val activeDeviceId: String,
  ) : AccountGateState

  data class Error(val message: String) : AccountGateState
}

enum class LocalIdentityHealth {
  READY,
  MISSING_IDENTITY,
  VAULT_UNAVAILABLE,
}

interface AccountGatePort {
  val authUidFlow: Flow<String?>
  fun currentUid(): String?
  fun currentUserDisplayName(): String?
  fun currentUserEmail(): String?
  fun observeUserDoc(uid: String): Flow<AmKaResult<UserProfileDoc?>>
  fun observeSecurityState(uid: String): Flow<AmKaResult<SecurityStateDoc?>>
  fun observeAdminStatus(uid: String): Flow<Boolean>
  fun observeUnackedAlerts(uid: String): Flow<List<SecurityAlertDoc>>
  suspend fun performIdentityAndDeviceReinitialization(
    uid: String,
    localDeviceId: String,
  ): AmKaResult<Unit>

  suspend fun signOut() {}
}

private data class GateRemoteTuple(
  val userRes: AmKaResult<UserProfileDoc?>,
  val secRes: AmKaResult<SecurityStateDoc?>,
  val isAdmin: Boolean,
  val alerts: List<SecurityAlertDoc>,
)

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class AuthAndAccountRepository(
  private val appContext: Context,
  private val sparkProvider: FirebaseSparkProvider,
  private val prefsRepo: UserPreferencesRepository,
  private val databaseProvider: AmKaDatabaseProvider,
  private val signalIdentityManager: SignalIdentityManager,
  private val credentialAuthHelper: CredentialAuthHelper,
  private val deletionCoordinator: AccountDeletionCoordinator,
  private val usernameDirectoryPort: UsernameDirectoryPort =
    FirestoreUsernameDirectoryPort { sparkProvider.firestore },
  private val gatePort: AccountGatePort? = null,
  private val userSearchPort: UserSearchPort =
    FirestoreUserSearchPort(
      firestoreProvider = { sparkProvider.firestore },
      currentUidProvider = { gatePort?.currentUid() ?: sparkProvider.auth?.currentUser?.uid },
      currentUsernameProvider = { null },
      usernameDirectoryPort = usernameDirectoryPort,
    ),
) {

  val isFirebaseConfigured: Boolean
    get() = sparkProvider.isConfigured

  private val _localIdentityRefreshTrigger = MutableStateFlow(0L)
  val localIdentityRefreshTrigger: StateFlow<Long> = _localIdentityRefreshTrigger.asStateFlow()

  fun notifyLocalIdentityChanged() {
    _localIdentityRefreshTrigger.update { it + 1L }
  }

  val authUidFlow: Flow<String?> =
    gatePort?.authUidFlow
      ?: callbackFlow {
        val auth = sparkProvider.auth
        if (auth == null) {
          trySend(null)
          awaitClose {}
          return@callbackFlow
        }
        val listener = FirebaseAuth.AuthStateListener { fa -> trySend(fa.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser?.uid)
        awaitClose { auth.removeAuthStateListener(listener) }
      }

  fun observeGateState(): Flow<AccountGateState> =
    authUidFlow.flatMapLatest { uid ->
      val db = sparkProvider.firestore
      if (uid == null || (gatePort == null && db == null)) {
        flowOf(AccountGateState.Unauthenticated)
      } else {
        val localStateFlow =
          localIdentityRefreshTrigger.map {
            val localDeviceId = getOrCreateLocalDeviceId(uid)
            val identityHealth = checkLocalIdentityHealth(uid)
            localDeviceId to identityHealth
          }
        val remoteFlow =
          combine(
            gatePort?.observeUserDoc(uid) ?: observeUserDoc(db!!, uid),
            gatePort?.observeSecurityState(uid) ?: observeSecurityState(db!!, uid),
            gatePort?.observeAdminStatus(uid) ?: observeAdminStatus(db!!, uid),
            gatePort?.observeUnackedAlerts(uid) ?: observeUnackedAlerts(db!!, uid),
          ) { userRes, secRes, isAdmin, alerts ->
            GateRemoteTuple(userRes, secRes, isAdmin, alerts)
          }
        combine(
          remoteFlow,
          prefsRepo.preferences.map { it.pendingDeletionUid }.distinctUntilChanged(),
          localStateFlow,
        ) { remote, pendingDeletionUid, (localDeviceId, identityHealth) ->
          val userRes = remote.userRes
          val secRes = remote.secRes
          val isAdmin = remote.isAdmin
          val alerts = remote.alerts

          if (secRes is AmKaResult.Error && userRes is AmKaResult.Error) {
            return@combine AccountGateState.Error(userRes.message)
          }
          val user = (userRes as? AmKaResult.Success)?.data
          val sec = (secRes as? AmKaResult.Success)?.data

          if (
            pendingDeletionUid == uid ||
              sec?.accountDeleted == true ||
              user?.status == UserProfileDoc.STATUS_DELETED
          ) {
            return@combine AccountGateState.DeletedTombstoned(uid)
          }
          if (user == null) {
            val displayName =
              gatePort?.currentUserDisplayName() ?: sparkProvider.auth?.currentUser?.displayName
            val email =
              gatePort?.currentUserEmail() ?: sparkProvider.auth?.currentUser?.email.orEmpty()
            val (first, last) = splitDisplayName(displayName)
            return@combine AccountGateState.NeedsProfileCompletion(
              uid = uid,
              email = email,
              suggestedFirstName = first,
              suggestedLastName = last,
            )
          }
          if (sec != null && sec.activeDeviceId.isNotBlank() && sec.activeDeviceId != localDeviceId) {
            return@combine AccountGateState.DeviceSuperseded(
              profile = user,
              remoteDeviceId = sec.activeDeviceId,
              bindingSeq = sec.bindingSeq,
            )
          }
          when (user.status) {
            UserProfileDoc.STATUS_PENDING ->
              AccountGateState.PendingApproval(profile = user, isAdmin = isAdmin, unackedAlerts = alerts)
            UserProfileDoc.STATUS_REJECTED -> AccountGateState.Rejected(profile = user)
            UserProfileDoc.STATUS_SUSPENDED -> AccountGateState.Suspended(profile = user)
            UserProfileDoc.STATUS_APPROVED -> {
              val secMissingDevice = sec != null && sec.activeDeviceId.isBlank()
              if (identityHealth != LocalIdentityHealth.READY || secMissingDevice) {
                AccountGateState.NeedsLocalIdentityRecovery(
                  profile = user,
                  isAdmin = isAdmin,
                  securityState = sec,
                  unackedAlerts = alerts,
                  activeDeviceId = localDeviceId,
                  localVaultCorrupted = identityHealth == LocalIdentityHealth.VAULT_UNAVAILABLE,
                )
              } else {
                AccountGateState.Approved(
                  profile = user,
                  isAdmin = isAdmin,
                  securityState = sec,
                  unackedAlerts = alerts,
                  activeDeviceId = localDeviceId,
                )
              }
            }
            else -> AccountGateState.PendingApproval(profile = user, isAdmin = isAdmin, unackedAlerts = alerts)
          }
        }
      }
    }

  suspend fun signInWithEmail(email: String, password: String): AmKaResult<Unit> {
    val auth = sparkProvider.auth ?: return AmKaResult.Error("Firebase is not configured yet.")
    return try {
      val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
      val user = result.user ?: return AmKaResult.Error("Sign-in returned no user.")
      ensureIdentityAndDeviceBinding(user, firstName = null, lastName = null, username = null, phone = "")
    } catch (e: Exception) {
      val actual = unwrapFirebaseException(e)
      AmKaResult.Error(actual.localizedMessage ?: "Email sign-in failed.", actual)
    }
  }

  suspend fun registerWithEmail(
    firstName: String,
    lastName: String,
    username: String,
    email: String,
    password: String,
    phoneNumber: String,
  ): AmKaResult<Unit> {
    val auth = sparkProvider.auth ?: return AmKaResult.Error("Firebase is not configured yet.")
    val normalizedUsername = UsernamePolicy.normalize(username)
    if (!UsernamePolicy.isValid(normalizedUsername)) {
      return AmKaResult.Error("Username must be 3–20 characters using lowercase letters, numbers, or underscores.")
    }
    return try {
      val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
      val user = result.user ?: return AmKaResult.Error("Account creation returned no user.")
      ensureIdentityAndDeviceBinding(
        user = user,
        firstName = firstName.trim(),
        lastName = lastName.trim(),
        username = normalizedUsername,
        phone = phoneNumber.trim(),
      )
    } catch (e: Exception) {
      val actual = unwrapFirebaseException(e)
      AmKaResult.Error(actual.localizedMessage ?: "Registration failed.", actual)
    }
  }

  suspend fun signInWithGoogle(activityContext: Context): AmKaResult<Unit> {
    val auth = sparkProvider.auth ?: return AmKaResult.Error("Firebase is not configured yet.")
    return when (val outcome = credentialAuthHelper.requestGoogleSignIn(activityContext)) {
      is GoogleSignInOutcome.Cancelled -> AmKaResult.Error("Sign-in cancelled.")
      is GoogleSignInOutcome.Failure -> AmKaResult.Error(outcome.message)
      is GoogleSignInOutcome.Success -> {
        try {
          val authRes = auth.signInWithCredential(outcome.credential).await()
          val user = authRes.user ?: return AmKaResult.Error("Google sign-in returned no user.")
          // Defer new Google accounts to NeedsProfileCompletion so they choose a required username.
          ensureIdentityAndDeviceBinding(user, firstName = null, lastName = null, username = null, phone = "")
        } catch (e: Exception) {
          val actual = unwrapFirebaseException(e)
          AmKaResult.Error(actual.localizedMessage ?: "Google sign-in failed.", actual)
        }
      }
    }
  }

  suspend fun reclaimDeviceForCurrentAccount(): AmKaResult<Unit> {
    val user = sparkProvider.auth?.currentUser ?: return AmKaResult.Error("Not signed in.")
    return ensureIdentityAndDeviceBinding(user, firstName = null, lastName = null, username = null, phone = "")
  }

  suspend fun reinitializeLocalEncryptionKeys(): AmKaResult<Unit> {
    if (gatePort != null) {
      val uid = gatePort.currentUid() ?: return AmKaResult.Error("Not signed in.")
      val localDeviceId = getOrCreateLocalDeviceId(uid)
      val res = gatePort.performIdentityAndDeviceReinitialization(uid, localDeviceId)
      if (res is AmKaResult.Success) {
        notifyLocalIdentityChanged()
      }
      return res
    }
    return reclaimDeviceForCurrentAccount()
  }

  suspend fun checkLocalIdentityHealth(uid: String): LocalIdentityHealth =
    withContext(Dispatchers.IO) {
      val identity =
        runCatching {
          databaseProvider.getDatabaseForUser(uid).signalKeyDao().getIdentity(uid)
        }.getOrElse {
          return@withContext LocalIdentityHealth.VAULT_UNAVAILABLE
        }
      if (
        identity == null ||
          identity.identityKeyPairB64.isBlank() ||
          identity.identityKeyPubB64.isBlank()
      ) {
        LocalIdentityHealth.MISSING_IDENTITY
      } else {
        LocalIdentityHealth.READY
      }
    }

  suspend fun completePendingProfile(
    firstName: String,
    lastName: String,
    username: String,
    phoneNumber: String,
  ): AmKaResult<Unit> {
    val user = sparkProvider.auth?.currentUser ?: return AmKaResult.Error("Not signed in.")
    val normalizedUsername = UsernamePolicy.normalize(username)
    if (!UsernamePolicy.isValid(normalizedUsername)) {
      return AmKaResult.Error("Username must be 3–20 characters using lowercase letters, numbers, or underscores.")
    }
    return ensureIdentityAndDeviceBinding(
      user = user,
      firstName = firstName.trim(),
      lastName = lastName.trim(),
      username = normalizedUsername,
      phone = phoneNumber.trim(),
    )
  }

  suspend fun updateUsername(rawNewUsername: String): AmKaResult<String> {
    val uid = sparkProvider.auth?.currentUser?.uid ?: return AmKaResult.Error("Not signed in.")
    return usernameDirectoryPort.updateUsername(uid, rawNewUsername)
  }

  suspend fun lookupContactByUsername(
    selfUid: String,
    selfUsername: String?,
    rawTargetUsername: String,
  ): ContactLookupOutcome =
    usernameDirectoryPort.lookupApprovedContactByUsername(
      selfUid = selfUid,
      selfUsername = selfUsername,
      rawTargetUsername = rawTargetUsername,
    )

  suspend fun searchUsers(
    selfUid: String,
    selfUsername: String?,
    rawQuery: String,
  ): UserSearchOutcome =
    userSearchPort.searchUsersOutcome(
      selfUid = selfUid,
      selfUsername = selfUsername,
      query = rawQuery,
    )

  suspend fun fetchUserProfile(uid: String): UserProfileDoc? {
    val db = sparkProvider.firestore ?: return null
    val cleanUid = uid.trim()
    if (cleanUid.isEmpty()) return null
    return runCatching {
      db.collection("users").document(cleanUid).get().await().toObject(UserProfileDoc::class.java)
    }.getOrNull()
  }

  suspend fun blockUser(selfUid: String, targetUid: String): AmKaResult<Unit> {
    val db =
      sparkProvider.firestore
        ?: return AmKaResult.Error("Firestore backend is not configured.", java.io.IOException("Offline"))
    val cleanSelf = selfUid.trim()
    val cleanTarget = targetUid.trim()
    if (cleanSelf.isEmpty() || cleanTarget.isEmpty() || cleanSelf == cleanTarget) {
      return AmKaResult.Error("Invalid user to block.")
    }
    return try {
      val blockRef =
        db.collection("users").document(cleanSelf).collection("blocked").document(cleanTarget)
      val existing = blockRef.get().await()
      if (!existing.exists()) {
        blockRef
          .set(
            mapOf(
              "targetUid" to cleanTarget,
              "createdAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      }
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      AmKaResult.Error(
        handleFirestoreError(e, OperationType.WRITE, "users/$cleanSelf/blocked/$cleanTarget", cleanSelf),
        e,
      )
    }
  }

  suspend fun sendPasswordReset(email: String): AmKaResult<Unit> {
    val auth = sparkProvider.auth ?: return AmKaResult.Error("Firebase is not configured yet.")
    return try {
      auth.sendPasswordResetEmail(email.trim()).await()
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      val actual = unwrapFirebaseException(e)
      AmKaResult.Error(actual.localizedMessage ?: "Unable to send reset email.", actual)
    }
  }

  suspend fun signOut() {
    withContext(NonCancellable) {
      val currentUid = sparkProvider.auth?.currentUser?.uid
      markPresenceOfflineBeforeSignOut()
      runCatching { com.amka.ubayusuf.notifications.InboundNotificationScheduler.cancelAll(appContext) }
      if (!currentUid.isNullOrBlank()) {
        runCatching { prefsRepo.clearNotifiedRelayIds(currentUid) }
      }
      runCatching { sparkProvider.auth?.signOut() }
      runCatching { gatePort?.signOut() }
      credentialAuthHelper.clearCredentialState(appContext)
      databaseProvider.closeSession()
    }
  }

  suspend fun resumePendingDeletionIfNeeded() {
    val pendingUid = prefsRepo.preferences.first().pendingDeletionUid ?: return
    deletionCoordinator.resumePendingDeletionIfNeeded(pendingUid)
  }

  suspend fun deleteCurrentAccount(knownPeerUids: List<String>): AmKaResult<Unit> =
    deletionCoordinator.deleteCurrentAccount(knownPeerUids)

  suspend fun acknowledgeSecurityAlert(alertId: String): AmKaResult<Unit> {
    val uid = sparkProvider.auth?.currentUser?.uid ?: return AmKaResult.Error("Not signed in.")
    val db = sparkProvider.firestore ?: return AmKaResult.Error("Firestore unconfigured.")
    return try {
      db.collection("users")
        .document(uid)
        .collection("securityAlerts")
        .document(alertId)
        .update("acknowledged", true)
        .await()
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      AmKaResult.Error(handleFirestoreError(e, OperationType.UPDATE, "securityAlerts/$alertId", uid), e)
    }
  }

  suspend fun updatePrivacy(hideOnlineStatus: Boolean, hideLastSeen: Boolean): AmKaResult<Unit> {
    val uid = sparkProvider.auth?.currentUser?.uid ?: return AmKaResult.Error("Not signed in.")
    val db = sparkProvider.firestore ?: return AmKaResult.Error("Firestore unconfigured.")
    return try {
      db.collection("users")
        .document(uid)
        .update(
          mapOf(
            "hideOnlineStatus" to hideOnlineStatus,
            "hideLastSeen" to hideLastSeen,
            "lastActivityAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      if (hideOnlineStatus) {
        runCatching { db.collection("presenceOnline").document(uid).delete().await() }
      } else {
        runCatching {
          db.collection("presenceOnline")
            .document(uid)
            .set(mapOf("isOnline" to true, "updatedAt" to FieldValue.serverTimestamp()))
            .await()
        }
      }
      if (hideLastSeen) {
        runCatching { db.collection("presenceLastSeen").document(uid).delete().await() }
      } else {
        runCatching {
          db.collection("presenceLastSeen")
            .document(uid)
            .set(
              mapOf(
                "lastSeenAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        }
      }
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      AmKaResult.Error(handleFirestoreError(e, OperationType.UPDATE, "users/$uid", uid), e)
    }
  }

  /**
   * Publishes the signed-in user's online/offline status and lastSeen timestamp in strict
   * compliance with `firestore.rules` (/presenceOnline/{uid} and /presenceLastSeen/{uid}) and
   * the user's `hideOnlineStatus` / `hideLastSeen` privacy flags.
   */
  suspend fun setOwnPresence(
    uid: String,
    isOnline: Boolean,
    hideOnlineStatus: Boolean,
    hideLastSeen: Boolean,
  ) {
    val db = sparkProvider.firestore ?: return
    val currentUid = sparkProvider.auth?.currentUser?.uid ?: return
    if (currentUid != uid) return
    withContext(NonCancellable) {
      if (!hideOnlineStatus) {
        runCatching {
          db.collection("presenceOnline")
            .document(uid)
            .set(
              mapOf(
                "isOnline" to isOnline,
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        }.onFailure { e ->
          handleFirestoreError(e, OperationType.WRITE, "presenceOnline/$uid", uid)
        }
      } else {
        runCatching { db.collection("presenceOnline").document(uid).delete().await() }
      }

      if (!hideLastSeen) {
        runCatching {
          db.collection("presenceLastSeen")
            .document(uid)
            .set(
              mapOf(
                "lastSeenAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        }.onFailure { e ->
          handleFirestoreError(e, OperationType.WRITE, "presenceLastSeen/$uid", uid)
        }
      }
    }
  }

  private suspend fun markPresenceOfflineBeforeSignOut() {
    val uid = sparkProvider.auth?.currentUser?.uid ?: return
    val db = sparkProvider.firestore ?: return
    val profile =
      runCatching {
        db.collection("users").document(uid).get().await().toObject(UserProfileDoc::class.java)
      }.getOrNull()
    if (profile != null && profile.status == UserProfileDoc.STATUS_APPROVED) {
      setOwnPresence(
        uid = uid,
        isOnline = false,
        hideOnlineStatus = profile.hideOnlineStatus,
        hideLastSeen = profile.hideLastSeen,
      )
    }
  }

  suspend fun adminUpdateMemberStatus(targetUid: String, newStatus: String): AmKaResult<Unit> {
    val uid = sparkProvider.auth?.currentUser?.uid ?: return AmKaResult.Error("Not signed in.")
    val db = sparkProvider.firestore ?: return AmKaResult.Error("Firestore unconfigured.")
    if (targetUid == uid) {
      return AmKaResult.Error("Admins cannot change their own membership status.")
    }
    return try {
      db.collection("users")
        .document(targetUid)
        .update(
          mapOf(
            "status" to newStatus,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      AmKaResult.Error(handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid", uid), e)
    }
  }

  /**
   * Directory listing is strictly restricted to admins (`AdminPanelTab`).
   * Ordinary members NEVER query `/users` list and instead discover peers exclusively by username.
   */
  fun observeDirectoryMembers(currentUid: String, isAdmin: Boolean): Flow<List<UserProfileDoc>> {
    if (!isAdmin) return flowOf(emptyList())
    val db = sparkProvider.firestore ?: return flowOf(emptyList())
    return callbackFlow {
      val listener =
        db.collection("users").addSnapshotListener { snap, error ->
          if (error != null) {
            handleFirestoreError(error, OperationType.LIST, "users", currentUid)
            trySend(emptyList())
            return@addSnapshotListener
          }
          val list =
            snap
              ?.documents
              ?.mapNotNull { it.toObject(UserProfileDoc::class.java) }
              ?.filter { it.status != UserProfileDoc.STATUS_DELETED }
              ?.sortedBy { it.firstName.lowercase() }
              .orEmpty()
          trySend(list)
        }
      awaitClose { listener.remove() }
    }
  }

  /**
   * Observes individual peer profiles (`allow get`), online status, and last seen ONLY for
   * peers already known via local contacts or active local conversations.
   */
  fun observeKnownPeerOverviews(
    currentUid: String,
    peerUids: List<String>,
    fallbackContacts: Map<String, LocalContact>,
  ): Flow<List<FamilyMemberOverview>> {
    val distinctPeers = peerUids.filter { it.isNotBlank() && it != currentUid }.distinct()
    if (distinctPeers.isEmpty()) return flowOf(emptyList())
    val db = sparkProvider.firestore
      ?: return flowOf(
        distinctPeers.mapNotNull { pid ->
          fallbackContacts[pid]?.let { contact ->
            FamilyMemberOverview(
              profile =
                UserProfileDoc(
                  uid = contact.uid,
                  firstName = contact.firstName,
                  lastName = contact.lastName,
                  username = contact.username,
                  photoUrl = contact.photoUrl,
                  status = UserProfileDoc.STATUS_APPROVED,
                )
            )
          }
        }
      )

    val peerFlows =
      distinctPeers.map { peerUid ->
        observeSinglePeerProfile(db, currentUid, peerUid, fallbackContacts[peerUid]).flatMapLatest { profile ->
          if (profile == null || profile.status == UserProfileDoc.STATUS_DELETED) {
            flowOf(null)
          } else {
            combine(
              observePeerPresenceOnline(db, currentUid, profile),
              observePeerLastSeen(db, currentUid, profile),
            ) { onlineState, lastSeenMs ->
              val (rawOnline, onlineUpdatedAtMs) = onlineState
              val isStale =
                rawOnline == true &&
                  onlineUpdatedAtMs != null &&
                  (System.currentTimeMillis() - onlineUpdatedAtMs) > PRESENCE_ONLINE_STALE_MS
              val effectiveOnline =
                if (rawOnline == true && !isStale) true else if (rawOnline != null) false else null
              val effectiveLastSeen =
                when {
                  profile.hideLastSeen -> null
                  lastSeenMs != null -> lastSeenMs
                  isStale -> onlineUpdatedAtMs
                  else -> null
                }
              FamilyMemberOverview(
                profile = profile,
                isOnline = effectiveOnline,
                lastSeenAtMs = effectiveLastSeen,
              )
            }
          }
        }
      }
    return combine(peerFlows) { array -> array.filterNotNull() }
  }

  private fun observeSinglePeerProfile(
    db: FirebaseFirestore,
    currentUid: String,
    peerUid: String,
    fallback: LocalContact?,
  ): Flow<UserProfileDoc?> =
    callbackFlow {
      val fallbackProfile =
        fallback?.let {
          UserProfileDoc(
            uid = it.uid,
            firstName = it.firstName,
            lastName = it.lastName,
            username = it.username,
            photoUrl = it.photoUrl,
            status = UserProfileDoc.STATUS_APPROVED,
          )
        }
      val listener =
        db.collection("users").document(peerUid).addSnapshotListener { snap, error ->
          if (error != null) {
            handleFirestoreError(error, OperationType.GET, "users/$peerUid", currentUid)
            trySend(fallbackProfile)
            return@addSnapshotListener
          }
          val profile = snap?.toObject(UserProfileDoc::class.java) ?: fallbackProfile
          trySend(profile)
        }
      awaitClose { listener.remove() }
    }

  fun observeMemberOverviews(
    currentUid: String,
    approvedMembers: List<UserProfileDoc>,
  ): Flow<List<FamilyMemberOverview>> {
    val db = sparkProvider.firestore
    if (db == null || approvedMembers.isEmpty()) {
      return flowOf(approvedMembers.map { FamilyMemberOverview(profile = it) })
    }
    val memberFlows =
      approvedMembers.map { member ->
        combine(
          observePeerPresenceOnline(db, currentUid, member),
          observePeerLastSeen(db, currentUid, member),
        ) { onlineState, lastSeenMs ->
          val (rawOnline, onlineUpdatedAtMs) = onlineState
          val isStale =
            rawOnline == true &&
              onlineUpdatedAtMs != null &&
              (System.currentTimeMillis() - onlineUpdatedAtMs) > PRESENCE_ONLINE_STALE_MS
          val effectiveOnline = if (rawOnline == true && !isStale) true else if (rawOnline != null) false else null
          val effectiveLastSeen =
            when {
              member.hideLastSeen -> null
              lastSeenMs != null -> lastSeenMs
              isStale -> onlineUpdatedAtMs
              else -> null
            }
          FamilyMemberOverview(
            profile = member,
            isOnline = effectiveOnline,
            lastSeenAtMs = effectiveLastSeen,
          )
        }
      }
    return combine(memberFlows) { array -> array.toList() }
  }

  private fun observePeerPresenceOnline(
    db: FirebaseFirestore,
    currentUid: String,
    member: UserProfileDoc,
  ): Flow<Pair<Boolean?, Long?>> {
    if (member.hideOnlineStatus) return flowOf(null to null)
    return callbackFlow {
      val listener =
        db.collection("presenceOnline")
          .document(member.uid)
          .addSnapshotListener { snap, error ->
            if (error != null) {
              handleFirestoreError(error, OperationType.GET, "presenceOnline/${member.uid}", currentUid)
              trySend(null to null)
              return@addSnapshotListener
            }
            if (snap == null || !snap.exists()) {
              trySend(false to null)
              return@addSnapshotListener
            }
            val isOnline = snap.getBoolean("isOnline") ?: false
            val updatedAtMs =
              snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()
                ?.time
            trySend(isOnline to updatedAtMs)
          }
      awaitClose { listener.remove() }
    }
  }

  private fun observePeerLastSeen(
    db: FirebaseFirestore,
    currentUid: String,
    member: UserProfileDoc,
  ): Flow<Long?> {
    if (member.hideLastSeen) return flowOf(null)
    return callbackFlow {
      val listener =
        db.collection("presenceLastSeen")
          .document(member.uid)
          .addSnapshotListener { snap, error ->
            if (error != null) {
              handleFirestoreError(error, OperationType.GET, "presenceLastSeen/${member.uid}", currentUid)
              trySend(null)
              return@addSnapshotListener
            }
            if (snap == null || !snap.exists()) {
              trySend(null)
              return@addSnapshotListener
            }
            val lastSeenMs =
              snap.getTimestamp("lastSeenAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.toDate()
                ?.time
            trySend(lastSeenMs)
          }
      awaitClose { listener.remove() }
    }
  }

  suspend fun fetchMemberOverview(member: UserProfileDoc): FamilyMemberOverview {
    val db = sparkProvider.firestore ?: return FamilyMemberOverview(member)
    val isOnline =
      if (!member.hideOnlineStatus) {
        runCatching {
          val snap = db.collection("presenceOnline").document(member.uid).get().await()
          if (snap.exists()) snap.getBoolean("isOnline") ?: false else false
        }.getOrNull()
      } else null

    val lastSeenMs =
      if (!member.hideLastSeen) {
        runCatching {
          db.collection("presenceLastSeen")
            .document(member.uid)
            .get()
            .await()
            .getTimestamp("lastSeenAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?.toDate()
            ?.time
        }.getOrNull()
      } else null

    return FamilyMemberOverview(profile = member, isOnline = isOnline, lastSeenAtMs = lastSeenMs)
  }

  suspend fun cacheApprovedMembersLocally(uid: String, members: List<FamilyMemberOverview>) {
    val db = runCatching { databaseProvider.getDatabaseForUser(uid) }.getOrNull() ?: return
    val entities =
      members.map { overview ->
        MemberEntity(
          uid = overview.profile.uid,
          firstName = overview.profile.firstName,
          lastName = overview.profile.lastName,
          photoUrl = overview.profile.photoUrl,
          status = overview.profile.status,
          hideOnlineStatus = overview.profile.hideOnlineStatus,
          hideLastSeen = overview.profile.hideLastSeen,
          isOnline = overview.isOnline == true,
          lastSeenAtMs = overview.lastSeenAtMs,
          updatedAtMs = System.currentTimeMillis(),
        )
      }
    db.memberDao().upsertMembers(entities)
  }

  suspend fun ensureLocalVaultOpenForUser(uid: String): Boolean =
    runCatching { databaseProvider.getDatabaseForUser(uid).isOpen }.getOrDefault(false)

  fun closeLocalVaultSession() {
    databaseProvider.closeSession()
  }

  /**
   * Best-effort silent refresh of the signed-in user's Google photo URL (Spark-only, no backend).
   * Calls FirebaseAuth.currentUser?.reload(), checks `/users/{uid}`, and updates ONLY the current
   * user's `photoUrl` + `updatedAt` when it differs. Never blocks UI or surfaces errors.
   */
  suspend fun refreshCurrentUserPhotoUrlSilently() {
    val auth = sparkProvider.auth ?: return
    val db = sparkProvider.firestore ?: return
    val user = auth.currentUser ?: return
    runCatching {
      withContext(Dispatchers.IO) {
        user.reload().await()
        val reloadedUser = auth.currentUser ?: return@withContext
        val uid = reloadedUser.uid
        val reloadedPhoto =
          reloadedUser.photoUrl?.toString()?.trim()?.takeIf { it.isNotBlank() }?.take(500)
        val userRef = db.collection("users").document(uid)
        val snap = userRef.get().await()
        val profile = snap.toObject(UserProfileDoc::class.java) ?: return@withContext
        if (profile.status == UserProfileDoc.STATUS_DELETED) return@withContext
        if (profile.deletedAt != null) return@withContext
        val storedPhoto = profile.photoUrl?.trim()?.takeIf { it.isNotBlank() }
        if (reloadedPhoto != storedPhoto) {
          userRef
            .update(
              mapOf(
                "photoUrl" to reloadedPhoto,
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        }
      }
    }
  }

  /**
   * Best-effort silent backfill of normalized searchable fields and SHA-256 emailHash on the
   * signed-in user's `/users/{uid}` document for legacy accounts created prior to expanded search.
   */
  suspend fun backfillSearchFieldsIfNeeded() {
    val auth = sparkProvider.auth ?: return
    val db = sparkProvider.firestore ?: return
    val user = auth.currentUser ?: return
    runCatching {
      withContext(Dispatchers.IO) {
        val uid = user.uid
        val userRef = db.collection("users").document(uid)
        val snap = userRef.get().await()
        if (!snap.exists()) return@withContext
        val profile = snap.toObject(UserProfileDoc::class.java) ?: return@withContext
        if (profile.status == UserProfileDoc.STATUS_DELETED || profile.deletedAt != null) {
          return@withContext
        }
        val effectiveEmail =
          user.email?.trim()?.takeIf { it.isNotBlank() }
            ?: runCatching {
              userRef.collection("private").document("info").get().await().getString("email").orEmpty()
            }.getOrDefault("")
        val expected =
          UserSearchNormalization.buildSearchFields(
            firstName = profile.firstName,
            lastName = profile.lastName,
            email = effectiveEmail,
          )
        if (
          profile.searchFirstName != expected.searchFirstName ||
            profile.searchLastName != expected.searchLastName ||
            profile.searchFullName != expected.searchFullName ||
            profile.emailHash != expected.emailHash
        ) {
          userRef
            .update(
              mapOf(
                "searchFirstName" to expected.searchFirstName,
                "searchLastName" to expected.searchLastName,
                "searchFullName" to expected.searchFullName,
                "emailHash" to expected.emailHash,
                "updatedAt" to FieldValue.serverTimestamp(),
              )
            )
            .await()
        }
      }
    }
  }

  private suspend fun ensureIdentityAndDeviceBinding(
    user: FirebaseUser,
    firstName: String?,
    lastName: String?,
    username: String?,
    phone: String,
  ): AmKaResult<Unit> {
    val db = sparkProvider.firestore ?: return AmKaResult.Error("Firestore unconfigured.")
    val uid = user.uid

    return try {
      val localDeviceId = getOrCreateLocalDeviceId(uid)
      val secRef = db.collection("securityState").document(uid)
      val userRef = db.collection("users").document(uid)
      val secSnap = secRef.get().await()
      val userSnap = userRef.get().await()

      if (secSnap.exists()) {
        val sec = secSnap.toObject(SecurityStateDoc::class.java)
        if (sec?.accountDeleted == true) {
          return AmKaResult.Error("This account was permanently deleted and cannot be reactivated.")
        }
        val localIdentity =
          runCatching { databaseProvider.getDatabaseForUser(uid).signalKeyDao().getIdentity(uid) }.getOrNull()
        val needsDeviceRotation =
          sec != null && (sec.activeDeviceId != localDeviceId || localIdentity == null)
        if (sec != null && needsDeviceRotation && userSnap.exists()) {
          performDeviceReplacementRotation(db, uid, sec, localDeviceId)
        } else if (sec != null) {
          ensurePrivateInfoCreatedIfMissing(db, user, phone)
        }
        backfillSearchFieldsIfNeeded()
        return AmKaResult.Success(Unit)
      }

      if (userSnap.exists()) {
        backfillSearchFieldsIfNeeded()
        return AmKaResult.Success(Unit)
      }

      val normalizedUsername = username?.let { UsernamePolicy.normalize(it) }
      if (normalizedUsername == null || !UsernamePolicy.isValid(normalizedUsername)) {
        // New Google sign-in users must complete their profile and choose a username first.
        return AmKaResult.Success(Unit)
      }

      val resolvedFirst = (firstName?.takeIf { it.isNotBlank() } ?: "Family").take(40)
      val resolvedLast = (lastName?.takeIf { it.isNotBlank() } ?: "Member").take(40)
      val bundle = signalIdentityManager.generateIdentityAndPreKeys(keyVersion = 1)
      saveLocalSignalMaterial(uid, localDeviceId, bundle)

      // Batch 1: Atomic registration of users/{uid}, usernames/{username}, securityState/{uid}, deviceBinding, keyBundles/{uid}.
      val searchFields =
        UserSearchNormalization.buildSearchFields(
          firstName = resolvedFirst,
          lastName = resolvedLast,
          email = user.email.orEmpty(),
        )
      val batch1 = db.batch()
      val userPayload =
        mutableMapOf<String, Any?>(
          "uid" to uid,
          "firstName" to resolvedFirst,
          "lastName" to resolvedLast,
          "username" to normalizedUsername,
          "searchFirstName" to searchFields.searchFirstName,
          "searchLastName" to searchFields.searchLastName,
          "searchFullName" to searchFields.searchFullName,
          "emailHash" to searchFields.emailHash,
          "status" to UserProfileDoc.STATUS_PENDING,
          "hideOnlineStatus" to false,
          "hideLastSeen" to false,
          "registeredAt" to FieldValue.serverTimestamp(),
          "lastActivityAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      user.photoUrl?.toString()?.take(500)?.takeIf { it.isNotBlank() }?.let {
        userPayload["photoUrl"] = it
      }
      batch1.set(userRef, userPayload)
      batch1.set(
        db.collection("usernames").document(normalizedUsername),
        mapOf("uid" to uid),
      )
      batch1.set(
        secRef,
        mapOf(
          "uid" to uid,
          "bindingSeq" to 1L,
          "keyVersion" to 1L,
          "activeDeviceId" to localDeviceId,
          "accountDeleted" to false,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch1.set(
        userRef.collection("private").document("deviceBinding"),
        mapOf(
          "activeDeviceId" to localDeviceId,
          "deviceLabel" to buildDeviceLabel(),
          "bindingSeq" to 1L,
          "boundAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch1.set(
        db.collection("keyBundles").document(uid),
        mapOf(
          "uid" to uid,
          "deviceId" to localDeviceId,
          "registrationId" to bundle.registrationId,
          "identityKeyPubB64" to bundle.identityKeyPubB64,
          "signedPreKeyId" to bundle.signedPreKeyId,
          "signedPreKeyPubB64" to bundle.signedPreKeyPubB64,
          "signedPreKeySigB64" to bundle.signedPreKeySigB64,
          "kyberPreKeyId" to bundle.kyberPreKeyId,
          "kyberPreKeyPubB64" to bundle.kyberPreKeyPubB64,
          "kyberPreKeySigB64" to bundle.kyberPreKeySigB64,
          "keyVersion" to 1,
          "updatedAt" to FieldValue.serverTimestamp(),
        ),
      )
      batch1.commit().await()

      commitPrivateInfoAndPreKeys(db, user, phone, bundle)
      notifyLocalIdentityChanged()
      AmKaResult.Success(Unit)
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED && username != null) {
        AmKaResult.Error("That username is already taken or unavailable. Please choose another.", e)
      } else {
        AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "users/$uid", uid), e)
      }
    }
  }

  private suspend fun ensurePrivateInfoCreatedIfMissing(
    db: FirebaseFirestore,
    user: FirebaseUser,
    phone: String,
  ) {
    val infoRef = db.collection("users").document(user.uid).collection("private").document("info")
    val snap = runCatching { infoRef.get().await() }.getOrNull()
    if (snap != null && !snap.exists()) {
      infoRef.set(
        mapOf(
          "email" to user.email.orEmpty().take(160),
          "phoneNumber" to phone.take(32),
          "phoneVerified" to false,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      ).await()
    }
  }

  private suspend fun commitPrivateInfoAndPreKeys(
    db: FirebaseFirestore,
    user: FirebaseUser,
    phone: String,
    bundle: GeneratedIdentityBundle,
  ) {
    val uid = user.uid
    val batch2 = db.batch()
    batch2.set(
      db.collection("users").document(uid).collection("private").document("info"),
      mapOf(
        "email" to user.email.orEmpty().take(160),
        "phoneNumber" to phone.take(32),
        "phoneVerified" to false,
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    )
    val otksCol = db.collection("keyBundles").document(uid).collection("oneTimePreKeys")
    bundle.oneTimePreKeys.forEach { otk ->
      batch2.set(
        otksCol.document(otk.keyId.toString()),
        mapOf(
          "keyId" to otk.keyId,
          "keyVersion" to otk.keyVersion,
          "publicKeyB64" to otk.publicKeyB64,
          "status" to "available",
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
    }
    batch2.commit().await()
  }

  private suspend fun performDeviceReplacementRotation(
    db: FirebaseFirestore,
    uid: String,
    sec: SecurityStateDoc,
    newDeviceId: String,
  ) {
    // Generate a fresh distinct deviceId if local signal identity was wiped (e.g., reinstall) so rules accept activeDeviceId != existing().activeDeviceId.
    val effectiveNewDeviceId =
      if (newDeviceId == sec.activeDeviceId) {
        signalIdentityManager.generateDeviceId()
      } else newDeviceId

    val nextSeq = sec.bindingSeq + 1L
    val nextKeyVersion = (sec.keyVersion + 1L).toInt()
    val deviceLabel = buildDeviceLabel()
    val alertId = "alert_$nextSeq"
    val bundle = signalIdentityManager.generateIdentityAndPreKeys(keyVersion = nextKeyVersion)

    // Commit Firestore rotation FIRST so a PERMISSION_DENIED (e.g., stale auth_time > 300s) never leaves
    // local SQLCipher out-of-sync with remote /securityState and /keyBundles.
    val batch1 = db.batch()
    batch1.update(
      db.collection("securityState").document(uid),
      mapOf(
        "uid" to uid,
        "bindingSeq" to nextSeq,
        "keyVersion" to nextKeyVersion.toLong(),
        "activeDeviceId" to effectiveNewDeviceId,
        "previousDeviceId" to sec.activeDeviceId,
        "accountDeleted" to false,
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    )
    batch1.update(
      db.collection("users").document(uid).collection("private").document("deviceBinding"),
      mapOf(
        "activeDeviceId" to effectiveNewDeviceId,
        "deviceLabel" to deviceLabel,
        "bindingSeq" to nextSeq,
        "previousDeviceId" to sec.activeDeviceId,
        "boundAt" to FieldValue.serverTimestamp(),
      ),
    )
    batch1.set(
      db.collection("users").document(uid).collection("securityAlerts").document(alertId),
      mapOf(
        "type" to "new_device_login",
        "bindingSeq" to nextSeq,
        "newDeviceId" to effectiveNewDeviceId,
        "newDeviceLabel" to deviceLabel,
        "acknowledged" to false,
        "createdAt" to FieldValue.serverTimestamp(),
      ),
    )
    batch1.update(
      db.collection("keyBundles").document(uid),
      mapOf(
        "uid" to uid,
        "deviceId" to effectiveNewDeviceId,
        "registrationId" to bundle.registrationId,
        "identityKeyPubB64" to bundle.identityKeyPubB64,
        "signedPreKeyId" to bundle.signedPreKeyId,
        "signedPreKeyPubB64" to bundle.signedPreKeyPubB64,
        "signedPreKeySigB64" to bundle.signedPreKeySigB64,
        "kyberPreKeyId" to bundle.kyberPreKeyId,
        "kyberPreKeyPubB64" to bundle.kyberPreKeyPubB64,
        "kyberPreKeySigB64" to bundle.kyberPreKeySigB64,
        "keyVersion" to nextKeyVersion,
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    )
    batch1.commit().await()

    if (!runCatching { databaseProvider.getDatabaseForUser(uid).isOpen }.getOrDefault(false)) {
      databaseProvider.closeAndWipe(uid)
    }
    if (effectiveNewDeviceId != newDeviceId) {
      prefsRepo.saveDeviceId(uid, effectiveNewDeviceId)
    }
    saveLocalSignalMaterial(uid, effectiveNewDeviceId, bundle)

    val batch2 = db.batch()
    val otksCol = db.collection("keyBundles").document(uid).collection("oneTimePreKeys")
    bundle.oneTimePreKeys.forEach { otk ->
      batch2.set(
        otksCol.document(otk.keyId.toString()),
        mapOf(
          "keyId" to otk.keyId,
          "keyVersion" to otk.keyVersion,
          "publicKeyB64" to otk.publicKeyB64,
          "status" to "available",
          "createdAt" to FieldValue.serverTimestamp(),
        ),
      )
    }
    batch2.commit().await()

    val dbLocal = databaseProvider.getDatabaseForUser(uid)
    dbLocal.securityEventDao().upsertAll(
      listOf(
        SecurityEventEntity(
          alertId = alertId,
          type = "new_device_login",
          bindingSeq = nextSeq.toInt(),
          newDeviceId = effectiveNewDeviceId,
          newDeviceLabel = deviceLabel,
          acknowledged = false,
          createdAtMs = System.currentTimeMillis(),
        )
      )
    )
    notifyLocalIdentityChanged()
  }

  private suspend fun saveLocalSignalMaterial(
    uid: String,
    deviceId: String,
    bundle: GeneratedIdentityBundle,
  ) {
    val localDb = databaseProvider.getDatabaseForUser(uid)
    val dao = localDb.signalKeyDao()
    dao.upsertIdentity(
      SignalIdentityEntity(
        uid = uid,
        deviceId = deviceId,
        keyVersion = bundle.keyVersion,
        registrationId = bundle.registrationId,
        identityKeyPairB64 = bundle.identityKeyPairB64,
        identityKeyPubB64 = bundle.identityKeyPubB64,
        signedPreKeyId = bundle.signedPreKeyId,
        signedPreKeyRecordB64 = bundle.signedPreKeyRecordB64,
        kyberPreKeyId = bundle.kyberPreKeyId,
        kyberPreKeyRecordB64 = bundle.kyberPreKeyRecordB64,
        createdAtMs = System.currentTimeMillis(),
      )
    )
    dao.upsertPreKeys(
      bundle.oneTimePreKeys.map { otk ->
        SignalPreKeyEntity(
          uid = uid,
          keyVersion = otk.keyVersion,
          keyId = otk.keyId,
          recordB64 = otk.serializedRecordB64,
          isUploaded = true,
        )
      }
    )
    dao.deleteStalePreKeys(uid = uid, minKeyVersion = bundle.keyVersion)
    dao.deleteStaleUsedKyberBaseKeys(uid = uid, minKyberPreKeyId = bundle.kyberPreKeyId)
  }

  private suspend fun getOrCreateLocalDeviceId(uid: String): String {
    val existing = prefsRepo.getDeviceId(uid)
    if (!existing.isNullOrBlank()) return existing
    val created = signalIdentityManager.generateDeviceId()
    prefsRepo.saveDeviceId(uid, created)
    return created
  }

  private fun observeUserDoc(db: FirebaseFirestore, uid: String): Flow<AmKaResult<UserProfileDoc?>> =
    callbackFlow {
      val listener =
        db.collection("users").document(uid).addSnapshotListener { snap, error ->
          if (error != null) {
            trySend(AmKaResult.Error(handleFirestoreError(error, OperationType.GET, "users/$uid", uid), error))
            return@addSnapshotListener
          }
          trySend(AmKaResult.Success(snap?.toObject(UserProfileDoc::class.java)))
        }
      awaitClose { listener.remove() }
    }

  private fun observeSecurityState(db: FirebaseFirestore, uid: String): Flow<AmKaResult<SecurityStateDoc?>> =
    callbackFlow {
      val listener =
        db.collection("securityState").document(uid).addSnapshotListener { snap, error ->
          if (error != null) {
            trySend(AmKaResult.Error(handleFirestoreError(error, OperationType.GET, "securityState/$uid", uid), error))
            return@addSnapshotListener
          }
          trySend(AmKaResult.Success(snap?.toObject(SecurityStateDoc::class.java)))
        }
      awaitClose { listener.remove() }
    }

  private fun observeAdminStatus(db: FirebaseFirestore, uid: String): Flow<Boolean> =
    callbackFlow {
      val listener =
        db.collection("admins").document(uid).addSnapshotListener { snap, _ ->
          trySend(snap?.exists() == true)
        }
      awaitClose { listener.remove() }
    }

  private fun observeUnackedAlerts(db: FirebaseFirestore, uid: String): Flow<List<SecurityAlertDoc>> =
    callbackFlow {
      val listener =
        db.collection("users")
          .document(uid)
          .collection("securityAlerts")
          .whereEqualTo("acknowledged", false)
          .addSnapshotListener { snap, _ ->
            val items =
              snap?.documents?.mapNotNull { doc ->
                doc.toObject(SecurityAlertDoc::class.java)?.copy(id = doc.id)
              }.orEmpty()
            trySend(items)
          }
      awaitClose { listener.remove() }
    }

  private fun splitDisplayName(displayName: String?): Pair<String, String> {
    val parts = displayName?.trim()?.split(Regex("\\s+"))?.filter { it.isNotBlank() }.orEmpty()
    return when (parts.size) {
      0 -> "Family" to "Member"
      1 -> parts[0] to "Member"
      else -> parts.first() to parts.drop(1).joinToString(" ")
    }
  }

  private fun buildDeviceLabel(): String {
    val manufacturer = Build.MANUFACTURER?.trim().orEmpty()
    val model = Build.MODEL?.trim().orEmpty()
    val label = "$manufacturer $model".trim().ifBlank { "Android Device" }
    return label.take(128)
  }

  companion object {
    const val PRESENCE_ONLINE_STALE_MS = 3L * 60L * 1000L
  }
}
