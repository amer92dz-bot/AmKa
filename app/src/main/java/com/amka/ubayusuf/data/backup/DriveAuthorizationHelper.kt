package com.amka.ubayusuf.data.backup

import android.app.Activity
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.amka.ubayusuf.core.backup.BackupFormatConstants
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.tasks.await

sealed interface DriveAuthOutcome {
  data class Authorized(val accessToken: String) : DriveAuthOutcome
  data class ResolutionRequired(val pendingIntent: PendingIntent) : DriveAuthOutcome
  data object Denied : DriveAuthOutcome
  data class Failed(val message: String? = null) : DriveAuthOutcome
}

/**
 * Handles incremental OAuth consent for Google Drive `appDataFolder` scope ONLY.
 *
 * Normal app sign-in (Jetpack Credential Manager) never requests Drive permissions; this helper
 * is invoked exclusively when the user explicitly starts a Google Drive backup or restore action.
 * Access tokens are kept purely in memory for the single operation and never persisted or logged.
 */
class DriveAuthorizationHelper {

  suspend fun requestDriveAppDataAccess(activityContext: Context): DriveAuthOutcome {
    val request =
      AuthorizationRequest.builder()
        .setRequestedScopes(listOf(Scope(BackupFormatConstants.DRIVE_APPDATA_SCOPE)))
        .build()
    return try {
      val result = Identity.getAuthorizationClient(activityContext).authorize(request).await()
      val pendingIntent = result.pendingIntent
      if (result.hasResolution() && pendingIntent != null) {
        DriveAuthOutcome.ResolutionRequired(pendingIntent)
      } else {
        val token = result.accessToken?.takeIf { it.isNotBlank() }
        if (token != null) {
          DriveAuthOutcome.Authorized(token)
        } else {
          DriveAuthOutcome.Denied
        }
      }
    } catch (e: ApiException) {
      if (e.statusCode == CommonStatusCodes.CANCELED || e.statusCode == CommonStatusCodes.SIGN_IN_REQUIRED) {
        DriveAuthOutcome.Denied
      } else {
        DriveAuthOutcome.Failed(e.localizedMessage)
      }
    } catch (e: Exception) {
      DriveAuthOutcome.Failed(e.localizedMessage)
    }
  }

  fun handleAuthorizationResult(
    activityContext: Context,
    resultCode: Int,
    data: Intent?,
  ): DriveAuthOutcome {
    if (resultCode != Activity.RESULT_OK || data == null) {
      return DriveAuthOutcome.Denied
    }
    return try {
      val result = Identity.getAuthorizationClient(activityContext).getAuthorizationResultFromIntent(data)
      val token = result.accessToken?.takeIf { it.isNotBlank() }
      if (token != null) {
        DriveAuthOutcome.Authorized(token)
      } else {
        DriveAuthOutcome.Denied
      }
    } catch (e: ApiException) {
      if (e.statusCode == CommonStatusCodes.CANCELED) {
        DriveAuthOutcome.Denied
      } else {
        DriveAuthOutcome.Failed(e.localizedMessage)
      }
    } catch (e: Exception) {
      DriveAuthOutcome.Failed(e.localizedMessage)
    }
  }
}
