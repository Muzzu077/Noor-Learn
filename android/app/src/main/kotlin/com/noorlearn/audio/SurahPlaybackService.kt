package com.noorlearn.audio

import android.app.PendingIntent
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.noorlearn.MainActivity
import com.noorlearn.R
import com.noorlearn.notifications.ReminderNotifications
import java.io.ByteArrayOutputStream

internal const val EXTRA_MEDIA_TARGET_ROUTE = "noor_media_target_route"
internal const val EXTRA_MEDIA_RECITER_NAME = "noor_media_reciter_name"
internal const val EXTRA_MEDIA_SURAH_NAME = "noor_media_surah_name"

internal fun buildSurahMediaItem(
    audioUrl: String,
    surahName: String,
    reciterName: String,
    targetRoute: String,
    artworkBytes: ByteArray? = null
): MediaItem {
    val safeSurah = surahName.ifBlank { "Qur'an Recitation" }
    val safeReciter = reciterName.ifBlank { "Noor Learn" }
    val safeRoute = targetRoute.ifBlank { "surah_list" }
    val extras = Bundle().apply {
        putString(EXTRA_MEDIA_TARGET_ROUTE, safeRoute)
        putString(EXTRA_MEDIA_RECITER_NAME, safeReciter)
        putString(EXTRA_MEDIA_SURAH_NAME, safeSurah)
    }
    val metadataBuilder = MediaMetadata.Builder()
        .setTitle(safeSurah)
        .setArtist(safeReciter)
        .setAlbumTitle("Noor Learn • Qur'an")
        .setExtras(extras)
    if (artworkBytes != null && artworkBytes.isNotEmpty()) {
        metadataBuilder.setArtworkData(artworkBytes, MediaMetadata.PICTURE_TYPE_FRONT_COVER)
    }
    return MediaItem.Builder()
        .setMediaId(audioUrl)
        .setUri(audioUrl)
        .setMediaMetadata(metadataBuilder.build())
        .build()
}

/**
 * Foreground Media3 MediaSessionService for continuous Qur'an Surah recitation.
 * Keeps audio playing smoothly when the app is minimized, in Recent Apps, or when the screen is locked,
 * and exposes system lockscreen / notification shade media controls with the Noor Learn emblem.
 */
class SurahPlaybackService : MediaSessionService() {

    private var player: ExoPlayer? = null
    private var mediaSession: MediaSession? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()

        val exoPlayer = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()

        exoPlayer.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val route = mediaItem?.mediaMetadata?.extras?.getString(EXTRA_MEDIA_TARGET_ROUTE)
                    ?.takeIf { it.isNotBlank() }
                    ?: "surah_list"
                updateSessionActivity(route)
            }
        })

        player = exoPlayer
        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setSessionActivity(createSessionPendingIntent("surah_list"))
            .build()

        // Match Noor Learn's crisp monochrome Rub el Hizb status-bar glyph on the media notification
        val notificationProvider = DefaultMediaNotificationProvider.Builder(this).build().apply {
            setSmallIcon(R.drawable.ic_launcher_monochrome)
        }
        setMediaNotificationProvider(notificationProvider)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    private fun updateSessionActivity(targetRoute: String) {
        mediaSession?.setSessionActivity(createSessionPendingIntent(targetRoute))
    }

    private fun createSessionPendingIntent(targetRoute: String): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(ReminderNotifications.EXTRA_TARGET_ROUTE, targetRoute)
        }
        return PendingIntent.getActivity(
            this,
            5101,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val currentPlayer = player
        // Keep playing when user switches to Recent Apps / backgrounds while reciting.
        // Only stop the service if playback is idle, ended, or paused.
        val shouldStop = currentPlayer == null ||
            !currentPlayer.playWhenReady ||
            currentPlayer.mediaItemCount == 0 ||
            currentPlayer.playbackState == Player.STATE_ENDED
        if (shouldStop) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        player = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        private var cachedArtworkPng: ByteArray? = null

        fun loadArtworkBytes(context: android.content.Context): ByteArray? {
            cachedArtworkPng?.let { return it }
            val bmp = ReminderNotifications.loadLogoBitmap(context.applicationContext) ?: return null
            return runCatching {
                val out = ByteArrayOutputStream()
                bmp.compress(Bitmap.CompressFormat.PNG, 92, out)
                val bytes = out.toByteArray()
                cachedArtworkPng = bytes
                bytes
            }.getOrNull()
        }
    }
}
