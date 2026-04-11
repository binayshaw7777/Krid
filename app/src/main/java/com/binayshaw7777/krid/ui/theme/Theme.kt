package com.binayshaw7777.krid.sample.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Mint,
    secondary = Cloud,
    tertiary = Ice,
    background = Ink,
    surface = Slate,
    surfaceVariant = Graphite,
    surfaceContainer = Graphite,
    surfaceContainerLowest = Slate,
    onPrimary = Ink,
    onBackground = Ice,
    onSurface = Ice,
    onSurfaceVariant = Cloud
)

private val LightColorScheme = lightColorScheme(
    primary = Forest,
    secondary = DeepTeal,
    tertiary = Mint,
    background = Sand,
    surface = Color.White,
    surfaceVariant = Cloud,
    surfaceContainer = Color.White,
    surfaceContainerLowest = Color.White,
    onPrimary = Color.White,
    onBackground = DeepTeal,
    onSurface = DeepTeal,
    onSurfaceVariant = Graphite
)

@Composable
fun KridTheme(
    darkTheme: Boolean = true,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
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
