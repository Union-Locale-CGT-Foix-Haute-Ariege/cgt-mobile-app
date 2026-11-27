package com.example.cgtfoixhauteariege.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Charte graphique officielle Rouge CGT (alignée sur cgt-wp-theme : #D20012)
val CgtRed = Color(0xFFD20012)
val CgtDarkRed = Color(0xFFA8000E)
val CgtRedSoft = Color(0x14D20012)
val CgtLightRedContainer = Color(0xFFFFDAD8)
val CgtOnLightRedContainer = Color(0xFF410002)

// Couleurs fonctionnelles (Grille des 13 timbres & Alertes)
val CgtStampPaidGreen = Color(0xFF1B873F)
val CgtStampDueOrange = Color(0xFFE66A00)
val CgtStampFutureGrey = Color(0xFF787D85)
val CgtGoldAccent = Color(0xFFFFC107)

// Surfaces, textes et bordures alignés sur cgt-wp-theme (fond doux #F1F3F5 + cartes blanches #FFFFFF)
val CgtBackgroundLight = Color(0xFFFFFFFF)
val CgtSurfaceSoft = Color(0xFFF1F3F5)
val CgtSurfaceLight = Color(0xFFFFFFFF)
val CgtDarkHeader = Color(0xFF1C1E21)
val CgtDarkHeaderMuted = Color(0xFFCBD5E1)
val CgtTextMain = Color(0xFF1A1A1A)
val CgtTextMuted = Color(0xFF4A5568)
val CgtBorderCard = Color(0xFFCBD5E1)
val CgtBorderSubtle = Color(0xFFE2E8F0)
val CgtOnSurfaceLight = CgtTextMain

// Couleurs sémantiques des types d'événements du calendrier (cgt-wp-calendar)
val CgtEventStrikeRed = Color(0xFFD20012)
val CgtEventTrainingTeal = Color(0xFF0F766E)
val CgtEventConvivialityAmber = Color(0xFFB45309)
val CgtEventInstanceBlue = Color(0xFF1D4ED8)

val CgtBackgroundDark = Color(0xFF141618)
val CgtSurfaceDark = CgtDarkHeader
val CgtOnSurfaceDark = Color(0xFFF1F3F5)

object CgtRadius {
    val Button = 8.dp
    val Card = 12.dp
    val Panel = 14.dp
    val Pill = 999.dp
}

private val LightColorScheme = lightColorScheme(
    primary = CgtRed,
    onPrimary = Color.White,
    primaryContainer = CgtLightRedContainer,
    onPrimaryContainer = CgtOnLightRedContainer,
    secondary = CgtDarkRed,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE9E8),
    onSecondaryContainer = CgtOnLightRedContainer,
    tertiary = CgtStampPaidGreen,
    onTertiary = Color.White,
    background = CgtSurfaceSoft,
    onBackground = CgtTextMain,
    surface = CgtBackgroundLight,
    onSurface = CgtTextMain,
    surfaceVariant = CgtSurfaceSoft,
    onSurfaceVariant = CgtTextMuted,
    outline = CgtBorderCard,
    outlineVariant = CgtBorderSubtle,
    error = CgtRed,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF5449),
    onPrimary = Color(0xFF690003),
    primaryContainer = CgtRed,
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFFFB4AC),
    onSecondary = Color(0xFF561E19),
    tertiary = Color(0xFF67DB88),
    background = CgtBackgroundDark,
    onBackground = CgtOnSurfaceDark,
    surface = CgtSurfaceDark,
    onSurface = CgtOnSurfaceDark,
    surfaceVariant = Color(0xFF282B30),
    onSurfaceVariant = CgtDarkHeaderMuted,
    outline = Color(0xFF3E444D),
    outlineVariant = Color(0xFF2D3239)
)

@Composable
fun CgtFoixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
