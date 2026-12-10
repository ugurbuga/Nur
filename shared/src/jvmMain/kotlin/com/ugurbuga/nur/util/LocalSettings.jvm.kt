package com.ugurbuga.nur.util

import java.util.prefs.Preferences

actual class LocalSettings actual constructor() {
    private val prefs = Preferences.userRoot().node("nur_prefs")

    actual fun getString(key: String): String? {
        return prefs.get(key, null)
    }

    actual fun putString(key: String, value: String) {
        prefs.put(key, value)
    }
}
