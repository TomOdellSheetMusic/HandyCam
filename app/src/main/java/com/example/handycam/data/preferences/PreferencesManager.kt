package com.example.handycam.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.handycam.data.model.AppSettings
import com.example.handycam.data.model.Appearance
import com.example.handycam.data.model.PreviewGesture
import com.example.handycam.data.model.StreamConfig
import com.example.handycam.data.model.ThemeMode
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "handycam_prefs")

/**
 * Centralized preferences manager using DataStore.
 * Provides type-safe, reactive access to all app settings.
 * This replaces scattered SharedPreferences calls throughout the app.
 */
class PreferencesManager(private val context: Context) {

    private val dataStore = context.dataStore

    // Preference keys
    private object PreferenceKeys {
        val HOST = stringPreferencesKey("host")
        val STREAMING_PORT = intPreferencesKey("streaming_port")
        val HTTP_PORT = intPreferencesKey("http_port")
        val WIDTH = intPreferencesKey("width")
        val HEIGHT = intPreferencesKey("height")
        val CAMERA = stringPreferencesKey("camera")
        val JPEG_QUALITY = intPreferencesKey("jpeg_quality")
        val FPS = intPreferencesKey("fps")
        val USE_AVC = booleanPreferencesKey("use_avc")
        val USE_HEVC = booleanPreferencesKey("use_hevc")
        val AVC_BITRATE = intPreferencesKey("avc_bitrate")
        val USE_SCREEN_CAPTURE = booleanPreferencesKey("use_screen_capture")
        val IS_STREAMING = booleanPreferencesKey("is_streaming")
        val THEME = stringPreferencesKey("theme")
        val DYNAMIC_COLORS = booleanPreferencesKey("dynamic_colors")
        val DISABLED_GESTURES = stringSetPreferencesKey("disabled_preview_gestures")
        val KEEP_SCREEN_ON = booleanPreferencesKey("preview_keep_screen_on")
        val GRID_SIZE = intPreferencesKey("preview_grid_size")
        val GRID_ENABLED = booleanPreferencesKey("preview_grid_enabled")
        val PREVIEW_FILL_SCREEN = booleanPreferencesKey("preview_fill_screen")
        val HTTPS_RUNNING = booleanPreferencesKey("https_running")
    }

