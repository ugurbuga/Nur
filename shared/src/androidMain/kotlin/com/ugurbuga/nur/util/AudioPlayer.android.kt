package com.ugurbuga.nur.util

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember

actual class AudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var currentUrl: String? = null

    actual fun play(url: String, onCompletion: () -> Unit) {
        if (currentUrl == url && mediaPlayer?.isPlaying == true) {
            stop()
            return
        }
        stop()
        try {
            currentUrl = url
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                prepareAsync()
                setOnPreparedListener { start() }
                setOnCompletionListener {
                    currentUrl = null
                    onCompletion()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    actual fun stop() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        mediaPlayer = null
        currentUrl = null
    }

    actual fun isPlaying(): Boolean {
        return mediaPlayer?.isPlaying == true
    }
}

@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    val player = remember { AudioPlayer() }
    DisposableEffect(Unit) {
        onDispose {
            player.stop()
        }
    }
    return player
}
