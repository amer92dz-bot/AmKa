package com.amka.ubayusuf.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.chat.ChatsTab
import com.amka.ubayusuf.ui.chat.ConversationScreen
import com.amka.ubayusuf.ui.theme.AmKaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AmKaPresenceAndTypingRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `conversation screen displays Online, Typing, and Last seen in English and Arabic`() {
    var activeLanguage by mutableStateOf(AppLanguage.ENGLISH)
    var peerIsOnline by mutableStateOf(true)
    var peerLastSeenAtMs by mutableStateOf<Long?>(null)
    var isPeerTyping by mutableStateOf(false)
    var lastDraftSent = ""

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = activeLanguage) { locale ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = locale.isArabic) {
          ConversationScreen(
            selfUid = "alice",
            peerName = "Amina Karim",
            conversation =
              ConversationEntity(
                conversationId = "alice_bob",
                peerUid = "bob",
                peerNameSnapshot = "Amina Karim",
              ),
            messages = emptyList(),
            safetyNumberInfo = null,
            isBusy = false,
            errorMessage = null,
            onBack = {},
            onSendMessage = {},
            onSelectExpiryMs = {},
            onOpenSafetyDialog = {},
            onAcceptOrVerifyIdentity = {},
            onClearFeedback = {},
            onDraftChanged = { lastDraftSent = it },
            peerUid = "bob",
            peerIsOnline = peerIsOnline,
            peerLastSeenAtMs = peerLastSeenAtMs,
            isPeerTyping = isPeerTyping,
          )
        }
      }
    }

    // 1. Peer is Online (English)
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("conversation_peer_online_dot").assertIsDisplayed()
    composeRule.onNodeWithText("Online").assertIsDisplayed()

    // 2. Peer starts Typing (English) -> Typing takes priority over Online
    isPeerTyping = true
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Typing…").assertIsDisplayed()

    // 3. Peer stops typing and goes offline with recent lastSeen -> displays Last seen just now
    isPeerTyping = false
    peerIsOnline = false
    peerLastSeenAtMs = System.currentTimeMillis() - 10_000L
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("conversation_peer_online_dot").assertDoesNotExist()
    composeRule.onNodeWithText("Last seen just now").assertIsDisplayed()

    // 4. Switch to Arabic: Online, Typing, and Last seen localize properly
    activeLanguage = AppLanguage.ARABIC
    peerIsOnline = true
    composeRule.waitForIdle()
    composeRule.onNodeWithText("متصل الآن").assertIsDisplayed()

    isPeerTyping = true
    composeRule.waitForIdle()
    composeRule.onNodeWithText("يكتب الآن…").assertIsDisplayed()

    isPeerTyping = false
    peerIsOnline = false
    peerLastSeenAtMs = System.currentTimeMillis() - 10_000L
    composeRule.waitForIdle()
    composeRule.onNodeWithText("آخر ظهور منذ لحظات").assertIsDisplayed()

    // 5. Typing in composer invokes onDraftChanged callback
    composeRule.onNodeWithTag("message_input_field").performTextInput("مرحباً")
    composeRule.waitForIdle()
    assertEquals("مرحباً", lastDraftSent)
  }

  @Test
  fun `chats tab displays live Online badge and distinguishes Online, Last seen, and Privacy Hidden across known peers`() {
    val now = System.currentTimeMillis()
    val onlineMember =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_online",
            firstName = "Amina",
            lastName = "Karim",
            username = "amina_k",
            status = UserProfileDoc.STATUS_APPROVED,
            hideOnlineStatus = false,
            hideLastSeen = false,
          ),
        isOnline = true,
        lastSeenAtMs = now - 5_000L,
      )
    val offlineWithLastSeenMember =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_lastseen",
            firstName = "Tariq",
            lastName = "Uba",
            username = "tariq_u",
            status = UserProfileDoc.STATUS_APPROVED,
            hideOnlineStatus = false,
            hideLastSeen = false,
          ),
        isOnline = false,
        lastSeenAtMs = now - 15_000L,
      )
    val offlineNoLastSeenMember =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_offline",
            firstName = "Zayd",
            lastName = "Ali",
            username = "zayd_a",
            status = UserProfileDoc.STATUS_APPROVED,
            hideOnlineStatus = false,
            hideLastSeen = true,
          ),
        isOnline = false,
        lastSeenAtMs = null,
      )
    val hiddenMember =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_hidden",
            firstName = "Nadia",
            lastName = "Sami",
            username = "nadia_s",
            status = UserProfileDoc.STATUS_APPROVED,
            hideOnlineStatus = true,
            hideLastSeen = true,
          ),
        isOnline = null,
        lastSeenAtMs = null,
      )

    val convOnline =
      ConversationEntity(
        conversationId = "alice_peer_online",
        peerUid = "peer_online",
        peerNameSnapshot = "Amina Karim",
        lastMessagePreview = "Assalamu alaikum",
        lastMessageAtMs = now,
      )
    val addedContacts =
      listOf(
        com.amka.ubayusuf.core.preferences.LocalContact(
          uid = "peer_lastseen",
          username = "tariq_u",
          firstName = "Tariq",
          lastName = "Uba",
        ),
        com.amka.ubayusuf.core.preferences.LocalContact(
          uid = "peer_offline",
          username = "zayd_a",
          firstName = "Zayd",
          lastName = "Ali",
        ),
        com.amka.ubayusuf.core.preferences.LocalContact(
          uid = "peer_hidden",
          username = "nadia_s",
          firstName = "Nadia",
          lastName = "Sami",
        ),
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          ChatsTab(
            isLocalVaultReady = true,
            conversations = listOf(convOnline),
            familyOverviews =
              listOf(
                onlineMember,
                offlineWithLastSeenMember,
                offlineNoLastSeenMember,
                hiddenMember,
              ),
            onOpenChatWithMember = { _, _ -> },
            ownUsername = "karim_y",
            localContacts = addedContacts,
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("conversation_row_peer_online").assertIsDisplayed()
    composeRule.onNodeWithTag("chats_online_dot_peer_online", useUnmergedTree = true).assertIsDisplayed()
    composeRule.onNodeWithTag("added_contact_row_peer_lastseen").assertIsDisplayed()
    composeRule.onNodeWithText("@tariq_u • Last seen just now").assertIsDisplayed()
    composeRule.onNodeWithTag("added_contact_row_peer_offline").assertIsDisplayed()
    composeRule.onNodeWithText("@zayd_a").assertIsDisplayed()
    composeRule.onNodeWithTag("added_contact_row_peer_hidden").assertIsDisplayed()
    composeRule.onNodeWithText("@nadia_s").assertIsDisplayed()

    composeRule.onNodeWithTag("chats_new_chat_fab").performClick()
    composeRule.mainClock.advanceTimeBy(600L)
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("new_chat_member_sheet").assertDoesNotExist()
    composeRule.onNodeWithTag("add_contact_sheet").assertIsDisplayed()
  }
}
