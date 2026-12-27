package com.noorlearn.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noorlearn.domain.model.QaidaItem
import com.noorlearn.ui.theme.*

data class ArabicLetterForm(
    val letter: String,
    val name: String,
    val connectsLeft: Boolean
)

data class LetterJoinSampleWord(
    val joinedWord: String,
    val transliteration: String,
    val meaning: String,
    val parts: List<String>
)

internal val ARABIC_LETTER_FORMS = listOf(
    ArabicLetterForm("ا", "Alif", connectsLeft = false),
    ArabicLetterForm("ب", "Baa", connectsLeft = true),
    ArabicLetterForm("ت", "Taa", connectsLeft = true),
    ArabicLetterForm("ث", "Thaa", connectsLeft = true),
    ArabicLetterForm("ج", "Jeem", connectsLeft = true),
    ArabicLetterForm("ح", "Haa", connectsLeft = true),
    ArabicLetterForm("خ", "Khaa", connectsLeft = true),
    ArabicLetterForm("د", "Dal", connectsLeft = false),
    ArabicLetterForm("ذ", "Dhal", connectsLeft = false),
    ArabicLetterForm("ر", "Raa", connectsLeft = false),
    ArabicLetterForm("ز", "Zay", connectsLeft = false),
    ArabicLetterForm("س", "Seen", connectsLeft = true),
    ArabicLetterForm("ش", "Sheen", connectsLeft = true),
    ArabicLetterForm("ص", "Saad", connectsLeft = true),
    ArabicLetterForm("ض", "Dhaad", connectsLeft = true),
    ArabicLetterForm("ط", "Toa", connectsLeft = true),
    ArabicLetterForm("ظ", "Dhaa", connectsLeft = true),
    ArabicLetterForm("ع", "Ain", connectsLeft = true),
    ArabicLetterForm("غ", "Ghain", connectsLeft = true),
    ArabicLetterForm("ف", "Faa", connectsLeft = true),
    ArabicLetterForm("ق", "Qaaf", connectsLeft = true),
    ArabicLetterForm("ك", "Kaaf", connectsLeft = true),
    ArabicLetterForm("ل", "Laam", connectsLeft = true),
    ArabicLetterForm("م", "Meem", connectsLeft = true),
    ArabicLetterForm("ن", "Noon", connectsLeft = true),
    ArabicLetterForm("ه", "Haa", connectsLeft = true),
    ArabicLetterForm("و", "Waw", connectsLeft = false),
    ArabicLetterForm("ي", "Yaa", connectsLeft = true)
)

internal val STARTER_JOIN_WORDS = listOf(
    LetterJoinSampleWord("كَتَبَ", "Kataba", "He wrote", listOf("ك", "ت", "ب")),
    LetterJoinSampleWord("رَحِمَ", "Rahima", "He showed mercy", listOf("ر", "ح", "م")),
    LetterJoinSampleWord("بَيْت", "Bayt", "House / Home", listOf("ب", "ي", "ت")),
    LetterJoinSampleWord("حَمِدَ", "Hamida", "He praised", listOf("ح", "م", "د")),
    LetterJoinSampleWord("سَلِمَ", "Salima", "Safe / Peace", listOf("س", "ل", "م")),
    LetterJoinSampleWord("قَرَأَ", "Qara'a", "He read", listOf("ق", "ر", "ا"))
)

enum class ArabicPosition {
    ISOLATED,
    INITIAL,
    MEDIAL,
    FINAL
}

internal fun formatPositionalForm(letter: ArabicLetterForm, position: ArabicPosition): String {
    val zwj = "\u200D"
    return when (position) {
        ArabicPosition.ISOLATED -> letter.letter
        ArabicPosition.INITIAL -> if (letter.connectsLeft) "${letter.letter}$zwj" else letter.letter
        ArabicPosition.MEDIAL -> if (letter.connectsLeft) "$zwj${letter.letter}$zwj" else "$zwj${letter.letter}"
        ArabicPosition.FINAL -> "$zwj${letter.letter}"
    }
}

/**
 * Computes actual positional shapes (`INITIAL`/`MEDIAL`/`FINAL`/`ISOLATED`) of a sequence of letters
 * considering right-connect-only breaks (`ا د ذ ر ز و`).
 */
internal fun computeWordPositionalShapes(letters: List<ArabicLetterForm>): List<Pair<ArabicLetterForm, String>> {
    return letters.mapIndexed { idx, letter ->
        val prevConnects = idx > 0 && letters[idx - 1].connectsLeft
        val nextExists = idx < letters.lastIndex
        val position = when {
            !prevConnects && (!nextExists || !letter.connectsLeft) -> ArabicPosition.ISOLATED
            !prevConnects -> ArabicPosition.INITIAL
            !nextExists || !letter.connectsLeft -> ArabicPosition.FINAL
            else -> ArabicPosition.MEDIAL
        }
        letter to formatPositionalForm(letter, position)
    }
}

