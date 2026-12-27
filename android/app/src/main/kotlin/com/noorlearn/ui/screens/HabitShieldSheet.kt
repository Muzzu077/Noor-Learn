package com.noorlearn.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noorlearn.ui.components.rememberRegionalSpeechController
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.theme.AmberWarm
import com.noorlearn.ui.theme.ArabicFontFamily
import com.noorlearn.ui.theme.OrangeLight
import com.noorlearn.ui.theme.RoyalPlumDeep
import com.noorlearn.ui.theme.SuccessGreen
import com.noorlearn.ui.theme.TwilightDeep
import com.noorlearn.ui.theme.TwilightIndigo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UrgentHeartResetSheet(
    onDismiss: () -> Unit,
    onOpenSanctuary: () -> Unit,
    onTawbahFreshStart: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptic = LocalHapticFeedback.current
    val speechController = rememberRegionalSpeechController()
    var istighfarCount by remember { mutableIntStateOf(0) }
    val target = 10
    val progress by animateFloatAsState(
        targetValue = (istighfarCount.toFloat() / target.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(220),
        label = "sos_ring_progress"
    )

    ModalBottomSheet(
        onDismissRequest = {
            speechController.stop()
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = TwilightDeep,
        contentColor = Color.White,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(TwilightDeep, RoyalPlumDeep)))
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = AmberWarm, modifier = Modifier.size(22.dp))
                    Text(
                        text = tr("60-Second Heart Reset"),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                }
                IconButton(onClick = {
                    speechController.stop()
                    onDismiss()
                }) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.8f))
                }
            }

            Text(
                text = tr("Pause right here. Cravings, anger, and dark thoughts peak like a wave and pass. Let's ride out the next 60 seconds together."),
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.84f),
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ",
                        fontFamily = ArabicFontFamily,
                        fontSize = 22.sp,
                        color = OrangeLight,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "A'udhu billahi minash-shaytanir-rajim",
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable {
                                speechController.speakArabicWord(
                                    key = "sos_audhu",
                                    fullVowelArabic = "أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ",
                                    speed = 0.85f
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = OrangeLight, modifier = Modifier.size(15.dp))
                        Text(tr("Play Refuge"), fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // 10-tap calm Istighfar ring
            Box(
                modifier = Modifier
                    .size(146.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (istighfarCount < target) {
                            istighfarCount++
                            haptic.performHapticFeedback(
                                if (istighfarCount == target) HapticFeedbackType.LongPress
                                else HapticFeedbackType.TextHandleMove
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 8.dp.toPx()
                    drawArc(
                        color = Color.White.copy(alpha = 0.16f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = if (istighfarCount >= target) SuccessGreen else AmberWarm,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (istighfarCount >= target) "✓" else "$istighfarCount / $target",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = tr(if (istighfarCount >= target) "Heart calmer" else "Tap: Astaghfirullah"),
                        fontSize = 10.5.sp,
                        color = OrangeLight
                    )
                }
            }

            // Physical grounding checklist
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(tr("Right now, break the loop:"), fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = OrangeLight)
                    Text(tr("• Stand up or change rooms immediately"), fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
                    Text(tr("• Drink a glass of cool water or wash your face"), fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
                    Text(tr("• Remember: feeling tempted is not sinning"), fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onTawbahFreshStart()
                        onDismiss()
                    },
                    border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(tr("Tawbah Reset"), color = OrangeLight, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = {
                        onDismiss()
                        onOpenSanctuary()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TwilightIndigo),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(tr("Open Sanctuary"), color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
