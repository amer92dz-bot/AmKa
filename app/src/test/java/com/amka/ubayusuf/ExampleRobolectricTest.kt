package com.amka.ubayusuf

import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.amka.ubayusuf.core.i18n.resolveLocaleState
import com.amka.ubayusuf.core.preferences.AppLanguage
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `applicationId and namespace resolve to com_amka_ubayusuf`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("com.amka.ubayusuf", BuildConfig.APPLICATION_ID)
    assertEquals("com.amka.ubayusuf", context.packageName)
  }

  @Test
  fun `app name matches AmKa in default and arabic resources`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    assertEquals("AmKa", context.getString(R.string.app_name))

    val arConfig = Configuration(context.resources.configuration).apply {
      setLocale(Locale.forLanguageTag("ar"))
    }
    val arContext = context.createConfigurationContext(arConfig)
    assertFalse(arContext.getString(R.string.auth_welcome_title).isBlank())
    assertEquals("العربية (RTL)", arContext.getString(R.string.settings_lang_arabic))
  }

  @Test
  fun `resolveLocaleState enforces RTL for Arabic and LTR for English`() {
    val arState = resolveLocaleState(AppLanguage.ARABIC, Locale.ENGLISH)
    assertTrue(arState.isArabic)
    assertEquals(LayoutDirection.Rtl, arState.layoutDirection)

    val enState = resolveLocaleState(AppLanguage.ENGLISH, Locale.forLanguageTag("ar"))
    assertFalse(enState.isArabic)
    assertEquals(LayoutDirection.Ltr, enState.layoutDirection)

    val sysArState = resolveLocaleState(AppLanguage.SYSTEM, Locale.forLanguageTag("ar"))
    assertTrue(sysArState.isArabic)
    assertEquals(LayoutDirection.Rtl, sysArState.layoutDirection)
  }
}
