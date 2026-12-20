package com.noorlearn.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.noorlearn.data.local.buildVocabLookupIndex
import com.noorlearn.data.local.computeVerseWordCoveragePercent
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.model.VocabularyWord
import com.noorlearn.ui.components.LanguageQuickChip
import com.noorlearn.ui.components.LanguageSelectionDialog
import com.noorlearn.ui.components.RegionalSpeechController
import com.noorlearn.ui.components.rememberRegionalSpeechController
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabularyBuilderScreen(
    navController: NavController,
    viewModel: VocabularyBuilderViewModel = hiltViewModel()
) {
    val words by viewModel.words.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val quizQuestions by viewModel.quizQuestions.collectAsState()

    val filteredWords = remember(words, selectedFilter) {
        when (selectedFilter) {
            "All" -> words
            "Due Today" -> words.filter { it.isDueForReview }
            else -> words.filter { it.category == selectedFilter }
        }
    }

    var currentIndex by remember(selectedFilter) { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var isListeningQuizMode by remember { mutableStateOf(false) }

    val fatihahSample = remember {
        listOf(
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            "الرَّحْمَٰنِ الرَّحِيمِ",
            "مَالِكِ يَوْمِ الدِّينِ",
            "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
            "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
            "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ"
        )
    }
    val fatihahCoverage = remember(words) {
        if (words.isEmpty()) 0
        else computeVerseWordCoveragePercent(fatihahSample, buildVocabLookupIndex(words))
    }

    val safeIndex = if (filteredWords.isEmpty()) 0 else currentIndex.coerceIn(0, filteredWords.lastIndex)
    val activeWord = filteredWords.getOrNull(safeIndex)
    val dueCount = remember(words) { words.count { it.isDueForReview } }

    val activeLanguage = LocalAppLanguage.current
    val strings = LocalStrings.current
    val speechController: RegionalSpeechController = rememberRegionalSpeechController()
    var showLanguageDialog by remember { mutableStateOf(false) }

    val speakArabicWord: (VocabularyWord) -> Unit = { word ->
        speechController.speakArabicWord(
            key = "vocab_word_${word.id}",
            fullVowelArabic = word.ttsText,
            qariAudioUrl = word.audioUrl,
            speed = 0.90f
        )
    }
    val spellArabicLetters: (VocabularyWord) -> Unit = { word ->
        speechController.spellArabicLetters(
            key = "vocab_spell_${word.id}",
            arabicText = word.arabic
        )
    }
    val speakMeaning: (String, String) -> Unit = { key, text ->
        speechController.speakTranslation(key = key, text = text, language = activeLanguage)
    }

    LaunchedEffect(safeIndex, selectedFilter) {
        isFlipped = false
        speechController.stop()
    }

    if (showLanguageDialog) {
        LanguageSelectionDialog(onDismiss = { showLanguageDialog = false })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            strings.wordBuilderTitle,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen,
                            fontSize = 18.sp
                        )
                        Text(
                            "${words.count { it.isMastered }} / ${words.size} • $dueCount due",
                            fontSize = 11.5.sp,
                            color = GrayText
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryGreen)
                    }
                },
                actions = {
                    LanguageQuickChip(
                        onClick = { showLanguageDialog = true },
                        containerColor = BeigeBackground,
                        contentColor = PrimaryGreen,
                        borderColor = PrimaryGreen.copy(alpha = 0.25f),
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    if (words.size >= 4) {
                        FilledTonalIconButton(
                            onClick = {
                                isListeningQuizMode = true
                                viewModel.startQuiz(filteredWords, activeLanguage)
                            },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = OceanSoft,
                                contentColor = OceanDeep
                            ),
                            modifier = Modifier.size(34.dp).padding(end = 2.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listening Quiz", modifier = Modifier.size(16.dp))
                        }
                        FilledTonalButton(
                            onClick = {
                                isListeningQuizMode = false
                                viewModel.startQuiz(filteredWords, activeLanguage)
                            },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = LightGreen,
                                contentColor = PrimaryGreen
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.wordBuilderQuizHint, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite, titleContentColor = PrimaryTextAccent)
            )
        },
        containerColor = BeigeBackground
    ) { padding ->
        if (words.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryGreen)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BeigeBackground)
                    .gridBackground(dotColor = PrimaryGreen.copy(alpha = 0.04f))
                    .padding(padding)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Category & Spaced Repetition Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    viewModel.categories.forEach { category ->
                        val selected = category == selectedFilter
                        val labelText = when (category) {
                            "Due Today" -> "Due Today ($dueCount)"
                            "All" -> "All (${words.size})"
                            else -> category
                        }
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectFilter(category) },
                            label = {
                                Text(
                                    text = labelText,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryGreen,
                                selectedLabelColor = Color.White,
                                containerColor = CardWhite,
                                labelColor = DarkText
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                speechController.speechNotice?.let { notice ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = OrangeLight,
                        border = BorderStroke(1.dp, OrangeAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(notice, fontSize = 11.5.sp, color = DarkText, modifier = Modifier.weight(1f))
                            TextButton(onClick = { speechController.openInstallVoiceData() }) {
                                Text("Install Voice", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                            }
                        }
                    }
                }

                // Progress Summary Card
                val masteredCount = words.count { it.isMastered }
                val progress = if (words.isEmpty()) 0f else masteredCount.toFloat() / words.size
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, DividerLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    tr("Mastery Progress"),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryGreen
                                )
                                Text(
                                    text = if (filteredWords.isEmpty()) "0 / 0" else "${safeIndex + 1} / ${filteredWords.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GrayText
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = SuccessGreen,
                                trackColor = BeigeBackground
                            )
                            if (fatihahCoverage > 0) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = tr("✨ This deck covers $fatihahCoverage% of Surah Al-Fatihah words"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OceanDeep
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(0.4f))

                if (activeWord == null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.2f))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "All caught up for today!",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryGreen
                            )
                            Text(
                                text = "No spaced-repetition cards are due right now. Browse All Words or take a 5-question Quiz.",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall,
                                color = GrayText
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = { viewModel.selectFilter("All") }) {
                                    Text("Browse All")
                                }
                                Button(
                                    onClick = { viewModel.startQuiz(words, activeLanguage) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                                ) {
                                    Text("Start Quiz", color = Color.White)
                                }
                            }
                        }
                    }
                } else {
                    // Interactive Flipping Flashcard
                    val rotation by animateFloatAsState(
                        targetValue = if (isFlipped) 180f else 0f,
                        animationSpec = tween(durationMillis = 360),
                        label = "cardFlip"
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(370.dp)
                            .graphicsLayer {
                                rotationY = rotation
                                cameraDistance = 12f * density
                            }
                            .clickable { isFlipped = !isFlipped },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, DividerLight),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        if (rotation <= 90f) {
                            VocabCardFront(
                                word = activeWord,
                                activeLanguage = activeLanguage,
                                activeAudioKey = speechController.activeKey,
                                hearMeaningLabel = strings.hearMeaning,
                                pronounceLabel = strings.pronounceArabic,
                                spellLettersLabel = strings.spellLetters,
                                stopLabel = strings.stopAction,
                                onSpeak = { speakArabicWord(activeWord) },
                                onSpellLetters = { spellArabicLetters(activeWord) },
                                onSpeakRootLetter = { letterIdx, ch ->
                                    speechController.spellArabicLetters(
                                        key = "vocab_root_${activeWord.id}_$letterIdx",
                                        arabicText = ch
                                    )
                                },
                                onSpeakMeaning = {
                                    speakMeaning("meaning_${activeWord.id}", activeWord.meaningFor(activeLanguage))
                                }
                            )
                        } else {
                            VocabCardBack(
                                word = activeWord,
                                activeLanguage = activeLanguage,
                                hearMeaningLabel = strings.hearMeaning,
                                onSpeakExampleArabic = {
                                    speechController.speakArabicWord(
                                        key = "vocab_ex_ar_${activeWord.id}",
                                        fullVowelArabic = activeWord.exampleArabic,
                                        speed = 0.90f
                                    )
                                },
                                onSpeakExampleTranslation = {
                                    speakMeaning(
                                        "ex_tr_${activeWord.id}",
                                        activeWord.exampleTranslationFor(activeLanguage)
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(0.4f))

                    // SRS Review & Navigation Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                currentIndex = if (safeIndex == 0) filteredWords.lastIndex else safeIndex - 1
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(CardWhite)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.NavigateBefore, contentDescription = "Previous", tint = PrimaryGreen)
                        }

                        OutlinedButton(
                            onClick = {
                                viewModel.recordStudyOutcome(activeWord.id, remembered = false)
                                currentIndex = (safeIndex + 1) % filteredWords.size
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, OrangeAccent.copy(alpha = 0.7f)),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = OrangeAccent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Review Again", color = GoldAccent, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                viewModel.recordStudyOutcome(activeWord.id, remembered = true)
                                if (filteredWords.isNotEmpty()) {
                                    currentIndex = (safeIndex + 1) % filteredWords.size
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activeWord.isMastered) SuccessGreen else PrimaryGreen
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Got It!", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }

                        IconButton(
                            onClick = {
                                currentIndex = (safeIndex + 1) % filteredWords.size
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(CardWhite)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = "Next", tint = PrimaryGreen)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (quizQuestions.isNotEmpty()) {
        VocabQuizDialog(
            questions = quizQuestions,
            isListeningMode = isListeningQuizMode,
            onSpeakArabic = { word -> speakArabicWord(word) },
            onAnswer = { wordId, isCorrect ->
                viewModel.recordStudyOutcome(wordId, remembered = isCorrect)
            },
            onRetry = { viewModel.startQuiz(filteredWords, activeLanguage) },
            onDismiss = {
                isListeningQuizMode = false
                viewModel.dismissQuiz()
            }
        )
    }
}

@Composable
private fun VocabCardFront(
    word: VocabularyWord,
    activeLanguage: AppLanguage,
    activeAudioKey: String?,
    hearMeaningLabel: String,
    pronounceLabel: String,
    spellLettersLabel: String,
    stopLabel: String,
    onSpeak: () -> Unit,
    onSpellLetters: () -> Unit,
    onSpeakRootLetter: (Int, String) -> Unit,
    onSpeakMeaning: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(10.dp), color = LightGreen) {
                Text(
                    text = word.category,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PrimaryGreen
                )
            }

            if (word.occurrences > 0) {
                Surface(shape = RoundedCornerShape(10.dp), color = OrangeLight) {
                    Text(
                        text = "${word.occurrences}x in Qur'an",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldAccent
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = word.arabic,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = ArabicFontFamily,
                    fontSize = if (word.arabic.length > 14) 36.sp else 50.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = PrimaryGreen,
                textAlign = TextAlign.Center
            )
            val rootParts = remember(word.rootLetters) {
                word.rootLetters.split("-").map { it.trim() }.filter { it.isNotBlank() }
            }
            if (rootParts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("Root:"),
                        style = MaterialTheme.typography.labelSmall,
                        color = GrayText
                    )
                    rootParts.forEachIndexed { idx, ch ->
                        val isRootPlaying = activeAudioKey == "vocab_root_${word.id}_$idx"
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isRootPlaying) PrimaryGreen else OrangeLight,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSpeakRootLetter(idx, ch) }
                        ) {
                            Text(
                                text = ch,
                                fontFamily = ArabicFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isRootPlaying) Color.White else PrimaryTextAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val isWordPlaying = activeAudioKey == "vocab_word_${word.id}"
            val isSpellPlaying = activeAudioKey == "vocab_spell_${word.id}"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onSpeak,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (isWordPlaying) PrimaryGreen else LightGreen,
                        contentColor = if (isWordPlaying) Color.White else PrimaryGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(if (isWordPlaying) stopLabel else pronounceLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onSpellLetters,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSpellPlaying) GoldLight else Color.Transparent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isSpellPlaying) PrimaryGreen else GoldAccent.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isSpellPlaying) stopLabel else spellLettersLabel,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSpellPlaying) PrimaryGreen else PrimaryGreenDeep
                    )
                }
            }
            if (activeLanguage != AppLanguage.ENGLISH) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = BeigeBackground,
                    modifier = Modifier.clickable(onClick = onSpeakMeaning)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = hearMeaningLabel,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${word.meaningFor(activeLanguage)} • $hearMeaningLabel",
                            fontSize = 11.5.sp,
                            color = DarkText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Text(
                    text = tr("Tap card to see meaning & hear translation"),
                    style = MaterialTheme.typography.labelMedium.copy(fontStyle = FontStyle.Italic),
                    color = GrayText
                )
            }
        }
    }
}

