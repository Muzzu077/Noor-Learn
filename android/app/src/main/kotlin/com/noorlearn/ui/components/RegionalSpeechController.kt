package com.noorlearn.ui.components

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
import com.noorlearn.domain.model.AppLanguage
import java.util.Locale

private val LETTER_MP3_MAP: Map<Char, String> = mapOf(
    'ا' to "qaida_audio/alif.mp3",
    'أ' to "qaida_audio/alif.mp3",
    'إ' to "qaida_audio/alif.mp3",
    'آ' to "qaida_audio/alif.mp3",
    'ٱ' to "qaida_audio/alif.mp3",
    'ء' to "qaida_audio/hamza.mp3",
    'ؤ' to "qaida_audio/hamza.mp3",
    'ئ' to "qaida_audio/hamza.mp3",
    'ب' to "qaida_audio/ba.mp3",
    'ت' to "qaida_audio/taa.mp3",
    'ة' to "qaida_audio/taa.mp3",
    'ث' to "qaida_audio/tha.mp3",
    'ج' to "qaida_audio/jeem.mp3",
    'ح' to "qaida_audio/haa.mp3",
    'خ' to "qaida_audio/khaa.mp3",
    'د' to "qaida_audio/dal.mp3",
    'ذ' to "qaida_audio/dhal.mp3",
    'ر' to "qaida_audio/raa.mp3",
    'ز' to "qaida_audio/jaa.mp3",
    'س' to "qaida_audio/seen.mp3",
    'ش' to "qaida_audio/sheen.mp3",
    'ص' to "qaida_audio/saad.mp3",
    'ض' to "qaida_audio/dhaad.mp3",
    'ط' to "qaida_audio/toa.mp3",
    'ظ' to "qaida_audio/dhaa.mp3",
    'ع' to "qaida_audio/ain.mp3",
    'غ' to "qaida_audio/ghain.mp3",
    'ف' to "qaida_audio/faa.mp3",
    'ق' to "qaida_audio/qaaf.mp3",
    'ك' to "qaida_audio/kaaf.mp3",
    'ل' to "qaida_audio/laam.mp3",
    'م' to "qaida_audio/meem.mp3",
    'ن' to "qaida_audio/noon.mp3",
    'ه' to "qaida_audio/ha.mp3",
    'و' to "qaida_audio/waw.mp3",
    'ي' to "qaida_audio/yaa.mp3",
    'ى' to "qaida_audio/yaa.mp3"
)

internal fun arabicWordToLetterAssetUris(arabicText: String): List<String> {
    if (arabicText.isBlank()) return emptyList()
    val uris = mutableListOf<String>()
    for (ch in arabicText) {
        val asset = LETTER_MP3_MAP[ch]
        if (asset != null) {
            uris.add("asset:///$asset")
        }
    }
    return uris
}

