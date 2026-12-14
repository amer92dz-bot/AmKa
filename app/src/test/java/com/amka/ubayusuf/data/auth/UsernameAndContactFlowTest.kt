package com.amka.ubayusuf.data.auth

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.CredentialAuthHelper
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.LocalContact
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.remote.FamilyMemberOverview
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.ContactLookupErrorReason
import com.amka.ubayusuf.ui.ContactLookupUiState
import com.amka.ubayusuf.ui.chat.ChatsTab
import com.amka.ubayusuf.ui.shell.SettingsTab
import com.amka.ubayusuf.ui.theme.AmKaTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class UsernameAndContactFlowTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `UsernamePolicy normalizes leading at-sign and uppercase and enforces regex bounds`() {
    assertEquals("karim_99", UsernamePolicy.normalize("  @Karim_99 "))
    assertEquals("amina", UsernamePolicy.normalize("AMINA"))

    assertTrue(UsernamePolicy.isValid("abc"))
    assertTrue(UsernamePolicy.isValid("karim_01"))
    assertTrue(UsernamePolicy.isValid("a_b_c_12345678901234")) // 20 chars

    assertFalse(UsernamePolicy.isValid(null))
    assertFalse(UsernamePolicy.isValid(""))
    assertFalse(UsernamePolicy.isValid("ab")) // < 3 chars
    assertFalse(UsernamePolicy.isValid("a".repeat(21))) // > 20 chars
    assertFalse(UsernamePolicy.isValid("Karim")) // uppercase not normalized
    assertFalse(UsernamePolicy.isValid("karim-1"))
    assertFalse(UsernamePolicy.isValid("karim.1"))
    assertFalse(UsernamePolicy.isValid("karim 1"))
    assertFalse(UsernamePolicy.isValid("كريم_1"))
  }

  @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
  @Test
  fun `UserPreferencesRepository scopes LocalContacts strictly per UID and clears on deletion`() =
    runBlocking {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher())
      val dataStore =
        PreferenceDataStoreFactory.create(
          scope = scope,
          produceFile = { context.filesDir.resolve("contacts_scope_${System.nanoTime()}.preferences_pb") },
        )
      val prefsRepo = UserPreferencesRepository(dataStore)

      val contactForAlice =
        LocalContact(
          uid = "bob_uid",
          username = "bob_k",
          firstName = "Bob",
          lastName = "Karim",
          addedAtMs = 1_700_000_000_000L,
        )
      val contactForCarol =
        LocalContact(
          uid = "dave_uid",
          username = "dave_m",
          firstName = "Dave",
          lastName = "Mansour",
          addedAtMs = 1_700_000_000_001L,
        )

      prefsRepo.upsertLocalContact("alice_uid", contactForAlice)
      prefsRepo.upsertLocalContact("carol_uid", contactForCarol)

      assertEquals(listOf(contactForAlice), prefsRepo.getLocalContacts("alice_uid"))
      assertEquals(listOf(contactForCarol), prefsRepo.getLocalContacts("carol_uid"))
      assertTrue(prefsRepo.observeLocalContacts(null).first().isEmpty())

      prefsRepo.clearLocalContacts("alice_uid")
      assertTrue(prefsRepo.getLocalContacts("alice_uid").isEmpty())
      assertEquals(listOf(contactForCarol), prefsRepo.getLocalContacts("carol_uid"))
    }

  @Test
  fun `non-admin AuthAndAccountRepository never lists directory and delegates username lookup errors properly`() =
    runBlocking {
      val context = ApplicationProvider.getApplicationContext<Context>()
      val fakePort =
        object : UsernameDirectoryPort {
          override suspend fun updateUsername(uid: String, rawNewUsername: String): AmKaResult<String> =
            AmKaResult.Success(UsernamePolicy.normalize(rawNewUsername))

          override suspend fun lookupApprovedContactByUsername(
            selfUid: String,
            selfUsername: String?,
            rawTargetUsername: String,
          ): ContactLookupOutcome {
            if (selfUsername.isNullOrBlank()) return ContactLookupOutcome.OwnUsernameRequired
            val normalized = UsernamePolicy.normalize(rawTargetUsername)
            if (!UsernamePolicy.isValid(normalized)) return ContactLookupOutcome.InvalidFormat
            return when (normalized) {
              selfUsername -> ContactLookupOutcome.SelfNotAllowed
              "pending_user" -> ContactLookupOutcome.Unapproved
              "blocked_user" -> ContactLookupOutcome.BlockedOrUnauthorized
              "amina_k" ->
                ContactLookupOutcome.Found(
                  UserProfileDoc(
                    uid = "amina_uid",
                    firstName = "Amina",
                    lastName = "Karim",
                    username = "amina_k",
                    status = UserProfileDoc.STATUS_APPROVED,
                  )
                )
              else -> ContactLookupOutcome.NotFound
            }
          }
        }

      val prefsRepo =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(
            produceFile = { context.filesDir.resolve("auth_repo_${System.nanoTime()}.preferences_pb") }
          )
        )
      val sparkProvider = FirebaseSparkProvider(context)
      val credHelper = CredentialAuthHelper(sparkProvider)
      val keyManager = KeystoreVaultKeyManager(prefsRepo)
      val dbProvider = AmKaDatabaseProvider(context, keyManager)
      val repo =
        AuthAndAccountRepository(
          appContext = context,
          sparkProvider = sparkProvider,
          prefsRepo = prefsRepo,
          databaseProvider = dbProvider,
          signalIdentityManager = SignalIdentityManager(),
          credentialAuthHelper = credHelper,
          deletionCoordinator =
            AccountDeletionCoordinator(
              appContext = context,
              sparkProvider = sparkProvider,
              prefsRepo = prefsRepo,
              databaseProvider = dbProvider,
              credentialAuthHelper = credHelper,
            ),
          usernameDirectoryPort = fakePort,
        )

      // Ordinary members never list the /users directory even if queried directly
      assertTrue(repo.observeDirectoryMembers(currentUid = "self_1", isAdmin = false).first().isEmpty())

      assertEquals(
        ContactLookupOutcome.OwnUsernameRequired,
        repo.lookupContactByUsername("self_1", null, "amina_k"),
      )
      assertEquals(
        ContactLookupOutcome.InvalidFormat,
        repo.lookupContactByUsername("self_1", "karim_y", "bad!"),
      )
      assertEquals(
        ContactLookupOutcome.SelfNotAllowed,
        repo.lookupContactByUsername("self_1", "karim_y", "@Karim_Y"),
      )
      assertEquals(
        ContactLookupOutcome.Unapproved,
        repo.lookupContactByUsername("self_1", "karim_y", "pending_user"),
      )
      assertEquals(
        ContactLookupOutcome.BlockedOrUnauthorized,
        repo.lookupContactByUsername("self_1", "karim_y", "blocked_user"),
      )
      assertEquals(
        ContactLookupOutcome.NotFound,
        repo.lookupContactByUsername("self_1", "karim_y", "ghost_user"),
      )
      val found = repo.lookupContactByUsername("self_1", "karim_y", "@Amina_K")
      assertTrue(found is ContactLookupOutcome.Found)
      assertEquals("amina_uid", (found as ContactLookupOutcome.Found).profile.uid)
    }

  @Test
  fun `ChatsTab hides unadded members, requires own username, and surfaces lookup errors`() {
    var ownUsername by mutableStateOf<String?>(null)
    var lookupState by mutableStateOf<ContactLookupUiState>(ContactLookupUiState.Idle)
    val unaddedStranger =
      FamilyMemberOverview(
        profile =
          UserProfileDoc(
            uid = "stranger_1",
            firstName = "Unadded",
            lastName = "Member",
            username = "unadded_m",
            status = UserProfileDoc.STATUS_APPROVED,
          ),
        isOnline = true,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          ChatsTab(
            isLocalVaultReady = true,
            conversations = emptyList(),
            familyOverviews = listOf(unaddedStranger),
            onOpenChatWithMember = { _, _ -> },
            ownUsername = ownUsername,
            localContacts = emptyList(),
            contactLookupState = lookupState,
            onLookupContactByUsername = { query ->
              lookupState =
                when (query.trim()) {
                  "karim_y" -> ContactLookupUiState.Error(ContactLookupErrorReason.SELF_NOT_ALLOWED)
                  "pending_u" -> ContactLookupUiState.Error(ContactLookupErrorReason.UNAPPROVED)
                  else -> ContactLookupUiState.Error(ContactLookupErrorReason.NOT_FOUND)
                }
            },
          )
        }
      }
    }

    composeRule.waitForIdle()
    // Directory is hidden: unadded family member must NOT appear on ChatsTab
    composeRule.onNodeWithText("Unadded Member").assertDoesNotExist()
    composeRule.onNodeWithTag("chats_set_username_banner").assertIsDisplayed()

    // Open add-contact sheet when own username is unset -> warning banner displayed
    composeRule.onNodeWithTag("chats_new_chat_fab").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("add_contact_own_username_warning").assertIsDisplayed()

    // Set own username -> search field enables and self/unapproved/not-found errors render clearly
    ownUsername = "karim_y"
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("add_contact_own_username_warning").assertDoesNotExist()
    composeRule.onNodeWithTag("add_contact_username_input").performTextInput("karim_y")
    composeRule.onNodeWithTag("add_contact_search_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("add_contact_error_banner").assertIsDisplayed()
    composeRule.onNodeWithText("You cannot add your own username as a contact.").assertIsDisplayed()

    composeRule.onNodeWithTag("add_contact_username_input").performTextReplacement("pending_u")
    composeRule.onNodeWithTag("add_contact_search_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("This account is not approved for family messaging yet.").assertIsDisplayed()
  }

  @Test
  fun `SettingsTab displays username card and validates and saves normalized username in dialog`() {
    var savedUsername: String? = null
    val memberProfile =
      UserProfileDoc(
        uid = "member_1",
        firstName = "Layla",
        lastName = "Karim",
        username = null,
        status = UserProfileDoc.STATUS_APPROVED,
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          SettingsTab(
            profile = memberProfile,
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
            onUpdateUsername = { newUname, _ -> savedUsername = newUname },
          )
        }
      }
    }

    composeRule.waitForIdle()
    composeRule.onNodeWithTag("settings_username_card").performScrollTo().assertIsDisplayed()
    composeRule.onNodeWithText("Not set yet — required before adding contacts").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_username_change_button").performScrollTo().performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("settings_username_dialog").assertIsDisplayed()
    composeRule.onNodeWithTag("settings_username_input").performTextInput("x")
    composeRule.onNodeWithTag("settings_username_save_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithText("Username must be 3–20 characters using lowercase letters, numbers, or underscores.").assertIsDisplayed()

    composeRule.onNodeWithTag("settings_username_input").performTextReplacement("@Layla_Karim1")
    composeRule.onNodeWithTag("settings_username_save_button").performClick()
    composeRule.waitForIdle()
    assertEquals("layla_karim1", savedUsername)
  }
}
