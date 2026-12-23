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

// --- CHRONO//GRID Fusion Tech Design Tokens ---
val OrbitBackground = Color(0xFF05070B)
val OrbitSurfaceTop = Color(0xFF0B101B)
val OrbitSurfaceBottom = Color(0xFF111827)
val OrbitForeground = Color(0xFFF4F7FB)
val OrbitMuted = Color(0xFF8E9BB0)
val OrbitLine = Color(0x2200F5D4)
val OrbitLime = Color(0xFF00F5D4)   // Hyper Cyan primary
val OrbitBlue = Color(0xFFA3FF12)   // Plasma Lime secondary
val OrbitPeach = Color(0xFFFFB800)  // Signal Amber
val OrbitViolet = Color(0xFF5B6CFF) // Electric Indigo

enum class GrimoireAccent(val key: String, val label: String, val color: Color) {
    LIME("lime", "Hyper Cyan", OrbitLime),
    BLUE("blue", "Plasma Lime", OrbitBlue),
    PEACH("peach", "Signal Amber", OrbitPeach),
    VIOLET("violet", "Electric Indigo", OrbitViolet);

    companion object {
        fun fromKey(key: String?): GrimoireAccent? = entries.firstOrNull { it.key == key }
    }
}

// --- Semantic Color Tokens ---
val GlassSuccessColor = Color(0xFFA3FF12)
val OnGlassSuccessColor = Color(0xFF05070B)

val GlassErrorColor = Color(0xFFFF2A5F)
val OnGlassErrorColor = Color(0xFFFFF5F5)

val GlassWarningColor = Color(0xFFFFB800)
val OnGlassWarningColor = Color(0xFF05070B)

val GlassInfoColor = Color(0xFF00F5D4)
val OnGlassInfoColor = Color(0xFF05070B)

/** Returns high-contrast foreground color (dark ink on bright accents, white on deep accents). */
fun contrastOn(background: Color): Color {
    val luminance = 0.299f * background.red + 0.587f * background.green + 0.114f * background.blue
    return if (luminance > 0.56f) OrbitBackground else Color.White
}

// --- Sharp Precision HUD Shape Tokens ---
val GlassCardShape = RoundedCornerShape(12.dp)
val GlassDialogShape = RoundedCornerShape(14.dp)
val GlassInputShape = RoundedCornerShape(8.dp)
val GlassPillShape = RoundedCornerShape(6.dp)

// --- Google Fonts Typography (Space Grotesk + Inter + JetBrains Mono) ---
val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

val spaceGroteskFont = GoogleFont("Space Grotesk")
val interFont = GoogleFont("Inter")
val jetbrainsMonoFont = GoogleFont("JetBrains Mono")

val SolarisDisplayFamily = FontFamily(
    Font(googleFont = spaceGroteskFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = spaceGroteskFont, fontProvider = fontProvider, weight = FontWeight.Bold)
)

val AppFontFamily = FontFamily(
    Font(googleFont = interFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = interFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = interFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = interFont, fontProvider = fontProvider, weight = FontWeight.Bold),
    Font(googleFont = interFont, fontProvider = fontProvider, weight = FontWeight.ExtraBold)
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
        fontSize = 30.sp,
        color = OrbitForeground
    ),
    headlineMedium = TextStyle(
        fontFamily = SolarisDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        color = OrbitForeground
    ),
    titleLarge = TextStyle(
        fontFamily = SolarisDisplayFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = OrbitForeground
    ),
    titleMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = OrbitForeground
    ),
    titleSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = OrbitForeground
    ),
    bodyLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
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
    val darkColors = darkColorScheme(
        primary = OrbitLime,
        onPrimary = Color.White,
        secondary = OrbitBlue,
        onSecondary = Color(0xFF091A14),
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
