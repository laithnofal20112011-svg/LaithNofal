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

private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = BlueOnPrimary,
    primaryContainer = BlueContainer,
    onPrimaryContainer = BlueOnContainer,
    secondary = PurpleSecondary,
    onSecondary = PureWhite,
    secondaryContainer = PurpleContainer,
    tertiary = RedTertiary,
    onTertiary = PureWhite,
    tertiaryContainer = RedContainer,
    background = CleanBackground,
    onBackground = DeepText1,
    surface = PureWhite,
    onSurface = DeepText1,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = SlateText2,
    outline = OutlineGrey,
    outlineVariant = OutlineVariantGrey
)

// Clean dark minimal palette matching light proportions but dark mode
private val DarkColorScheme = darkColorScheme(
    primary = BlueContainer,
    onPrimary = BlueOnContainer,
    primaryContainer = BluePrimary,
    onPrimaryContainer = BlueOnPrimary,
    secondary = PurpleContainer,
    onSecondary = PurpleSecondary,
    secondaryContainer = PurpleSecondary,
    tertiary = RedContainer,
    onTertiary = RedTertiary,
    tertiaryContainer = RedTertiary,
    background = ColorHex("0xFF121318"),
    onBackground = ColorHex("0xFFE2E2E6"),
    surface = ColorHex("0xFF1A1C1E"),
    onSurface = ColorHex("0xFFE2E2E6"),
    surfaceVariant = ColorHex("0xFF242730"),
    onSurfaceVariant = ColorHex("0xFFC4C6D0"),
    outline = OutlineVariantGrey,
    outlineVariant = OutlineGrey
)

private fun ColorHex(hex: String): androidx.compose.ui.graphics.Color {
    return androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(hex.replace("0x", "#")))
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set to false to enforce our deliberate aesthetic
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
