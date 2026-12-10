package com.ugurbuga.nur.util

import android.content.Context
import android.content.SharedPreferences

object AndroidContext {
    var context: Context? = null
}

actual class LocalSettings actual constructor() {
    private val prefs: SharedPreferences? by lazy {
        AndroidContext.context?.getSharedPreferences("nur_prefs", Context.MODE_PRIVATE)
    }

    actual fun getString(key: String): String? {
        return prefs?.getString(key, null)
    }

    actual fun putString(key: String, value: String) {
        prefs?.edit()?.putString(key, value)?.apply()
    }
}
