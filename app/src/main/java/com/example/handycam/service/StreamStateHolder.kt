package com.example.handycam.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Injectable singleton replacing the old SettingsManager.
 * Holds all runtime/live state as StateFlow streams.
 * Persistent settings (host, port, etc.) live in PreferencesManager/DataStore;
 * this class carries ephemeral in-memory state shared across components.
 */
@Singleton
class StreamStateHolder @Inject constructor() {

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _httpsRunning = MutableStateFlow(false)
    val httpsRunning: StateFlow<Boolean> = _httpsRunning.asStateFlow()

    private val _camera = MutableStateFlow("back")
    val camera: StateFlow<String> = _camera.asStateFlow()

    private val _cameraSwitchStatus = MutableStateFlow("")
    val cameraSwitchStatus: StateFlow<String> = _cameraSwitchStatus.asStateFlow()
    private val _requestedCamera = MutableStateFlow("")
    val requestedCamera: StateFlow<String> = _requestedCamera.asStateFlow()
    fun setCameraSwitchStatus(status: String, requested: String = "") {
        _requestedCamera.value = requested
        _cameraSwitchStatus.value = status
    }

    private val _streamingPort = MutableStateFlow(4747)
    val streamingPort: StateFlow<Int> = _streamingPort.asStateFlow()

    private val _httpPort = MutableStateFlow(8080)
    val httpPort: StateFlow<Int> = _httpPort.asStateFlow()

    private val _host = MutableStateFlow("0.0.0.0")
    val host: StateFlow<String> = _host.asStateFlow()

    private val _width = MutableStateFlow(1920)
    val width: StateFlow<Int> = _width.asStateFlow()

    private val _height = MutableStateFlow(1080)
    val height: StateFlow<Int> = _height.asStateFlow()

    private val _screenSize = MutableStateFlow<Pair<Int, Int>?>(null)
    val screenSize: StateFlow<Pair<Int, Int>?> = _screenSize.asStateFlow()
    fun setScreenSize(width: Int, height: Int) { _screenSize.value = width to height }

    private val _fps = MutableStateFlow(30)
    val fps: StateFlow<Int> = _fps.asStateFlow()

    private val _jpegQuality = MutableStateFlow(85)
    val jpegQuality: StateFlow<Int> = _jpegQuality.asStateFlow()

    private val _useAvc = MutableStateFlow(true)
    val useAvc: StateFlow<Boolean> = _useAvc.asStateFlow()

    private val _useHevc = MutableStateFlow(false)
    val useHevc: StateFlow<Boolean> = _useHevc.asStateFlow()
    fun setUseHevc(value: Boolean) { _useHevc.value = value }

    private val _useHdr = MutableStateFlow(false)
    val useHdr: StateFlow<Boolean> = _useHdr.asStateFlow()
    fun setUseHdr(value: Boolean) { _useHdr.value = value }

    private val _avcBitrate = MutableStateFlow(-1)
    val avcBitrate: StateFlow<Int> = _avcBitrate.asStateFlow()

    private val _useScreenCapture = MutableStateFlow(false)
    val useScreenCapture: StateFlow<Boolean> = _useScreenCapture.asStateFlow()

    // A short polling lease avoids retaining frames when no browser is viewing the preview.
    private val previewLeases = mutableMapOf<String, Long>()
    @Volatile private var previewJpeg: ByteArray? = null
    @Volatile var previewWidth = 0
        private set
    @Volatile var previewHeight = 0
        private set

    @Synchronized fun previewRequested(): Boolean {
        val now = android.os.SystemClock.elapsedRealtime()
        previewLeases.entries.removeAll { it.value <= now }
        return previewLeases.isNotEmpty()
    }

    @Synchronized fun requestPreview(client: String): ByteArray? {
        previewLeases[client] = android.os.SystemClock.elapsedRealtime() + 3000
        return previewJpeg
    }

    @Synchronized fun stopPreview(client: String) {
        previewLeases.remove(client)
        if (!previewRequested()) previewJpeg = null
    }

    fun offerPreviewJpeg(frame: ByteArray, width: Int, height: Int) {
        if (previewRequested()) {
            previewWidth = width
            previewHeight = height
            previewJpeg = frame
        } else if (previewJpeg != null) previewJpeg = null
    }

    @Synchronized fun clearPreview() {
        previewLeases.clear(); previewJpeg = null; previewWidth = 0; previewHeight = 0
    }

