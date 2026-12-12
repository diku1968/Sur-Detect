package com.example.audio

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class AudioDecodedResult(
    val floatBuffer: FloatArray,
    val sampleRate: Int,
    val channels: Int,
    val durationMs: Long
)

class AudioDecoder(private val context: Context) {
    companion object {
        private const val TAG = "AudioDecoder"
    }

    suspend fun decodeUriToFloatArray(
        uri: Uri,
        onProgress: (Float) -> Unit = {}
    ): AudioDecodedResult {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (e: Exception) {
                // Ignore if not a persistable URI
            }

            extractor.setDataSource(context, uri, null)
            var audioTrackIndex = -1
            var format: MediaFormat? = null

            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    format = fmt
                    break
                }
            }

            if (audioTrackIndex < 0 || format == null) {
                throw IllegalArgumentException("No audio track found in the selected file.")
            }

            extractor.selectTrack(audioTrackIndex)

            val mime = format.getString(MediaFormat.KEY_MIME) ?: throw IllegalStateException("Unknown audio MIME type")
            val sampleRate = if (format.containsKey(MediaFormat.KEY_SAMPLE_RATE)) format.getInteger(MediaFormat.KEY_SAMPLE_RATE) else 44100
            val channels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) format.getInteger(MediaFormat.KEY_CHANNEL_COUNT) else 1
            val durationUs = if (format.containsKey(MediaFormat.KEY_DURATION)) {
                format.getLong(MediaFormat.KEY_DURATION)
            } else {
                0L
            }

            val decodedPcmBytes = mutableListOf<Byte>()

            // Handle uncompressed audio (WAV / PCM) directly via MediaExtractor without MediaCodec
            if (mime.equals("audio/raw", ignoreCase = true) || mime.contains("wav") || mime.contains("L16")) {
                Log.i(TAG, "Decoding uncompressed audio (WAV/PCM) directly via MediaExtractor")
                val buffer = ByteBuffer.allocate(65536)
                while (currentCoroutineContext().isActive) {
                    buffer.clear()
                    val sampleSize = extractor.readSampleData(buffer, 0)
                    if (sampleSize < 0) break
                    val chunk = ByteArray(sampleSize)
                    buffer.get(chunk)
                    decodedPcmBytes.addAll(chunk.toList())
                    if (durationUs > 0) {
                        val sampleTime = extractor.sampleTime
                        if (sampleTime > 0) {
                            onProgress((sampleTime.toFloat() / durationUs.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                    extractor.advance()
                    currentCoroutineContext().ensureActive()
                }
            } else {
                // Handle compressed audio (MP3, AAC, FLAC, M4A) via MediaCodec
                Log.i(TAG, "Decoding compressed audio ($mime) via MediaCodec")
                codec = MediaCodec.createDecoderByType(mime)
                codec.configure(format, null, null, 0)
                codec.start()

                val bufferInfo = MediaCodec.BufferInfo()
                var isInputEOS = false
                var isOutputEOS = false
                val timeoutUs = 10000L

                while (!isOutputEOS && currentCoroutineContext().isActive) {
                    if (!isInputEOS) {
                        val inputBufferIndex = codec.dequeueInputBuffer(timeoutUs)
                        if (inputBufferIndex >= 0) {
                            val inputBuffer = codec.getInputBuffer(inputBufferIndex)
                            if (inputBuffer != null) {
                                val sampleSize = extractor.readSampleData(inputBuffer, 0)
                                if (sampleSize < 0) {
                                    codec.queueInputBuffer(inputBufferIndex, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                    isInputEOS = true
                                } else {
                                    val presentationTimeUs = extractor.sampleTime
                                    codec.queueInputBuffer(inputBufferIndex, 0, sampleSize, presentationTimeUs, 0)
                                    extractor.advance()
                                }
                            }
                        }
                    }

                    val outputBufferIndex = codec.dequeueOutputBuffer(bufferInfo, timeoutUs)
                    if (outputBufferIndex >= 0) {
                        val outputBuffer = codec.getOutputBuffer(outputBufferIndex)
                        if (outputBuffer != null && bufferInfo.size > 0) {
                            outputBuffer.position(bufferInfo.offset)
                            outputBuffer.limit(bufferInfo.offset + bufferInfo.size)
                            val chunk = ByteArray(bufferInfo.size)
                            outputBuffer.get(chunk)
                            decodedPcmBytes.addAll(chunk.toList())

                            if (durationUs > 0 && bufferInfo.presentationTimeUs > 0) {
                                val progress = (bufferInfo.presentationTimeUs.toFloat() / durationUs.toFloat()).coerceIn(0f, 1f)
                                onProgress(progress)
                            }
                        }
                        codec.releaseOutputBuffer(outputBufferIndex, false)

                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            isOutputEOS = true
                        }
                    }
                    currentCoroutineContext().ensureActive()
                }

                codec.stop()
                codec.release()
                codec = null
            }

            extractor.release()

            val pcmBytes = decodedPcmBytes.toByteArray()
            if (pcmBytes.isEmpty()) {
                throw IllegalArgumentException("Decoded audio buffer is empty.")
            }

            val shortBuffer = ByteBuffer.wrap(pcmBytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
            val shortArray = ShortArray(shortBuffer.remaining())
            shortBuffer.get(shortArray)

            val floatArray = FloatArray(shortArray.size)
            for (i in shortArray.indices) {
                floatArray[i] = shortArray[i] / 32768.0f
            }

            val calcDurationMs = if (durationUs > 0) {
                durationUs / 1000L
            } else {
                (floatArray.size.toLong() * 1000L) / (sampleRate * channels)
            }

            return AudioDecodedResult(
                floatBuffer = floatArray,
                sampleRate = sampleRate,
                channels = channels,
                durationMs = calcDurationMs
            )

        } catch (e: Exception) {
            try {
                codec?.stop()
                codec?.release()
            } catch (ignored: Exception) {}
            try {
                extractor.release()
            } catch (ignored: Exception) {}
            Log.e(TAG, "Failed to decode audio URI: $uri", e)
            throw e
        }
    }
}
