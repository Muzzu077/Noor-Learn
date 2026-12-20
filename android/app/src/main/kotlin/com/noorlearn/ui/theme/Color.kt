package com.noorlearn.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Snapshot-reactive dark theme flag toggled from Profile ("Midnight Sanctuary Mode")
 * and synced in MainActivity so every screen, card, dialog, and surface recomposes immediately.
 */
object NoorThemeState {
    var isDark by mutableStateOf(false)
}

// ═══════════════════════════════════════════════════════════════
// NoorLearn Design System — Modern Islamic Minimalism
// Theme: Deep Emerald + Warm Ivory (Day) / Midnight Sanctuary (Night)
// ═══════════════════════════════════════════════════════════════

// ─── PRIMARY PALETTE ───────────────────────────────────────────
val PrimaryGreen: Color     get() = if (NoorThemeState.isDark) Color(0xFF167A68) else Color(0xFF0F6B5B)
val PrimaryGreenDark        = Color(0xFF09483D)   // Darker Emerald (kept deep for white-text gradients)
val PrimaryGreenDeep        = Color(0xFF062E27)   // Deepest shade (kept deep for white-text heroes)
val PrimaryTextAccent: Color get() = if (NoorThemeState.isDark) Color(0xFF69D4BD) else Color(0xFF0F6B5B)
val LightGreen: Color       get() = if (NoorThemeState.isDark) Color(0xFF173B35) else Color(0xFFE8F5F2)
val LightGreenSoft: Color   get() = if (NoorThemeState.isDark) Color(0xFF112E29) else Color(0xFFF0FAF7)
val MintGreen: Color        get() = if (NoorThemeState.isDark) Color(0xFF2B5950) else Color(0xFFB8DDD6)

// ─── ACCENT / SECONDARY ────────────────────────────────────────
val OrangeAccent: Color     get() = if (NoorThemeState.isDark) Color(0xFFDAB64A) else Color(0xFFC9A227)
val OrangeLight: Color      get() = if (NoorThemeState.isDark) Color(0xFF332B16) else Color(0xFFF9EFC7)
val GoldAccent: Color       get() = if (NoorThemeState.isDark) Color(0xFFE2C160) else Color(0xFFAA8919)
val GoldLight: Color        get() = if (NoorThemeState.isDark) Color(0xFF2B2412) else Color(0xFFFDF6DC)
val AccentTeal              = Color(0xFF2C8C7A)

// ─── NEUTRAL BACKGROUNDS ───────────────────────────────────────
val BeigeBackground: Color  get() = if (NoorThemeState.isDark) Color(0xFF0B1A19) else Color(0xFFF8F6F1)
val CardWhite: Color        get() = if (NoorThemeState.isDark) Color(0xFF122624) else Color(0xFFFFFFFF)
val CardIvory: Color        get() = if (NoorThemeState.isDark) Color(0xFF162D2A) else Color(0xFFFFFDF7)
val SurfaceElevated: Color  get() = if (NoorThemeState.isDark) Color(0xFF1A3532) else Color(0xFFF2EFE9)

// ─── TEXT ──────────────────────────────────────────────────────
val DarkText: Color         get() = if (NoorThemeState.isDark) Color(0xFFF2ECE0) else Color(0xFF1F2937)
val GrayText: Color         get() = if (NoorThemeState.isDark) Color(0xFFB0C2BE) else Color(0xFF6B7280)
val LightGrayText: Color    get() = if (NoorThemeState.isDark) Color(0xFF7E9490) else Color(0xFF9CA3AF)

// ─── DIVIDERS & BORDERS ────────────────────────────────────────
val DividerLight: Color     get() = if (NoorThemeState.isDark) Color(0xFF23403C) else Color(0xFFE5E7EB)
val BorderLight: Color      get() = if (NoorThemeState.isDark) Color(0xFF2F514C) else Color(0xFFD1D5DB)

