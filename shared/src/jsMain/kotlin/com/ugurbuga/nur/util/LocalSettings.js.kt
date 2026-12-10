package com.ugurbuga.nur.util

import kotlinx.browser.localStorage

actual class LocalSettings actual constructor() {
    actual fun getString(key: String): String? {
        return localStorage.getItem(key)
    }

    actual fun putString(key: String, value: String) {
        localStorage.setItem(key, value)
    }
}
