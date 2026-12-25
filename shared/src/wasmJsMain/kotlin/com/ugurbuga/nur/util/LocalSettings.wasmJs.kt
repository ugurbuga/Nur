package com.ugurbuga.nur.util

import kotlin.js.ExperimentalWasmJsInterop

@OptIn(ExperimentalWasmJsInterop::class)
@Suppress("UNUSED_PARAMETER")
private fun getLocalStorageItem(key: String): String? = js("window.localStorage.getItem(key)")

@OptIn(ExperimentalWasmJsInterop::class)
@Suppress("UNUSED_PARAMETER")
private fun setLocalStorageItem(key: String, value: String): Unit = js("window.localStorage.setItem(key, value)")

actual class LocalSettings actual constructor() {
    actual fun getString(key: String): String? {
        return try {
            getLocalStorageItem(key)
        } catch (_: Throwable) {
            null
        }
    }

    actual fun putString(key: String, value: String) {
        try {
            setLocalStorageItem(key, value)
        } catch (_: Throwable) {}
    }
}
