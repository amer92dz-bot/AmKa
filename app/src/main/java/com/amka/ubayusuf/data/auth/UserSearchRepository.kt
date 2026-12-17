package com.amka.ubayusuf.data.auth

import com.amka.ubayusuf.core.firebase.OperationType
import com.amka.ubayusuf.core.firebase.handleFirestoreError
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import java.security.MessageDigest
import java.util.Locale
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await

/**
 * Shared normalization and hashing rules used identically when writing `/users/{uid}`
 * searchable fields and when querying them on Spark-only Firestore.
 */
object UserSearchNormalization {
  const val MAX_FIRST_NAME_SEARCH_LEN = 60
  const val MAX_LAST_NAME_SEARCH_LEN = 60
  const val MAX_FULL_NAME_SEARCH_LEN = 120
  const val MIN_PREFIX_QUERY_LEN = 2
  const val MAX_SEARCH_RESULTS = 20
  const val PER_QUERY_LIMIT = 10L
  const val UNICODE_MAX = "\uf8ff"

  private val USERNAME_QUERY_REGEX = Regex("^[a-z0-9_]{3,20}$")
  private val EMAIL_QUERY_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
  private val WHITESPACE_REGEX = Regex("\\s+")

  /**
   * Normalizes text identically for writes and queries:
   * - strips Arabic diacritics (U+064B..U+065F, U+0670) and tatweel (U+0640)
   * - normalizes Arabic letters: أ/إ/آ/ٱ -> ا, ى -> ي, ة -> ه, ؤ -> و, ئ -> ي
   * - lowercases with Locale.ROOT
   * - collapses internal whitespace to a single space and trims
   */
  fun normalizeSearchText(raw: String): String {
    if (raw.isEmpty()) return ""
    val sb = StringBuilder(raw.length)
    for (ch in raw) {
      val code = ch.code
      if (code in 0x064B..0x065F || code == 0x0670 || code == 0x0640) {
        continue
      }
      val mapped =
        when (ch) {
          '\u0623', '\u0625', '\u0622', '\u0671' -> '\u0627' // أ إ آ ٱ -> ا
          '\u0649' -> '\u064A' // ى -> ي
          '\u0629' -> '\u0647' // ة -> ه
          '\u0624' -> '\u0648' // ؤ -> و
          '\u0626' -> '\u064A' // ئ -> ي
          else -> ch
        }
      sb.append(mapped)
    }
    return sb
      .toString()
      .lowercase(Locale.ROOT)
      .replace(WHITESPACE_REGEX, " ")
      .trim()
  }

  fun normalizeEmailForHash(rawEmail: String): String =
    rawEmail.trim().lowercase(Locale.ROOT)

  fun computeEmailHash(rawEmail: String): String {
    val normalized = normalizeEmailForHash(rawEmail)
    val digest = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(Locale.ROOT, it) }
  }

  fun looksLikeEmail(rawOrNormalizedQuery: String): Boolean {
    val trimmed = rawOrNormalizedQuery.trim()
    return trimmed.contains('@') && EMAIL_QUERY_REGEX.matches(trimmed)
  }

  fun stripLeadingAt(normalized: String): String =
    normalized.removePrefix("@").trim()

  fun buildSearchFields(
    firstName: String,
    lastName: String,
    email: String,
  ): SearchFieldsPayload =
    SearchFieldsPayload(
      searchFirstName = normalizeSearchText(firstName).take(MAX_FIRST_NAME_SEARCH_LEN),
      searchLastName = normalizeSearchText(lastName).take(MAX_LAST_NAME_SEARCH_LEN),
      searchFullName = normalizeSearchText("$firstName $lastName").take(MAX_FULL_NAME_SEARCH_LEN),
      emailHash = computeEmailHash(email),
    )

  fun classifyQuery(rawQuery: String): SearchQueryClassification {
    val trimmedRaw = rawQuery.trim()
    if (trimmedRaw.isEmpty()) return SearchQueryClassification.TooShort

    val normalizedRaw = normalizeSearchText(trimmedRaw)
    val normalizedStripped = stripLeadingAt(normalizedRaw)
    if (normalizedStripped.isEmpty()) return SearchQueryClassification.TooShort

    if (!normalizedStripped.contains(' ') && USERNAME_QUERY_REGEX.matches(normalizedStripped)) {
      return SearchQueryClassification.UsernameWithNameFallback(username = normalizedStripped)
    }

    val emailCandidate = normalizeEmailForHash(trimmedRaw)
    if (!emailCandidate.startsWith('@') && emailCandidate.contains('@')) {
      return if (looksLikeEmail(emailCandidate)) {
        SearchQueryClassification.ExactEmail(
          normalizedEmail = emailCandidate,
          emailHash = computeEmailHash(emailCandidate),
        )
      } else {
        SearchQueryClassification.IncompleteEmail
      }
    }

    if (normalizedStripped.length < MIN_PREFIX_QUERY_LEN) {
      return SearchQueryClassification.TooShort
    }

    return SearchQueryClassification.NamePrefix(prefix = normalizedStripped)
  }
}

