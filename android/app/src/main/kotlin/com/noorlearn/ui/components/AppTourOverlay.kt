package com.noorlearn.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noorlearn.ui.theme.BeigeBackground
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.DividerLight
import com.noorlearn.ui.theme.GoldAccent
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.LibreCaslonTextFontFamily
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.PrimaryGreen
import kotlinx.coroutines.delay

enum class TourTargetId {
    GUIDE_BUTTON,
    DAILY_JOURNEY,
    NAV_QURAN,
    QAIDA_CARD,
    HADITH_CARD,
    AI_CHAT_CARD,
    NAV_TOOLS,
    NAV_PROFILE
}

data class AppTourStep(
    val targetId: TourTargetId,
    val badgeLabel: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val quickRoute: String? = null,
    val quickLabel: String? = null
)

val DEFAULT_APP_TOUR_STEPS = listOf(
    AppTourStep(
        targetId = TourTargetId.GUIDE_BUTTON,
        badgeLabel = "Quick Guide",
        title = "Welcome to NoorLearn",
        description = "Your Arabic studio, Qur'an, and study tools live cleanly between Home and the bottom tabs. Tap ? anytime to replay.",
        icon = Icons.Rounded.Lightbulb
    ),
    AppTourStep(
        targetId = TourTargetId.QAIDA_CARD,
        badgeLabel = "Beginners",
        title = "Noorani Qaida Studio",
        description = "Starting from zero? Open all 17 structured lessons with audio, finger letter tracing, letter joining, and quizzes.",
        icon = Icons.Filled.School,
        quickRoute = "qaida",
        quickLabel = "Noorani Qaida"
    ),
    AppTourStep(
        targetId = TourTargetId.AI_CHAT_CARD,
        badgeLabel = "AI Guide",
        title = "Ask Noor AI Anytime",
        description = "Curious about a verse meaning, dua, or Islamic question? Sign in with Google to chat with your AI study tutor.",
        icon = Icons.Filled.AutoAwesome,
        quickRoute = "chatbot",
        quickLabel = "Noor AI"
    ),
    AppTourStep(
        targetId = TourTargetId.HADITH_CARD,
        badgeLabel = "Knowledge",
        title = "Hadith Collection",
        description = "Tap Hadith here to read authentic Sahih sayings with plain English translations and AI study explanations.",
        icon = Icons.Filled.HistoryEdu,
        quickRoute = "hadith_hub",
        quickLabel = "Hadith Collection"
    ),
    AppTourStep(
        targetId = TourTargetId.DAILY_JOURNEY,
        badgeLabel = "Daily Plan",
        title = "Your Daily Journey",
        description = "Keep a steady habit with daily Morning Adhkar, Qur'an reading, Daily Hadith, and Reflections.",
        icon = Icons.Filled.Explore,
        quickRoute = "daily_journey",
        quickLabel = "Daily Journey"
    ),
    AppTourStep(
        targetId = TourTargetId.NAV_QURAN,
        badgeLabel = "Qur'an",
        title = "114 Surahs & 30 Juz Mushaf",
        description = "Open Qur'an anytime from the bottom bar to study all 114 Surahs or read continuously like a printed Mushaf across 30 Juz.",
        icon = Icons.AutoMirrored.Filled.MenuBook,
        quickRoute = "surah_list",
        quickLabel = "Qur'an"
    ),
    AppTourStep(
        targetId = TourTargetId.NAV_TOOLS,
        badgeLabel = "Daily Worship",
        title = "Duas, Qibla & Tasbeeh",
        description = "Everything for daily worship lives right here under Duas+ in the bottom bar — curated Duas, Qibla compass, and digital Tasbeeh.",
        icon = Icons.Filled.Mosque,
        quickRoute = "tools?tab=1",
        quickLabel = "Duas, Qibla & Tasbeeh"
    ),
    AppTourStep(
        targetId = TourTargetId.NAV_PROFILE,
        badgeLabel = "Progress",
        title = "Bookmarks, Backup & Guide",
        description = "Visit Profile to see your study progress, back up your data with Google, or replay this interactive walkthrough.",
        icon = Icons.Filled.Person,
        quickRoute = "profile",
        quickLabel = "Profile"
    )
)

@Stable
class AppTourController {
    private val targetBounds = mutableStateMapOf<TourTargetId, Rect>()
    internal var overlayRootOffset by mutableStateOf(Offset.Zero)

    var isTourVisible by mutableStateOf(false)
        private set

    var currentStepIndex by mutableIntStateOf(0)
        private set

    var isScrollingToTarget by mutableStateOf(false)
        private set

    fun startTour() {
        currentStepIndex = 0
        isScrollingToTarget = false
        isTourVisible = true
    }

