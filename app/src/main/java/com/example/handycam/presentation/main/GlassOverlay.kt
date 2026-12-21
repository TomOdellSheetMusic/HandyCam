package com.example.handycam.presentation.main

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.unit.dp

@Composable
internal fun GlassOverlay(
    modifier: Modifier,
    controls: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    val blurSupported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val backdrop = rememberGraphicsLayer()
    val surface = MaterialTheme.colorScheme.surface
    Box(modifier) {
        // Record only the scrolling content so the buttons stay sharp.
        val capture = if (blurSupported) Modifier.drawWithContent {
            backdrop.record { this@drawWithContent.drawContent() }
            drawLayer(backdrop)
        } else Modifier
        Box(Modifier.fillMaxSize().then(capture).background(surface)) { content() }
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().clipToBounds()) {
            if (blurSupported) {
                Box(
                    Modifier.matchParentSize()
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Black), endY = 14.dp.toPx()),
                                blendMode = BlendMode.DstIn
                            )
                        }
                        .blur(12.dp)
                        .drawBehind {
                            translate(top = size.height - backdrop.size.height) { drawLayer(backdrop) }
                        }
                )
            }
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                listOf(surface.copy(alpha = 0f), surface.copy(alpha = if (blurSupported) 0.48f else 0.8f))
            )))
            controls()
        }
    }
}
