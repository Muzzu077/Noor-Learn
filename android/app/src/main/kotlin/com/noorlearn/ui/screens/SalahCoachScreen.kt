package com.noorlearn.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.noorlearn.data.local.LongFormTranslations
import com.noorlearn.data.local.SALAH_TWO_RAKAH_STEPS
import com.noorlearn.data.local.WUDU_STEPS
import com.noorlearn.data.local.WorshipContentTranslations
import com.noorlearn.data.local.WorshipStep
import com.noorlearn.data.local.salahEncouragementFor
import com.noorlearn.ui.components.LanguageQuickChip
import com.noorlearn.ui.components.LanguageSelectionDialog
import com.noorlearn.ui.components.rememberRegionalSpeechController
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.theme.ArabicFontFamily
import com.noorlearn.ui.theme.BeigeBackground
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.DividerLight
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.LibreCaslonTextFontFamily
import com.noorlearn.ui.theme.OrangeLight
import com.noorlearn.ui.theme.TwilightBright
import com.noorlearn.ui.theme.TwilightDeep
import com.noorlearn.ui.theme.TwilightInk
import com.noorlearn.ui.theme.TwilightIndigo
import com.noorlearn.ui.theme.TwilightSoft
import com.noorlearn.ui.theme.gridBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalahCoachScreen(
    navController: NavController,
    initialTab: Int = 0
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val appLanguage = LocalAppLanguage.current
    val strings = LocalStrings.current
    val speechController = rememberRegionalSpeechController()

    if (showLanguageDialog) {
        LanguageSelectionDialog(onDismiss = { showLanguageDialog = false })
    }

    val steps = if (selectedTab == 0) WUDU_STEPS else SALAH_TWO_RAKAH_STEPS

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BeigeBackground)
            .gridBackground(dotColor = TwilightIndigo.copy(alpha = 0.04f))
    ) {
        // Rich Dawn Twilight Indigo Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(TwilightDeep, TwilightIndigo, TwilightBright)
                    ),
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                .padding(start = 12.dp, end = 16.dp, top = 16.dp, bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.salahCoachTitle,
                        fontFamily = LibreCaslonTextFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = tr("Gentle, zero-shame step-by-step guide"),
                        fontSize = 12.sp,
                        color = OrangeLight.copy(alpha = 0.9f)
                    )
                }
                LanguageQuickChip(onClick = { showLanguageDialog = true })
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Equal-width pill tabs
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        Triple(0, "Wudu (7 Steps)", Icons.Filled.WaterDrop),
                        Triple(1, "2-Rakah Salah", Icons.Filled.SelfImprovement)
                    )
                    tabs.forEach { (idx, label, icon) ->
                        val active = selectedTab == idx
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color.White else Color.Transparent)
                                .clickable {
                                    speechController.stop()
                                    selectedTab = idx
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (active) TwilightIndigo else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tr(label),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) TwilightDeep else Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = TwilightSoft,
                    border = BorderStroke(1.dp, TwilightIndigo.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = salahEncouragementFor(appLanguage),
                        modifier = Modifier.padding(14.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TwilightInk,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 19.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            items(steps, key = { "${selectedTab}_${it.stepNumber}" }) { step ->
                val localizedTitle = if (selectedTab == 0) {
                    WorshipContentTranslations.wuduTitle(step.stepNumber, step.titleEn, appLanguage)
                } else {
                    WorshipContentTranslations.salahTitle(step.stepNumber, step.titleEn, appLanguage)
                }
                val localizedInstruction = if (selectedTab == 0) {
                    LongFormTranslations.wuduInstruction(step.stepNumber, step.instructionEn, appLanguage)
                } else {
                    LongFormTranslations.salahInstruction(step.stepNumber, step.instructionEn, appLanguage)
                }
                val localizedMeaning = if (selectedTab == 0) {
                    LongFormTranslations.wuduMeaning(step.stepNumber, step.meaningEn, appLanguage)
                } else {
                    LongFormTranslations.salahMeaning(step.stepNumber, step.meaningEn, appLanguage)
                }
                WorshipStepCard(
                    step = step,
                    displayTitle = localizedTitle,
                    displayInstruction = localizedInstruction,
                    displayMeaning = localizedMeaning,
                    pronounceLabel = strings.pronounceArabic,
                    hearMeaningLabel = strings.hearMeaning,
                    onSpeakArabic = {
                        speechController.speakArabicWord(
                            key = "salah_ar_${selectedTab}_${step.stepNumber}",
                            fullVowelArabic = step.arabic,
                            speed = 0.85f
                        )
                    },
                    onSpeakMeaning = {
                        speechController.speakTranslation(
                            key = "salah_tr_${selectedTab}_${step.stepNumber}",
                            text = "$localizedTitle. ${localizedMeaning.ifBlank { localizedInstruction }}",
                            language = appLanguage
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun WorshipStepCard(
    step: WorshipStep,
    displayTitle: String,
    displayInstruction: String,
    displayMeaning: String,
    pronounceLabel: String,
    hearMeaningLabel: String,
    onSpeakArabic: () -> Unit,
    onSpeakMeaning: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, DividerLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(
                            Brush.linearGradient(listOf(TwilightIndigo, TwilightBright)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${step.stepNumber}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Text(
                    text = displayTitle,
                    fontFamily = LibreCaslonTextFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = TwilightInk,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = displayInstruction,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = DarkText,
                    lineHeight = 19.sp
                )
            )

            if (step.arabic.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = TwilightSoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = step.arabic,
                            fontFamily = ArabicFontFamily,
                            fontSize = 22.sp,
                            lineHeight = 36.sp,
                            color = TwilightInk,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (step.transliteration.isNotBlank()) {
                            Text(
                                text = step.transliteration,
                                fontStyle = FontStyle.Italic,
                                fontSize = 12.5.sp,
                                color = TwilightIndigo
                            )
                        }
                        if (displayMeaning.isNotBlank()) {
                            Text(
                                text = displayMeaning,
                                fontSize = 12.sp,
                                color = GrayText
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = onSpeakArabic,
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = CardWhite,
                                    contentColor = TwilightInk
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
                                onClick = onSpeakMeaning,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text(hearMeaningLabel, fontSize = 11.5.sp, color = TwilightIndigo, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            if (step.tipEn.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = OrangeLight.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = "💡 ${step.tipEn}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        fontSize = 11.5.sp,
                        color = DarkText,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}
