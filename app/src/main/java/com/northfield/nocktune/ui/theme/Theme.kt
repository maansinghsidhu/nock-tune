package com.northfield.nocktune.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
fun NockTuneTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    outdoorHighContrast: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        outdoorHighContrast -> OutdoorSunColors
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> SolarizedFieldDarkColors
        else -> SolarizedFieldLightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NockTuneTypography,
        content = content,
    )
}
