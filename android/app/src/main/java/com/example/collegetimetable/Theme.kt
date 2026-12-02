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

// --- Obsidian Studio Design Tokens ---
val OrbitBackground = Color(0xFF0B0D11)
val OrbitSurfaceTop = Color(0xFF141820)
val OrbitSurfaceBottom = Color(0xFF1B212C)
val OrbitForeground = Color(0xFFF4F5F7)
val OrbitMuted = Color(0xFF8E98A8)
val OrbitLine = Color(0x18FFFFFF)
val OrbitLime = Color(0xFF5B8DEF)   // Cobalt primary
val OrbitBlue = Color(0xFF34D399)   // Emerald secondary
val OrbitPeach = Color(0xFFF59E0B)  // Amber
val OrbitViolet = Color(0xFFA78BFA) // Violet

enum class GrimoireAccent(val key: String, val label: String, val color: Color) {
    LIME("lime", "Cobalt", OrbitLime),
    BLUE("blue", "Emerald", OrbitBlue),
    PEACH("peach", "Amber", OrbitPeach),
    VIOLET("violet", "Violet", OrbitViolet);

    companion object {
        fun fromKey(key: String?): GrimoireAccent? = entries.firstOrNull { it.key == key }
    }
}

// --- Semantic Color Tokens ---
val GlassSuccessColor = Color(0xFF34D399)
val OnGlassSuccessColor = Color(0xFF091A14)

val GlassErrorColor = Color(0xFFF87171)
val OnGlassErrorColor = Color(0xFFFFF5F5)

val GlassWarningColor = Color(0xFFF59E0B)
val OnGlassWarningColor = Color(0xFF1B1406)

val GlassInfoColor = Color(0xFF5B8DEF)
val OnGlassInfoColor = Color(0xFFFFFFFF)

/** Returns high-contrast foreground color (dark ink on bright accents, white on deep accents). */
fun contrastOn(background: Color): Color {
    val luminance = 0.299f * background.red + 0.587f * background.green + 0.114f * background.blue
    return if (luminance > 0.56f) OrbitBackground else Color.White
}

// --- Shape Tokens ---
val GlassCardShape = RoundedCornerShape(16.dp)
val GlassDialogShape = RoundedCornerShape(22.dp)
val GlassInputShape = RoundedCornerShape(12.dp)
val GlassPillShape = CircleShape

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