    fun dismissTour() {
        isScrollingToTarget = false
        isTourVisible = false
    }

    internal fun setScrollingToTarget(scrolling: Boolean) {
        isScrollingToTarget = scrolling
    }

    fun nextStep(totalSteps: Int): Boolean {
        if (totalSteps <= 0) {
            isTourVisible = false
            return true
        }
        return if (currentStepIndex < totalSteps - 1) {
            currentStepIndex += 1
            false
        } else {
            isTourVisible = false
            true
        }
    }

    fun previousStep() {
        if (currentStepIndex > 0) {
            currentStepIndex -= 1
        }
    }

    internal fun registerTarget(
        id: TourTargetId,
        boundsInRoot: Rect
    ) {
        if (boundsInRoot.width > 0f && boundsInRoot.height > 0f) {
            targetBounds[id] = boundsInRoot
        }
    }

    internal fun getRawTargetBounds(id: TourTargetId): Rect? = targetBounds[id]

    internal fun getTargetRectInOverlay(id: TourTargetId): Rect? {
        val raw = targetBounds[id] ?: return null
        return raw.translate(-overlayRootOffset.x, -overlayRootOffset.y)
    }
}

val LocalAppTourController = compositionLocalOf<AppTourController?> { null }

/**
 * Registers any Composable (Dashboard card or BottomNav tab) as a live spotlight target
 * for the guided first-time user tour.
 */
fun Modifier.tourTarget(
    id: TourTargetId
): Modifier = composed {
    val controller = LocalAppTourController.current
    if (controller == null) {
        this
    } else {
        this.onGloballyPositioned { coords ->
            controller.registerTarget(id, coords.boundsInRoot())
        }
    }
}

internal fun computePaddedTourTargetRect(
    rawTarget: Rect,
    horizontalPadPx: Float,
    verticalPadPx: Float,
    maxWidthPx: Float,
    maxBottomPx: Float
): Rect {
    val left = (rawTarget.left - horizontalPadPx).coerceAtLeast(8f)
    val top = (rawTarget.top - verticalPadPx).coerceAtLeast(8f)
    val right = (rawTarget.right + horizontalPadPx).coerceAtMost((maxWidthPx - 8f).coerceAtLeast(left + 8f))
    val bottom = (rawTarget.bottom + verticalPadPx).coerceAtMost(maxBottomPx.coerceAtLeast(top + 8f))
    return Rect(left = left, top = top, right = right, bottom = bottom)
}

internal fun shouldPlaceTourTooltipAbove(
    targetTop: Float,
    targetBottom: Float,
    topInsetPx: Float,
    bottomInsetPx: Float,
    containerHeightPx: Float
): Boolean {
    val spaceAbove = (targetTop - topInsetPx).coerceAtLeast(0f)
    val spaceBelow = (containerHeightPx - bottomInsetPx - targetBottom).coerceAtLeast(0f)
    return spaceAbove > spaceBelow
}