    // Camera controls (observed by StreamService to apply live changes)
    private val _torchEnabled = MutableStateFlow(false)
    val torchEnabled: StateFlow<Boolean> = _torchEnabled.asStateFlow()

    private val _autoFocus = MutableStateFlow(true)
    val autoFocus: StateFlow<Boolean> = _autoFocus.asStateFlow()

    private val _focusLocked = MutableStateFlow(false)
    val focusLocked: StateFlow<Boolean> = _focusLocked.asStateFlow()

    private val _exposure = MutableStateFlow(0)
    val exposure: StateFlow<Int> = _exposure.asStateFlow()

    private val _focus = MutableStateFlow(0)
    val focus: StateFlow<Int> = _focus.asStateFlow()

    private val _zoom = MutableStateFlow(0f)
    val zoom: StateFlow<Float> = _zoom.asStateFlow()

    private val _whiteBalance = MutableStateFlow(1)
    val whiteBalance: StateFlow<Int> = _whiteBalance.asStateFlow()

    private val _whiteBalanceLocked = MutableStateFlow(false)
    val whiteBalanceLocked: StateFlow<Boolean> = _whiteBalanceLocked.asStateFlow()

    private val _autoExposure = MutableStateFlow(true)
    val autoExposure: StateFlow<Boolean> = _autoExposure.asStateFlow()

    private val _iso = MutableStateFlow(0)
    val iso: StateFlow<Int> = _iso.asStateFlow()

    private val _isoLocked = MutableStateFlow(false)
    val isoLocked: StateFlow<Boolean> = _isoLocked.asStateFlow()

    private val _shutterSpeedNs = MutableStateFlow(0L)
    val shutterSpeedNs: StateFlow<Long> = _shutterSpeedNs.asStateFlow()

    private val _shutterLocked = MutableStateFlow(false)
    val shutterLocked: StateFlow<Boolean> = _shutterLocked.asStateFlow()

    private val _zoomLocked = MutableStateFlow(false)
    val zoomLocked: StateFlow<Boolean> = _zoomLocked.asStateFlow()

    private val _gridEnabled = MutableStateFlow(false)
    val gridEnabled: StateFlow<Boolean> = _gridEnabled.asStateFlow()

    // Setters
    fun setStreaming(value: Boolean) { _isStreaming.value = value }
    fun setHttpsRunning(value: Boolean) { _httpsRunning.value = value }
    fun setCamera(value: String) { _camera.value = value }
    fun setStreamingPort(value: Int) { _streamingPort.value = value }
    fun setHttpPort(value: Int) { _httpPort.value = value }
    fun setHost(value: String) { _host.value = value }
    fun setWidth(value: Int) { _width.value = value }
    fun setHeight(value: Int) { _height.value = value }
    fun setFps(value: Int) { _fps.value = value }
    fun setJpegQuality(value: Int) { _jpegQuality.value = value }
    fun setUseAvc(value: Boolean) { _useAvc.value = value }
    fun setAvcBitrate(value: Int) { _avcBitrate.value = value }
    fun setUseScreenCapture(value: Boolean) { _useScreenCapture.value = value }
    fun setTorchEnabled(value: Boolean) { _torchEnabled.value = value }
    fun setAutoFocus(value: Boolean) {
        if (!value) _focusLocked.value = false
        _autoFocus.value = value
    }
    fun setFocusLocked(value: Boolean) { _focusLocked.value = value }
    fun setExposure(value: Int) { _exposure.value = value }
    fun setFocus(value: Int) { _focus.value = value.coerceIn(0, 100) }
    fun setZoom(value: Float) { _zoom.value = value.coerceIn(0f, 1f) }
    fun setWhiteBalance(value: Int) { _whiteBalance.value = value }
    fun setWhiteBalanceLocked(value: Boolean) { _whiteBalanceLocked.value = value }
    fun setAutoExposure(value: Boolean) { _autoExposure.value = value }
    fun setIso(value: Int) { _iso.value = value.coerceAtLeast(0) }
    fun setIsoLocked(value: Boolean) { _isoLocked.value = value }
    fun setShutterSpeedNs(value: Long) { _shutterSpeedNs.value = value.coerceAtLeast(0L) }
    fun setShutterLocked(value: Boolean) { _shutterLocked.value = value }
    fun setZoomLocked(value: Boolean) { _zoomLocked.value = value }
    fun setGridEnabled(value: Boolean) { _gridEnabled.value = value }
}
