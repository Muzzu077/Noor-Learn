package com.noorlearn.data.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import com.noorlearn.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class AppUpdateMetadata(
    val versionCode: Int,
    val versionName: String,
    val apkUrl: String,
    val releaseNotes: String = "",
    val publishedAt: String = ""
)

@Serializable
internal data class GitHubReleaseAssetDto(
    val name: String = "",
    @SerialName("browser_download_url") val browserDownloadUrl: String = ""
)

@Serializable
internal data class GitHubLatestReleaseDto(
    @SerialName("tag_name") val tagName: String = "",
    val name: String = "",
    val body: String = "",
    @SerialName("published_at") val publishedAt: String = "",
    val assets: List<GitHubReleaseAssetDto> = emptyList()
)

sealed interface AppUpdateUiState {
    data object Idle : AppUpdateUiState
    data object Checking : AppUpdateUiState
    data object UpToDate : AppUpdateUiState
    data class Available(val info: AppUpdateMetadata) : AppUpdateUiState
    data class Downloading(
        val info: AppUpdateMetadata,
        val progress: Float,
        val downloadedMb: String,
        val totalMb: String
    ) : AppUpdateUiState
    data class NeedsInstallPermission(val info: AppUpdateMetadata, val apkFile: File) : AppUpdateUiState
    data class ReadyToInstall(val info: AppUpdateMetadata, val apkFile: File) : AppUpdateUiState
    data class Error(val message: String, val info: AppUpdateMetadata? = null) : AppUpdateUiState
}

private val updateJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

internal fun parseUpdateMetadataJson(rawJson: String): AppUpdateMetadata =
    updateJson.decodeFromString(AppUpdateMetadata.serializer(), rawJson)

internal fun extractVersionCodeFromTag(tag: String): Int? {
    val plusCode = tag.substringAfter("+", missingDelimiterValue = "")
    plusCode.toIntOrNull()?.let { return it }

    val clean = tag.trim().removePrefix("v").removePrefix("V")
    val segments = clean.split(".").mapNotNull { it.filter(Char::isDigit).toIntOrNull() }
    return when {
        segments.size >= 3 -> segments[0] * 10000 + segments[1] * 100 + segments[2]
        segments.size == 1 -> segments[0]
        else -> null
    }
}

internal fun parseGitHubReleaseFallback(rawJson: String): AppUpdateMetadata? {
    val dto = updateJson.decodeFromString(GitHubLatestReleaseDto.serializer(), rawJson)
    val apkAsset = dto.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
        ?: return null
    val code = extractVersionCodeFromTag(dto.tagName) ?: return null
    val versionName = dto.tagName.trim().removePrefix("v").substringBefore("+").ifBlank { dto.name }
    return AppUpdateMetadata(
        versionCode = code,
        versionName = versionName,
        apkUrl = apkAsset.browserDownloadUrl,
        releaseNotes = dto.body.ifBlank { "Bug fixes and improvements." },
        publishedAt = dto.publishedAt
    )
}

internal fun isUpdateAvailable(
    remoteVersionCode: Int,
    currentVersionCode: Int = BuildConfig.VERSION_CODE
): Boolean = remoteVersionCode > currentVersionCode