    private val preferencesFlow = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }

    val appSettingsFlow: Flow<AppSettings> = preferencesFlow
        .map { preferences ->
            AppSettings(
                host = preferences[PreferenceKeys.HOST] ?: "0.0.0.0",
                streamingPort = preferences[PreferenceKeys.STREAMING_PORT] ?: 4747,
                httpPort = preferences[PreferenceKeys.HTTP_PORT] ?: 8080,
                camera = preferences[PreferenceKeys.CAMERA] ?: "back",
                isStreaming = preferences[PreferenceKeys.IS_STREAMING] ?: false,
                useScreenCapture = preferences[PreferenceKeys.USE_SCREEN_CAPTURE] ?: false
            )
        }

    val streamConfigFlow: Flow<StreamConfig> = preferencesFlow
        .map { preferences ->
            StreamConfig(
                width = preferences[PreferenceKeys.WIDTH] ?: 1920,
                height = preferences[PreferenceKeys.HEIGHT] ?: 1080,
                jpegQuality = preferences[PreferenceKeys.JPEG_QUALITY] ?: 85,
                fps = preferences[PreferenceKeys.FPS] ?: 30,
                useAvc = preferences[PreferenceKeys.USE_AVC] ?: true,
                avcBitrate = preferences[PreferenceKeys.AVC_BITRATE],
                useHevc = preferences[PreferenceKeys.USE_HEVC] ?: false
            )
        }

    val appearanceFlow = preferencesFlow.map { prefs ->
        Appearance(
            theme = ThemeMode.entries.firstOrNull { it.name == prefs[PreferenceKeys.THEME] } ?: ThemeMode.SYSTEM,
            dynamicColors = prefs[PreferenceKeys.DYNAMIC_COLORS] ?: true
        )
    }

    suspend fun updateTheme(theme: ThemeMode) {
        dataStore.edit { it[PreferenceKeys.THEME] = theme.name }
    }

    suspend fun updateDynamicColors(enabled: Boolean) {
        dataStore.edit { it[PreferenceKeys.DYNAMIC_COLORS] = enabled }
    }

    val previewGesturesFlow: Flow<Set<PreviewGesture>> = preferencesFlow.map { prefs ->
        val disabled = prefs[PreferenceKeys.DISABLED_GESTURES].orEmpty()
        PreviewGesture.entries.filterTo(mutableSetOf()) { it.name !in disabled }
    }

    suspend fun updatePreviewGesture(gesture: PreviewGesture, enabled: Boolean) {
        dataStore.edit { prefs ->
            val disabled = prefs[PreferenceKeys.DISABLED_GESTURES].orEmpty()
            prefs[PreferenceKeys.DISABLED_GESTURES] = if (enabled) disabled - gesture.name else disabled + gesture.name
        }
    }

    val keepScreenOnFlow = preferencesFlow.map { it[PreferenceKeys.KEEP_SCREEN_ON] ?: true }
    val gridSizeFlow = preferencesFlow.map { it[PreferenceKeys.GRID_SIZE]?.takeIf { n -> n in 2..4 } ?: 3 }
    val gridEnabledFlow = preferencesFlow.map { it[PreferenceKeys.GRID_ENABLED] ?: false }

    suspend fun updateKeepScreenOn(enabled: Boolean) {
        dataStore.edit { it[PreferenceKeys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun updateGridSize(size: Int) {
        require(size in 2..4)
        dataStore.edit { it[PreferenceKeys.GRID_SIZE] = size }
    }

    suspend fun updateGridEnabled(enabled: Boolean) {
        dataStore.edit { it[PreferenceKeys.GRID_ENABLED] = enabled }
    }

    val previewFillScreenFlow: Flow<Boolean> = preferencesFlow.map { it[PreferenceKeys.PREVIEW_FILL_SCREEN] ?: true }

    suspend fun updatePreviewFillScreen(fillScreen: Boolean) {
        dataStore.edit { it[PreferenceKeys.PREVIEW_FILL_SCREEN] = fillScreen }
    }

    suspend fun updateHost(host: String) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.HOST] = host
        }
    }

    suspend fun updateStreamingPort(port: Int) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.STREAMING_PORT] = port
        }
    }

    suspend fun updateHttpPort(port: Int) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.HTTP_PORT] = port
        }
    }

    suspend fun updateCamera(camera: String) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.CAMERA] = camera
        }
    }

    suspend fun updateStreamingState(isStreaming: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.IS_STREAMING] = isStreaming
        }
    }
    suspend fun updateHttpsRunningState(isRunning: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.HTTPS_RUNNING] = isRunning
        }
    }
    suspend fun updateStreamConfig(config: StreamConfig) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.WIDTH] = config.width
            preferences[PreferenceKeys.HEIGHT] = config.height
            preferences[PreferenceKeys.JPEG_QUALITY] = config.jpegQuality
            preferences[PreferenceKeys.FPS] = config.fps
            preferences[PreferenceKeys.USE_AVC] = config.useAvc
            preferences[PreferenceKeys.USE_HEVC] = config.useHevc
            config.avcBitrate?.let { preferences[PreferenceKeys.AVC_BITRATE] = it }
        }
    }

    suspend fun updateResolution(width: Int, height: Int) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.WIDTH] = width
            preferences[PreferenceKeys.HEIGHT] = height
        }
    }

    suspend fun updateJpegQuality(quality: Int) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.JPEG_QUALITY] = quality
        }
    }

    suspend fun updateFps(fps: Int) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.FPS] = fps
        }
    }

    suspend fun updateUseAvc(useAvc: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.USE_AVC] = useAvc
        }
    }

    suspend fun updateUseHevc(value: Boolean) {
        dataStore.edit { it[PreferenceKeys.USE_HEVC] = value }
    }

    suspend fun updateCodec(useAvc: Boolean, useHevc: Boolean) {
        dataStore.edit {
            it[PreferenceKeys.USE_AVC] = useAvc
            it[PreferenceKeys.USE_HEVC] = useHevc
        }
    }

    suspend fun updateAvcBitrate(bitrate: Int?) {
        dataStore.edit { preferences ->
            if (bitrate != null) {
                preferences[PreferenceKeys.AVC_BITRATE] = bitrate
            } else {
                preferences.remove(PreferenceKeys.AVC_BITRATE)
            }
        }
    }

    suspend fun updateUseScreenCapture(useScreenCapture: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.USE_SCREEN_CAPTURE] = useScreenCapture
        }
    }
}
