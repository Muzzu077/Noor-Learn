package com.noorlearn.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.noorlearn.domain.model.QaidaChapter
import com.noorlearn.domain.model.QaidaItem
import com.noorlearn.ui.components.LanguageQuickChip
import com.noorlearn.ui.components.LanguageSelectionDialog
import com.noorlearn.ui.components.RegionalSpeechController
import com.noorlearn.ui.components.rememberRegionalSpeechController
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.theme.BeigeBackground
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.DividerLight
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.LibreCaslonTextFontFamily
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.OrangeAccent
import com.noorlearn.ui.theme.OrangeLight
import com.noorlearn.ui.theme.PrimaryGreen
import com.noorlearn.ui.theme.SuccessGreen
import com.noorlearn.ui.theme.WarningAmber
import com.noorlearn.ui.theme.gridBackground

private enum class QaidaTrackFilter(val label: String) {
    ALL("All 17 Lessons"),
    FOUNDATION("Alphabet & Harakat (1-6)"),
    JOINING("Syllables & Shaddah (7-13)"),
    TAJWEED("Tajweed & Waqf (14-17)")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QaidaScreen(
    navController: NavController,
    initialChapterNumber: Int? = null,
    viewModel: QaidaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val audioController = rememberQaidaAudioController()
    val strings = LocalStrings.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf(QaidaTrackFilter.ALL) }
    var appliedInitialChapter by remember(initialChapterNumber) { mutableStateOf(false) }

    LaunchedEffect(initialChapterNumber, uiState.chapters) {
        if (!appliedInitialChapter && initialChapterNumber != null && uiState.chapters.isNotEmpty()) {
            viewModel.openChapter(initialChapterNumber)
            appliedInitialChapter = true
        }
    }

    val selectedChapter = uiState.selectedChapter

    LaunchedEffect(uiState.playbackSpeed) {
        audioController.updateSpeed(uiState.playbackSpeed)
    }

