package com.example.handycam.presentation.main

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Exposure
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pinch
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.handycam.data.model.PreviewGesture
import com.example.handycam.data.model.ThemeMode
import com.example.handycam.presentation.cameracontrol.CameraControlViewModel

@Composable
internal fun SettingsTab(
    viewModel: CameraControlViewModel,
    mainViewModel: MainViewModel,
    bottomSpace: Dp,
    modifier: Modifier = Modifier
) {
    val streamingPort by mainViewModel.streamStateHolder.streamingPort.collectAsState()
    val httpPort by mainViewModel.streamStateHolder.httpPort.collectAsState()
    val streaming by mainViewModel.isStreaming.collectAsState()
    val serverRunning by mainViewModel.httpsRunning.collectAsState()
    val appearance by mainViewModel.appearance.collectAsState()
    val gestures by viewModel.previewGestures.collectAsState()
    val keepScreenOn by viewModel.keepScreenOn.collectAsState()
    val fillScreen by viewModel.previewFillScreen.collectAsState()
    val gridEnabled by viewModel.gridEnabled.collectAsState()

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).padding(bottom = bottomSpace),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Appearance", style = MaterialTheme.typography.titleMedium)
        ElevatedCard {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(12.dp)) {
                ThemeMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = appearance.theme == mode,
                        onClick = { mainViewModel.setTheme(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size)
                    ) {
                        Text(when (mode) {
                            ThemeMode.SYSTEM -> "System"
                            ThemeMode.LIGHT -> "Light"
                            ThemeMode.DARK -> "Dark"
                        })
                    }
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                SettingSwitch(
                    Icons.Default.Palette, "Dynamic colors", "Use colors from your wallpaper.",
                    appearance.dynamicColors, mainViewModel::setDynamicColors
                )
            }
        }
        Text("Connection", style = MaterialTheme.typography.titleMedium)
        ElevatedCard {
            PortSetting("Streaming port", streamingPort, httpPort, streaming,
                "Stop streaming to edit", mainViewModel::updateStreamingPort)
            HorizontalDivider(Modifier.padding(horizontal = 16.dp))
            PortSetting("Web control port", httpPort, streamingPort, serverRunning,
                "Stop the web server to edit", mainViewModel::updateHttpPort)
        }
        Text("Camera preview", style = MaterialTheme.typography.titleMedium)
        ElevatedCard {
            SettingSwitch(
                Icons.Default.LightMode, "Keep screen awake",
                "Prevent screen timeout while Preview is open.",
                keepScreenOn, viewModel::setKeepScreenOn
            )
            HorizontalDivider(Modifier.padding(start = 56.dp))
            SettingSwitch(
                Icons.Default.Fullscreen, "Fill screen",
                "Crop the preview to fill the display. Turn off to see the entire frame.",
                fillScreen, viewModel::setPreviewFillScreen
            )
            HorizontalDivider(Modifier.padding(start = 56.dp))
            SettingSwitch(
                Icons.Default.GridOn, "Framing grid",
                "Show guide lines in Preview only.",
                gridEnabled, viewModel::setGridEnabled
            )
            if (gridEnabled) {
                val gridSize by viewModel.gridSize.collectAsState()
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(12.dp)) {
                    for (size in 2..4) {
                        SegmentedButton(
                            selected = gridSize == size,
                            onClick = { viewModel.setGridSize(size) },
                            shape = SegmentedButtonDefaults.itemShape(size - 2, 3)
                        ) { Text("$size \u00d7 $size") }
                    }
                }
            }
        }
        Text("Touch controls in Preview", style = MaterialTheme.typography.titleMedium)
        Text(
            "These gestures change the live video. Turn them off to prevent accidental adjustments.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ElevatedCard {
            val tap = PreviewGesture.TAP_FOCUS in gestures
            SettingSwitch(
                Icons.Default.TouchApp, "Tap to focus",
                if (tap) "With autofocus on, tap a face or object to focus on it."
                else "Tapping won’t change focus. Autofocus still works.",
                tap
            ) { viewModel.setPreviewGesture(PreviewGesture.TAP_FOCUS, it) }
            HorizontalDivider(Modifier.padding(start = 56.dp))
            val pinch = PreviewGesture.PINCH_ZOOM in gestures
            SettingSwitch(
                Icons.Default.Pinch, "Zoom with two fingers",
                if (pinch) "Spread two fingers to zoom in. Pinch them together to zoom out."
                else "Pinching or spreading two fingers won’t change the zoom.",
                pinch
            ) { viewModel.setPreviewGesture(PreviewGesture.PINCH_ZOOM, it) }
            HorizontalDivider(Modifier.padding(start = 56.dp))
            val swipe = PreviewGesture.SWIPE_EXPOSURE in gestures
            SettingSwitch(
                Icons.Default.Exposure, "Swipe to adjust brightness",
                if (swipe) "Slide one finger up to brighten the video or down to darken it."
                else "Swiping up or down won’t change the video’s brightness.",
                swipe
            ) { viewModel.setPreviewGesture(PreviewGesture.SWIPE_EXPOSURE, it) }
        }
    }
}

@Composable
private fun PortSetting(
    title: String,
    port: Int,
    otherPort: Int,
    running: Boolean,
    lockedMessage: String,
    onSave: (Int) -> Unit
) {
    var editing by rememberSaveable(running) { mutableStateOf(false) }
    if (!editing || running) {
        ListItem(
            modifier = Modifier.clickable(enabled = !running) { editing = true },
            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            headlineContent = { Text(title) },
            supportingContent = if (running) ({ Text(lockedMessage) }) else null,
            trailingContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(port.toString(), style = MaterialTheme.typography.titleSmall)
                    if (!running) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        )
        return
    }

    val focus = remember { FocusRequester() }
    val bringIntoView = remember { BringIntoViewRequester() }
    val keyboardHeight = WindowInsets.ime.getBottom(LocalDensity.current)
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    var draft by rememberSaveable(port, stateSaver = TextFieldValue.Saver) {
        val text = port.toString()
        mutableStateOf(TextFieldValue(text, TextRange(0, text.length)))
    }
    val value = draft.text.toIntOrNull()
    val error = when {
        value == null || value !in 1..65535 -> "Enter a port from 1 to 65535."
        value == otherPort -> "This port is already used by the other service."
        else -> null
    }
    OutlinedTextField(
        value = draft,
        onValueChange = { if (it.text.all { digit -> digit in '0'..'9' }) draft = it },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
            .bringIntoViewRequester(bringIntoView)
            .focusRequester(focus)
            .onFocusChanged {
                if (focused && !it.isFocused) {
                    if (value != null && value != port && error == null) onSave(value)
                    editing = false
                }
                focused = it.isFocused
            },
        label = { Text(title) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { if (error == null) focusManager.clearFocus() }),
        isError = error != null,
        supportingText = if (error != null) ({ Text(error) }) else null,
        trailingIcon = {
            IconButton(enabled = error == null, onClick = { focusManager.clearFocus() }) {
                Icon(Icons.Default.Check, contentDescription = "Save port")
            }
        }
    )
    LaunchedEffect(focus) { focus.requestFocus() }
    LaunchedEffect(keyboardHeight, error) {
        if (keyboardHeight > 0) bringIntoView.bringIntoView()
    }
}

@Composable
private fun SettingSwitch(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        modifier = Modifier.toggleable(checked, role = Role.Switch, onValueChange = onCheckedChange),
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        headlineContent = { Text(title) },
        supportingContent = { Text(description) },
        trailingContent = { Switch(checked = checked, onCheckedChange = null) }
    )
}
