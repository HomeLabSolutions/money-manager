package com.d9tilov.android.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext

private const val DARK_LUMINANCE_THRESHOLD = 0.5f

val ColorScheme.isDark: Boolean
    get() = surface.luminance() < DARK_LUMINANCE_THRESHOLD

@Composable
fun MoneyManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }

            darkTheme -> {
                MoneyManagerColorScheme.dark(context)
            }

            else -> {
                MoneyManagerColorScheme.light(context)
            }
        }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MmTypography,
        content = content,
    )
}