@Singleton
class AppUpdateManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val _state = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    val state: StateFlow<AppUpdateUiState> = _state.asStateFlow()

    private var hasAutoCheckedThisSession = false
    private var dismissedVersionCodeThisSession: Int? = null

    private val updatesDir: File
        get() = File(context.cacheDir, "updates").apply { mkdirs() }

    suspend fun checkOnStartupIfNeeded() {
        if (hasAutoCheckedThisSession) return
        hasAutoCheckedThisSession = true
        cleanupOldApks()
        checkForUpdates(userInitiated = false)
    }

    suspend fun checkForUpdates(userInitiated: Boolean = true) {
        if (userInitiated) {
            _state.value = AppUpdateUiState.Checking
        }

        val result = withContext(Dispatchers.IO) {
            fetchLatestReleaseMetadata()
        }

        result.fold(
            onSuccess = { remote ->
                if (remote != null && isUpdateAvailable(remote.versionCode, BuildConfig.VERSION_CODE)) {
                    if (userInitiated || dismissedVersionCodeThisSession != remote.versionCode) {
                        _state.value = AppUpdateUiState.Available(remote)
                    }
                } else {
                    _state.value = if (userInitiated) AppUpdateUiState.UpToDate else AppUpdateUiState.Idle
                }
            },
            onFailure = { error ->
                Log.w("AppUpdateManager", "Update check failed: ${error.localizedMessage}")
                if (userInitiated) {
                    _state.value = AppUpdateUiState.Error(
                        "Unable to check GitHub Releases right now. Make sure you are online and at least one release is published."
                    )
                }
            }
        )
    }

    suspend fun downloadAndInstall(info: AppUpdateMetadata) {
        val targetFile = File(updatesDir, "NoorLearn-v${info.versionName.replace('/', '_')}.apk")
        val tempFile = File(updatesDir, "NoorLearn-update.tmp")

        _state.value = AppUpdateUiState.Downloading(
            info = info,
            progress = 0f,
            downloadedMb = "0.0 MB",
            totalMb = "..."
        )

        val downloadResult = withContext(Dispatchers.IO) {
            runCatching {
                if (tempFile.exists()) tempFile.delete()
                val connection = openFollowingRedirects(info.apkUrl, accept = "*/*")
                try {
                    val code = connection.responseCode
                    if (code !in 200..299) {
                        throw IllegalStateException("Download returned HTTP $code")
                    }
                    val totalBytes = connection.contentLengthLong
                    val buffer = ByteArray(64 * 1024)
                    var downloaded = 0L

                    connection.inputStream.use { input ->
                        FileOutputStream(tempFile).use { output ->
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloaded += read
                                val progress = if (totalBytes > 0L) {
                                    (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    0f
                                }
                                _state.value = AppUpdateUiState.Downloading(
                                    info = info,
                                    progress = progress,
                                    downloadedMb = formatMb(downloaded),
                                    totalMb = if (totalBytes > 0L) formatMb(totalBytes) else "?"
                                )
                            }
                            output.flush()
                        }
                    }

                    if (tempFile.length() < 100_000L) {
                        tempFile.delete()
                        throw IllegalStateException("Downloaded file is invalid or incomplete.")
                    }
                    if (targetFile.exists()) targetFile.delete()
                    if (!tempFile.renameTo(targetFile)) {
                        tempFile.copyTo(targetFile, overwrite = true)
                        tempFile.delete()
                    }
                    targetFile
                } finally {
                    connection.disconnect()
                }
            }
        }

        downloadResult.fold(
            onSuccess = { apkFile ->
                triggerInstall(info, apkFile)
            },
            onFailure = { error ->
                Log.e("AppUpdateManager", "APK download failed", error)
                _state.value = AppUpdateUiState.Error(
                    message = "Download failed: ${error.localizedMessage ?: "Unknown error"}",
                    info = info
                )
            }
        )
    }

    fun triggerInstall(info: AppUpdateMetadata, apkFile: File) {
        if (!apkFile.exists()) {
            _state.value = AppUpdateUiState.Error("Update file missing. Please download again.", info)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            _state.value = AppUpdateUiState.NeedsInstallPermission(info, apkFile)
            return
        }

        try {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(installIntent)
            _state.value = AppUpdateUiState.ReadyToInstall(info, apkFile)
        } catch (e: Exception) {
            Log.e("AppUpdateManager", "Failed to launch installer", e)
            _state.value = AppUpdateUiState.Error(
                message = "Could not open package installer: ${e.localizedMessage}",
                info = info
            )
        }
    }

    fun openInstallPermissionSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val intent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (_: Exception) {
            }
        }
    }

    fun retryPendingInstallIfAllowed() {
        val current = _state.value
        if (current is AppUpdateUiState.NeedsInstallPermission &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls())
        ) {
            triggerInstall(current.info, current.apkFile)
        }
    }

    fun dismissForSession(versionCode: Int? = null) {
        if (versionCode != null) {
            dismissedVersionCodeThisSession = versionCode
        }
        _state.value = AppUpdateUiState.Idle
    }

    private fun cleanupOldApks() {
        runCatching {
            updatesDir.listFiles()?.forEach { file ->
                if (file.extension == "apk" || file.extension == "tmp") {
                    file.delete()
                }
            }
        }
    }

    internal fun fetchLatestReleaseMetadata(): Result<AppUpdateMetadata?> {
        val repo = BuildConfig.GITHUB_REPO.ifBlank { "Muzzu077/Noor-Learn" }
        val manifestUrl = "https://github.com/$repo/releases/latest/download/version.json"
        val apiUrl = "https://api.github.com/repos/$repo/releases/latest"

        // 1. Try version.json attached to latest GitHub Release
        val manifestResult = runCatching {
            val conn = openFollowingRedirects(manifestUrl)
            try {
                when (conn.responseCode) {
                    200 -> parseUpdateMetadataJson(conn.inputStream.bufferedReader().use { it.readText() })
                    404 -> null
                    else -> throw IllegalStateException("HTTP ${conn.responseCode}")
                }
            } finally {
                conn.disconnect()
            }
        }
        val manifestMeta = manifestResult.getOrNull()
        if (manifestMeta != null) {
            return Result.success(manifestMeta)
        }

        // 2. Fall back to GitHub Releases REST API (handles manually published APK tags too)
        return runCatching {
            val conn = openFollowingRedirects(apiUrl)
            try {
                when (conn.responseCode) {
                    200 -> {
                        val raw = conn.inputStream.bufferedReader().use { it.readText() }
                        parseGitHubReleaseFallback(raw)
                    }
                    404 -> null
                    else -> throw IllegalStateException("GitHub API HTTP ${conn.responseCode}")
                }
            } finally {
                conn.disconnect()
            }
        }
    }

    private fun openFollowingRedirects(
        startUrl: String,
        accept: String = "application/vnd.github+json, application/json"
    ): HttpURLConnection {
        var currentUrl = startUrl
        repeat(6) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 20_000
                instanceFollowRedirects = false
                setRequestProperty("Accept", accept)
                setRequestProperty("User-Agent", "NoorLearn-Android/${BuildConfig.VERSION_NAME}")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("Empty redirect location from $currentUrl")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many HTTP redirects from $startUrl")
    }

    private fun formatMb(bytes: Long): String =
        String.format(java.util.Locale.US, "%.1f MB", bytes / (1024f * 1024f))
}
