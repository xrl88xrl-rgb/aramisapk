package com.oncologia.tumormama.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val PinkPrimary = Color(0xFFDB2777)
val PinkDark = Color(0xFF9D174D)
val PinkSoft = Color(0xFFFFB1C3)
val PinkOnPrimary = Color(0xFFFFFFFF)
val PinkContainer = Color(0xFFAD0051)
val OnPinkContainer = Color(0xFFFFD9E0)

val ClinicalBlue = Color(0xFFA7CCE1)
val ClinicalCyan = Color(0xFF81D1F0)
val ClinicalTealContainer = Color(0xFF083344)

val SurfaceDark = Color(0xFF0D141B)
val SurfaceContainerLowest = Color(0xFF080F16)
val SurfaceContainerLow = Color(0xFF151C24)
val SurfaceContainer = Color(0xFF192028)
val SurfaceContainerHigh = Color(0xFF242B32)
val SurfaceContainerHighest = Color(0xFF2E353D)
val OnSurfaceDark = Color(0xFFDCE3ED)
val OnSurfaceVariantDark = Color(0xFFC1C7CC)
val OutlineDark = Color(0xFF8B9196)
val ErrorDark = Color(0xFFFFB4AB)
val ErrorContainerDark = Color(0xFF93000A)

private val TumorDarkColorScheme = darkColorScheme(
    primary = PinkPrimary,
    onPrimary = PinkOnPrimary,
    primaryContainer = PinkDark,
    onPrimaryContainer = OnPinkContainer,
    secondary = ClinicalCyan,
    onSecondary = Color(0xFF003544),
    secondaryContainer = ClinicalTealContainer,
    onSecondaryContainer = ClinicalBlue,
    tertiary = PinkSoft,
    onTertiary = Color(0xFF66002D),
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceContainerHigh,
    onSurfaceVariant = OnSurfaceVariantDark,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    outline = OutlineDark,
    error = ErrorDark,
    onError = Color(0xFF690005),
    errorContainer = ErrorContainerDark,
    onErrorContainer = Color(0xFFFFDAD6)
)

private val TumorTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 34.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun TumorMamaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TumorDarkColorScheme,
        typography = TumorTypography,
        content = content
    )
}