@Composable
private fun VocabCardBack(
    word: VocabularyWord,
    activeLanguage: AppLanguage,
    hearMeaningLabel: String,
    onSpeakExampleArabic: () -> Unit,
    onSpeakExampleTranslation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { rotationY = 180f }
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = word.transliteration,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = OrangeAccent
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = word.meaningFor(activeLanguage),
            fontSize = 22.sp,
            fontFamily = if (activeLanguage == AppLanguage.URDU) UrduFontFamily else MaterialTheme.typography.titleLarge.fontFamily,
            fontWeight = FontWeight.Bold,
            color = DarkText,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (activeLanguage != AppLanguage.ENGLISH) {
            Text(
                text = word.english,
                fontSize = 12.sp,
                color = GrayText,
                textAlign = TextAlign.Center
            )
        }

        if (word.rootLetters.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Root: ${word.rootLetters}",
                fontSize = 12.sp,
                color = GrayText
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = DividerLight)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tr("Example in Context:"),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = GrayText
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onSpeakExampleArabic, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Listen Arabic example",
                        tint = PrimaryGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                TextButton(
                    onClick = onSpeakExampleTranslation,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(hearMeaningLabel, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = PrimaryGreen)
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = word.exampleArabic,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = ArabicFontFamily,
                fontSize = 17.sp,
                lineHeight = 28.sp
            ),
            color = PrimaryGreen,
            textAlign = TextAlign.Right,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = word.exampleTranslationFor(activeLanguage),
            style = MaterialTheme.typography.bodySmall,
            color = DarkText,
            textAlign = TextAlign.Left,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun VocabQuizDialog(
    questions: List<VocabQuizQuestion>,
    isListeningMode: Boolean = false,
    onSpeakArabic: (VocabularyWord) -> Unit,
    onAnswer: (Int, Boolean) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    var index by remember(questions) { mutableIntStateOf(0) }
    var selectedOption by remember(questions) { mutableStateOf<String?>(null) }
    var score by remember(questions) { mutableIntStateOf(0) }
    var isCompleted by remember(questions) { mutableStateOf(false) }

    val active = questions.getOrNull(index)

    LaunchedEffect(index, isListeningMode, active?.word?.id) {
        if (isListeningMode && active != null && !isCompleted) {
            onSpeakArabic(active.word)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        isCompleted -> "Quiz Complete"
                        isListeningMode -> "Listen Quiz (${index + 1}/${questions.size})"
                        else -> "Word Quiz (${index + 1}/${questions.size})"
                    },
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = GrayText)
                }
            }
        },
        text = {
            if (isCompleted || active == null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "$score / ${questions.size} Correct",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (score >= 4) SuccessGreen else PrimaryGreen
                    )
                    Text(
                        text = "Your spaced-repetition review schedule has been updated for every word you practiced.",
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        color = GrayText
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BeigeBackground,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (!isListeningMode || selectedOption != null) {
                                Text(
                                    text = active.word.arabic,
                                    fontFamily = ArabicFontFamily,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = active.word.transliteration,
                                    fontSize = 13.sp,
                                    color = OrangeAccent,
                                    fontWeight = FontWeight.SemiBold
                                )
                            } else {
                                Text(
                                    text = tr("🎧 Tap Listen & pick the meaning"),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OceanDeep,
                                    textAlign = TextAlign.Center
                                )
                            }
                            TextButton(onClick = { onSpeakArabic(active.word) }) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Listen", color = PrimaryGreen, fontSize = 12.sp)
                            }
                        }
                    }

                    active.options.forEach { option ->
                        val isChosen = selectedOption == option
                        val isRight = option == active.correctOption
                        val bgColor = when {
                            selectedOption == null -> CardWhite
                            isRight -> LightGreen
                            isChosen -> ErrorRed.copy(alpha = 0.14f)
                            else -> CardWhite
                        }
                        val borderColor = when {
                            selectedOption == null -> DividerLight
                            isRight -> SuccessGreen
                            isChosen -> ErrorRed
                            else -> DividerLight
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            border = BorderStroke(1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = selectedOption == null) {
                                    selectedOption = option
                                    val correct = option == active.correctOption
                                    if (correct) score++
                                    onAnswer(active.word.id, correct)
                                }
                        ) {
                            Text(
                                text = option,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                fontSize = 14.sp,
                                fontWeight = if (isRight && selectedOption != null) FontWeight.Bold else FontWeight.Medium,
                                color = DarkText
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (isCompleted) {
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text(tr("New Quiz"), color = Color.White)
                }
            } else if (selectedOption != null) {
                Button(
                    onClick = {
                        if (index < questions.lastIndex) {
                            index++
                            selectedOption = null
                        } else {
                            isCompleted = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text(tr(if (index < questions.lastIndex) "Next Question" else "See Results"), color = Color.White)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Close"), color = GrayText)
            }
        }
    )
}
