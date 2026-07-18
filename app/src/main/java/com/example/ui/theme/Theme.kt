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

private val NaturalColorScheme =
  lightColorScheme(
    primary = NaturalPrimary,
    secondary = NaturalSecondary,
    background = NaturalBackground,
    surface = NaturalSurface,
    surfaceVariant = NaturalSurfaceVariant,
    onPrimary = Color.White,
    onSecondary = NaturalTextPrimary,
    onBackground = NaturalTextPrimary,
    onSurface = NaturalTextPrimary,
    onSurfaceVariant = NaturalTextPrimary,
    outline = NaturalBorder
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false, // Force light theme for Natural aesthetic
  dynamicColor: Boolean = false, // Disable dynamic to keep our strict aesthetic
  content: @Composable () -> Unit,
) {
  val colorScheme = NaturalColorScheme
  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
