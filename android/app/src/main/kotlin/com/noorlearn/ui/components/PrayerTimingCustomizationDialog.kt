package com.noorlearn.ui.components

import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noorlearn.data.local.PrayerCalculationMethod
import com.noorlearn.data.local.PrayerCustomizations
import com.noorlearn.data.local.PrayerTimesHelper
import com.noorlearn.notifications.ReminderScheduler
import com.noorlearn.ui.localization.tr
import com.noorlearn.ui.theme.AmberInk
import com.noorlearn.ui.theme.AmberSoft
import com.noorlearn.ui.theme.AmberWarm
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.DividerLight
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.OrangeLight
import com.noorlearn.ui.theme.PrimaryGreen
import com.noorlearn.ui.theme.PrimaryTextAccent
import java.util.Calendar

@Composable
fun PrayerTimingCustomizationDialog(
    savedLocation: Triple<Double, Double, String>?,
    methodId: String,
    isHanafiAsr: Boolean,
    offsetsRaw: String,
    overridesRaw: String,
    leadMinutes: Int,
    onDismiss: () -> Unit,
    onOpenQibla: (() -> Unit)? = null,
    onSave: (
        methodId: String,
        isHanafiAsr: Boolean,
        offsetsRaw: String,
        overridesRaw: String,
        leadMinutes: Int
    ) -> Unit
) {
    val context = LocalContext.current
    var selectedMethodId by remember(methodId) { mutableStateOf(methodId) }
    var hanafiState by remember(isHanafiAsr) { mutableStateOf(isHanafiAsr) }
    var offsetsMap by remember(offsetsRaw) { mutableStateOf(PrayerCustomizations.parseOffsets(offsetsRaw)) }
    var overridesMap by remember(overridesRaw) { mutableStateOf(PrayerCustomizations.parseOverrides(overridesRaw)) }
    var selectedLead by remember(leadMinutes) { mutableIntStateOf(leadMinutes) }
    var exactAllowed by remember { mutableStateOf(ReminderScheduler.canScheduleExact(context)) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                exactAllowed = ReminderScheduler.canScheduleExact(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val baseCalendar = remember(savedLocation) {
        if (savedLocation == null) PrayerTimesHelper.defaultCalendar() else Calendar.getInstance()
    }
    val lat = savedLocation?.first ?: PrayerTimesHelper.DEFAULT_LATITUDE
    val lon = savedLocation?.second ?: PrayerTimesHelper.DEFAULT_LONGITUDE

    val baseTimes = remember(baseCalendar, lat, lon, selectedMethodId, hanafiState) {
        PrayerTimesHelper.getPrayerTimes(
            calendar = baseCalendar,
            latitude = lat,
            longitude = lon,
            method = PrayerCalculationMethod.fromId(selectedMethodId),
            isHanafiAsr = hanafiState
        )
    }
    val draftCustomizations = remember(offsetsMap, overridesMap, selectedLead) {
        PrayerCustomizations(
            offsetsMinutes = offsetsMap,
            overridesHHMM = overridesMap,
            reminderLeadMinutes = selectedLead
        )
    }
    val previewTimes = remember(baseTimes, draftCustomizations) {
        PrayerTimesHelper.applyCustomizations(baseTimes, draftCustomizations)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        title = {
            Column {
                Text(
                    text = tr("Local Masjid & Prayer Times"),
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
                Text(
                    text = tr("Adjust +/- minutes or tap any time to match your local masjid."),
                    style = MaterialTheme.typography.bodySmall,
                    color = GrayText
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (savedLocation == null && onOpenQibla != null) {
                    TextButton(
                        onClick = {
                            onDismiss()
                            onOpenQibla()
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            Icons.Filled.MyLocation,
                            contentDescription = null,
                            tint = PrimaryTextAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr("Enable Live GPS via Qibla Tool ->"), color = PrimaryTextAccent)
                    }
                }

                // Exact-alarm precision banner on Android 12+ when not yet granted
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactAllowed) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AmberSoft,
                        border = BorderStroke(1.dp, AmberWarm.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Alarm, contentDescription = null, tint = AmberInk, modifier = Modifier.size(18.dp))
                            Text(
                                text = tr("Enable Exact Alarms so prayer alerts ring right on the minute."),
                                fontSize = 11.sp,
                                color = AmberInk,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    runCatching {
                                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                            data = Uri.parse("package:${context.packageName}")
                                        }
                                        context.startActivity(intent)
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(tr("Allow"), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = PrimaryTextAccent)
                            }
                        }
                    }
                }

                // Reminder Lead Time selector
                Text(
                    text = tr("Remind me"),
                    style = MaterialTheme.typography.labelLarge,
                    color = DarkText
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0 to "At time", 5 to "5m before", 10 to "10m before", 15 to "15m before").forEach { (mins, label) ->
                        FilterChip(
                            selected = selectedLead == mins,
                            onClick = { selectedLead = mins },
                            label = { Text(tr(label), fontSize = 11.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LightGreen,
                                selectedLabelColor = PrimaryTextAccent
                            )
                        )
                    }
                }

                HorizontalDivider(color = DividerLight)

                // Per-prayer customizer rows
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tr("Masjid Timings"),
                        style = MaterialTheme.typography.labelLarge,
                        color = DarkText
                    )
                    if (offsetsMap.isNotEmpty() || overridesMap.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                offsetsMap = emptyMap()
                                overridesMap = emptyMap()
                            },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text(tr("Reset All"), fontSize = 11.5.sp, color = PrimaryTextAccent)
                        }
                    }
                }

                previewTimes.forEach { prayer ->
                    val badge = draftCustomizations.badgeLabelFor(prayer.name)
                    val isCustomized = badge != null
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCustomized) LightGreen.copy(alpha = 0.55f) else CardWhite,
                        border = BorderStroke(1.dp, if (isCustomized) PrimaryGreen.copy(alpha = 0.35f) else DividerLight),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = tr(prayer.name),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = DarkText
                                    )
                                    if (badge != null) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = OrangeLight
                                        ) {
                                            Text(
                                                text = badge,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AmberInk,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = prayer.time,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryTextAccent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            TimePickerDialog(
                                                context,
                                                { _, hourOfDay, minute ->
                                                    overridesMap = overridesMap + (prayer.name to (hourOfDay to minute))
                                                    offsetsMap = offsetsMap - prayer.name
                                                },
                                                prayer.hour,
                                                prayer.minute,
                                                false
                                            ).show()
                                        }
                                        .padding(vertical = 2.dp)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(DividerLight.copy(alpha = 0.55f))
                                        .clickable {
                                            val curOverride = overridesMap[prayer.name]
                                            if (curOverride != null) {
                                                val total = (((curOverride.first * 60 + curOverride.second - 5) % 1440) + 1440) % 1440
                                                overridesMap = overridesMap + (prayer.name to (total / 60 to total % 60))
                                            } else {
                                                val next = ((offsetsMap[prayer.name] ?: 0) - 5).coerceIn(-60, 60)
                                                offsetsMap = if (next == 0) offsetsMap - prayer.name else offsetsMap + (prayer.name to next)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "-5 min", tint = DarkText, modifier = Modifier.size(15.dp))
                                }

                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(LightGreen)
                                        .clickable {
                                            val curOverride = overridesMap[prayer.name]
                                            if (curOverride != null) {
                                                val total = (curOverride.first * 60 + curOverride.second + 5) % 1440
                                                overridesMap = overridesMap + (prayer.name to (total / 60 to total % 60))
                                            } else {
                                                val next = ((offsetsMap[prayer.name] ?: 0) + 5).coerceIn(-60, 60)
                                                offsetsMap = if (next == 0) offsetsMap - prayer.name else offsetsMap + (prayer.name to next)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "+5 min", tint = PrimaryTextAccent, modifier = Modifier.size(15.dp))
                                }

                                if (isCustomized) {
                                    IconButton(
                                        onClick = {
                                            overridesMap = overridesMap - prayer.name
                                            offsetsMap = offsetsMap - prayer.name
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Filled.RestartAlt, contentDescription = "Reset", tint = GrayText, modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = DividerLight)

                Text(tr("Calculation Method"), style = MaterialTheme.typography.labelLarge, color = DarkText)
                PrayerCalculationMethod.entries.forEach { entry ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMethodId = entry.id }
                            .padding(vertical = 2.dp)
                    ) {
                        RadioButton(
                            selected = selectedMethodId == entry.id,
                            onClick = { selectedMethodId = entry.id },
                            colors = RadioButtonDefaults.colors(selectedColor = PrimaryGreen)
                        )
                        Text(entry.displayName, style = MaterialTheme.typography.bodySmall, color = DarkText)
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { hanafiState = !hanafiState },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(tr("Hanafi Asr Shadow"), style = MaterialTheme.typography.bodyMedium, color = DarkText)
                    Switch(checked = hanafiState, onCheckedChange = { hanafiState = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        selectedMethodId,
                        hanafiState,
                        PrayerCustomizations.formatOffsets(offsetsMap),
                        PrayerCustomizations.formatOverrides(overridesMap),
                        selectedLead
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text(tr("Save"), color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Cancel"))
            }
        }
    )
}
