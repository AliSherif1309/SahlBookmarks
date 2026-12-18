package com.sahl.bookmarks.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val EmeraldBackground = Color(0xFF091E18)
val DeepEmeraldBackground = Color(0xFF05120E)
val TopBarEmerald = Color(0xFF0E2A22)
val CardEmerald = Color(0xFF112C24)
val EmeraldSurface = Color(0xFF102B23)
val EmeraldSurfaceElevated = Color(0xFF15362C)
val EmeraldChip = Color(0xFF1B4236)
val EmeraldOutline = Color(0xFF285446)
val GoldAccent = Color(0xFFE5BC54)
val GoldAccentDim = Color(0x33E5BC54)
val EmeraldSecondary = Color(0xFF39B890)
val TextPrimary = Color(0xFFF2F7F4)
val TextSecondary = Color(0xFFA8C2B8)
val TextMuted = Color(0xFF7B9B8E)
val YouTubeAccent = Color(0xFFE56B6F)
val LinkAccent = Color(0xFF4CC2A0)
val DangerRed = Color(0xFFE05A5A)

private val SahlDarkColorScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = EmeraldBackground,
    primaryContainer = GoldAccentDim,
    onPrimaryContainer = GoldAccent,
    secondary = EmeraldSecondary,
    onSecondary = EmeraldBackground,
    secondaryContainer = EmeraldChip,
    onSecondaryContainer = TextPrimary,
    background = EmeraldBackground,
    onBackground = TextPrimary,
    surface = EmeraldSurface,
    onSurface = TextPrimary,
    surfaceVariant = EmeraldSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = EmeraldOutline,
    outlineVariant = Color(0xFF1D4035),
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
