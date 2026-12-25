package com.ugurbuga.nur.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.w3c.dom.Audio

actual class AudioPlayer {
    private var currentAudio: Audio? = null
    private var completionCallback: (() -> Unit)? = null
    private var playingState = false

    actual fun play(url: String, onCompletion: () -> Unit) {
        stop()
        if (url.isBlank()) return

        try {
            completionCallback = onCompletion
            val audio = Audio(url)
            currentAudio = audio
            playingState = true

            audio.onended = {
                playingState = false
                val cb = completionCallback
                completionCallback = null
                cb?.invoke()
            }
            audio.onerror = { _, _, _, _, _ ->
                playingState = false
            }

            audio.play()
        } catch (_: Throwable) {
            playingState = false
        }
    }

    actual fun stop() {
        try {
            currentAudio?.pause()
            currentAudio?.currentTime = 0.0
            currentAudio = null
        } catch (_: Throwable) {}
        playingState = false
        completionCallback = null
    }

    actual fun isPlaying(): Boolean = playingState
}

@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    return remember { AudioPlayer() }
}
