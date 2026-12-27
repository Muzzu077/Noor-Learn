package com.noorlearn.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.noorlearn.data.local.HeartState
import com.noorlearn.data.local.LongFormTranslations
import com.noorlearn.data.local.SpiritualRegionalTranslations
import com.noorlearn.data.local.safetySupportMessage
import com.noorlearn.ui.components.LanguageQuickChip
import com.noorlearn.ui.components.LanguageSelectionDialog
import com.noorlearn.ui.components.rememberRegionalSpeechController
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.navigation.navigateToBottomTab
import com.noorlearn.ui.theme.AccentTeal
import com.noorlearn.ui.theme.AmberDeep
import com.noorlearn.ui.theme.AmberSoft
import com.noorlearn.ui.theme.AmberWarm
import com.noorlearn.ui.theme.ArabicFontFamily
import com.noorlearn.ui.theme.BeigeBackground
import com.noorlearn.ui.theme.CardIvory
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.DividerLight
import com.noorlearn.ui.theme.GoldAccent
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.LibreCaslonTextFontFamily
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.OceanCalm
import com.noorlearn.ui.theme.OceanDeep
import com.noorlearn.ui.theme.OceanSoft
import com.noorlearn.ui.theme.OrangeLight
import com.noorlearn.ui.theme.PrimaryGreen
import com.noorlearn.ui.theme.PrimaryGreenDeep
import com.noorlearn.ui.theme.PrimaryTextAccent
import com.noorlearn.ui.theme.RoyalPlum
import com.noorlearn.ui.theme.RoyalPlumDeep
import com.noorlearn.ui.theme.RoyalPlumSoft
import com.noorlearn.ui.theme.SuccessGreen
import com.noorlearn.ui.theme.SunsetCoral
import com.noorlearn.ui.theme.SunsetDeep
import com.noorlearn.ui.theme.SunsetSoft
import com.noorlearn.ui.theme.TwilightDeep
import com.noorlearn.ui.theme.TwilightIndigo
import com.noorlearn.ui.theme.TwilightSoft
import com.noorlearn.ui.theme.UrduFontFamily
import com.noorlearn.ui.theme.gridBackground
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeartSanctuaryScreen(
    navController: NavController,
    initialStateId: String = HeartState.STRESSED.id,
    viewModel: HeartSanctuaryViewModel = hiltViewModel()
) {
    var activeState by remember(initialStateId) { mutableStateOf(HeartState.fromId(initialStateId)) }
    var activeStep by remember { mutableIntStateOf(0) } // 0 = Breathe, 1 = Healing Verse, 2 = Dua & Next Step
    var showLanguageDialog by remember { mutableStateOf(false) }

    val reflectionSaved by viewModel.reflectionSaved.collectAsState()
    val appLanguage = LocalAppLanguage.current
    val strings = LocalStrings.current
    val speechController = rememberRegionalSpeechController()
    val localized = SpiritualRegionalTranslations.heartState(activeState, appLanguage)

    LaunchedEffect(activeState) {
        viewModel.recordHeartState(activeState)
        viewModel.resetReflectionSaved()
    }

    if (showLanguageDialog) {
        LanguageSelectionDialog(onDismiss = { showLanguageDialog = false })
    }

    val translationFontFamily = if (appLanguage.code == "ur") UrduFontFamily else MaterialTheme.typography.bodyMedium.fontFamily

    // Per-mood emotional jewel theme (moves app far beyond plain green & white!)
    val (accentDark, accentMain, accentSoft) = when (activeState) {
        HeartState.STRESSED -> Triple(OceanDeep, OceanCalm, OceanSoft)
        HeartState.LOW_SPIRIT -> Triple(SunsetDeep, SunsetCoral, SunsetSoft)
        HeartState.FIGHTING_HABITS -> Triple(TwilightDeep, TwilightIndigo, TwilightSoft)
        HeartState.DISTANT -> Triple(RoyalPlumDeep, RoyalPlum, RoyalPlumSoft)
        HeartState.SEEKING_WHY -> Triple(AmberDeep, AmberWarm, AmberSoft)
        HeartState.PEACEFUL -> Triple(PrimaryGreenDeep, PrimaryGreen, LightGreen)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.heartSanctuaryTitle,
                            fontFamily = LibreCaslonTextFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 19.sp
                        )
                        Text(
                            text = localized.title,
                            fontSize = 11.5.sp,
                            color = OrangeLight.copy(alpha = 0.92f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    LanguageQuickChip(
                        onClick = { showLanguageDialog = true },
                        modifier = Modifier.padding(end = 10.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = accentDark)
            )
        },
        containerColor = BeigeBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(accentSoft, BeigeBackground, BeigeBackground)))
                .gridBackground(dotColor = accentMain.copy(alpha = 0.04f))
                .padding(padding)
        ) {
            // Quick Mood Switcher Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(accentDark, accentMain)),
                        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                    )
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeartState.entries.forEach { state ->
                    val isSelected = state == activeState
                    val chipText = SpiritualRegionalTranslations.heartState(state, appLanguage).shortLabel
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.14f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) GoldAccent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier.clickable {
                            speechController.stop()
                            activeState = state
                            activeStep = 0
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(state.emoji, fontSize = 13.sp)
                            Text(
                                text = chipText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) accentDark else Color.White
                            )
                        }
                    }
                }
            }

            // 3-Step Sanctuary Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("1. Breathe", "2. Allah's Words", "3. Dua & Step").forEachIndexed { idx, label ->
                    val isCurrent = idx == activeStep
                    val isDone = idx < activeStep
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                speechController.stop()
                                activeStep = idx
                            },
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isCurrent -> PrimaryGreen
                            isDone -> LightGreen
                            else -> CardWhite
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isCurrent) PrimaryGreen else DividerLight
                        )
                    ) {
                        Text(
                            text = tr(label),
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isCurrent -> Color.White
                                isDone -> PrimaryGreen
                                else -> GrayText
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = activeStep,
                modifier = Modifier.weight(1f),
                transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
                label = "sanctuary_step_content"
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (step) {
                        0 -> BreathingDhikrStep(
                            state = activeState,
                            empathyMessage = localized.empathyMessage,
                            translationFontFamily = translationFontFamily,
                            onSpeakDhikr = {
                                speechController.speakArabicWord(
                                    key = "sanctuary_dhikr_${activeState.id}",
                                    fullVowelArabic = activeState.breathingDhikrArabic,
                                    speed = 0.85f
                                )
                            }
                        )

                        1 -> HealingVerseStep(
                            state = activeState,
                            ayahTranslation = localized.ayahTranslation,
                            hearMeaningLabel = strings.hearMeaning,
                            pronounceLabel = strings.pronounceArabic,
                            translationFontFamily = translationFontFamily,
                            onSpeakArabic = {
                                speechController.speakArabicWord(
                                    key = "sanctuary_ayah_${activeState.id}",
                                    fullVowelArabic = activeState.ayahArabic,
                                    speed = 0.85f
                                )
                            },
                            onSpeakMeaning = {
                                speechController.speakTranslation(
                                    key = "sanctuary_ayah_tr_${activeState.id}",
                                    text = localized.ayahTranslation,
                                    language = appLanguage
                                )
                            },
                            onOpenSurah = {
                                val resolvedSurahName = activeState.ayahReference
                                    .substringBeforeLast(" ")
                                    .trim()
                                    .ifBlank { "Surah ${activeState.ayahSurahId}" }
                                navController.navigate(
                                    "ayah_reader/${activeState.ayahSurahId}/${Uri.encode(resolvedSurahName)}?ayah=${activeState.ayahNumber}"
                                )
                            }
                        )

                        2 -> DuaAndMicroStep(
                            state = activeState,
                            duaMeaning = localized.duaMeaning,
                            hearMeaningLabel = strings.hearMeaning,
                            pronounceLabel = strings.pronounceArabic,
                            reflectionSaved = reflectionSaved,
                            safetyNote = if (activeState.showSafetyNote) safetySupportMessage(appLanguage) else null,
                            translationFontFamily = translationFontFamily,
                            onSpeakDuaArabic = {
                                speechController.speakArabicWord(
                                    key = "sanctuary_dua_${activeState.id}",
                                    fullVowelArabic = activeState.duaArabic,
                                    speed = 0.85f
                                )
                            },
                            onSpeakDuaMeaning = {
                                speechController.speakTranslation(
                                    key = "sanctuary_dua_tr_${activeState.id}",
                                    text = localized.duaMeaning,
                                    language = appLanguage
                                )
                            },
                            onSaveReflection = { note ->
                                viewModel.saveSanctuaryReflection(activeState, note)
                            },
                            onTakeMicroStep = {
                                val target = activeState.microStepRoute
                                if (target.startsWith("tools") || target == "daily_journey" || target == "surah_list") {
                                    navController.navigateToBottomTab(target)
                                } else {
                                    navController.navigate(target)
                                }
                            },
                            onOpenFoundations = {
                                navController.navigate("faith_foundations")
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            // Bottom Stepper Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (activeStep > 0) {
                    OutlinedButton(
                        onClick = {
                            speechController.stop()
                            activeStep--
                        },
                        modifier = Modifier
                            .weight(0.42f)
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.4f))
                    ) {
                        Text(tr("Back"), color = PrimaryGreen, fontWeight = FontWeight.Bold)
                    }
                }
                Button(
                    onClick = {
                        speechController.stop()
                        if (activeStep < 2) {
                            activeStep++
                        } else {
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text(
                        text = tr(
                            when (activeStep) {
                                0 -> "Read Healing Verse"
                                1 -> "Open Dua & Next Step"
                                else -> "Return Home Calmly"
                            }
                        ),
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (activeStep < 2) Icons.AutoMirrored.Filled.ArrowForward else Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BreathingDhikrStep(
    state: HeartState,
    empathyMessage: String,
    translationFontFamily: androidx.compose.ui.text.font.FontFamily?,
    onSpeakDhikr: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var isRunning by remember { mutableStateOf(true) }
    var phase by remember { mutableIntStateOf(0) } // 0=Inhale, 1=Hold, 2=Exhale
    var remainingSeconds by remember { mutableIntStateOf(60) }

    LaunchedEffect(isRunning, state) {
        if (!isRunning) return@LaunchedEffect
        while (isRunning && remainingSeconds > 0) {
            phase = 0
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            repeat(4) {
                if (!isRunning || remainingSeconds <= 0) return@LaunchedEffect
                delay(1000)
                remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
            }
            phase = 1
            repeat(2) {
                if (!isRunning || remainingSeconds <= 0) return@LaunchedEffect
                delay(1000)
                remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
            }
            phase = 2
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            repeat(4) {
                if (!isRunning || remainingSeconds <= 0) return@LaunchedEffect
                delay(1000)
                remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
            }
        }
    }

    val targetScale = when (phase) {
        0 -> 1.0f
        1 -> 1.0f
        else -> 0.62f
    }
    val animDuration = when (phase) {
        0 -> 3800
        1 -> 600
        else -> 3800
    }
    val ringScale by animateFloatAsState(
        targetValue = if (isRunning) targetScale else 0.78f,
        animationSpec = tween(durationMillis = animDuration, easing = EaseInOutSine),
        label = "breath_ring_scale"
    )
    val phaseLabel = when {
        remainingSeconds == 0 -> "Alhamdulillah — Heart Reset Complete"
        !isRunning -> "Paused"
        phase == 0 -> "Breathe In Slowly..."
        phase == 1 -> "Hold Gently..."
        else -> "Release & Exhale..."
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, DividerLight)
    ) {
        Text(
            text = empathyMessage,
            modifier = Modifier.padding(18.dp),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = translationFontFamily,
                color = DarkText,
                lineHeight = 22.sp
            ),
            textAlign = TextAlign.Center
        )
    }

    // Breathing Pacer Circle (compact so Dhikr + transliteration + audio fit above the fold!)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(164.dp)) {
            val maxR = size.minDimension / 2f
            drawCircle(
                color = PrimaryGreen.copy(alpha = 0.08f),
                radius = maxR
            )
            drawCircle(
                color = GoldAccent.copy(alpha = 0.2f),
                radius = maxR * ringScale
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AccentTeal, TwilightDeep)
                ),
                radius = maxR * (ringScale * 0.80f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (remainingSeconds > 0) "${remainingSeconds}s" else "✓",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = tr(if (phase == 0) "Inhale" else if (phase == 1) "Hold" else "Exhale"),
                fontSize = 11.5.sp,
                color = OrangeLight,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    Text(
        text = tr(phaseLabel),
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = FontWeight.Bold,
            color = PrimaryGreen
        )
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledTonalButton(
            onClick = {
                if (remainingSeconds == 0) {
                    remainingSeconds = 60
                    isRunning = true
                } else {
                    isRunning = !isRunning
                }
            },
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = LightGreen,
                contentColor = PrimaryGreen
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = if (isRunning && remainingSeconds > 0) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = tr(
                    when {
                        remainingSeconds == 0 -> "Restart 60s"
                        isRunning -> "Pause"
                        else -> "Resume"
                    }
                ),
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    // Whispered Dhikr Anchor Card
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardIvory),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = tr("WHISPER WITH EACH EXHALE"),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = state.breathingDhikrArabic,
                fontFamily = ArabicFontFamily,
                fontSize = 26.sp,
                lineHeight = 42.sp,
                color = PrimaryTextAccent,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = state.breathingDhikrTranslit,
                fontStyle = FontStyle.Italic,
                fontSize = 13.5.sp,
                color = PrimaryGreen,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = LongFormTranslations.heartDhikrMeaning(state, LocalAppLanguage.current),
                fontSize = 12.5.sp,
                color = GrayText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            FilledTonalButton(
                onClick = onSpeakDhikr,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = LightGreen,
                    contentColor = PrimaryGreen
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(tr("Listen Slow Arabic"), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun HealingVerseStep(
    state: HeartState,
    ayahTranslation: String,
    hearMeaningLabel: String,
    pronounceLabel: String,
    translationFontFamily: androidx.compose.ui.text.font.FontFamily?,
    onSpeakArabic: () -> Unit,
    onSpeakMeaning: () -> Unit,
    onOpenSurah: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(PrimaryGreenDeep, PrimaryGreen))
                )
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = tr("ALLAH'S MESSAGE FOR YOUR HEART"),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = OrangeLight,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = state.ayahArabic,
                fontFamily = ArabicFontFamily,
                fontSize = 28.sp,
                lineHeight = 48.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "“$ayahTranslation”",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = translationFontFamily,
                    color = Color.White.copy(alpha = 0.94f),
                    lineHeight = 25.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Text(
                    text = state.ayahReference,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = OrangeLight
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(
                    onClick = onSpeakArabic,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color.White,
                        contentColor = PrimaryGreenDeep
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(pronounceLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onSpeakMeaning,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(hearMeaningLabel, fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, DividerLight)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = tr("Why this matters for your heart"),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )
            )
            Text(
                text = LongFormTranslations.heartAyahNote(state, LocalAppLanguage.current),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DarkText,
                    lineHeight = 22.sp
                )
            )
        }
    }

    TextButton(
        onClick = onOpenSurah,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Open ${state.ayahReference} in Qur'an Reader", color = PrimaryGreen, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DuaAndMicroStep(
    state: HeartState,
    duaMeaning: String,
    hearMeaningLabel: String,
    pronounceLabel: String,
    reflectionSaved: Boolean,
    safetyNote: String?,
    translationFontFamily: androidx.compose.ui.text.font.FontFamily?,
    onSpeakDuaArabic: () -> Unit,
    onSpeakDuaMeaning: () -> Unit,
    onSaveReflection: (String) -> Unit,
    onTakeMicroStep: () -> Unit,
    onOpenFoundations: () -> Unit
) {
    var noteText by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardIvory),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "PROPHETIC DUA • ${state.duaReference}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp
                )
            )
            Text(
                text = state.duaArabic,
                fontFamily = ArabicFontFamily,
                fontSize = 23.sp,
                lineHeight = 38.sp,
                color = PrimaryTextAccent,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = state.duaTranslit,
                fontStyle = FontStyle.Italic,
                fontSize = 13.sp,
                color = PrimaryGreen
            )
            Text(
                text = duaMeaning,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = translationFontFamily,
                    color = DarkText,
                    lineHeight = 21.sp
                )
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = onSpeakDuaArabic,
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = LightGreen, contentColor = PrimaryGreen),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(pronounceLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onSpeakDuaMeaning,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(hearMeaningLabel, fontSize = 12.sp, color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    // One Tiny Next Step Card
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTakeMicroStep),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = LightGreen),
        border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(PrimaryGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(tr("ONE SMALL 2-MIN STEP"), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                Text(LongFormTranslations.heartMicroTitle(state, LocalAppLanguage.current), fontWeight = FontWeight.Bold, fontSize = 14.5.sp, color = DarkText)
                Text(state.microStepDescEn, fontSize = 12.sp, color = GrayText)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = PrimaryGreen)
        }
    }

    // Guided 1-Sentence Reflection
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, DividerLight)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = tr("Release one thought to Allah"),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = PrimaryGreen
            )
            Text(
                text = LongFormTranslations.heartReflectionPrompt(state, LocalAppLanguage.current),
                fontSize = 12.5.sp,
                color = GrayText
            )
            if (reflectionSaved) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LightGreen,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                        Text(
                            text = tr("Saved privately to your Reflection Journal."),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryTextAccent
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp),
                    placeholder = { Text(tr("Write a single honest sentence..."), fontSize = 13.sp, color = GrayText) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BeigeBackground,
                        unfocusedContainerColor = BeigeBackground,
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = DividerLight
                    )
                )
                Button(
                    onClick = {
                        onSaveReflection(noteText)
                        noteText = ""
                    },
                    enabled = noteText.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(tr("Save to Journal"), color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    TextButton(
        onClick = onOpenFoundations,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Read 'Why Islam & Why the Qur'an' →", color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
    }

    if (safetyNote != null) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = OrangeLight.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
        ) {
            Text(
                text = safetyNote,
                modifier = Modifier.padding(14.dp),
                fontSize = 12.sp,
                lineHeight = 18.sp,
                fontFamily = translationFontFamily,
                color = DarkText
            )
        }
    }
}
