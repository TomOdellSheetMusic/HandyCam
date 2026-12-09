package com.example.handycam.data.model.api

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse(val success: Boolean, val message: String)

@Serializable
data class ServerStatus(
    val status: String,
    val streaming: Boolean,
    val port: Int,
    val uptime: Long
)

@Serializable
data class ServerInfo(val name: String, val version: String, val protocol: String)

@Serializable
data class CameraStatusResponse(
    val streaming: Boolean,
    val port: Int,
    val camera: String,
    val useScreenCapture: Boolean,
    val cameraSwitchStatus: String,
    val requestedCamera: String,
    val width: Int,
    val height: Int,
    val fps: Int,
    val maxFps: Int,
    val jpegQuality: Int,
    val useAvc: Boolean,
    val useHevc: Boolean,
    val zoom: Float,
    val zoomRatio: Float,
    val minZoomRatio: Float,
    val maxZoomRatio: Float,
    val zoomLocked: Boolean,
    val torchEnabled: Boolean,
    val autoFocus: Boolean,
    val focus: Int,
    val focusLocked: Boolean,
    val focusLockSupported: Boolean,
    val manualFocusSupported: Boolean,
    val autoExposure: Boolean,
    val exposure: Int,
    val exposureMin: Int,
    val exposureMax: Int,
    val exposureStep: Float,
    val avcBitrate: Int
)

@Serializable
data class CameraListItem(
    val id: String,
    val label: String,
    val facing: String,
    val focalDesc: String,
    val sensorId: String = ""
)
