package com.amka.ubayusuf.ui

import android.content.Context
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.AmKaRootContent
import com.amka.ubayusuf.R
import com.amka.ubayusuf.core.crypto.GeneratedIdentityBundle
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
import com.amka.ubayusuf.data.auth.AccountDeletionCoordinator
import com.amka.ubayusuf.data.auth.AccountGatePort
import com.amka.ubayusuf.data.auth.AccountGateState
import com.amka.ubayusuf.data.auth.AuthAndAccountRepository
import com.amka.ubayusuf.data.auth.ContactLookupOutcome
import com.amka.ubayusuf.data.auth.UsernameDirectoryPort
import com.amka.ubayusuf.data.local.AmKaDatabaseProvider
import com.amka.ubayusuf.data.local.SignalIdentityEntity
import com.amka.ubayusuf.data.local.SignalPreKeyEntity
import com.amka.ubayusuf.data.messaging.ChatRelayRemotePort
import com.amka.ubayusuf.data.messaging.ChatRelayRepository
import com.amka.ubayusuf.data.messaging.InboundAckItem
import com.amka.ubayusuf.data.messaging.InboundRelayItem
import com.amka.ubayusuf.data.messaging.MissingLocalSignalIdentityException
import com.amka.ubayusuf.data.messaging.OutboundRelayUpload
import com.amka.ubayusuf.data.remote.KeyBundleDoc
import com.amka.ubayusuf.data.remote.SecurityAlertDoc
import com.amka.ubayusuf.data.remote.SecurityStateDoc
import com.amka.ubayusuf.data.remote.UserProfileDoc
import com.amka.ubayusuf.ui.theme.AmKaTheme
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class AmKaLocalIdentityRecoveryRobolectricTest {

  @get:Rule val composeRule = createComposeRule()

  companion object {
    private val uidCounter = AtomicInteger(0)
  }

  private class InMemoryWrappingBackend : KeyWrappingBackend {
    override fun encrypt(plaintext: ByteArray, keyAlias: String) =
      WrappedSecret(
        ciphertextB64 = Base64.encodeToString(plaintext, Base64.NO_WRAP),
        ivB64 = Base64.encodeToString(byteArrayOf(7, 8, 9), Base64.NO_WRAP),
      )

    override fun decrypt(wrapped: WrappedSecret, keyAlias: String): ByteArray =
      Base64.decode(wrapped.ciphertextB64, Base64.NO_WRAP)

    override fun deleteMasterKey(keyAlias: String) = Unit
  }

  private class FakeRelayPort : ChatRelayRemotePort {
    override val isAvailable: Boolean = true
    var syncObservedUid: String? = null
    var deleteRelayAttempts: Int = 0
    val relayDocs = mutableMapOf<String, InboundRelayItem>()

    override suspend fun fetchPeerKeyBundle(peerUid: String): KeyBundleDoc? = null

    override suspend fun fetchAndClaimPeerPreKeyMaterial(
      selfUid: String,
      peerUid: String,
    ): PeerPreKeyMaterial = error("Not used")

    override suspend fun uploadRelayMessage(payload: OutboundRelayUpload) = Unit

    override suspend fun uploadChunkedRelayAttachment(
      payload: OutboundRelayUpload,
      chunks: List<ByteArray>,
    ) = Unit

    override suspend fun downloadRelayChunks(
      recipientUid: String,
      docId: String,
      chunkCount: Int,
    ): List<ByteArray> = emptyList()

    override suspend fun deleteRelayMessage(
      recipientUid: String,
      docId: String,
      chunkCount: Int,
    ) {
      deleteRelayAttempts++
      relayDocs.remove(docId)
    }

    override suspend fun sendDeliveryAck(
      senderUid: String,
      fromUid: String,
      messageId: String,
      ackType: String,
    ) = Unit

    override suspend fun deleteDeliveryAck(ownerUid: String, ackId: String) = Unit

    override suspend fun uploadPreKeyBatch(
      selfUid: String,
      keyVersion: Int,
      batch: List<GeneratedPreKey>,
    ) = Unit

    override fun observeReadyRelayInbox(
      uid: String,
      onItems: (List<InboundRelayItem>) -> Unit,
    ): AutoCloseable {
      syncObservedUid = uid
      return AutoCloseable {}
    }

    override fun observeDeliveryAcks(
      uid: String,
      onAcks: (List<InboundAckItem>) -> Unit,
    ): AutoCloseable = AutoCloseable {}

    override suspend fun setTypingState(
      selfUid: String,
      peerUid: String,
      conversationId: String,
      isTyping: Boolean,
    ) = Unit

    override fun observePeerTyping(
      selfUid: String,
      peerUid: String,
      conversationId: String,
    ): Flow<Boolean> = MutableStateFlow(false)
  }

  private class FakeAccountGatePort(
    private val prefsRepo: UserPreferencesRepository,
    private val dbProvider: AmKaDatabaseProvider,
    private val signalIdentityManager: SignalIdentityManager,
    private val testUid: String,
    private val initialDeviceId: String,
  ) : AccountGatePort {
    val uidState = MutableStateFlow<String?>(testUid)
    val userDocState =
      MutableStateFlow<AmKaResult<UserProfileDoc?>>(
        AmKaResult.Success(
          UserProfileDoc(
            uid = testUid,
            firstName = "Alice",
            lastName = "Karim",
            username = "alice_k",
            status = UserProfileDoc.STATUS_APPROVED,
          )
        )
      )
    val secState =
      MutableStateFlow<AmKaResult<SecurityStateDoc?>>(
        AmKaResult.Success(
          SecurityStateDoc(
            uid = testUid,
            bindingSeq = 1L,
            keyVersion = 1L,
            activeDeviceId = initialDeviceId,
            accountDeleted = false,
          )
        )
      )
    val adminState = MutableStateFlow(false)
    val alertsState = MutableStateFlow<List<SecurityAlertDoc>>(emptyList())

    var failReinitWithRecentAuth: Boolean = false
    var reinitCalls: Int = 0

    override val authUidFlow: Flow<String?> = uidState

    override fun currentUid(): String? = uidState.value

    override fun currentUserDisplayName(): String? = "Alice Karim"

    override fun currentUserEmail(): String? = "alice@example.com"

    override fun observeUserDoc(uid: String): Flow<AmKaResult<UserProfileDoc?>> = userDocState

    override fun observeSecurityState(uid: String): Flow<AmKaResult<SecurityStateDoc?>> = secState

    override fun observeAdminStatus(uid: String): Flow<Boolean> = adminState

    override fun observeUnackedAlerts(uid: String): Flow<List<SecurityAlertDoc>> = alertsState

    override suspend fun performIdentityAndDeviceReinitialization(
      uid: String,
      localDeviceId: String,
    ): AmKaResult<Unit> {
      reinitCalls++
      if (failReinitWithRecentAuth) {
        return AmKaResult.Error(
          "Permission denied",
          FirebaseFirestoreException(
            "Recent interactive auth required",
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
          ),
        )
      }
      val currentSec = (secState.value as? AmKaResult.Success)?.data ?: SecurityStateDoc(uid = uid)
      val nextDeviceId =
        if (localDeviceId == currentSec.activeDeviceId) signalIdentityManager.generateDeviceId()
        else localDeviceId
      val nextSeq = currentSec.bindingSeq + 1L
      val nextKeyVersion = (currentSec.keyVersion + 1L).toInt()
      val bundle: GeneratedIdentityBundle =
        signalIdentityManager.generateIdentityAndPreKeys(keyVersion = nextKeyVersion)

      if (nextDeviceId != localDeviceId) {
        prefsRepo.saveDeviceId(uid, nextDeviceId)
      }
      val db = dbProvider.getDatabaseForUser(uid)
      db.signalKeyDao().upsertIdentity(
        SignalIdentityEntity(
          uid = uid,
          deviceId = nextDeviceId,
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
      db.signalKeyDao().upsertPreKeys(
        bundle.oneTimePreKeys.map { otk ->
          SignalPreKeyEntity(
            uid = uid,
            keyVersion = otk.keyVersion,
            keyId = otk.keyId,
            recordB64 = otk.serializedRecordB64,
            isUploaded = true,
          )
        }
      )
      secState.value =
        AmKaResult.Success(
          currentSec.copy(
            bindingSeq = nextSeq,
            keyVersion = nextKeyVersion.toLong(),
            activeDeviceId = nextDeviceId,
          )
        )
      return AmKaResult.Success(Unit)
    }

    override suspend fun signOut() {
      uidState.value = null
    }
  }

  private data class Harness(
    val uid: String,
    val deviceId: String,
    val context: Context,
    val prefsRepo: UserPreferencesRepository,
    val dbProvider: AmKaDatabaseProvider,
    val signalIdentityManager: SignalIdentityManager,
    val gatePort: FakeAccountGatePort,
    val relayPort: FakeRelayPort,
    val authRepo: AuthAndAccountRepository,
    val chatRepo: ChatRelayRepository,
    private val viewModelFactory: () -> AppViewModel,
  ) {
    val viewModel: AppViewModel by lazy { viewModelFactory() }

    fun close() {
      chatRepo.stopSync()
      dbProvider.closeSession()
    }
  }

  private fun createHarness(language: AppLanguage = AppLanguage.ENGLISH): Harness =
    runBlocking {
      val uid = "uid_alice_${uidCounter.incrementAndGet()}"
      val deviceId = "dev_alice_${uidCounter.get()}"
      val context = ApplicationProvider.getApplicationContext<Context>()
      val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
      val prefsRepo =
        UserPreferencesRepository(
          PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { context.filesDir.resolve("e01_${uid}_${System.nanoTime()}.preferences_pb") },
          )
        )
      prefsRepo.setLanguage(language)
      prefsRepo.saveDeviceId(uid, deviceId)

      val keyManager = KeystoreVaultKeyManager(prefsRepo, InMemoryWrappingBackend())
      val dbProvider =
        AmKaDatabaseProvider(
          context = context,
          keyManager = keyManager,
          testHelperFactory = FrameworkSQLiteOpenHelperFactory(),
        )
      val signalIdentityManager = SignalIdentityManager()
      val sparkProvider = FirebaseSparkProvider(context)
      val credHelper = CredentialAuthHelper(sparkProvider)
      val gatePort = FakeAccountGatePort(prefsRepo, dbProvider, signalIdentityManager, uid, deviceId)
      val relayPort = FakeRelayPort()

      val authRepo =
        AuthAndAccountRepository(
          appContext = context,
          sparkProvider = sparkProvider,
          prefsRepo = prefsRepo,
          databaseProvider = dbProvider,
          signalIdentityManager = signalIdentityManager,
          credentialAuthHelper = credHelper,
          deletionCoordinator =
            AccountDeletionCoordinator(
              appContext = context,
              sparkProvider = sparkProvider,
              prefsRepo = prefsRepo,
              databaseProvider = dbProvider,
              credentialAuthHelper = credHelper,
            ),
          usernameDirectoryPort =
            object : UsernameDirectoryPort {
              override suspend fun updateUsername(uid: String, rawNewUsername: String) =
                AmKaResult.Success(rawNewUsername)

              override suspend fun lookupApprovedContactByUsername(
                selfUid: String,
                selfUsername: String?,
                rawTargetUsername: String,
              ) = ContactLookupOutcome.NotFound
            },
          gatePort = gatePort,
        )
      val chatRepo =
        ChatRelayRepository(
          sparkProvider = sparkProvider,
          databaseProvider = dbProvider,
          signalIdentityManager = signalIdentityManager,
          signalEngine = SignalMessagingEngine(),
          remotePort = relayPort,
        )
      Harness(
        uid = uid,
        deviceId = deviceId,
        context = context,
        prefsRepo = prefsRepo,
        dbProvider = dbProvider,
        signalIdentityManager = signalIdentityManager,
        gatePort = gatePort,
        relayPort = relayPort,
        authRepo = authRepo,
        chatRepo = chatRepo,
        viewModelFactory = {
          AppViewModel(
            prefsRepo = prefsRepo,
            authRepo = authRepo,
            chatRepo = chatRepo,
          )
        },
      )
    }

  private suspend fun seedLocalSignalIdentity(harness: Harness) {
    val bundle = harness.signalIdentityManager.generateIdentityAndPreKeys(keyVersion = 1)
    val db = harness.dbProvider.getDatabaseForUser(harness.uid)
    db.signalKeyDao().upsertIdentity(
      SignalIdentityEntity(
        uid = harness.uid,
        deviceId = harness.deviceId,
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
    db.signalKeyDao().upsertPreKeys(
      bundle.oneTimePreKeys.map { otk ->
        SignalPreKeyEntity(
          uid = harness.uid,
          keyVersion = otk.keyVersion,
          keyId = otk.keyId,
          recordB64 = otk.serializedRecordB64,
          isUploaded = true,
        )
      }
    )
  }

  private fun mountRootUi(harness: Harness) {
    composeRule.setContent {
      val uiState by harness.viewModel.uiState.collectAsStateWithLifecycle()
      LocalizedLayoutProvider(appLanguage = uiState.preferences.language) { localeState ->
        AmKaTheme(themeMode = ThemeMode.LIGHT, isArabic = localeState.isArabic) {
          AmKaRootContent(
            uiState = uiState,
            onSelectTheme = harness.viewModel::setThemeMode,
            onSelectLanguage = harness.viewModel::setLanguage,
            onSignInEmail = { _, _ -> },
            onRegisterEmail = { _, _, _, _, _, _ -> },
            onSignInGoogle = {},
            onCompleteProfile = { _, _, _, _ -> },
            onReclaimDevice = harness.viewModel::reclaimDevice,
            onReinitializeEncryptionKeys = harness.viewModel::reinitializeEncryptionKeys,
            onForgotPassword = {},
            onSignOut = harness.viewModel::signOut,
            onAcknowledgeAlert = {},
            onUpdatePrivacy = { _, _ -> },
            onAdminUpdateStatus = { _, _ -> },
            onDeleteAccount = {},
            onClearFeedback = harness.viewModel::clearFeedback,
          )
        }
      }
    }
  }

  private fun waitUntilCondition(timeoutMs: Long = 5_000L, predicate: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (!predicate() && System.currentTimeMillis() < deadline) {
      composeRule.mainClock.advanceTimeBy(50)
      composeRule.waitForIdle()
      Thread.sleep(25)
    }
    assertTrue("Timed out waiting for condition", predicate())
  }

  @Test
  fun `approved account with valid local Signal identity opens MainShellScreen without recovery gate`() {
    val harness = createHarness()
    try {
      runBlocking {
        seedLocalSignalIdentity(harness)
        val gate =
          harness.authRepo.observeGateState().first { it !is AccountGateState.Loading }
        assertTrue(gate is AccountGateState.Approved)
      }

      mountRootUi(harness)
      waitUntilCondition {
        composeRule.onAllNodesWithTag("nav_chats").fetchSemanticsNodes().isNotEmpty()
      }
      assertTrue(harness.viewModel.uiState.value.gateState is AccountGateState.Approved)
      composeRule.onNodeWithTag("nav_chats").assertIsDisplayed()
      composeRule.onNodeWithTag("gate_reinit_keys_button").assertDoesNotExist()
    } finally {
      harness.close()
    }
  }

  @Test
  fun `approved account missing local Signal identity blocks messaging behind recovery screen and preserves undecryptable relay items`() {
    val harness = createHarness()
    try {
      runBlocking {
        val gate =
          harness.authRepo.observeGateState().first { it !is AccountGateState.Loading }
        assertTrue(
          "Expected NeedsLocalIdentityRecovery but got $gate",
          gate is AccountGateState.NeedsLocalIdentityRecovery,
        )

        val relayItem =
          InboundRelayItem(
            docId = "relay_msg_1",
            messageId = "msg_1",
            senderUid = "uid_bob",
            recipientUid = harness.uid,
            conversationId = "${harness.uid}__uid_bob",
            senderDeviceId = "dev_bob",
            signalMsgType = 3,
            ciphertext = byteArrayOf(1, 2, 3, 4),
            expiresAtEpochMs = System.currentTimeMillis() + 60_000L,
          )
        harness.relayPort.relayDocs["relay_msg_1"] = relayItem
        harness.chatRepo.processInboundRelayItem(harness.uid, relayItem)
        assertEquals(0, harness.relayPort.deleteRelayAttempts)
        assertTrue(harness.relayPort.relayDocs.containsKey("relay_msg_1"))
      }

      mountRootUi(harness)
      waitUntilCondition {
        composeRule.onAllNodesWithTag("gate_reinit_keys_button").fetchSemanticsNodes().isNotEmpty()
      }

      composeRule.onNodeWithTag("nav_chats").assertDoesNotExist()
      composeRule
        .onNodeWithText(harness.context.getString(R.string.gate_local_identity_title))
        .performScrollTo()
        .assertIsDisplayed()
      composeRule.onNodeWithTag("gate_local_identity_note").performScrollTo().assertIsDisplayed()
      composeRule.onNodeWithTag("gate_reinit_keys_button").performScrollTo().assertIsDisplayed()
      composeRule.onNodeWithTag("gate_sign_out_button").performScrollTo().assertIsDisplayed()
    } finally {
      harness.close()
    }
  }

  @Test
  fun `reinitialize encryption keys handles recent-auth error then succeeds, restores identity, opens MainShell, and starts sync`() {
    val harness = createHarness()
    try {
      runBlocking {
        val sendRes =
          harness.chatRepo.sendEncryptedMessage(
            selfUid = harness.uid,
            selfDeviceId = harness.deviceId,
            peerUid = "uid_bob",
            peerName = "Bob",
            bodyText = "Hello",
          )
        assertTrue(sendRes is AmKaResult.Error)
        val errRes = sendRes as AmKaResult.Error
        assertTrue(errRes.cause is MissingLocalSignalIdentityException)
        assertFalse(errRes.message.contains("Local Signal identity store unavailable"))
        harness.chatRepo.clearMissingLocalIdentitySignal()
      }

      harness.gatePort.failReinitWithRecentAuth = true
      mountRootUi(harness)
      waitUntilCondition {
        composeRule.onAllNodesWithTag("gate_reinit_keys_button").fetchSemanticsNodes().isNotEmpty()
      }

      composeRule.onNodeWithTag("gate_reinit_keys_button").performScrollTo().performClick()
      waitUntilCondition {
        composeRule.onAllNodesWithTag("gate_error_message").fetchSemanticsNodes().isNotEmpty()
      }
      composeRule
        .onNodeWithText(harness.context.getString(R.string.gate_err_recent_auth_required))
        .assertIsDisplayed()
      assertTrue(harness.viewModel.uiState.value.gateState is AccountGateState.NeedsLocalIdentityRecovery)
      runBlocking {
        assertNull(harness.dbProvider.getDatabaseForUser(harness.uid).signalKeyDao().getIdentity(harness.uid))
      }

      harness.gatePort.failReinitWithRecentAuth = false
      composeRule.onNodeWithTag("gate_reinit_keys_button").performScrollTo().performClick()

      waitUntilCondition {
        composeRule.onAllNodesWithTag("nav_chats").fetchSemanticsNodes().isNotEmpty()
      }
      assertTrue(harness.viewModel.uiState.value.gateState is AccountGateState.Approved)
      runBlocking {
        val restoredIdentity =
          harness.dbProvider.getDatabaseForUser(harness.uid).signalKeyDao().getIdentity(harness.uid)
        assertNotNull(restoredIdentity)
        assertEquals(2, restoredIdentity!!.keyVersion)
      }
      assertEquals(harness.uid, harness.relayPort.syncObservedUid)
    } finally {
      harness.close()
    }
  }

  @Test
  fun `higher-priority gate states take precedence over NeedsLocalIdentityRecovery even when local Signal identity is missing`() {
    val harness = createHarness()
    try {
      runBlocking {
        // 1. DeletedTombstoned (via securityState.accountDeleted)
        harness.gatePort.secState.value =
          AmKaResult.Success(
            SecurityStateDoc(
              uid = harness.uid,
              bindingSeq = 2L,
              keyVersion = 2L,
              activeDeviceId = "REVOKED",
              accountDeleted = true,
            )
          )
        assertTrue(
          harness.authRepo.observeGateState().first { it !is AccountGateState.Loading } is
            AccountGateState.DeletedTombstoned
        )

        // 1b. DeletedTombstoned (via pendingDeletionUid)
        harness.gatePort.secState.value =
          AmKaResult.Success(SecurityStateDoc(uid = harness.uid, activeDeviceId = harness.deviceId))
        harness.prefsRepo.setPendingDeletionUid(harness.uid)
        assertTrue(
          harness.authRepo.observeGateState().first { it !is AccountGateState.Loading } is
            AccountGateState.DeletedTombstoned
        )
        harness.prefsRepo.setPendingDeletionUid(null)

        // 2. NeedsProfileCompletion (user doc null)
        harness.gatePort.userDocState.value = AmKaResult.Success(null)
        assertTrue(
          harness.authRepo.observeGateState().first { it !is AccountGateState.Loading } is
            AccountGateState.NeedsProfileCompletion
        )

        // 3. DeviceSuperseded (remote activeDeviceId != localDeviceId)
        harness.gatePort.userDocState.value =
          AmKaResult.Success(
            UserProfileDoc(
              uid = harness.uid,
              firstName = "Alice",
              lastName = "Karim",
              username = "alice_k",
              status = UserProfileDoc.STATUS_APPROVED,
            )
          )
        harness.gatePort.secState.value =
          AmKaResult.Success(
            SecurityStateDoc(
              uid = harness.uid,
              bindingSeq = 2L,
              keyVersion = 2L,
              activeDeviceId = "other_device_xyz",
            )
          )
        assertTrue(
          harness.authRepo.observeGateState().first { it !is AccountGateState.Loading } is
            AccountGateState.DeviceSuperseded
        )

        harness.gatePort.secState.value =
          AmKaResult.Success(
            SecurityStateDoc(uid = harness.uid, activeDeviceId = harness.deviceId)
          )

        // 4. PendingApproval / Rejected / Suspended take precedence over missing local identity
        listOf(
          UserProfileDoc.STATUS_PENDING to AccountGateState.PendingApproval::class,
          UserProfileDoc.STATUS_REJECTED to AccountGateState.Rejected::class,
          UserProfileDoc.STATUS_SUSPENDED to AccountGateState.Suspended::class,
        ).forEach { (status, expectedClass) ->
          harness.gatePort.userDocState.value =
            AmKaResult.Success(
              UserProfileDoc(
                uid = harness.uid,
                firstName = "Alice",
                lastName = "Karim",
                username = "alice_k",
                status = status,
              )
            )
          val emitted =
            harness.authRepo.observeGateState().first { it !is AccountGateState.Loading }
          assertTrue(
            "Expected $expectedClass for status=$status but got $emitted",
            expectedClass.isInstance(emitted),
          )
        }
      }
    } finally {
      harness.close()
    }
  }

  @Test
  fun `arabic localization renders Arabic recovery UI copy and localized error strings without raw English`() {
    val harness = createHarness(language = AppLanguage.ARABIC)
    try {
      harness.gatePort.failReinitWithRecentAuth = true

      mountRootUi(harness)
      waitUntilCondition {
        composeRule.onAllNodesWithTag("gate_reinit_keys_button").fetchSemanticsNodes().isNotEmpty()
      }

      composeRule.onNodeWithText("مفاتيح التشفير مفقودة على هذا الجهاز").performScrollTo().assertIsDisplayed()
      composeRule.onNodeWithText("إعادة تهيئة مفاتيح التشفير").performScrollTo().assertIsDisplayed()
      composeRule.onNodeWithText("تسجيل الخروج").performScrollTo().assertIsDisplayed()
      composeRule.onNodeWithTag("gate_local_identity_note").performScrollTo().assertIsDisplayed()

      composeRule.onNodeWithTag("gate_reinit_keys_button").performScrollTo().performClick()
      waitUntilCondition {
        composeRule.onAllNodesWithTag("gate_error_message").fetchSemanticsNodes().isNotEmpty()
      }
      composeRule
        .onNodeWithText("يتطلب هذا الإجراء الأمني تسجيل دخول حديثاً. يرجى تسجيل الخروج ثم إعادة تسجيل الدخول للمتابعة.")
        .assertIsDisplayed()
      composeRule.onNodeWithText("Local Signal identity store unavailable", substring = true).assertDoesNotExist()
      assertEquals(1, harness.gatePort.reinitCalls)
    } finally {
      harness.close()
    }
  }
}
