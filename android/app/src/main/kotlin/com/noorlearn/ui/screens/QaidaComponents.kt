package com.noorlearn.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.noorlearn.data.local.RegionalContentTranslations
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.model.QaidaChapter
import com.noorlearn.domain.model.QaidaItem
import com.noorlearn.domain.model.QaidaQuizQuestion
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.theme.ArabicFontFamily
import com.noorlearn.ui.theme.BeigeBackground
import com.noorlearn.ui.theme.BorderLight
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.DividerLight
import com.noorlearn.ui.theme.ErrorRed
import com.noorlearn.ui.theme.GoldAccent
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.InfoBlue
import com.noorlearn.ui.theme.LibreCaslonTextFontFamily
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.LightGreenSoft
import com.noorlearn.ui.theme.OrangeAccent
import com.noorlearn.ui.theme.OrangeLight
import com.noorlearn.ui.theme.PointedArchShape
import com.noorlearn.ui.theme.PrimaryGreen
import com.noorlearn.ui.theme.PrimaryGreenDeep
import com.noorlearn.ui.theme.PrimaryTextAccent
import com.noorlearn.ui.theme.SuccessGreen
import com.noorlearn.ui.theme.arabesqueBorder
import com.noorlearn.ui.theme.gridBackground
import com.noorlearn.ui.theme.mosqueSilhouette

