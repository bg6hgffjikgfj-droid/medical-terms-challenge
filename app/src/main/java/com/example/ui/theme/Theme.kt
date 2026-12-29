package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = MedicalBlueLight,
    onPrimary = DeepBlueInk,
    primaryContainer = MedicalBlueDark,
    onPrimaryContainer = SoftBlueTint,
    secondary = MedicalGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = EmeraldContainer,
    tertiary = WarmCoral,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF5D2418),
    onTertiaryContainer = CoralContainer,
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = Color(0xFF5C1515),
    onErrorContainer = AlertContainer,
    background = NightWardBg,
    onBackground = NightWardInk,
    surface = NightWardSurface,
    onSurface = NightWardInk,
    surfaceVariant = NightWardSurfaceVariant,
    onSurfaceVariant = Color(0xFFB3C7DC),
    outline = NightWardOutline
)

private val LightColorScheme = lightColorScheme(
    primary = MedicalBlue,
    onPrimary = Color.White,
    primaryContainer = SoftBlueTint,
    onPrimaryContainer = DeepBlueInk,
    secondary = MedicalGreen,
    onSecondary = Color.White,
    secondaryContainer = EmeraldContainer,
    onSecondaryContainer = EmeraldInk,
    tertiary = WarmCoral,
    onTertiary = Color.White,
    tertiaryContainer = CoralContainer,
    onTertiaryContainer = Color(0xFF6B2010),
    error = AlertCrimson,
    onError = Color.White,
    errorContainer = AlertContainer,
    onErrorContainer = Color(0xFF7F1D1D),
    background = PureWhite,
    onBackground = SlateInk,
    surface = CardSurface,
    onSurface = SlateInk,
    surfaceVariant = SoftClinicalSurface,
    onSurfaceVariant = MutedSlate,
    outline = ClinicalOutline
)

@Composable
fun MedicalChallengeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
