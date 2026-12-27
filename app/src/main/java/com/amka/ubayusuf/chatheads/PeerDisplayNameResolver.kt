package com.amka.ubayusuf.chatheads

import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.data.local.MemberEntity
import com.amka.ubayusuf.data.remote.UserProfileDoc

data class ResolvedPeerDisplay(
  /** Canonical display name, or empty string if only a localized generic label should be shown. */
  val displayName: String,
  val firstName: String?,
  val photoUrl: String?,
)

/**
 * Central canonical display-name and avatar resolver for the floating conversation overlay.
 * Priority:
 *  1. Authoritative stored [UserProfileDoc] firstName + lastName (normalized)
 *  2. Cached [MemberEntity] firstName + lastName (cached copy of stored profile)
 *  3. Accepted [LocalContact] firstName + lastName (normalized)
 *  4. @username from [UserProfileDoc] or [LocalContact]
 *  5. Safe non-UID fallback snapshot (e.g., conversation snapshot / bubble displayName)
 *  6. Empty string (UI displays localized "Family member" / "عضو العائلة")
 *
 * Never prefers a stale/transliterated Google displayName over a stored Arabic firstName/lastName.
 * Never returns raw peerUid, device IDs, message IDs, or random UID-like tokens.
 */
object PeerDisplayNameResolver {
  private val MULTI_SPACE_REGEX = Regex("\\s+")
  private val UID_LIKE_REGEX = Regex("^[A-Za-z0-9_-]{20,}$")

  fun resolve(
    peerUid: String,
    localContact: LocalContact? = null,
    profile: UserProfileDoc? = null,
    cachedMember: MemberEntity? = null,
    conversationNameSnapshot: String? = null,
    hintDisplayName: String? = null,
  ): ResolvedPeerDisplay {
    val cleanProfileName =
      combineNames(profile?.firstName, profile?.lastName)
        ?.takeUnless { isLikelyRawIdentifier(it, peerUid) }

    val cleanCachedName =
      combineNames(cachedMember?.firstName, cachedMember?.lastName)
        ?.takeUnless { isLikelyRawIdentifier(it, peerUid) }

    val cleanContactName =
      combineNames(localContact?.firstName, localContact?.lastName)
        ?.takeUnless { isLikelyRawIdentifier(it, peerUid) }

    val cleanUsername =
      sequenceOf(profile?.username, localContact?.username)
        .mapNotNull { normalize(it)?.removePrefix("@")?.takeIf { u -> u.isNotBlank() } }
        .firstOrNull { !isLikelyRawIdentifier(it, peerUid) }
        ?.let { "@$it" }

    val cleanSnapshot =
      normalize(conversationNameSnapshot)
        ?.takeUnless { isLikelyRawIdentifier(it, peerUid) }

    val cleanHint =
      normalize(hintDisplayName)
        ?.takeUnless { isLikelyRawIdentifier(it, peerUid) }

    val displayName =
      cleanProfileName
        ?: cleanCachedName
        ?: cleanContactName
        ?: cleanUsername
        ?: cleanSnapshot
        ?: cleanHint
        ?: ""

    val firstName =
      normalize(profile?.firstName)?.takeUnless { isLikelyRawIdentifier(it, peerUid) }
        ?: normalize(cachedMember?.firstName)?.takeUnless { isLikelyRawIdentifier(it, peerUid) }
        ?: normalize(localContact?.firstName)?.takeUnless { isLikelyRawIdentifier(it, peerUid) }
        ?: displayName.takeIf { it.isNotBlank() && !it.startsWith("@") }

    val photoUrl =
      sequenceOf(profile?.photoUrl, cachedMember?.photoUrl, localContact?.photoUrl)
        .mapNotNull { it?.trim()?.takeIf(String::isNotEmpty) }
        .firstOrNull()

    return ResolvedPeerDisplay(
      displayName = displayName,
      firstName = firstName,
      photoUrl = photoUrl,
    )
  }

  fun isLikelyRawIdentifier(candidate: String?, peerUid: String? = null): Boolean {
    val normalized = normalize(candidate) ?: return true
    val cleanPeerUid = normalize(peerUid)
    if (cleanPeerUid != null && normalized.equals(cleanPeerUid, ignoreCase = true)) {
      return true
    }
    if (normalized.startsWith("dev_", ignoreCase = true) ||
      normalized.startsWith("msg_", ignoreCase = true) ||
      normalized.startsWith("accept_", ignoreCase = true) ||
      normalized.startsWith("conv_", ignoreCase = true) ||
      normalized == ChatHeadController.GENERIC_BUBBLE_ID
    ) {
      return true
    }
    if (UID_LIKE_REGEX.matches(normalized)) {
      val hasUpper = normalized.any { it.isUpperCase() }
      val hasLower = normalized.any { it.isLowerCase() }
      val hasDigit = normalized.any { it.isDigit() }
      if ((hasUpper && hasLower) || (hasDigit && (hasUpper || hasLower))) {
        return true
      }
    }
    return false
  }

  fun normalize(value: String?): String? =
    value?.trim()?.replace(MULTI_SPACE_REGEX, " ")?.takeIf { it.isNotEmpty() }

  private fun combineNames(first: String?, last: String?): String? {
    val cleanFirst = normalize(first).orEmpty()
    val cleanLast = normalize(last).orEmpty()
    return normalize("$cleanFirst $cleanLast")
  }
}
