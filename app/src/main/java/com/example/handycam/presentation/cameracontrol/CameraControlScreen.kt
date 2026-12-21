package com.example.handycam.presentation.cameracontrol

import android.app.Activity
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.widget.NumberPicker
import androidx.camera.core.FocusMeteringAction
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Exposure
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.handycam.data.model.PreviewGesture
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun CameraControlScreen(
    viewModel: CameraControlViewModel,
    onBack: () -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]
    val isStreaming by viewModel.isStreaming.collectAsState()
    val torchEnabled by viewModel.torchEnabled.collectAsState()
    val exposure by viewModel.exposure.collectAsState()
    val zoom by viewModel.zoom.collectAsState()
    val autoFocus by viewModel.autoFocus.collectAsState()
    val autoExposure by viewModel.autoExposure.collectAsState()
    val selectedCameraId by viewModel.streamStateHolder.camera.collectAsState()
    val whiteBalance by viewModel.whiteBalance.collectAsState()
    val whiteBalanceLocked by viewModel.whiteBalanceLocked.collectAsState()
    val zoomLocked by viewModel.zoomLocked.collectAsState()
    val gestures by viewModel.previewGestures.collectAsState()
    val keepScreenOn by viewModel.keepScreenOn.collectAsState()
    val gridEnabled by viewModel.gridEnabled.collectAsState()
    val previewFillScreen by viewModel.previewFillScreen.collectAsState()
    val cameras by viewModel.availableCameras.collectAsState()
    val useAvc by viewModel.useAvc.collectAsState()
    val encoderWidth by viewModel.encoderWidth.collectAsState()
    val encoderHeight by viewModel.encoderHeight.collectAsState()
    val sensorOrientation by viewModel.sensorOrientation.collectAsState()
    val frontFacing by viewModel.frontFacing.collectAsState()
    val avcExposureMin by viewModel.exposureMin.collectAsState()
    val avcExposureMax by viewModel.exposureMax.collectAsState()
    val avcExposureStep by viewModel.exposureStep.collectAsState()

    var showEvLabel by remember { mutableStateOf(false) }
    var focusRingVisible by remember { mutableStateOf(false) }
    var focusRingOffset by remember { mutableStateOf(Offset.Zero) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var showZoomLabel by remember { mutableStateOf(false) }
    var previewProviderToken by remember { mutableLongStateOf(0L) }

    LaunchedEffect(showZoomLabel) { if (showZoomLabel) { delay(1500); showZoomLabel = false } }

    var cameraWheelOpen by remember { mutableStateOf(false) }

    var dragStartY by remember { mutableFloatStateOf(0f) }
    var dragStartExposure by remember { mutableIntStateOf(0) }
    var isDragging by remember { mutableStateOf(false) }

    val whiteBalanceModes = remember {
        listOf(
            1 to "Auto",
            2 to "Incandescent",
            3 to "Fluorescent",
            4 to "Warm fluorescent",
            5 to "Daylight",
            6 to "Cloudy daylight",
            7 to "Twilight",
            8 to "Shade",
        )
    }

    val selectedCameraIndex = cameras.indexOfFirst { it.id == selectedCameraId }.let { if (it >= 0) it else 0 }

    val wbLockedUi = whiteBalanceLocked
    val zoomLockedUi = zoomLocked
    val focusLockedUi = !autoFocus
    val exposureLockedUi = !autoExposure

    fun shutterLabel(valueNs: Long): String {
        if (valueNs <= 0L) return "Auto"
        val seconds = valueNs / 1_000_000_000.0
        return if (seconds >= 1.0) "${"%.1f".format(locale, seconds)}s" else "1/${(1.0 / seconds).roundToInt().coerceAtLeast(1)}"
    }

    LaunchedEffect(showEvLabel) { if (showEvLabel) { delay(1500); showEvLabel = false } }
    LaunchedEffect(focusRingVisible) { if (focusRingVisible) { delay(700); focusRingVisible = false } }
    LaunchedEffect(isStreaming) { if (!isStreaming) onBack() }

    DisposableEffect(useAvc) {
        onDispose {
            if (useAvc) viewModel.setPreviewSurface(null)
        }
    }

    val currentProvider by rememberUpdatedState(previewViewRef?.surfaceProvider)
    val currentToken by rememberUpdatedState(previewProviderToken)
    val currentUseAvc by rememberUpdatedState(useAvc)
    DisposableEffect(Unit) {
        onDispose {
            if (!currentUseAvc) {
                viewModel.clearPreviewSurfaceProvider(currentProvider, currentToken)
            }
        }
    }

    val density = LocalDensity.current
    val view = LocalView.current
    LocalConfiguration.current // Recompose when the display rotates.
    val displayRotation = when (view.display?.rotation) {
        android.view.Surface.ROTATION_90 -> 90
        android.view.Surface.ROTATION_180 -> 180
        android.view.Surface.ROTATION_270 -> 270
        else -> 0
    }

    DisposableEffect(view, keepScreenOn) {
        val previousKeepScreenOn = view.keepScreenOn
        view.keepScreenOn = keepScreenOn
        onDispose { view.keepScreenOn = previousKeepScreenOn }
    }

    DisposableEffect(view) {
        val window = (view.context as Activity).window
        val controller = WindowCompat.getInsetsController(window, view)
        val previousBehavior = controller.systemBarsBehavior
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
        onDispose {
            controller.show(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = previousBehavior
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (useAvc) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Color.Black).clipToBounds()) {
                val density = LocalDensity.current
                val containerWidth = constraints.maxWidth.toFloat()
                val containerHeight = constraints.maxHeight.toFloat()
                val (viewWidth, viewHeight) = PreviewGeometry.calculate(
                    containerWidth, containerHeight, encoderWidth, encoderHeight,
                    sensorOrientation, displayRotation, frontFacing, previewFillScreen
                )

                AndroidView(
                    factory = { ctx ->
                        SurfaceView(ctx).also { surfaceView ->
                            if (encoderWidth > 0 && encoderHeight > 0) {
                                surfaceView.holder.setFixedSize(encoderWidth, encoderHeight)
                            }
                            surfaceView.holder.addCallback(object : SurfaceHolder.Callback {
                                override fun surfaceCreated(holder: SurfaceHolder) {
                                    viewModel.setPreviewSurface(holder.surface)
                                }

                                override fun surfaceChanged(
                                    holder: SurfaceHolder,
                                    format: Int,
                                    width: Int,
                                    height: Int
                                ) {
                                    viewModel.setPreviewSurface(holder.surface)
                                }

                                override fun surfaceDestroyed(holder: SurfaceHolder) {
                                    viewModel.setPreviewSurface(null)
                                }
                            })
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .requiredSize(
                            with(density) { viewWidth.toDp() },
                            with(density) { viewHeight.toDp() }
                        ),
                    update = { view ->
                        if (encoderWidth > 0 && encoderHeight > 0) {
                            view.holder.setFixedSize(encoderWidth, encoderHeight)
                        }
                    }
                )
            }
        } else {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).also { previewView ->
                        previewViewRef = previewView
                        previewProviderToken = viewModel.setPreviewSurfaceProvider(previewView.surfaceProvider)
                    }
                },
                update = { previewView ->
                    previewView.scaleType = if (previewFillScreen) PreviewView.ScaleType.FILL_CENTER else PreviewView.ScaleType.FIT_CENTER
                    if (!useAvc) {
                        previewProviderToken = viewModel.setPreviewSurfaceProvider(previewView.surfaceProvider)
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        if (gridEnabled) {
            val gridSize by viewModel.gridSize.collectAsState()
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cellWidth = size.width / gridSize
                val cellHeight = size.height / gridSize
                for (i in 1 until gridSize) {
                    drawLine(Color.White.copy(alpha = 0.38f), Offset(cellWidth * i, 0f), Offset(cellWidth * i, size.height), 1.5f)
                    drawLine(Color.White.copy(alpha = 0.38f), Offset(0f, cellHeight * i), Offset(size.width, cellHeight * i), 1.5f)
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(gestures, previewFillScreen, useAvc, encoderWidth, encoderHeight, sensorOrientation, displayRotation, frontFacing, autoFocus, autoExposure, zoomLockedUi, avcExposureMin, avcExposureMax) {
                    awaitPointerEventScope {
                        var lastSpan = 0f
                        var multiTouch = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val pointers = event.changes.filter { it.pressed }

                            // Ignore the remaining finger after a pinch until all fingers lift.
                            if (pointers.size >= 2) multiTouch = true
                            if (multiTouch) {
                                if (pointers.isEmpty()) multiTouch = false
                                if (pointers.size == 2 && !zoomLockedUi && PreviewGesture.PINCH_ZOOM in gestures) {
                                    val p0 = pointers[0].position
                                    val p1 = pointers[1].position
                                    val span = (p0 - p1).getDistance()
                                    if (lastSpan > 0f) {
                                        val scaleFactor = span / lastSpan
                                        val newZoom = (viewModel.zoom.value + (scaleFactor - 1f) * 0.5f).coerceIn(0f, 1f)
                                        viewModel.setZoom(newZoom)
                                    }
                                    lastSpan = span
                                    pointers.forEach { it.consume() }
                                    showZoomLabel = true
                                } else {
                                    lastSpan = 0f
                                }
                            } else {
                                lastSpan = 0f
                                val change = event.changes.firstOrNull() ?: continue

                                when {
                                    change.pressed && !change.previousPressed -> {
                                        dragStartY = change.position.y
                                        dragStartExposure = viewModel.exposure.value
                                        isDragging = false
                                    }

                                    change.pressed && change.previousPressed -> {
                                        val dy = dragStartY - change.position.y
                                        if (kotlin.math.abs(dy) > 40) {
                                            isDragging = true
                                            if (!autoExposure || PreviewGesture.SWIPE_EXPOSURE !in gestures) continue
                                            val range = viewModel.cameraStateHolder.cameraInfo
                                                ?.exposureState?.exposureCompensationRange
                                            val minEv = range?.lower ?: avcExposureMin
                                            val maxEv = range?.upper ?: avcExposureMax
                                            if (minEv != 0 || maxEv != 0) {
                                                val span = maxEv - minEv
                                                val delta = ((dy / size.height) * span).toInt()
                                                val newEv = (dragStartExposure + delta).coerceIn(minEv, maxEv)
                                                viewModel.setExposure(newEv)
                                                showEvLabel = true
                                            }
                                            change.consume()
                                        }
                                    }

                                    !change.pressed && change.previousPressed -> {
                                        if (!isDragging) {
                                            if (autoFocus && PreviewGesture.TAP_FOCUS in gestures) {
                                                if (useAvc) {
                                                    val (previewWidth, previewHeight) = PreviewGeometry.calculate(
                                                        size.width.toFloat(), size.height.toFloat(), encoderWidth, encoderHeight,
                                                        sensorOrientation, displayRotation, frontFacing, previewFillScreen
                                                    )
                                                    val normalizedX = (change.position.x + (previewWidth - size.width) / 2f) / previewWidth.coerceAtLeast(1f)
                                                    val normalizedY = (change.position.y + (previewHeight - size.height) / 2f) / previewHeight.coerceAtLeast(1f)
                                                    if (normalizedX !in 0f..1f || normalizedY !in 0f..1f) continue
                                                    viewModel.tapToFocus(normalizedX, normalizedY)
                                                } else {
                                                    val previewView = previewViewRef ?: return@awaitPointerEventScope
                                                    val point = previewView.meteringPointFactory.createPoint(change.position.x, change.position.y)
                                                    viewModel.tapToFocus(
                                                        FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF)
                                                            .setAutoCancelDuration(3_000, TimeUnit.MILLISECONDS)
                                                            .build()
                                                    )
                                                }
                                                focusRingOffset = change.position
                                                focusRingVisible = true
                                            }
                                        }
                                        isDragging = false
                                    }
                                }
                            }
                        }
                    }
                }
        )

        AnimatedVisibility(
            visible = focusRingVisible,
            enter = scaleIn(initialScale = 0.5f) + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.offset {
                IntOffset(
                    (focusRingOffset.x - with(density) { 48.dp.toPx() }).roundToInt(),
                    (focusRingOffset.y - with(density) { 48.dp.toPx() }).roundToInt()
                )
            }
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .border(2.dp, Color.White, CircleShape)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }

            val toolbarScrollState = rememberScrollState()
            val hasMoreAtStart = toolbarScrollState.value > 0
            val hasMoreAtEnd = toolbarScrollState.value < toolbarScrollState.maxValue

            Box(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            val fadeWidth = 20.dp.toPx().coerceAtMost(size.width / 2f)
                            val fadeLeft = if (layoutDirection == LayoutDirection.Ltr) hasMoreAtStart else hasMoreAtEnd
                            val fadeRight = if (layoutDirection == LayoutDirection.Ltr) hasMoreAtEnd else hasMoreAtStart
                            if (fadeLeft) {
                                drawRect(
                                    brush = Brush.horizontalGradient(listOf(Color.Transparent, Color.Black), endX = fadeWidth),
                                    size = androidx.compose.ui.geometry.Size(fadeWidth, size.height),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                            if (fadeRight) {
                                drawRect(
                                    brush = Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = size.width - fadeWidth, endX = size.width),
                                    topLeft = Offset(size.width - fadeWidth, 0f),
                                    size = androidx.compose.ui.geometry.Size(fadeWidth, size.height),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                        }
                        .horizontalScroll(toolbarScrollState),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.setPreviewFillScreen(!previewFillScreen) }) {
                        Icon(
                            imageVector = if (previewFillScreen) Icons.Filled.Fullscreen else Icons.Filled.FullscreenExit,
                            contentDescription = if (previewFillScreen) "Preview fills screen; switch to fit" else "Preview fits screen; switch to fill",
                            tint = Color.White
                        )
                    }

                    IconButton(onClick = { cameraWheelOpen = !cameraWheelOpen }) {
                        Icon(Icons.Filled.CameraAlt, contentDescription = "Switch camera", tint = Color.White)
                    }

                    IconButton(onClick = { viewModel.toggleTorch() }) {
                        Icon(
                            imageVector = if (torchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                            contentDescription = "Toggle torch",
                            tint = if (torchEnabled) Color.White else Color(0xFFFF5A5A)
                        )
                    }

                    IconButton(onClick = { viewModel.setGridEnabled(!gridEnabled) }) {
                        Icon(
                            imageVector = Icons.Filled.GridOn,
                            contentDescription = if (gridEnabled) "Disable grid" else "Enable grid",
                            tint = if (gridEnabled) Color.White else Color(0xFFFF5A5A)
                        )
                    }

                    IconButton(onClick = { showEvLabel = true; viewModel.setAutoExposure(!autoExposure) }) {
                        Icon(
                            imageVector = Icons.Filled.Exposure,
                            contentDescription = if (exposureLockedUi) "Exposure locked" else "Exposure unlocked",
                            tint = if (exposureLockedUi) Color(0xFFFF5A5A) else Color.White
                        )
                    }

                    IconButton(onClick = { showZoomLabel = true; viewModel.setZoomLocked(!zoomLockedUi) }) {
                        Icon(
                            imageVector = Icons.Filled.ZoomIn,
                            contentDescription = if (zoomLockedUi) "Zoom locked" else "Zoom unlocked",
                            tint = if (zoomLockedUi) Color(0xFFFF5A5A) else Color.White
                        )
                    }

                    if (useAvc) {
                        IconButton(onClick = { viewModel.setAutoFocus(!autoFocus) }) {
                            Icon(
                                imageVector = if (focusLockedUi) Icons.Filled.CenterFocusWeak else Icons.Filled.CenterFocusStrong,
                                contentDescription = if (focusLockedUi) "Focus locked" else "Focus unlocked",
                                tint = if (focusLockedUi) Color(0xFFFF5A5A) else Color.White
                            )
                        }
                    }

                    IconButton(onClick = { viewModel.setWhiteBalanceLocked(!wbLockedUi) }) {
                        Icon(
                            imageVector = Icons.Filled.ColorLens,
                            contentDescription = if (wbLockedUi) "White balance locked" else "White balance unlocked",
                            tint = if (wbLockedUi) Color(0xFFFF5A5A) else Color.White
                        )
                    }
                }
                if (hasMoreAtStart) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.align(Alignment.CenterStart).width(16.dp)
                    )
                }
                if (hasMoreAtEnd) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.align(Alignment.CenterEnd).width(16.dp)
                    )
                }
            }
        }

        if (cameraWheelOpen) {
            Surface(
                color = Color(0xD11A1A1A),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 72.dp, end = 12.dp)
            ) {
                WheelPickerPanel(
                    title = "Camera",
                    entries = cameras.map { it.displayName },
                    selectedIndex = selectedCameraIndex,
                    onSelected = { index -> cameras.getOrNull(index)?.let { viewModel.switchCamera(it.id) } },
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = showEvLabel && autoExposure,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
        ) {
            Surface(
                color = Color(0xCC000000),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = run {
                        val step = if (useAvc) avcExposureStep else
                            viewModel.cameraStateHolder.cameraInfo?.exposureState?.exposureCompensationStep?.toFloat() ?: 0f
                        if (step > 0f) "Exposure %+.1f EV".format(locale, exposure * step)
                        else "Exposure step $exposure"
                    },
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = showZoomLabel,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp)
        ) {
            Surface(
                color = Color(0xCC000000),
                shape = MaterialTheme.shapes.small
            ) {
                val minZoom = viewModel.cameraStateHolder.cameraInfo?.zoomState?.value?.minZoomRatio ?: 1f
                val maxZoom = viewModel.cameraStateHolder.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 8f
                val zoomRatio = minZoom + (maxZoom - minZoom) * zoom
                Text(
                    text = "${"%.1f".format(locale, zoomRatio)}x",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }

        if (!wbLockedUi) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("White balance", color = Color.White, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.weight(1f))
                        Text(
                            text = if (wbLockedUi) "Locked" else "Unlocked",
                            color = if (wbLockedUi) Color(0xFFFF5A5A) else Color.White,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    val currentWhiteBalanceIndex = whiteBalanceModes.indexOfFirst { it.first == whiteBalance }.let { if (it >= 0) it else 0 }
                    OutlinedButton(
                        onClick = {
                            val nextIndex = (currentWhiteBalanceIndex + 1) % whiteBalanceModes.size
                            viewModel.setWhiteBalance(whiteBalanceModes[nextIndex].first)
                        }
                    ) {
                        Text(whiteBalanceModes[currentWhiteBalanceIndex].second, color = Color.White)
                    }
                }
            }
        }
    }

}

@Composable
private fun WheelPickerPanel(
    title: String,
    entries: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, color = Color.White, style = MaterialTheme.typography.labelLarge)
        AndroidView(
            factory = { context ->
                NumberPicker(context).apply {
                    descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
                    wrapSelectorWheel = true
                    setOnValueChangedListener { _, _, newValue -> onSelected(newValue) }
                }
            },
            update = { picker ->
                val maxIndex = (entries.size - 1).coerceAtLeast(0)
                picker.minValue = 0
                picker.maxValue = maxIndex

                val newValues = entries.toTypedArray()
                val currentValues = picker.displayedValues
                if (currentValues == null || currentValues.size != newValues.size || !currentValues.contentEquals(newValues)) {
                    picker.displayedValues = null
                    picker.displayedValues = newValues
                }

                val safeIndex = selectedIndex.coerceIn(0, maxIndex)
                if (picker.value != safeIndex) {
                    picker.value = safeIndex
                }
            },
            modifier = Modifier.size(width = 160.dp, height = 220.dp)
        )
    }
}


