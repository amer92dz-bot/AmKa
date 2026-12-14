package com.amka.ubayusuf.core.firebase

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.AmKaApplication
import com.amka.ubayusuf.BuildConfig
import com.amka.ubayusuf.R
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FirebaseSparkInitializationTest {

  @Test
  fun `google services resources match amka-2011 and package com_amka_ubayusuf`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("com.amka.ubayusuf", BuildConfig.APPLICATION_ID)
    assertEquals("com.amka.ubayusuf", context.packageName)
    assertEquals("amka-2011", context.getString(R.string.project_id))
    assertEquals(
      "1:69317679317:android:2bdaa5301e719cbad62a5c",
      context.getString(R.string.google_app_id),
    )
    assertEquals(
      "69317679317-r5omnmsgi363eifhdagcn8jkuumuuktc.apps.googleusercontent.com",
      context.getString(R.string.default_web_client_id),
    )
  }

  @Test
  fun `application initializes FirebaseApp, FirebaseAuth, and default Firestore for amka-2011`() {
    val app = ApplicationProvider.getApplicationContext<AmKaApplication>()
    val provider = app.container.firebaseSparkProvider

    assertTrue("Expected Firebase default instances to initialize", provider.initializeDefaultInstances())
    assertTrue(provider.isConfigured)
    assertTrue(provider.isConnectedToExpectedProject)
    assertEquals("amka-2011", provider.projectId)
    assertEquals("1:69317679317:android:2bdaa5301e719cbad62a5c", provider.googleAppId)
    assertTrue(provider.hasGoogleWebClientId)

    val firebaseApp = provider.firebaseApp
    assertNotNull(firebaseApp)
    assertEquals(FirebaseApp.DEFAULT_APP_NAME, firebaseApp?.name)
    assertEquals("amka-2011", firebaseApp?.options?.projectId)

    assertNotNull("Expected FirebaseAuth instance", provider.auth)
    val firestore = provider.firestore
    assertNotNull("Expected default FirebaseFirestore instance", firestore)
    assertSame(FirebaseFirestore.getInstance(firebaseApp!!), firestore)
    assertEquals("amka-2011", firestore?.app?.options?.projectId)
  }
}
