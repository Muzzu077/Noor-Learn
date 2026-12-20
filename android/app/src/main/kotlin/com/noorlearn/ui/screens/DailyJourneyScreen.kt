package com.noorlearn.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.navigation.NavController
import com.noorlearn.data.local.HABIT_SHIELD_OPTIONS
import com.noorlearn.data.local.WorshipContentTranslations
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.navigation.navigateToBottomTab
import com.noorlearn.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyJourneyScreen(
    navController: NavController,
    viewModel: DailyJourneyViewModel = hiltViewModel()
) {
    val streakCount by viewModel.streakCount.collectAsState()
    val noorPoints by viewModel.noorPoints.collectAsState()
    val completedTasks by viewModel.completedTasks.collectAsState()
    val gentlePauseEnabled by viewModel.gentlePauseEnabled.collectAsState()
    val activeHabitIds by viewModel.activeHabitIds.collectAsState()
    val habitCleanDays by viewModel.habitCleanDays.collectAsState()
    val appLanguage = LocalAppLanguage.current
    val strings = LocalStrings.current
    var showSosSheet by remember { mutableStateOf(false) }

    if (showSosSheet) {
        UrgentHeartResetSheet(
            onDismiss = { showSosSheet = false },
            onOpenSanctuary = { navController.navigate("heart_sanctuary/FIGHTING_HABITS") },
            onTawbahFreshStart = { viewModel.tawbahFreshStart() }
        )
    }

    // Task state computation
    val taskStates = remember(completedTasks) {
        val states = mutableMapOf<String, String>() // "completed", "current", "locked"
        var foundCurrent = false

        viewModel.tasks.forEach { task ->
            if (completedTasks.contains(task.id)) {
                states[task.id] = "completed"
            } else if (!foundCurrent) {
                states[task.id] = "current"
                foundCurrent = true
            } else {
                states[task.id] = "locked"
            }
        }
        states
    }

    var selectedTask by remember { mutableStateOf<JourneyTask?>(null) }
    val completedCount = completedTasks.size
    val progressPercent = if (viewModel.tasks.isEmpty()) 0 else (completedCount * 100 / viewModel.tasks.size)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(strings.navJourney, fontWeight = FontWeight.Bold, color = Color.White, fontFamily = LibreCaslonTextFontFamily)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = TwilightDeep,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = BeigeBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BeigeBackground)
                .gridBackground(dotColor = TwilightIndigo.copy(alpha = 0.04f))
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Jewel-toned Sanctuary Header (Twilight Indigo -> Emerald Aurora)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(TwilightDeep, TwilightIndigo, PrimaryGreen)
                            ),
                            shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                        )
                        .mosqueSilhouette(color = Color.White.copy(alpha = 0.05f))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr("Sanctuary & Rhythm"), style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
                            Text(
                                tr(
                                    if (gentlePauseEnabled) "Gentle Pause active • zero streak pressure"
                                    else "$progressPercent% completed today"
                                ),
                                style = MaterialTheme.typography.bodyMedium.copy(color = OrangeLight.copy(alpha = 0.9f))
                            )
                        }

                        // Streak badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("🔥", fontSize = 16.sp)
                            Text(tr("$streakCount Days"), style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Stats Dashboard Bar
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .shadow(4.dp, RoundedCornerShape(18.dp), ambientColor = Color.Black.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, DividerLight)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("$noorPoints", style = MaterialTheme.typography.titleLarge.copy(color = PrimaryGreen, fontWeight = FontWeight.Bold))
                            Text(tr("NOOR XP"), style = MaterialTheme.typography.labelSmall.copy(color = GrayText))
                        }
                        Box(modifier = Modifier.height(30.dp).width(1.dp).background(DividerLight))
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("$habitCleanDays", style = MaterialTheme.typography.titleLarge.copy(color = TwilightIndigo, fontWeight = FontWeight.Bold))
                            Text(tr("CLEAN DAYS"), style = MaterialTheme.typography.labelSmall.copy(color = GrayText))
                        }
                        Box(modifier = Modifier.height(30.dp).width(1.dp).background(DividerLight))
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("$completedCount/${viewModel.tasks.size}", style = MaterialTheme.typography.titleLarge.copy(color = AmberWarm, fontWeight = FontWeight.Bold))
                            Text(tr("TODAY"), style = MaterialTheme.typography.labelSmall.copy(color = GrayText))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ─── URGENT 60s HEART RESET (SOS for urges / anger / waswasah) ───
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .clickable { showSosSheet = true },
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.55f)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(TwilightDeep, RoyalPlumDeep)))
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(AmberWarm.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = OrangeLight, modifier = Modifier.size(25.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.sosResetTitle, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.5.sp)
                            Text(
                                tr("Craving, bad thoughts or anger? Pause for 10 calm Istighfar."),
                                color = Color.White.copy(alpha = 0.82f),
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = OrangeLight)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ─── QUICK SANCTUARY DOORS (Salah Coach & Why Islam) ───
                Row(
                    modifier = Modifier.fillMaxWidth(0.92f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { navController.navigate("salah_coach") },
                        shape = RoundedCornerShape(18.dp),
                        color = TwilightSoft,
                        border = BorderStroke(1.dp, TwilightIndigo.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = TwilightIndigo, modifier = Modifier.size(22.dp))
                            Text(strings.salahCoachTitle, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = TwilightInk)
                            Text(tr("Wudu & 2-Rakah guide"), fontSize = 11.sp, color = GrayText)
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { navController.navigate("faith_foundations") },
                        shape = RoundedCornerShape(18.dp),
                        color = AmberSoft,
                        border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Favorite, contentDescription = null, tint = AmberWarm, modifier = Modifier.size(22.dp))
                            Text(strings.foundationsTitle, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = AmberInk)
                            Text(tr("Purpose & 12 Names"), fontSize = 11.sp, color = GrayText)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ─── CLEAN-HEART HABIT SHIELD (Zero-shame replacement tracker) ───
                Card(
                    modifier = Modifier.fillMaxWidth(0.92f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmBlush),
                    border = BorderStroke(1.dp, SunsetCoral.copy(alpha = 0.28f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(strings.habitShieldTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = SunsetInk)
                                Text(tr("Tap up to 3 gentle focus areas"), fontSize = 11.5.sp, color = GrayText)
                            }
                            TextButton(onClick = { viewModel.tawbahFreshStart() }) {
                                Text(tr("Tawbah Reset"), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = SunsetCoral)
                            }
                        }
                        HABIT_SHIELD_OPTIONS.forEach { habit ->
                            val active = habit.id in activeHabitIds
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleActiveHabit(habit.id) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) CardWhite else SunsetSoft.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, if (active) SunsetCoral.copy(alpha = 0.55f) else DividerLight)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(habit.emoji, fontSize = 16.sp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(WorshipContentTranslations.habitTitle(habit, appLanguage), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = DarkText)
                                        Text(WorshipContentTranslations.habitReplacement(habit, appLanguage), fontSize = 11.sp, color = GrayText)
                                    }
                                    if (active) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SunsetCoral, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ─── GENTLE PAUSE (Excused / Zero-Guilt Day) ───
                Surface(
                    modifier = Modifier.fillMaxWidth(0.92f),
                    shape = RoundedCornerShape(16.dp),
                    color = RoyalPlumSoft,
                    border = BorderStroke(1.dp, RoyalPlum.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr("Gentle Pause (Excused Day)"), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = RoyalPlumInk)
                            Text(tr("Rest guilt-free during illness, travel or cycles."), fontSize = 11.sp, color = GrayText)
                        }
                        Switch(
                            checked = gentlePauseEnabled,
                            onCheckedChange = { viewModel.setGentlePause(it) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = tr("TODAY'S PATH OF LIGHT"),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = GrayText,
                        letterSpacing = 1.sp
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Gamified Staggered Timeline Path
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    viewModel.tasks.forEachIndexed { index, task ->
                        val state = taskStates[task.id] ?: "locked"
                        val isLast = index == viewModel.tasks.size - 1

                        // Horizontal offsets for Duolingo path layout
                        val xOffset = when (index % 4) {
                            0 -> (-45).dp
                            1 -> 0.dp
                            2 -> 45.dp
                            else -> 0.dp
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            // Circular Staggered Node
                            Box(modifier = Modifier.offset(x = xOffset)) {
                                PathStepNode(
                                    task = task,
                                    state = state,
                                    onClick = {
                                        selectedTask = task
                                    }
                                )
                            }

                            // Wavy connection lines centered in full-width parent
                            if (!isLast) {
                                val nextIndex = index + 1
                                val nextXOffset = when (nextIndex % 4) {
                                    0 -> (-45).dp
                                    1 -> 0.dp
                                    2 -> 45.dp
                                    else -> 0.dp
                                }
                                PathStepConnector(
                                    isCompleted = state == "completed",
                                    currentOffset = xOffset,
                                    nextOffset = nextXOffset
                                )
                            }
                        }
                    }

                    // Finale Goal Trophy
                    val allCompleted = completedCount == viewModel.tasks.size
                    PathTrophyNode(isCompleted = allCompleted)
                }

                Spacer(modifier = Modifier.height(120.dp)) // padding for the details overlay card
            }

            // Floating Detail Popup (Duolingo style)
            AnimatedVisibility(
                visible = selectedTask != null,
                enter = androidx.compose.animation.slideInVertically(initialOffsetY = { it }) + androidx.compose.animation.fadeIn(),
                exit = androidx.compose.animation.slideOutVertically(targetOffsetY = { it }) + androidx.compose.animation.fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                val task = selectedTask
                if (task != null) {
                    val state = taskStates[task.id] ?: "locked"
                    val isCompleted = state == "completed"
                    val isCurrent = state == "current"
                    val isLocked = state == "locked"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, RoundedCornerShape(24.dp), ambientColor = Color.Black.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.5.dp, if (isCurrent) GoldAccent else DividerLight)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .arabesqueBorder(borderColor = if (isCurrent) OrangeAccent.copy(alpha = 0.15f) else Color.Transparent)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Close row
                            Box(modifier = Modifier.fillMaxWidth()) {
                                IconButton(
                                    onClick = { selectedTask = null },
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Close", tint = GrayText)
                                }
                            }

                            Icon(
                                imageVector = getIconForType(task.iconType),
                                contentDescription = null,
                                tint = if (isCompleted) SuccessGreen else if (isCurrent) PrimaryGreen else GrayText,
                                modifier = Modifier.size(36.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = DarkText,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = LibreCaslonTextFontFamily
                                )
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = task.description,
                                style = MaterialTheme.typography.bodyMedium.copy(color = GrayText),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            if (isCurrent) {
                                Button(
                                    onClick = {
                                        selectedTask = null
                                        if (task.route.isNotEmpty()) {
                                            if (task.route.startsWith("tools") || task.route == "surah_list" || task.route == "daily_journey") {
                                                navController.navigateToBottomTab(task.route)
                                            } else {
                                                navController.navigate(task.route)
                                            }
                                        } else {
                                            viewModel.toggleTask(task.id)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(48.dp)
                                ) {
                                    Text(tr("Start Goal (+10 Noor)"), color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                TextButton(
                                    onClick = {
                                        viewModel.toggleTask(task.id)
                                        selectedTask = null
                                    }
                                ) {
                                    Text(tr("Mark Completed"), color = PrimaryGreen, style = MaterialTheme.typography.labelMedium)
                                }
                            } else if (isCompleted) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(48.dp)
                                        .background(SuccessGreen.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SuccessGreen)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(tr("Goal Completed (+10 Noor)"), color = SuccessGreen, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(48.dp)
                                        .background(SurfaceElevated, RoundedCornerShape(24.dp))
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = GrayText)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(tr("Goal Locked"), color = GrayText, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PathStepNode(
    task: JourneyTask,
    state: String,
    onClick: () -> Unit
) {
    val isCompleted = state == "completed"
    val isCurrent = state == "current"
    val isLocked = state == "locked"

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(
                    color = when {
                        isCompleted -> SuccessGreen.copy(alpha = 0.1f)
                        isCurrent -> GoldAccent.copy(alpha = 0.15f)
                        else -> Color.Transparent
                    },
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        color = when {
                            isCompleted -> SuccessGreen
                            isCurrent -> GoldAccent
                            else -> Color(0xFFE2E0D9)
                        },
                        shape = CircleShape
                    )
                    .border(
                        width = 3.dp,
                        color = when {
                            isCompleted -> Color.White
                            isCurrent -> Color.White
                            else -> DividerLight
                        },
                        shape = CircleShape
                    )
                    .shadow(
                        elevation = if (isCurrent) 6.dp else 1.dp,
                        shape = CircleShape,
                        ambientColor = Color.Black.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isCompleted -> Icons.Default.Check
                        isLocked -> Icons.Default.Lock
                        else -> getIconForType(task.iconType)
                    },
                    contentDescription = null,
                    tint = if (isLocked) GrayText else Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun PathStepConnector(
    isCompleted: Boolean,
    currentOffset: androidx.compose.ui.unit.Dp,
    nextOffset: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier
            .height(50.dp)
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val startX = size.width / 2 + currentOffset.toPx()
            val endX = size.width / 2 + nextOffset.toPx()
            val startY = 0f
            val endY = size.height

            // Smooth Bezier path connector
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(startX, startY)
                cubicTo(
                    startX, startY + (endY - startY) * 0.5f,
                    endX, startY + (endY - startY) * 0.5f,
                    endX, endY
                )
            }

            drawPath(
                path = path,
                color = if (isCompleted) SuccessGreen else Color(0xFFD1D1C6),
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 3.dp.toPx(),
                    pathEffect = if (isCompleted) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )
        }
    }
}

@Composable
fun PathTrophyNode(isCompleted: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Line above trophy
        Box(
            modifier = Modifier
                .height(40.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = size.width / 2
                drawLine(
                    color = if (isCompleted) GoldAccent else Color(0xFFD1D1C6),
                    start = Offset(center, 0f),
                    end = Offset(center, size.height),
                    strokeWidth = 3.dp.toPx(),
                    pathEffect = if (isCompleted) null else PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            }
        }

        Box(
            modifier = Modifier
                .size(76.dp)
                .background(
                    color = if (isCompleted) GoldAccent.copy(alpha = 0.15f) else Color.Transparent,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        color = if (isCompleted) GoldAccent else Color(0xFFE2E0D9),
                        shape = CircleShape
                    )
                    .border(
                        width = 3.dp,
                        color = if (isCompleted) Color.White else DividerLight,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = if (isCompleted) Color.White else GrayText,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = tr("Complete all tasks to achieve your\nDaily Focus goal."),
            fontSize = 14.sp,
            color = GrayText,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

private fun getIconForType(type: String): ImageVector {
    return when (type) {
        "adhkar" -> Icons.Default.LightMode
        "quran" -> Icons.AutoMirrored.Filled.MenuBook
        "vocab" -> Icons.Default.Translate
        "hadith" -> Icons.Default.AutoAwesome
        "reflection" -> Icons.Default.Create
        else -> Icons.Default.Star
    }
}
