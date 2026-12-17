package com.amka.ubayusuf.data.auth

import android.content.Context
import android.os.Looper
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.crypto.GeneratedPreKey
import com.amka.ubayusuf.core.crypto.PeerPreKeyMaterial
import com.amka.ubayusuf.core.crypto.SignalIdentityManager
import com.amka.ubayusuf.core.crypto.SignalMessagingEngine
import com.amka.ubayusuf.core.firebase.AmKaResult
import com.amka.ubayusuf.core.firebase.CredentialAuthHelper
import com.amka.ubayusuf.core.firebase.FirebaseSparkProvider
import com.amka.ubayusuf.core.i18n.LocalizedLayoutProvider
import com.amka.ubayusuf.core.preferences.AppLanguage
import com.amka.ubayusuf.core.preferences.ThemeMode
import com.amka.ubayusuf.core.preferences.UserPreferencesRepository
import com.amka.ubayusuf.core.security.KeyWrappingBackend
import com.amka.ubayusuf.core.security.KeystoreVaultKeyManager
import com.amka.ubayusuf.core.security.WrappedSecret
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.messaging.ChatRelayRemotePort
import com.amka.ubayusuf.data.messaging.ChatRelayRepository
import com.amka.ubayusuf.data.messaging.InboundAckItem
import com.amka.ubayusuf.data.messaging.InboundRelayItem
import com.amka.ubayusuf.data.messaging.OutboundRelayUpload
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import com.amka.ubayusuf.data.remote.SecurityAlertDoc
import com.amka.ubayusuf.data.remote.SecurityStateDoc
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.AppViewModel
import com.amka.ubayusuf.ui.ContactLookupErrorReason
import com.amka.ubayusuf.ui.ContactLookupUiState
import com.amka.ubayusuf.ui.chat.ChatsTab
import com.amka.ubayusuf.ui.theme.AmKaTheme
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class UserSearchLogicAndUiTest {

  @get:Rule val composeRule = createComposeRule()

  @Test
  fun `normalizeSearchText strips Arabic diacritics tatweel and normalizes variants and spaces`() {
    assertEquals("احمد يوسف", UserSearchNormalization.normalizeSearchText("  أَحْمَـدُ   يُوسُف "))
    assertEquals("الاء ابراهيم", UserSearchNormalization.normalizeSearchText("آلَاء إِبْرَاهِيم"))
    assertEquals("مني فاطمه", UserSearchNormalization.normalizeSearchText("مُنَى فَاطِمَة"))
    assertEquals("موسسي وايل", UserSearchNormalization.normalizeSearchText("مُؤسّسِي وَائِل"))
    assertEquals("amina karim", UserSearchNormalization.normalizeSearchText("  Amina   KARIM  "))
  }

  @Test
  fun `computeEmailHash trims lowercases and returns deterministic 64-char sha256 hex`() {
    val hashMixed = UserSearchNormalization.computeEmailHash("  Amina.Karim@Example.COM ")
    val hashLower = UserSearchNormalization.computeEmailHash("amina.karim@example.com")
    assertEquals(hashLower, hashMixed)
    assertEquals(64, hashLower.length)
    assertTrue(Regex("^[0-9a-f]{64}$").matches(hashLower))
  }

  @Test
  fun `classifyQuery distinguishes username email incomplete email name prefix and too short`() {
    assertEquals(SearchQueryClassification.TooShort, UserSearchNormalization.classifyQuery(" "))
    assertEquals(SearchQueryClassification.TooShort, UserSearchNormalization.classifyQuery("@"))
    assertEquals(SearchQueryClassification.TooShort, UserSearchNormalization.classifyQuery("a"))
    assertEquals(SearchQueryClassification.TooShort, UserSearchNormalization.classifyQuery("@a"))

    val username = UserSearchNormalization.classifyQuery("@Amina_99")
    assertTrue(username is SearchQueryClassification.UsernameWithNameFallback)
    assertEquals("amina_99", (username as SearchQueryClassification.UsernameWithNameFallback).username)

    val namePrefix = UserSearchNormalization.classifyQuery("  أَحْمد ي")
    assertTrue(namePrefix is SearchQueryClassification.NamePrefix)
    assertEquals("احمد ي", (namePrefix as SearchQueryClassification.NamePrefix).prefix)

    assertEquals(
      SearchQueryClassification.IncompleteEmail,
      UserSearchNormalization.classifyQuery("amina@example"),
    )

    val exactEmail = UserSearchNormalization.classifyQuery("  Amina@Example.Com ")
    assertTrue(exactEmail is SearchQueryClassification.ExactEmail)
    assertEquals("amina@example.com", (exactEmail as SearchQueryClassification.ExactEmail).normalizedEmail)
    assertEquals(
      UserSearchNormalization.computeEmailHash("amina@example.com"),
      exactEmail.emailHash,
    )
  }

  @Test
  fun `mergeAndFilterCandidates dedupes excludes self blocked non-approved and caps at 20`() {
    val fullMatches =
      listOf(
        UserProfileDoc(uid = "self_1", firstName = "Self", lastName = "User", status = UserProfileDoc.STATUS_APPROVED),
        UserProfileDoc(uid = "u_1", firstName = "Amina", lastName = "Karim", username = "amina_k", status = UserProfileDoc.STATUS_APPROVED),
        UserProfileDoc(uid = "u_pending", firstName = "Pending", lastName = "User", status = UserProfileDoc.STATUS_PENDING),
        UserProfileDoc(uid = "u_blocked", firstName = "Blocked", lastName = "User", status = UserProfileDoc.STATUS_APPROVED),
      )
    val lastMatches =
      (1..25).map { idx ->
        UserProfileDoc(
          uid = "u_$idx", // u_1 overlaps with fullMatches and must dedupe cleanly
          firstName = "Member$idx",
          lastName = "Family",
          username = "member_$idx",
          status = UserProfileDoc.STATUS_APPROVED,
        )
      }

    val merged =
      UserSearchLogic.mergeAndFilterCandidates(
        batches = listOf(fullMatches, lastMatches),
        selfUid = "self_1",
        blockedUids = setOf("u_blocked"),
        limit = 20,
      )

    assertEquals(20, merged.size)
    assertFalse(merged.any { it.uid == "self_1" })
    assertFalse(merged.any { it.uid == "u_pending" })
    assertFalse(merged.any { it.uid == "u_blocked" })
    assertEquals(1, merged.count { it.uid == "u_1" })
    assertEquals("Amina", merged.first().firstName)
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  @Test
  fun `AppViewModel debounces search queries and cancels stale in-flight lookups`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val scope = CoroutineScope(SupervisorJob() + UnconfinedTestDispatcher())
    val prefsRepo =
      UserPreferencesRepository(
        PreferenceDataStoreFactory.create(
          scope = scope,
          produceFile = { context.filesDir.resolve("search_vm_${System.nanoTime()}.preferences_pb") },
        )
      )
    val uid = "self_search_1"
    val deviceId = "dev_search_1"
    runBlocking { prefsRepo.saveDeviceId(uid, deviceId) }

    val keyManager =
      KeystoreVaultKeyManager(
        prefsRepo,
        object : KeyWrappingBackend {
          override fun encrypt(plaintext: ByteArray, keyAlias: String) =
            WrappedSecret(Base64.encodeToString(plaintext, Base64.NO_WRAP), "aXY=")

          override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray =
            Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

          override fun deleteMasterKey(keyAlias: String) = Unit
        },
      )
    val dbProvider =
      AmKaDatabaseProvider(
        context = context,
        keyManager = keyManager,
        testHelperFactory = FrameworkSQLiteOpenHelperFactory(),
      )
    val signalIdentityManager = SignalIdentityManager()
    val bundle = signalIdentityManager.generateIdentityAndPreKeys(keyVersion = 1)
    runBlocking {
      dbProvider.getDatabaseForUser(uid).signalKeyDao().upsertIdentity(
        SignalIdentityEntity(
          uid = uid,
          deviceId = deviceId,
          keyVersion = bundle.keyVersion,
          registrationId = bundle.registrationId,
          identityKeyPairB64 = bundle.identityKeyPairB64,
          identityKeyPubB64 = bundle.identityKeyPubB64,
          signedPreKeyId = bundle.signedPreKeyId,
          signedPreKeyRecordB64 = bundle.signedPreKeyRecordB64,
          kyberPreKeyId = bundle.kyberPreKeyId,
          kyberPreKeyRecordB64 = bundle.kyberPreKeyRecordB64,
          createdAtMs = System.currentTimeMillis(),
        )
      )
    }

    val sparkProvider = FirebaseSparkProvider(context)
    val credHelper = CredentialAuthHelper(sparkProvider)
    val gatePort = FakeGatePort(uid, deviceId)
    val recordedQueries = CopyOnWriteArrayList<String>()
    val firstQueryStarted = CompletableDeferred<Unit>()
    val firstQueryHold = CompletableDeferred<Unit>()

    val fakeSearchPort =
      object : UserSearchPort {
        override suspend fun searchUsers(query: String) = emptyList<UserSearchCandidate>()

        override suspend fun searchUsersOutcome(
          selfUid: String,
          selfUsername: String?,
          query: String,
        ): UserSearchOutcome {
          recordedQueries.add(query)
          if (query == "first_slow") {
            firstQueryStarted.complete(Unit)
            firstQueryHold.await()
            return UserSearchOutcome.Results(
              listOf(UserSearchCandidate("u_stale", "Stale", "User", "stale_u"))
            )
          }
          return UserSearchOutcome.Results(
            listOf(UserSearchCandidate("u_fresh", "Fresh", "Match", "fresh_u"))
          )
        }
      }

    val authRepo =
      AuthAndAccountRepository(
        appContext = context,
        sparkProvider = sparkProvider,
        prefsRepo = prefsRepo,
        databaseProvider = dbProvider,
        signalIdentityManager = signalIdentityManager,
        credentialAuthHelper = credHelper,
        deletionCoordinator =
          AccountDeletionCoordinator(context, sparkProvider, prefsRepo, dbProvider, credHelper),
        gatePort = gatePort,
        userSearchPort = fakeSearchPort,
      )
    val chatRepo =
      ChatRelayRepository(
        sparkProvider = sparkProvider,
        databaseProvider = dbProvider,
        signalIdentityManager = signalIdentityManager,
        signalEngine = SignalMessagingEngine(),
        remotePort = NoopRelayPort(),
      )
    val viewModel = AppViewModel(prefsRepo = prefsRepo, authRepo = authRepo, chatRepo = chatRepo)

    composeRule.setContent {
      viewModel.uiState.collectAsStateWithLifecycle().value
    }
    waitForCondition { viewModel.uiState.value.gateState is AccountGateState.Approved }

    // Incomplete email & 1-char query must stay Idle without hitting the search port
    viewModel.onContactSearchQueryChanged("a")
    viewModel.onContactSearchQueryChanged("amina@example")
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertEquals(ContactLookupUiState.Idle, viewModel.uiState.value.contactLookupState)
    assertTrue(recordedQueries.isEmpty())

    // Rapid typing cancels first debounced query before it executes
    viewModel.onContactSearchQueryChanged("am")
    viewModel.onContactSearchQueryChanged("amina")
    waitForCondition {
      val results = viewModel.uiState.value.contactLookupState as? ContactLookupUiState.Results
      results?.candidates?.singleOrNull()?.uid == "u_fresh"
    }
    assertEquals(listOf("amina"), recordedQueries.toList())

    // Slow in-flight search gets cancelled cleanly by a newer explicit search
    viewModel.lookupContactByUsername("first_slow")
    waitForCondition { firstQueryStarted.isCompleted }
    viewModel.lookupContactByUsername("ahmed")
    firstQueryHold.complete(Unit) // even if unlocked, first coroutine was cancelled
    waitForCondition {
      val results = viewModel.uiState.value.contactLookupState as? ContactLookupUiState.Results
      results?.candidates?.singleOrNull()?.uid == "u_fresh" && recordedQueries.contains("ahmed")
    }
    dbProvider.closeSession()
  }

  private fun waitForCondition(timeoutMs: Long = 5_000L, predicate: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (System.currentTimeMillis() < deadline) {
      Shadows.shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50))
      composeRule.mainClock.advanceTimeBy(50)
      composeRule.waitForIdle()
      if (predicate()) return
      Thread.sleep(10L)
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertTrue("Timed out waiting for condition", predicate())
  }

  @Test
  fun `ChatsTab displays multi-result list, supports selecting candidate, empty state, and error state`() {
    var lookupState by mutableStateOf<ContactLookupUiState>(ContactLookupUiState.Idle)
    var confirmedProfile: UserProfileDoc? = null
    val queryChanges = mutableListOf<String>()
    val candidates =
      listOf(
        UserProfileDoc(
          uid = "u_1",
          firstName = "Amina",
          lastName = "Karim",
          username = "amina_k",
          status = UserProfileDoc.STATUS_APPROVED,
        ),
        UserProfileDoc(
          uid = "u_2",
          firstName = "Ahmed",
          lastName = "Yusuf",
          username = "ahmed_y",
          status = UserProfileDoc.STATUS_APPROVED,
        ),
      )

    composeRule.setContent {
      LocalizedLayoutProvider(appLanguage = AppLanguage.ENGLISH) {
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = false) {
          ChatsTab(
            isLocalVaultReady = true,
            conversations = emptyList(),
            familyOverviews = emptyList(),
            onOpenChatWithMember = { _, _ -> },
            ownUsername = "karim_y",
            localContacts = emptyList(),
            contactLookupState = lookupState,
            onLookupContactByUsername = { query ->
              lookupState =
                when (query.trim()) {
                  "a" -> ContactLookupUiState.Error(ContactLookupErrorReason.QUERY_TOO_SHORT)
                  "empty" -> ContactLookupUiState.Results(emptyList())
                  else -> ContactLookupUiState.Results(candidates)
                }
            },
            onContactSearchQueryChanged = { queryChanges.add(it) },
            onConfirmAddContact = { confirmedProfile = it },
            onClearContactLookup = { lookupState = ContactLookupUiState.Idle },
          )
        }
      }
    }

    composeRule.onNodeWithTag("chats_new_chat_fab").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("add_contact_search_helper").assertIsDisplayed()

    // Short query error
    composeRule.onNodeWithTag("add_contact_username_input").performTextInput("a")
    assertEquals(listOf("a"), queryChanges)
    composeRule.onNodeWithTag("add_contact_search_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("add_contact_error_banner").assertIsDisplayed()
    composeRule.onNodeWithText("Enter at least 2 characters to search.").assertIsDisplayed()

    // Empty search results
    composeRule.onNodeWithTag("add_contact_username_input").performTextReplacement("empty")
    composeRule.onNodeWithTag("add_contact_search_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("add_contact_empty_state").assertIsDisplayed()

    // Multi-result list -> select second candidate -> back -> select first -> confirm
    composeRule.onNodeWithTag("add_contact_username_input").performTextReplacement("am")
    composeRule.onNodeWithTag("add_contact_search_button").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("add_contact_results_list").assertIsDisplayed()
    composeRule.onNodeWithTag("add_contact_result_row_u_1").assertIsDisplayed()
    composeRule.onNodeWithTag("add_contact_result_row_u_2").assertIsDisplayed()

    composeRule.onNodeWithTag("add_contact_result_row_u_2").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("add_contact_result_card").assertIsDisplayed()
    composeRule.onNodeWithText("@ahmed_y").assertIsDisplayed()
    composeRule.onNodeWithTag("add_contact_back_to_results_button").performClick()
    composeRule.waitForIdle()

    composeRule.onNodeWithTag("add_contact_result_row_u_1").performClick()
    composeRule.waitForIdle()
    composeRule.onNodeWithTag("add_contact_confirm_button").performClick()
    composeRule.waitForIdle()
    assertEquals("u_1", confirmedProfile?.uid)
  }

  private class FakeGatePort(
    private val uid: String,
    private val deviceId: String,
  ) : AccountGatePort {
    override val authUidFlow: Flow<String?> = MutableStateFlow(uid)
    override fun currentUid(): String = uid
    override fun currentUserDisplayName(): String = "Karim Yusuf"
    override fun currentUserEmail(): String = "karim@example.com"
    override fun observeUserDoc(uid: String): Flow<AmKaResult<UserProfileDoc?>> =
      MutableStateFlow(
        AmKaResult.Success(
          UserProfileDoc(
            uid = uid,
            firstName = "Karim",
            lastName = "Yusuf",
            username = "karim_y",
            status = UserProfileDoc.STATUS_APPROVED,
          )
        )
      )

    override fun observeSecurityState(uid: String): Flow<AmKaResult<SecurityStateDoc?>> =
      MutableStateFlow(
        AmKaResult.Success(
          SecurityStateDoc(
            uid = uid,
            bindingSeq = 1L,
            keyVersion = 1L,
            activeDeviceId = deviceId,
            accountDeleted = false,
          )
        )
      )

    override fun observeAdminStatus(uid: String): Flow<Boolean> = MutableStateFlow(false)
    override fun observeUnackedAlerts(uid: String): Flow<List<SecurityAlertDoc>> =
      MutableStateFlow(emptyList())

    override suspend fun performIdentityAndDeviceReinitialization(
      uid: String,
      localDeviceId: String,
    ): AmKaResult<Unit> = AmKaResult.Success(Unit)
  }

  private class NoopRelayPort : ChatRelayRemotePort {
    override val isAvailable: Boolean = false
    override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? = null
    override suspend fun fetchAndClaimPeerPreKeyMaterial(selfUid: String, peerUid: String): PeerPreKeyMaterial =
      error("Not used")
    override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) = Unit
    override suspend fun uploadChunkedRelayAttachment(payload: OutboundRelayUpload, chunks: List<ByteArray>) = Unit
    override suspend fun downloadRelayChunks(recipientUid: String, docId: String, chunkCount: Int): List<ByteArray> =
      emptyList()
    override suspend fun deleteRelayMessage(recipientUid: String, docId: String, chunkCount: Int) = Unit
    override suspend fun sendDeliveryAck(senderUid: String, fromUid: String, messageId: String, ackType: String) = Unit
    override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) = Unit
    override suspend fun uploadPreKeyBatch(selfUid: String, keyVersion: Int, batch: List<GeneratedPreKey>) = Unit
    override fun observeReadyRelayInbox(uid: String, onItems: (List<InboundRelayItem>) -> Unit): AutoCloseable =
      AutoCloseable {}
    override fun observeDeliveryAcks(uid: String, onAcks: (List<InboundAckItem>) -> Unit): AutoCloseable =
      AutoCloseable {}
    override suspend fun setTypingState(selfUid: String, peerUid: String, conversationId: String, isTyping: Boolean) = Unit
    override fun observePeerTyping(selfUid: String, peerUid: String, conversationId: String): Flow<Boolean> =
      MutableStateFlow(false)
  }
}
