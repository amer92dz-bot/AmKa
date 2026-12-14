package com.amka.ubayusuf.core.firebase

import android.content.Context
import android.util.Log
import com.amka.ubayusuf.R
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

/**
 * Provides zero-cost Firebase Spark instances targeting ONLY the `(default)` Firestore database
 * of the AmKa Firebase project (`amka-2011`).
 */
class FirebaseSparkProvider(private val context: Context) {

  private val appContext = context.applicationContext

  val firebaseApp: FirebaseApp? by lazy {
    val existing = FirebaseApp.getApps(appContext).firstOrNull()
    if (existing != null) return@lazy existing
    runCatching { FirebaseApp.initializeApp(appContext) }
      .onFailure {
        Log.e("AmKaSpark", "FirebaseApp initialization failed: ${it.message}", it)
      }
      .getOrNull()
  }

  val projectId: String?
    get() = firebaseApp?.options?.projectId

  val googleAppId: String?
    get() = firebaseApp?.options?.applicationId

  val isConnectedToExpectedProject: Boolean
    get() = projectId == EXPECTED_PROJECT_ID

  val webClientId: String? by lazy {
    runCatching { appContext.getString(R.string.default_web_client_id) }
      .getOrNull()
      ?.takeIf { it.isNotBlank() }
  }

  val hasGoogleWebClientId: Boolean
    get() = webClientId != null

  val auth: FirebaseAuth? by lazy {
    firebaseApp?.let { app ->
      runCatching { FirebaseAuth.getInstance(app) }
        .onFailure { Log.e("AmKaSpark", "FirebaseAuth initialization failed: ${it.message}", it) }
        .getOrNull()
    }
  }

  val firestore: FirebaseFirestore? by lazy {
    firebaseApp?.let { app ->
      runCatching {
          // Spark-only invariant: ALWAYS use the `(default)` Firestore instance, never a named DB.
          FirebaseFirestore.getInstance(app).apply {
            firestoreSettings =
              FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                .build()
          }
        }
        .onFailure {
          Log.e("AmKaSpark", "Default FirebaseFirestore initialization failed: ${it.message}", it)
        }
        .getOrNull()
    }
  }

  val isConfigured: Boolean
    get() = firebaseApp != null && isConnectedToExpectedProject && auth != null && firestore != null

  /**
   * Eagerly initializes FirebaseApp, FirebaseAuth, and the `(default)` FirebaseFirestore instance
   * and verifies the connected Firebase project ID matches `amka-2011`.
   */
  fun initializeDefaultInstances(): Boolean {
    val app = firebaseApp
    if (app == null) {
      Log.e("AmKaSpark", "FirebaseApp is null; check app/google-services.json.")
      return false
    }
    if (app.options.projectId != EXPECTED_PROJECT_ID) {
      Log.e(
        "AmKaSpark",
        "Unexpected Firebase projectId=${app.options.projectId}; expected $EXPECTED_PROJECT_ID.",
      )
      return false
    }
    val authReady = auth != null
    val firestoreReady = firestore != null
    Log.i(
      "AmKaSpark",
      "Initialized Firebase Spark project=${app.options.projectId} appId=${app.options.applicationId} auth=$authReady firestore=$firestoreReady",
    )
    return authReady && firestoreReady
  }

  companion object {
    const val EXPECTED_PROJECT_ID = "amka-2011"
  }
}