// ─── SEMANTIC ──────────────────────────────────────────────────
val ErrorRed         = Color(0xFFDC2626)   // Red 600
val SuccessGreen: Color get() = if (NoorThemeState.isDark) Color(0xFF4ADE80) else Color(0xFF16A34A)
val InfoBlue         = Color(0xFF2563EB)   // Blue 600
val WarningAmber     = Color(0xFFD97706)   // Amber 600

// ─── JOURNEY TASK COLORS ───────────────────────────────────────
val TaskComplete     = Color(0xFF16A34A)   // Green — completed task
val TaskActive       = Color(0xFF0F6B5B)   // Emerald — current task
val TaskLocked: Color get() = if (NoorThemeState.isDark) Color(0xFF2F514C) else Color(0xFFD1D5DB)

// ─── MULTI-HUE EMOTIONAL JEWEL PALETTE (Phase 2 Visual Lift) ──
// Deep colors stay rich for white-text hero banners; *Soft & *Ink adapt cleanly for dark mode
val TwilightDeep     = Color(0xFF12233F)
val TwilightIndigo   = Color(0xFF1E3A63)
val TwilightBright   = Color(0xFF355C91)
val TwilightSoft: Color get() = if (NoorThemeState.isDark) Color(0xFF172840) else Color(0xFFECF2FA)
val TwilightInk: Color  get() = if (NoorThemeState.isDark) Color(0xFFADC7EE) else Color(0xFF12233F)

val SunsetDeep       = Color(0xFF7B342A)
val SunsetCoral      = Color(0xFFC25B48)
val SunsetGlow       = Color(0xFFE08B6E)
val SunsetSoft: Color get() = if (NoorThemeState.isDark) Color(0xFF311E1D) else Color(0xFFFDF0EB)
val SunsetInk: Color  get() = if (NoorThemeState.isDark) Color(0xFFF2B1A4) else Color(0xFF7B342A)

val RoyalPlumDeep    = Color(0xFF3E2247)
val RoyalPlum        = Color(0xFF633A6E)
val RoyalPlumSoft: Color get() = if (NoorThemeState.isDark) Color(0xFF291B32) else Color(0xFFF5EEF7)
val RoyalPlumInk: Color get() = if (NoorThemeState.isDark) Color(0xFFDDBCE8) else Color(0xFF3E2247)

val AmberDeep        = Color(0xFF7A4E0B)
val AmberWarm        = Color(0xFFD48A1E)
val AmberSoft: Color get() = if (NoorThemeState.isDark) Color(0xFF312512) else Color(0xFFFFF5DC)
val AmberInk: Color  get() = if (NoorThemeState.isDark) Color(0xFFF5CF86) else Color(0xFF7A4E0B)

val OceanDeep        = Color(0xFF0D4454)
val OceanCalm        = Color(0xFF1D6E84)
val OceanSoft: Color get() = if (NoorThemeState.isDark) Color(0xFF122E37) else Color(0xFFE7F5F8)
val OceanInk: Color  get() = if (NoorThemeState.isDark) Color(0xFF9CD8E8) else Color(0xFF0D4454)

val WarmBlush: Color get() = if (NoorThemeState.isDark) Color(0xFF241C1A) else Color(0xFFFCF6F2)

// ═══════════════════════════════════════════════════════════════
// Subtle dot-grid background modifier for the "notebook" look
// ═══════════════════════════════════════════════════════════════
fun Modifier.gridBackground(
    gridSize: Dp = 28.dp,
    dotColor: Color = Color(0xFF0F6B5B).copy(alpha = 0.06f)
): Modifier = this.drawWithCache {
    val sizePx = gridSize.toPx()
    val dotRadius = 1f
    val points = ArrayList<Offset>()
    var x = sizePx / 2
    while (x < size.width) {
        var y = sizePx / 2
        while (y < size.height) {
            points.add(Offset(x, y))
            y += sizePx
        }
        x += sizePx
    }
    onDrawBehind {
        for (i in points.indices) {
            drawCircle(
                color = dotColor,
                radius = dotRadius,
                center = points[i]
            )
        }
    }
}

