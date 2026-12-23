package com.noorlearn.audio

import android.content.ComponentName
import android.content.Context
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SurahPlaybackUiState(
    val activeUrl: String? = null,
    val surahName: String = "",
    val reciterName: String = "",
    val targetRoute: String = "surah_list",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val errorMessage: String? = null
) {
    val hasActiveTrack: Boolean
        get() = !activeUrl.isNullOrBlank()

    val progress: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

internal fun computeSeekTargetMs(currentMs: Long, deltaMs: Long, durationMs: Long): Long {
    val raw = currentMs + deltaMs
    return if (durationMs > 0L) raw.coerceIn(0L, durationMs) else raw.coerceAtLeast(0L)
}

internal fun formatPlaybackTime(ms: Long): String {
    val safeMs = ms.coerceAtLeast(0L)
    val totalSeconds = safeMs / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) "%d:%02d:%02d".format(hours, minutes, seconds)
    else "%d:%02d".format(minutes, seconds)
}

internal enum class PlayActionDecision {
    TOGGLE_CURRENT,
    START_NEW_TRACK
}

internal fun resolvePlayAction(activeUrl: String?, requestedUrl: String?): PlayActionDecision =
    if (!requestedUrl.isNullOrBlank() && activeUrl == requestedUrl) {
        PlayActionDecision.TOGGLE_CURRENT
    } else {
        PlayActionDecision.START_NEW_TRACK
    }

/**
 * Shared Media3 MediaController facade connecting Compose screens (AyahReader + Global Mini-Player)
 * to [SurahPlaybackService] so audio survives screen transitions, Recent Apps, and screen locks.
 */
object SurahPlaybackController {

    private const val TAG = "SurahPlaybackController"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var progressJob: Job? = null
    private var pendingPlayRequest: PendingTrack? = null

    private val _state = MutableStateFlow(SurahPlaybackUiState())
    val state: StateFlow<SurahPlaybackUiState> = _state.asStateFlow()

