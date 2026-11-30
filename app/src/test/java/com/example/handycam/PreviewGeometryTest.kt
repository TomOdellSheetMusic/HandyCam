package com.example.handycam

import com.example.handycam.presentation.cameracontrol.PreviewGeometry
import org.junit.Assert.assertEquals
import org.junit.Test

class PreviewGeometryTest {
    @Test fun portraitDisplayFillsWithRotatedLandscapeBuffer() {
        val (width, height) = PreviewGeometry.calculate(1080f, 2400f, 1920, 1080, 90, 0, false, true)
        assertEquals(1350f, width, 0.01f)
        assertEquals(2400f, height, 0.01f)
    }

    @Test fun landscapeDisplayFillsWithoutStretching() {
        val (width, height) = PreviewGeometry.calculate(2400f, 1080f, 1920, 1080, 90, 90, false, true)
        assertEquals(2400f, width, 0.01f)
        assertEquals(1350f, height, 0.01f)
    }

    @Test fun frontFacingAndSquareBuffersAreHandled() {
        val front = PreviewGeometry.calculate(1080f, 2400f, 1920, 1080, 270, 0, true, true)
        assertEquals(1080f / 1920f, front.first / front.second, 0.0001f)
        val square = PreviewGeometry.calculate(2400f, 1080f, 1000, 1000, 270, 90, true, true)
        assertEquals(2400f, square.first, 0.01f)
        assertEquals(2400f, square.second, 0.01f)
    }

    @Test fun fitShowsTheEntireLandscapeBuffer() {
        val (width, height) = PreviewGeometry.calculate(2400f, 1080f, 1920, 1080, 90, 90, false, false)
        assertEquals(1920f, width, 0.01f)
        assertEquals(1080f, height, 0.01f)
    }

    @Test fun fitShowsTheEntirePortraitBuffer() {
        val (width, height) = PreviewGeometry.calculate(1080f, 2400f, 1920, 1080, 90, 0, false, false)
        assertEquals(1080f, width, 0.01f)
        assertEquals(1920f, height, 0.01f)
    }

    @Test fun unknownBufferUsesAvailableBounds() {
        assertEquals(1080f to 2400f, PreviewGeometry.calculate(1080f, 2400f, 0, 0, 90, 0, false, true))
    }
}
