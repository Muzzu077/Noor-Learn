package com.noorlearn.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.noorlearn.data.local.HeartState
import com.noorlearn.data.local.RegionalContentTranslations
import com.noorlearn.data.local.SpiritualRegionalTranslations
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.model.VocabularyWord
import com.noorlearn.ui.components.DEFAULT_APP_TOUR_STEPS
import com.noorlearn.ui.components.LanguageQuickChip
import com.noorlearn.ui.components.LanguageSelectionDialog
import com.noorlearn.ui.components.LocalAppTourController
import com.noorlearn.ui.components.TourTargetId
import com.noorlearn.ui.components.rememberRegionalSpeechController
import com.noorlearn.ui.components.tourTarget
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.localization.LocalizedStrings
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.navigation.navigateToBottomTab
import com.noorlearn.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val streakCount by viewModel.streakCount.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val isSignedIn by viewModel.isSignedIn.collectAsState()
    val learningLevel by viewModel.learningLevel.collectAsState()
    val primaryGoal by viewModel.primaryGoal.collectAsState()
    val dailyCommitment by viewModel.dailyCommitment.collectAsState()
    val lastQaidaChapter by viewModel.lastQaidaChapter.collectAsState()
    val completedQaidaCount by viewModel.completedQaidaCount.collectAsState()
    val masteredVocabCount by viewModel.masteredVocabCount.collectAsState()
    val totalVocabCount = viewModel.totalVocabCount
    val spotlightWord = viewModel.spotlightWord
    val dailyHadith by viewModel.dailyHadith.collectAsState()

    val appLanguage = LocalAppLanguage.current
    val strings = LocalStrings.current
    val speechController = rememberRegionalSpeechController()
    var showLanguageDialog by remember { mutableStateOf(false) }

    if (showLanguageDialog) {
        LanguageSelectionDialog(onDismiss = { showLanguageDialog = false })
    }
    val journeyProgress by viewModel.journeyProgressPercent.collectAsState()
    val completedJourneyTasks by viewModel.completedJourneyTasks.collectAsState()
    val lastReadSurahId by viewModel.lastReadSurahId.collectAsState()
    val lastReadSurahName by viewModel.lastReadSurahName.collectAsState()
    val lastReadAyahNumber by viewModel.lastReadAyahNumber.collectAsState()
    val savedLocation by viewModel.savedLocation.collectAsState()
    val prayerMethod by viewModel.prayerMethod.collectAsState()
    val prayerAsrHanafi by viewModel.prayerAsrHanafi.collectAsState()
    val prayerOffsetsRaw by viewModel.prayerOffsetsRaw.collectAsState()
    val prayerOverridesRaw by viewModel.prayerOverridesRaw.collectAsState()
    val prayerReminderLeadMinutes by viewModel.prayerReminderLeadMinutes.collectAsState()
    val heartStateId by viewModel.heartStateId.collectAsState()
    val dailyPrayersCompleted by viewModel.dailyPrayersCompleted.collectAsState()
    val gentlePauseEnabled by viewModel.gentlePauseEnabled.collectAsState()
    val hasCompletedAppTour by viewModel.hasCompletedAppTour.collectAsState()
    val notificationPromptShown by viewModel.notificationPromptShown.collectAsState()
    val context = LocalContext.current
    var hasNotifPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) viewModel.enableRemindersFromPrompt() else viewModel.markNotificationPromptShown()
    }

    val nextStep = remember(
        primaryGoal,
        learningLevel,
        dailyCommitment,
        lastQaidaChapter,
        completedQaidaCount,
        lastReadSurahId,
        lastReadSurahName,
        lastReadAyahNumber
    ) {
        buildPersonalizedNextStep(
            primaryGoal = primaryGoal,
            learningLevel = learningLevel,
            dailyCommitment = dailyCommitment,
            lastQaidaChapter = lastQaidaChapter,
            completedQaidaCount = completedQaidaCount,
            lastReadSurahId = lastReadSurahId,
            lastReadSurahName = lastReadSurahName,
            lastReadAyahNumber = lastReadAyahNumber
        )
    }

    val appTourController = LocalAppTourController.current
    val scrollState = rememberScrollState()
    val density = LocalDensity.current
    var scrollContainerTopY by remember { mutableStateOf<Float?>(null) }

    LaunchedEffect(hasCompletedAppTour) {
        if (hasCompletedAppTour == false && appTourController != null && !appTourController.isTourVisible) {
            delay(450)
            appTourController.startTour()
        }
    }

    LaunchedEffect(appTourController?.isTourVisible, appTourController?.currentStepIndex) {
        val controller = appTourController ?: return@LaunchedEffect
        if (!controller.isTourVisible) return@LaunchedEffect
        val targetId = DEFAULT_APP_TOUR_STEPS.getOrNull(controller.currentStepIndex)?.targetId ?: return@LaunchedEffect
        controller.setScrollingToTarget(true)
        try {
            when (targetId) {
                TourTargetId.GUIDE_BUTTON -> {
                    if (scrollState.value > 4) {
                        scrollState.animateScrollTo(0)
                    }
                }
                TourTargetId.DAILY_JOURNEY,
                TourTargetId.QAIDA_CARD,
                TourTargetId.HADITH_CARD,
                TourTargetId.AI_CHAT_CARD -> {
                    // Wait briefly if layout bounds haven't settled immediately after route transitions
                    var containerTop = scrollContainerTopY
                    var targetBounds = controller.getRawTargetBounds(targetId)
                    var attempts = 0
                    while ((containerTop == null || targetBounds == null) && attempts < 20) {
                        delay(16)
                        containerTop = scrollContainerTopY
                        targetBounds = controller.getRawTargetBounds(targetId)
                        attempts++
                    }
                    if (containerTop != null && targetBounds != null) {
                        val offsetPx = with(density) { 108.dp.toPx() }
                        val desiredY = (scrollState.value + targetBounds.top - containerTop - offsetPx)
                            .toInt()
                            .coerceIn(0, scrollState.maxValue)
                        if (abs(desiredY - scrollState.value) > 4) {
                            scrollState.animateScrollTo(desiredY)
                        }
                    }
                }
                else -> Unit
            }
            // Wait one frame so post-scroll onGloballyPositioned bounds reflect the settled viewport
            withFrameNanos { }
        } finally {
            controller.setScrollingToTarget(false)
        }
    }

    val totalDailyTasks = DailyJourneyViewModel.TOTAL_DAILY_TASKS
    val completedCount = completedJourneyTasks.size.coerceAtMost(totalDailyTasks)
    val journeyComplete = completedCount >= totalDailyTasks
    val progressLabel = "${(journeyProgress * 100).toInt()}%"

    val allTasks = listOf("Morning Adhkar", "Daily Surah", "Word Drill", "Hadith", "Reflection")
    val currentTask = if (completedCount < totalDailyTasks) allTasks[completedCount] else "Journey Complete ✓"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BeigeBackground)
    ) {
        // 1. Dynamic Top Banner (Hero Gradient)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(276.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(TwilightDeep, PrimaryGreenDeep, PrimaryGreen)
                    )
                )
                .gridBackground(dotColor = Color.White.copy(alpha = 0.05f))
                .mosqueSilhouette(color = Color.White.copy(alpha = 0.035f))
        ) {
            // Draw a decorative crescent moon and star watermark
            androidx.compose.foundation.Canvas(
                modifier = Modifier
                    .size(90.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = (-16).dp, y = 32.dp)
            ) {
                val path = androidx.compose.ui.graphics.Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
                }
                val clipPath = androidx.compose.ui.graphics.Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(size.width * 0.25f, 0f, size.width * 1.25f, size.height))
                }
                val finalPath = androidx.compose.ui.graphics.Path.combine(
                    androidx.compose.ui.graphics.PathOperation.Difference,
                    path,
                    clipPath
                )
                drawPath(finalPath, color = OrangeAccent.copy(alpha = 0.12f))
            }
        }

        // 2. Scrolling Content Container
        Column(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { scrollContainerTopY = it.positionInRoot().y }
                .verticalScroll(scrollState)
        ) {
            // Spacer to let the hero header shine
            Spacer(modifier = Modifier.height(30.dp))

            // Greeting Section over the header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("Assalamu Alaikum"),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = OrangeLight.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isSignedIn) userName.ifBlank { tr("Learner") } else tr("Learner"),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .tourTarget(TourTargetId.GUIDE_BUTTON)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .border(1.2.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                .clickable { appTourController?.startTour() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                                contentDescription = "Interactive App Guide",
                                tint = Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                                .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                                .clickable { navController.navigateToBottomTab("profile") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Profile",
                                tint = Color.White,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LanguageQuickChip(onClick = { showLanguageDialog = true })

                    if (streakCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = OrangeAccent,
                            contentColor = Color.White
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = tr(if (streakCount == 1) "1 Day" else "$streakCount Days"),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main dashboard content — Editorial Islamic Learning Studio (no dock duplicates)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = BeigeBackground,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                    )
                    .gridBackground(dotColor = PrimaryGreen.copy(alpha = 0.04f))
                    .padding(bottom = 36.dp)
            ) {
                Spacer(modifier = Modifier.height(18.dp))

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission && !notificationPromptShown) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = AmberSoft),
                        border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = AmberInk,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("Gentle Daily Reminders"),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = AmberInk
                                )
                                Text(
                                    text = tr("Offline Qur'an, heart & prayer alerts — even with no internet."),
                                    fontSize = 11.5.sp,
                                    color = GrayText,
                                    lineHeight = 15.sp
                                )
                            }
                            TextButton(onClick = { viewModel.markNotificationPromptShown() }) {
                                Text(tr("Later"), fontSize = 11.5.sp, color = GrayText)
                            }
                            Button(
                                onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text(tr("Allow"), fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // ─── 0. LIVE HEART CHECK-IN BAR (Empathy-First Sanctuary Entry) ─────────
                HeartCheckInStrip(
                    title = strings.heartCheckInTitle,
                    selectedStateId = heartStateId,
                    appLanguage = appLanguage,
                    onSelectState = { state ->
                        viewModel.selectHeartState(state.id)
                        navController.navigate("heart_sanctuary/${state.id}")
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ─── 1. EDITORIAL NEXT STEP HERO (Driven by Onboarding goal & progress) ─
                EditorialNextStepHeroCard(
                    nextStep = nextStep,
                    completedQaidaCount = completedQaidaCount,
                    masteredVocabCount = masteredVocabCount,
                    totalVocabCount = totalVocabCount,
                    onClick = {
                        if (
                            nextStep.route.startsWith("tools") ||
                            nextStep.route == "surah_list" ||
                            nextStep.route == "daily_journey"
                        ) {
                            navController.navigateToBottomTab(nextStep.route)
                        } else {
                            navController.navigate(nextStep.route)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // ─── 1B. FOUNDATIONS + SALAH COACH (Jewel Quick Row) ────────────────────
                FoundationsAndSalahRow(
                    foundationsTitle = strings.foundationsTitle,
                    foundationsSubtitle = strings.foundationsSubtitle,
                    salahTitle = strings.salahCoachTitle,
                    onOpenFoundations = { navController.navigate("faith_foundations") },
                    onOpenSalahCoach = { navController.navigate("salah_coach") }
                )

                Spacer(modifier = Modifier.height(22.dp))

                // ─── 2. ARABIC & AI STUDIO (Asymmetric Bento) ───────────────────────────
                SectionHeader(
                    title = strings.studioTitle,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                ArabicStudioBento(
                    strings = strings,
                    lastQaidaChapter = lastQaidaChapter,
                    completedQaidaCount = completedQaidaCount,
                    masteredVocabCount = masteredVocabCount,
                    totalVocabCount = totalVocabCount,
                    isSignedIn = isSignedIn,
                    onOpenQaida = { navController.navigate("qaida") },
                    onOpenVocab = { navController.navigate("vocabulary_builder") },
                    onOpenAi = { navController.navigate("chatbot") }
                )

                // ─── 3. DAILY ARABIC ROOT SPOTLIGHT (Unique inline learning moment) ──────
                if (spotlightWord != null) {
                    Spacer(modifier = Modifier.height(18.dp))
                    DailyArabicRootSpotlightCard(
                        word = spotlightWord,
                        appLanguage = appLanguage,
                        strings = strings,
                        onSpeak = {
                            speechController.speakArabicWord(
                                key = "home_spotlight_ar_${spotlightWord.id}",
                                fullVowelArabic = spotlightWord.ttsText,
                                qariAudioUrl = spotlightWord.audioUrl,
                                speed = 0.90f
                            )
                        },
                        onSpeakMeaning = {
                            speechController.speakTranslation(
                                key = "home_spotlight_tr_${spotlightWord.id}",
                                text = spotlightWord.meaningFor(appLanguage),
                                language = appLanguage
                            )
                        },
                        onOpenWordBuilder = { navController.navigate("vocabulary_builder") }
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // ─── 4. KNOWLEDGE & REFLECTION SHELF ──────────────────────────────────
                SectionHeader(
                    title = strings.knowledgeSectionTitle,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                KnowledgeShelfBento(
                    strings = strings,
                    onOpenHadith = { navController.navigate("hadith_hub") },
                    onOpenStories = { navController.navigate("prophet_stories") },
                    onOpenJournal = { navController.navigate("reflection_journal") }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // ─── 5. PRAYER & DAILY RHYTHM ─────────────────────────────────────────
                SectionHeader(
                    title = strings.dailyPlanTitle,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                PrayerTimesCard(
                    savedLocation = savedLocation,
                    methodId = prayerMethod,
                    isHanafiAsr = prayerAsrHanafi,
                    offsetsRaw = prayerOffsetsRaw,
                    overridesRaw = prayerOverridesRaw,
                    leadMinutes = prayerReminderLeadMinutes,
                    completedPrayers = dailyPrayersCompleted,
                    gentlePauseEnabled = gentlePauseEnabled,
                    onTogglePrayer = { prayerName -> viewModel.toggleDailyPrayer(prayerName) },
                    onToggleGentlePause = { enabled -> viewModel.setGentlePause(enabled) },
                    onUpdateCustomization = { method, hanafi, offsets, overrides, lead ->
                        viewModel.updatePrayerCustomization(method, hanafi, offsets, overrides, lead)
                    },
                    onOpenQibla = { navController.navigateToBottomTab("tools?tab=2") }
                )

                Spacer(modifier = Modifier.height(14.dp))

                TodayJourneyCard(
                    currentTask = currentTask,
                    completedCount = completedCount,
                    journeyProgress = journeyProgress,
                    progressLabel = progressLabel,
                    journeyComplete = journeyComplete,
                    modifier = Modifier.tourTarget(TourTargetId.DAILY_JOURNEY),
                    onContinue = { navController.navigateToBottomTab("daily_journey") }
                )

                Spacer(modifier = Modifier.height(16.dp))

                DailyHadithCard(
                    hadith = dailyHadith,
                    appLanguage = appLanguage,
                    hearMeaningLabel = strings.hearMeaning,
                    onSpeakMeaning = { localizedHadith ->
                        speechController.speakTranslation(
                            key = "home_daily_hadith",
                            text = localizedHadith,
                            language = appLanguage
                        )
                    }
                )

                if (!isSignedIn) {
                    Spacer(modifier = Modifier.height(16.dp))
                    GuestBackupBannerCard(
                        onSignInClick = { navController.navigate("auth") }
                    )
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// HEART CHECK-IN STRIP & FOUNDATIONS QUICK CARD (Phase 1)
// ══════════════════════════════════════════════════════════════════
@Composable
private fun HeartCheckInStrip(
    title: String,
    selectedStateId: String?,
    appLanguage: AppLanguage,
    onSelectState: (HeartState) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = PrimaryTextAccent
            ),
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HeartState.entries.forEach { state ->
                val isSelected = state.id.equals(selectedStateId, ignoreCase = true)
                val localized = SpiritualRegionalTranslations.heartState(state, appLanguage)
                val (chipAccent, chipSoft) = when (state) {
                    HeartState.STRESSED -> OceanCalm to OceanSoft
                    HeartState.LOW_SPIRIT -> SunsetCoral to SunsetSoft
                    HeartState.FIGHTING_HABITS -> TwilightIndigo to TwilightSoft
                    HeartState.DISTANT -> RoyalPlum to RoyalPlumSoft
                    HeartState.SEEKING_WHY -> AmberWarm to AmberSoft
                    HeartState.PEACEFUL -> PrimaryGreen to LightGreen
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isSelected) chipAccent else chipSoft,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) GoldAccent.copy(alpha = 0.7f) else chipAccent.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.clickable { onSelectState(state) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(state.emoji, fontSize = 14.sp)
                        Text(
                            text = localized.shortLabel,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White else DarkText,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FoundationsAndSalahRow(
    foundationsTitle: String,
    foundationsSubtitle: String,
    salahTitle: String,
    onOpenFoundations: () -> Unit,
    onOpenSalahCoach: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(onClick = onOpenFoundations),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AmberSoft),
            border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.45f)),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(AmberWarm.copy(alpha = 0.16f), PointedArchShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = AmberInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Column {
                    Text(
                        text = foundationsTitle,
                        fontFamily = LibreCaslonTextFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        color = AmberInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = foundationsSubtitle,
                        fontSize = 11.sp,
                        color = GrayText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clickable(onClick = onOpenSalahCoach),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = TwilightSoft),
            border = BorderStroke(1.dp, TwilightIndigo.copy(alpha = 0.35f)),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(TwilightIndigo.copy(alpha = 0.14f), PointedArchShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.SelfImprovement,
                        contentDescription = null,
                        tint = TwilightInk,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Column {
                    Text(
                        text = salahTitle,
                        fontFamily = LibreCaslonTextFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        color = TwilightInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tr("Wudu & 2-Rakah guide"),
                        fontSize = 11.sp,
                        color = GrayText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// EDITORIAL NEXT STEP HERO (Deep Emerald Arch Card + Progress Strip)
// ══════════════════════════════════════════════════════════════════
@Composable
private fun EditorialNextStepHeroCard(
    nextStep: DashboardNextStep,
    completedQaidaCount: Int,
    masteredVocabCount: Int,
    totalVocabCount: Int,
    onClick: () -> Unit
) {
    val icon = when (nextStep.type) {
        DashboardRecommendationType.QAIDA -> Icons.Filled.School
        DashboardRecommendationType.QURAN -> Icons.AutoMirrored.Filled.MenuBook
        DashboardRecommendationType.HADITH -> Icons.Filled.HistoryEdu
        DashboardRecommendationType.DUAS -> Icons.Filled.Mosque
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(6.dp, RoundedCornerShape(24.dp), ambientColor = PrimaryGreen.copy(alpha = 0.22f))
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(PrimaryGreenDeep, PrimaryGreen, AccentTeal)
                    )
                )
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(130.dp)
                    .offset(x = 28.dp, y = (-26).dp)
                    .background(Color.White.copy(alpha = 0.06f), CircleShape)
            )
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .background(Color.White.copy(alpha = 0.16f), PointedArchShape)
                            .border(1.dp, GoldAccent.copy(alpha = 0.55f), PointedArchShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(nextStep.badge),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrangeLight,
                                letterSpacing = 0.7.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tr(nextStep.title),
                            fontFamily = LibreCaslonTextFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tr(nextStep.subtitle),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.86f)
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = tr("Qaida $completedQaidaCount / 17"),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = tr("Vocab $masteredVocabCount / $totalVocabCount"),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFFDF7)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = tr(nextStep.ctaLabel),
                        color = PrimaryGreenDeep,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = PrimaryGreenDeep,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun GuestBackupBannerCard(
    onSignInClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable { onSignInClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = LightGreen.copy(alpha = 0.55f)),
        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(PrimaryGreen.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudUpload,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr("Back Up Your Progress"),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryTextAccent
                    )
                )
                Text(
                    text = tr("Sign in with Google to sync devices & unlock Noor AI"),
                    style = MaterialTheme.typography.bodySmall.copy(color = DarkText)
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = PrimaryGreen
            )
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// TODAY'S JOURNEY CARD — Premium gradient style
// ══════════════════════════════════════════════════════════════════
@Composable
private fun TodayJourneyCard(
    currentTask: String,
    completedCount: Int,
    journeyProgress: Float,
    progressLabel: String,
    journeyComplete: Boolean,
    modifier: Modifier = Modifier,
    onContinue: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .then(modifier)
            .clickable { onContinue() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(PrimaryGreen, AccentTeal)
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            // Decorative geometric element
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(120.dp)
                    .offset(x = 20.dp, y = (-20).dp)
                    .background(Color.White.copy(alpha = 0.05f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(80.dp)
                    .offset(x = 10.dp, y = 20.dp)
                    .background(Color.White.copy(alpha = 0.08f), CircleShape)
            )

            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = tr("TODAY'S JOURNEY"),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (journeyComplete) tr("All Done! 🎉") else tr(currentTask),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tr("$completedCount / ${DailyJourneyViewModel.TOTAL_DAILY_TASKS} tasks completed"),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        )
                    }

                    // Circular progress
                    Box(
                        modifier = Modifier.size(72.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { journeyProgress },
                            modifier = Modifier.fillMaxSize(),
                            color = OrangeAccent,
                            strokeWidth = 6.dp,
                            trackColor = Color.White.copy(alpha = 0.2f),
                            strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                        Text(
                            text = progressLabel,
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Progress bar
                LinearProgressIndicator(
                    progress = { journeyProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = OrangeAccent,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = tr(
                            when {
                                journeyComplete -> "View Journey"
                                completedCount == 0 -> "Begin Today"
                                else -> "Continue →"
                            }
                        ),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// SECTION HEADER
// ══════════════════════════════════════════════════════════════════
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            color = DarkText
        ),
        modifier = modifier
    )
}

// ══════════════════════════════════════════════════════════════════
// ARABIC & AI STUDIO — Asymmetric Editorial Bento (No Dock Duplicates)
// ══════════════════════════════════════════════════════════════════
@Composable
private fun ArabicStudioBento(
    strings: LocalizedStrings,
    lastQaidaChapter: Int,
    completedQaidaCount: Int,
    masteredVocabCount: Int,
    totalVocabCount: Int,
    isSignedIn: Boolean,
    onOpenQaida: () -> Unit,
    onOpenVocab: () -> Unit,
    onOpenAi: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(190.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left Hero Feature: Noorani Qaida Studio
        Card(
            modifier = Modifier
                .weight(1.22f)
                .fillMaxHeight()
                .tourTarget(TourTargetId.QAIDA_CARD)
                .clickable { onOpenQaida() },
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = CardIvory),
            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(LightGreen, PointedArchShape)
                            .border(1.dp, GoldAccent.copy(alpha = 0.45f), PointedArchShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "أ ب",
                            fontFamily = ArabicFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = PrimaryTextAccent
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = LightGreen
                    ) {
                        Text(
                            text = tr("Ch. $lastQaidaChapter/17"),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                    }
                }

                Column {
                    Text(
                        text = strings.qaidaTitle,
                        fontFamily = LibreCaslonTextFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = DarkText
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${strings.qaidaSubtitle} ($completedQaidaCount/17)",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = GrayText,
                            lineHeight = 16.sp,
                            fontSize = 11.5.sp
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Right Stacked Pair: Word Builder & Ask Noor AI
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clickable { onOpenVocab() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = OceanSoft),
                border = BorderStroke(1.dp, OceanCalm.copy(alpha = 0.28f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(CardWhite, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = "Word Builder",
                            tint = OceanInk,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.wordBuilderTitle,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OceanInk
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$masteredVocabCount/$totalVocabCount • ${strings.wordBuilderQuizHint}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = GrayText,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .tourTarget(TourTargetId.AI_CHAT_CARD)
                    .clickable { onOpenAi() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.linearGradient(listOf(TwilightDeep, TwilightIndigo)))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Ask Noor AI",
                            tint = OrangeLight,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.askNoorTitle,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = tr(if (isSignedIn) strings.aiSubtitle else "Offline FAQ & live AI"),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrangeLight.copy(alpha = 0.85f),
                                fontSize = 10.5.sp,
                                lineHeight = 13.sp
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// DAILY ARABIC ROOT SPOTLIGHT (Unique Live Micro-Lesson on Home)
// ══════════════════════════════════════════════════════════════════
@Composable
private fun DailyArabicRootSpotlightCard(
    word: VocabularyWord,
    appLanguage: AppLanguage,
    strings: LocalizedStrings,
    onSpeak: () -> Unit,
    onSpeakMeaning: () -> Unit,
    onOpenWordBuilder: () -> Unit
) {
    val roots = remember(word.rootLetters) {
        word.rootLetters.split("-").map { it.trim() }.filter { it.isNotBlank() }
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable { onOpenWordBuilder() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardIvory),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.wordSpotlightTitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent,
                        letterSpacing = 0.7.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${word.transliteration} \u2022 ${word.meaningFor(appLanguage)}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (roots.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.rootLabel,
                            fontSize = 11.sp,
                            color = GrayText
                        )
                        roots.forEach { letter ->
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = OrangeLight
                            ) {
                                Text(
                                    text = letter,
                                    fontFamily = ArabicFontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryTextAccent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
                if (appLanguage != AppLanguage.ENGLISH) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "\uD83D\uDD0A ${strings.hearMeaning}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryGreen,
                        modifier = Modifier.clickable(onClick = onSpeakMeaning)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = word.arabic,
                    fontFamily = ArabicFontFamily,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen,
                    textAlign = TextAlign.Center
                )
                FilledTonalIconButton(
                    onClick = onSpeak,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = LightGreen,
                        contentColor = PrimaryGreen
                    ),
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Pronounce word",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// KNOWLEDGE & REFLECTION SHELF (Asymmetric Editorial Bento)
// ══════════════════════════════════════════════════════════════════
@Composable
private fun KnowledgeShelfBento(
    strings: LocalizedStrings,
    onOpenHadith: () -> Unit,
    onOpenStories: () -> Unit,
    onOpenJournal: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .tourTarget(TourTargetId.HADITH_CARD)
                .clickable { onOpenHadith() },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            border = BorderStroke(1.dp, DividerLight),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(LightGreen, PointedArchShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.HistoryEdu,
                        contentDescription = "Hadith Collection",
                        tint = PrimaryGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.hadithTitle,
                        fontFamily = LibreCaslonTextFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = DarkText
                    )
                    Text(
                        text = strings.hadithSubtitle,
                        style = MaterialTheme.typography.bodySmall.copy(color = GrayText),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = GrayText
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(104.dp)
                    .clickable { onOpenStories() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AmberSoft),
                border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.35f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoStories,
                        contentDescription = "Prophet Stories",
                        tint = AmberInk,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = strings.storiesTitle,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = AmberInk
                            )
                        )
                        Text(
                            text = strings.storiesSubtitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = GrayText, fontSize = 11.sp)
                        )
                    }
                }
            }

            Card(
                modifier = Modifier
                    .weight(1.22f)
                    .height(104.dp)
                    .clickable { onOpenJournal() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalPlumSoft),
                border = BorderStroke(1.dp, RoyalPlum.copy(alpha = 0.28f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(RoyalPlum.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = "Reflection Journal",
                            tint = RoyalPlumInk,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.journalTitle,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = RoyalPlumInk
                            )
                        )
                        Text(
                            text = tr("Save personal study notes"),
                            style = MaterialTheme.typography.bodySmall.copy(color = GrayText, fontSize = 11.sp),
                            maxLines = 2
                        )
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// DAILY HADITH CARD
// ══════════════════════════════════════════════════════════════════
@Composable
private fun DailyHadithCard(
    hadith: com.noorlearn.domain.model.Hadith?,
    appLanguage: AppLanguage,
    hearMeaningLabel: String,
    onSpeakMeaning: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = OrangeLight),
        border = BorderStroke(1.dp, OrangeAccent.copy(alpha = 0.2f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(OrangeAccent.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("☀", fontSize = 16.sp)
                    }
                    Text(
                        text = tr("HADITH OF THE DAY"),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent,
                            letterSpacing = 1.sp
                        )
                    )
                }
                if (hadith != null) {
                    val localizedBody = RegionalContentTranslations.translateHadith(
                        hadithId = hadith.id,
                        fallbackEn = hadith.translationEn,
                        language = appLanguage
                    )
                    FilledTonalButton(
                        onClick = { onSpeakMeaning(localizedBody) },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = CardWhite,
                            contentColor = PrimaryTextAccent
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = hearMeaningLabel,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(hearMeaningLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (hadith != null) {
                val localizedBody = RegionalContentTranslations.translateHadith(
                    hadithId = hadith.id,
                    fallbackEn = hadith.translationEn,
                    language = appLanguage
                )
                Text(
                    text = "\"$localizedBody\"",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontStyle = FontStyle.Italic,
                        color = DarkText,
                        lineHeight = 22.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "— ${hadith.source}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = GoldAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            } else {
                Text(
                    text = "Loading daily wisdom...",
                    style = MaterialTheme.typography.bodyMedium.copy(color = GrayText)
                )
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// PRAYER TIMES CARD
// ══════════════════════════════════════════════════════════════════

@Composable
private fun PrayerTimesCard(
    savedLocation: Triple<Double, Double, String>? = null,
    methodId: String = "MWL",
    isHanafiAsr: Boolean = false,
    offsetsRaw: String = "",
    overridesRaw: String = "",
    leadMinutes: Int = 0,
    completedPrayers: Set<String> = emptySet(),
    gentlePauseEnabled: Boolean = false,
    onTogglePrayer: (String) -> Unit = {},
    onToggleGentlePause: (Boolean) -> Unit = {},
    onUpdateCustomization: (String, Boolean, String, String, Int) -> Unit = { _, _, _, _, _ -> },
    onOpenQibla: () -> Unit = {}
) {
    val calendar = remember(savedLocation) {
        if (savedLocation == null) com.noorlearn.data.local.PrayerTimesHelper.defaultCalendar()
        else Calendar.getInstance()
    }
    val method = remember(methodId) { com.noorlearn.data.local.PrayerCalculationMethod.fromId(methodId) }
    val lat = savedLocation?.first ?: com.noorlearn.data.local.PrayerTimesHelper.DEFAULT_LATITUDE
    val lon = savedLocation?.second ?: com.noorlearn.data.local.PrayerTimesHelper.DEFAULT_LONGITUDE
    val locationName = savedLocation?.third ?: com.noorlearn.data.local.PrayerTimesHelper.DEFAULT_LOCATION_LABEL
    val customizations = remember(offsetsRaw, overridesRaw, leadMinutes) {
        com.noorlearn.data.local.PrayerCustomizations(
            offsetsMinutes = com.noorlearn.data.local.PrayerCustomizations.parseOffsets(offsetsRaw),
            overridesHHMM = com.noorlearn.data.local.PrayerCustomizations.parseOverrides(overridesRaw),
            reminderLeadMinutes = leadMinutes
        )
    }
    val hasCustomTimings = customizations.offsetsMinutes.isNotEmpty() || customizations.overridesHHMM.isNotEmpty()

    val prayerTimes = remember(calendar, lat, lon, method, isHanafiAsr, customizations) {
        com.noorlearn.data.local.PrayerTimesHelper.getPrayerTimes(
            calendar = calendar,
            latitude = lat,
            longitude = lon,
            method = method,
            isHanafiAsr = isHanafiAsr,
            customizations = customizations
        )
    }
    val (nextPrayer, countdown) = remember(calendar, prayerTimes) {
        com.noorlearn.data.local.PrayerTimesHelper.getNextPrayer(calendar, prayerTimes)
    }
    var showSettingsDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, DividerLight),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tr("PRAYER TIMES"),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkText,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                    Text(
                        text = buildString {
                            append("$locationName • ${method.id}")
                            if (hasCustomTimings) append(" • Masjid")
                            if (leadMinutes > 0) append(" • -${leadMinutes}m")
                            append(" ⚙")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = GrayText,
                        modifier = Modifier
                            .clickable { showSettingsDialog = true }
                            .padding(top = 2.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = OrangeLight,
                    border = BorderStroke(0.5.dp, OrangeAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.clickable { showSettingsDialog = true }
                ) {
                    Text(
                        text = tr("Next: ${nextPrayer.name} in $countdown"),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                prayerTimes.forEach { prayer ->
                    val isNext = prayer.name == nextPrayer.name
                    val prayerIcon = when (prayer.name) {
                        "Fajr" -> Icons.Filled.WbTwilight
                        "Dhuhr" -> Icons.Filled.WbSunny
                        "Asr" -> Icons.Filled.LightMode
                        "Maghrib" -> Icons.Filled.NightsStay
                        else -> Icons.Filled.Bedtime
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    prayer.name in completedPrayers -> SuccessGreen.copy(alpha = 0.14f)
                                    isNext -> TwilightSoft
                                    else -> Color.Transparent
                                }
                            )
                            .border(
                                width = if (isNext || prayer.name in completedPrayers) 1.dp else 0.dp,
                                color = when {
                                    prayer.name in completedPrayers -> SuccessGreen.copy(alpha = 0.55f)
                                    isNext -> TwilightIndigo.copy(alpha = 0.45f)
                                    else -> Color.Transparent
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onTogglePrayer(prayer.name) }
                            .padding(vertical = 8.dp)
                    ) {
                        val isDone = prayer.name in completedPrayers
                        Icon(
                            imageVector = if (isDone) Icons.Filled.CheckCircle else prayerIcon,
                            contentDescription = prayer.name,
                            tint = when {
                                isDone -> SuccessGreen
                                isNext -> TwilightIndigo
                                else -> GrayText
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tr(prayer.name),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isNext || isDone) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    isDone -> SuccessGreen
                                    isNext -> TwilightInk
                                    else -> GrayText
                                }
                            )
                        )
                        Text(
                            text = prayer.time.substringBefore(" "),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                                color = if (isNext) TwilightInk else DarkText
                            )
                        )
                        Text(
                            text = prayer.time.substringAfter(" "),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.sp,
                                color = if (isNext) TwilightInk.copy(alpha = 0.78f) else LightGrayText
                            )
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr(
                        if (gentlePauseEnabled) "Gentle Pause active • rest without guilt"
                        else "Tap a prayer to check in (${completedPrayers.size}/5 today)"
                    ),
                    fontSize = 11.sp,
                    color = if (gentlePauseEnabled) RoyalPlum else GrayText
                )
                Text(
                    text = tr(if (gentlePauseEnabled) "Resume" else "Pause Day"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoyalPlum,
                    modifier = Modifier.clickable { onToggleGentlePause(!gentlePauseEnabled) }
                )
            }
        }
    }

    if (showSettingsDialog) {
        com.noorlearn.ui.components.PrayerTimingCustomizationDialog(
            savedLocation = savedLocation,
            methodId = methodId,
            isHanafiAsr = isHanafiAsr,
            offsetsRaw = offsetsRaw,
            overridesRaw = overridesRaw,
            leadMinutes = leadMinutes,
            onDismiss = { showSettingsDialog = false },
            onOpenQibla = onOpenQibla,
            onSave = { selectedMethod, hanafi, nextOffsets, nextOverrides, nextLead ->
                onUpdateCustomization(selectedMethod, hanafi, nextOffsets, nextOverrides, nextLead)
            }
        )
    }
}
