package com.amka.ubayusuf.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.local.ConversationEntity
import com.amka.ubayusuf.data.local.MessageEntity
import com.amka.ubayusuf.ui.chat.ConversationScreen
import com.amka.ubayusuf.ui.chat.PendingAttachmentPreview
import com.amka.ubayusuf.ui.theme.AmKaTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AmKaAttachmentUiRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `attachment button offers Image and Document, displays selected preview card, and sends or removes cleanly`() {
    var pendingAttachment by mutableStateOf<PendingAttachmentPreview?>(null)
    var clearCount = 0
    var sentCaption: String? = null
    var activeLanguage by mutableStateOf(AppLanguage.ENGLISH)

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = activeLanguage) { locale ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = locale.isArabic) {
          ConversationScreen(
            selfUid = "alice",
            peerName = "Amina",
            conversation =
              ConversationEntity(
                conversationId = "alice_bob",
                peerUid = "bob",
                peerNameSnapshot = "Amina",
              ),
            messages = emptyList(),
            safetyNumberInfo = null,
            isBusy = false,
            errorMessage = null,
            onBack = {},
            onSendMessage = { sentCaption = it },
            onSelectExpiryMs = {},
            onOpenSafetyDialog = {},
            onAcceptOrVerifyIdentity = {},
            onClearFeedback = {},
            pendingAttachment = pendingAttachment,
            onClearPendingAttachment = {
              clearCount++
              pendingAttachment = null
            },
          )
        }
      }
    }

    composeRule.waitForIdle()
    // 1. Attachment icon is visible next to composer and opens Image / Document menu
    composeRule.onNodeWithTag("attach_file_button").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("attachment_picker_menu").assertIsDisplayed()
    composeRule.onNodeWithTag("attach_option_image").assertIsDisplayed()
    composeRule.onNodeWithText("Image").assertIsDisplayed()
    composeRule.onNodeWithTag("attach_option_document").assertIsDisplayed()
    composeRule.onNodeWithText("Document").assertIsDisplayed()

    // Dismiss menu by toggling Arabic and verify Arabic labels in menu too
    activeLanguage = AppLanguage.ARABIC
    composeRule.waitForIdle()
    composeRule.onNodeWithText("صورة").assertIsDisplayed()
    composeRule.onNodeWithText("مستند").assertIsDisplayed()

    // Switch back to English and simulate selecting a fake document
    activeLanguage = AppLanguage.ENGLISH
    pendingAttachment =
      PendingAttachmentPreview(
        fileName = "family_itinerary.pdf",
        mimeType = "application/pdf",
        sizeBytes = 1_572_864L, // 1.50 MB
        isImage = false,
      )
    composeRule.waitForIdle()

    // 2. Preview card displays file name, formatted size, and enables Send button
    composeRule.onNodeWithTag("attachment_preview_card").assertIsDisplayed()
    composeRule.onNodeWithText("family_itinerary.pdf").assertIsDisplayed()
    composeRule.onNodeWithText("1.50 MB").assertIsDisplayed()
    composeRule.onNodeWithTag("send_message_button").assertIsEnabled()

    // 3. Remove button clears preview cleanly
    composeRule.onNodeWithTag("attachment_preview_remove").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    assertEquals(1, clearCount)
    composeRule.onNodeWithTag("attachment_preview_card").assertDoesNotExist()

    // 4. Selecting fake image shows preview and tapping Send invokes onSendMessage even with blank draft
    pendingAttachment =
      PendingAttachmentPreview(
        fileName = "eid_photo.jpg",
        mimeType = "image/jpeg",
        sizeBytes = 640_000L,
        isImage = true,
      )
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("attachment_preview_card").assertIsDisplayed()
    composeRule.onNodeWithText("eid_photo.jpg").assertIsDisplayed()
    composeRule.onNodeWithTag("send_message_button").performClick()
    composeRule.waitForIdle()
    assertEquals("", sentCaption)
  }

  @Test
  fun `conversation bubbles render image preview and clickable document card`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val tmpDir = File(context.filesDir, "test_media").apply { mkdirs() }
    val fakeDoc = File(tmpDir, "passport_scan.pdf").apply { writeBytes(ByteArray(2048) { 42 }) }
    val fakeImg = File(tmpDir, "family_pic.png").apply { writeBytes(byteArrayOf(1, 2, 3, 4)) }

    var openedPath: String? = null
    var openedMime: String? = null

    try {
      val docMsg =
        MessageEntity(
          messageId = "msg_doc",
          conversationId = "alice_bob",
          senderUid = "bob",
          recipientUid = "alice",
          bodyText = "Here is the PDF",
          mediaType = "application/pdf",
          localMediaPath = fakeDoc.absolutePath,
          deliveryStatus = MessageEntity.STATUS_DELIVERED,
          sentAtMs = 1_700_000_000_000L,
          expiresAtMs = 1_800_000_000_000L,
        )
      val imgMsg =
        MessageEntity(
          messageId = "msg_img",
          conversationId = "alice_bob",
          senderUid = "alice",
          recipientUid = "bob",
          bodyText = "",
          mediaType = "image/png",
          localMediaPath = fakeImg.absolutePath,
          deliveryStatus = MessageEntity.STATUS_READ,
          sentAtMs = 1_700_000_010_000L,
          expiresAtMs = 1_800_000_000_000L,
        )

      composeRule.setContent {
        LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
          AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
            ConversationScreen(
              selfUid = "alice",
              peerName = "Amina",
              conversation =
                ConversationEntity(
                  conversationId = "alice_bob",
                  peerUid = "bob",
                  peerNameSnapshot = "Amina",
                ),
              messages = listOf(docMsg, imgMsg),
              safetyNumberInfo = null,
              isBusy = false,
              errorMessage = null,
              onBack = {},
              onSendMessage = {},
              onSelectExpiryMs = {},
              onOpenSafetyDialog = {},
              onAcceptOrVerifyIdentity = {},
              onClearFeedback = {},
              onOpenDocument = { path, mime ->
                openedPath = path
                openedMime = mime
              },
            )
          }
        }
      }

      composeRule.waitForIdle()
      composeRule.onNodeWithTag("message_document_msg_doc").assertIsDisplayed().performClick()
      assertEquals(fakeDoc.absolutePath, openedPath)
      assertEquals("application/pdf", openedMime)
      composeRule.onNodeWithText("passport_scan.pdf").assertIsDisplayed()
      composeRule.onNodeWithText("Here is the PDF").assertIsDisplayed()
      assertTrue(fakeImg.exists())
      composeRule.onNodeWithTag("message_image_msg_img").assertIsDisplayed()
    } finally {
      tmpDir.deleteRecursively()
    }
  }
}
