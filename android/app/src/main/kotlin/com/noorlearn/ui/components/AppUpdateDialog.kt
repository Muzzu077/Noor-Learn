package com.noorlearn.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewModelScope
import com.noorlearn.BuildConfig
import com.noorlearn.data.update.AppUpdateManager
import com.noorlearn.data.update.AppUpdateMetadata
import com.noorlearn.data.update.AppUpdateUiState
import com.noorlearn.ui.theme.BeigeBackground
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.DividerLight
import com.noorlearn.ui.theme.ErrorRed
import com.noorlearn.ui.theme.GrayText
import com.noorlearn.ui.theme.LibreCaslonTextFontFamily
import com.noorlearn.ui.theme.LightGreen
import com.noorlearn.ui.theme.OrangeAccent
import com.noorlearn.ui.theme.PrimaryGreen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppUpdateViewModel @Inject constructor(
    private val updateManager: AppUpdateManager
) : ViewModel() {

    val state: StateFlow<AppUpdateUiState> = updateManager.state

    fun checkOnStartup() {
        viewModelScope.launch {
            delay(1500)
            updateManager.checkOnStartupIfNeeded()
        }
    }

    fun startDownload(info: AppUpdateMetadata) {
        viewModelScope.launch {
            updateManager.downloadAndInstall(info)
        }
    }

    fun openInstallSettings() = updateManager.openInstallPermissionSettings()

    fun retryPendingInstall() = updateManager.retryPendingInstallIfAllowed()

    fun triggerInstall(state: AppUpdateUiState.ReadyToInstall) =
        updateManager.triggerInstall(state.info, state.apkFile)

    fun dismiss(versionCode: Int? = null) = updateManager.dismissForSession(versionCode)
}

@Composable
fun AppUpdateHost(
    viewModel: AppUpdateViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        viewModel.checkOnStartup()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.retryPendingInstall()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    when (val current = state) {
        is AppUpdateUiState.Available -> {
            AppUpdateModal(
                title = "Update Available (v${current.info.versionName})",
                subtitle = "Current: v${BuildConfig.VERSION_NAME} \u2192 New: v${current.info.versionName}",
                body = current.info.releaseNotes.ifBlank {
                    "A newer NoorLearn release is ready on GitHub Releases."
                },
                icon = Icons.Rounded.SystemUpdate,
                primaryLabel = "Update Now",
                secondaryLabel = "Later",
                onPrimary = { viewModel.startDownload(current.info) },
                onSecondary = { viewModel.dismiss(current.info.versionCode) }
            )
        }
        is AppUpdateUiState.Downloading -> {
            Dialog(
                onDismissRequest = {},
                properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = CardWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(22.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(LightGreen),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Download, contentDescription = null, tint = PrimaryGreen)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Downloading v${current.info.versionName}",
                                    fontFamily = LibreCaslonTextFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = DarkText
                                )
                                Text(
                                    text = "${current.downloadedMb} / ${current.totalMb}",
                                    fontSize = 12.sp,
                                    color = GrayText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (current.progress > 0f) {
                            LinearProgressIndicator(
                                progress = { current.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = PrimaryGreen,
                                trackColor = DividerLight
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                                color = PrimaryGreen,
                                trackColor = DividerLight
                            )
                        }
                    }
                }
            }
        }
        is AppUpdateUiState.NeedsInstallPermission -> {
            AppUpdateModal(
                title = "Allow App Updates",
                subtitle = "One-time Android permission needed",
                body = "Your update (v${current.info.versionName}) has downloaded. Tap 'Open Settings' and allow 'Install unknown apps' for NoorLearn — installation will continue right after.",
                icon = Icons.Rounded.Security,
                primaryLabel = "Open Settings",
                secondaryLabel = "Cancel",
                onPrimary = { viewModel.openInstallSettings() },
                onSecondary = { viewModel.dismiss(current.info.versionCode) }
            )
        }
        is AppUpdateUiState.ReadyToInstall -> {
            AppUpdateModal(
                title = "Install v${current.info.versionName}",
                subtitle = "Package downloaded and ready",
                body = "If the Android installer didn't open automatically, tap Install below.",
                icon = Icons.Rounded.SystemUpdate,
                primaryLabel = "Install APK",
                secondaryLabel = "Close",
                onPrimary = { viewModel.triggerInstall(current) },
                onSecondary = { viewModel.dismiss(current.info.versionCode) }
            )
        }
        is AppUpdateUiState.Error -> {
            AppUpdateModal(
                title = "Update Notice",
                subtitle = "GitHub Releases Check",
                body = current.message,
                icon = Icons.Rounded.SystemUpdate,
                iconTint = OrangeAccent,
                primaryLabel = if (current.info != null) "Retry Download" else "OK",
                secondaryLabel = if (current.info != null) "Close" else null,
                onPrimary = {
                    val info = current.info
                    if (info != null) viewModel.startDownload(info) else viewModel.dismiss()
                },
                onSecondary = { viewModel.dismiss(current.info?.versionCode) }
            )
        }
        AppUpdateUiState.Idle,
        AppUpdateUiState.Checking,
        AppUpdateUiState.UpToDate -> Unit
    }
}

@Composable
private fun AppUpdateModal(
    title: String,
    subtitle: String,
    body: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color = PrimaryGreen,
    primaryLabel: String,
    secondaryLabel: String?,
    onPrimary: () -> Unit,
    onSecondary: () -> Unit
) {
    Dialog(onDismissRequest = onSecondary) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, DividerLight),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (iconTint == ErrorRed) ErrorRed.copy(alpha = 0.12f) else LightGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = iconTint)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = title,
                            fontFamily = LibreCaslonTextFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = DarkText
                        )
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = GrayText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BeigeBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = body,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = DarkText,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (secondaryLabel != null) {
                        OutlinedButton(
                            onClick = onSecondary,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(secondaryLabel, color = GrayText, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Button(
                        onClick = onPrimary,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(primaryLabel, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
