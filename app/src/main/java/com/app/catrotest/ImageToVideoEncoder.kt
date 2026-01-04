package com.app.catrotest

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.*
import android.net.Uri
import java.io.File

class ImageToVideoEncoder(private val context: Context) {

    fun encodeImagesToVideo(
        images: List<Uri>,
        outputFile: File,
        width: Int = 720,
        height: Int = 1280,
        frameRate: Int = 30,
        secondsPerImage: Int = 2
    ) {

        val format = MediaFormat.createVideoFormat(
            MediaFormat.MIMETYPE_VIDEO_AVC,
            width,
            height
        ).apply {
            setInteger(
                MediaFormat.KEY_COLOR_FORMAT,
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible
            )
            setInteger(MediaFormat.KEY_BIT_RATE, 2_000_000)
            setInteger(MediaFormat.KEY_FRAME_RATE, frameRate)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
        }

        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        codec.start()

        val muxer = MediaMuxer(
            outputFile.absolutePath,
            MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4
        )

        val bufferInfo = MediaCodec.BufferInfo()
        var trackIndex = -1
        var muxerStarted = false
        var presentationTimeUs = 0L
        val frameDurationUs = 1_000_000L / frameRate

        for (uri in images) {
            val bitmap = loadBitmap(uri, width, height)
            val frame = bitmapToYUV(bitmap)

            repeat(frameRate * secondsPerImage) {

                val inputIndex = codec.dequeueInputBuffer(10_000)
                if (inputIndex >= 0) {
                    val inputBuffer = codec.getInputBuffer(inputIndex)!!
                    inputBuffer.clear()
                    inputBuffer.put(frame)

                    codec.queueInputBuffer(
                        inputIndex,
                        0,
                        frame.size,
                        presentationTimeUs,
                        0
                    )
                    presentationTimeUs += frameDurationUs
                }

                var outputIndex = codec.dequeueOutputBuffer(bufferInfo, 10_000)
                while (outputIndex >= 0) {
                    val encodedData = codec.getOutputBuffer(outputIndex)!!

                    if (!muxerStarted) {
                        trackIndex = muxer.addTrack(codec.outputFormat)
                        muxer.start()
                        muxerStarted = true
                    }

                    muxer.writeSampleData(trackIndex, encodedData, bufferInfo)
                    codec.releaseOutputBuffer(outputIndex, false)
                    outputIndex = codec.dequeueOutputBuffer(bufferInfo, 0)
                }
            }
        }

        codec.stop()
        codec.release()
        muxer.stop()
        muxer.release()
    }

    private fun loadBitmap(uri: Uri, width: Int, height: Int): Bitmap {
        val input = context.contentResolver.openInputStream(uri)
        val bitmap = BitmapFactory.decodeStream(input!!)
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }

    private fun bitmapToYUV(bitmap: Bitmap): ByteArray {
        val width = bitmap.width
        val height = bitmap.height
        val yuv = ByteArray(width * height * 3 / 2)
        val argb = IntArray(width * height)
        bitmap.getPixels(argb, 0, width, 0, 0, width, height)

        var yIndex = 0
        var uvIndex = width * height

        for (j in 0 until height) {
            for (i in 0 until width) {
                val c = argb[j * width + i]
                val r = (c shr 16) and 0xff
                val g = (c shr 8) and 0xff
                val b = c and 0xff

                val y = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
                val u = (-0.169 * r - 0.331 * g + 0.5 * b + 128).toInt()
                val v = (0.5 * r - 0.419 * g - 0.081 * b + 128).toInt()

                yuv[yIndex++] = y.coerceIn(0, 255).toByte()

                if (j % 2 == 0 && i % 2 == 0) {
                    yuv[uvIndex++] = u.coerceIn(0, 255).toByte()
                    yuv[uvIndex++] = v.coerceIn(0, 255).toByte()
                }
            }
        }
        return yuv
    }
}
