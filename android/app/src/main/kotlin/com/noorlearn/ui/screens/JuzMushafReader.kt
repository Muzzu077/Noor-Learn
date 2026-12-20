package com.noorlearn.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noorlearn.data.local.matchVocabularyWordsInAyah
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.model.Ayah
import com.noorlearn.domain.model.Surah
import com.noorlearn.domain.model.VocabularyWord
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.theme.*
import kotlinx.coroutines.launch

private val MushafPaper: Color get() = if (NoorThemeState.isDark) Color(0xFF132724) else Color(0xFFFFFDF7)
private val MushafPaperInnerBorder: Color get() = if (NoorThemeState.isDark) Color(0xFF2B4D46) else Color(0xFFE7DEC8)
private val MushafHeaderBg: Color get() = if (NoorThemeState.isDark) Color(0xFF1A3430) else Color(0xFFF3EFE2)
private val MushafInk: Color get() = if (NoorThemeState.isDark) Color(0xFFF2ECE0) else Color(0xFF1A1D1B)
private val MushafMarkerGold: Color get() = if (NoorThemeState.isDark) Color(0xFFE2C160) else Color(0xFF9C6F17)

private val ARABIC_INDIC_DIGITS = charArrayOf(
    '\u0660', '\u0661', '\u0662', '\u0663', '\u0664',
    '\u0665', '\u0666', '\u0667', '\u0668', '\u0669'
)

/**
 * Converts a positive integer into Eastern Arabic-Indic numerals (`١`, `٢`, ...).
 */
internal fun toArabicIndicDigits(number: Int): String {
    if (number < 0) return number.toString()
    val raw = number.toString()
    return buildString(raw.length) {
        for (ch in raw) {
            if (ch in '0'..'9') {
                append(ARABIC_INDIC_DIGITS[ch - '0'])
            } else {
                append(ch)
            }
        }
    }
}

/**
 * Represents one continuous page card inside a Juz Mushaf reading view.
 * Consecutive ayahs of the same Surah are grouped into one flowing Arabic block;
 * Surah transitions always start a fresh page block so Surah headers are preserved.
 */
data class JuzMushafPage(
    val pageNumberInJuz: Int,
    val surahId: Int,
    val ayahs: List<Ayah>,
    val showSurahHeader: Boolean,
    val showBismillah: Boolean
)

/**
 * Splits a Juz's ordered ayahs into printed-style Mushaf page blocks.
 * Rules:
 * - Different Surahs never mix on the same Mushaf block so each Surah gets its header.
 * - Page breaks respect both [maxAyahsPerPage] and [maxCharsPerPage] so long verses remain comfortable to read.
 * - Bismillah banner displays only at Surah start (`ayahNumber == 1`) excluding Surah Al-Fatihah (1, where Bismillah is Ayah 1) and Surah At-Tawbah (9).
 */
internal fun buildJuzMushafPages(
    ayahs: List<Ayah>,
    maxAyahsPerPage: Int = 16,
    maxCharsPerPage: Int = 1550
): List<JuzMushafPage> {
    if (ayahs.isEmpty()) return emptyList()
    val safeMaxAyahs = maxAyahsPerPage.coerceAtLeast(1)
    val safeMaxChars = maxCharsPerPage.coerceAtLeast(200)

    val pages = mutableListOf<JuzMushafPage>()
    val currentChunk = mutableListOf<Ayah>()
    var currentChars = 0
    var activeSurahId = ayahs.first().surahId
    var isFirstPageForSurah = true

    fun flushChunk() {
        if (currentChunk.isEmpty()) return
        val firstAyah = currentChunk.first()
        val showHeader = isFirstPageForSurah
        val showBismillah = showHeader &&
            firstAyah.ayahNumber == 1 &&
            firstAyah.surahId != 1 &&
            firstAyah.surahId != 9
        pages.add(
            JuzMushafPage(
                pageNumberInJuz = pages.size + 1,
                surahId = activeSurahId,
                ayahs = currentChunk.toList(),
                showSurahHeader = showHeader,
                showBismillah = showBismillah
            )
        )
        currentChunk.clear()
        currentChars = 0
        isFirstPageForSurah = false
    }

    for (ayah in ayahs) {
        if (ayah.surahId != activeSurahId) {
            flushChunk()
            activeSurahId = ayah.surahId
            isFirstPageForSurah = true
        } else if (
            currentChunk.isNotEmpty() &&
            (currentChunk.size >= safeMaxAyahs || currentChars + ayah.arabicText.length > safeMaxChars)
        ) {
            flushChunk()
        }
        currentChunk.add(ayah)
        currentChars += ayah.arabicText.length
    }
    flushChunk()

    return pages
}

