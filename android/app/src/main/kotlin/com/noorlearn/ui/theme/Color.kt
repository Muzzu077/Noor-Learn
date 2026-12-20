package com.noorlearn.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ═══════════════════════════════════════════════════════════════
// NoorLearn Design System — Modern Islamic Minimalism
// Theme: Deep Emerald + Warm Ivory + Soft Gold
// ═══════════════════════════════════════════════════════════════

// ─── PRIMARY PALETTE ───────────────────────────────────────────
val PrimaryGreen     = Color(0xFF0F6B5B)   // Deep Emerald Green
val PrimaryGreenDark = Color(0xFF09483D)   // Darker Emerald
val PrimaryGreenDeep = Color(0xFF062E27)   // Deepest shade
val LightGreen       = Color(0xFFE8F5F2)   // Emerald 50 — card tint
val LightGreenSoft   = Color(0xFFF0FAF7)   // Emerald 30 — subtle bg
val MintGreen        = Color(0xFFB8DDD6)   // Muted emerald for dividers

// ─── ACCENT / SECONDARY ────────────────────────────────────────
val OrangeAccent     = Color(0xFFC9A227)   // Soft Gold — primary accent
val OrangeLight      = Color(0xFFF9EFC7)   // Gold 50 — tag backgrounds
val GoldAccent       = Color(0xFFAA8919)   // Deep Gold — pressed state
val GoldLight        = Color(0xFFFDF6DC)   // Gold 30
val AccentTeal       = Color(0xFF2C8C7A)   // Muted Teal — secondary text

// ─── NEUTRAL BACKGROUNDS ───────────────────────────────────────
val BeigeBackground  = Color(0xFFF8F6F1)   // Warm Ivory — main background
val CardWhite        = Color(0xFFFFFFFF)   // Pure White — card surface
val SurfaceElevated  = Color(0xFFF2EFE9)   // Slightly darker ivory — elevated

// ─── TEXT ──────────────────────────────────────────────────────
val DarkText         = Color(0xFF1F2937)   // Dark Slate — primary text
val GrayText         = Color(0xFF6B7280)   // Mid gray — secondary text
val LightGrayText    = Color(0xFF9CA3AF)   // Light gray — disabled/hint

// ─── DIVIDERS & BORDERS ────────────────────────────────────────
val DividerLight     = Color(0xFFE5E7EB)   // Neutral 200
val BorderLight      = Color(0xFFD1D5DB)   // Neutral 300

// ─── SEMANTIC ──────────────────────────────────────────────────
val ErrorRed         = Color(0xFFDC2626)   // Red 600
val SuccessGreen     = Color(0xFF16A34A)   // Green 600
val InfoBlue         = Color(0xFF2563EB)   // Blue 600
val WarningAmber     = Color(0xFFD97706)   // Amber 600

// ─── JOURNEY TASK COLORS ───────────────────────────────────────
val TaskComplete     = Color(0xFF16A34A)   // Green — completed task
val TaskActive       = Color(0xFF0F6B5B)   // Emerald — current task
val TaskLocked       = Color(0xFFD1D5DB)   // Gray — locked task

// ─── MULTI-HUE EMOTIONAL JEWEL PALETTE (Phase 2 Visual Lift) ──
// Midnight Sapphire / Twilight Indigo — Night calm, SOS Reset, Noor AI & Salah Coach
val TwilightDeep     = Color(0xFF12233F)
val TwilightIndigo   = Color(0xFF1E3A63)
val TwilightBright   = Color(0xFF355C91)
val TwilightSoft     = Color(0xFFECF2FA)

// Sunset Terracotta / Dawn Rose — Heart Sanctuary, Sadness & Warm Mercy
val SunsetDeep       = Color(0xFF7B342A)
val SunsetCoral      = Color(0xFFC25B48)
val SunsetGlow       = Color(0xFFE08B6E)
val SunsetSoft       = Color(0xFFFDF0EB)

// Royal Fig Plum — Reflection Journal, Late-Evening Gratitude & Distant Return
val RoyalPlumDeep    = Color(0xFF3E2247)
val RoyalPlum        = Color(0xFF633A6E)
val RoyalPlumSoft    = Color(0xFFF5EEF7)

// Saffron Honey & Dawn Amber — Why Islam, Prophet Stories & Healing Names
val AmberDeep        = Color(0xFF7A4E0B)
val AmberWarm        = Color(0xFFD48A1E)
val AmberSoft        = Color(0xFFFFF5DC)

// Calm Ocean Teal — Stress Relief & Word Builder Clarity
val OceanDeep        = Color(0xFF0D4454)
val OceanCalm        = Color(0xFF1D6E84)
val OceanSoft        = Color(0xFFE7F5F8)

// Soft Rose-Cream background accent
val WarmBlush        = Color(0xFFFCF6F2)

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
