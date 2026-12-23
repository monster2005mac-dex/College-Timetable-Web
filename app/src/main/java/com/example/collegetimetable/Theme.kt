package com.example.collegetimetable

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- Fusion Tech Semantic Color Tokens ---
val FusionCyan = Color(0xFF00F5D4)
val FusionIndigo = Color(0xFF5B6CFF)
val FusionObsidian = Color(0xFF05070B)
val FusionSurface = Color(0xFF0B101B)

val GlassSuccessColor = Color(0xFFA3FF12)
val OnGlassSuccessColor = Color(0xFFDCFF9E)

val GlassErrorColor = Color(0xFFFF2A5F)
val OnGlassErrorColor = Color(0xFFFF9EB5)

val GlassWarningColor = Color(0xFFFFB800)
val OnGlassWarningColor = Color(0xFFFFE49E)

val GlassInfoColor = Color(0xFF00F5D4)
val OnGlassInfoColor = Color(0xFF9EFFF1)

// --- Sharp Precision HUD Shape Tokens ---
val GlassCardShape = RoundedCornerShape(12.dp)
val GlassDialogShape = RoundedCornerShape(14.dp)
val GlassInputShape = RoundedCornerShape(8.dp)
val GlassPillShape = RoundedCornerShape(6.dp)

// --- Google Fonts Typography (Space Grotesk + Monospace Telemetry) ---
val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val spaceGroteskFont = GoogleFont("Space Grotesk")

val AppFontFamily = FontFamily(
    Font(googleFont = spaceGroteskFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = spaceGroteskFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = spaceGroteskFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = spaceGroteskFont, fontProvider = fontProvider, weight = FontWeight.Bold)
)

val GlassTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        letterSpacing = (-0.5).sp,
        color = Color(0xFFF4F7FB)
    ),
    headlineMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.3).sp,
        color = Color(0xFFF4F7FB)
    ),
    titleLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = Color(0xFFF4F7FB)
    ),
    titleMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        color = Color(0xFFF4F7FB)
    ),
    titleSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = Color(0xFFF4F7FB)
    ),
    bodyLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        color = Color(0xFFF4F7FB).copy(alpha = 0.94f)
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        color = Color(0xFFF4F7FB).copy(alpha = 0.88f)
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        color = Color(0xFFF4F7FB).copy(alpha = 0.72f)
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 0.6.sp,
        color = Color(0xFFF4F7FB)
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 0.8.sp,
        color = Color(0xFFF4F7FB)
    )
)

@Composable
fun TimetableTheme(content: @Composable () -> Unit) {
    val darkColors = darkColorScheme(
        primary = FusionCyan,
        onPrimary = Color(0xFF05070B),
        secondary = FusionIndigo,
        onSecondary = Color.White,
        error = GlassErrorColor,
        onError = OnGlassErrorColor,
        surface = FusionSurface,
        onSurface = Color(0xFFF4F7FB),
        onSurfaceVariant = Color(0xFFF4F7FB).copy(alpha = 0.72f),
        background = FusionObsidian,
        onBackground = Color(0xFFF4F7FB)
    )
    MaterialTheme(
        colorScheme = darkColors,
        typography = GlassTypography,
        content = content
    )
}