@Stable
class RegionalSpeechController internal constructor(
    private val context: Context
) {
    var activeKey by mutableStateOf<String?>(null)
        private set

    var missingVoiceLanguage by mutableStateOf<AppLanguage?>(null)
        private set

    var speechNotice by mutableStateOf<String?>(null)
        private set

    private val mainHandler = Handler(Looper.getMainLooper())
    private var ttsEngine: TextToSpeech? = null
    private var ttsInitialized = false
    private var pendingFallbackArabic: String? = null
    private var pendingFallbackKey: String? = null
    private var pendingFallbackSpeed: Float = 0.72f

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        val attributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()
        setAudioAttributes(attributes, true)

        addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    activeKey = null
                    pendingFallbackArabic = null
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.w("RegionalSpeech", "Media3 playback error, trying TTS fallback: ${error.errorCodeName}")
                val fallbackText = pendingFallbackArabic
                val fallbackKey = pendingFallbackKey ?: "arabic_fallback"
                pendingFallbackArabic = null
                if (!fallbackText.isNullOrBlank()) {
                    speakArabicTtsInternal(fallbackKey, fallbackText, pendingFallbackSpeed)
                } else {
                    activeKey = null
                }
            }
        })
    }

    init {
        lateinit var engine: TextToSpeech
        engine = TextToSpeech(context.applicationContext) { status ->
            mainHandler.post {
                ttsInitialized = (status == TextToSpeech.SUCCESS)
                if (ttsInitialized) {
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) = Unit
                        override fun onDone(utteranceId: String?) {
                            mainHandler.post {
                                if (activeKey == utteranceId) activeKey = null
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            mainHandler.post {
                                if (activeKey == utteranceId) activeKey = null
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            mainHandler.post {
                                if (activeKey == utteranceId) activeKey = null
                            }
                        }
                    })
                }
            }
        }
        ttsEngine = engine
    }

    fun speakArabicWord(
        key: String,
        fullVowelArabic: String,
        qariAudioUrl: String? = null,
        speed: Float = 0.72f
    ) {
        if (activeKey == key) {
            stop()
            return
        }
        stop()
        if (fullVowelArabic.isBlank() && qariAudioUrl.isNullOrBlank()) return

        if (!qariAudioUrl.isNullOrBlank()) {
            try {
                activeKey = key
                pendingFallbackArabic = fullVowelArabic
                pendingFallbackKey = key
                pendingFallbackSpeed = speed
                exoPlayer.setMediaItem(MediaItem.fromUri(qariAudioUrl))
                exoPlayer.setPlaybackSpeed(1.0f)
                exoPlayer.prepare()
                exoPlayer.play()
                return
            } catch (e: Exception) {
                Log.w("RegionalSpeech", "Qari audio failed, falling back to slow full-harakat TTS", e)
            }
        }
        speakArabicTtsInternal(key, fullVowelArabic, speed)
    }

    fun spellArabicLetters(key: String, arabicText: String) {
        if (activeKey == key) {
            stop()
            return
        }
        stop()
        val uris = arabicWordToLetterAssetUris(arabicText)
        if (uris.isEmpty()) {
            speakArabicTtsInternal(key, arabicText, 0.65f)
            return
        }
        try {
            activeKey = key
            pendingFallbackArabic = arabicText
            pendingFallbackKey = key
            pendingFallbackSpeed = 0.65f
            exoPlayer.setMediaItems(uris.map { MediaItem.fromUri(it) })
            exoPlayer.setPlaybackSpeed(0.88f)
            exoPlayer.prepare()
            exoPlayer.play()
        } catch (e: Exception) {
            Log.w("RegionalSpeech", "Asset letter spelling failed, using slow TTS", e)
            speakArabicTtsInternal(key, arabicText, 0.65f)
        }
    }

    fun speakTranslation(
        key: String,
        text: String,
        language: AppLanguage,
        speed: Float = 0.92f
    ) {
        if (activeKey == key) {
            stop()
            return
        }
        stop()
        val cleanText = text.replace(Regex("<[^>]*>"), " ").replace(Regex("\\s+"), " ").trim()
        if (cleanText.isBlank()) return

        val engine = ttsEngine
        if (engine == null || !ttsInitialized) {
            speechNotice = "Speech engine is initializing. Please try again."
            return
        }

        val candidates = when (language) {
            AppLanguage.ENGLISH -> listOf(Locale.forLanguageTag("en-IN"), Locale.US, Locale.ENGLISH)
            AppLanguage.URDU -> listOf(Locale.forLanguageTag("ur-PK"), Locale.forLanguageTag("ur-IN"), Locale.forLanguageTag("hi-IN"))
            else -> listOf(language.toTtsLocale(), Locale.forLanguageTag(language.code))
        }

        var supported = false
        for (locale in candidates) {
            val res = engine.setLanguage(locale)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                supported = true
                break
            }
        }

        if (!supported) {
            missingVoiceLanguage = language
            speechNotice = "${language.nativeName} (${language.englishName}) offline speech voice is not downloaded on this phone yet."
            return
        }

        missingVoiceLanguage = null
        speechNotice = null
        activeKey = key
        try {
            engine.setSpeechRate(speed)
            engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, key)
        } catch (e: Exception) {
            Log.w("RegionalSpeech", "TTS speak failed", e)
            activeKey = null
        }
    }

    private fun speakArabicTtsInternal(key: String, text: String, speed: Float) {
        val clean = text.trim()
        if (clean.isBlank()) {
            activeKey = null
            return
        }
        val engine = ttsEngine
        if (engine == null || !ttsInitialized) {
            activeKey = null
            return
        }
        val primary = engine.setLanguage(Locale.forLanguageTag("ar-SA"))
        val ok = if (primary == TextToSpeech.LANG_MISSING_DATA || primary == TextToSpeech.LANG_NOT_SUPPORTED) {
            val sec = engine.setLanguage(Locale.forLanguageTag("ar"))
            sec != TextToSpeech.LANG_MISSING_DATA && sec != TextToSpeech.LANG_NOT_SUPPORTED
        } else true

        if (!ok) {
            speechNotice = "Install Arabic Text-to-Speech voice in Android Settings for spoken Arabic."
            activeKey = null
            return
        }
        activeKey = key
        try {
            engine.setSpeechRate(speed)
            engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, key)
        } catch (_: Exception) {
            activeKey = null
        }
    }

    fun openInstallVoiceData() {
        try {
            context.startActivity(
                Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent("com.android.settings.TTS_SETTINGS").apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            } catch (_: Exception) {
            }
        }
    }

    fun clearNotice() {
        speechNotice = null
        missingVoiceLanguage = null
    }

    fun stop() {
        activeKey = null
        pendingFallbackArabic = null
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

    fun release() {
        stop()
        mainHandler.removeCallbacksAndMessages(null)
        runCatching { exoPlayer.release() }
        runCatching { ttsEngine?.shutdown() }
        ttsEngine = null
    }
}

@Composable
fun rememberRegionalSpeechController(): RegionalSpeechController {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val controller = remember(context) { RegionalSpeechController(context.applicationContext) }

    DisposableEffect(lifecycleOwner, controller) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                controller.stop()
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
