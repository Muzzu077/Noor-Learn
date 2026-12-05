package com.noorlearn.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.DividerLight
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.PrimaryGreen

enum class TajweedRuleType(
    val title: String,
    val hint: String,
    val colorHex: Long,
    val qaidaChapter: Int
) {
    GHUNNAH("Ghunnah", "Hold a nasal hum for 2 counts on نّ or مّ", 0xFF0E7C52, 12),
    QALQALAH("Qalqalah", "Echoing bounce on ق ط ب ج د with Sukoon", 0xFF1D6FD8, 10),
    MADD("Madd", "Elongate the vowel smoothly (آ / ٰ / ٓ)", 0xFFC94A29, 8),
    NOON_SAKINAH("Noon / Tanween", "Apply nasal/clear/merged rule on نْ or ً ٍ ٌ", 0xFF7B3FA0, 15)
}

internal data class TajweedSpan(
    val start: Int,
    val endExclusive: Int,
    val rule: TajweedRuleType
)

private val QALQALAH_LETTERS = setOf('\u0642', '\u0637', '\u0628', '\u062C', '\u062F')
private const val SHADDAH = '\u0651'
private const val SUKOON_STD = '\u0652'
private const val SUKOON_UTHMANI = '\u06E1'
private const val MADDAH_ABOVE = '\u0653'
private const val DAGGER_ALIF = '\u0670'
private const val ALIF_MADDA = '\u0622'
private val TANWEEN_MARKS = setOf('\u064B', '\u064C', '\u064D')

private fun isArabicCombiningMark(ch: Char): Boolean {
    val code = ch.code
    return code in 0x0610..0x061A ||
        code in 0x064B..0x065F ||
        code == 0x0670 ||
        code in 0x06D6..0x06ED
}

/**
 * Identifies visible letter+diacritic clusters in Qur'anic Arabic text that carry core Tajweed rules
 * taught in Noorani Qaida (Ghunnah, Qalqalah, Madd, Noon Sakinah / Tanween).
 */
internal fun findTajweedSpans(arabic: String): List<TajweedSpan> {
    if (arabic.isBlank()) return emptyList()
    val spans = mutableListOf<TajweedSpan>()
    var i = 0
    while (i < arabic.length) {
        val base = arabic[i]
        var clusterEnd = i + 1
        while (clusterEnd < arabic.length && isArabicCombiningMark(arabic[clusterEnd])) {
            clusterEnd++
        }

        val cluster = arabic.substring(i, clusterEnd)
        val hasShaddah = cluster.indexOf(SHADDAH) >= 0
        val hasSukoon = cluster.indexOf(SUKOON_STD) >= 0 || cluster.indexOf(SUKOON_UTHMANI) >= 0
        val hasMadd = base == ALIF_MADDA ||
            cluster.indexOf(MADDAH_ABOVE) >= 0 ||
            cluster.indexOf(DAGGER_ALIF) >= 0
        val hasTanween = cluster.any { it in TANWEEN_MARKS }

        val detectedRule = when {
            (base == '\u0646' || base == '\u0645') && hasShaddah -> TajweedRuleType.GHUNNAH
            base in QALQALAH_LETTERS && hasSukoon -> TajweedRuleType.QALQALAH
            hasMadd -> TajweedRuleType.MADD
            hasTanween || (base == '\u0646' && hasSukoon) -> TajweedRuleType.NOON_SAKINAH
            else -> null
        }

        if (detectedRule != null) {
            spans.add(TajweedSpan(i, clusterEnd, detectedRule))
        }
        i = clusterEnd
    }
    return spans
}

fun buildTajweedAnnotatedString(
    arabic: String,
    enabled: Boolean,
    defaultColor: Color = DarkText
): AnnotatedString {
    if (!enabled || arabic.isBlank()) {
        return AnnotatedString(arabic)
    }
    val spans = findTajweedSpans(arabic)
    if (spans.isEmpty()) return AnnotatedString(arabic)

    return buildAnnotatedString {
        var cursor = 0
        for (span in spans) {
            if (span.start > cursor) {
                withStyle(SpanStyle(color = defaultColor)) {
                    append(arabic.substring(cursor, span.start))
                }
            }
            withStyle(SpanStyle(color = Color(span.rule.colorHex), fontWeight = FontWeight.SemiBold)) {
                append(arabic.substring(span.start, span.endExclusive))
            }
            cursor = span.endExclusive
        }
        if (cursor < arabic.length) {
            withStyle(SpanStyle(color = defaultColor)) {
                append(arabic.substring(cursor))
            }
        }
    }
}

@Composable
fun TajweedLegendBar(
    modifier: Modifier = Modifier,
    onPracticeQaidaChapter: (Int) -> Unit = {}
) {
    var selectedRule by remember { mutableStateOf<TajweedRuleType?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, DividerLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TajweedRuleType.entries.forEach { rule ->
                    val ruleColor = Color(rule.colorHex)
                    val isSelected = selectedRule == rule
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) ruleColor.copy(alpha = 0.14f) else Color.Transparent,
                        modifier = Modifier.clickable {
                            selectedRule = if (isSelected) null else rule
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(ruleColor)
                            )
                            Text(
                                text = rule.title,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ruleColor
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = selectedRule != null) {
            selectedRule?.let { rule ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LightGreen.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, Color(rule.colorHex).copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(rule.colorHex)
                            )
                            Text(
                                text = rule.hint,
                                fontSize = 11.5.sp,
                                color = GrayText
                            )
                        }
                        TextButton(
                            onClick = { onPracticeQaidaChapter(rule.qaidaChapter) },
                            colors = ButtonDefaults.textButtonColors(contentColor = PrimaryGreen),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Qaida Ch. ${rule.qaidaChapter} \u2192",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
