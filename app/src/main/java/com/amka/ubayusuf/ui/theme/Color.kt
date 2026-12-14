package com.amka.ubayusuf.ui.theme

import androidx.compose.ui.graphics.Color

// Deep Mediterranean Teal & Warm Sand family palette (Light + Dark)
val TealPrimaryLight = Color(0xFF0E6869)
val TealOnPrimaryLight = Color(0xFFFFFFFF)
val TealPrimaryContainerLight = Color(0xFFB8F0EE)
val TealOnPrimaryContainerLight = Color(0xFF002021)

val SageSecondaryLight = Color(0xFF3E6363)
val SageOnSecondaryLight = Color(0xFFFFFFFF)
val SageSecondaryContainerLight = Color(0xFFCFE8E7)
val SageOnSecondaryContainerLight = Color(0xFF082020)

val SandTertiaryLight = Color(0xFF9C6615)
val SandOnTertiaryLight = Color(0xFFFFFFFF)
val SandTertiaryContainerLight = Color(0xFFFFDEAE)
val SandOnTertiaryContainerLight = Color(0xFF321C00)

val BackgroundLight = Color(0xFFF6F9F8)
val OnBackgroundLight = Color(0xFF151D1D)
val SurfaceLight = Color(0xFFFBFDFC)
val OnSurfaceLight = Color(0xFF151D1D)
val SurfaceVariantLight = Color(0xFFDBE5E4)
val OnSurfaceVariantLight = Color(0xFF3F4948)
val OutlineLight = Color(0xFF6F7978)
val ErrorLight = Color(0xFFBA1A1A)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDAD6)
val OnErrorContainerLight = Color(0xFF410002)

// Dark Theme Tokens
val TealPrimaryDark = Color(0xFF5BD7D9)
val TealOnPrimaryDark = Color(0xFF003738)
val TealPrimaryContainerDark = Color(0xFF004F51)
val TealOnPrimaryContainerDark = Color(0xFFB8F0EE)

val SageSecondaryDark = Color(0xFFB0CCCC)
val SageOnSecondaryDark = Color(0xFF1B3535)
val SageSecondaryContainerDark = Color(0xFF314B4C)
val SageOnSecondaryContainerDark = Color(0xFFCFE8E7)

val SandTertiaryDark = Color(0xFFF3BF6F)
val SandOnTertiaryDark = Color(0xFF4F3000)
val SandTertiaryContainerDark = Color(0xFF704800)
val SandOnTertiaryContainerDark = Color(0xFFFFDEAE)

val BackgroundDark = Color(0xFF0D1414)
val OnBackgroundDark = Color(0xFFDFE5E4)
val SurfaceDark = Color(0xFF111919)
val OnSurfaceDark = Color(0xFFDFE5E4)
val SurfaceVariantDark = Color(0xFF3A4544)
val OnSurfaceVariantDark = Color(0xFFBEC9C8)
val OutlineDark = Color(0xFF889392)
val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)
val ErrorContainerDark = Color(0xFF93000A)
val OnErrorContainerDark = Color(0xFFFFDAD6)

val OnlineIndicatorLight = Color(0xFF16A34A)
val OnlineIndicatorDark = Color(0xFF4ADE80)

data class AvatarColorPair(
  val container: Color,
  val content: Color,
)

val AmKaAvatarLightPalette =
  listOf(
    AvatarColorPair(container = TealPrimaryContainerLight, content = TealOnPrimaryContainerLight),
    AvatarColorPair(container = Color(0xFFDCE1FF), content = Color(0xFF0E1A4D)),
    AvatarColorPair(container = Color(0xFFF3DAFF), content = Color(0xFF330D47)),
    AvatarColorPair(container = Color(0xFFFFDAD0), content = Color(0xFF3F1006)),
    AvatarColorPair(container = Color(0xFFD7F0C4), content = Color(0xFF122806)),
    AvatarColorPair(container = Color(0xFFFFE0B2), content = Color(0xFF3B2000)),
    AvatarColorPair(container = Color(0xFFD5E7EB), content = Color(0xFF092024)),
  )

val AmKaAvatarDarkPalette =
  listOf(
    AvatarColorPair(container = TealPrimaryContainerDark, content = TealOnPrimaryContainerDark),
    AvatarColorPair(container = Color(0xFF27346F), content = Color(0xFFDCE1FF)),
    AvatarColorPair(container = Color(0xFF4C2263), content = Color(0xFFF3DAFF)),
    AvatarColorPair(container = Color(0xFF692416), content = Color(0xFFFFDAD0)),
    AvatarColorPair(container = Color(0xFF234115), content = Color(0xFFD7F0C4)),
    AvatarColorPair(container = Color(0xFF5C3800), content = Color(0xFFFFE0B2)),
    AvatarColorPair(container = Color(0xFF1E3A40), content = Color(0xFFD5E7EB)),
  )

