package com.ugurbuga.nur.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences

object AndroidContext {
    private var applicationContextRef: Context? = null

    var context: Context?
        get() = applicationContextRef
        set(value) {
            applicationContextRef = value?.applicationContext
        }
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
        if (key == SettingsKeys.KEY_SELECTED_DISTRICT_ID ||
            key == SettingsKeys.KEY_SELECTED_LOCATION_NAME ||
            key.startsWith(SettingsKeys.KEY_CACHED_PRAYER_TIMES_PREFIX)
        ) {
            AndroidContext.context?.let { ctx ->
                val intent = Intent("com.ugurbuga.nur.action.UPDATE_PRAYER_WIDGET")
                intent.`package` = ctx.packageName
                ctx.sendBroadcast(intent)
            }
        }
    }
}
