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
                    Text("Daily Journey", fontWeight = FontWeight.Bold, color = PrimaryGreen, fontFamily = LibreCaslonTextFontFamily)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CardWhite,
                    titleContentColor = PrimaryGreen
                )
            )
        },
        containerColor = BeigeBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BeigeBackground)
                .gridBackground(dotColor = PrimaryGreen.copy(alpha = 0.04f))
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Curved decorative header block
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(PrimaryGreen, AccentTeal)
                            ),
                            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                        )
                        .mosqueSilhouette(color = Color.White.copy(alpha = 0.04f))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("The Path of Light", style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
                            Text("$progressPercent% completed today", style = MaterialTheme.typography.bodyMedium.copy(color = OrangeLight.copy(alpha = 0.85f)))
                        }

                        // Streak badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("🔥", fontSize = 16.sp)
                            Text("$streakCount Days", style = MaterialTheme.typography.titleSmall.copy(color = Color.White, fontWeight = FontWeight.Bold))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Stats Dashboard Bar
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .shadow(4.dp, RoundedCornerShape(16.dp), ambientColor = Color.Black.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("$noorPoints", style = MaterialTheme.typography.titleLarge.copy(color = PrimaryGreen, fontWeight = FontWeight.Bold))
                            Text("NOOR POINTS", style = MaterialTheme.typography.labelSmall.copy(color = GrayText))
                        }
                        Box(modifier = Modifier.height(30.dp).width(1.dp).background(DividerLight))
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("$completedCount/${viewModel.tasks.size}", style = MaterialTheme.typography.titleLarge.copy(color = GoldAccent, fontWeight = FontWeight.Bold))
                            Text("TASKS DONE", style = MaterialTheme.typography.labelSmall.copy(color = GrayText))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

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
                                    Text("Start Goal (+10 Noor)", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                TextButton(
                                    onClick = {
                                        viewModel.toggleTask(task.id)
                                        selectedTask = null
                                    }
                                ) {
                                    Text("Mark Completed", color = PrimaryGreen, style = MaterialTheme.typography.labelMedium)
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
                                    Text("Goal Completed (+10 Noor)", color = SuccessGreen, fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .height(48.dp)
                                        .background(Color(0xFFF2F0EA), RoundedCornerShape(24.dp))
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = GrayText)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Goal Locked", color = GrayText, fontWeight = FontWeight.Bold)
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
            text = "Complete all tasks to achieve your\nDaily Focus goal.",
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
