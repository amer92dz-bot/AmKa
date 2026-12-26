package com.amka.ubayusuf.data.messaging

import com.amka.ubayusuf.data.local.MessageEntity

data class MessageActionCapabilities(
  val canEdit: Boolean,
  val canDeleteForMe: Boolean,
  val canDeleteForBoth: Boolean,
) {
  val hasAnyAction: Boolean
    get() = canEdit || canDeleteForMe || canDeleteForBoth
}

/**
 * Shared rules for message edit/delete actions reused by ConversationScreen,
 * floating ChatOverlayContent, and ChatRelayRepository.
 */
object MessageActionPolicy {
  fun evaluate(
    message: MessageEntity,
    selfUid: String,
    isIncomingRequest: Boolean,
    nowMs: Long = System.currentTimeMillis(),
  ): MessageActionCapabilities {
    if (message.isDeleted != 0 || message.expiresAtMs <= nowMs) {
      return MessageActionCapabilities(
        canEdit = false,
        canDeleteForMe = false,
        canDeleteForBoth = false,
      )
    }
    val isMine = message.senderUid == selfUid
    val isTextOnly = message.mediaType.isNullOrBlank()
    val canEdit = isMine && isTextOnly && !isIncomingRequest
    val canDeleteForBoth = isMine && !isIncomingRequest
    val canDeleteForMe = true
    return MessageActionCapabilities(
      canEdit = canEdit,
      canDeleteForMe = canDeleteForMe,
      canDeleteForBoth = canDeleteForBoth,
    )
  }
}