internal fun joinLettersIntoWord(letters: List<ArabicLetterForm>): String {
    if (letters.isEmpty()) return ""
    return letters.joinToString(separator = "") { it.letter }
}

private fun tracingInkColors(): List<Color> = listOf(
    PrimaryGreen,
    GoldAccent,
    DarkText
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QaidaTracingSheet(
    items: List<QaidaItem>,
    initialIndex: Int,
    onListenItem: (QaidaItem) -> Unit,
    onDismiss: () -> Unit
) {
    val traceableItems = remember(items) {
        val shortOnes = items.filter { it.arabic.length <= 5 }
        shortOnes.ifEmpty { items }
    }
    var currentIndex by remember(traceableItems, initialIndex) {
        mutableIntStateOf(initialIndex.coerceIn(0, (traceableItems.size - 1).coerceAtLeast(0)))
    }
    var inkIndex by remember { mutableIntStateOf(0) }
    val inkColors = tracingInkColors()
    val inkColor = inkColors[inkIndex.coerceIn(0, inkColors.lastIndex)]
    val active = traceableItems.getOrNull(currentIndex) ?: return

    val strokes = remember(active.id) { mutableStateListOf<List<Offset>>() }
    var activeStroke by remember(active.id) { mutableStateOf<List<Offset>>(emptyList()) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Trace & Write: ${active.transliteration}",
                        fontFamily = LibreCaslonTextFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DarkText
                    )
                    Text(
                        text = "Follow from the right side smoothly across the guide",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = GrayText)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Ink swatch selector + RTL start pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ink:", fontSize = 12.sp, color = GrayText)
                    inkColors.forEachIndexed { idx, swatch ->
                        val selected = idx == inkIndex
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) OrangeAccent else DividerLight,
                                    shape = CircleShape
                                )
                                .clickable { inkIndex = idx }
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(999.dp), color = OrangeLight) {
                    Text(
                        text = "\u2190 Start Right-to-Left",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = GoldAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Warm ruled slate canvas with faded Arabic letter guide
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(232.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(CardIvory)
                    .border(1.5.dp, PrimaryGreen.copy(alpha = 0.25f), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val midY = size.height * 0.56f
                    val topY = size.height * 0.25f
                    val botY = size.height * 0.82f
                    drawLine(
                        color = DividerLight,
                        start = Offset(24f, topY),
                        end = Offset(size.width - 24f, topY),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = GoldAccent.copy(alpha = 0.35f),
                        start = Offset(24f, midY),
                        end = Offset(size.width - 24f, midY),
                        strokeWidth = 2.5f
                    )
                    drawLine(
                        color = DividerLight,
                        start = Offset(24f, botY),
                        end = Offset(size.width - 24f, botY),
                        strokeWidth = 2f
                    )
                }

                Text(
                    text = active.arabic,
                    fontFamily = ArabicFontFamily,
                    fontSize = if (active.arabic.length <= 2) 136.sp else 92.sp,
                    color = PrimaryGreen.copy(alpha = 0.14f),
                    textAlign = TextAlign.Center
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(active.id, inkIndex) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    activeStroke = listOf(offset)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    activeStroke = activeStroke + change.position
                                },
                                onDragEnd = {
                                    if (activeStroke.isNotEmpty()) {
                                        strokes.add(activeStroke)
                                        activeStroke = emptyList()
                                    }
                                },
                                onDragCancel = {
                                    activeStroke = emptyList()
                                }
                            )
                        }
                ) {
                    val drawStroke: (List<Offset>) -> Unit = { points ->
                        if (points.size >= 2) {
                            val path = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (i in 1 until points.size) {
                                    lineTo(points[i].x, points[i].y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = inkColor,
                                style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        } else if (points.size == 1) {
                            drawCircle(color = inkColor, radius = 8f, center = points.first())
                        }
                    }

                    strokes.forEach { drawStroke(it) }
                    if (activeStroke.isNotEmpty()) {
                        drawStroke(activeStroke)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex)
                    },
                    enabled = strokes.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Undo", fontSize = 12.5.sp)
                }

                OutlinedButton(
                    onClick = { strokes.clear() },
                    enabled = strokes.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear", fontSize = 12.5.sp)
                }

                Button(
                    onClick = { onListenItem(active) },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.1f)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Listen", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { if (currentIndex > 0) currentIndex-- },
                    enabled = currentIndex > 0,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Prev")
                }

                Text(
                    text = "${currentIndex + 1} / ${traceableItems.size}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GrayText
                )

                OutlinedButton(
                    onClick = { if (currentIndex < traceableItems.lastIndex) currentIndex++ },
                    enabled = currentIndex < traceableItems.lastIndex,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Next")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArabicLetterJoinSheet(
    onSpeakArabic: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedLetter by remember { mutableStateOf(ARABIC_LETTER_FORMS[1]) }
    var activeSlotIndex by remember { mutableIntStateOf(0) }
    var selectedLetters by remember {
        mutableStateOf(
            listOf(
                ARABIC_LETTER_FORMS.first { it.letter == "ك" },
                ARABIC_LETTER_FORMS.first { it.letter == "ت" },
                ARABIC_LETTER_FORMS.first { it.letter == "ب" }
            )
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "How Arabic Letters Connect",
                        fontFamily = LibreCaslonTextFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DarkText
                    )
                    Text(
                        text = "Select a slot below, then tap any letter to inspect & join",
                        fontSize = 12.sp,
                        color = GrayText
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = GrayText)
                }
            }

            // Letter selector strip (RTL order) — inspects forms AND updates active joiner slot directly
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ARABIC_LETTER_FORMS.forEach { letter ->
                        val active = letter.letter == selectedLetter.letter
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) PrimaryGreen else BeigeBackground,
                            border = BorderStroke(
                                1.dp,
                                if (active) PrimaryGreen else DividerLight
                            ),
                            modifier = Modifier.clickable {
                                selectedLetter = letter
                                selectedLetters = selectedLetters.toMutableList().also {
                                    it[activeSlotIndex] = letter
                                }
                                onSpeakArabic(letter.letter)
                            }
                        ) {
                            Text(
                                text = letter.letter,
                                fontFamily = ArabicFontFamily,
                                fontSize = 24.sp,
                                color = if (active) Color.White else DarkText,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Positional Forms Matrix
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = BeigeBackground,
                border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selectedLetter.name} (${selectedLetter.letter})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = PrimaryTextAccent
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedLetter.connectsLeft) LightGreen else OrangeLight
                        ) {
                            Text(
                                text = if (selectedLetter.connectsLeft) "Connects both sides" else "Right-connect only (never joins left)",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selectedLetter.connectsLeft) PrimaryGreen else GoldAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "Isolated" to ArabicPosition.ISOLATED,
                                "Start" to ArabicPosition.INITIAL,
                                "Middle" to ArabicPosition.MEDIAL,
                                "End" to ArabicPosition.FINAL
                            ).forEach { (label, pos) ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CardWhite,
                                    border = BorderStroke(1.dp, DividerLight),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = formatPositionalForm(selectedLetter, pos),
                                            fontFamily = ArabicFontFamily,
                                            fontSize = 28.sp,
                                            color = PrimaryGreen
                                        )
                                        Text(
                                            text = label,
                                            fontSize = 10.5.sp,
                                            color = GrayText,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = DividerLight)

            Text(
                text = "Tap a starter word or pick slots 1–3 above",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = DarkText
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                STARTER_JOIN_WORDS.forEach { sample ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LightGreen.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.25f)),
                        modifier = Modifier.clickable {
                            selectedLetters = sample.parts.mapNotNull { ch ->
                                ARABIC_LETTER_FORMS.firstOrNull { it.letter == ch }
                            }
                            onSpeakArabic(sample.joinedWord)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = sample.joinedWord,
                                fontFamily = ArabicFontFamily,
                                fontSize = 22.sp,
                                color = PrimaryTextAccent
                            )
                            Text(
                                text = "${sample.transliteration} \u2022 ${sample.meaning}",
                                fontSize = 10.5.sp,
                                color = GrayText
                            )
                        }
                    }
                }
            }

            // Custom 3-letter builder preview with direct tap-slot assignment + live positional forms
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CardIvory,
                border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                val joinedResult = joinLettersIntoWord(selectedLetters)
                val positionalBreakdown = remember(selectedLetters) { computeWordPositionalShapes(selectedLetters) }

                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tap a slot, then pick any Arabic letter above",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GoldAccent
                        )
                        FilledTonalIconButton(
                            onClick = { onSpeakArabic(joinedResult) },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = LightGreen,
                                contentColor = PrimaryGreen
                            ),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear word", modifier = Modifier.size(18.dp))
                        }
                    }

                    Text(
                        text = joinedResult,
                        fontFamily = ArabicFontFamily,
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            positionalBreakdown.forEachIndexed { idx, (letter, shaped) ->
                                val isSlotSelected = idx == activeSlotIndex
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSlotSelected) LightGreen else CardWhite,
                                    border = BorderStroke(
                                        width = if (isSlotSelected) 1.5.dp else 1.dp,
                                        color = if (isSlotSelected) PrimaryGreen else DividerLight
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            activeSlotIndex = idx
                                            selectedLetter = letter
                                        }
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = shaped,
                                            fontFamily = ArabicFontFamily,
                                            fontSize = 24.sp,
                                            color = PrimaryTextAccent
                                        )
                                        Text(
                                            text = "Slot ${idx + 1}: ${letter.name}",
                                            fontSize = 10.sp,
                                            fontWeight = if (isSlotSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSlotSelected) PrimaryGreen else GrayText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
