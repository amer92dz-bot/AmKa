package com.amka.ubayusuf.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.amka.ubayusuf.ui.theme.AmKaAvatarDarkPalette
import com.amka.ubayusuf.ui.theme.AmKaAvatarLightPalette
import com.amka.ubayusuf.ui.theme.AvatarColorPair
import com.amka.ubayusuf.ui.theme.LocalAmKaDarkTheme
import java.util.Locale

fun resolveAvatarInitial(
  firstName: String?,
  displayName: String?,
): String {
  val source =
    firstName?.trim()?.takeIf { it.isNotEmpty() }
      ?: displayName?.trim()?.takeIf { it.isNotEmpty() }
      ?: return "?"
  val firstCodePoint = source.codePointAt(0)
  return String(Character.toChars(firstCodePoint)).uppercase(Locale.getDefault())
}

fun resolveAvatarColorPair(
  uid: String,
  isDarkTheme: Boolean,
): AvatarColorPair {
  val palette = if (isDarkTheme) AmKaAvatarDarkPalette else AmKaAvatarLightPalette
  val index = Math.floorMod(uid.hashCode(), palette.size)
  return palette[index]
}

@Composable
fun AmKaAvatar(
  uid: String,
  displayName: String,
  photoUrl: String?,
  modifier: Modifier = Modifier,
  firstName: String? = null,
  size: Dp = 44.dp,
) {
  val trimmedUrl = remember(photoUrl) { photoUrl?.trim()?.takeIf { it.isNotEmpty() } }
  val initial = remember(firstName, displayName) { resolveAvatarInitial(firstName, displayName) }
  val isDarkTheme = LocalAmKaDarkTheme.current
  val colorPair = remember(uid, isDarkTheme) { resolveAvatarColorPair(uid = uid, isDarkTheme = isDarkTheme) }

  val description =
    displayName.trim().ifEmpty { firstName?.trim().orEmpty() }.ifEmpty { initial }

  Box(
    modifier = modifier.size(size).clip(CircleShape),
    contentAlignment = Alignment.Center,
  ) {
    if (trimmedUrl != null) {
      SubcomposeAsyncImage(
        model =
          ImageRequest.Builder(LocalContext.current)
            .data(trimmedUrl)
            .crossfade(true)
            .build(),
        contentDescription = description,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
        loading = {
          AvatarNeutralPlaceholder()
        },
        error = {
          AvatarInitialFallback(
            initial = initial,
            colorPair = colorPair,
            size = size,
          )
        },
        success = {
          SubcomposeAsyncImageContent(
            modifier = Modifier.fillMaxSize().testTag("amka_avatar_image")
          )
        },
      )
    } else {
      AvatarInitialFallback(
        initial = initial,
        colorPair = colorPair,
        size = size,
      )
    }
  }
}

@Composable
private fun AvatarNeutralPlaceholder() {
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(MaterialTheme.colorScheme.surfaceVariant)
        .testTag("amka_avatar_placeholder")
  )
}

@Composable
private fun AvatarInitialFallback(
  initial: String,
  colorPair: AvatarColorPair,
  size: Dp,
) {
  val letterStyle =
    when {
      size >= 52.dp -> MaterialTheme.typography.titleLarge
      size >= 36.dp -> MaterialTheme.typography.titleMedium
      size >= 28.dp -> MaterialTheme.typography.titleSmall
      else -> MaterialTheme.typography.labelMedium
    }
  Box(
    modifier =
      Modifier.fillMaxSize()
        .background(colorPair.container)
        .testTag("amka_avatar_fallback"),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = initial,
      style = letterStyle,
      color = colorPair.content,
      maxLines = 1,
    )
  }
}
