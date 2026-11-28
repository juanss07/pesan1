package com.example.ai

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.generationConfig
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

enum class LyriaModelOption(
    val modelId: String,
    val label: String,
    val subtitle: String,
    val timeoutMs: Long,
) {
    CLIP_30S(
        modelId = "lyria-3-clip-preview",
        label = "Clip (30s)",
        subtitle = "lyria-3-clip-preview",
        timeoutMs = 60_000L,
    ),
    PRO_FULL(
        modelId = "lyria-3-pro-preview",
        label = "Full Track",
        subtitle = "lyria-3-pro-preview",
        timeoutMs = 90_000L,
    ),
}

data class GeneratedMusicTrack(
    val audioFile: File,
    val prompt: String,
    val modelId: String,
    val notesOrLyrics: String?,
)

class LyriaMusicRepository(private val appContext: Context) {

    private val clipModel by lazy {
        Firebase.ai.generativeModel(
            modelName = LyriaModelOption.CLIP_30S.modelId,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO, ResponseModality.TEXT)
            },
        )
    }

    private val proModel by lazy {
        Firebase.ai.generativeModel(
            modelName = LyriaModelOption.PRO_FULL.modelId,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO, ResponseModality.TEXT)
            },
        )
    }

    suspend fun generateMusic(
        prompt: String,
        modelOption: LyriaModelOption,
    ): GeneratedMusicTrack {
        val model = when (modelOption) {
            LyriaModelOption.CLIP_30S -> clipModel
            LyriaModelOption.PRO_FULL -> proModel
        }

        val response = withTimeout(modelOption.timeoutMs) {
            model.generateContent(prompt)
        }

        val audioPart = response.inlineDataParts.firstOrNull { part ->
            part.mimeType.startsWith("audio/", ignoreCase = true)
        } ?: throw IllegalStateException(
            "Model (${modelOption.modelId}) did not return an audio track. ${response.text.orEmpty()}".trim()
        )

        val audioFile = withContext(Dispatchers.IO) {
            persistAudioFile(audioPart.inlineData, audioPart.mimeType, modelOption)
        }

        return GeneratedMusicTrack(
            audioFile = audioFile,
            prompt = prompt,
            modelId = modelOption.modelId,
            notesOrLyrics = response.text?.takeIf { it.isNotBlank() },
        )
    }

    private fun persistAudioFile(
        rawBytes: ByteArray,
        mimeType: String,
        modelOption: LyriaModelOption,
    ): File {
        val lowerMime = mimeType.lowercase()
        val isRawPcm = lowerMime.contains("pcm") || lowerMime.contains("l16")
        val ext = when {
            isRawPcm || lowerMime.contains("wav") -> "wav"
            lowerMime.contains("ogg") -> "ogg"
            lowerMime.contains("aac") || lowerMime.contains("mp4") -> "m4a"
            else -> "mp3"
        }

        val outFile = File(
            appContext.cacheDir,
            "lyria_${modelOption.name.lowercase()}_${System.currentTimeMillis()}.$ext"
        )

        FileOutputStream(outFile).use { fos ->
            if (isRawPcm) {
                val sampleRate = parseSampleRate(lowerMime) ?: 44100
                val channels = parseChannels(lowerMime) ?: 2
                fos.write(createWavHeader(rawBytes.size, sampleRate, channels, 16))
            }
            fos.write(rawBytes)
        }
        Log.d(TAG, "Saved generated audio (${rawBytes.size} bytes, $mimeType) to ${outFile.name}")
        return outFile
    }

    private fun parseSampleRate(mime: String): Int? =
        Regex("""rate=(\d+)""").find(mime)?.groupValues?.getOrNull(1)?.toIntOrNull()

    private fun parseChannels(mime: String): Int? =
        Regex("""channels=(\d+)""").find(mime)?.groupValues?.getOrNull(1)?.toIntOrNull()

    private fun createWavHeader(
        pcmDataSize: Int,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int,
    ): ByteArray {
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val blockAlign = (channels * bitsPerSample / 8).toShort()
        val totalDataLen = pcmDataSize + 36
        return ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(totalDataLen)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1.toShort()) // PCM
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign)
            putShort(bitsPerSample.toShort())
            put("data".toByteArray())
            putInt(pcmDataSize)
        }.array()
    }

    companion object {
        private const val TAG = "LyriaMusicRepository"
    }
}
