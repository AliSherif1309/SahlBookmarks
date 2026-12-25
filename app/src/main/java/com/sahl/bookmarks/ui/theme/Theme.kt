package com.sahl.bookmarks.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val EmeraldBackground = Color(0xFF0F1715)
val DeepEmeraldBackground = Color(0xFF0A0F0E)
val TopBarEmerald = Color(0xFF18221F)
val CardEmerald = Color(0xFF18221F)
val EmeraldSurface = Color(0xFF18221F)
val EmeraldSurfaceElevated = Color(0xFF1E2925)
val EmeraldChip = Color(0xFF16342A)
val EmeraldDark = Color(0xFF0A2A23)
val OffSwitchTrack = Color(0xFF2B3A35)
val EmeraldOutline = Color(0xFF2A3531)
val GoldAccent = Color(0xFFE2C25B)
val GoldAccentDim = Color(0x33E2C25B)
val EmeraldSecondary = Color(0xFF1E8A70)
val TextPrimary = Color(0xFFEDEBE4)
val TextSecondary = Color(0xFF9BA8A3)
val TextMuted = Color(0xFF7B8983)
val YouTubeAccent = Color(0xFFE56B6F)
val LinkAccent = Color(0xFF4CC2A0)
val DangerRed = Color(0xFFE05A5A)

private val SahlDarkColorScheme = darkColorScheme(
    primary = EmeraldSecondary,
    onPrimary = Color.White,
    primaryContainer = EmeraldChip,
    onPrimaryContainer = EmeraldSecondary,
    secondary = GoldAccent,
    onSecondary = EmeraldBackground,
    secondaryContainer = EmeraldChip,
    onSecondaryContainer = EmeraldSecondary,
    background = EmeraldBackground,
    onBackground = TextPrimary,
    surface = EmeraldSurface,
    onSurface = TextPrimary,
    surfaceVariant = EmeraldSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = EmeraldOutline,
    outlineVariant = Color(0xFF232E2A),
    error = DangerRed,
    onError = Color.White
)

private val SahlDeepEmeraldColorScheme = SahlDarkColorScheme.copy(
    background = DeepEmeraldBackground,
    surface = EmeraldBackground,
    surfaceVariant = EmeraldSurface
)

private val SahlTypography = Typography(
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun SahlBookmarksTheme(
    deepEmerald: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (deepEmerald) SahlDeepEmeraldColorScheme else SahlDarkColorScheme,
        typography = SahlTypography,
        content = content
    )
}