    private data class PendingTrack(
        val audioUrl: String,
        val surahName: String,
        val reciterName: String,
        val targetRoute: String,
        val autoPlay: Boolean,
        val speed: Float
    )

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying, errorMessage = if (isPlaying) null else it.errorMessage) }
            syncProgressPolling(isPlaying)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val buffering = playbackState == Player.STATE_BUFFERING
            val controller = mediaController
            val dur = controller?.duration?.takeIf { it > 0L } ?: _state.value.durationMs
            val pos = if (playbackState == Player.STATE_ENDED) 0L else (controller?.currentPosition?.coerceAtLeast(0L) ?: 0L)
            _state.update {
                it.copy(
                    isBuffering = buffering,
                    durationMs = dur,
                    positionMs = pos,
                    isPlaying = if (playbackState == Player.STATE_ENDED) false else it.isPlaying
                )
            }
            if (playbackState == Player.STATE_ENDED) {
                syncProgressPolling(false)
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val meta = mediaItem?.mediaMetadata ?: return
            _state.update {
                it.copy(
                    activeUrl = mediaItem.mediaId.ifBlank { it.activeUrl },
                    surahName = meta.extras?.getString(EXTRA_MEDIA_SURAH_NAME) ?: meta.title?.toString() ?: it.surahName,
                    reciterName = meta.extras?.getString(EXTRA_MEDIA_RECITER_NAME) ?: meta.artist?.toString() ?: it.reciterName,
                    targetRoute = meta.extras?.getString(EXTRA_MEDIA_TARGET_ROUTE) ?: it.targetRoute
                )
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            Log.e(TAG, "Surah playback error: ${error.errorCodeName}", error)
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = error.localizedMessage ?: "Audio playback error"
                )
            }
            syncProgressPolling(false)
        }
    }

    fun connect(context: Context) {
        val appContext = context.applicationContext
        if (mediaController != null || controllerFuture != null) return

        val token = SessionToken(appContext, ComponentName(appContext, SurahPlaybackService::class.java))
        val future = MediaController.Builder(appContext, token).buildAsync()
        controllerFuture = future
        future.addListener({
            runCatching {
                val controller = future.get()
                mediaController = controller
                controller.addListener(playerListener)
                syncFromController(controller)

                pendingPlayRequest?.let { pending ->
                    pendingPlayRequest = null
                    applyPlayRequest(appContext, controller, pending)
                }
            }.onFailure { err ->
                Log.w(TAG, "Could not connect to SurahPlaybackService: ${err.message}")
                controllerFuture = null
            }
        }, ContextCompat.getMainExecutor(appContext))
    }

    private fun syncFromController(controller: MediaController) {
        val currentItem = controller.currentMediaItem
        val meta = currentItem?.mediaMetadata
        val isPlaying = controller.isPlaying
        _state.value = SurahPlaybackUiState(
            activeUrl = currentItem?.mediaId?.takeIf { it.isNotBlank() },
            surahName = meta?.extras?.getString(EXTRA_MEDIA_SURAH_NAME) ?: meta?.title?.toString().orEmpty(),
            reciterName = meta?.extras?.getString(EXTRA_MEDIA_RECITER_NAME) ?: meta?.artist?.toString().orEmpty(),
            targetRoute = meta?.extras?.getString(EXTRA_MEDIA_TARGET_ROUTE) ?: "surah_list",
            isPlaying = isPlaying,
            isBuffering = controller.playbackState == Player.STATE_BUFFERING,
            positionMs = controller.currentPosition.coerceAtLeast(0L),
            durationMs = controller.duration.takeIf { it > 0L } ?: 0L,
            playbackSpeed = controller.playbackParameters.speed,
            errorMessage = null
        )
        syncProgressPolling(isPlaying)
    }

    fun playOrToggle(
        context: Context,
        audioUrl: String,
        surahName: String,
        reciterName: String,
        targetRoute: String
    ) {
        val appContext = context.applicationContext
        connect(appContext)
        val controller = mediaController
        val currentState = _state.value

        if (resolvePlayAction(currentState.activeUrl, audioUrl) == PlayActionDecision.TOGGLE_CURRENT && controller != null) {
            togglePlayPause()
            return
        }

        val req = PendingTrack(
            audioUrl = audioUrl,
            surahName = surahName,
            reciterName = reciterName,
            targetRoute = targetRoute,
            autoPlay = true,
            speed = currentState.playbackSpeed
        )
        if (controller != null) {
            applyPlayRequest(appContext, controller, req)
        } else {
            pendingPlayRequest = req
            _state.update {
                it.copy(
                    activeUrl = audioUrl,
                    surahName = surahName,
                    reciterName = reciterName,
                    targetRoute = targetRoute,
                    isBuffering = true,
                    errorMessage = null
                )
            }
        }
    }

    private fun applyPlayRequest(appContext: Context, controller: MediaController, req: PendingTrack) {
        val artwork = SurahPlaybackService.loadArtworkBytes(appContext)
        val item = buildSurahMediaItem(
            audioUrl = req.audioUrl,
            surahName = req.surahName,
            reciterName = req.reciterName,
            targetRoute = req.targetRoute,
            artworkBytes = artwork
        )
        _state.update {
            it.copy(
                activeUrl = req.audioUrl,
                surahName = req.surahName,
                reciterName = req.reciterName,
                targetRoute = req.targetRoute,
                positionMs = 0L,
                durationMs = 0L,
                isBuffering = true,
                errorMessage = null
            )
        }
        controller.setMediaItem(item)
        controller.setPlaybackSpeed(req.speed)
        controller.prepare()
        if (req.autoPlay) {
            controller.play()
        }
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) {
            controller.pause()
        } else {
            if (controller.playbackState == Player.STATE_ENDED) {
                controller.seekTo(0L)
            }
            controller.play()
        }
    }

    fun seekTo(positionMs: Long) {
        val controller = mediaController ?: return
        val dur = controller.duration.takeIf { it > 0L } ?: _state.value.durationMs
        val target = if (dur > 0L) positionMs.coerceIn(0L, dur) else positionMs.coerceAtLeast(0L)
        controller.seekTo(target)
        _state.update { it.copy(positionMs = target) }
    }

    fun seekBy(deltaMs: Long) {
        val controller = mediaController ?: return
        val dur = controller.duration.takeIf { it > 0L } ?: _state.value.durationMs
        val target = computeSeekTargetMs(controller.currentPosition, deltaMs, dur)
        controller.seekTo(target)
        _state.update { it.copy(positionMs = target) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val safeSpeed = speed.coerceIn(0.5f, 2.0f)
        mediaController?.setPlaybackSpeed(safeSpeed)
        _state.update { it.copy(playbackSpeed = safeSpeed) }
    }

    fun stopAndClear() {
        pendingPlayRequest = null
        mediaController?.let {
            it.stop()
            it.clearMediaItems()
        }
        syncProgressPolling(false)
        _state.value = SurahPlaybackUiState()
    }

    fun clearError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private fun syncProgressPolling(playing: Boolean) {
        if (playing) {
            if (progressJob?.isActive == true) return
            progressJob = scope.launch {
                while (true) {
                    val controller = mediaController
                    if (controller != null && controller.isPlaying) {
                        val pos = controller.currentPosition.coerceAtLeast(0L)
                        val dur = controller.duration.takeIf { it > 0L } ?: _state.value.durationMs
                        _state.update { it.copy(positionMs = pos, durationMs = dur) }
                    }
                    delay(500L)
                }
            }
        } else {
            progressJob?.cancel()
            progressJob = null
        }
    }
}
