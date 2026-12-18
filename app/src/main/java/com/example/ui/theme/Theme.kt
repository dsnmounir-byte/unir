package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val NabdDarkColorScheme =
  darkColorScheme(
    primary = NabdSkyPrimary,
    onPrimary = Color(0xFF061624),
    primaryContainer = NabdSkyContainer,
    onPrimaryContainer = NabdSkyPrimary,
    secondary = NabdIndigoSecondary,
    onSecondary = Color(0xFF0D1030),
    secondaryContainer = NabdIndigoContainer,
    onSecondaryContainer = NabdIndigoSecondary,
    tertiary = NabdBookmarkAmber,
    background = NabdBackground,
    onBackground = NabdTextPrimary,
    surface = NabdSurface,
    onSurface = NabdTextPrimary,
    surfaceVariant = NabdSurfaceVariant,
    onSurfaceVariant = NabdTextSecondary,
    surfaceContainerLowest = NabdBackground,
    surfaceContainerLow = NabdSurface,
    surfaceContainer = NabdSurfaceVariant,
    surfaceContainerHigh = NabdSurfaceElevated,
    surfaceContainerHighest = NabdSurfaceElevated,
    outline = NabdOutline,
    outlineVariant = NabdOutlineSubtle,
    error = NabdErrorRed,
  )

private val NabdShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
  )

@Composable
fun NabdTheme(content: @Composable () -> Unit) {
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    MaterialTheme(
      colorScheme = NabdDarkColorScheme,
      typography = NabdTypography,
      shapes = NabdShapes,
      content = content,
    )
  }
}
