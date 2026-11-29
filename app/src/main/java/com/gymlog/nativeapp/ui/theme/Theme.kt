package com.gymlog.nativeapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * لوحة فاتحة فقط — لا توجد نسخة داكنة ولا ألوان مستوردة من أي حزمة خارجية.
 * كل الألوان معرّفة هنا صراحة، والرسومات تُنتج محليًا داخل التطبيق.
 */
object Palette {
    val Background = Color(0xFFFBF8F3)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceSoft = Color(0xFFF5F0E8)
    val Border = Color(0xFFE8E0D4)

    val Ink = Color(0xFF23201C)
    val InkSoft = Color(0xFF6E665C)
    val InkFaint = Color(0xFFA79E92)

    val Accent = Color(0xFFC85C3C)
    val AccentSoft = Color(0xFFFBE7DF)
    val AccentDeep = Color(0xFF9E4429)

    val Green = Color(0xFF5D8B68)
    val GreenSoft = Color(0xFFE6F0E8)

    val Blue = Color(0xFF4C7C9B)
    val BlueSoft = Color(0xFFE4EEF4)

    val Amber = Color(0xFFC98A2E)
    val AmberSoft = Color(0xFFFBEFDA)
}

/** ألوان مشتركة مع الخريطة والعضلات (فاتحة وواضحة). */
val PrimaryMuscleColor = Palette.Accent
val SecondaryMuscleColor = Color(0xFF8FBBA3)
val SelectableMuscleColor = Color(0xFFE4DACC)

private val LightColors = lightColorScheme(
    primary = Palette.Accent,
    onPrimary = Color.White,
    primaryContainer = Palette.AccentSoft,
    onPrimaryContainer = Palette.AccentDeep,
    secondary = Palette.Green,
    onSecondary = Color.White,
    secondaryContainer = Palette.GreenSoft,
    onSecondaryContainer = Color(0xFF2F4A36),
    tertiary = Palette.Blue,
    onTertiary = Color.White,
    tertiaryContainer = Palette.BlueSoft,
    onTertiaryContainer = Color(0xFF27424F),
    background = Palette.Background,
    onBackground = Palette.Ink,
    surface = Palette.Surface,
    onSurface = Palette.Ink,
    surfaceVariant = Palette.SurfaceSoft,
    onSurfaceVariant = Palette.InkSoft,
    outline = Palette.Border,
    outlineVariant = Palette.Border,
    error = Color(0xFFB3372B),
    errorContainer = Color(0xFFFBE3DF),
)

private val GymTypography = Typography(
    displaySmall = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 19.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
)

private val GymShapes = Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(18.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(30.dp),
)

@Composable
fun GymLogTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = GymTypography,
        shapes = GymShapes,
        content = content,
    )
}
