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

private val DarkColorScheme = darkColorScheme(
  primary = AmberPrimaryDark,
  onPrimary = NeutralDark,
  primaryContainer = OnAmberContainer,
  onPrimaryContainer = AmberContainer,
  secondary = SageSecondaryDark,
  onSecondary = NeutralDark,
  secondaryContainer = OnSageContainer,
  onSecondaryContainer = SageContainer,
  tertiary = TerracottaTertiary,
  background = DarkBackground,
  surface = DarkSurface,
  surfaceVariant = DarkSurfaceVariant,
  onBackground = DarkTextPrimary,
  onSurface = DarkTextPrimary,
  onSurfaceVariant = DarkTextSecondary,
  outline = DarkOutline
)

private val LightColorScheme = lightColorScheme(
  primary = AmberPrimary,
  onPrimary = WarmSurface,
  primaryContainer = AmberContainer,
  onPrimaryContainer = OnAmberContainer,
  secondary = SageSecondary,
  onSecondary = WarmSurface,
  secondaryContainer = SageContainer,
  onSecondaryContainer = OnSageContainer,
  tertiary = TerracottaTertiary,
  tertiaryContainer = TerracottaContainer,
  onTertiaryContainer = OnTerracottaContainer,
  background = WarmBackground,
  surface = WarmSurface,
  surfaceVariant = WarmSurfaceVariant,
  onBackground = NeutralDark,
  onSurface = NeutralDark,
  onSurfaceVariant = NeutralTextSecondary,
  outline = OutlineWarm
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Keep warm custom identity consistent
  content: @Composable () -> Unit,
) {
  val colorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    darkTheme -> DarkColorScheme
    else -> LightColorScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

