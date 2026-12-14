package com.ugurbuga.nur.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItemDidPlayToEndTimeNotification
import platform.AVFoundation.currentItem
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.rate
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSURL
import platform.darwin.NSObject

actual class AudioPlayer {
    private var player: AVPlayer? = null
    private var observer: NSObject? = null

    actual fun play(url: String, onCompletion: () -> Unit) {
        stop()
        val nsUrl = NSURL.URLWithString(url) ?: return
        val newPlayer = AVPlayer.playerWithURL(nsUrl)
        player = newPlayer

        observer = NSNotificationCenter.defaultCenter.addObserverForName(
            name = AVPlayerItemDidPlayToEndTimeNotification,
            `object` = newPlayer.currentItem(),
            queue = null
        ) { _ ->
            onCompletion()
        } as? NSObject

        newPlayer.play()
    }

    actual fun stop() {
        observer?.let {
            NSNotificationCenter.defaultCenter.removeObserver(it)
            observer = null
        }
        player?.pause()
        player = null
    }

    actual fun isPlaying(): Boolean = (player?.rate() ?: 0f) != 0f
}

@Composable
actual fun rememberAudioPlayer(): AudioPlayer {
    return remember { AudioPlayer() }
}