internal fun buildJuzSurahJumpTargets(juzPages: List<JuzMushafPage>): List<Pair<Int, Int>> {
    val seen = LinkedHashMap<Int, Int>()
    juzPages.forEachIndexed { idx, page ->
        if (!seen.containsKey(page.surahId)) {
            seen[page.surahId] = idx
        }
    }
    return seen.entries.map { it.key to it.value }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JuzMushafView(
    juzNumber: Int,
    juzPages: List<JuzMushafPage>,
    surahMap: Map<Int, Surah>,
    bookmarkedAyahIds: Set<Int>,
    fontSizeSp: Float,
    listState: LazyListState,
    regionalTranslations: Map<Int, String> = emptyMap(),
    vocabLookupIndex: Map<String, VocabularyWord> = emptyMap(),
    activeAudioKey: String? = null,
    onRequestSurahTranslation: (Int) -> Unit = {},
    onPlayAyahAudio: (Ayah) -> Unit = {},
    onSpeakVocabWord: (Ayah, VocabularyWord) -> Unit = { _, _ -> },
    onSpeakTranslation: (Int, String) -> Unit = { _, _ -> },
    onPlaySurahAudio: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onNavigateToJuz: (Int) -> Unit
) {
    var sheetPage by remember { mutableStateOf<JuzMushafPage?>(null) }
    val appLanguage = LocalAppLanguage.current
    val strings = LocalStrings.current
    val coroutineScope = rememberCoroutineScope()
    val surahJumpTargets = remember(juzPages) { buildJuzSurahJumpTargets(juzPages) }
    val activeSurahId by remember(juzPages, listState) {
        derivedStateOf {
            juzPages.getOrNull(listState.firstVisibleItemIndex.coerceIn(0, (juzPages.size - 1).coerceAtLeast(0)))
                ?.surahId
        }
    }

    var didResetInitialScroll by remember(juzNumber) { mutableStateOf(false) }

    LaunchedEffect(juzNumber, juzPages.size) {
        if (juzPages.isNotEmpty() && !didResetInitialScroll) {
            didResetInitialScroll = true
            if (listState.firstVisibleItemIndex != 0 || listState.firstVisibleItemScrollOffset != 0) {
                listState.scrollToItem(0)
            }
        }
    }

    if (juzPages.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryGreen)
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (surahJumpTargets.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardWhite.copy(alpha = 0.94f))
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                surahJumpTargets.forEach { (surahId, firstPageIdx) ->
                    val selected = surahId == activeSurahId
                    val label = surahMap[surahId]?.nameRoman ?: "Surah $surahId"
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) PrimaryGreen else MushafHeaderBg,
                        border = BorderStroke(1.dp, if (selected) PrimaryGreen else GoldAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.clickable {
                            coroutineScope.launch {
                                listState.animateScrollToItem(firstPageIdx)
                            }
                        }
                    ) {
                        Text(
                            text = "$surahId. $label",
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else PrimaryTextAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) {
            itemsIndexed(
                items = juzPages,
                key = { _, page -> "juz_${juzNumber}_p_${page.pageNumberInJuz}_s_${page.surahId}" }
            ) { _, page ->
                val surah = surahMap[page.surahId]
                MushafPageCard(
                    juzNumber = juzNumber,
                    page = page,
                    totalPages = juzPages.size,
                    surah = surah,
                    fontSizeSp = fontSizeSp,
                    hasBookmarkedVerse = page.ayahs.any { it.id in bookmarkedAyahIds },
                    onPlaySurahAudio = { onPlaySurahAudio(page.surahId) },
                    onOpenPageBookmarks = {
                        sheetPage = page
                        onRequestSurahTranslation(page.surahId)
                    }
                )
            }

            item(key = "juz_footer_nav_$juzNumber") {
                JuzFooterNavBar(
                    juzNumber = juzNumber,
                    onNavigateToJuz = onNavigateToJuz
                )
            }
        }
    }

    sheetPage?.let { activePage ->
        val sheetSurah = surahMap[activePage.surahId]
        val surahName = sheetSurah?.nameRoman ?: "Surah ${activePage.surahId}"
        LaunchedEffect(activePage.surahId, appLanguage) {
            onRequestSurahTranslation(activePage.surahId)
        }
        ModalBottomSheet(
            onDismissRequest = { sheetPage = null },
            containerColor = MushafPaper,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "$surahName \u2022 Page ${activePage.pageNumberInJuz}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PrimaryGreen
                        )
                        Text(
                            text = "Tap bookmark to save any verse from this page",
                            fontSize = 12.sp,
                            color = GrayText
                        )
                    }
                    FilledTonalButton(
                        onClick = { onPlaySurahAudio(activePage.surahId) },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = LightGreen,
                            contentColor = PrimaryGreen
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Recite Surah", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier.heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(activePage.ayahs, key = { it.id }) { ayah ->
                        val isSaved = ayah.id in bookmarkedAyahIds
                        val isPlayingAyah = activeAudioKey == "ayah_qari_${ayah.id}"
                        val matchedWords = remember(ayah.arabicText, vocabLookupIndex) {
                            if (vocabLookupIndex.isEmpty()) emptyList()
                            else matchVocabularyWordsInAyah(ayah.arabicText, vocabLookupIndex)
                        }
                        var selectedWord by remember(ayah.id) { mutableStateOf<VocabularyWord?>(null) }
                        val trText = regionalTranslations[ayah.surahId * 1000 + ayah.ayahNumber]
                            ?.takeIf { it.isNotBlank() }
                            ?: ayah.translationEn
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, DividerLight)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(LightGreen),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${ayah.ayahNumber}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = PrimaryTextAccent
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = ayah.arabicText,
                                        fontFamily = ArabicFontFamily,
                                        fontSize = 18.sp,
                                        lineHeight = 30.sp,
                                        color = MushafInk,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onToggleBookmark(ayah.id) }) {
                                        Icon(
                                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                            contentDescription = if (isSaved) "Remove bookmark" else "Save bookmark",
                                            tint = if (isSaved) MushafMarkerGold else GrayText
                                        )
                                    }
                                }
                                if (trText.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = trText,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp,
                                        fontFamily = if (appLanguage == AppLanguage.URDU) UrduFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
                                        color = GrayText
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilledTonalButton(
                                        onClick = { onPlayAyahAudio(ayah) },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = if (isPlayingAyah) TwilightIndigo else TwilightSoft,
                                            contentColor = if (isPlayingAyah) Color.White else TwilightInk
                                        ),
                                        shape = RoundedCornerShape(999.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isPlayingAyah) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isPlayingAyah) strings.stopAction else strings.listenAction,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    FilledTonalButton(
                                        onClick = { onSpeakTranslation(ayah.id, trText) },
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = LightGreen,
                                            contentColor = PrimaryTextAccent
                                        ),
                                        shape = RoundedCornerShape(999.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.hearMeaning, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                if (matchedWords.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        matchedWords.forEach { word ->
                                            val active = selectedWord?.id == word.id
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = if (active) OceanCalm else OceanSoft,
                                                border = BorderStroke(1.dp, OceanCalm.copy(alpha = 0.25f)),
                                                modifier = Modifier.clickable {
                                                    selectedWord = if (active) null else word
                                                    onSpeakVocabWord(ayah, word)
                                                }
                                            ) {
                                                Text(
                                                    text = "${word.arabic} • ${word.meaningFor(appLanguage)}",
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                    fontSize = 11.sp,
                                                    fontFamily = if (appLanguage == AppLanguage.URDU) UrduFontFamily else MaterialTheme.typography.labelSmall.fontFamily,
                                                    color = if (active) Color.White else OceanInk,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }
                                    selectedWord?.let { w ->
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = AmberSoft,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "${w.transliteration} • ${w.meaningFor(appLanguage)}  (${tr("Root:")} ${w.rootLetters})",
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                fontSize = 11.5.sp,
                                                color = AmberInk,
                                                fontWeight = FontWeight.Medium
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
}

@Composable
private fun MushafPageCard(
    juzNumber: Int,
    page: JuzMushafPage,
    totalPages: Int,
    surah: Surah?,
    fontSizeSp: Float,
    hasBookmarkedVerse: Boolean,
    onPlaySurahAudio: () -> Unit,
    onOpenPageBookmarks: () -> Unit
) {
    val surahNameRoman = surah?.nameRoman ?: "Surah ${page.surahId}"
    val surahNameArabic = surah?.arabicName ?: ""
    val firstAyahNum = page.ayahs.first().ayahNumber
    val lastAyahNum = page.ayahs.last().ayahNumber

    val mushafAnnotatedText = remember(page.ayahs, fontSizeSp) {
        buildAnnotatedString {
            page.ayahs.forEachIndexed { idx, ayah ->
                append(ayah.arabicText.trim())
                append("\u00A0")
                withStyle(
                    SpanStyle(
                        color = MushafMarkerGold,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = (fontSizeSp * 0.86f).sp
                    )
                ) {
                    append("\uFD3F${toArabicIndicDigits(ayah.ayahNumber)}\uFD3E")
                }
                if (idx != page.ayahs.lastIndex) {
                    append(" ")
                }
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = MushafMarkerGold.copy(alpha = 0.14f)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MushafPaper),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp)
                .border(0.8.dp, MushafPaperInnerBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Optional ornate Surah title banner at start of each Surah section inside the Juz
            if (page.showSurahHeader) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MushafHeaderBg,
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Surah ${page.surahId} \u2022 $surahNameRoman",
                                fontFamily = LibreCaslonTextFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = PrimaryTextAccent
                            )
                            if (firstAyahNum > 1) {
                                Text(
                                    text = "Continues from Ayah $firstAyahNum",
                                    fontSize = 11.sp,
                                    color = GrayText
                                )
                            } else if (!surah?.revelationType.isNullOrBlank()) {
                                Text(
                                    text = "${surah?.revelationType} \u2022 ${surah?.totalAyah ?: 0} Ayahs",
                                    fontSize = 11.sp,
                                    color = GrayText
                                )
                            }
                        }

                        if (surahNameArabic.isNotBlank()) {
                            Text(
                                text = surahNameArabic,
                                fontFamily = ArabicFontFamily,
                                fontSize = 19.sp,
                                color = PrimaryGreen,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }

                        IconButton(
                            onClick = onPlaySurahAudio,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(PrimaryGreen.copy(alpha = 0.1f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Listen to $surahNameRoman",
                                tint = PrimaryGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Ornate Bismillah line (excluded cleanly on Surah 1 & Surah 9 & mid-Surah continuations)
            if (page.showBismillah) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    PrimaryGreen.copy(alpha = 0.06f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "\u0628\u0650\u0633\u0652\u0645\u0650 \u0627\u0644\u0644\u0651\u064E\u0647\u0650 \u0627\u0644\u0631\u0651\u064E\u062D\u0652\u0645\u064E\u0670\u0646\u0650 \u0627\u0644\u0631\u0651\u064E\u062D\u0650\u064A\u0645\u0650",
                        fontFamily = ArabicFontFamily,
                        fontSize = (fontSizeSp * 0.92f).sp,
                        lineHeight = (fontSizeSp * 1.6f).sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryTextAccent,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Flowing RTL Mushaf Arabic paragraph with inline verse end rosettes
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = mushafAnnotatedText,
                    fontFamily = ArabicFontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.95f).sp,
                    color = MushafInk,
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MushafPaperInnerBorder, thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Subtle Mushaf folio line at bottom of page
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Juz $juzNumber \u2022 $surahNameRoman ($firstAyahNum\u2013$lastAyahNum)",
                    fontSize = 11.sp,
                    color = GrayText,
                    fontWeight = FontWeight.Medium
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${page.pageNumberInJuz} / $totalPages",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MushafMarkerGold
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (hasBookmarkedVerse) GoldAccent.copy(alpha = 0.16f) else LightGreen.copy(alpha = 0.7f),
                        modifier = Modifier.clickable(onClick = onOpenPageBookmarks)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (hasBookmarkedVerse) Icons.Filled.Bookmark else Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "Bookmark or inspect verses on this page",
                                tint = if (hasBookmarkedVerse) MushafMarkerGold else PrimaryGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Verses",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (hasBookmarkedVerse) MushafMarkerGold else PrimaryGreen
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JuzFooterNavBar(
    juzNumber: Int,
    onNavigateToJuz: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, DividerLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { onNavigateToJuz(juzNumber - 1) },
                enabled = juzNumber > 1,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(Icons.Filled.ChevronLeft, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (juzNumber > 1) "Juz ${juzNumber - 1}" else "Start",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "End of Juz $juzNumber",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryGreen
            )

            Button(
                onClick = { onNavigateToJuz(juzNumber + 1) },
                enabled = juzNumber < 30,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (juzNumber < 30) "Juz ${juzNumber + 1}" else "Completed",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                if (juzNumber < 30) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
