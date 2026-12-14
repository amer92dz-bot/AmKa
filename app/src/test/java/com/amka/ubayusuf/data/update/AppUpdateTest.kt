package com.amka.ubayusuf.data.update

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.BuildConfig
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.shell.MainShellScreen
import com.amka.ubayusuf.ui.shell.SettingsTab
import com.amka.ubayusuf.ui.theme.AmKaTheme
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AppUpdateTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `version comparison treats strictly higher positive remote versionCode as newer`() {
    assertTrue(AppUpdatePolicy.isNewerVersion(remoteVersionCode = 2, installedVersionCode = 1))
    assertTrue(AppUpdatePolicy.isNewerVersion(remoteVersionCode = 10, installedVersionCode = 3))

    assertFalse(AppUpdatePolicy.isNewerVersion(remoteVersionCode = 1, installedVersionCode = 1))
    assertFalse(AppUpdatePolicy.isNewerVersion(remoteVersionCode = 1, installedVersionCode = 2))
    assertFalse(AppUpdatePolicy.isNewerVersion(remoteVersionCode = 0, installedVersionCode = 0))
    assertFalse(AppUpdatePolicy.isNewerVersion(remoteVersionCode = -5, installedVersionCode = 1))
  }

  @Test
  fun `metadata validator enforces https URL, sha256 regex, and positive numeric bounds`() {
    val validSha = "0123456789abcdef".repeat(4)

    val valid =
      AppUpdatePolicy.validateRawFields(
        versionCode = 2L,
        versionName = "1.1.0",
        downloadUrl = "https://github.com/example/amka/releases/download/v1.1.0/amka.apk",
        sha256 = validSha,
        sizeBytes = 12_345_678L,
        changelog = "Fixed sync bug.",
      )
    assertTrue(valid is UpdateMetadataValidationResult.Valid)
    val meta = (valid as UpdateMetadataValidationResult.Valid).metadata
    assertEquals(2, meta.versionCode)
    assertEquals("1.1.0", meta.versionName)
    assertEquals("Fixed sync bug.", meta.changelog)

    val blankChangelog =
      AppUpdatePolicy.validateRawFields(
        versionCode = 3L,
        versionName = "1.2.0",
        downloadUrl = "https://example.com/amka.apk",
        sha256 = validSha,
        sizeBytes = 100L,
        changelog = "   ",
      )
    assertTrue(blankChangelog is UpdateMetadataValidationResult.Valid)
    assertNull((blankChangelog as UpdateMetadataValidationResult.Valid).metadata.changelog)

    // Non-HTTPS URL rejected
    assertTrue(
      AppUpdatePolicy.validateRawFields(
        versionCode = 2L,
        versionName = "1.1.0",
        downloadUrl = "http://example.com/amka.apk",
        sha256 = validSha,
        sizeBytes = 100L,
        changelog = null,
      ) is UpdateMetadataValidationResult.Invalid
    )

    // URL > 500 chars rejected
    assertTrue(
      AppUpdatePolicy.validateRawFields(
        versionCode = 2L,
        versionName = "1.1.0",
        downloadUrl = "https://example.com/" + "a".repeat(500),
        sha256 = validSha,
        sizeBytes = 100L,
        changelog = null,
      ) is UpdateMetadataValidationResult.Invalid
    )

    // Invalid SHA-256 formats (uppercase, wrong length, non-hex) rejected
    for (badSha in listOf(validSha.uppercase(), "abcd", "z".repeat(64), null)) {
      assertTrue(
        AppUpdatePolicy.validateRawFields(
          versionCode = 2L,
          versionName = "1.1.0",
          downloadUrl = "https://example.com/amka.apk",
          sha256 = badSha,
          sizeBytes = 100L,
          changelog = null,
        ) is UpdateMetadataValidationResult.Invalid
      )
    }

    // Invalid versionCode / sizeBytes / blank versionName rejected
    assertTrue(
      AppUpdatePolicy.validateRawFields(
        versionCode = 0L,
        versionName = "1.1.0",
        downloadUrl = "https://example.com/amka.apk",
        sha256 = validSha,
        sizeBytes = 100L,
        changelog = null,
      ) is UpdateMetadataValidationResult.Invalid
    )
    assertTrue(
      AppUpdatePolicy.validateRawFields(
        versionCode = 2L,
        versionName = "1.1.0",
        downloadUrl = "https://example.com/amka.apk",
        sha256 = validSha,
        sizeBytes = 0L,
        changelog = null,
      ) is UpdateMetadataValidationResult.Invalid
    )
    assertTrue(
      AppUpdatePolicy.validateRawFields(
        versionCode = 2L,
        versionName = "   ",
        downloadUrl = "https://example.com/amka.apk",
        sha256 = validSha,
        sizeBytes = 100L,
        changelog = null,
      ) is UpdateMetadataValidationResult.Invalid
    )
  }

  @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
  @Test
  fun `throttle and snooze policy block auto-checks within 24h, allow manual bypass, and persist in app DataStore`() =
    runBlocking {
      val dayMs = AppUpdatePolicy.UPDATE_CHECK_INTERVAL_MS
      val t0 = 1_700_000_000_000L

      // Auto-check throttle
      assertTrue(AppUpdatePolicy.shouldRunCheck(nowMs = t0, lastCheckAtMs = 0L, manual = false))
      assertFalse(AppUpdatePolicy.shouldRunCheck(nowMs = t0 + 3_600_000L, lastCheckAtMs = t0, manual = false))
      assertFalse(AppUpdatePolicy.shouldRunCheck(nowMs = t0 + dayMs - 1L, lastCheckAtMs = t0, manual = false))
      assertTrue(AppUpdatePolicy.shouldRunCheck(nowMs = t0 + dayMs, lastCheckAtMs = t0, manual = false))
      // Manual always bypasses throttle
      assertTrue(AppUpdatePolicy.shouldRunCheck(nowMs = t0 + 1000L, lastCheckAtMs = t0, manual = true))

      // Snooze per versionCode for 24h
      assertTrue(
        AppUpdatePolicy.isVersionSnoozed(
          versionCode = 5,
          snoozedVersionCode = 5,
          snoozedAtMs = t0,
          nowMs = t0 + 60_000L,
        )
      )
      // Newer versionCode bypasses prior snooze
      assertFalse(
        AppUpdatePolicy.isVersionSnoozed(
          versionCode = 6,
          snoozedVersionCode = 5,
          snoozedAtMs = t0,
          nowMs = t0 + 60_000L,
        )
      )
      // Snooze expires after 24h
      assertFalse(
        AppUpdatePolicy.isVersionSnoozed(
          versionCode = 5,
          snoozedVersionCode = 5,
          snoozedAtMs = t0,
          nowMs = t0 + dayMs,
        )
      )

      // Persistence in app-level DataStore survives clearUserSecurityData
      val context = ApplicationProvider.getApplicationContext<Context>()
      val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher())
      val dataStore =
        PreferenceDataStoreFactory.create(
          scope = scope,
          produceFile = { context.filesDir.resolve("update_prefs_${System.nanoTime()}.preferences_pb") },
        )
      val repo = UserPreferencesRepository(dataStore)
      repo.recordUpdateCheck(t0)
      repo.snoozeUpdateVersion(versionCode = 5, timestampMs = t0 + 100L)
      repo.clearUserSecurityData("some_uid")

      val prefs = repo.preferences.first()
      assertEquals(t0, prefs.lastUpdateCheckAtMs)
      assertEquals(5, prefs.snoozedUpdateVersionCode)
      assertEquals(t0 + 100L, prefs.snoozedUpdateAtMs)
    }

  @Test
  fun `sha256 file verifier accepts valid file and deletes file on mismatch`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val dir = File(context.cacheDir, "update_sha_test_${System.nanoTime()}").apply { mkdirs() }
    val payload = "mock-apk-binary-payload-v2".toByteArray()
    val expectedHash = AppUpdatePolicy.sha256Hex(payload)

    val validFile = File(dir, "valid.apk").apply { writeBytes(payload) }
    assertTrue(AppUpdatePolicy.verifyFileSha256OrDelete(validFile, expectedHash))
    assertTrue(validFile.exists())

    val tamperedFile = File(dir, "tampered.apk").apply { writeBytes("corrupted-apk".toByteArray()) }
    assertFalse(AppUpdatePolicy.verifyFileSha256OrDelete(tamperedFile, expectedHash))
    assertFalse(tamperedFile.exists())

    dir.deleteRecursively()
  }

  @Test
  fun `update dialog displays newer version changelog and Later button snoozes it`() {
    val updateMeta =
      AppUpdateMetadata(
        versionCode = BuildConfig.VERSION_CODE + 1,
        versionName = "2.0.0",
        downloadUrl = "https://github.com/example/amka/releases/download/v2.0.0/amka.apk",
        sha256 = "b".repeat(64),
        sizeBytes = 15_728_640L,
        changelog = "• End-to-end encrypted media improvements\n• Faster sync",
      )
    val adminProfile =
      UserProfileDoc(
        uid = "u1",
        firstName = "Uba",
        lastName = "Yusuf",
        username = "ubayusuf",
        status = UserProfileDoc.STATUS_APPROVED,
      )

    var dialogVisible by mutableStateOf(true)
    var snoozedCount = 0

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          MainShellScreen(
            profile = adminProfile,
            isAdmin = false,
            activeDeviceId = "dev_1",
            keyVersion = 1L,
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
            updateInstallState = AppUpdateInstallState.Available(updateMeta),
            showUpdateDialog = dialogVisible,
            onSnoozeUpdate = {
              snoozedCount++
              dialogVisible = false
            },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("update_dialog_title").assertIsDisplayed()
    composeRule.onNodeWithTag("update_dialog_changelog").assertIsDisplayed()
    composeRule.onNodeWithTag("update_dialog_confirm_button").assertIsDisplayed()

    composeRule.onNodeWithTag("update_dialog_later_button").performClick()
    composeRule.waitForIdle()

    assertEquals(1, snoozedCount)
    composeRule.onNodeWithTag("update_dialog_title").assertDoesNotExist()
  }

  @Test
  fun `SettingsTab renders App Version and triggers Check for Updates`() {
    val profile =
      UserProfileDoc(
        uid = "u1",
        firstName = "Uba",
        lastName = "Yusuf",
        username = "ubayusuf",
        status = UserProfileDoc.STATUS_APPROVED,
      )
    var checkState by mutableStateOf<AppUpdateInstallState>(AppUpdateInstallState.Idle)
    var manualChecks = 0

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          SettingsTab(
            profile = profile,
            isAdmin = false,
            activeDeviceId = "dev_1",
            keyVersion = 1L,
            themeMode = ThemeMode.LIGHT,
            language = AppLanguage.ENGLISH,
            isBusy = false,
            onSelectTheme = {},
            onSelectLanguage = {},
            onUpdatePrivacy = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
            updateInstallState = checkState,
            onCheckForUpdates = {
              manualChecks++
              checkState = AppUpdateInstallState.UpToDate
            },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_app_update_card").performScrollTo().assertIsDisplayed()
    composeRule
      .onNodeWithTag("settings_app_version_text")
      .assertTextContains("${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")

    composeRule.onNodeWithTag("settings_check_updates_button").performScrollTo().performClick()
    composeRule.waitForIdle()

    assertEquals(1, manualChecks)
    composeRule.onNodeWithTag("settings_update_status_text").assertIsDisplayed()
    composeRule.onNodeWithText("You are on the latest version.").assertIsDisplayed()
  }
}
