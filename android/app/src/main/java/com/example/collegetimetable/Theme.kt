package com.example.collegetimetable

import androidx.compose.foundation.shape.CircleShape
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

// --- Campus Orbit Web Design Tokens ---
val OrbitBackground = Color(0xFF090C0E)
val OrbitSurfaceTop = Color(0xFF192021)
val OrbitSurfaceBottom = Color(0xFF101517)
val OrbitForeground = Color(0xFFEDF1E9)
val OrbitMuted = Color(0xFF929D96)
val OrbitLine = Color(0x1AE5EFE3)
val OrbitLime = Color(0xFFB7F479)
val OrbitBlue = Color(0xFF90DBFF)
val OrbitPeach = Color(0xFFFFBD88)
val OrbitViolet = Color(0xFFC7B8FF)

enum class GrimoireAccent(val key: String, val label: String, val color: Color) {
    LIME("lime", "Lime", OrbitLime),
    BLUE("blue", "Ice Blue", OrbitBlue),
    PEACH("peach", "Peach", OrbitPeach),
    VIOLET("violet", "Violet", OrbitViolet);

    companion object {
        fun fromKey(key: String?): GrimoireAccent? = entries.firstOrNull { it.key == key }
    }
}

// --- Theme Semantic Color Tokens ---
val GlassSuccessColor = Color(0xFFB7F479)
val OnGlassSuccessColor = Color(0xFF10160C)

val GlassErrorColor = Color(0xFFE53935)
val OnGlassErrorColor = Color(0xFFFFCDD2)

val GlassWarningColor = Color(0xFFFFBD88)
val OnGlassWarningColor = Color(0xFF1A120B)

val GlassInfoColor = Color(0xFF90DBFF)
val OnGlassInfoColor = Color(0xFF09141A)

// --- Theme Shape Tokens ---
val GlassCardShape = RoundedCornerShape(18.dp)
val GlassDialogShape = RoundedCornerShape(24.dp)
val GlassInputShape = RoundedCornerShape(14.dp)
val GlassPillShape = CircleShape

// --- Google Fonts Typography (Manrope + DM Mono) ---
val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val manropeFont = GoogleFont("Manrope")
val dmMonoFont = GoogleFont("DM Mono")

val AppFontFamily = FontFamily(
    Font(googleFont = manropeFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = manropeFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = manropeFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = manropeFont, fontProvider = fontProvider, weight = FontWeight.Bold),
    Font(googleFont = manropeFont, fontProvider = fontProvider, weight = FontWeight.ExtraBold)
)

val OrbitMonoFamily = FontFamily(
    Font(googleFont = dmMonoFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = dmMonoFont, fontProvider = fontProvider, weight = FontWeight.Medium)
)

val GlassTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        color = Color.White
    ),
    headlineMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        color = Color.White
    ),
    titleLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = Color.White
    ),
    titleMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = Color.White
    ),
    titleSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        color = Color.White
    ),
    bodyLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = Color.White.copy(alpha = 0.95f)
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = Color.White.copy(alpha = 0.90f)
    ),
    bodySmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        color = Color.White.copy(alpha = 0.75f)
    ),
    labelMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = Color.White
    ),
    labelSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        color = Color.White
    )
)

@Composable
fun TimetableTheme(content: @Composable () -> Unit) {
    val darkColors = darkColorScheme(
        primary = OrbitLime,
        onPrimary = Color(0xFF10160C),
        secondary = OrbitBlue,
        onSecondary = Color(0xFF09141A),
        tertiary = OrbitPeach,
        error = GlassErrorColor,
        onError = OnGlassErrorColor,
        surface = OrbitSurfaceTop,
        onSurface = OrbitForeground,
        onSurfaceVariant = OrbitMuted,
        background = OrbitBackground,
        onBackground = OrbitForeground
    )
    MaterialTheme(
        colorScheme = darkColors,
        typography = GlassTypography,
        content = content
    )
}
