package com.rzgar.kurdcar

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaCodecInfo.COLOR_FormatSurface
import android.media.MediaFormat
import android.view.Surface
import java.io.OutputStream
import java.nio.ByteBuffer

class H264ProjectionEncoder(
    private val width: Int,
    private val height: Int,
    private val fps: Int,
    private val bitrate: Int,
    private val outputStream: OutputStream? = null
) {
    private var codec: MediaCodec? = null
    private var running = false

    fun start(): Surface {
        val format = MediaFormat.createVideoFormat(
            MediaFormat.MIMETYPE_VIDEO_AVC,
            width,
            height
        ).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
            setInteger(MediaFormat.KEY_FRAME_RATE, fps)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC).apply {
            configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        }
        val inputSurface = encoder.createInputSurface()
        encoder.start()

        codec = encoder
        running = true

        Thread { drainLoop() }.start()
        return inputSurface
    }

    private fun drainLoop() {
        val bufferInfo = MediaCodec.BufferInfo()
        val encoder = codec ?: return

        while (running) {
            val outIndex = try {
                encoder.dequeueOutputBuffer(bufferInfo, 10_000)
            } catch (_: IllegalStateException) {
                break
            }

            if (outIndex >= 0) {
                val outBuffer: ByteBuffer? = encoder.getOutputBuffer(outIndex)
                if (outBuffer != null && bufferInfo.size > 0 && outputStream != null) {
                    outBuffer.position(bufferInfo.offset)
                    outBuffer.limit(bufferInfo.offset + bufferInfo.size)
                    val bytes = ByteArray(bufferInfo.size)
                    outBuffer.get(bytes)
                    try {
                        outputStream.write(bytes)
                    } catch (_: Exception) {
                        running = false
                    }
                }
                encoder.releaseOutputBuffer(outIndex, false)
            }
        }
    }

    fun stop() {
        running = false
        try {
            codec?.stop()
        } catch (_: Exception) {
        }
        try {
            codec?.release()
        } catch (_: Exception) {
        }
        codec = null
    }
}
