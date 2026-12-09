package com.example.handycam

internal object StreamActions {
    const val START = "com.example.handycam.ACTION_START"
    const val STOP = "com.example.handycam.ACTION_STOP"
    const val SET_CAMERA = "com.example.handycam.ACTION_SET_CAMERA"
    const val SET_PREVIEW_SURFACE = "com.example.handycam.ACTION_SET_PREVIEW_SURFACE"
    const val SET_FOCUS_LOCK = "com.example.handycam.ACTION_SET_FOCUS_LOCK"
    const val SET_FOCUS_POINT = "com.example.handycam.ACTION_SET_FOCUS_POINT"
}

internal object HttpServerActions {
    const val START = "com.example.handycam.ACTION_START_HTTPS_SERVER"
    const val STOP = "com.example.handycam.ACTION_STOP_HTTPS_SERVER"
}
