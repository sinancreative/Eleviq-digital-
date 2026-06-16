package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
  primary = EleviqVibrantPurple,
  secondary = EleviqDeepPurple,
  tertiary = EleviqGold,
  background = EleviqDarkBg,
  surface = EleviqSurface,
  onPrimary = Color.White,
  onSecondary = Color.White,
  onBackground = Color.White,
  onSurface = EleviqTextPrimary,
  secondaryContainer = EleviqDeepPurple,
  onSecondaryContainer = Color.White,
  surfaceVariant = EleviqSurface,
  onSurfaceVariant = EleviqTextSecondary
)

private val LightColorScheme = DarkColorScheme // Keep premium dark theme as the master style

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark theme to preserve futuristic agency aesthetic
  dynamicColor: Boolean = false, // Disable dynamic colors to preserve branded purple & gold
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else DarkColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