@Composable
fun QaidaOverviewHeroCard(
    totalChapters: Int,
    completedCount: Int,
    totalItems: Int,
    continueChapter: QaidaChapter?,
    onContinueClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeTotal = totalChapters.coerceAtLeast(1)
    val progress = (completedCount.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(PrimaryGreenDeep, PrimaryGreen)
                )
            )
            .gridBackground(dotColor = Color.White.copy(alpha = 0.06f))
            .mosqueSilhouette(color = Color.White.copy(alpha = 0.07f))
            .padding(22.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "الْقَاعِدَةُ النُّورَانِيَّة",
                        fontFamily = ArabicFontFamily,
                        fontSize = 14.sp,
                        color = OrangeLight,
                        style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = GoldAccent.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "$completedCount / $totalChapters Mastered",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Master Qur'anic Reading Step by Step",
                fontFamily = LibreCaslonTextFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "All $totalChapters traditional Noorani Qaida chapters ($totalItems interactive cards) with offline letter recordings, Qari recitation audio, and listening quizzes.",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = Color.White.copy(alpha = 0.85f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = OrangeAccent,
                trackColor = Color.White.copy(alpha = 0.2f)
            )

            if (continueChapter != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { onContinueClick(continueChapter.chapterNumber) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = PrimaryGreenDeep
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (completedCount == 0 && continueChapter.chapterNumber == 1) {
                            "Start Lesson 1: ${continueChapter.title}"
                        } else {
                            "Continue Lesson ${continueChapter.chapterNumber}: ${continueChapter.title}"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun QaidaChapterCard(
    chapter: QaidaChapter,
    isCompleted: Boolean,
    isCurrentBookmark: Boolean,
    onOpen: () -> Unit,
    onToggleComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val offlineCount = remember(chapter) { chapter.items.count { it.isOfflineAudio } }
    val remoteCount = remember(chapter) { chapter.items.count { it.isRemoteAudio } }
    val audioBadgeText = when {
        offlineCount == chapter.items.size && offlineCount > 0 -> "Offline MP3"
        remoteCount == chapter.items.size && remoteCount > 0 -> "Qari WBW"
        offlineCount > 0 || remoteCount > 0 -> "Audio + Voice"
        else -> "Arabic Voice"
    }

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(
            width = if (isCompleted || isCurrentBookmark) 1.4.dp else 1.dp,
            color = when {
                isCompleted -> SuccessGreen.copy(alpha = 0.45f)
                isCurrentBookmark -> OrangeAccent.copy(alpha = 0.55f)
                else -> DividerLight
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .arabesqueBorder(
                borderColor = if (isCompleted) SuccessGreen.copy(alpha = 0.1f) else OrangeAccent.copy(alpha = 0.08f)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) PrimaryGreen else LightGreen),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Completed",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Text(
                        text = chapter.chapterNumber.toString().padStart(2, '0'),
                        fontFamily = LibreCaslonTextFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = PrimaryGreen
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                val lang = LocalAppLanguage.current
                val localizedPair = RegionalContentTranslations.translateQaidaChapter(
                    chapterNumber = chapter.chapterNumber,
                    fallbackTitle = chapter.title,
                    fallbackExplanation = chapter.subtitle,
                    language = lang
                )
                Text(
                    text = chapter.arabicTitle,
                    fontFamily = ArabicFontFamily,
                    fontSize = 17.sp,
                    lineHeight = 25.sp,
                    color = PrimaryGreen,
                    style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${chapter.chapterNumber}. ${localizedPair.title}",
                    fontFamily = LibreCaslonTextFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DarkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (chapter.subtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = chapter.subtitle,
                        fontSize = 12.sp,
                        color = GrayText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetaTagChip(
                        text = "${chapter.items.size} cards",
                        backgroundColor = BeigeBackground,
                        contentColor = DarkText
                    )
                    MetaTagChip(
                        text = audioBadgeText,
                        backgroundColor = if (offlineCount > 0) LightGreenSoft else OrangeLight.copy(alpha = 0.55f),
                        contentColor = if (offlineCount > 0) PrimaryGreen else OrangeAccent
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (isCompleted) "Mark incomplete" else "Mark completed",
                    tint = if (isCompleted) SuccessGreen else BorderLight,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun QaidaRuleBannerCard(
    chapter: QaidaChapter,
    modifier: Modifier = Modifier,
    onSpeakRule: ((String, AppLanguage) -> Unit)? = null
) {
    val appLanguage = LocalAppLanguage.current
    val strings = LocalStrings.current
    val localized = RegionalContentTranslations.translateQaidaChapter(
        chapterNumber = chapter.chapterNumber,
        fallbackTitle = chapter.title,
        fallbackExplanation = chapter.ruleExplanation,
        language = appLanguage
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, OrangeAccent.copy(alpha = 0.25f)),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(LightGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.arabicTitle,
                        fontFamily = ArabicFontFamily,
                        fontSize = 18.sp,
                        color = PrimaryGreen,
                        style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl)
                    )
                    Text(
                        text = if (appLanguage != AppLanguage.ENGLISH) "${localized.title} • ${chapter.subtitle}" else chapter.subtitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OrangeAccent
                    )
                }
                if (onSpeakRule != null && localized.body.isNotBlank()) {
                    TextButton(
                        onClick = { onSpeakRule(localized.body, appLanguage) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = strings.hearMeaning,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.listenAction, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = PrimaryGreen)
                    }
                }
            }

            if (localized.body.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = DividerLight)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = localized.body,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = DarkText
                )
            }
        }
    }
}

@Composable
fun QaidaItemTile(
    item: QaidaItem,
    isPlaying: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isPlaying -> LightGreen
            isSelected -> LightGreenSoft
            else -> CardWhite
        },
        label = "tileBg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isPlaying -> PrimaryGreen
            isSelected -> OrangeAccent
            else -> DividerLight
        },
        label = "tileBorder"
    )

    val arabicSize = when {
        item.arabic.length <= 2 -> 34.sp
        item.arabic.length <= 7 -> 26.sp
        item.arabic.length <= 16 -> 22.sp
        else -> 19.sp
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(if (isPlaying || isSelected) 1.8.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPlaying) 4.dp else 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(if (item.arabic.length > 14) 128.dp else 118.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (item.ruleTag.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ruleTagColor(item.ruleTag).copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = item.ruleTag,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ruleTagColor(item.ruleTag),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Play pronunciation",
                        tint = if (isPlaying) PrimaryGreen else GrayText.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp)
                    )
                }

                Text(
                    text = item.arabic,
                    fontFamily = ArabicFontFamily,
                    fontSize = arabicSize,
                    lineHeight = arabicSize * 1.45f,
                    color = if (isPlaying) PrimaryTextAccent else DarkText,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = item.transliteration,
                    fontSize = 11.sp,
                    fontWeight = if (isPlaying || isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isPlaying) PrimaryGreen else GrayText,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun QaidaCoachBar(
    item: QaidaItem,
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = CardWhite,
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, DividerLight),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LightGreen,
                modifier = Modifier
                    .size(54.dp)
                    .clickable(onClick = onOpenDetails)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = item.arabic,
                        fontFamily = ArabicFontFamily,
                        fontSize = if (item.arabic.length <= 4) 26.sp else 18.sp,
                        color = PrimaryGreen,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenDetails)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.transliteration,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = DarkText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.ruleTag.isNotBlank()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        MetaTagChip(
                            text = item.ruleTag,
                            backgroundColor = LightGreenSoft,
                            contentColor = PrimaryGreen
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.pronunciationTip.ifBlank { "Tap Guide for articulation details" },
                    fontSize = 12.sp,
                    color = GrayText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedButton(
                onClick = onOpenDetails,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("Guide", fontSize = 12.sp, color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.width(6.dp))

            Surface(
                onClick = onPlayPause,
                shape = CircleShape,
                color = if (isPlaying) OrangeAccent else PrimaryGreen,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = if (isPlaying) "Stop" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QaidaDetailBottomSheet(
    item: QaidaItem,
    isPlaying: Boolean,
    hasPrev: Boolean,
    hasNext: Boolean,
    ttsMissingArabicVoice: Boolean,
    onDismiss: () -> Unit,
    onPlayNormal: () -> Unit,
    onPlaySlow: () -> Unit,
    onStop: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onInstallArabicVoice: () -> Unit,
    onTraceClick: (() -> Unit)? = null
) {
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
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(144.dp)
                    .shadow(6.dp, PointedArchShape, ambientColor = PrimaryGreen.copy(alpha = 0.14f))
                    .background(LightGreen, shape = PointedArchShape)
                    .border(1.5.dp, OrangeAccent.copy(alpha = 0.35f), PointedArchShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.arabic,
                    fontFamily = ArabicFontFamily,
                    fontSize = when {
                        item.arabic.length <= 2 -> 64.sp
                        item.arabic.length <= 8 -> 42.sp
                        else -> 28.sp
                    },
                    lineHeight = when {
                        item.arabic.length <= 2 -> 80.sp
                        item.arabic.length <= 8 -> 56.sp
                        else -> 38.sp
                    },
                    color = PrimaryGreen,
                    textAlign = TextAlign.Center,
                    style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = item.transliteration,
                fontFamily = LibreCaslonTextFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (item.ruleTag.isNotBlank()) {
                    MetaTagChip(
                        text = item.ruleTag,
                        backgroundColor = LightGreen,
                        contentColor = PrimaryGreen
                    )
                }
                val sourceLabel = when {
                    item.isOfflineAudio -> "Offline MIT Recording"
                    item.isRemoteAudio -> "Quran.com Qari Audio"
                    else -> "Arabic Voice Synthesis"
                }
                MetaTagChip(
                    text = sourceLabel,
                    backgroundColor = BeigeBackground,
                    contentColor = GrayText
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                color = BeigeBackground,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Articulation Point (Makhraj) & Tajweed Rule",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.pronunciationTip,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = DarkText
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPlaySlow,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.9f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SlowMotionVideo,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Slow 0.75x", color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = if (isPlaying) onStop else onPlayNormal,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPlaying) OrangeAccent else PrimaryGreen
                    ),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPlaying) "Stop Audio" else "Listen",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (onTraceClick != null && item.arabic.length <= 5) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onTraceClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PrimaryGreen.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Practice Tracing This Shape", color = PrimaryGreen, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }

            if (ttsMissingArabicVoice && !item.hasRecordedAudio) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onInstallArabicVoice,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Download Arabic TTS Voice Pack", color = PrimaryGreen, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = onPrev,
                    enabled = hasPrev,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Previous")
                }

                OutlinedButton(
                    onClick = onNext,
                    enabled = hasNext,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Next Card")
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun QaidaQuizModal(
    chapter: QaidaChapter,
    questions: List<QaidaQuizQuestion>,
    playingItemId: String?,
    onPlayAudio: (QaidaItem, Float) -> Unit,
    onRetryQuiz: () -> Unit,
    onQuizFinished: (score: Int, total: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var currentIndex by remember(questions) { mutableIntStateOf(0) }
    var selectedOptionId by remember(questions) { mutableStateOf<String?>(null) }
    var score by remember(questions) { mutableIntStateOf(0) }
    var finished by remember(questions) { mutableStateOf(false) }

    val activeQuestion = questions.getOrNull(currentIndex)

    LaunchedEffect(activeQuestion?.target?.id, finished) {
        if (!finished && activeQuestion != null) {
            onPlayAudio(activeQuestion.target, 1.0f)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = CardWhite,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Lesson ${chapter.chapterNumber} Listening Quiz",
                            fontFamily = LibreCaslonTextFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = DarkText
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close quiz", tint = GrayText)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (finished || activeQuestion == null) {
                    val passed = questions.isNotEmpty() && score * 5 >= questions.size * 3
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (passed) LightGreen else BeigeBackground)
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$score / ${questions.size}",
                                fontFamily = LibreCaslonTextFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                color = if (passed) PrimaryGreen else DarkText
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (passed) "MashaAllah! Lesson Completed" else "Good Effort — Practice Again",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = DarkText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (passed) {
                                    "You recognized ${score} out of ${questions.size} Arabic pronunciations cleanly."
                                } else {
                                    "Score at least 60% to automatically mark Lesson ${chapter.chapterNumber} complete."
                                },
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                color = GrayText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRetryQuiz,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Retry")
                        }
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Question ${currentIndex + 1} of ${questions.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GrayText
                        )
                        MetaTagChip(
                            text = "Score: $score",
                            backgroundColor = LightGreen,
                            contentColor = PrimaryGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PrimaryGreen,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Listen carefully and pick the matching Arabic card",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onPlayAudio(activeQuestion.target, 1.0f) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = PrimaryGreen
                                    )
                                ) {
                                    val active = playingItemId == activeQuestion.target.id
                                    Icon(
                                        imageVector = if (active) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (active) "Playing..." else "Replay", fontWeight = FontWeight.Bold)
                                }

                                OutlinedButton(
                                    onClick = { onPlayAudio(activeQuestion.target, 0.75f) },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SlowMotionVideo,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("0.75x")
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            activeQuestion.options.chunked(2).forEach { rowOptions ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    rowOptions.forEach { option ->
                                        val isAnswered = selectedOptionId != null
                                        val isChosen = selectedOptionId == option.id
                                        val isCorrect = option.id == activeQuestion.target.id

                                        val optionBg = when {
                                            !isAnswered -> BeigeBackground
                                            isCorrect -> SuccessGreen.copy(alpha = 0.14f)
                                            isChosen -> ErrorRed.copy(alpha = 0.14f)
                                            else -> BeigeBackground.copy(alpha = 0.6f)
                                        }
                                        val optionBorder = when {
                                            !isAnswered -> DividerLight
                                            isCorrect -> SuccessGreen
                                            isChosen -> ErrorRed
                                            else -> DividerLight
                                        }

                                        Card(
                                            onClick = {
                                                if (!isAnswered) {
                                                    selectedOptionId = option.id
                                                    if (isCorrect) score += 1
                                                }
                                            },
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = optionBg),
                                            border = BorderStroke(1.5.dp, optionBorder),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(92.dp)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = option.arabic,
                                                    fontFamily = ArabicFontFamily,
                                                    fontSize = if (option.arabic.length <= 6) 28.sp else 20.sp,
                                                    color = DarkText,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl)
                                                )
                                                if (isAnswered) {
                                                    Text(
                                                        text = option.transliteration,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (isCorrect) SuccessGreen else if (isChosen) ErrorRed else GrayText,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (selectedOptionId != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                val nextIdx = currentIndex + 1
                                if (nextIdx < questions.size) {
                                    currentIndex = nextIdx
                                    selectedOptionId = null
                                } else {
                                    finished = true
                                    onQuizFinished(score, questions.size)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (currentIndex + 1 < questions.size) "Next Question" else "See Results",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = GrayText,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Tap the Arabic card matching what you heard",
                                fontSize = 12.sp,
                                color = GrayText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaTagChip(
    text: String,
    backgroundColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = backgroundColor
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

private fun ruleTagColor(ruleTag: String): Color {
    val lower = ruleTag.lowercase()
    return when {
        "heavy" in lower || "qalqalah" in lower -> OrangeAccent
        "madd" in lower || "waqf" in lower || "stop" in lower -> InfoBlue
        "ghunnah" in lower || "ikhfa" in lower || "idgham" in lower || "iqlab" in lower -> PrimaryGreen
        else -> GrayText
    }
}
