package com.amka.ubayusuf.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.data.messaging.SafetyNumberInfo
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.chat.ChatsTab
import com.amka.ubayusuf.ui.chat.ConversationScreen
import androidx.compose.ui.unit.sp
import com.amka.ubayusuf.ui.theme.AmKaTheme
import com.amka.ubayusuf.ui.theme.CairoFontFamily
import com.amka.ubayusuf.ui.theme.amkaTypography
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AmKaChatUiRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `typography uses Cairo for both Arabic and English with zero letterSpacing across all 15 M3 styles`() {
    val arabicTypo = amkaTypography(isArabic = true)
    val arabicStyles =
      listOf(
        arabicTypo.displayLarge,
        arabicTypo.displayMedium,
        arabicTypo.displaySmall,
        arabicTypo.headlineLarge,
        arabicTypo.headlineMedium,
        arabicTypo.headlineSmall,
        arabicTypo.titleLarge,
        arabicTypo.titleMedium,
        arabicTypo.titleSmall,
        arabicTypo.bodyLarge,
        arabicTypo.bodyMedium,
        arabicTypo.bodySmall,
        arabicTypo.labelLarge,
        arabicTypo.labelMedium,
        arabicTypo.labelSmall,
      )
    arabicStyles.forEach { style ->
      assertEquals(CairoFontFamily, style.fontFamily)
      assertEquals(0.sp, style.letterSpacing)
    }

    val englishTypo = amkaTypography(isArabic = false)
    val englishStyles =
      listOf(
        englishTypo.displayLarge,
        englishTypo.displayMedium,
        englishTypo.displaySmall,
        englishTypo.headlineLarge,
        englishTypo.headlineMedium,
        englishTypo.headlineSmall,
        englishTypo.titleLarge,
        englishTypo.titleMedium,
        englishTypo.titleSmall,
        englishTypo.bodyLarge,
        englishTypo.bodyMedium,
        englishTypo.bodySmall,
        englishTypo.labelLarge,
        englishTypo.labelMedium,
        englishTypo.labelSmall,
      )
    englishStyles.forEach { style ->
      assertEquals(CairoFontFamily, style.fontFamily)
      assertEquals(0.sp, style.letterSpacing)
    }
  }

  @Test
  fun `chats tab hides vault ready banner, opens add-contact sheet from FAB, and displays conversation and added-contact rows`() {
    var openedUid: String? = null
    var lookedUpQuery: String? = null
    var confirmedUid: String? = null
    var lookupState by androidx.compose.runtime.mutableStateOf<ContactLookupUiState>(ContactLookupUiState.Idle)

    val peer =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_1",
            firstName = "Amina",
            lastName = "Karim",
            username = "amina_k",
            status = UserProfileDoc.STATUS_APPROVED,
          ),
        isOnline = true,
      )
    val addedContact =
      com.amka.ubayusuf.core.preferences.LocalContact(
        uid = "peer_2",
        username = "tariq_u",
        firstName = "Tariq",
        lastName = "Uba",
        addedAtMs = 1_700_000_000_000L,
      )
    val conv =
      ConversationEntity(
        conversationId = "alice_peer_1",
        peerUid = "peer_1",
        peerNameSnapshot = "Amina Karim",
        lastMessagePreview = "Dinner at 7?",
        lastMessageAtMs = 1_700_000_000_000L,
        unreadCount = 2,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          ChatsTab(
            isLocalVaultReady = true,
            conversations = listOf(conv),
            familyOverviews = listOf(peer),
            onOpenChatWithMember = { uid, _ -> openedUid = uid },
            ownUsername = "karim_y",
            localContacts = listOf(addedContact),
            contactLookupState = lookupState,
            onLookupContactByUsername = { query ->
              lookedUpQuery = query
              lookupState =
                ContactLookupUiState.Found(
                  UserProfileDoc(
                    uid = "peer_3",
                    firstName = "Layla",
                    lastName = "Noor",
                    username = "layla_n",
                    status = UserProfileDoc.STATUS_APPROVED,
                  )
                )
            },
            onConfirmAddContact = { profile -> confirmedUid = profile.uid },
            onClearContactLookup = { lookupState = ContactLookupUiState.Idle },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("vault_ready_chip").assertDoesNotExist()
    composeRule.onNodeWithText("Local Encrypted Vault Ready").assertDoesNotExist()
    composeRule.onNodeWithTag("vault_error_banner").assertDoesNotExist()

    // Tap active conversation row and locally added contact row
    composeRule.onNodeWithTag("conversation_row_peer_1").assertIsDisplayed().performClick()
    assertEquals("peer_1", openedUid)

    composeRule.onNodeWithTag("added_contact_row_peer_2").assertIsDisplayed().performClick()
    assertEquals("peer_2", openedUid)

    // Tap + FAB to open add-contact-by-username sheet (old member directory sheet must not exist)
    composeRule.onNodeWithTag("chats_new_chat_fab").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("new_chat_member_sheet").assertDoesNotExist()
    composeRule.onNodeWithTag("new_chat_member_list").assertDoesNotExist()
    composeRule.onNodeWithTag("add_contact_sheet").assertIsDisplayed()

    composeRule.onNodeWithTag("add_contact_username_input").performTextInput("layla_n")
    composeRule.onNodeWithTag("add_contact_search_button").performClick()
    composeRule.waitForIdle()
    assertEquals("layla_n", lookedUpQuery)
    composeRule.onNodeWithTag("add_contact_result_card").assertIsDisplayed()
    composeRule.onNodeWithText("@layla_n").assertIsDisplayed()
    composeRule.onNodeWithTag("add_contact_confirm_button").performClick()
    composeRule.waitForIdle()
    assertEquals("peer_3", confirmedUid)
  }

  @Test
  fun `chats tab displays vault error banner only when local vault fails to open`() {
    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          ChatsTab(
            isLocalVaultReady = false,
            conversations = emptyList(),
            familyOverviews = emptyList(),
            onOpenChatWithMember = { _, _ -> },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("vault_ready_chip").assertDoesNotExist()
    composeRule.onNodeWithTag("vault_error_banner").assertIsDisplayed()
    composeRule.onNodeWithText("Local Encrypted Vault Ready").assertDoesNotExist()
  }

  @Test
  fun `conversation screen renders RTL Arabic composer safety dialog and identity warning`() {
    var capturedDirection: LayoutDirection? = null
    var sentMessage: String? = null
    var acceptedKey = false
    val msg =
      MessageEntity(
        messageId = "msg_1",
        conversationId = "c1",
        senderUid = "alice",
        recipientUid = "bob",
        bodyText = "مرحباً يا عائلة",
        deliveryStatus = MessageEntity.STATUS_DELIVERED,
        sentAtMs = 1_700_000_000_000L,
        expiresAtMs = 1_800_000_000_000L,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) { locale ->
        capturedDirection = LocalLayoutDirection.current
        AmKaTheme(themeMode = ThemeMode.DARK, isArabic = locale.isArabic) {
          ConversationScreen(
            selfUid = "alice",
            peerName = "كريم",
            conversation =
              ConversationEntity(
                conversationId = "c1",
                peerUid = "bob",
                peerNameSnapshot = "كريم",
                peerIdentityChanged = true,
              ),
            messages = listOf(msg),
            safetyNumberInfo = SafetyNumberInfo("123456789012345678901234567890123456789012345678901234567890", false, false),
            isBusy = false,
            errorMessage = null,
            onBack = {},
            onSendMessage = { sentMessage = it },
            onSelectExpiryMs = {},
            onOpenSafetyDialog = {},
            onAcceptOrVerifyIdentity = { acceptedKey = true },
            onClearFeedback = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, capturedDirection)
    composeRule.onNodeWithTag("conversation_e2ee_pill").assertDoesNotExist()
    assertTrue(composeRule.onAllNodesWithText("PQXDH", substring = true).fetchSemanticsNodes().isEmpty())
    composeRule.onNodeWithTag("conversation_header_timer_icon").assertIsDisplayed()
    composeRule.onNodeWithText("مشفّرة بين الطرفين").assertIsDisplayed()
    composeRule.onNodeWithText("مرحباً يا عائلة").assertIsDisplayed()
    composeRule.onNodeWithTag("conversation_identity_changed_banner").assertDoesNotExist()
    composeRule.onNodeWithTag("accept_new_key_button").assertDoesNotExist()
    assertTrue(composeRule.onAllNodesWithText("Security Key Changed", substring = true).fetchSemanticsNodes().isEmpty())
    assertTrue(composeRule.onAllNodesWithText("Trust New Key", substring = true).fetchSemanticsNodes().isEmpty())
    assertTrue(composeRule.onAllNodesWithText("تغيّر مفتاح الأمان", substring = true).fetchSemanticsNodes().isEmpty())
    assertTrue(composeRule.onAllNodesWithText("الوثوق بالمفتاح الجديد", substring = true).fetchSemanticsNodes().isEmpty())

    // Safety number moved into 3-dot overflow menu
    composeRule.onNodeWithTag("conversation_more_button").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("menu_safety_number").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("safety_number_dialog").assertIsDisplayed()
    composeRule.onNodeWithTag("verify_safety_number_button").performClick()
    composeRule.waitForIdle()
    assertTrue(acceptedKey)

    composeRule.onNodeWithTag("message_input_field").performTextInput("رسالة مشفرة")
    composeRule.onNodeWithTag("send_message_button").performClick()
    composeRule.waitForIdle()
    assertEquals("رسالة مشفرة", sentMessage)
  }

  @Test
  fun `conversation header displays simplified English encryption subtitle and timer in overflow menu`() {
    var selectedExpiry: Long? = null
    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { locale ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = locale.isArabic) {
          ConversationScreen(
            selfUid = "alice",
            peerName = "Amina",
            conversation =
              ConversationEntity(
                conversationId = "c1",
                peerUid = "bob",
                peerNameSnapshot = "Amina",
              ),
            messages = emptyList(),
            safetyNumberInfo = null,
            isBusy = false,
            errorMessage = null,
            onBack = {},
            onSendMessage = {},
            onSelectExpiryMs = { selectedExpiry = it },
            onOpenSafetyDialog = {},
            onAcceptOrVerifyIdentity = {},
            onClearFeedback = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithText("End-to-End Encrypted").assertIsDisplayed()
    assertTrue(composeRule.onAllNodesWithText("PQXDH", substring = true).fetchSemanticsNodes().isEmpty())
    composeRule.onNodeWithTag("conversation_e2ee_pill").assertDoesNotExist()
    composeRule.onNodeWithTag("conversation_header_timer_icon").assertIsDisplayed()

    composeRule.onNodeWithTag("conversation_more_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("menu_disappearing_messages").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("expiry_option_24h").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    assertEquals(24L * 60L * 60L * 1000L, selectedExpiry)
  }

  @Test
  fun `composer stays anchored above keyboard when IME opens and restores full height on close`() {
    var imeDp by mutableIntStateOf(0)
    val messages =
      (1..12).map { index ->
        MessageEntity(
          messageId = "msg_$index",
          conversationId = "c1",
          senderUid = if (index % 2 == 0) "alice" else "bob",
          recipientUid = if (index % 2 == 0) "bob" else "alice",
          bodyText = if (index % 2 == 0) "رسالة مشفرة رقم $index" else "Encrypted reply #$index",
          deliveryStatus = MessageEntity.STATUS_DELIVERED,
          sentAtMs = 1_700_000_000_000L + (index * 60_000L),
          expiresAtMs = 1_800_000_000_000L,
        )
      }

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) { locale ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = locale.isArabic) {
          Box(modifier = Modifier.size(width = 400.dp, height = 800.dp).testTag("root_viewport")) {
            ConversationScreen(
              selfUid = "alice",
              peerName = "سارة",
              conversation =
                ConversationEntity(
                  conversationId = "c1",
                  peerUid = "bob",
                  peerNameSnapshot = "سارة",
                ),
              messages = messages,
              safetyNumberInfo = null,
              isBusy = false,
              errorMessage = null,
              onBack = {},
              onSendMessage = {},
              onSelectExpiryMs = {},
              onOpenSafetyDialog = {},
              onAcceptOrVerifyIdentity = {},
              onClearFeedback = {},
              navigationInsets = WindowInsets(bottom = 24.dp),
              imeInsets = WindowInsets(bottom = imeDp.dp),
            )
          }
        }
      }
    }

    composeRule.waitForIdle()
    val rootClosed = composeRule.onNodeWithTag("root_viewport").getBoundsInRoot()
    val topBarClosed = composeRule.onNodeWithTag("conversation_top_bar").getBoundsInRoot()
    val listClosed = composeRule.onNodeWithTag("messages_list").getBoundsInRoot()
    val composerClosed = composeRule.onNodeWithTag("conversation_composer_bar").getBoundsInRoot()
    val rootHeight = rootClosed.bottom.value - rootClosed.top.value
    assertTrue("Expected tall viewport >= 750.dp, was $rootHeight", rootHeight >= 750f)

    // Closed keyboard: composer rests immediately above the 24.dp navigation bar.
    assertEquals(0f, topBarClosed.top.value, 1f)
    assertTrue(
      "Expected composer bottom near ${rootClosed.bottom.value - 24f} when IME is closed, was ${composerClosed.bottom}",
      abs(composerClosed.bottom.value - (rootClosed.bottom.value - 24f)) < 4f,
    )
    val closedListHeight = listClosed.bottom.value - listClosed.top.value
    assertTrue("Expected generous list height when closed, was $closedListHeight", closedListHeight > 500f)

    // Open keyboard (320.dp): composer must sit directly above keyboard (rootBottom - 320.dp),
    // never jump up near the TopAppBar, and LazyColumn must keep positive height & latest message visible.
    imeDp = 320
    composeRule.waitForIdle()
    val topBarOpen = composeRule.onNodeWithTag("conversation_top_bar").getBoundsInRoot()
    val listOpen = composeRule.onNodeWithTag("messages_list").getBoundsInRoot()
    val composerOpen = composeRule.onNodeWithTag("conversation_composer_bar").getBoundsInRoot()

    assertTrue(
      "Expected composer bottom directly above 320.dp keyboard (~${rootClosed.bottom.value - 320f}), was ${composerOpen.bottom}",
      abs(composerOpen.bottom.value - (rootClosed.bottom.value - 320f)) < 6f,
    )
    assertTrue(
      "Composer jumped too close to top bar! composerTop=${composerOpen.top}, topBarBottom=${topBarOpen.bottom}",
      composerOpen.top.value - topBarOpen.bottom.value > 250f,
    )
    val openListHeight = listOpen.bottom.value - listOpen.top.value
    assertTrue(
      "Expected resized list height between topBar and composer, open=$openListHeight closed=$closedListHeight",
      openListHeight in 200f..(closedListHeight - 150f),
    )
    composeRule.onNodeWithTag("message_bubble_msg_12").assertIsDisplayed()

    // Close keyboard again: layout must restore full height.
    imeDp = 0
    composeRule.waitForIdle()
    val listRestored = composeRule.onNodeWithTag("messages_list").getBoundsInRoot()
    val composerRestored = composeRule.onNodeWithTag("conversation_composer_bar").getBoundsInRoot()
    val restoredListHeight = listRestored.bottom.value - listRestored.top.value
    assertTrue(
      "Expected composer bottom restored to closed position (${composerClosed.bottom}), was ${composerRestored.bottom}",
      abs(composerRestored.bottom.value - composerClosed.bottom.value) < 2f,
    )
    assertTrue(
      "Expected list height restored ($closedListHeight), was $restoredListHeight",
      abs(restoredListHeight - closedListHeight) < 2f,
    )
  }
}
