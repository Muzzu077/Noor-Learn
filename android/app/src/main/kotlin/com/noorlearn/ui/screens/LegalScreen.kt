package com.noorlearn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.noorlearn.BuildConfig
import com.noorlearn.ui.theme.BeigeBackground
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.PrimaryGreen
import com.noorlearn.ui.theme.gridBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalScreen(
    navController: NavController,
    initialSection: String = "privacy"
) {
    var selectedSection by remember(initialSection) {
        mutableStateOf(if (initialSection.equals("terms", ignoreCase = true)) "terms" else "privacy")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (selectedSection == "privacy") "Privacy Policy" else "Terms & Disclaimer",
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = DarkText
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BeigeBackground)
            )
        },
        containerColor = BeigeBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BeigeBackground)
                .gridBackground()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedSection == "privacy",
                    onClick = { selectedSection = "privacy" },
                    label = { Text("Privacy Policy") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LightGreen,
                        selectedLabelColor = PrimaryGreen
                    )
                )
                FilterChip(
                    selected = selectedSection == "terms",
                    onClick = { selectedSection = "terms" },
                    label = { Text("Terms & AI Disclaimer") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LightGreen,
                        selectedLabelColor = PrimaryGreen
                    )
                )
            }

            if (selectedSection == "privacy") {
                LegalSectionCard(
                    title = "1. Information We Collect",
                    body = "When you create an account with email or Google Sign-In, NoorLearn stores your basic account identifier, display name, learning preferences, bookmarks, reflections journal entries, and recitation progress so your learning journey stays synced across sessions."
                )
                LegalSectionCard(
                    title = "2. Permissions & On-Device Privacy",
                    body = "• Microphone (RECORD_AUDIO): Used strictly when you tap Recite to run real-time speech recognition feedback. Raw audio is not uploaded or sold.\n" +
                        "• Location (ACCESS_FINE_LOCATION / ACCESS_COARSE_LOCATION): Used strictly on your device to calculate your Qibla compass bearing and local prayer schedule. Your coordinates are not tracked in the background or shared with advertisers."
                )
                LegalSectionCard(
                    title = "3. AI Companion & Data Protection",
                    body = "Questions you send to the NoorLearn AI companion are transmitted over encrypted HTTPS through authenticated backend endpoints solely to generate your educational response. We do not sell personal data or display third-party behavioral ad trackers."
                )
                LegalSectionCard(
                    title = "4. Account & Data Deletion",
                    body = "You may permanently delete your account and associated cloud data at any time from Profile -> Delete Account. Account deletion removes your profile, bookmarks, reflections journal entries, recitation logs, and authentication record."
                )
            } else {
                LegalSectionCard(
                    title = "1. Islamic Educational Purpose & AI Disclaimer",
                    body = "NoorLearn and its AI companion are designed for general Islamic education, Qur'an reading practice, and Arabic vocabulary building. AI-generated explanations may occasionally contain errors and do not constitute formal religious rulings (fatwa) or scholarly legal advice. Always verify important rulings with the Qur'an, authentic Hadith, and qualified Islamic scholars."
                )
                LegalSectionCard(
                    title = "2. Account & Acceptable Use",
                    body = "You are responsible for safeguarding access to your signed-in account and using the AI assistant respectfully. Automated abuse, scraping, or attempts to bypass backend rate limits may result in temporary or permanent restriction."
                )
                LegalSectionCard(
                    title = "3. Content Accuracy & Offline Calculations",
                    body = "Prayer times and Qibla bearings are computed mathematically from your location and device sensors. Always allow a cautious buffer around local mosque timetables and calibrate your compass if magnetic interference is present."
                )
            }

            Text(
                text = "NoorLearn v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) • Contact: support@noorlearn.app",
                style = MaterialTheme.typography.labelMedium,
                color = GrayText,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun LegalSectionCard(
    title: String,
    body: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = PrimaryGreen
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF374151)
            )
        }
    }
}
