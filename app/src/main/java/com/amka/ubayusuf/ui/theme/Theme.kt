package com.amka.ubayusuf.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.amka.ubayusuf.core.i18n.CapturedAppLocale
import com.amka.ubayusuf.core.i18n.LocalResolvedLocaleState
import com.amka.ubayusuf.core.i18n.ProvideCapturedAppLocale
import com.amka.ubayusuf.core.i18n.rememberCapturedAppLocale
import com.amka.ubayusuf.core.preferences.ThemeMode
import java.util.Locale

data class AmKaThemeState(
  val themeMode: ThemeMode,
  val isArabic: Boolean,
  val isDarkTheme: Boolean,
)

val LocalAmKaDarkTheme = staticCompositionLocalOf { false }

val LocalAmKaThemeState =
  staticCompositionLocalOf {
    AmKaThemeState(themeMode = ThemeMode.SYSTEM, isArabic = false, isDarkTheme = false)
  }

data class AmKaWindowScope(
  val locale: CapturedAppLocale,
  val themeState: AmKaThemeState,
)

@Composable
fun rememberAmKaWindowScope(): AmKaWindowScope {
  val locale = rememberCapturedAppLocale()
  val themeState = LocalAmKaThemeState.current
  return remember(locale, themeState) {
    AmKaWindowScope(locale = locale, themeState = themeState)
  }
}

@Composable
fun ProvideAmKaWindowScope(
  scope: AmKaWindowScope,
  content: @Composable () -> Unit,
) {
  ProvideCapturedAppLocale(scope.locale) {
    AmKaTheme(
      themeMode = scope.themeState.themeMode,
      isArabic = scope.themeState.isArabic,
    ) {
      content()
    }
  }
}

@Composable
fun AmKaAlertDialog(
  onDismissRequest: () -> Unit,
  confirmButton: @Composable () -> Unit,
  dismissButton: (@Composable () -> Unit)? = null,
  icon: (@Composable () -> Unit)? = null,
  title: (@Composable () -> Unit)? = null,
  text: (@Composable () -> Unit)? = null,
  containerColor: Color = MaterialTheme.colorScheme.surface,
  properties: DialogProperties = DialogProperties(),
) {
  val windowScope = rememberAmKaWindowScope()
  ProvideAmKaWindowScope(windowScope) {
    AlertDialog(
      onDismissRequest = onDismissRequest,
      containerColor = containerColor,
      properties = properties,
      icon =
        icon?.let { iconContent ->
          {
            ProvideAmKaWindowScope(windowScope) {
              iconContent()
            }
          }
        },
      title =
        title?.let { titleContent ->
          {
            ProvideAmKaWindowScope(windowScope) {
              ProvideTextStyle(MaterialTheme.typography.headlineSmall) {
                titleContent()
              }
            }
          }
        },
      text =
        text?.let { textContent ->
          {
            ProvideAmKaWindowScope(windowScope) {
              ProvideTextStyle(MaterialTheme.typography.bodyMedium) {
                textContent()
              }
            }
          }
        },
      confirmButton = {
        ProvideAmKaWindowScope(windowScope) {
          ProvideTextStyle(MaterialTheme.typography.labelLarge) {
            confirmButton()
          }
        }
      },
      dismissButton =
        dismissButton?.let { dismissContent ->
          {
            ProvideAmKaWindowScope(windowScope) {
              ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                dismissContent()
              }
            }
          }
        },
    )
  }
}

private val AmKaDarkColorScheme =
  darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = TealOnPrimaryDark,
    primaryContainer = TealPrimaryContainerDark,
    onPrimaryContainer = TealOnPrimaryContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = SageOnSecondaryDark,
    secondaryContainer = SageSecondaryContainerDark,
    onSecondaryContainer = SageOnSecondaryContainerDark,
    tertiary = SandTertiaryDark,
    onTertiary = SandOnTertiaryDark,
    tertiaryContainer = SandTertiaryContainerDark,
    onTertiaryContainer = SandOnTertiaryContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
  )

private val AmKaLightColorScheme =
  lightColorScheme(
    primary = TealPrimaryLight,
    onPrimary = TealOnPrimaryLight,
    primaryContainer = TealPrimaryContainerLight,
    onPrimaryContainer = TealOnPrimaryContainerLight,
    secondary = SageSecondaryLight,
    onSecondary = SageOnSecondaryLight,
    secondaryContainer = SageSecondaryContainerLight,
    onSecondaryContainer = SageOnSecondaryContainerLight,
    tertiary = SandTertiaryLight,
    onTertiary = SandOnTertiaryLight,
    tertiaryContainer = SandTertiaryContainerLight,
    onTertiaryContainer = SandOnTertiaryContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
  )

private val AmKaShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun AmKaTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  isArabic: Boolean? = null,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val darkTheme =
    when (themeMode) {
      ThemeMode.SYSTEM -> isSystemInDarkTheme()
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  val providedLocaleState = LocalResolvedLocaleState.current
  val layoutDir = LocalLayoutDirection.current
  val activeLocale = LocalConfiguration.current.locales.get(0) ?: Locale.getDefault()
  val resolvedIsArabic =
    isArabic
      ?: providedLocaleState?.isArabic
      ?: (layoutDir == LayoutDirection.Rtl || activeLocale.language.equals("ar", ignoreCase = true))

  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> AmKaDarkColorScheme
      else -> AmKaLightColorScheme
    }

  val typography = remember(resolvedIsArabic) { amkaTypography(isArabic = resolvedIsArabic) }
  val themeState =
    remember(themeMode, resolvedIsArabic, darkTheme) {
      AmKaThemeState(themeMode = themeMode, isArabic = resolvedIsArabic, isDarkTheme = darkTheme)
    }

  CompositionLocalProvider(
    LocalAmKaDarkTheme provides darkTheme,
    LocalAmKaThemeState provides themeState,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = typography,
      shapes = AmKaShapes,
    ) {
      CompositionLocalProvider(
        LocalTextStyle provides MaterialTheme.typography.bodyLarge,
        content = content,
      )
    }
  }
}
