package com.noorlearn.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.noorlearn.ui.components.PermissionDeniedSettingsDialog
import com.noorlearn.ui.components.PermissionRationaleDialog
import com.noorlearn.ui.components.findActivity
import com.noorlearn.ui.components.openAppSettings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import com.noorlearn.data.local.buildVocabLookupIndex
import com.noorlearn.data.local.matchVocabularyWordsInAyah
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.model.VocabularyWord
import com.noorlearn.ui.components.LanguageQuickChip
import com.noorlearn.ui.components.LanguageSelectionDialog
import com.noorlearn.ui.components.rememberRegionalSpeechController
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalStrings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.noorlearn.audio.SurahPlaybackController
import com.noorlearn.audio.computeSeekTargetMs
import com.noorlearn.audio.formatPlaybackTime
import androidx.navigation.NavController
import com.noorlearn.domain.model.Ayah
import com.noorlearn.data.speech.SpeechState
import com.noorlearn.data.speech.AlignedWord
import com.noorlearn.data.speech.WordStatus
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import com.noorlearn.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyahReaderScreen(
    navController: NavController,
    surahId: Int = 1,
    surahName: String = "",
    initialAyahNumber: Int = 1,
    juzNumber: Int? = null,
    viewModel: AyahReaderViewModel = hiltViewModel()
) {
    val ayahs by viewModel.ayahs.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val audioUrl by viewModel.audioUrl.collectAsState()
    val isAudioLoading by viewModel.isAudioLoading.collectAsState()
    val audioError by viewModel.audioError.collectAsState()
    val selectedReciter by viewModel.selectedReciter.collectAsState()
    val bookmarkedAyahIds by viewModel.bookmarkedAyahIds.collectAsState()
    val explainAyahId by viewModel.explainAyahId.collectAsState()
    val explanation by viewModel.explanation.collectAsState()
    val isExplaining by viewModel.isExplaining.collectAsState()
    val activeJuz by viewModel.activeJuz.collectAsState()
    val surahMap by viewModel.surahMap.collectAsState()
    val audioSurahName by viewModel.audioSurahName.collectAsState()

    val recitationState by viewModel.recitationState.collectAsState()
    val alignedWords by viewModel.alignedWords.collectAsState()
    val recitationScore by viewModel.recitationScore.collectAsState()
    val recitationFeedback by viewModel.recitationFeedback.collectAsState()
    val isFeedbackLoading by viewModel.isFeedbackLoading.collectAsState()
    val activeRecitationAyahId by viewModel.activeRecitationAyahId.collectAsState()
    val regionalTranslations by viewModel.regionalTranslations.collectAsState()
    val isTranslationLoading by viewModel.isTranslationLoading.collectAsState()

    val context = LocalContext.current
    val appLanguage = LocalAppLanguage.current
    val strings = LocalStrings.current

    // Keep the screen awake while reading the Qur'an (both Surah & Juz Mushaf modes)
    DisposableEffect(context) {
        val window = context.findActivity()?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
    val vocabLookupIndex = remember(context) {
        val catalog = runCatching {
            val raw = context.assets.open("arabic_vocabulary.json").bufferedReader().use { it.readText() }
            parseVocabularyCatalog(raw)
        }.getOrDefault(emptyList())
        buildVocabLookupIndex(catalog)
    }
    val speechController = rememberRegionalSpeechController()
    var showLanguageDialog by remember { mutableStateOf(false) }

    if (showLanguageDialog) {
        LanguageSelectionDialog(onDismiss = { showLanguageDialog = false })
    }

    val isJuzMode = juzNumber != null
    val listState = remember(surahId, initialAyahNumber, juzNumber) { androidx.compose.foundation.lazy.LazyListState(0, 0) }
    var scrolledToInitial by remember(surahId, initialAyahNumber, juzNumber) { mutableStateOf(false) }
    var mushafFontSizeSp by remember { mutableFloatStateOf(25f) }
    var showTajweedColors by remember { mutableStateOf(false) }
    val mushafPages = remember(ayahs, isJuzMode) {
        if (isJuzMode) buildJuzMushafPages(ayahs) else emptyList()
    }
    val navigateToJuz: (Int) -> Unit = { targetJuz ->
        if (juzNumber != null && targetJuz in 1..30 && targetJuz != juzNumber) {
            navController.navigate("juz_reader/$targetJuz") {
                popUpTo("juz_reader/$juzNumber") { inclusive = true }
            }
        }
    }

    var permissionTargetAyahId by remember { mutableStateOf<Int?>(null) }
    var showMicRationaleDialog by remember { mutableStateOf(false) }
    var showMicSettingsDialog by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            val ayahId = permissionTargetAyahId
            if (isGranted && ayahId != null) {
                viewModel.startRecitation(ayahId)
            } else if (!isGranted) {
                val activity = context.findActivity()
                val canAskAgain = activity != null &&
                    ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.RECORD_AUDIO)
                if (canAskAgain) {
                    Toast.makeText(
                        context,
                        "Microphone permission is required for live recitation feedback.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    showMicSettingsDialog = true
                }
            }
            permissionTargetAyahId = null
        }
    )

    if (showMicRationaleDialog) {
        PermissionRationaleDialog(
            title = "Microphone Access for Recitation",
            message = "NoorLearn uses your microphone only while reciting an Ayah to give pronunciation and accuracy feedback. Audio stays on your device and is not stored or shared.",
            confirmLabel = "Allow Microphone",
            onConfirm = {
                showMicRationaleDialog = false
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            },
            onDismiss = {
                showMicRationaleDialog = false
                permissionTargetAyahId = null
            }
        )
    }

    if (showMicSettingsDialog) {
        PermissionDeniedSettingsDialog(
            title = "Enable Microphone in Settings",
            message = "Microphone permission is currently disabled. Open app settings to allow microphone access for voice recitation feedback.",
            onOpenSettings = {
                showMicSettingsDialog = false
                openAppSettings(context)
            },
            onDismiss = { showMicSettingsDialog = false }
        )
    }

    LaunchedEffect(surahId, surahName, initialAyahNumber, juzNumber) {
        if (juzNumber != null) {
            viewModel.loadJuz(juzNumber)
        } else {
            viewModel.loadAyahs(surahId, surahName, initialAyahNumber)
        }
    }

    LaunchedEffect(ayahs, isLoading, initialAyahNumber, juzNumber) {
        if (!isJuzMode && !isLoading && !scrolledToInitial && ayahs.isNotEmpty() && initialAyahNumber > 1) {
            val ayahIdx = ayahs.indexOfFirst { it.ayahNumber == initialAyahNumber }
            if (ayahIdx >= 0) {
                val listIdx = if (surahId != 9) ayahIdx + 1 else ayahIdx
                listState.scrollToItem(listIdx)
            }
            scrolledToInitial = true
        }
    }

    LaunchedEffect(listState, ayahs, mushafPages, juzNumber) {
        if (ayahs.isNotEmpty()) {
            snapshotFlow { listState.firstVisibleItemIndex }
                .map { idx ->
                    if (isJuzMode) {
                        if (mushafPages.isEmpty()) null
                        else mushafPages[idx.coerceIn(0, mushafPages.lastIndex)].ayahs.firstOrNull()
                    } else {
                        val ayahIdx = if (surahId != 9) {
                            (idx - 1).coerceIn(0, ayahs.lastIndex)
                        } else {
                            idx.coerceIn(0, ayahs.lastIndex)
                        }
                        ayahs[ayahIdx]
                    }
                }
                .filterNotNull()
                .distinctUntilChanged()
                .collect { visibleAyah ->
                    val resolvedName = if (isJuzMode) {
                        surahMap[visibleAyah.surahId]?.nameRoman ?: "Surah ${visibleAyah.surahId}"
                    } else {
                        surahName
                    }
                    viewModel.updateLastReadAyah(visibleAyah.surahId, resolvedName, visibleAyah.ayahNumber)
                }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (juzNumber != null) {
                        Column {
                            Text(
                                text = "Juz $juzNumber \u2022 ${activeJuz?.nameEnglish ?: "Para $juzNumber"}",
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = activeJuz?.let { "${it.startSurahName} ${it.startAyahNumber} \u2192 ${it.endSurahName} ${it.endAyahNumber}" }
                                    ?: "${ayahs.size} Ayahs",
                                color = GrayText,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    } else {
                        Column {
                            Text(
                                surahName,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen,
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                "Surah $surahId",
                                color = GrayText,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryGreen)
                    }
                },
                actions = {
                    if (juzNumber != null) {
                        TextButton(
                            onClick = { mushafFontSizeSp = (mushafFontSizeSp - 2f).coerceAtLeast(20f) },
                            enabled = mushafFontSizeSp > 20f,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                            modifier = Modifier.widthIn(min = 34.dp)
                        ) {
                            Text(
                                text = "A-",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (mushafFontSizeSp > 20f) PrimaryGreen else GrayText.copy(alpha = 0.35f)
                            )
                        }
                        TextButton(
                            onClick = { mushafFontSizeSp = (mushafFontSizeSp + 2f).coerceAtMost(34f) },
                            enabled = mushafFontSizeSp < 34f,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                            modifier = Modifier.widthIn(min = 34.dp)
                        ) {
                            Text(
                                text = "A+",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (mushafFontSizeSp < 34f) PrimaryGreen else GrayText.copy(alpha = 0.35f)
                            )
                        }
                        IconButton(
                            onClick = { navigateToJuz(juzNumber - 1) },
                            enabled = juzNumber > 1
                        ) {
                            Icon(
                                Icons.Filled.ChevronLeft,
                                contentDescription = "Previous Juz",
                                tint = if (juzNumber > 1) PrimaryGreen else GrayText.copy(alpha = 0.35f)
                            )
                        }
                        IconButton(
                            onClick = { navigateToJuz(juzNumber + 1) },
                            enabled = juzNumber < 30
                        ) {
                            Icon(
                                Icons.Filled.ChevronRight,
                                contentDescription = "Next Juz",
                                tint = if (juzNumber < 30) PrimaryGreen else GrayText.copy(alpha = 0.35f)
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            LanguageQuickChip(
                                onClick = { showLanguageDialog = true },
                                containerColor = BeigeBackground,
                                contentColor = PrimaryGreen,
                                borderColor = PrimaryGreen.copy(alpha = 0.25f)
                            )
                            FilterChip(
                                selected = showTajweedColors,
                                onClick = { showTajweedColors = !showTajweedColors },
                                label = {
                                    Text(
                                        text = "Tajweed",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = LightGreen,
                                    selectedLabelColor = PrimaryGreen,
                                    containerColor = BeigeBackground,
                                    labelColor = GrayText
                                )
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CardWhite,
                    titleContentColor = PrimaryGreen
                )
            )
        },
        containerColor = BeigeBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BeigeBackground)
                .gridBackground(dotColor = PrimaryGreen.copy(alpha = 0.04f))
                .padding(padding)
        ) {
            when {
                isLoading || (isJuzMode && error == null && mushafPages.isEmpty()) -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryGreen)
                    }
                }
                error != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = error ?: "",
                                color = GrayText,
                                style = MaterialTheme.typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(32.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    if (juzNumber != null) viewModel.loadJuz(juzNumber)
                                    else viewModel.loadAyahs(surahId, surahName)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
                juzNumber != null -> {
                    JuzMushafView(
                        juzNumber = juzNumber,
                        juzPages = mushafPages,
                        surahMap = surahMap,
                        bookmarkedAyahIds = bookmarkedAyahIds,
                        fontSizeSp = mushafFontSizeSp,
                        listState = listState,
                        regionalTranslations = regionalTranslations,
                        vocabLookupIndex = vocabLookupIndex,
                        activeAudioKey = speechController.activeKey,
                        onRequestSurahTranslation = { targetSurah ->
                            viewModel.loadRegionalTranslationsForSurah(targetSurah, appLanguage)
                        },
                        onPlayAyahAudio = { ayah ->
                            speechController.speakArabicWord(
                                key = "ayah_qari_${ayah.id}",
                                fullVowelArabic = ayah.arabicText,
                                qariAudioUrl = ayah.audioUrl,
                                speed = 0.95f
                            )
                        },
                        onSpeakVocabWord = { ayah, word ->
                            speechController.speakArabicWord(
                                key = "juz_word_${ayah.id}_${word.id}",
                                fullVowelArabic = word.ttsText,
                                qariAudioUrl = word.audioUrl,
                                speed = 0.90f
                            )
                        },
                        onSpeakTranslation = { ayahId, trText ->
                            speechController.speakTranslation("juz_tr_$ayahId", trText, appLanguage)
                        },
                        onPlaySurahAudio = { targetSurahId -> viewModel.playSurahAudioInJuz(targetSurahId) },
                        onToggleBookmark = { ayahId -> viewModel.toggleBookmark(ayahId) },
                        onNavigateToJuz = navigateToJuz
                    )
                }
                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (isTranslationLoading && appLanguage != AppLanguage.ENGLISH) {
                            LinearProgressIndicator(
                                color = PrimaryGreen,
                                trackColor = LightGreen,
                                modifier = Modifier.fillMaxWidth().height(3.dp)
                            )
                        }
                        speechController.speechNotice?.let { notice ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = OrangeLight,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(notice, fontSize = 11.5.sp, color = DarkText, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { speechController.openInstallVoiceData() }) {
                                        Text("Install Voice", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                                    }
                                }
                            }
                        }
                        AnimatedVisibility(visible = showTajweedColors) {
                            TajweedLegendBar(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                onPracticeQaidaChapter = { chapter ->
                                    navController.navigate("qaida?chapter=$chapter")
                                }
                            )
                        }
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Bismillah header for single-Surah mode (except Surah At-Tawbah #9)
                            if (surahId != 9) {
                                item {
                                    BismillahArchCard()
                                }
                            }

                            itemsIndexed(ayahs, key = { _, a -> a.id }) { _, ayah ->
                                val isActive = activeRecitationAyahId == ayah.id
                                val localizedText = regionalTranslations[ayah.surahId * 1000 + ayah.ayahNumber]
                                val spokenTranslation = localizedText?.takeIf { it.isNotBlank() } ?: ayah.translationEn

                                AyahCard(
                                    ayah = ayah,
                                    regionalTranslation = localizedText,
                                    appLanguage = appLanguage,
                                    hearMeaningLabel = strings.hearMeaning,
                                    explainLabel = strings.explainAction,
                                    reciteLabel = strings.reciteAction,
                                    listenLabel = strings.listenAction,
                                    stopLabel = strings.stopAction,
                                    matchedWords = remember(ayah.arabicText, vocabLookupIndex) {
                                        matchVocabularyWordsInAyah(ayah.arabicText, vocabLookupIndex)
                                    },
                                    isPlayingAyahAudio = speechController.activeKey == "ayah_qari_${ayah.id}",
                                    onPlayAyahAudio = {
                                        speechController.speakArabicWord(
                                            key = "ayah_qari_${ayah.id}",
                                            fullVowelArabic = ayah.arabicText,
                                            qariAudioUrl = ayah.audioUrl,
                                            speed = 0.95f
                                        )
                                    },
                                    onSpeakVocabWord = { word ->
                                        speechController.speakArabicWord(
                                            key = "ayah_word_${ayah.id}_${word.id}",
                                            fullVowelArabic = word.ttsText,
                                            qariAudioUrl = word.audioUrl,
                                            speed = 0.90f
                                        )
                                    },
                                    isSpeakingTranslation = speechController.activeKey == "ayah_tr_${ayah.id}",
                                    isSpeakingExplanation = speechController.activeKey == "ayah_exp_${ayah.id}",
                                    onSpeakTranslation = {
                                        speechController.speakTranslation("ayah_tr_${ayah.id}", spokenTranslation, appLanguage)
                                    },
                                    onSpeakExplanation = { expText ->
                                        speechController.speakTranslation("ayah_exp_${ayah.id}", expText, appLanguage)
                                    },
                                    isBookmarked = ayah.id in bookmarkedAyahIds,
                                    highlightTajweed = showTajweedColors,
                                    onBookmarkToggle = { viewModel.toggleBookmark(ayah.id) },
                                    onExplainClick = { viewModel.explainAyah(ayah) },
                                    isExplainLoading = isExplaining && explainAyahId == ayah.id,
                                    explanationText = if (explainAyahId == ayah.id) explanation else null,
                                    onDismissExplanation = { viewModel.dismissExplanation() },

                                    recitationState = if (isActive) recitationState else SpeechState.Idle,
                                    isActiveRecitation = isActive,
                                    alignedWords = if (isActive) alignedWords else null,
                                    recitationScore = if (isActive) recitationScore else null,
                                    recitationFeedback = if (isActive) recitationFeedback else null,
                                    isFeedbackLoading = isActive && isFeedbackLoading,
                                    onReciteClick = {
                                        val hasPermission = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasPermission) {
                                            viewModel.startRecitation(ayah.id)
                                        } else {
                                            permissionTargetAyahId = ayah.id
                                            showMicRationaleDialog = true
                                        }
                                    },
                                    onStopRecitation = { viewModel.stopRecitation() },
                                    onDismissRecitation = { viewModel.resetRecitation() }
                                )
                            }
                        }
                    }
                }
            }

            // Floating Sticky Mini-Player & Bottom Sheet Detail Player
            val visibleAyah by remember(ayahs, mushafPages, listState, isJuzMode) {
                derivedStateOf {
                    if (ayahs.isEmpty()) null
                    else if (isJuzMode) {
                        mushafPages.getOrNull(listState.firstVisibleItemIndex.coerceIn(0, (mushafPages.size - 1).coerceAtLeast(0)))
                            ?.ayahs?.firstOrNull()
                    } else {
                        val idx = if (surahId != 9) {
                            (listState.firstVisibleItemIndex - 1).coerceIn(0, ayahs.lastIndex)
                        } else {
                            listState.firstVisibleItemIndex.coerceIn(0, ayahs.lastIndex)
                        }
                        ayahs[idx]
                    }
                }
            }
            SurahAudioPlayer(
                audioUrl = audioUrl,
                isAudioLoading = isAudioLoading,
                audioError = audioError,
                onRetryAudio = { viewModel.retryAudio() },
                selectedReciter = selectedReciter,
                onReciterSelected = { viewModel.selectReciter(it) },
                surahName = audioSurahName.ifBlank { surahName },
                targetRoute = if (juzNumber != null) {
                    "juz_reader/$juzNumber"
                } else {
                    "ayah_reader/$surahId/${audioSurahName.ifBlank { surahName }}?ayah=${visibleAyah?.ayahNumber ?: initialAyahNumber}"
                },
                isFavorite = visibleAyah?.id in bookmarkedAyahIds,
                onToggleFavorite = { visibleAyah?.let { viewModel.toggleBookmark(it.id) } },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun BismillahArchCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, PointedArchShape, ambientColor = PrimaryGreen.copy(alpha = 0.1f)),
        shape = PointedArchShape,
        colors = CardDefaults.cardColors(containerColor = PrimaryGreen),
        border = BorderStroke(1.5.dp, OrangeAccent.copy(alpha = 0.4f))
    ) {
        Text(
            text = "\u0628\u0650\u0633\u0652\u0645\u0650 \u0627\u0644\u0644\u0651\u064E\u0647\u0650 \u0627\u0644\u0631\u0651\u064E\u062D\u0652\u0645\u064E\u0670\u0646\u0650 \u0627\u0644\u0631\u0651\u064E\u062D\u0650\u064A\u0645\u0650",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 32.dp, bottom = 24.dp, start = 20.dp, end = 20.dp),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = ArabicFontFamily,
                fontWeight = FontWeight.Medium,
                lineHeight = 40.sp
            ),
            color = Color.White,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahAudioPlayer(
    audioUrl: String?,
    isAudioLoading: Boolean,
    audioError: String?,
    onRetryAudio: () -> Unit,
    selectedReciter: Reciter,
    onReciterSelected: (Reciter) -> Unit,
    surahName: String,
    targetRoute: String = "surah_list",
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val playbackState by SurahPlaybackController.state.collectAsState()
    var isExpanded by remember { mutableStateOf(false) }
    var showReciterPicker by remember { mutableStateOf(false) }
    var reciterSwitchOldUrl by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        SurahPlaybackController.connect(context)
    }

    val isCurrentTrackLoaded = !audioUrl.isNullOrBlank() && playbackState.activeUrl == audioUrl
    val isPlaying = isCurrentTrackLoaded && playbackState.isPlaying
    val isBuffering = isCurrentTrackLoaded && playbackState.isBuffering
    val progress = if (isCurrentTrackLoaded) playbackState.progress else 0f
    val positionMs = if (isCurrentTrackLoaded) playbackState.positionMs else 0L
    val durationMs = if (isCurrentTrackLoaded) playbackState.durationMs else 0L
    val playbackSpeed = playbackState.playbackSpeed

    // If the user switched reciters while listening, auto-play only once the NEW reciter URL arrives
    LaunchedEffect(audioUrl, reciterSwitchOldUrl) {
        val oldUrl = reciterSwitchOldUrl
        if (oldUrl != null && !audioUrl.isNullOrBlank() && audioUrl != oldUrl) {
            reciterSwitchOldUrl = null
            SurahPlaybackController.playOrToggle(
                context = context,
                audioUrl = audioUrl,
                surahName = surahName,
                reciterName = selectedReciter.name,
                targetRoute = targetRoute
            )
        }
    }

    LaunchedEffect(playbackState.errorMessage) {
        val err = playbackState.errorMessage
        if (!err.isNullOrBlank() && isCurrentTrackLoaded) {
            Toast.makeText(context, "Audio error: $err", Toast.LENGTH_SHORT).show()
            SurahPlaybackController.clearError()
        }
    }

    val handlePlayPause: () -> Unit = {
        if (!audioUrl.isNullOrBlank()) {
            SurahPlaybackController.playOrToggle(
                context = context,
                audioUrl = audioUrl,
                surahName = surahName,
                reciterName = selectedReciter.name,
                targetRoute = targetRoute
            )
        }
    }

    if (audioUrl == null) {
        if (!isAudioLoading && audioError != null) {
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, DividerLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = audioError,
                            style = MaterialTheme.typography.bodySmall,
                            color = GrayText,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onRetryAudio) {
                            Text("Retry", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        return
    }

    // Mini Player View
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = Color.Black.copy(alpha = 0.08f))
                .clickable { isExpanded = true },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = BorderStroke(1.dp, DividerLight)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(LightGreen, RoundedCornerShape(8.dp))
                                .border(1.dp, OrangeAccent.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .mosqueSilhouette(color = PrimaryGreen.copy(alpha = 0.15f))
                        ) {
                            Text("🕌", modifier = Modifier.align(Alignment.Center), fontSize = 16.sp)
                        }

                        Column {
                            Text(
                                text = surahName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = DarkText
                            )
                            Text(
                                text = selectedReciter.name,
                                style = MaterialTheme.typography.bodySmall.copy(color = GrayText)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isAudioLoading || isBuffering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = PrimaryGreen,
                                strokeWidth = 2.dp
                            )
                        } else {
                            IconButton(onClick = handlePlayPause) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .align(Alignment.BottomCenter),
                    color = OrangeAccent,
                    trackColor = Color.Transparent
                )
            }
        }
    }

    // Full Expanded Bottom Sheet Player
    if (isExpanded) {
        ModalBottomSheet(
            onDismissRequest = { isExpanded = false },
            containerColor = CardWhite,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .arabesqueBorder(borderColor = OrangeAccent.copy(alpha = 0.1f))
                    .padding(24.dp)
                    .padding(bottom = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Now Playing",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = GrayText)
                    )
                    IconButton(onClick = { isExpanded = false }) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Minimize", tint = GrayText, modifier = Modifier.size(28.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .shadow(4.dp, PointedArchShape, ambientColor = PrimaryGreen.copy(alpha = 0.1f))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(PrimaryGreenDeep, PrimaryGreen)
                            ),
                            shape = PointedArchShape
                        )
                        .border(1.5.dp, OrangeAccent.copy(alpha = 0.3f), PointedArchShape)
                        .mosqueSilhouette(color = Color.White.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "🕌",
                        fontSize = 42.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = surahName,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        fontFamily = LibreCaslonTextFontFamily
                    )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .clickable { showReciterPicker = !showReciterPicker }
                        .padding(vertical = 4.dp)
                ) {
                    Text(
                        text = selectedReciter.name,
                        style = MaterialTheme.typography.titleMedium.copy(color = PrimaryGreen, fontWeight = FontWeight.Bold)
                    )
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Change Reciter",
                        tint = PrimaryGreen,
                        modifier = Modifier.size(20.dp)
                    )
                }

                AnimatedVisibility(
                    visible = showReciterPicker,
                    enter = expandVertically(),
                    exit = shrinkVertically()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .border(1.dp, DividerLight, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite)
                    ) {
                        Column {
                            RECITERS.forEach { reciter ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            reciterSwitchOldUrl = if (isPlaying && reciter.id != selectedReciter.id) audioUrl else null
                                            onReciterSelected(reciter)
                                            showReciterPicker = false
                                        }
                                        .padding(horizontal = 20.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = reciter.id == selectedReciter.id,
                                        onClick = {
                                            reciterSwitchOldUrl = if (isPlaying && reciter.id != selectedReciter.id) audioUrl else null
                                            onReciterSelected(reciter)
                                            showReciterPicker = false
                                        },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = OrangeAccent,
                                            unselectedColor = GrayText.copy(alpha = 0.5f)
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        reciter.name,
                                        color = DarkText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (reciter.id == selectedReciter.id) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = progress,
                        enabled = isCurrentTrackLoaded && durationMs > 0L,
                        onValueChange = { newProgress ->
                            if (durationMs > 0L) {
                                SurahPlaybackController.seekTo((newProgress * durationMs).toLong())
                            }
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = OrangeAccent,
                            activeTrackColor = OrangeAccent,
                            inactiveTrackColor = DividerLight
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            formatPlaybackTime(positionMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = GrayText
                        )
                        Text(
                            formatPlaybackTime(durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = GrayText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            val nextSpeed = when (playbackSpeed) {
                                1.0f -> 1.25f
                                1.25f -> 1.5f
                                else -> 1.0f
                            }
                            SurahPlaybackController.setPlaybackSpeed(nextSpeed)
                        }
                    ) {
                        Text("${playbackSpeed}x", color = PrimaryGreen, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }

                    IconButton(
                        enabled = isCurrentTrackLoaded,
                        onClick = { SurahPlaybackController.seekBy(-10_000L) }
                    ) {
                        Icon(
                            Icons.Filled.Replay10,
                            contentDescription = "Rewind 10s",
                            tint = PrimaryGreen,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    IconButton(
                        onClick = handlePlayPause,
                        modifier = Modifier
                            .size(72.dp)
                            .background(OrangeAccent, shape = CircleShape)
                            .shadow(6.dp, CircleShape, ambientColor = OrangeAccent.copy(alpha = 0.2f))
                    ) {
                        if (isBuffering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    IconButton(
                        enabled = isCurrentTrackLoaded,
                        onClick = { SurahPlaybackController.seekBy(10_000L) }
                    ) {
                        Icon(
                            Icons.Filled.Forward10,
                            contentDescription = "Forward 10s",
                            tint = PrimaryGreen,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remove Favorite" else "Add Favorite",
                            tint = if (isFavorite) OrangeAccent else PrimaryGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AyahCard(
    ayah: Ayah,
    regionalTranslation: String? = null,
    appLanguage: AppLanguage = AppLanguage.ENGLISH,
    hearMeaningLabel: String = "Hear Meaning",
    explainLabel: String = "Explain",
    reciteLabel: String = "Recite",
    listenLabel: String = "Listen",
    stopLabel: String = "Stop",
    matchedWords: List<VocabularyWord> = emptyList(),
    isPlayingAyahAudio: Boolean = false,
    onPlayAyahAudio: () -> Unit = {},
    onSpeakVocabWord: (VocabularyWord) -> Unit = {},
    isSpeakingTranslation: Boolean = false,
    isSpeakingExplanation: Boolean = false,
    onSpeakTranslation: () -> Unit = {},
    onSpeakExplanation: (String) -> Unit = {},
    isBookmarked: Boolean = false,
    highlightTajweed: Boolean = false,
    onBookmarkToggle: () -> Unit = {},
    onExplainClick: () -> Unit = {},
    isExplainLoading: Boolean = false,
    explanationText: String? = null,
    onDismissExplanation: () -> Unit = {},
    
    // Recitation parameters
    recitationState: SpeechState = SpeechState.Idle,
    isActiveRecitation: Boolean = false,
    alignedWords: List<AlignedWord>? = null,
    recitationScore: Float? = null,
    recitationFeedback: String? = null,
    isFeedbackLoading: Boolean = false,
    onReciteClick: () -> Unit = {},
    onStopRecitation: () -> Unit = {},
    onDismissRecitation: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Ayah number badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = LightGreen.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "Ayah ${ayah.ayahNumber}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = PrimaryGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                IconButton(
                    onClick = onBookmarkToggle,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark",
                        tint = if (isBookmarked) ErrorRed else GrayText.copy(alpha = 0.5f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Arabic text (with optional Tajweed color highlighting)
            val displayedArabic = remember(ayah.arabicText, highlightTajweed) {
                buildTajweedAnnotatedString(ayah.arabicText, highlightTajweed, DarkText)
            }
            Text(
                text = displayedArabic,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = ArabicFontFamily,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 48.sp
                ),
                color = DarkText,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )

            if (ayah.transliteration.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = DividerLight.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = ayah.transliteration,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = FontStyle.Italic,
                        lineHeight = 24.sp
                    ),
                    color = DarkText.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            if (ayah.transliteration.isBlank()) {
                HorizontalDivider(color = DividerLight.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Translation (selected regional language primary, English subtle reference when regional active)
            val trFontFamily = if (appLanguage == AppLanguage.URDU) UrduFontFamily else MaterialTheme.typography.bodyMedium.fontFamily
            if (!regionalTranslation.isNullOrBlank() && appLanguage != AppLanguage.ENGLISH) {
                Text(
                    text = regionalTranslation,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = trFontFamily,
                        lineHeight = if (appLanguage == AppLanguage.URDU) 30.sp else 24.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    textAlign = if (appLanguage == AppLanguage.URDU) TextAlign.Right else TextAlign.Start,
                    modifier = Modifier.fillMaxWidth(),
                    color = DarkText
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = ayah.translationEn,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = GrayText.copy(alpha = 0.78f)
                )
            } else {
                Text(
                    text = ayah.translationEn,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = GrayText
                )
            }

            // Word-to-Verse Known Vocabulary Chips (Kalaam / Quranic bridge)
            if (matchedWords.isNotEmpty()) {
                var selectedWord by remember(ayah.id) { mutableStateOf<VocabularyWord?>(null) }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    matchedWords.take(6).forEach { word ->
                        val active = selectedWord?.id == word.id
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) OceanCalm else OceanSoft,
                            border = BorderStroke(1.dp, OceanCalm.copy(alpha = 0.3f)),
                            modifier = Modifier.clickable {
                                selectedWord = if (active) null else word
                                onSpeakVocabWord(word)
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
                        border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${w.arabic} (${w.transliteration}) — ${w.meaningFor(appLanguage)}" +
                                if (w.rootLetters.isNotBlank()) "  •  Root: ${w.rootLetters}" else "",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            fontSize = 11.5.sp,
                            color = AmberDeep
                        )
                    }
                }
            }

            // Tafsir
            if (ayah.tafsirShort.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LightGreenSoft
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Context / Tafsir",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryGreen
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ayah.tafsirShort,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                            color = PrimaryGreenDark
                        )
                    }
                }
            }

            // Recitation Practice Panel
            if (isActiveRecitation) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BeigeBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Word Follow-Along Practice",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryGreenDark
                                )
                                Text(
                                    "Checks Arabic word match (vowels & Tajweed require a teacher)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GrayText
                                )
                            }
                            IconButton(onClick = onStopRecitation, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Close", tint = GrayText)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        when {
                            recitationState is SpeechState.Listening || recitationState is SpeechState.PartialResult -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        Icons.Filled.Mic,
                                        contentDescription = "Listening",
                                        tint = ErrorRed,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (recitationState is SpeechState.PartialResult) {
                                            "Hearing: ${(recitationState as SpeechState.PartialResult).text}"
                                        } else {
                                            "Listening... Speak now"
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = if (recitationState is SpeechState.PartialResult) PrimaryGreenDark else ErrorRed
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = onStopRecitation,
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Stop & Evaluate")
                                }
                            }
                            
                            recitationState is SpeechState.Processing || isFeedbackLoading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = PrimaryGreen,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Evaluating recitation...", style = MaterialTheme.typography.bodyMedium, color = GrayText)
                                }
                            }
                            
                            recitationScore != null -> {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    val badgeColor = if (recitationScore >= 85f) PrimaryGreen else OrangeAccent
                                    val badgeBg = if (recitationScore >= 85f) LightGreenSoft else OrangeLight
                                    
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = badgeBg,
                                        modifier = Modifier.align(Alignment.Start)
                                    ) {
                                        Text(
                                            "Word Match: %.0f%%".format(recitationScore),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = badgeColor,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(12.dp))
                                    
                                    if (alignedWords != null) {
                                        Text(
                                            text = "Aligned Word Results (Incorrect/Skipped highlighted):",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = GrayText
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        
                                        val highlightedText = buildAnnotatedString {
                                            alignedWords.forEachIndexed { index, aligned ->
                                                val color = when (aligned.status) {
                                                    WordStatus.CORRECT -> PrimaryGreen
                                                    WordStatus.INCORRECT -> ErrorRed
                                                    WordStatus.SKIPPED -> GrayText.copy(alpha = 0.5f)
                                                }
                                                withStyle(style = SpanStyle(color = color, fontWeight = FontWeight.Bold, fontSize = 20.sp, fontFamily = ArabicFontFamily)) {
                                                    append(aligned.word)
                                                }
                                                if (index < alignedWords.lastIndex) {
                                                    append(" ")
                                                }
                                            }
                                        }
                                        
                                        Text(
                                            text = highlightedText,
                                            style = MaterialTheme.typography.bodyLarge,
                                            textAlign = TextAlign.Right,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(CardWhite, RoundedCornerShape(8.dp))
                                                .padding(12.dp)
                                        )
                                    }
                                    
                                    if (!recitationFeedback.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            "AI Pronunciation Tip:",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = GrayText
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color.White,
                                            border = ButtonDefaults.outlinedButtonBorder(enabled = true),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                recitationFeedback,
                                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                                color = DarkText,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                    
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = onReciteClick,
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Recite Again")
                                        }
                                        OutlinedButton(
                                            onClick = onDismissRecitation,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Close")
                                        }
                                    }
                                }
                            }
                            
                            recitationState is SpeechState.Error -> {
                                Text(
                                    (recitationState as SpeechState.Error).message,
                                    color = ErrorRed,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = onReciteClick,
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Retry")
                                    }
                                    OutlinedButton(
                                        onClick = onDismissRecitation,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Cancel")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action row (Per-Ayah Qari Play + Hear Meaning + Explain This + Recite Ayah)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onPlayAyahAudio() },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isPlayingAyahAudio) TwilightIndigo else TwilightSoft
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isPlayingAyahAudio) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlayingAyahAudio) stopLabel else listenLabel,
                            tint = if (isPlayingAyahAudio) Color.White else TwilightIndigo,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPlayingAyahAudio) stopLabel else listenLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isPlayingAyahAudio) Color.White else TwilightIndigo
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSpeakTranslation() },
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSpeakingTranslation) PrimaryGreen else LightGreen
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = hearMeaningLabel,
                            tint = if (isSpeakingTranslation) Color.White else PrimaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = hearMeaningLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isSpeakingTranslation) Color.White else PrimaryGreen
                        )
                    }
                }

                // Explain This button
                if (explanationText == null && !isExplainLoading && !isActiveRecitation) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onExplainClick() },
                        shape = RoundedCornerShape(20.dp),
                        color = OrangeLight
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = OrangeAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                explainLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = OrangeAccent
                            )
                        }
                    }
                }

                // Recite Button
                if (!isActiveRecitation) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onReciteClick() },
                        shape = RoundedCornerShape(20.dp),
                        color = LightGreenSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Mic,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                reciteLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = PrimaryGreen
                            )
                        }
                    }
                }
            }

            if (isExplainLoading) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Thinking...", style = MaterialTheme.typography.bodySmall, color = GrayText)
                }
            }

            if (explanationText != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LightGreenSoft
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "AI Explanation",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PrimaryGreen
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onSpeakExplanation(explanationText) },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = hearMeaningLabel,
                                        tint = if (isSpeakingExplanation) OrangeAccent else PrimaryGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onDismissExplanation,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "Close",
                                        tint = GrayText,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = explanationText,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                            color = PrimaryGreenDark
                        )
                    }
                }
            }
        }
    }
}
