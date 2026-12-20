package com.noorlearn.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.theme.BeigeBackground
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.DividerLight
import com.noorlearn.ui.theme.GoldAccent
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.OrangeLight
import com.noorlearn.ui.theme.PrimaryGreen
import com.noorlearn.ui.theme.SuccessGreen
import com.noorlearn.ui.theme.gridBackground

private data class MilestoneBadge(
    val title: String,
    val description: String,
    val current: Int,
    val target: Int,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val surahsRead by viewModel.surahsRead.collectAsState()
    val bookmarksCount by viewModel.bookmarksCount.collectAsState()
    val studyMinutes by viewModel.studyMinutes.collectAsState()
    val streakCount by viewModel.streakCount.collectAsState()

    val badges = listOf(
        MilestoneBadge("First Step", "Open your first Surah in the Qur'an Reader", surahsRead, 1, Icons.AutoMirrored.Filled.MenuBook),
        MilestoneBadge("Dedicated Reader", "Explore 5 different Surahs", surahsRead, 5, Icons.AutoMirrored.Filled.MenuBook),
        MilestoneBadge("Hafiz Momentum", "Explore 15 different Surahs", surahsRead, 15, Icons.Filled.EmojiEvents),
        MilestoneBadge("Steady Heart", "Maintain a 3-day learning streak", streakCount, 3, Icons.Filled.LocalFireDepartment),
        MilestoneBadge("Week of Light", "Maintain a 7-day learning streak", streakCount, 7, Icons.Filled.LocalFireDepartment),
        MilestoneBadge("Verse Collector", "Save 3 favorite Ayahs to Bookmarks", bookmarksCount, 3, Icons.Filled.Bookmark),
        MilestoneBadge("Seeker of Ilm", "Log 10 study minutes reading & reciting", studyMinutes, 10, Icons.Filled.AccessTime)
    )

    val unlockedCount = badges.count { it.current >= it.target }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(tr("Achievements"), fontWeight = FontWeight.Bold, color = PrimaryGreen)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BeigeBackground)
            )
        },
        containerColor = BeigeBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BeigeBackground)
                .gridBackground()
                .padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = PrimaryGreen)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("$unlockedCount of ${badges.size} Unlocked"),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tr("Keep building daily Qur'an, Hadith, and Arabic habits."),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(Color.White.copy(alpha = 0.16f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            items(badges) { badge ->
                val isUnlocked = badge.current >= badge.target
                val progress = (badge.current.toFloat() / badge.target.toFloat()).coerceIn(0f, 1f)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, if (isUnlocked) SuccessGreen.copy(alpha = 0.4f) else DividerLight)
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
                                .size(48.dp)
                                .background(if (isUnlocked) LightGreen else OrangeLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isUnlocked) badge.icon else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (isUnlocked) PrimaryGreen else GrayText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(badge.title),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DarkText
                                )
                                if (isUnlocked) {
                                    Surface(shape = RoundedCornerShape(10.dp), color = LightGreen) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(Icons.Filled.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(12.dp))
                                            Text(tr("Unlocked"), style = MaterialTheme.typography.labelSmall, color = PrimaryGreen)
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "${badge.current.coerceAtMost(badge.target)}/${badge.target}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = GrayText
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tr(badge.description),
                                style = MaterialTheme.typography.bodySmall,
                                color = GrayText
                            )
                            if (!isUnlocked) {
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp),
                                    color = PrimaryGreen,
                                    trackColor = DividerLight
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
