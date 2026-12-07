package com.noorlearn.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.ui.localization.LocalAppLanguage
import com.noorlearn.ui.localization.LocalOnChangeLanguage
import com.noorlearn.ui.localization.LocalStrings
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.DividerLight
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.PrimaryGreen

@Composable
fun LanguageQuickChip(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White.copy(alpha = 0.16f),
    contentColor: Color = Color.White,
    borderColor: Color = Color.White.copy(alpha = 0.25f)
) {
    val language = LocalAppLanguage.current
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Translate,
                contentDescription = "Change language",
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = language.nativeName,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

@Composable
fun LanguageSelectionDialog(
    onDismiss: () -> Unit
) {
    val activeLanguage = LocalAppLanguage.current
    val onChangeLanguage = LocalOnChangeLanguage.current
    val strings = LocalStrings.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Text(
                text = strings.languageTitle,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.languageSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = GrayText
                )
                AppLanguage.entries.forEach { lang ->
                    val selected = lang == activeLanguage
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) LightGreen else Color.White,
                        border = BorderStroke(1.dp, if (selected) PrimaryGreen else DividerLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onChangeLanguage(lang)
                                onDismiss()
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = lang.nativeName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (selected) PrimaryGreen else DarkText
                                )
                                Text(
                                    text = lang.englishName,
                                    fontSize = 11.5.sp,
                                    color = GrayText
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK", color = PrimaryGreen, fontWeight = FontWeight.Bold)
            }
        }
    )
}
