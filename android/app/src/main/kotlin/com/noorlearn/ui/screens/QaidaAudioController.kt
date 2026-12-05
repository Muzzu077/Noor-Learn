package com.noorlearn.ui.screens

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.noorlearn.domain.model.QaidaChapter
import com.noorlearn.domain.model.QaidaItem
import java.util.Locale

/**
 * Coordinates hybrid Noorani Qaida audio playback:
 * 1. Offline MIT-licensed MP3 letter assets (`asset:///qaida_audio/...`), played sequentially for compound forms.
 * 2. Quran.com WBW Qari MP3 clips (`https://audio.qurancdn.com/wbw/...`), queued seamlessly for phrases.
 * 3. Arabic [TextToSpeech] for synthetic Tajweed drills and automatic offline fallback when remote clips fail.
 */
@Stable
class QaidaAudioController internal constructor(
    private val context: Context
) {
    var playingItemId by mutableStateOf<String?>(null)
        private set

    var isAutoPlaying by mutableStateOf(false)
        private set

    var ttsReady by mutableStateOf(false)
        private set

    var ttsMissingArabicVoice by mutableStateOf(false)
        private set

    var audioNotice by mutableStateOf<String?>(null)
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private var autoPlayItems: List<QaidaItem> = emptyList()
    private var autoPlayIndex: Int = 0
    private var activeSpeed: Float = 1.0f
    private var activeItem: QaidaItem? = null

    private var ttsEngine: TextToSpeech? = null

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        val attributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()
        setAudioAttributes(attributes, true)

        addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    val finished = activeItem ?: return
                    handleItemFinished(completedId = finished.id)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.w("QaidaAudioController", "ExoPlayer error, falling back to TTS: ${error.errorCodeName}")
                val failedItem = activeItem ?: return
                if (failedItem.isRemoteAudio) {
                    audioNotice = "Offline Qari clip unavailable — using Arabic voice synthesizer."
                }
                speakViaTts(failedItem, activeSpeed)
            }
        })
    }

    init {
        lateinit var engine: TextToSpeech
        engine = TextToSpeech(context.applicationContext) { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    val primaryRes = engine.setLanguage(Locale.forLanguageTag("ar-SA"))
                    val fallbackRes = if (
                        primaryRes == TextToSpeech.LANG_MISSING_DATA ||
                        primaryRes == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        engine.setLanguage(Locale.forLanguageTag("ar"))
                    } else {
                        primaryRes
                    }
                    val missing = fallbackRes == TextToSpeech.LANG_MISSING_DATA ||
                        fallbackRes == TextToSpeech.LANG_NOT_SUPPORTED
                    ttsMissingArabicVoice = missing
                    ttsReady = !missing
                } else {
                    ttsReady = false
                    ttsMissingArabicVoice = true
                }
            }
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit

            override fun onDone(utteranceId: String?) {
                mainHandler.post {
                    handleItemFinished(completedId = utteranceId)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post {
                    handleItemFinished(completedId = utteranceId)
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                mainHandler.post {
                    handleItemFinished(completedId = utteranceId)
                }
            }

            override fun onStop(utteranceId: String?, interrupted: Boolean) {
                if (!interrupted) {
                    mainHandler.post {
                        handleItemFinished(completedId = utteranceId)
                    }
                }
            }
        })
        ttsEngine = engine
    }

    fun playItem(item: QaidaItem, speed: Float = 1.0f) {
        isAutoPlaying = false
        autoPlayItems = emptyList()
        startItemInternal(item, speed)
    }

    fun toggleAutoPlay(chapter: QaidaChapter, speed: Float = 1.0f) {
        if (isAutoPlaying) {
            stopPlayback()
            return
        }
        if (chapter.items.isEmpty()) return
        isAutoPlaying = true
        autoPlayItems = chapter.items
        autoPlayIndex = 0
        startItemInternal(autoPlayItems.first(), speed)
    }

    fun updateSpeed(speed: Float) {
        activeSpeed = speed
        try {
            exoPlayer.setPlaybackSpeed(speed)
        } catch (_: Exception) {
        }
        try {
            ttsEngine?.setSpeechRate(speed)
        } catch (_: Exception) {
        }
    }

    fun clearNotice() {
        audioNotice = null
    }

    fun stopPlayback() {
        isAutoPlaying = false
        autoPlayItems = emptyList()
        playingItemId = null
        activeItem = null
        try {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
        } catch (_: Exception) {
        }
        try {
            ttsEngine?.stop()
        } catch (_: Exception) {
        }
    }

    fun speakPlainArabic(text: String, speed: Float = activeSpeed) {
        if (text.isBlank()) return
        val engine = ttsEngine
        if (engine == null || !ttsReady) {
            if (ttsMissingArabicVoice) {
                audioNotice = "Install Arabic Text-to-Speech voice in device settings to hear spoken examples."
            }
            return
        }
        try {
            stopPlayback()
            engine.setSpeechRate(speed)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "qaida_join_${System.currentTimeMillis()}")
        } catch (_: Exception) {
        }
    }

    fun openInstallArabicVoice() {
        try {
            val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
        } catch (_: Exception) {
            try {
                val settingsIntent = Intent("com.android.settings.TTS_SETTINGS").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(settingsIntent)
            } catch (_: Exception) {
            }
        }
    }

    fun release() {
        stopPlayback()
        mainHandler.removeCallbacksAndMessages(null)
        try {
            exoPlayer.release()
        } catch (_: Exception) {
        }
        try {
            ttsEngine?.stop()
            ttsEngine?.shutdown()
        } catch (_: Exception) {
        }
        ttsEngine = null
    }

    private fun startItemInternal(item: QaidaItem, speed: Float) {
        activeItem = item
        activeSpeed = speed
        playingItemId = item.id

        try {
            ttsEngine?.stop()
        } catch (_: Exception) {
        }

        val uris = item.playableMediaUris
        if (uris.isNotEmpty()) {
            try {
                exoPlayer.stop()
                exoPlayer.clearMediaItems()
                exoPlayer.setMediaItems(uris.map { MediaItem.fromUri(it) })
                exoPlayer.setPlaybackSpeed(speed)
                exoPlayer.prepare()
                exoPlayer.play()
                return
            } catch (e: Exception) {
                Log.w("QaidaAudioController", "Failed to start Media3 playback, using TTS", e)
            }
        }
        speakViaTts(item, speed)
    }

    private fun speakViaTts(item: QaidaItem, speed: Float) {
        val engine = ttsEngine
        if (engine == null || !ttsReady) {
            if (ttsMissingArabicVoice) {
                audioNotice = "Install Arabic Text-to-Speech voice in device settings to hear drill synthesis."
            }
            handleItemFinished(completedId = item.id)
            return
        }
        try {
            engine.setSpeechRate(speed)
            val speakResult = engine.speak(
                item.ttsText.ifBlank { item.arabic },
                TextToSpeech.QUEUE_FLUSH,
                null,
                item.id
            )
            if (speakResult == TextToSpeech.ERROR) {
                handleItemFinished(completedId = item.id)
            }
        } catch (_: Exception) {
            handleItemFinished(completedId = item.id)
        }
    }

    private fun handleItemFinished(completedId: String?) {
        if (completedId != null && activeItem?.id != null && completedId != activeItem?.id) {
            return
        }
        if (isAutoPlaying && autoPlayItems.isNotEmpty()) {
            val nextIdx = autoPlayIndex + 1
            if (nextIdx < autoPlayItems.size) {
                autoPlayIndex = nextIdx
                mainHandler.postDelayed({
                    if (isAutoPlaying && autoPlayIndex == nextIdx) {
                        startItemInternal(autoPlayItems[nextIdx], activeSpeed)
                    }
                }, 320L)
                return
            }
        }
        isAutoPlaying = false
        autoPlayItems = emptyList()
        playingItemId = null
    }
}

@Composable
fun rememberQaidaAudioController(): QaidaAudioController {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val controller = remember(context) { QaidaAudioController(context.applicationContext) }

    DisposableEffect(lifecycleOwner, controller) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                controller.stopPlayback()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            controller.release()
        }
    }
    return controller
}
