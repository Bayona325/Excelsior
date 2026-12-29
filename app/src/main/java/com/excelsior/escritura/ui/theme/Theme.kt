package com.excelsior.escritura.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.excelsior.escritura.data.settings.ThemePreference

private val LightColors = lightColorScheme(
    primary = Color(0xFF234B66),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF647A68),
    tertiary = Color(0xFF92713E),
    background = Color(0xFFF6F3EC),
    onBackground = Color(0xFF252A2E),
    surface = Color(0xFFFFFEFA),
    onSurface = Color(0xFF252A2E),
    surfaceVariant = Color(0xFFE9E5DC),
    onSurfaceVariant = Color(0xFF626A70),
    outline = Color(0xFF858B8E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8DB8D0),
    onPrimary = Color(0xFF102B3A),
    secondary = Color(0xFF9CAF9E),
    tertiary = Color(0xFFD0AF74),
    background = Color(0xFF171A1D),
    onBackground = Color(0xFFF1EEE7),
    surface = Color(0xFF22272B),
    onSurface = Color(0xFFF1EEE7),
    surfaceVariant = Color(0xFF30373B),
    onSurfaceVariant = Color(0xFFB6BDC1),
    outline = Color(0xFF858D92)
)

private val EditorialTypography = androidx.compose.material3.Typography().run {
    copy(
        headlineLarge = headlineLarge.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium),
        headlineMedium = headlineMedium.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium),
        titleLarge = titleLarge.copy(fontFamily = FontFamily.Serif, fontWeight = FontWeight.Medium),
        bodyLarge = bodyLarge.copy(fontFamily = FontFamily.Serif, fontSize = 16.sp, lineHeight = 25.sp),
        bodyMedium = bodyMedium.copy(lineHeight = 22.sp)
    )
}

@Composable
fun EscrituraTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    fontScale: Float = 1f,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = scaledTypography(fontScale.coerceIn(0.85f, 1.3f)),
        content = content
    )
}

private fun scaledTypography(scale: Float): Typography {
    fun TextStyleScale(style: TextStyle) = style.copy(
        fontSize = style.fontSize * scale,
        lineHeight = style.lineHeight * scale
    )
    return Typography(
        displayLarge = TextStyleScale(EditorialTypography.displayLarge),
        displayMedium = TextStyleScale(EditorialTypography.displayMedium),
        displaySmall = TextStyleScale(EditorialTypography.displaySmall),
        headlineLarge = TextStyleScale(EditorialTypography.headlineLarge),
        headlineMedium = TextStyleScale(EditorialTypography.headlineMedium),
        headlineSmall = TextStyleScale(EditorialTypography.headlineSmall),
        titleLarge = TextStyleScale(EditorialTypography.titleLarge),
        titleMedium = TextStyleScale(EditorialTypography.titleMedium),
        titleSmall = TextStyleScale(EditorialTypography.titleSmall),
        bodyLarge = TextStyleScale(EditorialTypography.bodyLarge),
        bodyMedium = TextStyleScale(EditorialTypography.bodyMedium),
        bodySmall = TextStyleScale(EditorialTypography.bodySmall),
        labelLarge = TextStyleScale(EditorialTypography.labelLarge),
        labelMedium = TextStyleScale(EditorialTypography.labelMedium),
        labelSmall = TextStyleScale(EditorialTypography.labelSmall)
    )
}
