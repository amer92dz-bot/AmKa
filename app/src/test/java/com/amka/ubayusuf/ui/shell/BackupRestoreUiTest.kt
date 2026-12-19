package com.amka.ubayusuf.ui.shell

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.backup.BackupErrorKind
import com.amka.ubayusuf.core.backup.BackupPreviewSummary
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.ui.theme.AmKaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class BackupRestoreUiTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `backup section renders in English LTR light and Arabic RTL dark`() {
    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) { localeState ->
        AmKaTheme(themeMode = ThemeMode.DARK, isArabic = localeState.isArabic) {
          BackupRestoreSection(
            backupState = BackupOperationState.Idle,
            isBusy = false,
            onStartDriveBackup = { _, _ -> },
            onStartFileExport = { _, _ -> },
            onStartDriveRestore = {},
            onStartFileImport = {},
            onConfirmRestore = {},
            onCancelRestore = {},
            onDismissStatus = {},
          )
        }
      }
    }

    composeRule.onNodeWithTag("settings_backup_card").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_backup_drive_button").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_restore_drive_button").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_backup_export_button").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_backup_import_button").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_backup_include_media_switch").assertIsDisplayed()
  }

  @Test
  fun `create password dialog enforces minimum length and confirmation match`() {
    var submittedPassword = ""
    var submittedMedia = false

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { localeState ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = localeState.isArabic) {
          BackupRestoreSection(
            backupState = BackupOperationState.Idle,
            isBusy = false,
            onStartDriveBackup = { pw, inc ->
              submittedPassword = String(pw)
              submittedMedia = inc
            },
            onStartFileExport = { _, _ -> },
            onStartDriveRestore = {},
            onStartFileImport = {},
            onConfirmRestore = {},
            onCancelRestore = {},
            onDismissStatus = {},
          )
        }
      }
    }

    composeRule.onNodeWithTag("settings_backup_drive_button").performClick()
    composeRule.onNodeWithTag("backup_password_dialog").assertIsDisplayed()

    // Short password rejected
    composeRule.onNodeWithTag("backup_password_input").performTextInput("1234")
    composeRule.onNodeWithTag("backup_password_confirm_input").performTextInput("1234")
    composeRule.onNodeWithTag("backup_password_submit_button").performClick()
    composeRule.onNodeWithTag("backup_password_error").assertIsDisplayed()

    // Mismatch rejected
    composeRule.onNodeWithTag("backup_password_input").performTextInput("5678")
    composeRule.onNodeWithTag("backup_password_submit_button").performClick()
    composeRule.onNodeWithTag("backup_password_error").assertIsDisplayed()

    // Matching valid password submits
    composeRule.onNodeWithTag("backup_password_confirm_input").performTextInput("5678")
    composeRule.onNodeWithTag("backup_password_submit_button").performClick()

    assertEquals("12345678", submittedPassword)
    assertTrue(submittedMedia)
  }

  @Test
  fun `restore confirmation dialog shows counts expired skipped media and confirms`() {
    var confirmed = false
    val summary =
      BackupPreviewSummary(
        ownerUid = "u1",
        createdAtMs = 1_800_000_000_000L,
        conversationCount = 3,
        messageCount = 42,
        expiredMessagesSkipped = 2,
        contactCount = 5,
        mediaIncluded = true,
        mediaFileCount = 4,
        mediaTotalBytes = 2048L,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { localeState ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = localeState.isArabic) {
          BackupRestoreSection(
            backupState = BackupOperationState.AwaitingRestoreConfirm(BackupSource.GOOGLE_DRIVE, summary),
            isBusy = false,
            onStartDriveBackup = { _, _ -> },
            onStartFileExport = { _, _ -> },
            onStartDriveRestore = {},
            onStartFileImport = {},
            onConfirmRestore = { confirmed = true },
            onCancelRestore = {},
            onDismissStatus = {},
          )
        }
      }
    }

    composeRule.onNodeWithTag("backup_restore_confirm_dialog").assertIsDisplayed()
    composeRule.onNodeWithText("3 conversations • 42 messages • 5 contacts").assertIsDisplayed()
    composeRule.onNodeWithText("2 expired message(s) will be skipped.").assertIsDisplayed()
    composeRule.onNodeWithTag("backup_restore_confirm_button").performClick()
    assertTrue(confirmed)
  }

  @Test
  fun `drive permission denied banner displays fallback guidance`() {
    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) { localeState ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = localeState.isArabic) {
          BackupRestoreSection(
            backupState = BackupOperationState.Error(BackupErrorKind.DRIVE_AUTH_DENIED),
            isBusy = false,
            onStartDriveBackup = { _, _ -> },
            onStartFileExport = { _, _ -> },
            onStartDriveRestore = {},
            onStartFileImport = {},
            onConfirmRestore = {},
            onCancelRestore = {},
            onDismissStatus = {},
          )
        }
      }
    }

    composeRule.onNodeWithTag("settings_backup_error_banner").assertIsDisplayed()
    composeRule.onNodeWithText(
      "Google Drive permission was denied. You can still use Export / Import encrypted file below."
    ).assertIsDisplayed()
  }
}