// ─── Grid line variant (for screens that prefer lines) ─────────
fun Modifier.gridLineBackground(
    gridSize: Dp = 24.dp,
    gridColor: Color = Color(0xFF0F6B5B).copy(alpha = 0.05f)
): Modifier = this.drawWithCache {
    val sizePx = gridSize.toPx()
    val width = size.width
    val height = size.height
    onDrawBehind {
        var x = 0f
        while (x < width) {
            drawLine(color = gridColor, start = Offset(x, 0f), end = Offset(x, height), strokeWidth = 0.8f)
            x += sizePx
        }
        var y = 0f
        while (y < height) {
            drawLine(color = gridColor, start = Offset(0f, y), end = Offset(width, y), strokeWidth = 0.8f)
            y += sizePx
        }
    }
}

// ─── PREMIUM ISLAMIC GEOMETRIC AND SILHOUETTE CANVAS EFFECTS ─────────────────

/**
 * A beautiful, pointed Islamic Arch shape for cards, profiles, or headers.
 */
val PointedArchShape = androidx.compose.foundation.shape.GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(0f, h)
    lineTo(0f, h * 0.35f)

    // Smooth pointed arch curve
    cubicTo(
        0f, h * 0.2f,
        w * 0.15f, h * 0.05f,
        w * 0.5f, 0f
    )
    cubicTo(
        w * 0.85f, h * 0.05f,
        w, h * 0.2f,
        w, h * 0.35f
    )
    lineTo(w, h)
    close()
}

/**
 * Draws a subtle, elegant mosque silhouette watermark at the bottom of a container.
 */
fun Modifier.mosqueSilhouette(
    color: Color = Color(0xFF0F6B5B).copy(alpha = 0.04f)
): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(0f, h)
        lineTo(0f, h * 0.75f)
        lineTo(w * 0.15f, h * 0.75f)
        lineTo(w * 0.15f, h * 0.4f)
        lineTo(w * 0.175f, h * 0.32f)
        lineTo(w * 0.2f, h * 0.4f)
        lineTo(w * 0.2f, h * 0.75f)
        lineTo(w * 0.32f, h * 0.75f)
        cubicTo(w * 0.32f, h * 0.42f, w * 0.4f, h * 0.35f, w * 0.5f, h * 0.35f)
        lineTo(w * 0.5f, h * 0.32f)
        lineTo(w * 0.5f, h * 0.35f)
        cubicTo(w * 0.6f, h * 0.35f, w * 0.68f, h * 0.42f, w * 0.68f, h * 0.75f)
        lineTo(w * 0.8f, h * 0.75f)
        lineTo(w * 0.8f, h * 0.4f)
        lineTo(w * 0.825f, h * 0.32f)
        lineTo(w * 0.85f, h * 0.4f)
        lineTo(w * 0.85f, h * 0.75f)
        lineTo(w, h * 0.75f)
        lineTo(w, h)
        close()
    }
    onDrawBehind {
        drawPath(path, color)
    }
}
/**
 * Draws a subtle arabesque arch design in the background of cards or headers.
 */
fun Modifier.arabesqueBorder(
    borderColor: Color = Color(0xFFC9A227).copy(alpha = 0.15f),
    strokeWidth: Float = 2f
): Modifier = this.drawWithCache {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        val inset = 12f
        moveTo(inset, h)
        lineTo(inset, h * 0.35f)
        cubicTo(inset, h * 0.22f, w * 0.2f, inset, w * 0.5f, inset)
        cubicTo(w * 0.8f, inset, w - inset, h * 0.22f, w - inset, h * 0.35f)
        lineTo(w - inset, h)
    }
    val stroke = Stroke(
        width = strokeWidth,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
    )
    onDrawBehind {
        drawPath(path = path, color = borderColor, style = stroke)
    }
}