data class SearchFieldsPayload(
  val searchFirstName: String,
  val searchLastName: String,
  val searchFullName: String,
  val emailHash: String,
)

sealed interface SearchQueryClassification {
  data object TooShort : SearchQueryClassification
  data object IncompleteEmail : SearchQueryClassification
  data class UsernameWithNameFallback(val username: String) : SearchQueryClassification
  data class ExactEmail(val normalizedEmail: String, val emailHash: String) : SearchQueryClassification
  data class NamePrefix(val prefix: String) : SearchQueryClassification
}

data class UserSearchCandidate(
  val uid: String,
  val firstName: String,
  val lastName: String,
  val username: String?,
  val photoUrl: String? = null,
  val status: String = UserProfileDoc.STATUS_APPROVED,
) {
  val fullName: String
    get() = "$firstName $lastName".trim()

  fun toUserProfileDoc(): UserProfileDoc =
    UserProfileDoc(
      uid = uid,
      firstName = firstName,
      lastName = lastName,
      username = username,
      photoUrl = photoUrl,
      status = status,
    )
}

sealed interface UserSearchOutcome {
  data class Results(val candidates: List<UserSearchCandidate>) : UserSearchOutcome
  data object OwnUsernameRequired : UserSearchOutcome
  data object SelfNotAllowed : UserSearchOutcome
  data object Unapproved : UserSearchOutcome
  data object BlockedOrUnauthorized : UserSearchOutcome
  data object QueryTooShort : UserSearchOutcome
  data class Error(val message: String, val cause: Throwable? = null) : UserSearchOutcome
}

object UserSearchLogic {
  fun toCandidate(profile: UserProfileDoc): UserSearchCandidate =
    UserSearchCandidate(
      uid = profile.uid,
      firstName = profile.firstName,
      lastName = profile.lastName,
      username = profile.username,
      photoUrl = profile.photoUrl,
      status = profile.status,
    )

  fun mergeAndFilterCandidates(
    batches: List<List<UserProfileDoc>>,
    selfUid: String,
    blockedUids: Set<String>,
    limit: Int = UserSearchNormalization.MAX_SEARCH_RESULTS,
  ): List<UserSearchCandidate> {
    if (limit <= 0) return emptyList()
    val seen = LinkedHashMap<String, UserSearchCandidate>()
    for (batch in batches) {
      for (profile in batch) {
        val uid = profile.uid.trim()
        if (uid.isEmpty() || uid == selfUid) continue
        if (uid in blockedUids) continue
        if (profile.status != UserProfileDoc.STATUS_APPROVED) continue
        if (!seen.containsKey(uid)) {
          seen[uid] = toCandidate(profile)
          if (seen.size >= limit) {
            return seen.values.toList()
          }
        }
      }
    }
    return seen.values.toList()
  }
}

interface UserSearchPort {
  suspend fun searchUsers(query: String): List<UserSearchCandidate>

  suspend fun searchUsersOutcome(
    selfUid: String,
    selfUsername: String?,
    query: String,
  ): UserSearchOutcome
}

