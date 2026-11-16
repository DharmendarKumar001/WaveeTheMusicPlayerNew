package com.dharmendar.waveethemusicplayer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class WaveeCustomColors(
    val cardBackground: Color,
    val cardBorder: Color,
    val activeTrackBackground: Color,
    val badgeBackground: Color,
    val tagBackground: Color,
    val playButtonBackground: Color,
    val playButtonIcon: Color,
    val miniPlayerBackground: Color,
    val miniPlayerBorder: Color,
    val dotAccent: Color
)

val LocalWaveeCustomColors = staticCompositionLocalOf {
    WaveeCustomColors(
        cardBackground = Color.Unspecified,
        cardBorder = Color.Unspecified,
        activeTrackBackground = Color.Unspecified,
        badgeBackground = Color.Unspecified,
        tagBackground = Color.Unspecified,
        playButtonBackground = Color.Unspecified,
        playButtonIcon = Color.Unspecified,
        miniPlayerBackground = Color.Unspecified,
        miniPlayerBorder = Color.Unspecified,
        dotAccent = Color.Unspecified
    )
}

private val DarkWaveeCustomColors = WaveeCustomColors(
    cardBackground = DarkCardSurface,
    cardBorder = Color(0x1AFFFFFF),
    activeTrackBackground = DarkActiveTrackTint,
    badgeBackground = Color(0x33FFFFFF),
    tagBackground = Color(0x26FFFFFF),
    playButtonBackground = DarkPrimaryContainer,
    playButtonIcon = Color(0xFF15161C),
    miniPlayerBackground = DarkSurfaceContainerHigh,
    miniPlayerBorder = Color(0x1AFFFFFF),
    dotAccent = DarkPrimaryContainer
)

private val LightWaveeCustomColors = WaveeCustomColors(
    cardBackground = LightSurfaceContainerLowest,
    cardBorder = Color(0xFFE2E8F0),
    activeTrackBackground = LightActiveTrackTint,
    badgeBackground = Color(0x1A000000),
    tagBackground = Color(0x14000000),
    playButtonBackground = LightPrimaryContainer,
    playButtonIcon = Color.White,
    miniPlayerBackground = LightSurfaceContainerLowest,
    miniPlayerBorder = Color(0xFFE2E8F0),
    dotAccent = LightPrimaryContainer
)

val DarkColorScheme: ColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    inversePrimary = DarkInversePrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceTint = DarkSurfaceTint,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

val LightColorScheme: ColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    inversePrimary = LightInversePrimary,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceTint = LightSurfaceTint,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

object WaveeTheme {
    val customColors: WaveeCustomColors
        @Composable
        get() = LocalWaveeCustomColors.current
}

@Composable
fun WaveeTheMusicPlayerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val customColors = if (darkTheme) DarkWaveeCustomColors else LightWaveeCustomColors

    CompositionLocalProvider(
        LocalWaveeCustomColors provides customColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = WaveeShapes,
            content = content
        )
    }
}
