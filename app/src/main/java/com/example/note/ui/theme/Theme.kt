package com.example.note.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = iOSBlue,
    secondary = iOSGray,
    tertiary = iOSSecondary,
    background = iOSDarkBackground,
    surface = iOSDarkSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    error = iOSRed,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = iOSBlue,
    secondary = iOSGray,
    tertiary = iOSSecondary,
    background = iOSBackground,
    surface = iOSSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF000000),
    onSurface = Color(0xFF000000),
    error = iOSRed,
    onError = Color.White
)

@Composable
fun NoteTheme(
    darkTheme: Boolean = false, // 使用浅色模式（iOS风格）
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}