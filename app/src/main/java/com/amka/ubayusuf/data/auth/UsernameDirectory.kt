package com.amka.ubayusuf.data.auth

import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.OperationType
import com.amka.ubayusuf.core.firebase.handleFirestoreError
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.Locale
import kotlinx.coroutines.tasks.await

object UsernamePolicy {
  private val USERNAME_REGEX = Regex("^[a-z0-9_]{3,20}$")

  fun normalize(raw: String): String =
    raw.trim().removePrefix("@").lowercase(Locale.ROOT)

  fun isValid(username: String?): Boolean =
    username != null && USERNAME_REGEX.matches(username)
}

sealed interface ContactLookupOutcome {
  data class Found(val profile: UserProfileDoc) : ContactLookupOutcome
  data object NotFound : ContactLookupOutcome
  data object Unapproved : ContactLookupOutcome
  data object BlockedOrUnauthorized : ContactLookupOutcome
  data object SelfNotAllowed : ContactLookupOutcome
  data object OwnUsernameRequired : ContactLookupOutcome
  data object InvalidFormat : ContactLookupOutcome
  data class Error(val message: String) : ContactLookupOutcome
}

interface UsernameDirectoryPort {
  suspend fun updateUsername(uid: String, rawNewUsername: String): AmKaResult<String>
  suspend fun lookupApprovedContactByUsername(
    selfUid: String,
    selfUsername: String?,
    rawTargetUsername: String,
  ): ContactLookupOutcome
}

class FirestoreUsernameDirectoryPort(
  private val firestoreProvider: () -> FirebaseFirestore?,
) : UsernameDirectoryPort {

  override suspend fun updateUsername(uid: String, rawNewUsername: String): AmKaResult<String> {
    val db = firestoreProvider() ?: return AmKaResult.Error("Firestore backend is not configured.")
    val normalized = UsernamePolicy.normalize(rawNewUsername)
    if (!UsernamePolicy.isValid(normalized)) {
      return AmKaResult.Error("Username must be 3–20 characters using lowercase letters, numbers, or underscores.")
    }

    return try {
      val outcome =
        db.runTransaction { tx ->
          val userRef = db.collection("users").document(uid)
          val userSnap = tx.get(userRef)
          if (!userSnap.exists()) {
            return@runTransaction AmKaResult.Error("User profile does not exist yet.")
          }
          val existingUsername =
            userSnap.getString("username")?.let { UsernamePolicy.normalize(it) }?.takeIf { it.isNotBlank() }
          if (existingUsername == normalized) {
            return@runTransaction AmKaResult.Success(normalized)
          }

          val newUsernameRef = db.collection("usernames").document(normalized)
          val newSnap = tx.get(newUsernameRef)
          if (newSnap.exists()) {
            val ownerUid = newSnap.getString("uid")
            if (ownerUid != uid) {
              return@runTransaction AmKaResult.Error("That username is already taken. Please choose another.")
            }
          }

          if (existingUsername != null) {
            tx.delete(db.collection("usernames").document(existingUsername))
          }
          tx.set(newUsernameRef, mapOf("uid" to uid))
          tx.update(
            userRef,
            mapOf(
              "username" to normalized,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
          AmKaResult.Success(normalized)
        }.await()
      outcome
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
        AmKaResult.Error("That username is already taken or your account is not authorized to claim it.", e)
      } else {
        AmKaResult.Error(handleFirestoreError(e, OperationType.WRITE, "usernames/$normalized", uid), e)
      }
    }
  }

  override suspend fun lookupApprovedContactByUsername(
    selfUid: String,
    selfUsername: String?,
    rawTargetUsername: String,
  ): ContactLookupOutcome {
    if (!UsernamePolicy.isValid(selfUsername?.let { UsernamePolicy.normalize(it) })) {
      return ContactLookupOutcome.OwnUsernameRequired
    }
    val normalized = UsernamePolicy.normalize(rawTargetUsername)
    if (!UsernamePolicy.isValid(normalized)) {
      return ContactLookupOutcome.InvalidFormat
    }
    if (normalized == UsernamePolicy.normalize(selfUsername.orEmpty())) {
      return ContactLookupOutcome.SelfNotAllowed
    }
    val db = firestoreProvider() ?: return ContactLookupOutcome.Error("Firestore backend is not configured.")

    return try {
      val usernameSnap = db.collection("usernames").document(normalized).get().await()
      if (!usernameSnap.exists()) {
        return ContactLookupOutcome.NotFound
      }
      val targetUid = usernameSnap.getString("uid")?.trim().orEmpty()
      if (targetUid.isBlank()) {
        return ContactLookupOutcome.NotFound
      }
      if (targetUid == selfUid) {
        return ContactLookupOutcome.SelfNotAllowed
      }
      val userSnap = db.collection("users").document(targetUid).get().await()
      val profile = userSnap.toObject(UserProfileDoc::class.java)
        ?: return ContactLookupOutcome.NotFound
      if (profile.status != UserProfileDoc.STATUS_APPROVED) {
        return ContactLookupOutcome.Unapproved
      }
      ContactLookupOutcome.Found(profile.copy(username = profile.username ?: normalized))
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
        ContactLookupOutcome.BlockedOrUnauthorized
      } else {
        ContactLookupOutcome.Error(handleFirestoreError(e, OperationType.GET, "usernames/$normalized", selfUid))
      }
    }
  }
}
