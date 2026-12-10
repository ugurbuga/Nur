package com.ugurbuga.nur

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
