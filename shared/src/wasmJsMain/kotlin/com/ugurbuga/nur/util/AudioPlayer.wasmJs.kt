package com.ugurbuga.nur.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlin.js.ExperimentalWasmJsInterop

@OptIn(ExperimentalWasmJsInterop::class)
@Suppress("UNUSED_PARAMETER")
private fun playJsAudio(url: String, onEnded: () -> Unit): JsAny = js("""
    (() => {
        const audio = new Audio(url);
        audio.onended = () => { onEnded(); };
        audio.onerror = () => {};
        audio.play().catch(e => console.error(e));
        return audio;
    })()
""")

@OptIn(ExperimentalWasmJsInterop::class)
@Suppress("UNUSED_PARAMETER")
private fun stopJsAudio(audio: JsAny): Unit = js("""
    (() => {
        try {
            audio.pause();
            audio.currentTime = 0;
        } catch(e) {}
    })()
""")

actual class AudioPlayer {
    private var currentAudio: JsAny? = null
    private var completionCallback: (() -> Unit)? = null
    private var playingState = false

    @OptIn(ExperimentalWasmJsInterop::class)
    actual fun play(url: String, onCompletion: () -> Unit) {
        stop()
        if (url.isBlank()) return

        try {
            completionCallback = onCompletion
            playingState = true
            currentAudio = playJsAudio(url) {
                playingState = false
                val cb = completionCallback
                completionCallback = null
                cb?.invoke()
            }
        } catch (_: Throwable) {
            playingState = false
        }
    }

    @OptIn(ExperimentalWasmJsInterop::class)
    actual fun stop() {
        val audio = currentAudio
        if (audio != null) {
            try {
                stopJsAudio(audio)
            } catch (_: Throwable) {}
            currentAudio = null
        }
        playingState = false
        completionCallback = null
    }

    actual fun isPlaying(): Boolean = playingState
}

@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    return remember { AudioPlayer() }
}
