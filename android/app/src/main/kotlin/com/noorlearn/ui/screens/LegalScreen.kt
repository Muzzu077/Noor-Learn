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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.noorlearn.BuildConfig
import com.noorlearn.data.local.LegalContentTranslations
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.theme.BeigeBackground
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.PrimaryTextAccent
import com.noorlearn.ui.theme.UrduFontFamily
import com.noorlearn.ui.theme.gridBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalScreen(
    navController: NavController,
    initialSection: String = "privacy"
) {
    val appLanguage = LocalAppLanguage.current
    var selectedSection by remember(initialSection) {
        mutableStateOf(if (initialSection.equals("terms", ignoreCase = true)) "terms" else "privacy")
    }
    val sections = remember(selectedSection, appLanguage) {
        if (selectedSection == "privacy") {
            LegalContentTranslations.privacySections(appLanguage)
        } else {
            LegalContentTranslations.termsSections(appLanguage)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = tr(if (selectedSection == "privacy") "Privacy Policy" else "Terms & AI Disclaimer"),
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = tr("Back"),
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
                    label = { Text(tr("Privacy Policy")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LightGreen,
                        selectedLabelColor = PrimaryTextAccent
                    )
                )
                FilterChip(
                    selected = selectedSection == "terms",
                    onClick = { selectedSection = "terms" },
                    label = { Text(tr("Terms & AI Disclaimer")) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LightGreen,
                        selectedLabelColor = PrimaryTextAccent
                    )
                )
            }

            sections.forEach { (title, body) ->
                LegalSectionCard(
                    title = title,
                    body = body,
                    appLanguage = appLanguage
                )
            }

            Text(
                text = "NoorLearn v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) • ${tr("Contact:")} support@noorlearn.app",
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
    body: String,
    appLanguage: AppLanguage
) {
    val bodyFont = if (appLanguage == AppLanguage.URDU) UrduFontFamily else MaterialTheme.typography.bodyMedium.fontFamily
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
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = bodyFont
                ),
                color = PrimaryTextAccent
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = bodyFont),
                color = DarkText
            )
        }
    }
}
