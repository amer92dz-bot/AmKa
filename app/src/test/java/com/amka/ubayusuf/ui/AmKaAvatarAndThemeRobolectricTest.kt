package com.amka.ubayusuf.ui

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import coil.Coil
import coil.ImageLoader
import coil.decode.DataSource
import coil.intercept.Interceptor
import coil.request.ErrorResult
import coil.request.SuccessResult
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.auth.AuthScreen
import com.amka.ubayusuf.ui.components.AmKaAvatar
import com.amka.ubayusuf.ui.components.resolveAvatarColorPair
import com.amka.ubayusuf.ui.components.resolveAvatarInitial
import com.amka.ubayusuf.ui.gate.GateScreenKind
import com.amka.ubayusuf.ui.gate.GateStatusScreen
import com.amka.ubayusuf.ui.shell.SettingsTab
import com.amka.ubayusuf.ui.theme.AmKaTheme
import com.amka.ubayusuf.ui.theme.CairoFontFamily
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AmKaAvatarAndThemeRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  @After
  fun tearDown() {
    Coil.reset()
  }

  @Test
  fun `MaterialTheme typography inside AmKaTheme resolves Cairo for both Arabic and English`() {
    var arabicTypo: Typography? = null
    var englishTypo: Typography? = null

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) {
        AmKaTheme(themeMode = ThemeMode.LIGHT) {
          arabicTypo = MaterialTheme.typography
        }
      }
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT) {
          englishTypo = MaterialTheme.typography
        }
      }
    }

    composeRule.waitForIdle()
    val ar = requireNotNull(arabicTypo)
    val en = requireNotNull(englishTypo)
    assertEquals(CairoFontFamily, ar.headlineLarge.fontFamily)
    assertEquals(CairoFontFamily, ar.titleLarge.fontFamily)
    assertEquals(CairoFontFamily, ar.bodyLarge.fontFamily)
    assertEquals(CairoFontFamily, ar.labelLarge.fontFamily)

    assertEquals(CairoFontFamily, en.headlineLarge.fontFamily)
    assertEquals(CairoFontFamily, en.titleLarge.fontFamily)
    assertEquals(CairoFontFamily, en.bodyLarge.fontFamily)
    assertEquals(CairoFontFamily, en.labelLarge.fontFamily)
  }

  @Test
  fun `non-conversation screens render with theme typography across Arabic RTL and English LTR`() {
    var activeScreen by mutableStateOf("auth")
    var authDirection: LayoutDirection? = null
    var authBodyFont: Any? = null
    var settingsDirection: LayoutDirection? = null
    var settingsBodyFont: Any? = null
    var gateDirection: LayoutDirection? = null
    var gateBodyFont: Any? = null

    val sampleProfile =
      UserProfileDoc(
        uid = "member_99",
        firstName = "سارة",
        lastName = "يوسف",
        photoUrl = null,
        status = UserProfileDoc.STATUS_APPROVED,
      )

    composeRule.setContent {
      when (activeScreen) {
        "auth" -> {
          LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) {
            AmKaTheme(themeMode = ThemeMode.DARK) {
              authDirection = LocalLayoutDirection.current
              authBodyFont = MaterialTheme.typography.bodyLarge.fontFamily
              AuthScreen(
                isFirebaseConfigured = true,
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
        "settings" -> {
          LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
            AmKaTheme(themeMode = ThemeMode.LIGHT) {
              settingsDirection = LocalLayoutDirection.current
              settingsBodyFont = MaterialTheme.typography.bodyLarge.fontFamily
              SettingsTab(
                profile = sampleProfile,
                isAdmin = false,
                activeDeviceId = "dev_1",
                keyVersion = 3L,
                themeMode = ThemeMode.LIGHT,
                language = AppLanguage.ENGLISH,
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
        else -> {
          LocalizedLayoutProvider(appLanguage = AppLanguage.ARABIC) {
            AmKaTheme(themeMode = ThemeMode.LIGHT) {
              gateDirection = LocalLayoutDirection.current
              gateBodyFont = MaterialTheme.typography.bodyLarge.fontFamily
              GateStatusScreen(
                kind = GateScreenKind.PENDING,
                memberName = sampleProfile.fullName,
                onSignOut = {},
                uid = sampleProfile.uid,
                firstName = sampleProfile.firstName,
                photoUrl = sampleProfile.photoUrl,
              )
            }
          }
        }
      }
    }

    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, authDirection)
    assertEquals(CairoFontFamily, authBodyFont)
    composeRule.onNodeWithTag("auth_submit_button").performScrollTo().assertIsDisplayed()

    activeScreen = "settings"
    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Ltr, settingsDirection)
    assertEquals(CairoFontFamily, settingsBodyFont)
    composeRule.onNodeWithTag("settings_user_avatar").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithTag("amka_avatar_fallback").assertIsDisplayed()

    activeScreen = "gate"
    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, gateDirection)
    assertEquals(CairoFontFamily, gateBodyFont)
    composeRule.onNodeWithTag("gate_member_avatar").assertIsDisplayed()
    composeRule.onNodeWithTag("amka_avatar_fallback").assertIsDisplayed()
  }

  @Test
  fun `AmKaAvatar shows deterministic first-letter fallback when photoUrl is null and renders image when photoUrl succeeds`() {
    assertEquals("A", resolveAvatarInitial(firstName = "amina", displayName = "Zayd Karim"))
    assertEquals("Z", resolveAvatarInitial(firstName = "", displayName = "zayd Karim"))
    assertEquals("?", resolveAvatarInitial(firstName = "  ", displayName = ""))
    assertEquals("س", resolveAvatarInitial(firstName = "سارة", displayName = null))

    val light1 = resolveAvatarColorPair(uid = "uid_alpha", isDarkTheme = false)
    val light2 = resolveAvatarColorPair(uid = "uid_alpha", isDarkTheme = false)
    val dark = resolveAvatarColorPair(uid = "uid_alpha", isDarkTheme = true)
    assertEquals(light1, light2)
    assertNotEquals(light1.container, dark.container)

    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val testLoader =
      ImageLoader.Builder(context)
        .components {
          add(
            Interceptor { chain ->
              val data = chain.request.data.toString()
              if (data.contains("valid-avatar.png")) {
                SuccessResult(
                  drawable = ColorDrawable(Color.rgb(22, 107, 100)),
                  request = chain.request,
                  dataSource = DataSource.MEMORY,
                )
              } else {
                ErrorResult(
                  drawable = null,
                  request = chain.request,
                  throwable = IllegalStateException("Simulated image failure"),
                )
              }
            }
          )
        }
        .build()
    Coil.setImageLoader(testLoader)

    var activePhotoUrl by mutableStateOf<String?>(null)
    var activeFirstName by mutableStateOf<String?>("Layla")
    var activeTheme by mutableStateOf(ThemeMode.LIGHT)

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = activeTheme) {
          AmKaAvatar(
            uid = "uid_alpha",
            displayName = "Layla Karim",
            firstName = activeFirstName,
            photoUrl = activePhotoUrl,
            size = 48.dp,
          )
        }
      }
    }

    // 1. Null photoUrl renders deterministic circular initial fallback
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("amka_avatar_fallback").assertIsDisplayed()
    composeRule.onNodeWithText("L").assertIsDisplayed()

    // 2. Valid photoUrl renders circular loaded image via Coil ImageLoader
    activePhotoUrl = "https://example.com/valid-avatar.png"
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithTag("amka_avatar_image").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("amka_avatar_image").assertIsDisplayed()
    assertTrue(composeRule.onAllNodesWithTag("amka_avatar_fallback").fetchSemanticsNodes().isEmpty())

    // 3. Failing photoUrl falls back gracefully to displayName initial in Dark theme
    activeTheme = ThemeMode.DARK
    activeFirstName = null
    activePhotoUrl = "https://example.com/broken-avatar.png"
    composeRule.waitUntil(timeoutMillis = 5_000L) {
      composeRule.onAllNodesWithTag("amka_avatar_fallback").fetchSemanticsNodes().isNotEmpty()
    }
    composeRule.onNodeWithTag("amka_avatar_fallback").assertIsDisplayed()
    composeRule.onNodeWithText("L").assertIsDisplayed()
  }

  @Test
  fun `runtime language toggle preserves CairoFontFamily while switching RTL and LTR across screens`() {
    var activeLanguage by mutableStateOf(AppLanguage.ARABIC)
    var convFont: Any? = null
    var chatsFont: Any? = null
    var settingsFont: Any? = null
    var gateFont: Any? = null
    var activeDirection: LayoutDirection? = null
    var activeConfigLang: String? = null

    val sampleProfile =
      UserProfileDoc(
        uid = "member_toggle",
        firstName = "Amina",
        lastName = "Karim",
        photoUrl = null,
        status = UserProfileDoc.STATUS_APPROVED,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = activeLanguage) { localeState ->
        AmKaTheme(
          themeMode = ThemeMode.LIGHT,
          isArabic = localeState.isArabic,
        ) {
          activeDirection = LocalLayoutDirection.current
          activeConfigLang = androidx.compose.ui.platform.LocalConfiguration.current.locales.get(0)?.language

          androidx.compose.foundation.layout.Column {
            convFont = MaterialTheme.typography.bodyLarge.fontFamily
            com.amka.ubayusuf.ui.chat.ConversationScreen(
              selfUid = "alice",
              peerName = "Amina",
              conversation = null,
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
              modifier = androidx.compose.ui.Modifier.weight(1f),
            )
            chatsFont = MaterialTheme.typography.bodyLarge.fontFamily
            com.amka.ubayusuf.ui.chat.ChatsTab(
              isLocalVaultReady = true,
              conversations = emptyList(),
              familyOverviews = emptyList(),
              onOpenChatWithMember = { _, _ -> },
              modifier = androidx.compose.ui.Modifier.weight(1f),
            )
            settingsFont = MaterialTheme.typography.bodyLarge.fontFamily
            SettingsTab(
              profile = sampleProfile,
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
              modifier = androidx.compose.ui.Modifier.weight(1f),
            )
            gateFont = MaterialTheme.typography.bodyLarge.fontFamily
            GateStatusScreen(
              kind = GateScreenKind.PENDING,
              memberName = sampleProfile.fullName,
              onSignOut = {},
              uid = sampleProfile.uid,
              firstName = sampleProfile.firstName,
              photoUrl = sampleProfile.photoUrl,
              modifier = androidx.compose.ui.Modifier.weight(1f),
            )
          }
        }
      }
    }

    // 1. Starts in Arabic -> all four screens resolve CairoFontFamily, RTL, locale "ar"
    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, activeDirection)
    assertEquals("ar", activeConfigLang)
    assertEquals(CairoFontFamily, convFont)
    assertEquals(CairoFontFamily, chatsFont)
    assertEquals(CairoFontFamily, settingsFont)
    assertEquals(CairoFontFamily, gateFont)

    // 2. Switch at runtime to English -> all four screens keep CairoFontFamily with LTR, locale "en"
    activeLanguage = AppLanguage.ENGLISH
    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Ltr, activeDirection)
    assertEquals("en", activeConfigLang)
    assertEquals(CairoFontFamily, convFont)
    assertEquals(CairoFontFamily, chatsFont)
    assertEquals(CairoFontFamily, settingsFont)
    assertEquals(CairoFontFamily, gateFont)

    // 3. Switch back to Arabic -> all four screens resolve CairoFontFamily again
    activeLanguage = AppLanguage.ARABIC
    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, activeDirection)
    assertEquals("ar", activeConfigLang)
    assertEquals(CairoFontFamily, convFont)
    assertEquals(CairoFontFamily, chatsFont)
    assertEquals(CairoFontFamily, settingsFont)
    assertEquals(CairoFontFamily, gateFont)
  }

  @Test
  fun `MainShellScreen NavHost tabs top bar bottom bar and dialogs keep CairoFontFamily across Arabic and English at runtime`() {
    var activeLanguage by mutableStateOf(AppLanguage.ARABIC)
    val adminProfile =
      UserProfileDoc(
        uid = "admin_toggle",
        firstName = "Karim",
        lastName = "Family",
        status = UserProfileDoc.STATUS_APPROVED,
      )
    val peerOverview =
      com.amka.ubayusuf.data.remote.FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "peer_1",
            firstName = "Amina",
            lastName = "Karim",
            status = UserProfileDoc.STATUS_APPROVED,
          ),
        isOnline = true,
      )

    var shellBodyFont: Any? = null
    var shellLabelFont: Any? = null
    var shellLayoutDir: LayoutDirection? = null

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = activeLanguage) { localeState ->
        AmKaTheme(
          themeMode = ThemeMode.LIGHT,
          isArabic = localeState.isArabic,
        ) {
          shellLayoutDir = LocalLayoutDirection.current
          shellBodyFont = MaterialTheme.typography.bodyLarge.fontFamily
          shellLabelFont = MaterialTheme.typography.labelLarge.fontFamily
          com.amka.ubayusuf.ui.shell.MainShellScreen(
            profile = adminProfile,
            isAdmin = true,
            activeDeviceId = "dev_1",
            keyVersion = 1L,
            unackedAlerts = emptyList(),
            isLocalVaultReady = true,
            familyOverviews = listOf(peerOverview),
            adminDirectory = listOf(adminProfile, peerOverview.profile),
            themeMode = ThemeMode.LIGHT,
            language = activeLanguage,
            isBusy = false,
            errorMessage = null,
            statusMessage = null,
            onAcknowledgeAlert = {},
            onSelectTheme = {},
            onSelectLanguage = { activeLanguage = it },
            onUpdatePrivacy = { _, _ -> },
            onAdminUpdateStatus = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
            onClearFeedback = {},
          )
        }
      }
    }

    fun renderedFontFamiliesForText(text: String): List<Any?> {
      val nodes = composeRule.onAllNodesWithText(text).fetchSemanticsNodes()
      return nodes.map { node ->
        val action = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action
        val results = mutableListOf<TextLayoutResult>()
        action?.invoke(results)
        results.firstOrNull()?.layoutInput?.style?.fontFamily
      }
    }

    // Start in Arabic: TopBar/BottomBar/ChatsTab use Arabic strings + Cairo
    composeRule.waitForIdle()
    assertEquals(LayoutDirection.Rtl, shellLayoutDir)
    assertEquals(CairoFontFamily, shellBodyFont)
    assertEquals(CairoFontFamily, shellLabelFont)
    composeRule.onNodeWithText("المحادثات").assertIsDisplayed()
    composeRule.onNodeWithTag("nav_family").assertDoesNotExist()
    composeRule.onNodeWithTag("vault_ready_chip").assertDoesNotExist()
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("AmKa"))
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("المحادثات"))
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("لا توجد محادثات بعد"))

    // Navigate to Settings while in Arabic
    composeRule.onNodeWithTag("nav_settings").assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    val arSettingsFonts = renderedFontFamiliesForText("الإعدادات")
    assertEquals(2, arSettingsFonts.size)
    assertTrue(arSettingsFonts.all { it == CairoFontFamily })

    // Click English segmented button inside SettingsTab at runtime
    composeRule.onNodeWithTag("settings_lang_english").performScrollTo().assertIsDisplayed().performClick()
    composeRule.waitForIdle()
    assertEquals(AppLanguage.ENGLISH, activeLanguage)
    assertEquals(LayoutDirection.Ltr, shellLayoutDir)
    assertEquals(CairoFontFamily, shellBodyFont)
    assertEquals(CairoFontFamily, shellLabelFont)
    val enSettingsFonts = renderedFontFamiliesForText("Settings")
    assertEquals(2, enSettingsFonts.size)
    assertTrue("Expected Cairo in Settings after switch, got $enSettingsFonts", enSettingsFonts.all { it == CairoFontFamily })
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("AmKa"))
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("Chats"))

    // Visit Admin & Chats tabs in English via NavHost (saveState/restoreState) and test New Chat sheet
    composeRule.onNodeWithTag("nav_admin").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Family Membership Gate").assertIsDisplayed()
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("Family Membership Gate"))

    composeRule.onNodeWithTag("nav_chats").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("vault_ready_chip").assertDoesNotExist()
    composeRule.onNodeWithText("No conversations yet").assertIsDisplayed()
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("No conversations yet"))

    // Switch back to Arabic via SettingsTab
    composeRule.onNodeWithTag("nav_settings").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_lang_arabic").performScrollTo().performClick()
    composeRule.waitForIdle()
    assertEquals(AppLanguage.ARABIC, activeLanguage)
    assertEquals(LayoutDirection.Rtl, shellLayoutDir)
    assertEquals(CairoFontFamily, shellBodyFont)
    assertEquals(CairoFontFamily, shellLabelFont)
    val arSettingsBackFonts = renderedFontFamiliesForText("الإعدادات")
    assertEquals(2, arSettingsBackFonts.size)
    assertTrue(arSettingsBackFonts.all { it == CairoFontFamily })
  }

  @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
  @Test
  @Config(sdk = [36], qualifiers = "ar-w412dp-h915dp-xxhdpi")
  fun `AlertDialog and UserPreferencesRepository keep CairoFontFamily when switching to English under Arabic device locale`() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val dataStoreFile = context.filesDir.resolve("test_lang_prefs_${System.nanoTime()}.preferences_pb")
    val testDispatcher = kotlinx.coroutines.test.UnconfinedTestDispatcher()
    val dataStoreScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + testDispatcher)
    val dataStore =
      androidx.datastore.preferences.core.PreferenceDataStoreFactory.create(
        scope = dataStoreScope,
        produceFile = { dataStoreFile },
      )
    val repo = com.amka.ubayusuf.core.preferences.UserPreferencesRepository(dataStore)

    val memberProfile =
      UserProfileDoc(
        uid = "member_dialog_test",
        firstName = "Amina",
        lastName = "Karim",
        status = UserProfileDoc.STATUS_APPROVED,
      )

    var resolvedIsRtl: Boolean? = null
    var resolvedConfigLang: String? = null
    var resolvedThemeFont: Any? = null
    var observedLanguage: AppLanguage? = null
    var clickCount = 0

    composeRule.setContent {
      val composeScope = androidx.compose.runtime.rememberCoroutineScope()
      val prefs by
        repo.preferences.collectAsState(
          initial = com.amka.ubayusuf.core.preferences.UserPreferences(),
        )
      observedLanguage = prefs.language
      LocalizedLayoutProvider(appLanguage = prefs.language) { localeState ->
        AmKaTheme(themeMode = prefs.themeMode, isArabic = localeState.isArabic) {
          resolvedIsRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
          resolvedConfigLang =
            androidx.compose.ui.platform.LocalConfiguration.current.locales.get(0)?.language
          resolvedThemeFont = MaterialTheme.typography.bodyLarge.fontFamily
          SettingsTab(
            profile = memberProfile,
            isAdmin = false,
            activeDeviceId = "dev_1",
            keyVersion = 1L,
            themeMode = prefs.themeMode,
            language = prefs.language,
            isBusy = false,
            onSelectTheme = {},
            onSelectLanguage = { lang ->
              clickCount++
              composeScope.launch { repo.setLanguage(lang) }
            },
            onUpdatePrivacy = { _, _ -> },
            onSignOut = {},
            onDeleteAccount = {},
          )
        }
      }
    }

    fun renderedFontFamiliesForText(text: String): List<Any?> {
      val nodes = composeRule.onAllNodesWithText(text).fetchSemanticsNodes()
      return nodes.map { node ->
        val action = node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action
        val results = mutableListOf<TextLayoutResult>()
        action?.invoke(results)
        results.firstOrNull()?.layoutInput?.style?.fontFamily
      }
    }

    // 1. Starts in AppLanguage.SYSTEM on Arabic device -> Arabic RTL + Cairo
    composeRule.waitForIdle()
    assertEquals(true, resolvedIsRtl)
    assertEquals("ar", resolvedConfigLang)
    assertEquals(CairoFontFamily, resolvedThemeFont)
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("الإعدادات"))

    // 2. Switch via DataStore to AppLanguage.ENGLISH at runtime -> LTR + Cairo, even on Arabic OS
    composeRule.onNodeWithTag("settings_lang_english").performScrollTo().performClick()
    try {
      composeRule.waitUntil(timeoutMillis = 5_000L) {
        resolvedIsRtl == false && resolvedConfigLang == "en"
      }
    } catch (t: Throwable) {
      throw AssertionError(
        "Timed out: clickCount=$clickCount observedLanguage=$observedLanguage resolvedIsRtl=$resolvedIsRtl resolvedConfigLang=$resolvedConfigLang resolvedThemeFont=$resolvedThemeFont",
        t,
      )
    }
    composeRule.waitForIdle()
    assertEquals(CairoFontFamily, resolvedThemeFont)
    assertEquals(listOf<Any?>(CairoFontFamily), renderedFontFamiliesForText("Settings"))

    // 3. Open Delete Account AlertDialog in English -> dialog title/body/buttons must use Cairo
    composeRule.onNodeWithTag("settings_delete_account_button").performScrollTo().performClick()
    composeRule.waitForIdle()
    val confirmNode = composeRule.onNodeWithTag("settings_confirm_delete_button").assertIsDisplayed().fetchSemanticsNode()
    val confirmTexts = confirmNode.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)
    val confirmLayoutResults = mutableListOf<TextLayoutResult>()
    confirmNode.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(confirmLayoutResults)
    val confirmFont = confirmLayoutResults.firstOrNull()?.layoutInput?.style?.fontFamily
    val arDialogNodes = composeRule.onAllNodesWithText("حذف الحساب نهائياً؟").fetchSemanticsNodes().size
    val enDialogNodes = composeRule.onAllNodesWithText("Permanently Delete Account?").fetchSemanticsNodes().size
    assertEquals(
      "Dialog texts mismatch! confirmTexts=$confirmTexts confirmFont=$confirmFont arDialogNodes=$arDialogNodes enDialogNodes=$enDialogNodes",
      1,
      enDialogNodes,
    )
    assertEquals(CairoFontFamily, confirmFont)
    assertEquals(
      listOf<Any?>(CairoFontFamily),
      renderedFontFamiliesForText("Permanently Delete Account?"),
    )
    assertEquals(
      listOf<Any?>(CairoFontFamily),
      renderedFontFamiliesForText("Delete Permanently"),
    )
  }
}


