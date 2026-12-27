package com.noorlearn.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.noorlearn.data.local.HeartState
import com.noorlearn.data.local.LongFormTranslations
import com.noorlearn.data.local.ONBOARDING_BASELINE_OPTIONS
import com.noorlearn.data.local.ONBOARDING_STRUGGLE_OPTIONS
import com.noorlearn.data.local.PersonalizedPlanSummary
import com.noorlearn.data.local.SpiritualRegionalTranslations
import com.noorlearn.data.local.WorshipContentTranslations
import com.noorlearn.data.local.buildPersonalizedPlan
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalOnChangeLanguage
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.theme.AccentTeal
import com.noorlearn.ui.theme.BeigeBackground
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.DividerLight
import com.noorlearn.ui.theme.GoldAccent
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.LibreCaslonTextFontFamily
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.OrangeLight
import com.noorlearn.ui.theme.PointedArchShape
import com.noorlearn.ui.theme.PrimaryGreen
import com.noorlearn.ui.theme.PrimaryGreenDeep
import com.noorlearn.ui.theme.PrimaryTextAccent
import com.noorlearn.ui.theme.gridBackground

private const val TOTAL_ONBOARDING_STEPS = 6

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    navController: NavController,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    var currentStep by remember { mutableIntStateOf(0) }

    val activeLanguage = LocalAppLanguage.current
    val strings = LocalStrings.current
    val onChangeLanguage = LocalOnChangeLanguage.current

    var selectedHeartState by remember { mutableStateOf<HeartState?>(null) }
    var selectedStruggles by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedBaselineId by remember { mutableStateOf("") }
    var selectedCommitment by remember { mutableStateOf("") }

    val isLoading by viewModel.isLoading.collectAsState()

    val commitmentOptions = listOf(
        Triple("3 mins", "One quiet pause", "Perfect for heavy or busy days"),
        Triple("7 mins", "Comfort + 1 lesson", "Heart remedy plus a tiny Arabic step"),
        Triple("15 mins", "Steady daily growth", "Foundation, prayer & Arabic practice")
    )

    val effectiveHeartState = selectedHeartState ?: HeartState.STRESSED
    val effectiveBaseline = selectedBaselineId.ifBlank { "restarting" }
    val effectiveCommitment = selectedCommitment.ifBlank { "7 mins" }

    val planSummary = remember(effectiveHeartState, selectedStruggles, effectiveBaseline, effectiveCommitment) {
        buildPersonalizedPlan(
            heartState = effectiveHeartState,
            struggleTags = selectedStruggles,
            faithBaselineId = effectiveBaseline,
            commitment = effectiveCommitment
        )
    }

    val canAdvance = when (currentStep) {
        0 -> true
        1 -> selectedHeartState != null
        2 -> selectedStruggles.isNotEmpty()
        3 -> selectedBaselineId.isNotEmpty()
        4 -> selectedCommitment.isNotEmpty()
        else -> true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "${currentStep + 1} / $TOTAL_ONBOARDING_STEPS",
                        style = MaterialTheme.typography.labelMedium,
                        color = GrayText
                    )
                },
                navigationIcon = {
                    if (currentStep > 0) {
                        IconButton(onClick = { currentStep-- }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = PrimaryGreen
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(48.dp))
                    }
                },
                actions = {
                    TextButton(onClick = { navController.navigate("auth") }) {
                        Text(strings.signInAction, color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(onClick = {
                        viewModel.skipOnboarding {
                            navController.navigate("dashboard") {
                                popUpTo("onboarding") { inclusive = true }
                            }
                        }
                    }) {
                        Text(strings.skipAction, color = GrayText)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BeigeBackground)
            )
        },
        containerColor = BeigeBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BeigeBackground)
                .gridBackground(dotColor = PrimaryGreen.copy(alpha = 0.04f))
                .padding(padding)
                .padding(horizontal = 22.dp)
        ) {
            LinearProgressIndicator(
                progress = { (currentStep + 1) / TOTAL_ONBOARDING_STEPS.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = PrimaryGreen,
                trackColor = PrimaryGreen.copy(alpha = 0.16f),
                gapSize = 0.dp,
                drawStopIndicator = {}
            )

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedContent(
                targetState = currentStep,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    slideInHorizontally(initialOffsetX = { it / 2 }) + fadeIn() togetherWith
                        slideOutHorizontally(targetOffsetX = { -it / 2 }) + fadeOut()
                },
                label = "empathy_onboarding_steps"
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp)
                ) {
                    when (step) {
                        0 -> {
                            StepHeader(
                                eyebrow = "ASSALAMU ALAIKUM",
                                title = strings.onboardingLangTitle,
                                description = strings.onboardingLangDesc
                            )
                            AppLanguage.entries.forEach { lang ->
                                SelectionOptionCard(
                                    leading = if (lang == activeLanguage) "✓" else "🌐",
                                    title = lang.nativeName,
                                    subtitle = lang.englishName,
                                    isSelected = lang == activeLanguage,
                                    onClick = { onChangeLanguage(lang) }
                                )
                            }
                        }

                        1 -> {
                            StepHeader(
                                eyebrow = tr("SAFE SPACE • NO JUDGMENT"),
                                title = strings.heartCheckInTitle,
                                description = tr("Tell us honestly where you are today. We'll gently shape your journey around your heart — not a rigid exam.")
                            )
                            HeartState.entries.forEach { state ->
                                val localized = SpiritualRegionalTranslations.heartState(state, activeLanguage)
                                SelectionOptionCard(
                                    leading = state.emoji,
                                    title = localized.title,
                                    subtitle = LongFormTranslations.heartSubtitle(state, activeLanguage),
                                    isSelected = selectedHeartState == state,
                                    onClick = { selectedHeartState = state }
                                )
                            }
                        }

                        2 -> {
                            StepHeader(
                                eyebrow = tr("CHOOSE ONE OR MORE"),
                                title = tr("What are you hoping to overcome or build?"),
                                description = tr("Select everything that speaks to you right now.")
                            )
                            ONBOARDING_STRUGGLE_OPTIONS.forEach { option ->
                                val isChecked = option.id in selectedStruggles
                                SelectionOptionCard(
                                    leading = option.emoji,
                                    title = WorshipContentTranslations.struggleTitle(option, activeLanguage),
                                    subtitle = tr(option.subtitleEn),
                                    isSelected = isChecked,
                                    onClick = {
                                        selectedStruggles = if (isChecked) {
                                            selectedStruggles - option.id
                                        } else {
                                            selectedStruggles + option.id
                                        }
                                    }
                                )
                            }
                        }

                        3 -> {
                            StepHeader(
                                eyebrow = tr("AT YOUR OWN PACE"),
                                title = tr("Where are you starting from?"),
                                description = tr("Whether you're exploring Islam for the first time or returning after years away, you belong here.")
                            )
                            ONBOARDING_BASELINE_OPTIONS.forEach { option ->
                                SelectionOptionCard(
                                    leading = if (selectedBaselineId == option.id) "✦" else "○",
                                    title = WorshipContentTranslations.baselineTitle(option, activeLanguage),
                                    subtitle = tr(option.subtitleEn),
                                    isSelected = selectedBaselineId == option.id,
                                    onClick = { selectedBaselineId = option.id }
                                )
                            }
                        }

                        4 -> {
                            StepHeader(
                                eyebrow = tr("SMALL & CONSISTENT"),
                                title = strings.onboardingTimeTitle,
                                description = tr("The most beloved deeds to Allah are small and steady — never burnout.")
                            )
                            commitmentOptions.forEach { (duration, headline, detail) ->
                                SelectionOptionCard(
                                    leading = "⏱",
                                    title = "${tr(duration)} • ${tr(headline)}",
                                    subtitle = tr(detail),
                                    isSelected = selectedCommitment == duration,
                                    onClick = { selectedCommitment = duration }
                                )
                            }
                        }

                        5 -> {
                            PersonalizedPlanStepContent(
                                heartState = effectiveHeartState,
                                plan = planSummary,
                                activeLanguage = activeLanguage,
                                commitment = effectiveCommitment
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (currentStep < TOTAL_ONBOARDING_STEPS - 1) {
                            currentStep++
                        } else {
                            viewModel.completeEmpathyOnboarding(
                                heartState = effectiveHeartState,
                                struggleTags = selectedStruggles,
                                faithBaselineId = effectiveBaseline,
                                commitment = effectiveCommitment
                            ) {
                                navController.navigate("dashboard") {
                                    popUpTo("onboarding") { inclusive = true }
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                    enabled = !isLoading && canAdvance
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (currentStep == TOTAL_ONBOARDING_STEPS - 1) strings.beginMyPath else strings.continueAction,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = if (currentStep == TOTAL_ONBOARDING_STEPS - 1) {
                                    Icons.Default.Check
                                } else {
                                    Icons.AutoMirrored.Filled.ArrowForward
                                },
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }

                if (currentStep == TOTAL_ONBOARDING_STEPS - 1) {
                    TextButton(
                        onClick = {
                            viewModel.completeEmpathyOnboarding(
                                heartState = effectiveHeartState,
                                struggleTags = selectedStruggles,
                                faithBaselineId = effectiveBaseline,
                                commitment = effectiveCommitment
                            ) {
                                navController.navigate("heart_sanctuary/${effectiveHeartState.id}") {
                                    popUpTo("onboarding") { inclusive = true }
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Start with 60s Heart Remedy first",
                            color = PrimaryGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepHeader(
    eyebrow: String,
    title: String,
    description: String
) {
    Column(modifier = Modifier.padding(bottom = 18.dp)) {
        Text(
            text = eyebrow,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = GoldAccent,
                letterSpacing = 1.sp
            )
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            fontFamily = LibreCaslonTextFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 25.sp,
            lineHeight = 31.sp,
            color = DarkText
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = GrayText,
                lineHeight = 21.sp
            )
        )
    }
}

@Composable
private fun SelectionOptionCard(
    leading: String,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) PrimaryGreen else CardWhite
        ),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) GoldAccent.copy(alpha = 0.7f) else DividerLight
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        if (isSelected) Color.White.copy(alpha = 0.16f) else OrangeLight,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = leading,
                    fontSize = 18.sp,
                    color = if (isSelected) Color.White else PrimaryTextAccent
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else DarkText
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (isSelected) Color.White.copy(alpha = 0.85f) else GrayText,
                        lineHeight = 16.sp
                    )
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun PersonalizedPlanStepContent(
    heartState: HeartState,
    plan: PersonalizedPlanSummary,
    activeLanguage: AppLanguage,
    commitment: String
) {
    val localizedHeart = SpiritualRegionalTranslations.heartState(heartState, activeLanguage)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.6f)),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PrimaryGreenDeep, PrimaryGreen, AccentTeal)
                        )
                    )
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(Color.White.copy(alpha = 0.14f), PointedArchShape)
                        .border(1.dp, GoldAccent.copy(alpha = 0.6f), PointedArchShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "PERSONALIZED FOR YOU • $commitment / DAY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = OrangeLight,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = plan.planTitleEn,
                    fontFamily = LibreCaslonTextFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = localizedHeart.empathyMessage,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 19.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }

        Text(
            text = "Your gentle daily steps",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
        )

        plan.steps.forEachIndexed { idx, step ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, DividerLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(LightGreen, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${idx + 1}",
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.titleEn,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                        )
                        Text(
                            text = step.subtitleEn,
                            style = MaterialTheme.typography.bodySmall.copy(color = GrayText)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = OrangeLight
                    ) {
                        Text(
                            text = step.durationLabel,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldAccent
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = OrangeLight.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
        ) {
            Text(
                text = tr("“Ya Allah, I begin this small step seeking peace, understanding, and closeness to You.”"),
                modifier = Modifier.padding(14.dp),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontStyle = FontStyle.Italic,
                    color = PrimaryTextAccent,
                    lineHeight = 19.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}