    if (selectedChapter != null) {
        BackHandler {
            audioController.stopPlayback()
            viewModel.closeChapter()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (selectedChapter == null) {
                        Column {
                            Text(
                                text = strings.qaidaTitle,
                                fontFamily = LibreCaslonTextFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = DarkText
                            )
                            Text(
                                text = strings.qaidaSubtitle,
                                fontSize = 12.sp,
                                color = GrayText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Column {
                            Text(
                                text = "Lesson ${selectedChapter.chapterNumber} of ${uiState.chapters.size}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryGreen
                            )
                            Text(
                                text = selectedChapter.title,
                                fontFamily = LibreCaslonTextFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = DarkText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (selectedChapter != null) {
                                audioController.stopPlayback()
                                viewModel.closeChapter()
                            } else {
                                navController.popBackStack()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PrimaryGreen
                        )
                    }
                },
                actions = {
                    LanguageQuickChip(
                        onClick = { showLanguageDialog = true },
                        containerColor = LightGreen,
                        contentColor = PrimaryGreen,
                        borderColor = PrimaryGreen.copy(alpha = 0.25f),
                        modifier = Modifier.padding(end = if (selectedChapter != null) 6.dp else 12.dp)
                    )
                    if (selectedChapter != null) {
                        Surface(
                            onClick = { viewModel.cyclePlaybackSpeed() },
                            shape = RoundedCornerShape(999.dp),
                            color = LightGreen,
                            border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.25f)),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = "Playback speed",
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${uiState.playbackSpeed}x",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BeigeBackground)
            )
        },
        containerColor = BeigeBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BeigeBackground)
                .gridBackground(dotColor = PrimaryGreen.copy(alpha = 0.04f))
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryGreen)
                    }
                }
                uiState.errorMessage != null -> {
                    QaidaErrorState(
                        message = uiState.errorMessage ?: "Unable to load Noorani Qaida.",
                        onRetry = viewModel::retryLoad
                    )
                }
                else -> {
                    AnimatedContent(
                        targetState = selectedChapter,
                        label = "qaidaModeTransition"
                    ) { activeChapter ->
                        if (activeChapter == null) {
                            QaidaOverviewContent(
                                uiState = uiState,
                                selectedFilter = selectedFilter,
                                onSelectFilter = { selectedFilter = it },
                                onOpenChapter = { chapterNum ->
                                    audioController.clearNotice()
                                    viewModel.openChapter(chapterNum)
                                },
                                onToggleComplete = viewModel::toggleChapterCompleted
                            )
                        } else {
                            QaidaChapterReaderContent(
                                chapter = activeChapter,
                                totalChapters = uiState.chapters.size,
                                isCompleted = uiState.completedChapters.contains(activeChapter.chapterNumber),
                                playbackSpeed = uiState.playbackSpeed,
                                audioController = audioController,
                                onToggleComplete = { viewModel.toggleChapterCompleted(activeChapter.chapterNumber) },
                                onStartQuiz = {
                                    audioController.stopPlayback()
                                    viewModel.startQuiz(activeChapter)
                                },
                                onNavigateChapter = { offset ->
                                    audioController.stopPlayback()
                                    viewModel.openAdjacentChapter(offset)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    val quizChapter = selectedChapter
    if (quizChapter != null && uiState.quizQuestions.isNotEmpty()) {
        QaidaQuizModal(
            chapter = quizChapter,
            questions = uiState.quizQuestions,
            playingItemId = audioController.playingItemId,
            onPlayAudio = { item, speed -> audioController.playItem(item, speed) },
            onRetryQuiz = { viewModel.startQuiz(quizChapter) },
            onQuizFinished = { score, total ->
                viewModel.recordQuizCompletion(quizChapter.chapterNumber, score, total)
            },
            onDismiss = {
                audioController.stopPlayback()
                viewModel.dismissQuiz()
            }
        )
    }

    if (showLanguageDialog) {
        LanguageSelectionDialog(onDismiss = { showLanguageDialog = false })
    }
}

@Composable
private fun QaidaOverviewContent(
    uiState: QaidaUiState,
    selectedFilter: QaidaTrackFilter,
    onSelectFilter: (QaidaTrackFilter) -> Unit,
    onOpenChapter: (Int) -> Unit,
    onToggleComplete: (Int) -> Unit
) {
    val totalItems = remember(uiState.chapters) { uiState.chapters.sumOf { it.items.size } }
    val continueChapter = remember(uiState.chapters, uiState.lastChapterNumber) {
        uiState.chapters.firstOrNull { it.chapterNumber == uiState.lastChapterNumber }
            ?: uiState.chapters.firstOrNull()
    }
    val filteredChapters = remember(uiState.chapters, selectedFilter) {
        when (selectedFilter) {
            QaidaTrackFilter.ALL -> uiState.chapters
            QaidaTrackFilter.FOUNDATION -> uiState.chapters.filter { it.chapterNumber in 1..6 }
            QaidaTrackFilter.JOINING -> uiState.chapters.filter { it.chapterNumber in 7..13 }
            QaidaTrackFilter.TAJWEED -> uiState.chapters.filter { it.chapterNumber >= 14 }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            QaidaOverviewHeroCard(
                totalChapters = uiState.chapters.size,
                completedCount = uiState.completedChapters.size,
                totalItems = totalItems,
                continueChapter = continueChapter,
                onContinueClick = onOpenChapter
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QaidaTrackFilter.entries.forEach { filter ->
                    val selected = filter == selectedFilter
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFilter(filter) },
                        label = {
                            Text(
                                text = filter.label,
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
        }

        items(filteredChapters, key = { it.chapterNumber }) { chapter ->
            QaidaChapterCard(
                chapter = chapter,
                isCompleted = uiState.completedChapters.contains(chapter.chapterNumber),
                isCurrentBookmark = chapter.chapterNumber == uiState.lastChapterNumber,
                onOpen = { onOpenChapter(chapter.chapterNumber) },
                onToggleComplete = { onToggleComplete(chapter.chapterNumber) }
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardWhite.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, DividerLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 16.dp)
            ) {
                Text(
                    text = "Audio attribution: Offline Arabic alphabet & Murakkabat recordings use MIT open educational audio. Qur'anic word & Tajweed phrase clips use Quran.com WBW Qari recitations with automatic Arabic TTS offline fallback.",
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    color = GrayText,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@Composable
private fun QaidaChapterReaderContent(
    chapter: QaidaChapter,
    totalChapters: Int,
    isCompleted: Boolean,
    playbackSpeed: Float,
    audioController: QaidaAudioController,
    onToggleComplete: () -> Unit,
    onStartQuiz: () -> Unit,
    onNavigateChapter: (Int) -> Unit
) {
    var activeItem by remember(chapter.chapterNumber) {
        mutableStateOf(chapter.items.firstOrNull())
    }
    var sheetItemIndex by remember(chapter.chapterNumber) {
        mutableIntStateOf(-1)
    }
    var showTracingSheet by remember(chapter.chapterNumber) {
        mutableStateOf(false)
    }
    var tracingInitialIndex by remember(chapter.chapterNumber) {
        mutableIntStateOf(0)
    }
    var showLetterJoinSheet by remember(chapter.chapterNumber) {
        mutableStateOf(false)
    }
    val speechController = rememberRegionalSpeechController()

    LaunchedEffect(audioController.playingItemId, chapter.chapterNumber) {
        val currentId = audioController.playingItemId
        if (currentId != null) {
            chapter.items.firstOrNull { it.id == currentId }?.let { matched ->
                activeItem = matched
            }
        }
    }

    val maxArabicLength = remember(chapter) {
        chapter.items.maxOfOrNull { it.arabic.length } ?: 1
    }
    val columnCount = when {
        maxArabicLength <= 4 -> 4
        maxArabicLength <= 11 -> 3
        else -> 2
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Chapter Action Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { audioController.toggleAutoPlay(chapter, playbackSpeed) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (audioController.isAutoPlaying) OrangeAccent else PrimaryGreen
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = if (audioController.isAutoPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (audioController.isAutoPlaying) "Stop Auto-Play" else "Auto-Play All",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (chapter.items.distinctBy { it.arabic.trim() }.size >= 2) {
                    OutlinedButton(
                        onClick = onStartQuiz,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.45f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Quiz",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryGreen
                        )
                    }
                }

                if (chapter.items.any { it.arabic.length <= 5 }) {
                    OutlinedButton(
                        onClick = {
                            audioController.stopPlayback()
                            tracingInitialIndex = chapter.items.indexOfFirst { it.id == activeItem?.id }.coerceAtLeast(0)
                            showTracingSheet = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.45f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Trace",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryGreen
                        )
                    }
                }

                if (chapter.chapterNumber in 1..6) {
                    OutlinedButton(
                        onClick = {
                            audioController.stopPlayback()
                            showLetterJoinSheet = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.45f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Join Letters",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryGreen
                        )
                    }
                }

                Surface(
                    onClick = onToggleComplete,
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCompleted) SuccessGreen.copy(alpha = 0.14f) else CardWhite,
                    border = BorderStroke(
                        1.dp,
                        if (isCompleted) SuccessGreen else DividerLight
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isCompleted) SuccessGreen else GrayText,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isCompleted) "Completed" else "Mark Complete",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isCompleted) SuccessGreen else DarkText
                        )
                    }
                }
            }

            if (audioController.audioNotice != null) {
                Surface(
                    color = OrangeLight.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = audioController.audioNotice.orEmpty(),
                            fontSize = 12.sp,
                            color = DarkText,
                            modifier = Modifier.weight(1f)
                        )
                        if (audioController.ttsMissingArabicVoice) {
                            TextButton(onClick = audioController::openInstallArabicVoice) {
                                Text("Install Voice", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                            }
                        }
                        IconButton(
                            onClick = audioController::clearNotice,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = GrayText, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // RTL Grid flows traditional Noorani Qaida right-to-left
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columnCount),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = if (activeItem != null) 116.dp else 28.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item(span = { GridItemSpan(columnCount) }) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            QaidaRuleBannerCard(
                                chapter = chapter,
                                onSpeakRule = { ruleText, lang ->
                                    speechController.speakTranslation("qaida_rule_${chapter.chapterNumber}", ruleText, lang)
                                }
                            )
                        }
                    }

                    items(chapter.items, key = { it.id }) { item ->
                        val isPlaying = audioController.playingItemId == item.id
                        val isSelected = activeItem?.id == item.id
                        QaidaItemTile(
                            item = item,
                            isPlaying = isPlaying,
                            isSelected = isSelected,
                            onClick = {
                                activeItem = item
                                audioController.playItem(item, playbackSpeed)
                            }
                        )
                    }

                    item(span = { GridItemSpan(columnCount) }) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedButton(
                                    onClick = { onNavigateChapter(-1) },
                                    enabled = chapter.chapterNumber > 1,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Prev Lesson")
                                }

                                Button(
                                    onClick = { onNavigateChapter(1) },
                                    enabled = chapter.chapterNumber < totalChapters,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                                ) {
                                    Text("Next Lesson", color = Color.White, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = activeItem != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            activeItem?.let { current ->
                QaidaCoachBar(
                    item = current,
                    isPlaying = audioController.playingItemId == current.id,
                    onPlayPause = {
                        if (audioController.playingItemId == current.id) {
                            audioController.stopPlayback()
                        } else {
                            audioController.playItem(current, playbackSpeed)
                        }
                    },
                    onOpenDetails = {
                        sheetItemIndex = chapter.items.indexOfFirst { it.id == current.id }
                    }
                )
            }
        }
    }

    val sheetItem = chapter.items.getOrNull(sheetItemIndex)
    if (sheetItem != null) {
        QaidaDetailBottomSheet(
            item = sheetItem,
            isPlaying = audioController.playingItemId == sheetItem.id,
            hasPrev = sheetItemIndex > 0,
            hasNext = sheetItemIndex < chapter.items.lastIndex,
            ttsMissingArabicVoice = audioController.ttsMissingArabicVoice,
            onDismiss = { sheetItemIndex = -1 },
            onPlayNormal = { audioController.playItem(sheetItem, playbackSpeed) },
            onPlaySlow = { audioController.playItem(sheetItem, 0.75f) },
            onStop = { audioController.stopPlayback() },
            onPrev = {
                val prevIndex = sheetItemIndex - 1
                if (prevIndex >= 0) {
                    sheetItemIndex = prevIndex
                    val prev = chapter.items[prevIndex]
                    activeItem = prev
                    audioController.playItem(prev, playbackSpeed)
                }
            },
            onNext = {
                val nextIndex = sheetItemIndex + 1
                if (nextIndex < chapter.items.size) {
                    sheetItemIndex = nextIndex
                    val next = chapter.items[nextIndex]
                    activeItem = next
                    audioController.playItem(next, playbackSpeed)
                }
            },
            onInstallArabicVoice = audioController::openInstallArabicVoice,
            onTraceClick = {
                tracingInitialIndex = sheetItemIndex.coerceAtLeast(0)
                sheetItemIndex = -1
                showTracingSheet = true
            }
        )
    }

    if (showTracingSheet) {
        QaidaTracingSheet(
            items = chapter.items,
            initialIndex = tracingInitialIndex,
            onListenItem = { traced -> audioController.playItem(traced, playbackSpeed) },
            onDismiss = {
                audioController.stopPlayback()
                showTracingSheet = false
            }
        )
    }

    if (showLetterJoinSheet) {
        ArabicLetterJoinSheet(
            onSpeakArabic = { text -> audioController.speakPlainArabic(text, playbackSpeed) },
            onDismiss = {
                audioController.stopPlayback()
                showLetterJoinSheet = false
            }
        )
    }
}

@Composable
private fun QaidaErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Could not load Noorani Qaida",
            fontFamily = LibreCaslonTextFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = DarkText
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            fontSize = 13.sp,
            color = GrayText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
        ) {
            Text("Retry", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
