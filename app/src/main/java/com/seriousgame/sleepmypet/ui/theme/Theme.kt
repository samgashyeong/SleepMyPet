package com.seriousgame.sleepmypet.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6B4423), // 따뜻한 갈색
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6D5C7), // 따뜻한 베이지
    onPrimaryContainer = Color(0xFF4A3728), // 어두운 갈색
    secondary = Color(0xFF8B7355), // 따뜻한 중간 갈색
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0E6D9), // 매우 연한 따뜻한 베이지
    onSecondaryContainer = Color(0xFF3D2E1F), // 어두운 따뜻한 갈색
    tertiary = Color(0xFFB8A088), // 따뜻한 베이지
    onTertiary = Color(0xFF4A3728), // 어두운 갈색
    tertiaryContainer = Color(0xFFF5EDE4), // 매우 연한 따뜻한 베이지
    onTertiaryContainer = Color(0xFF3D2E1F), // 어두운 따뜻한 갈색
    background = Color(0xFFF5EDE4), // 매우 연한 따뜻한 베이지
    onBackground = Color(0xFF4A3728), // 어두운 갈색
    surface = Color(0xFFF5EDE4), // 매우 연한 따뜻한 베이지
    onSurface = Color(0xFF4A3728), // 어두운 갈색
    surfaceVariant = Color(0xFFE6D5C7), // 따뜻한 베이지
    onSurfaceVariant = Color(0xFF3D2E1F), // 어두운 따뜻한 갈색
    error = Color(0xFFB00020),
    onError = Color.White,
    errorContainer = Color(0xFFFCDAD7),
    onErrorContainer = Color(0xFF410002)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFE6D5C7), // 따뜻한 베이지
    onPrimary = Color(0xFF3D2E1F), // 어두운 따뜻한 갈색
    primaryContainer = Color(0xFF6B4423), // 따뜻한 갈색
    onPrimaryContainer = Color(0xFFF5EDE4), // 매우 연한 따뜻한 베이지
    secondary = Color(0xFFF0E6D9), // 매우 연한 따뜻한 베이지
    onSecondary = Color(0xFF3D2E1F), // 어두운 따뜻한 갈색
    secondaryContainer = Color(0xFF8B7355), // 따뜻한 중간 갈색
    onSecondaryContainer = Color(0xFFF5EDE4), // 매우 연한 따뜻한 베이지
    tertiary = Color(0xFFB8A088), // 따뜻한 베이지
    onTertiary = Color(0xFF3D2E1F), // 어두운 따뜻한 갈색
    tertiaryContainer = Color(0xFF6B4423), // 따뜻한 갈색
    onTertiaryContainer = Color(0xFFF5EDE4), // 매우 연한 따뜻한 베이지
    background = Color(0xFF3D2E1F), // 어두운 따뜻한 갈색
    onBackground = Color(0xFFF5EDE4), // 매우 연한 따뜻한 베이지
    surface = Color(0xFF3D2E1F), // 어두운 따뜻한 갈색
    onSurface = Color(0xFFF5EDE4), // 매우 연한 따뜻한 베이지
    surfaceVariant = Color(0xFF4A3728), // 어두운 갈색
    onSurfaceVariant = Color(0xFFE6D5C7), // 따뜻한 베이지
    error = Color(0xFFFCDAD7),
    onError = Color(0xFF410002),
    errorContainer = Color(0xFFB00020),
    onErrorContainer = Color.White
)

@Composable
fun SleepMyPetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> LightColorScheme // 항상 라이트 테마 색상 사용
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}