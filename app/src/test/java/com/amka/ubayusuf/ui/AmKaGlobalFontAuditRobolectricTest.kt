package com.amka.ubayusuf.ui

import android.content.res.Configuration
import android.util.TypedValue
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontFamily
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.MainActivity
import com.amka.ubayusuf.R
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
import com.amka.ubayusuf.ui.shell.SettingsTab
import com.amka.ubayusuf.ui.theme.AmKaTheme
import com.amka.ubayusuf.ui.theme.CairoFontFamily
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AmKaGlobalFontAuditRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  private fun assertAllRenderedTextNodesUseFont(
    expectedFont: FontFamily,
    contextLabel: String,
  ) {
    val root = composeRule.onRoot(useUnmergedTree = true).fetchSemanticsNode()
    val checkedNodes = mutableListOf<String>()

    fun visit(node: SemanticsNode) {
      val textValues =
        node.config.getOrNull(SemanticsProperties.Text).orEmpty() +
          node.config.getOrNull(SemanticsProperties.EditableText)?.let { listOf(it) }.orEmpty()
      val layoutAction = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action
      if (textValues.isNotEmpty() && layoutAction != null) {
        val results = mutableListOf<TextLayoutResult>()
        val invoked = layoutAction.invoke(results)
        if (invoked && results.isNotEmpty()) {
          val actualFamily = results.first().layoutInput.style.fontFamily
          val label = textValues.joinToString(" | ") { it.text }
          checkedNodes += "$label -> $actualFamily"
          assertEquals(
            "[$contextLabel] Expected $expectedFont for text '$label', got $actualFamily",
            expectedFont,
            actualFamily,
          )
        }
      }
      node.children.forEach { visit(it) }
    }

    visit(root)
    assertTrue("[$contextLabel] Expected at least one rendered text node", checkedNodes.isNotEmpty())
  }

  private fun assertNodesWithTextUseFont(
    text: String,
    expectedFont: FontFamily,
    contextLabel: String,
  ) {
    val nodes = composeRule.onAllNodesWithText(text, substring = true).fetchSemanticsNodes()
    assertTrue("[$contextLabel] Missing node with text '$text'", nodes.isNotEmpty())
    nodes.forEach { node ->
      val results = mutableListOf<TextLayoutResult>()
      node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
      val actualFamily = results.firstOrNull()?.layoutInput?.style?.fontFamily
      assertEquals(
        "[$contextLabel] Expected $expectedFont for '$text', got $actualFamily",
        expectedFont,
        actualFamily,
      )
    }
  }

  @Test
  @Config(sdk = [36], qualifiers = "ar-w412dp-h915dp-xxhdpi")
  fun `exhaustive hierarchy traversal verifies Cairo globally across Chats FAB sheet, Conversation overflow and AlertDialogs, Settings AlertDialog, and root LocalTextStyle in both Arabic and English`() {
    var activeLanguage by mutableStateOf(AppLanguage.ARABIC)
    var activeSurface by mutableStateOf("chats")
    var rootLocalTextStyleFont: FontFamily? = null

    val selfProfile =
      UserProfileDoc(
        uid = "self_1",
        firstName = "كريم",
        lastName = "يوسف",
        status = UserProfileDoc.STATUS_APPROVED,
      )
    val peer =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_1",
            firstName = "Amina",
            lastName = "Karim",
            status = UserProfileDoc.STATUS_APPROVED,
          ),
        isOnline = true,
      )
    val conversation =
      ConversationEntity(
        conversationId = "self_1_peer_1",
        peerUid = "peer_1",
        peerNameSnapshot = "Amina Karim",
        lastMessagePreview = "مرحباً بك في العائلة",
        lastMessageAtMs = 1_700_000_000_000L,
        unreadCount = 1,
      )
    val message =
      MessageEntity(
        messageId = "msg_1",
        conversationId = "self_1_peer_1",
        senderUid = "peer_1",
        recipientUid = "self_1",
        bodyText = "السلام عليكم Hello",
        deliveryStatus = MessageEntity.STATUS_DELIVERED,
        sentAtMs = 1_700_000_000_000L,
        expiresAtMs = 1_800_000_000_000L,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = activeLanguage) { localeState ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = localeState.isArabic) {
          rootLocalTextStyleFont = LocalTextStyle.current.fontFamily
          when (activeSurface) {
            "chats" -> {
              ChatsTab(
                isLocalVaultReady = true,
                conversations = listOf(conversation),
                familyOverviews = listOf(peer),
                onOpenChatWithMember = { _, _ -> },
                ownUsername = "karim_y",
                contactLookupState =
                  com.amka.ubayusuf.ui.ContactLookupUiState.Found(
                    peer.profile.copy(username = "amina_k")
                  ),
              )
            }
            "conversation" -> {
              ConversationScreen(
                selfUid = "self_1",
                peerName = "Amina Karim",
                conversation = conversation,
                messages = listOf(message),
                safetyNumberInfo = SafetyNumberInfo("123456789012345678901234567890", false, false),
                isBusy = false,
                errorMessage = null,
                onBack = {},
                onSendMessage = {},
                onSelectExpiryMs = {},
                onOpenSafetyDialog = {},
                onAcceptOrVerifyIdentity = {},
                onClearFeedback = {},
              )
            }
            else -> {
              SettingsTab(
                profile = selfProfile,
                isAdmin = false,
                activeDeviceId = "dev_1",
                keyVersion = 1L,
                themeMode = ThemeMode.LIGHT,
                language = activeLanguage,
                isBusy = false,
                onSelectTheme = {},
                onSelectLanguage = {},
                onUpdatePrivacy = { _, _ -> },
                onSignOut = {},
                onDeleteAccount = {},
              )
            }
          }
        }
      }
    }

    listOf(AppLanguage.ARABIC, AppLanguage.ENGLISH).forEach { lang ->
      val expectedFont = CairoFontFamily
      activeLanguage = lang
      val label = lang.name

      // 1. Chats tab + FAB (+) Add Contact ModalBottomSheet
      activeSurface = "chats"
      composeRule.waitForIdle()
      assertEquals(expectedFont, rootLocalTextStyleFont)
      assertAllRenderedTextNodesUseFont(expectedFont, "$label/ChatsTab")

      composeRule.onNodeWithTag("chats_new_chat_fab").assertIsDisplayed().performClick()
      composeRule.waitForIdle()
      composeRule.onNodeWithTag("add_contact_sheet").assertIsDisplayed()
      assertNodesWithTextUseFont("Amina Karim", expectedFont, "$label/AddContactResult")
      val sheetHeaderText = if (lang == AppLanguage.ARABIC) "إضافة جهة اتصال" else "Add Contact"
      assertNodesWithTextUseFont(sheetHeaderText, expectedFont, "$label/AddContactTitle")
      composeRule.onNodeWithTag("add_contact_confirm_button").performClick()
      composeRule.waitForIdle()

      // 2. Conversation screen + Overflow Menu + Disappearing Messages AlertDialog + Safety Number AlertDialog
      activeSurface = "conversation"
      composeRule.waitForIdle()
      assertEquals(expectedFont, rootLocalTextStyleFont)
      assertAllRenderedTextNodesUseFont(expectedFont, "$label/ConversationScreen")

      // Overflow menu
      composeRule.onNodeWithTag("conversation_more_button").performClick()
      composeRule.waitForIdle()
      val expiryMenuLabel = if (lang == AppLanguage.ARABIC) "الرسائل المؤقتة" else "Disappearing Messages"
      assertNodesWithTextUseFont(expiryMenuLabel, expectedFont, "$label/OverflowMenu")
      composeRule.onNodeWithTag("menu_disappearing_messages").performClick()
      composeRule.waitForIdle()

      // Disappearing Messages AlertDialog
      composeRule.onNodeWithTag("expiry_option_24h").assertIsDisplayed()
      val option24h = if (lang == AppLanguage.ARABIC) "24 ساعة" else "24 hours"
      val closeLabel = if (lang == AppLanguage.ARABIC) "إغلاق" else "Close"
      assertNodesWithTextUseFont(option24h, expectedFont, "$label/ExpiryDialogOption")
      assertNodesWithTextUseFont(closeLabel, expectedFont, "$label/ExpiryDialogClose")
      composeRule.onNodeWithText(closeLabel).performClick()
      composeRule.waitForIdle()

      // Safety Number AlertDialog
      composeRule.onNodeWithTag("conversation_more_button").performClick()
      composeRule.waitForIdle()
      composeRule.onNodeWithTag("menu_safety_number").performClick()
      composeRule.waitForIdle()
      composeRule.onNodeWithTag("safety_number_dialog").assertIsDisplayed()
      val safetyTitle = if (lang == AppLanguage.ARABIC) "رقم الأمان" else "Safety Number"
      assertNodesWithTextUseFont(safetyTitle, expectedFont, "$label/SafetyDialogTitle")
      composeRule.onNodeWithText(closeLabel).performClick()
      composeRule.waitForIdle()

      // 3. Settings screen + Delete Account AlertDialog
      activeSurface = "settings"
      composeRule.waitForIdle()
      assertEquals(expectedFont, rootLocalTextStyleFont)
      assertAllRenderedTextNodesUseFont(expectedFont, "$label/SettingsTab")

      composeRule.onNodeWithTag("settings_delete_account_button").performScrollTo().performClick()
      composeRule.waitForIdle()
      val deleteDialogTitle =
        if (lang == AppLanguage.ARABIC) "حذف الحساب نهائياً؟" else "Permanently Delete Account?"
      val deleteConfirmButton =
        if (lang == AppLanguage.ARABIC) "حذف نهائي" else "Delete Permanently"
      assertNodesWithTextUseFont(deleteDialogTitle, expectedFont, "$label/DeleteDialogTitle")
      assertNodesWithTextUseFont(deleteConfirmButton, expectedFont, "$label/DeleteDialogButton")
      val cancelLabel = if (lang == AppLanguage.ARABIC) "إلغاء" else "Cancel"
      composeRule.onNodeWithText(cancelLabel).performClick()
      composeRule.waitForIdle()
    }
  }

  @Test
  fun `MainActivity window decorView and Theme_AmKa inherit Cairo in both default English and Arabic configs`() {
    val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
    val activity = controller.get()

    val decorTheme = activity.window.decorView.context.theme
    val fontAttr = TypedValue()
    val textAppearanceAttr = TypedValue()
    assertTrue(decorTheme.resolveAttribute(android.R.attr.fontFamily, fontAttr, true))
    assertEquals(R.font.cairo, fontAttr.resourceId)
    assertTrue(decorTheme.resolveAttribute(android.R.attr.textAppearance, textAppearanceAttr, true))
    assertEquals(R.style.TextAppearance_AmKa, textAppearanceAttr.resourceId)

    // Verify Arabic XML theme also resolves Cairo on decorView context
    val baseContext = ApplicationProvider.getApplicationContext<android.content.Context>()
    val arConfig =
      Configuration(baseContext.resources.configuration).apply {
        setLocale(Locale.forLanguageTag("ar"))
      }
    val arContext = baseContext.createConfigurationContext(arConfig)
    arContext.setTheme(R.style.Theme_AmKa)
    val arFontAttr = TypedValue()
    assertTrue(arContext.theme.resolveAttribute(android.R.attr.fontFamily, arFontAttr, true))
    assertEquals(R.font.cairo, arFontAttr.resourceId)

    controller.pause().stop().destroy()
  }
}
