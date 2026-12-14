package com.obidia.risetadaptiflayar

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
