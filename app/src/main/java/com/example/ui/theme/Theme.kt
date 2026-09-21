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

private val SovereignColorScheme =
  darkColorScheme(
    primary = MeshPrimary,
    onPrimary = MeshOnPrimary,
    primaryContainer = MeshPrimaryContainer,
    onPrimaryContainer = MeshOnPrimaryContainer,
    secondary = MeshSecondary,
    onSecondary = MeshOnSecondary,
    secondaryContainer = MeshSecondaryContainer,
    onSecondaryContainer = MeshOnSecondaryContainer,
    tertiary = MeshTertiary,
    onTertiary = MeshOnTertiary,
    tertiaryContainer = MeshTertiaryContainer,
    onTertiaryContainer = MeshOnTertiaryContainer,
    background = MeshBackground,
    onBackground = MeshOnBackground,
    surface = MeshSurface,
    onSurface = MeshOnSurface,
    surfaceVariant = MeshSurfaceVariant,
    onSurfaceVariant = MeshOnSurfaceVariant,
    outline = MeshOutline
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = SovereignColorScheme,
    typography = Typography,
    content = content
  )
}
