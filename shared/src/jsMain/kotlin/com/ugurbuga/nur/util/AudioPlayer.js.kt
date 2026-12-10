package com.ugurbuga.nur.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

actual class AudioPlayer {
    actual fun play(url: String, onCompletion: () -> Unit) {}
    actual fun stop() {}
    actual fun isPlaying(): Boolean = false
}

@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    return remember { AudioPlayer() }
}
