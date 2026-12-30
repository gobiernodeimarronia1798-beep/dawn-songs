package com.sonidodl.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object SonidoColors {
    // Superficies oscuras azuladas (exclusivamente modo oscuro)
    val Background = Color(0xFF060B12)
    val Surface = Color(0xFF0D1624)
    val SurfaceElevated = Color(0xFF132236)
    val SurfaceHighlight = Color(0xFF1B304B)
    val BorderBlue = Color(0xFF233B5C)

    // Azul principal para toda la interfaz
    val BluePrimary = Color(0xFF2D8CFF)
    val BlueDeep = Color(0xFF1A62C4)
    val BlueSoft = Color(0xFF60A5FA)
    val BlueContainer = Color(0xFF112C4D)

    // Verde exclusivo para botones de descarga y estados completados
    val GreenDownload = Color(0xFF22C55E)
    val GreenDownloadDark = Color(0xFF16A34A)
    val GreenContainer = Color(0xFF0B2E1A)
    val OnGreen = Color(0xFF04140A)

    // Estados
    val ErrorRed = Color(0xFFEF4444)
    val WarningAmber = Color(0xFFF59E0B)

    // Texto
    val TextPrimary = Color(0xFFECF3FF)
    val TextSecondary = Color(0xFF91A8C8)
    val TextMuted = Color(0xFF5D7696)
}

private val SonidoDarkScheme = darkColorScheme(
    primary = SonidoColors.BluePrimary,
    onPrimary = Color(0xFF03152E),
    primaryContainer = SonidoColors.BlueContainer,
    onPrimaryContainer = SonidoColors.TextPrimary,
    secondary = SonidoColors.GreenDownload,
    onSecondary = SonidoColors.OnGreen,
    secondaryContainer = SonidoColors.GreenContainer,
    onSecondaryContainer = SonidoColors.GreenDownload,
    background = SonidoColors.Background,
    onBackground = SonidoColors.TextPrimary,
    surface = SonidoColors.Surface,
    onSurface = SonidoColors.TextPrimary,
    surfaceVariant = SonidoColors.SurfaceElevated,
    onSurfaceVariant = SonidoColors.TextSecondary,
    outline = SonidoColors.BorderBlue,
    error = SonidoColors.ErrorRed,
    onError = Color.White
)

private val SonidoTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = SonidoColors.TextPrimary,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        color = SonidoColors.TextPrimary
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = SonidoColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        color = SonidoColors.TextPrimary
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        color = SonidoColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = SonidoColors.TextSecondary
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp
    )
)

@Composable
fun SonidoDLTheme(content: @Composable () -> Unit) {
    // Siempre oscuro: ignora por completo el modo claro del sistema
    MaterialTheme(
        colorScheme = SonidoDarkScheme,
        typography = SonidoTypography,
        content = content
    )
}
