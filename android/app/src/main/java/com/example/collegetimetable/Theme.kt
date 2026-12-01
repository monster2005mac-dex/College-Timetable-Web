package com.example.collegetimetable

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- Solaris Warm Editorial Paper & Ink Design Tokens ---
val OrbitBackground = Color(0xFFFAF6EE)
val OrbitSurfaceTop = Color(0xFFFFFDF9)
val OrbitSurfaceBottom = Color(0xFFF3ECE0)
val OrbitForeground = Color(0xFF1B1917)
val OrbitMuted = Color(0xFF6B635B)
val OrbitLine = Color(0xFFE4DACB)
val OrbitLime = Color(0xFFC85A32) // Terracotta primary
val OrbitBlue = Color(0xFF2E6F9E) // Cobalt secondary
val OrbitPeach = Color(0xFFD9822B) // Solar Amber
val OrbitViolet = Color(0xFF6B5CA5) // Plum

enum class GrimoireAccent(val key: String, val label: String, val color: Color) {
    LIME("lime", "Terracotta", OrbitLime),
    BLUE("blue", "Cobalt", OrbitBlue),
    PEACH("peach", "Amber", OrbitPeach),
    VIOLET("violet", "Plum", OrbitViolet);

    companion object {
        fun fromKey(key: String?): GrimoireAccent? = entries.firstOrNull { it.key == key }
    }
}

// --- Semantic Color Tokens ---
val GlassSuccessColor = Color(0xFF2E6F4E)
val OnGlassSuccessColor = Color(0xFFFFFDF9)

val GlassErrorColor = Color(0xFFB43C32)
val OnGlassErrorColor = Color(0xFFFFFDF9)

val GlassWarningColor = Color(0xFFD9822B)
val OnGlassWarningColor = Color(0xFF1B1917)

val GlassInfoColor = Color(0xFF2E6F9E)
val OnGlassInfoColor = Color(0xFFFFFDF9)

// --- Shape Tokens ---
val GlassCardShape = RoundedCornerShape(18.dp)
val GlassDialogShape = RoundedCornerShape(24.dp)
val GlassInputShape = RoundedCornerShape(14.dp)
val GlassPillShape = CircleShape

// --- Google Fonts Typography (Fraunces + Plus Jakarta Sans + JetBrains Mono) ---
val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val frauncesFont = GoogleFont("Fraunces")
val jakartaFont = GoogleFont("Plus Jakarta Sans")
val jetbrainsMonoFont = GoogleFont("JetBrains Mono")

val SolarisDisplayFamily = FontFamily(
    Font(googleFont = frauncesFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = frauncesFont, fontProvider = fontProvider, weight = FontWeight.Bold)
)

val AppFontFamily = FontFamily(
    Font(googleFont = jakartaFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = jakartaFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = jakartaFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = jakartaFont, fontProvider = fontProvider, weight = FontWeight.Bold),
    Font(googleFont = jakartaFont, fontProvider = fontProvider, weight = FontWeight.ExtraBold)
)

val OrbitMonoFamily = FontFamily(
    Font(googleFont = jetbrainsMonoFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = jetbrainsMonoFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = jetbrainsMonoFont, fontProvider = fontProvider, weight = FontWeight.Bold)
)

val GlassTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = SolarisDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        color = OrbitForeground
    ),
    headlineMedium = TextStyle(
        fontFamily = SolarisDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        color = OrbitForeground
    ),
    titleLarge = TextStyle(
        fontFamily = SolarisDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = OrbitForeground
    ),
    titleMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        color = OrbitForeground
    ),
    titleSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = OrbitForeground
    ),
    bodyLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = OrbitForeground
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = OrbitForeground
    ),
    bodySmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        color = OrbitMuted
    ),
    labelMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        color = OrbitForeground
    ),
    labelSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        color = OrbitForeground
    )
)

@Composable
fun TimetableTheme(content: @Composable () -> Unit) {
    val lightColors = lightColorScheme(
        primary = OrbitLime,
        onPrimary = Color(0xFFFFFDF9),
        secondary = OrbitBlue,
        onSecondary = Color(0xFFFFFDF9),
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
        colorScheme = lightColors,
        typography = GlassTypography,
        content = content
    )
}
