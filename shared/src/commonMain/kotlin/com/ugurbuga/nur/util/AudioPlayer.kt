package com.ugurbuga.nur.util

import androidx.compose.runtime.Composable

expect class AudioPlayer() {
    fun play(url: String, onCompletion: () -> Unit = {})
    fun stop()
    fun isPlaying(): Boolean
}

@Composable
expect fun rememberAudioPlayer(): AudioPlayer
