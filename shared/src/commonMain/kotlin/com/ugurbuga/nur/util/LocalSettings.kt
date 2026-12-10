package com.ugurbuga.nur.util

expect class LocalSettings() {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}
