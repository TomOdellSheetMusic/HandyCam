package com.example.handycam.data.model

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class PreviewGesture { TAP_FOCUS, PINCH_ZOOM, SWIPE_EXPOSURE }

data class Appearance(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColors: Boolean = true
)
