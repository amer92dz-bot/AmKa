package com.amka.ubayusuf.core.firebase

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.GoogleAuthProvider
import java.security.MessageDigest
import java.util.UUID
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

sealed interface GoogleSignInOutcome {
  data class Success(val credential: AuthCredential) : GoogleSignInOutcome
  data object Cancelled : GoogleSignInOutcome
  data class Failure(val message: String) : GoogleSignInOutcome
}

class CredentialAuthHelper(private val sparkProvider: FirebaseSparkProvider) {

  suspend fun requestGoogleSignIn(activityContext: Context): GoogleSignInOutcome {
    val webClientId = sparkProvider.webClientId
    if (!sparkProvider.isConfigured || webClientId.isNullOrBlank()) {
      return GoogleSignInOutcome.Failure(
        "Google Sign-In requires google-services.json with a configured OAuth web client ID."
      )
    }

    return try {
      val credentialManager = CredentialManager.create(activityContext)
      val rawNonce = UUID.randomUUID().toString()
      val hashedNonce = sha256Hex(rawNonce)

      // Separate GetCredentialRequest containing ONLY GetSignInWithGoogleOption for button clicks.
      val signInOption =
        GetSignInWithGoogleOption.Builder(webClientId)
          .setNonce(hashedNonce)
          .build()

      val request = GetCredentialRequest.Builder().addCredentialOption(signInOption).build()
      val response: GetCredentialResponse =
        credentialManager.getCredential(context = activityContext, request = request)

      val credential = response.credential
      if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
      ) {
        val googleIdCred = GoogleIdTokenCredential.createFrom(credential.data)
        val firebaseCred = GoogleAuthProvider.getCredential(googleIdCred.idToken, null)
        GoogleSignInOutcome.Success(firebaseCred)
      } else {
        GoogleSignInOutcome.Failure("Unsupported credential type returned.")
      }
    } catch (_: GetCredentialCancellationException) {
      GoogleSignInOutcome.Cancelled
    } catch (_: NoCredentialException) {
      GoogleSignInOutcome.Failure("No Google account available on this device.")
    } catch (e: GetCredentialException) {
      Log.w("AmKaAuth", "Google sign-in credential error: ${e.message}")
      GoogleSignInOutcome.Failure(e.localizedMessage ?: "Unable to retrieve Google credential.")
    } catch (e: Exception) {
      val unwrapped = unwrapFirebaseException(e)
      GoogleSignInOutcome.Failure(unwrapped.localizedMessage ?: "Google Sign-In failed.")
    }
  }

  suspend fun clearCredentialState(context: Context) {
    withContext(NonCancellable) {
      runCatching {
        CredentialManager.create(context.applicationContext)
          .clearCredentialState(ClearCredentialStateRequest())
      }
    }
  }

  private fun sha256Hex(input: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
  }
}
