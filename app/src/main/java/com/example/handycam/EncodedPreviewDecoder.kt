package com.example.handycam

import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.media.MediaCodec
import android.media.MediaFormat
import android.util.Log
import java.io.ByteArrayOutputStream
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit

/** Decodes occasional existing keyframes only while a web preview is requested. */
internal class EncodedPreviewDecoder(private val deliver: (ByteArray, Int, Int) -> Unit) {
    private data class Frame(val data: ByteArray, val config: ByteArray, val hevc: Boolean, val width: Int, val height: Int)
    private val frames = ArrayBlockingQueue<Frame>(1)
    @Volatile private var worker: Thread? = null
    @Volatile private var lastOffer = 0L

    @Synchronized fun offer(data: ByteArray, config: ByteArray, hevc: Boolean, width: Int, height: Int) {
        val now = android.os.SystemClock.elapsedRealtime()
        if (now - lastOffer < 90 || width <= 0 || height <= 0) return
        lastOffer = now
        if (worker == null) {
            worker = Thread({ runDecoder() }, "WebPreviewDecoder").also { it.start() }
        }
        val frame = Frame(data, config, hevc, width, height)
        if (!frames.offer(frame)) {
            frames.poll()
            frames.offer(frame)
        }
    }

    @Synchronized fun stop() {
        worker?.interrupt()
        worker = null
        frames.clear()
        lastOffer = 0
    }

    private fun runDecoder() {
        var codec: MediaCodec? = null
        try {
            val first = frames.poll(1, TimeUnit.SECONDS) ?: return
            val mime = if (first.hevc) MediaFormat.MIMETYPE_VIDEO_HEVC else MediaFormat.MIMETYPE_VIDEO_AVC
            val decoder = MediaCodec.createDecoderByType(mime)
            codec = decoder
            val format = MediaFormat.createVideoFormat(mime, first.width, first.height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, android.media.MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
            }
            decoder.configure(format, null, null, 0)
            decoder.start()
            val info = MediaCodec.BufferInfo()
            fun input(bytes: ByteArray, flags: Int) {
                val index = decoder.dequeueInputBuffer(100_000)
                if (index >= 0) {
                    val buffer = decoder.getInputBuffer(index) ?: return
                    buffer.clear()
                    if (bytes.size <= buffer.remaining()) {
                        buffer.put(bytes)
                        decoder.queueInputBuffer(index, 0, bytes.size, System.nanoTime() / 1000, flags)
                    } else decoder.queueInputBuffer(index, 0, 0, 0, 0)
                }
            }
            input(first.config, MediaCodec.BUFFER_FLAG_CODEC_CONFIG)
            var frame: Frame? = first
            while (!Thread.currentThread().isInterrupted && frame != null) {
                input(frame.data, 0)
                val deadline = android.os.SystemClock.elapsedRealtime() + 200
                while (android.os.SystemClock.elapsedRealtime() < deadline) {
                    val index = decoder.dequeueOutputBuffer(info, 10_000)
                    if (index >= 0) {
                        try {
                            decoder.getOutputImage(index)?.use { image ->
                                val crop = image.cropRect
                                val scale = maxOf(1, (maxOf(crop.width(), crop.height()) + 319) / 320)
                                val w = ((crop.width() / scale) and -2).coerceAtLeast(2)
                                val h = ((crop.height() / scale) and -2).coerceAtLeast(2)
                                val nv21 = ByteArray(w * h * 3 / 2)
                                val planes = image.planes
                                fun sample(plane: android.media.Image.Plane, x: Int, y: Int): Byte {
                                    val buffer = plane.buffer
                                    return buffer.get(buffer.position() + y * plane.rowStride + x * plane.pixelStride)
                                }
                                for (y in 0 until h) for (x in 0 until w)
                                    nv21[y * w + x] = sample(planes[0], crop.left + x * scale, crop.top + y * scale)
                                var pos = w * h
                                for (y in 0 until h / 2) for (x in 0 until w / 2) {
                                    val sx = (crop.left + x * 2 * scale) / 2
                                    val sy = (crop.top + y * 2 * scale) / 2
                                    nv21[pos++] = sample(planes[2], sx, sy)
                                    nv21[pos++] = sample(planes[1], sx, sy)
                                }
                                val out = ByteArrayOutputStream()
                                YuvImage(nv21, ImageFormat.NV21, w, h, null).compressToJpeg(Rect(0, 0, w, h), 70, out)
                                deliver(out.toByteArray(), w, h)
                            }
                        } finally { decoder.releaseOutputBuffer(index, false) }
                        break
                    }
                }
                frame = frames.poll(3, TimeUnit.SECONDS)
            }
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        } catch (e: Exception) {
            Log.w("WebPreview", "Could not decode preview", e)
        } finally {
            try { codec?.stop() } catch (_: Exception) {}
            try { codec?.release() } catch (_: Exception) {}
            synchronized(this) {
                if (worker === Thread.currentThread()) worker = null
            }
        }
    }
}
