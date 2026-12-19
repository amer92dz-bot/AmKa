package com.amka.ubayusuf.ui

import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.remote.SecurityAlertDoc
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.auth.AuthScreen
import com.amka.ubayusuf.ui.gate.GateScreenKind
import com.amka.ubayusuf.ui.gate.GateStatusScreen
import com.amka.ubayusuf.ui.shell.MainShellScreen
import com.amka.ubayusuf.ui.theme.AmKaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AmKaUiFoundationRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `localized provider sets RTL for Arabic and AuthScreen validates email and register mode`() {
    var capturedDirection: LayoutDirection? = null

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) { localeState ->
        capturedDirection = LocalLayoutDirection.current
        AmKaTheme(themeMode = ThemeMode.DARK, isArabic = localeState.isArabic) {
          AuthScreen(
            isFirebaseConfigured = false,
            isBusy = false,
            errorMessage = null,
            statusMessage = null,
            currentTheme = ThemeMode.DARK,
            currentLanguage = AppLanguage.ARABIC,
            onSelectTheme = {},
            onSelectLanguage = {},
            onSignInEmail = { _, _ -> },
            onRegisterEmail = { _, _, _, _, _, _ -> },
            onSignInGoogle = {},
            onForgotPassword = {},
            onClearFeedback = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, capturedDirection)
    composeRule.onNodeWithTag("spark_pending_banner").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("auth_tab_register").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("auth_first_name_input").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("auth_username_input").performScrollTo().assertIsDisplayed()

    composeRule.onNodeWithTag("auth_email_input").performScrollTo().performTextInput("not-an-email")
    composeRule.onNodeWithTag("auth_submit_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("auth_error_banner").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `main shell shows Admin tab only to owner admin and displays Settings actions`() {
    val sampleAdmin =
      UserProfileDoc(
        uid = "admin_1",
        firstName = "Karim",
        lastName = "Family",
        status = UserProfileDoc.STATUS_APPROVED,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          MainShellScreen(
            profile = sampleAdmin,
            isAdmin = true,
            activeDeviceId = "and_device_01",
            keyVersion = 2L,
            unackedAlerts = emptyList(),
            isLocalVaultReady = true,
            familyOverviews = emptyList(),
            adminDirectory = emptyList(),
            themeMode = ThemeMode.LIGHT,
            language = AppLanguage.ENGLISH,
            isBusy = false,
            errorMessage = null,
            statusMessage = null,
            onAcknowledgeAlert = {},
            onSelectTheme = {},
            onSelectLanguage = {},
            onUpdatePrivacy = { _, _ -> },
            onAdminUpdateStatus = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
            onClearFeedback = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_family").assertDoesNotExist()
    composeRule.onNodeWithText("Family").assertDoesNotExist()
    composeRule.onNodeWithTag("vault_ready_chip").assertDoesNotExist()
    composeRule.onNodeWithText("Local Encrypted Vault Ready").assertDoesNotExist()
    composeRule.onNodeWithTag("nav_chats").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_admin").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("admin_privacy_notice").assertIsDisplayed()

    composeRule.onNodeWithTag("nav_settings").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Sign Out").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("settings_delete_account_button").assertDoesNotExist()
  }

  @Test
  fun `main shell hides Admin tab and allows non-admin delete account dialog`() {
    val member =
      UserProfileDoc(
        uid = "member_2",
        firstName = "Layla",
        lastName = "Family",
        status = UserProfileDoc.STATUS_APPROVED,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.SYSTEM, isArabic = false) {
          MainShellScreen(
            profile = member,
            isAdmin = false,
            activeDeviceId = "and_device_02",
            keyVersion = 1L,
            unackedAlerts = emptyList(),
            isLocalVaultReady = true,
            familyOverviews = emptyList(),
            adminDirectory = emptyList(),
            themeMode = ThemeMode.SYSTEM,
            language = AppLanguage.ENGLISH,
            isBusy = false,
            errorMessage = null,
            statusMessage = null,
            onAcknowledgeAlert = {},
            onSelectTheme = {},
            onSelectLanguage = {},
            onUpdatePrivacy = { _, _ -> },
            onAdminUpdateStatus = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
            onClearFeedback = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("nav_family").assertDoesNotExist()
    composeRule.onNodeWithTag("nav_admin").assertDoesNotExist()
    composeRule.onNodeWithTag("nav_chats").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_settings").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_delete_account_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_confirm_delete_button").assertIsDisplayed()
  }

  @Test
  fun `gate status screen renders DeviceSuperseded reclaim and sign out controls`() {
    var reclaimClicked = false
    var signOutClicked = false

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          GateStatusScreen(
            kind = GateScreenKind.SUPERSEDED,
            memberName = "Tariq Karim",
            bindingSeq = 3L,
            onPrimaryAction = { reclaimClicked = true },
            onSignOut = { signOutClicked = true },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("gate_reclaim_device_button").performClick()
    composeRule.onNodeWithTag("gate_sign_out_button").performClick()
    composeRule.waitForIdle()
    assertTrue(reclaimClicked)
    assertTrue(signOutClicked)
  }

  @Test
  fun `main shell never renders new device sign-in alert banner even when alerts exist`() {
    val member =
      UserProfileDoc(
        uid = "member_alert_1",
        firstName = "Omar",
        lastName = "Family",
        status = UserProfileDoc.STATUS_APPROVED,
      )
    val alert =
      SecurityAlertDoc(
        id = "alert_2",
        type = "new_device_login",
        bindingSeq = 2L,
        newDeviceId = "dev_2",
        newDeviceLabel = "Pixel 9",
        acknowledged = false,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          MainShellScreen(
            profile = member,
            isAdmin = false,
            activeDeviceId = "dev_2",
            keyVersion = 2L,
            unackedAlerts = listOf(alert),
            isLocalVaultReady = true,
            familyOverviews = emptyList(),
            adminDirectory = emptyList(),
            themeMode = ThemeMode.LIGHT,
            language = AppLanguage.ENGLISH,
            isBusy = false,
            errorMessage = null,
            statusMessage = null,
            onAcknowledgeAlert = {},
            onSelectTheme = {},
            onSelectLanguage = {},
            onUpdatePrivacy = { _, _ -> },
            onAdminUpdateStatus = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
            onClearFeedback = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("new_device_alert_banner").assertDoesNotExist()
    composeRule.onNodeWithTag("ack_alert_button").assertDoesNotExist()
    composeRule.onNodeWithText("New Device Sign-In Detected", substring = true).assertDoesNotExist()
    composeRule.onNodeWithText("Acknowledge").assertDoesNotExist()
    composeRule.onNodeWithTag("nav_chats").assertIsDisplayed()
  }

  @Test
  fun `gate status screen never renders new device sign-in alert banner even when alerts exist`() {
    val alert =
      SecurityAlertDoc(
        id = "alert_3",
        type = "new_device_login",
        bindingSeq = 3L,
        newDeviceId = "dev_3",
        newDeviceLabel = "Pixel 9",
        acknowledged = false,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          GateStatusScreen(
            kind = GateScreenKind.PENDING,
            memberName = "Omar Family",
            unackedAlerts = listOf(alert),
            onSignOut = {},
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("new_device_alert_banner").assertDoesNotExist()
    composeRule.onNodeWithTag("ack_alert_button").assertDoesNotExist()
    composeRule.onNodeWithText("New Device Sign-In Detected", substring = true).assertDoesNotExist()
    composeRule.onNodeWithText("Acknowledge").assertDoesNotExist()
    composeRule.onNodeWithTag("gate_status_card").assertIsDisplayed()
  }
}
