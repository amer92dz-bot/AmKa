package com.amka.ubayusuf.core.i18n

import android.content.Context
import android.content.res.Configuration
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.amka.ubayusuf.core.preferences.AppLanguage
import java.util.Locale

data class ResolvedLocaleState(
  val locale: Locale,
  val isArabic: Boolean,
  val layoutDirection: LayoutDirection,
)

val LocalResolvedLocaleState = compositionLocalOf<ResolvedLocaleState?> { null }

data class CapturedAppLocale(
  val context: Context,
  val configuration: Configuration,
  val layoutDirection: LayoutDirection,
  val resolvedState: ResolvedLocaleState?,
  val activityResultRegistryOwner: ActivityResultRegistryOwner? = null,
)

@Composable
fun rememberCapturedAppLocale(): CapturedAppLocale {
  val context = LocalContext.current
  val configuration = LocalConfiguration.current
  val layoutDirection = LocalLayoutDirection.current
  val resolvedState = LocalResolvedLocaleState.current
  val activityResultRegistryOwner = LocalActivityResultRegistryOwner.current
  return remember(
    context,
    configuration,
    layoutDirection,
    resolvedState,
    activityResultRegistryOwner,
  ) {
    CapturedAppLocale(
      context = context,
      configuration = configuration,
      layoutDirection = layoutDirection,
      resolvedState = resolvedState,
      activityResultRegistryOwner = activityResultRegistryOwner,
    )
  }
}

@Composable
fun ProvideCapturedAppLocale(
  captured: CapturedAppLocale,
  content: @Composable () -> Unit,
) {
  val provided = buildList {
    add(LocalContext provides captured.context)
    add(LocalConfiguration provides captured.configuration)
    add(LocalLayoutDirection provides captured.layoutDirection)
    add(LocalResolvedLocaleState provides captured.resolvedState)
    if (captured.activityResultRegistryOwner != null) {
      add(LocalActivityResultRegistryOwner provides captured.activityResultRegistryOwner)
    }
  }
  CompositionLocalProvider(
    values = provided.toTypedArray(),
    content = content,
  )
}

fun resolveLocaleState(appLanguage: AppLanguage, systemLocale: Locale = Locale.getDefault()): ResolvedLocaleState {
  val locale =
    when (appLanguage) {
      AppLanguage.SYSTEM -> systemLocale
      AppLanguage.ENGLISH -> Locale.forLanguageTag("en")
      AppLanguage.ARABIC -> Locale.forLanguageTag("ar")
    }
  val isArabic = locale.language.equals("ar", ignoreCase = true)
  val direction = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
  return ResolvedLocaleState(locale = locale, isArabic = isArabic, layoutDirection = direction)
}

@Composable
fun LocalizedLayoutProvider(
  appLanguage: AppLanguage,
  content: @Composable (ResolvedLocaleState) -> Unit,
) {
  val baseContext = LocalContext.current
  val baseConfig = LocalConfiguration.current
  val activityResultRegistryOwner = LocalActivityResultRegistryOwner.current
  val systemLocale = baseConfig.locales.get(0) ?: Locale.getDefault()
  val resolved = remember(appLanguage, systemLocale) { resolveLocaleState(appLanguage, systemLocale) }

  val localizedContext: Context
  val localizedConfig: Configuration
  remember(baseContext, baseConfig, resolved.locale) {
    val configCopy = Configuration(baseConfig).apply {
      setLocale(resolved.locale)
      setLayoutDirection(resolved.locale)
    }
    val ctxCopy = baseContext.createConfigurationContext(configCopy)
    Pair(ctxCopy, configCopy)
  }.let { (ctxCopy, configCopy) ->
    localizedContext = ctxCopy
    localizedConfig = configCopy
  }

  val provided = buildList {
    add(LocalContext provides localizedContext)
    add(LocalConfiguration provides localizedConfig)
    add(LocalLayoutDirection provides resolved.layoutDirection)
    add(LocalResolvedLocaleState provides resolved)
    if (activityResultRegistryOwner != null) {
      add(LocalActivityResultRegistryOwner provides activityResultRegistryOwner)
    }
  }
  CompositionLocalProvider(
    values = provided.toTypedArray(),
  ) {
    content(resolved)
  }
}
