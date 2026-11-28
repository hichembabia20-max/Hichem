package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
  primary = EmeraldPrimary,
  onPrimary = OnEmeraldPrimary,
  primaryContainer = EmeraldContainer,
  onPrimaryContainer = OnEmeraldContainer,
  secondary = TerracottaSecondary,
  onSecondary = OnTerracottaSecondary,
  secondaryContainer = TerracottaContainer,
  onSecondaryContainer = OnTerracottaContainer,
  tertiary = SaffronTertiary,
  onTertiary = OnSaffronTertiary,
  tertiaryContainer = SaffronContainer,
  onTertiaryContainer = OnSaffronContainer,
  background = WarmIvoryBackground,
  onBackground = InkCharcoal,
  surface = WarmCreamSurface,
  onSurface = InkCharcoal,
  surfaceVariant = WarmSandSurfaceVariant,
  onSurfaceVariant = MutedOliveText,
  outline = SubtleSandOutline,
)

private val DarkColorScheme = darkColorScheme(
  primary = DarkEmeraldPrimary,
  onPrimary = DarkOnEmeraldPrimary,
  primaryContainer = DarkEmeraldContainer,
  onPrimaryContainer = DarkOnEmeraldContainer,
  secondary = DarkTerracottaSecondary,
  onSecondary = DarkOnTerracottaSecondary,
  secondaryContainer = DarkTerracottaContainer,
  onSecondaryContainer = DarkOnTerracottaContainer,
  tertiary = DarkSaffronTertiary,
  onTertiary = DarkOnSaffronTertiary,
  tertiaryContainer = DarkSaffronContainer,
  onTertiaryContainer = DarkOnSaffronContainer,
  background = OasisNightBackground,
  onBackground = MoonlightIvory,
  surface = OasisCardSurface,
  onSurface = MoonlightIvory,
  surfaceVariant = OasisSurfaceVariant,
  onSurfaceVariant = MutedSageText,
  outline = OasisOutline,
)

val AbjadShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(18.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun AbjadTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  MaterialTheme(
    colorScheme = colorScheme,
    typography = AppTypography,
    shapes = AbjadShapes,
    content = content,
  )
}
