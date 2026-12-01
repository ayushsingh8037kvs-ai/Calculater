package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class CalculatorPalette(
  val displaySurface: Color,
  val displayBorder: Color,
  val digitKey: Color,
  val digitKeyText: Color,
  val functionKey: Color,
  val functionKeyText: Color,
  val operatorKey: Color,
  val operatorKeyText: Color,
  val equalsKey: Color,
  val equalsKeyText: Color,
  val clearKey: Color,
  val clearKeyText: Color,
  val scientificKey: Color,
  val scientificKeyText: Color,
  val accentBadge: Color,
  val isDark: Boolean,
)

private val LightCalculatorPalette = CalculatorPalette(
  displaySurface = LightDisplaySurface,
  displayBorder = LightDisplayBorder,
  digitKey = LightDigitKey,
  digitKeyText = LightDigitKeyText,
  functionKey = LightFunctionKey,
  functionKeyText = LightFunctionKeyText,
  operatorKey = LightOperatorKey,
  operatorKeyText = LightOperatorKeyText,
  equalsKey = LightEqualsKey,
  equalsKeyText = LightEqualsKeyText,
  clearKey = LightClearKey,
  clearKeyText = LightClearKeyText,
  scientificKey = LightScientificKey,
  scientificKeyText = LightScientificKeyText,
  accentBadge = LightAccentBadge,
  isDark = false,
)

private val DarkCalculatorPalette = CalculatorPalette(
  displaySurface = DarkDisplaySurface,
  displayBorder = DarkDisplayBorder,
  digitKey = DarkDigitKey,
  digitKeyText = DarkDigitKeyText,
  functionKey = DarkFunctionKey,
  functionKeyText = DarkFunctionKeyText,
  operatorKey = DarkOperatorKey,
  operatorKeyText = DarkOperatorKeyText,
  equalsKey = DarkEqualsKey,
  equalsKeyText = DarkEqualsKeyText,
  clearKey = DarkClearKey,
  clearKeyText = DarkClearKeyText,
  scientificKey = DarkScientificKey,
  scientificKeyText = DarkScientificKeyText,
  accentBadge = DarkAccentBadge,
  isDark = true,
)

val LocalCalculatorPalette = staticCompositionLocalOf { LightCalculatorPalette }

private val DarkColorScheme = darkColorScheme(
  primary = DarkEqualsKey,
  onPrimary = DarkEqualsKeyText,
  secondary = DarkOperatorKey,
  onSecondary = DarkOperatorKeyText,
  tertiary = DarkFunctionKey,
  onTertiary = DarkFunctionKeyText,
  background = DarkBackground,
  onBackground = DarkTextPrimary,
  surface = DarkSurface,
  onSurface = DarkTextPrimary,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkTextSecondary,
  outline = DarkDisplayBorder,
  error = DarkError,
)

private val LightColorScheme = lightColorScheme(
  primary = LightEqualsKey,
  onPrimary = LightEqualsKeyText,
  secondary = LightOperatorKey,
  onSecondary = LightOperatorKeyText,
  tertiary = LightFunctionKey,
  onTertiary = LightFunctionKeyText,
  background = LightBackground,
  onBackground = LightTextPrimary,
  surface = LightSurface,
  onSurface = LightTextPrimary,
  surfaceVariant = LightSurfaceVariant,
  onSurfaceVariant = LightTextSecondary,
  outline = LightDisplayBorder,
  error = LightError,
)

@Composable
fun CalculatorTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
  val palette = if (darkTheme) DarkCalculatorPalette else LightCalculatorPalette

  CompositionLocalProvider(LocalCalculatorPalette provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content,
    )
  }
}
