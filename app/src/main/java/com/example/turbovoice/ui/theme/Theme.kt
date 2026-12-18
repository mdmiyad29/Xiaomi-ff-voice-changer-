package com.example.turbovoice.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class TurboPalette(
    val background: Color = TurboBg,
    val card: Color = TurboCard,
    val cardElevated: Color = TurboCardElevated,
    val drawer: Color = TurboDrawer,
    val accent: Color = TurboOrange,
    val accentLight: Color = TurboOrangeLight,
    val accentSoft: Color = TurboOrangeSoft,
    val green: Color = TurboGreen,
    val greenSoft: Color = TurboGreenSoft,
    val cyan: Color = TurboCyan,
    val danger: Color = TurboDanger,
    val textPrimary: Color = TurboTextPrimary,
    val textMuted: Color = TurboTextMuted,
    val border: Color = TurboBorder,
    val bannerStart: Color = TurboBannerStart,
    val bannerEnd: Color = TurboBannerEnd,
    val bannerBorder: Color = TurboBannerBorder
)

val LocalTurboPalette = staticCompositionLocalOf { TurboPalette() }

private val DarkColorScheme = darkColorScheme(
    primary = TurboOrange,
    onPrimary = Color.White,
    primaryContainer = TurboOrangeSoft,
    onPrimaryContainer = TurboOrangeLight,
    secondary = TurboCyan,
    onSecondary = Color.Black,
    tertiary = TurboGreen,
    onTertiary = Color.Black,
    background = TurboBg,
    onBackground = TurboTextPrimary,
    surface = TurboCard,
    onSurface = TurboTextPrimary,
    surfaceVariant = TurboCardElevated,
    onSurfaceVariant = TurboTextMuted,
    outline = TurboBorder,
    error = TurboDanger,
    onError = Color.White
)

private val TurboShapes = Shapes(
    small = RoundedCornerShape(11.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun TurboVoiceTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalTurboPalette provides TurboPalette()) {
        MaterialTheme(
            colorScheme = DarkColorScheme,
            typography = TurboTypography,
            shapes = TurboShapes,
            content = content
        )
    }
}
