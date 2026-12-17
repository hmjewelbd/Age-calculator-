package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = LuminousGold,
    onPrimary = DarkGoldInk,
    primaryContainer = BronzeContainer,
    onPrimaryContainer = PaleGoldText,
    secondary = CeladonTeal,
    onSecondary = DarkTealInk,
    secondaryContainer = DeepTealContainer,
    onSecondaryContainer = MintTealText,
    tertiary = WarmCoralTertiary,
    onTertiary = DarkGoldInk,
    tertiaryContainer = DarkCoralContainer,
    onTertiaryContainer = PaleGoldText,
    background = MidnightObsidian,
    onBackground = LightOnDark,
    surface = SlateSurface,
    onSurface = LightOnDark,
    surfaceVariant = DeepSlateVariant,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = MidnightObsidian,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = Color(0xFF182030),
    surfaceContainerHigh = DeepSlateVariant,
    surfaceContainerHighest = Color(0xFF253147),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = WarmAmberPrimary,
    onPrimary = PurePaper,
    primaryContainer = AmberGoldContainer,
    onPrimaryContainer = DeepEspresso,
    secondary = TealSecondary,
    onSecondary = PurePaper,
    secondaryContainer = SoftTealContainer,
    onSecondaryContainer = DeepTealText,
    tertiary = ObsidianTertiary,
    onTertiary = PurePaper,
    tertiaryContainer = SlateContainer,
    onTertiaryContainer = ObsidianTertiary,
    background = IvoryBackground,
    onBackground = InkOnLight,
    surface = PurePaper,
    onSurface = InkOnLight,
    surfaceVariant = SandSurfaceVariant,
    onSurfaceVariant = MutedStone,
    surfaceContainerLowest = PurePaper,
    surfaceContainerLow = Color(0xFFF8F4EC),
    surfaceContainer = Color(0xFFF3EDE3),
    surfaceContainerHigh = SandSurfaceVariant,
    surfaceContainerHighest = Color(0xFFE7DFD2),
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = TerracottaError,
    errorContainer = SoftErrorContainer,
  )

val AppShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
  )

@Composable
fun AgeCalculatorTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AppShapes,
    content = content,
  )
}
