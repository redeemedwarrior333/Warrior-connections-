package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WarriorDarkColorScheme = darkColorScheme(
    primary = HotGlitterPink,
    onPrimary = ObsidianBlack,
    primaryContainer = DeepMagenta,
    onPrimaryContainer = IvoryWhite,
    secondary = ChampagneGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = GarnetContainerHigh,
    onSecondaryContainer = ChampagneGold,
    tertiary = RoseGold,
    onTertiary = ObsidianBlack,
    tertiaryContainer = DeepMagentaDark,
    onTertiaryContainer = RoseGoldSoft,
    background = ObsidianBlack,
    onBackground = IvoryWhite,
    surface = VelvetPlumSurface,
    onSurface = IvoryWhite,
    surfaceVariant = GarnetContainer,
    onSurfaceVariant = IvoryMuted,
    surfaceContainerLow = VelvetPlumSurface,
    surfaceContainer = GarnetContainer,
    surfaceContainerHigh = GarnetContainerHigh,
    outline = OutlinePlum,
    error = CrimsonAlert,
    onError = ObsidianBlack
)

private val WarriorLightColorScheme = lightColorScheme(
    primary = DeepMagenta,
    onPrimary = IvorySurfaceLight,
    primaryContainer = IvorySurfaceContainerLight,
    onPrimaryContainer = DeepMagentaDark,
    secondary = ChampagneGoldMuted,
    onSecondary = IvorySurfaceLight,
    secondaryContainer = IvorySurfaceContainerLight,
    onSecondaryContainer = PlumInkLight,
    tertiary = RoseGold,
    onTertiary = PlumInkLight,
    background = IvoryBackgroundLight,
    onBackground = PlumInkLight,
    surface = IvorySurfaceLight,
    onSurface = PlumInkLight,
    surfaceVariant = IvorySurfaceContainerLight,
    onSurfaceVariant = PlumMutedLight,
    outline = OutlinePlum,
    error = CrimsonAlert,
    onError = IvorySurfaceLight
)

val WarriorShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun WarriorConnectionsTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) WarriorDarkColorScheme else WarriorLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = WarriorTypography,
        shapes = WarriorShapes,
        content = content
    )
}
