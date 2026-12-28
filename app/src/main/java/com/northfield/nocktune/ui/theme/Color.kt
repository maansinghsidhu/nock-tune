package com.northfield.nocktune.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Brand Signature Tokens — Solarized Field
val BrandFieldParchment = Color(0xFFF5F4EE)
val BrandTimberNight = Color(0xFF121611)
val BrandSightLime = Color(0xFF65A30D)
val BrandBroadheadOrange = Color(0xFFEA580C)

// Light Mode — Solarized Field Parchment (>= 4.5:1 WCAG AA verified)
val LightBackground = Color(0xFFF5F4EE)
val LightSurface = Color(0xFFF5F4EE)
val LightSurfaceLow = Color(0xFFECEAE1)
val LightSurfaceContainer = Color(0xFFE4E1D5)
val LightSurfaceHigh = Color(0xFFDAD6C7)
val LightOnSurface = Color(0xFF181E15)
val LightOnSurfaceVariant = Color(0xFF434C3E)
val LightPrimary = Color(0xFF396103)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFF65A30D)
val LightOnPrimaryContainer = Color(0xFF0E1409)
val LightSecondary = Color(0xFF9E3602)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFFDE2D2)
val LightOnSecondaryContainer = Color(0xFF3B1200)
val LightTertiary = Color(0xFF285E61)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightError = Color(0xFFB91C1C)
val LightOnError = Color(0xFFFFFFFF)
val LightOutline = Color(0xFF717A6A)
val LightOutlineVariant = Color(0xFFC4C8BA)

// Dark Mode — Range Night / Timber Blind (>= 4.5:1 WCAG AA verified)
val DarkBackground = Color(0xFF121611)
val DarkSurface = Color(0xFF121611)
val DarkSurfaceLow = Color(0xFF181D16)
val DarkSurfaceContainer = Color(0xFF1F261D)
val DarkSurfaceHigh = Color(0xFF272F24)
val DarkOnSurface = Color(0xFFEFF2EA)
val DarkOnSurfaceVariant = Color(0xFFBCC4B5)
val DarkPrimary = Color(0xFF72B611)
val DarkOnPrimary = Color(0xFF0E1409)
val DarkPrimaryContainer = Color(0xFF345406)
val DarkOnPrimaryContainer = Color(0xFFDCF0A6)
val DarkSecondary = Color(0xFFFB7C24)
val DarkOnSecondary = Color(0xFF120802)
val DarkSecondaryContainer = Color(0xFF5C2204)
val DarkOnSecondaryContainer = Color(0xFFFFD9C5)
val DarkTertiary = Color(0xFF5EEAD4)
val DarkOnTertiary = Color(0xFF042F2E)
val DarkError = Color(0xFFF87171)
val DarkOnError = Color(0xFF2B0707)
val DarkOutline = Color(0xFF8A9383)
val DarkOutlineVariant = Color(0xFF394235)

// Outdoor High-Contrast Sun Mode
val SunBackground = Color(0xFFFFFFFF)
val SunSurfaceContainer = Color(0xFFF1F5EC)
val SunSurfaceHigh = Color(0xFFE2E8D8)
val SunOnSurface = Color(0xFF000000)
val SunPrimary = Color(0xFF244500)
val SunOnPrimary = Color(0xFFFFFFFF)
val SunSecondary = Color(0xFF9A3412)
val SunOnSecondary = Color(0xFFFFFFFF)

val SolarizedFieldLightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFFFAF9F4),
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFD0CCB9),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = LightOnError,
)

val SolarizedFieldDarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF0C0F0B),
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = Color(0xFF323C2E),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
)

val OutdoorSunColors = lightColorScheme(
    primary = SunPrimary,
    onPrimary = SunOnPrimary,
    primaryContainer = Color(0xFFBBEF68),
    onPrimaryContainer = Color(0xFF000000),
    secondary = SunSecondary,
    onSecondary = SunOnSecondary,
    secondaryContainer = Color(0xFFFFD8C2),
    onSecondaryContainer = Color(0xFF000000),
    tertiary = Color(0xFF0F3D3E),
    onTertiary = Color(0xFFFFFFFF),
    background = SunBackground,
    onBackground = SunOnSurface,
    surface = SunBackground,
    onSurface = SunOnSurface,
    surfaceVariant = SunSurfaceContainer,
    onSurfaceVariant = Color(0xFF141812),
    surfaceContainerLowest = SunBackground,
    surfaceContainerLow = SunSurfaceContainer,
    surfaceContainer = SunSurfaceContainer,
    surfaceContainerHigh = SunSurfaceHigh,
    surfaceContainerHighest = Color(0xFFD1DBC4),
    outline = Color(0xFF181E15),
    outlineVariant = Color(0xFF434C3E),
    error = Color(0xFF991B1B),
    onError = Color(0xFFFFFFFF),
)
