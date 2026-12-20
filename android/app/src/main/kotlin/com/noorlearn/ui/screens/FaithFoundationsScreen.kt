package com.noorlearn.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.noorlearn.data.local.FAITH_FOUNDATION_TOPICS
import com.noorlearn.data.local.FoundationTopic
import com.noorlearn.data.local.HEALING_NAMES_OF_ALLAH
import com.noorlearn.data.local.HealingNameOfAllah
import com.noorlearn.data.local.HeartState
import com.noorlearn.data.local.LongFormTranslations
import com.noorlearn.data.local.SpiritualRegionalTranslations
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.ui.components.LanguageQuickChip
import com.noorlearn.ui.components.LanguageSelectionDialog
import com.noorlearn.ui.components.rememberRegionalSpeechController
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.navigation.navigateToBottomTab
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
import com.noorlearn.ui.theme.OrangeLight
import com.noorlearn.ui.theme.PointedArchShape
import com.noorlearn.ui.theme.PrimaryGreen
import com.noorlearn.ui.theme.PrimaryGreenDeep
import com.noorlearn.ui.theme.PrimaryTextAccent
import com.noorlearn.ui.theme.UrduFontFamily
import com.noorlearn.ui.theme.gridBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaithFoundationsScreen(
    navController: NavController,
    initialTab: Int = 0
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var expandedTopicId by remember { mutableStateOf<String?>(FAITH_FOUNDATION_TOPICS.first().id) }
    var selectedNameFilter by remember { mutableStateOf("ALL") }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val appLanguage = LocalAppLanguage.current
    val strings = LocalStrings.current
    val speechController = rememberRegionalSpeechController()
    val translationFontFamily = if (appLanguage == AppLanguage.URDU) UrduFontFamily else MaterialTheme.typography.bodyMedium.fontFamily

    if (showLanguageDialog) {
        LanguageSelectionDialog(onDismiss = { showLanguageDialog = false })
    }

    val filteredNames = remember(selectedNameFilter) {
        if (selectedNameFilter == "ALL") HEALING_NAMES_OF_ALLAH
        else HEALING_NAMES_OF_ALLAH.filter { it.heartTag == selectedNameFilter }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.foundationsTitle,
                        fontFamily = LibreCaslonTextFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen,
                        fontSize = 19.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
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
                        modifier = Modifier.padding(end = 10.dp)
                    )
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
        ) {
            // Equal-width Pill Tab Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                shape = RoundedCornerShape(14.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, DividerLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(strings.whyIslamTab, strings.healingNamesTab).forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) PrimaryGreen else Color.Transparent)
                                .clickable {
                                    speechController.stop()
                                    selectedTab = idx
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else GrayText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(FAITH_FOUNDATION_TOPICS, key = { it.id }) { topic ->
                        val localized = SpiritualRegionalTranslations.foundationTopic(topic, appLanguage)
                        FoundationTopicCard(
                            topic = topic,
                            localizedTitle = localized.title,
                            localizedSummary = localized.summary,
                            localizedTakeaway = localized.takeaway,
                            isExpanded = expandedTopicId == topic.id,
                            hearMeaningLabel = strings.hearMeaning,
                            pronounceLabel = strings.pronounceArabic,
                            translationFontFamily = translationFontFamily,
                            onToggle = {
                                expandedTopicId = if (expandedTopicId == topic.id) null else topic.id
                            },
                            onSpeakAyah = {
                                speechController.speakArabicWord(
                                    key = "found_ar_${topic.id}",
                                    fullVowelArabic = topic.ayahArabic,
                                    speed = 0.85f
                                )
                            },
                            onSpeakSummary = {
                                speechController.speakTranslation(
                                    key = "found_tr_${topic.id}",
                                    text = "${localized.title}. ${localized.summary}. ${localized.takeaway}",
                                    language = appLanguage
                                )
                            },
                            onNextAction = {
                                val route = topic.nextRoute
                                if (route == "daily_journey" || route.startsWith("tools") || route == "surah_list") {
                                    navController.navigateToBottomTab(route)
                                } else {
                                    navController.navigate(route)
                                }
                            }
                        )
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Heart-need Filter Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val filters = listOf(
                            "ALL" to "All 12",
                            HeartState.STRESSED.id to "Stressed",
                            HeartState.LOW_SPIRIT.id to "Heavy / Sad",
                            HeartState.FIGHTING_HABITS.id to "Guilt & Habits",
                            HeartState.DISTANT.id to "Distant",
                            HeartState.SEEKING_WHY.id to "Guidance"
                        )
                        filters.forEach { (key, label) ->
                            val selected = selectedNameFilter == key
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) PrimaryGreen else CardWhite,
                                border = BorderStroke(1.dp, if (selected) PrimaryGreen else DividerLight),
                                modifier = Modifier.clickable { selectedNameFilter = key }
                            ) {
                                Text(
                                    text = tr(label),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Color.White else DarkText
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredNames, key = { it.id }) { name ->
                            val localized = SpiritualRegionalTranslations.healingName(name, appLanguage)
                            HealingNameCard(
                                name = name,
                                localizedMeaning = localized.meaning,
                                localizedWhenToCall = localized.whenToCall,
                                hearMeaningLabel = strings.hearMeaning,
                                translationFontFamily = translationFontFamily,
                                onSpeakArabic = {
                                    speechController.speakArabicWord(
                                        key = "name_ar_${name.id}",
                                        fullVowelArabic = name.arabic,
                                        speed = 0.85f
                                    )
                                },
                                onSpeakMeaning = {
                                    speechController.speakTranslation(
                                        key = "name_tr_${name.id}",
                                        text = "${localized.meaning}. ${localized.whenToCall}",
                                        language = appLanguage
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FoundationTopicCard(
    topic: FoundationTopic,
    localizedTitle: String,
    localizedSummary: String,
    localizedTakeaway: String,
    isExpanded: Boolean,
    hearMeaningLabel: String,
    pronounceLabel: String,
    translationFontFamily: androidx.compose.ui.text.font.FontFamily?,
    onToggle: () -> Unit,
    onSpeakAyah: () -> Unit,
    onSpeakSummary: () -> Unit,
    onNextAction: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(
            width = if (isExpanded) 1.2.dp else 1.dp,
            color = if (isExpanded) GoldAccent.copy(alpha = 0.55f) else DividerLight
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExpanded) 2.dp else 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = OrangeLight
                ) {
                    Text(
                        text = "${topic.badgeEn} • ${topic.readTimeEn}",
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldAccent
                    )
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = GrayText
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = localizedTitle,
                fontFamily = if (translationFontFamily == UrduFontFamily) UrduFontFamily else LibreCaslonTextFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 25.sp,
                color = PrimaryTextAccent
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = localizedSummary,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = translationFontFamily,
                    color = GrayText,
                    lineHeight = 19.sp
                )
            )

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(top = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = LightGreen
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = topic.ayahArabic,
                                fontFamily = ArabicFontFamily,
                                fontSize = 23.sp,
                                lineHeight = 38.sp,
                                color = PrimaryTextAccent,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "“${topic.ayahTranslationEn}” — ${topic.ayahReference}",
                                fontSize = 12.sp,
                                color = DarkText,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(
                                    onClick = onSpeakAyah,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = CardWhite,
                                        contentColor = PrimaryTextAccent
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(pronounceLabel, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                                OutlinedButton(
                                    onClick = onSpeakSummary,
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(hearMeaningLabel, fontSize = 11.5.sp, color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    val cardLang = LocalAppLanguage.current
                    topic.cards.forEachIndexed { idx, card ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = LongFormTranslations.foundationCardHeading(topic.id, idx, card.headingEn, cardLang),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = DarkText
                            )
                            Text(
                                text = LongFormTranslations.foundationCardBody(topic.id, idx, card.bodyEn, cardLang),
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = GrayText
                            )
                        }
                        HorizontalDivider(color = DividerLight.copy(alpha = 0.7f))
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = OrangeLight.copy(alpha = 0.75f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = tr("TODAY'S TINY TAKEAWAY"),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldAccent,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = localizedTakeaway,
                                fontSize = 13.sp,
                                fontFamily = translationFontFamily,
                                fontWeight = FontWeight.Medium,
                                color = PrimaryTextAccent,
                                lineHeight = 19.sp
                            )
                        }
                    }

                    Button(
                        onClick = onNextAction,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(topic.nextLabelEn, color = Color.White, fontWeight = FontWeight.Bold)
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

@Composable
private fun HealingNameCard(
    name: HealingNameOfAllah,
    localizedMeaning: String,
    localizedWhenToCall: String,
    hearMeaningLabel: String,
    translationFontFamily: androidx.compose.ui.text.font.FontFamily?,
    onSpeakArabic: () -> Unit,
    onSpeakMeaning: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardIvory),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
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
                    .size(72.dp)
                    .background(LightGreen, PointedArchShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.arabic,
                    fontFamily = ArabicFontFamily,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryTextAccent,
                    textAlign = TextAlign.Center
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = name.transliteration,
                    fontFamily = LibreCaslonTextFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = PrimaryGreen
                )
                Text(
                    text = localizedMeaning,
                    fontSize = 13.5.sp,
                    fontFamily = translationFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )
                Text(
                    text = localizedWhenToCall,
                    fontSize = 12.sp,
                    fontFamily = translationFontFamily,
                    color = GrayText,
                    lineHeight = 17.sp
                )
                Text(
                    text = "🔊 $hearMeaningLabel",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryGreen,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .clickable(onClick = onSpeakMeaning)
                )
            }
            FilledTonalIconButton(
                onClick = onSpeakArabic,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = LightGreen,
                    contentColor = PrimaryGreen
                ),
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Pronounce ${name.transliteration}",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