@Composable
fun AppTourOverlay(
    controller: AppTourController,
    steps: List<AppTourStep> = DEFAULT_APP_TOUR_STEPS,
    onTourFinishedOrSkipped: () -> Unit,
    onJumpToRoute: (String) -> Unit
) {
    val activeIndex = controller.currentStepIndex.coerceIn(0, (steps.size - 1).coerceAtLeast(0))
    val activeStep = steps.getOrNull(activeIndex) ?: steps.first()

    BackHandler(enabled = controller.isTourVisible) {
        if (controller.currentStepIndex > 0) {
            controller.previousStep()
        } else {
            controller.dismissTour()
            onTourFinishedOrSkipped()
        }
    }

    AnimatedVisibility(
        visible = controller.isTourVisible,
        enter = fadeIn(tween(220)),
        exit = fadeOut(tween(180))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    controller.overlayRootOffset = coords.positionInRoot()
                }
                .pointerInput(activeIndex) {
                    detectTapGestures { }
                }
        ) {
            val density = LocalDensity.current
            val screenWidthPx = with(density) { maxWidth.toPx() }
            val screenHeightPx = with(density) { maxHeight.toPx() }
            val isBottomNavTarget = activeStep.targetId == TourTargetId.NAV_QURAN ||
                activeStep.targetId == TourTargetId.NAV_TOOLS ||
                activeStep.targetId == TourTargetId.NAV_PROFILE
            val horizontalPadPx = with(density) { if (isBottomNavTarget) 4.dp.toPx() else 8.dp.toPx() }
            val verticalPadPx = with(density) { if (isBottomNavTarget) 2.dp.toPx() else 8.dp.toPx() }
            val cornerRadiusPx = with(density) { if (isBottomNavTarget) 16.dp.toPx() else 20.dp.toPx() }
            val topInsetPx = with(density) { WindowInsets.statusBars.getTop(this).toFloat() }
            val bottomInsetPx = with(density) { WindowInsets.navigationBars.getBottom(this).toFloat() }

            val fallbackRect = Rect(
                left = screenWidthPx * 0.25f,
                top = screenHeightPx * 0.2f,
                right = screenWidthPx * 0.75f,
                bottom = screenHeightPx * 0.35f
            )
            val measuredTarget = controller.getTargetRectInOverlay(activeStep.targetId)
            val rawTarget = measuredTarget ?: fallbackRect
            val bottomLimitPx = if (isBottomNavTarget) {
                (screenHeightPx - bottomInsetPx - 4f).coerceAtLeast(16f)
            } else {
                screenHeightPx - 8f
            }
            val candidateTarget = computePaddedTourTargetRect(
                rawTarget = rawTarget,
                horizontalPadPx = horizontalPadPx,
                verticalPadPx = verticalPadPx,
                maxWidthPx = screenWidthPx,
                maxBottomPx = bottomLimitPx
            )

            // Hold spotlight transition until any animated scroll on Dashboard finishes so cutout never jumps mid-scroll
            var settledTarget by remember { mutableStateOf(candidateTarget) }
            LaunchedEffect(
                activeStep.targetId,
                controller.isScrollingToTarget,
                candidateTarget
            ) {
                if (!controller.isScrollingToTarget) {
                    delay(32)
                    settledTarget = candidateTarget
                }
            }

            val animatedRect by animateRectAsState(
                targetValue = settledTarget,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                label = "spotlightRect"
            )

            // Scrim with translucent emerald-charcoal tint and BlendMode.Clear spotlight cutout
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            ) {
                drawRect(color = Color(0xFF0A1D18).copy(alpha = 0.78f))
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(animatedRect.left, animatedRect.top),
                    size = Size(animatedRect.width, animatedRect.height),
                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                    blendMode = BlendMode.Clear
                )
                drawRoundRect(
                    color = GoldAccent,
                    topLeft = Offset(animatedRect.left, animatedRect.top),
                    size = Size(animatedRect.width, animatedRect.height),
                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            val placeAbove = shouldPlaceTourTooltipAbove(
                targetTop = settledTarget.top,
                targetBottom = settledTarget.bottom,
                topInsetPx = topInsetPx,
                bottomInsetPx = bottomInsetPx,
                containerHeightPx = screenHeightPx
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                contentAlignment = if (placeAbove) Alignment.TopCenter else Alignment.BottomCenter
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardWhite,
                    border = BorderStroke(1.2.dp, PrimaryGreen.copy(alpha = 0.22f)),
                    shadowElevation = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = LightGreen
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = activeStep.icon,
                                        contentDescription = null,
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${activeStep.badgeLabel} \u2022 ${activeIndex + 1} / ${steps.size}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryGreen
                                    )
                                }
                            }

                            TextButton(
                                onClick = {
                                    controller.dismissTour()
                                    onTourFinishedOrSkipped()
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("Skip Tour", fontSize = 12.sp, color = GrayText, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = activeStep.title,
                            fontFamily = LibreCaslonTextFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = DarkText
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = activeStep.description,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = GrayText
                        )

                        if (activeStep.quickRoute != null && activeStep.quickLabel != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BeigeBackground,
                                border = BorderStroke(1.dp, DividerLight),
                                modifier = Modifier.clickable {
                                    controller.dismissTour()
                                    onTourFinishedOrSkipped()
                                    onJumpToRoute(activeStep.quickRoute)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoStories,
                                        contentDescription = null,
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Open ${activeStep.quickLabel} right now \u2192",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = PrimaryGreen
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Progress dots
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            steps.indices.forEach { idx ->
                                val isCurrent = idx == activeIndex
                                Box(
                                    modifier = Modifier
                                        .height(6.dp)
                                        .width(if (isCurrent) 20.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(if (isCurrent) PrimaryGreen else DividerLight)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (activeIndex > 0) {
                                OutlinedButton(
                                    onClick = { controller.previousStep() },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Back", fontWeight = FontWeight.SemiBold)
                                }
                            } else {
                                Spacer(modifier = Modifier.width(4.dp))
                            }

                            val isLast = activeIndex == steps.lastIndex
                            Button(
                                onClick = {
                                    val completed = controller.nextStep(steps.size)
                                    if (completed) {
                                        onTourFinishedOrSkipped()
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = if (isLast) "Start Learning" else "Next",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = if (isLast) Icons.Rounded.Check else Icons.AutoMirrored.Filled.ArrowForward,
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
}
