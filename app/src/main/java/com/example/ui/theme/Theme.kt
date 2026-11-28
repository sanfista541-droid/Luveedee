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

private val VoltDarkColorScheme = darkColorScheme(
    primary = VoltElectricBlueDark,
    onPrimary = Color(0xFF04142E),
    primaryContainer = Color(0xFF0F2B5B),
    onPrimaryContainer = Color(0xFFD6E6FF),
    secondary = VoltCyanAccent,
    onSecondary = Color(0xFF002028),
    secondaryContainer = Color(0xFF0D2D3D),
    onSecondaryContainer = Color(0xFFBDF2FF),
    tertiary = VoltMintStock,
    onTertiary = Color(0xFF002618),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = VoltCoralAlert,
    onError = Color.White
)

private val VoltLightColorScheme = lightColorScheme(
    primary = VoltElectricBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0ECFF),
    onPrimaryContainer = Color(0xFF001C4D),
    secondary = Color(0xFF0088B8),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9F5FF),
    onSecondaryContainer = Color(0xFF002536),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = VoltCoralAlert,
    onError = Color.White
)

val VoltShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VoltMobileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> VoltDarkColorScheme
        else -> VoltLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VoltTypography,
        shapes = VoltShapes,
        content = content
    )
}
