package com.amka.ubayusuf.notifications

import android.content.Context
import android.util.Log
import com.amka.ubayusuf.chatheads.ChatHeadBubble
import com.amka.ubayusuf.chatheads.ChatHeadController
import com.amka.ubayusuf.chatheads.ChatHeadStartResult
import com.amka.ubayusuf.chatheads.OverlayPermissionHelper
import com.amka.ubayusuf.core.diagnostics.DiagnosticLog
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.messaging.InboundRelayItem

data class BackgroundNotifyOutcome(
  val notificationPosted: Boolean,
  val chatHeadResult: ChatHeadStartResult?,
)

/**
 * Handles immediate background delivery notifications while the app process is alive.
 * Always posts a privacy-safe normal NotificationCompat notification without relying on
 * WorkManager polling or decryption, then attempts to show/update a floating chat head
 * bubble with full Android 12+ FGS restriction safety.
 */
class BackgroundInboundNotifier(
  private val context: Context,
  private val prefsRepo: UserPreferencesRepository,
  private val chatHeadController: ChatHeadController,
  private val isAppForeground: () -> Boolean,
  private val overlayPermissionChecker: () -> Boolean = {
    OverlayPermissionHelper.canDrawOverlays(context)
  },
  private val postNotification: (
    unseenCount: Int,
    requestCount: Int,
    includeShowBubbleAction: Boolean,
    bubblePeerUid: String?,
    bubbleIsGeneric: Boolean,
  ) -> Boolean = { unseenCount, requestCount, includeShowBubbleAction, bubblePeerUid, bubbleIsGeneric ->
    InboundNotificationHelper.postGenericInboundNotification(
      context = context,
      unseenCount = unseenCount,
      requestCount = requestCount,
      includeShowBubbleAction = includeShowBubbleAction,
      bubblePeerUid = bubblePeerUid,
      bubbleIsGeneric = bubbleIsGeneric,
    )
  },
) {
  /**
   * Fires as soon as the Firestore relay inbox snapshot delivers ready items,
   * completely decoupled from Signal decryption or Room staging.
   * Never reads or logs message plaintext.
   */
  suspend fun handleRelayItemsArrived(
    selfUid: String,
    items: List<InboundRelayItem>,
  ): BackgroundNotifyOutcome {
    if (isAppForeground()) {
      DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_SKIPPED, "relay_fg")
      return BackgroundNotifyOutcome(notificationPosted = false, chatHeadResult = null)
    }
    if (items.isEmpty()) {
      return BackgroundNotifyOutcome(notificationPosted = false, chatHeadResult = null)
    }

    val previouslyNotified =
      runCatching { prefsRepo.getNotifiedRelayIds(selfUid) }.getOrDefault(emptySet())
    val contacts =
      runCatching { prefsRepo.getLocalContacts(selfUid) }.getOrDefault(emptyList())
    val contactsByUid = contacts.associateBy { it.uid }
    val declinedPeers =
      runCatching { prefsRepo.getDeclinedPeerUids(selfUid) }.getOrDefault(emptySet())

    val unseen =
      items.filter { item ->
        val id = item.messageId.ifBlank { item.docId }
        id.isNotBlank() && id !in previouslyNotified
      }
    if (unseen.isEmpty()) {
      DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_SKIPPED, "relay_already_notified")
      return BackgroundNotifyOutcome(notificationPosted = false, chatHeadResult = null)
    }

    val filtered =
      unseen.filter { item ->
        val id = item.messageId.ifBlank { item.docId }
        if (id.startsWith("accept_")) {
          false
        } else {
          val sender = item.senderUid
          sender.isBlank() || sender in contactsByUid || sender !in declinedPeers
        }
      }
    if (filtered.isEmpty()) {
      runCatching {
        prefsRepo.recordNotifiedRelayIds(selfUid, unseen.map { it.messageId.ifBlank { it.docId } })
      }
      DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_SKIPPED, "relay_filtered_out")
      return BackgroundNotifyOutcome(notificationPosted = false, chatHeadResult = null)
    }

    val requestCount =
      filtered.count { item ->
        item.senderUid.isNotBlank() && item.senderUid !in contactsByUid
      }
    val chatHeadsEnabled = runCatching { prefsRepo.isChatHeadsEnabled(selfUid) }.getOrDefault(false)
    val hasOverlayPermission = runCatching { overlayPermissionChecker() }.getOrDefault(false)
    val showBubbleEligible = chatHeadsEnabled && hasOverlayPermission
    val singleSenderUid = filtered.map { it.senderUid }.distinct().singleOrNull()
    val singleKnownContact = singleSenderUid?.takeIf { it.isNotBlank() }?.let { contactsByUid[it] }
    val isGeneric = singleKnownContact == null
    val bubblePeerUid = singleKnownContact?.uid

    val posted =
      try {
        postNotification(
          filtered.size,
          requestCount,
          showBubbleEligible,
          bubblePeerUid,
          isGeneric,
        )
      } catch (e: Exception) {
        Log.w(TAG, "Failed to post relay-arrival background notification: ${e.message}", e)
        DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_SKIPPED, "relay_err:${e::class.java.simpleName}")
        false
      }

    if (posted) {
      runCatching {
        prefsRepo.recordNotifiedRelayIds(selfUid, unseen.map { it.messageId.ifBlank { it.docId } })
      }.onFailure { err ->
        Log.w(TAG, "Failed to record notified relay ids: ${err.message}")
      }
    }

    return BackgroundNotifyOutcome(notificationPosted = posted, chatHeadResult = null)
  }

  suspend fun handleInboundMessage(
    selfUid: String,
    peerUid: String,
    peerName: String,
    messageId: String,
    isMessageRequest: Boolean,
  ): BackgroundNotifyOutcome {
    if (isAppForeground()) {
      return BackgroundNotifyOutcome(notificationPosted = false, chatHeadResult = null)
    }

    val previouslyNotified =
      if (messageId.isNotBlank()) {
        runCatching { prefsRepo.getNotifiedRelayIds(selfUid) }.getOrDefault(emptySet())
      } else {
        emptySet()
      }
    val alreadyNotified = messageId.isNotBlank() && messageId in previouslyNotified

    val chatHeadsEnabled = runCatching { prefsRepo.isChatHeadsEnabled(selfUid) }.getOrDefault(false)
    val hasOverlayPermission = runCatching { overlayPermissionChecker() }.getOrDefault(false)
    val showBubbleEligible = chatHeadsEnabled && hasOverlayPermission

    val contact =
      if (!isMessageRequest && peerUid.isNotBlank()) {
        runCatching {
          prefsRepo.getLocalContacts(selfUid).firstOrNull { it.uid == peerUid }
        }.getOrNull()
      } else {
        null
      }

    val isGeneric = isMessageRequest || contact == null
    val bubblePeerUid = if (isGeneric) null else peerUid

    val notificationPosted =
      if (alreadyNotified) {
        DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_SKIPPED, "post_decrypt_deduped")
        false
      } else {
        try {
          postNotification(
            1,
            if (isMessageRequest) 1 else 0,
            showBubbleEligible,
            bubblePeerUid,
            isGeneric,
          )
        } catch (e: Exception) {
          Log.w(TAG, "Failed to post immediate background notification: ${e.message}", e)
          DiagnosticLog.log(DiagnosticLog.TAG_NOTIFY_SKIPPED, "err:${e::class.java.simpleName}")
          false
        }
      }

    if (notificationPosted && messageId.isNotBlank()) {
      runCatching {
        prefsRepo.recordNotifiedRelayIds(selfUid, listOf(messageId))
      }.onFailure { err ->
        Log.w(TAG, "Failed to record notified relay id: ${err.message}")
      }
    }

    var chatHeadResult: ChatHeadStartResult? = null
    if (showBubbleEligible) {
      val showName = runCatching { prefsRepo.isChatHeadsShowName(selfUid) }.getOrDefault(false)
      val resolvedName =
        contact?.fullName?.ifBlank { null } ?: peerName.ifBlank { null }
      val bubble =
        ChatHeadBubble(
          id = chatHeadController.resolveBubbleId(bubblePeerUid, isGeneric = isGeneric),
          peerUid = bubblePeerUid,
          displayName = if (showName && !isGeneric) resolvedName else null,
          unreadCount = 0,
          photoUrl = if (!isGeneric) contact.photoUrl else null,
          isGeneric = isGeneric,
          showName = showName && !isGeneric,
          updatedAtMs = System.currentTimeMillis(),
        )
      chatHeadResult =
        try {
          chatHeadController.showOrUpdateBubbleWithResult(bubble)
        } catch (e: Exception) {
          Log.w(TAG, "Unexpected error updating chat head: ${e.message}", e)
          ChatHeadStartResult.Failed(e.message ?: e::class.java.simpleName)
        }
      if (chatHeadResult is ChatHeadStartResult.ForegroundServiceBlocked) {
        Log.w(
          TAG,
          "Chat head FGS blocked in background; normal notification remains with Show bubble action: ${chatHeadResult.reason}",
        )
      }
    }

    return BackgroundNotifyOutcome(
      notificationPosted = notificationPosted,
      chatHeadResult = chatHeadResult,
    )
  }

  companion object {
    private const val TAG = "AmKaBgNotifier"
  }
}