class FirestoreUserSearchPort(
  private val firestoreProvider: () -> FirebaseFirestore?,
  private val currentUidProvider: () -> String?,
  private val currentUsernameProvider: () -> String? = { null },
  private val usernameDirectoryPort: UsernameDirectoryPort,
) : UserSearchPort {

  override suspend fun searchUsers(query: String): List<UserSearchCandidate> {
    val selfUid = currentUidProvider()?.trim().orEmpty()
    if (selfUid.isEmpty()) return emptyList()
    val outcome =
      searchUsersOutcome(
        selfUid = selfUid,
        selfUsername = currentUsernameProvider(),
        query = query,
      )
    return (outcome as? UserSearchOutcome.Results)?.candidates.orEmpty()
  }

  override suspend fun searchUsersOutcome(
    selfUid: String,
    selfUsername: String?,
    query: String,
  ): UserSearchOutcome {
    if (!UsernamePolicy.isValid(selfUsername?.let { UsernamePolicy.normalize(it) })) {
      return UserSearchOutcome.OwnUsernameRequired
    }
    val db =
      firestoreProvider()
        ?: return UserSearchOutcome.Error("Firestore backend is not configured.")

    return when (val classification = UserSearchNormalization.classifyQuery(query)) {
      SearchQueryClassification.TooShort -> UserSearchOutcome.QueryTooShort
      SearchQueryClassification.IncompleteEmail -> UserSearchOutcome.Results(emptyList())
      is SearchQueryClassification.ExactEmail -> searchByEmailHash(db, selfUid, classification.emailHash)
      is SearchQueryClassification.UsernameWithNameFallback -> {
        when (
          val exactOutcome =
            usernameDirectoryPort.lookupApprovedContactByUsername(
              selfUid = selfUid,
              selfUsername = selfUsername,
              rawTargetUsername = classification.username,
            )
        ) {
          is ContactLookupOutcome.Found ->
            UserSearchOutcome.Results(listOf(UserSearchLogic.toCandidate(exactOutcome.profile)))
          ContactLookupOutcome.SelfNotAllowed -> UserSearchOutcome.SelfNotAllowed
          ContactLookupOutcome.BlockedOrUnauthorized -> UserSearchOutcome.BlockedOrUnauthorized
          ContactLookupOutcome.OwnUsernameRequired -> UserSearchOutcome.OwnUsernameRequired
          ContactLookupOutcome.Unapproved -> {
            val nameFallback =
              searchByNamePrefix(
                db = db,
                selfUid = selfUid,
                prefix = classification.username,
              )
            if (nameFallback is UserSearchOutcome.Results && nameFallback.candidates.isEmpty()) {
              UserSearchOutcome.Unapproved
            } else {
              nameFallback
            }
          }
          ContactLookupOutcome.NotFound,
          ContactLookupOutcome.InvalidFormat ->
            if (classification.username.length >= UserSearchNormalization.MIN_PREFIX_QUERY_LEN) {
              searchByNamePrefix(
                db = db,
                selfUid = selfUid,
                prefix = classification.username,
              )
            } else {
              UserSearchOutcome.Results(emptyList())
            }
          is ContactLookupOutcome.Error ->
            UserSearchOutcome.Error(exactOutcome.message)
        }
      }
      is SearchQueryClassification.NamePrefix ->
        searchByNamePrefix(
          db = db,
          selfUid = selfUid,
          prefix = classification.prefix,
        )
    }
  }

  private suspend fun searchByEmailHash(
    db: FirebaseFirestore,
    selfUid: String,
    emailHash: String,
  ): UserSearchOutcome =
    try {
      val blockedUids = fetchBlockedUids(db, selfUid)
      val snap =
        db.collection("users")
          .whereEqualTo("emailHash", emailHash)
          .limit(1)
          .get()
          .await()
      val docs = snap.documents.mapNotNull { it.toObject(UserProfileDoc::class.java) }
      if (docs.any { it.uid == selfUid }) {
        return UserSearchOutcome.SelfNotAllowed
      }
      val merged =
        UserSearchLogic.mergeAndFilterCandidates(
          batches = listOf(docs),
          selfUid = selfUid,
          blockedUids = blockedUids,
          limit = 1,
        )
      UserSearchOutcome.Results(merged)
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
        UserSearchOutcome.BlockedOrUnauthorized
      } else {
        UserSearchOutcome.Error(handleFirestoreError(e, OperationType.LIST, "users(emailHash)", selfUid), e)
      }
    }

  private suspend fun searchByNamePrefix(
    db: FirebaseFirestore,
    selfUid: String,
    prefix: String,
  ): UserSearchOutcome {
    if (prefix.length < UserSearchNormalization.MIN_PREFIX_QUERY_LEN) {
      return UserSearchOutcome.QueryTooShort
    }
    val upperBound = prefix + UserSearchNormalization.UNICODE_MAX
    return try {
      coroutineScope {
        val blockedDeferred = async { fetchBlockedUids(db, selfUid) }
        val fullDeferred = async {
          queryPrefixField(db, "searchFullName", prefix, upperBound)
        }
        val lastDeferred = async {
          queryPrefixField(db, "searchLastName", prefix, upperBound)
        }
        val firstDeferred = async {
          queryPrefixField(db, "searchFirstName", prefix, upperBound)
        }
        val blockedUids = blockedDeferred.await()
        val fullMatches = fullDeferred.await()
        val lastMatches = lastDeferred.await()
        val firstMatches = firstDeferred.await()
        val merged =
          UserSearchLogic.mergeAndFilterCandidates(
            batches = listOf(fullMatches, lastMatches, firstMatches),
            selfUid = selfUid,
            blockedUids = blockedUids,
            limit = UserSearchNormalization.MAX_SEARCH_RESULTS,
          )
        UserSearchOutcome.Results(merged)
      }
    } catch (e: Exception) {
      if (e is FirebaseFirestoreException && e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
        UserSearchOutcome.BlockedOrUnauthorized
      } else {
        UserSearchOutcome.Error(handleFirestoreError(e, OperationType.LIST, "users(search)", selfUid), e)
      }
    }
  }

  private suspend fun queryPrefixField(
    db: FirebaseFirestore,
    field: String,
    prefix: String,
    upperBound: String,
  ): List<UserProfileDoc> {
    val snap =
      db.collection("users")
        .whereGreaterThanOrEqualTo(field, prefix)
        .whereLessThanOrEqualTo(field, upperBound)
        .limit(UserSearchNormalization.PER_QUERY_LIMIT)
        .get()
        .await()
    return snap.documents.mapNotNull { it.toObject(UserProfileDoc::class.java) }
  }

  private suspend fun fetchBlockedUids(
    db: FirebaseFirestore,
    selfUid: String,
  ): Set<String> =
    runCatching {
      db.collection("users")
        .document(selfUid)
        .collection("blocked")
        .get()
        .await()
        .documents
        .map { it.id }
        .toSet()
    }.getOrDefault(emptySet())
}
