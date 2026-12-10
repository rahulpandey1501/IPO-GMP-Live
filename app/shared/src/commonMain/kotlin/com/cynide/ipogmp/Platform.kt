package com.cynide.ipogmp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
