package com.mahmoud.dir3.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mahmoud.dir3.engine.RiskLevel

object Dir3Colors {
    val Bg = Color(0xFF0B1220)
    val Surface = Color(0xFF131C2E)
    val SurfaceHigh = Color(0xFF1B2740)
    val Teal = Color(0xFF2DD4BF)
    val Blue = Color(0xFF60A5FA)
    val Text = Color(0xFFE6EDF7)
    val Muted = Color(0xFF94A3B8)
    val Safe = Color(0xFF22C55E)
    val Low = Color(0xFFA3E635)
    val Medium = Color(0xFFF59E0B)
    val High = Color(0xFFF97316)
    val Critical = Color(0xFFEF4444)
}

fun RiskLevel.color(): Color = when (this) {
    RiskLevel.SAFE -> Dir3Colors.Safe
    RiskLevel.LOW -> Dir3Colors.Low
    RiskLevel.MEDIUM -> Dir3Colors.Medium
    RiskLevel.HIGH -> Dir3Colors.High
    RiskLevel.CRITICAL -> Dir3Colors.Critical
}

fun scoreColor(score: Int): Color = when {
    score >= 85 -> Dir3Colors.Safe
    score >= 65 -> Dir3Colors.Medium
    score >= 45 -> Dir3Colors.High
    else -> Dir3Colors.Critical
}

private val scheme = darkColorScheme(
    primary = Dir3Colors.Teal,
    onPrimary = Color(0xFF042F2E),
    secondary = Dir3Colors.Blue,
    background = Dir3Colors.Bg,
    onBackground = Dir3Colors.Text,
    surface = Dir3Colors.Surface,
    onSurface = Dir3Colors.Text,
    surfaceVariant = Dir3Colors.SurfaceHigh,
    onSurfaceVariant = Dir3Colors.Muted,
    surfaceContainer = Dir3Colors.Surface,
    surfaceContainerHigh = Dir3Colors.SurfaceHigh,
    outline = Color(0xFF334155),
    error = Dir3Colors.Critical,
)

private val base = Typography()
private val typography = Typography(
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = base.bodyLarge.copy(lineHeight = 26.sp),
    bodyMedium = base.bodyMedium.copy(lineHeight = 22.sp),
)

@Composable
fun Dir3Theme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = typography, content = content)
}

