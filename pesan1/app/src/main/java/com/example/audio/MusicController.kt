package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.R
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MusicUiState(
    val hasInteracted: Boolean = false,
    val isPlaying: Boolean = false,
    val isMuted: Boolean = false,
    val volume: Float = 0.72f,
    val activeTrackLabel: String = "Twilight Rose Garden (Original)",
    val isCustomAiTrack: Boolean = false,
)

class MusicController(private val appContext: Context) {

    private val _state = MutableStateFlow(MusicUiState())
    val state: StateFlow<MusicUiState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var pausedByLifecycle = false

    fun startFromUserInteraction() {
        val current = _state.value
        if (current.hasInteracted && current.isPlaying) return

        ensureDefaultPrepared()
        _state.update { it.copy(hasInteracted = true, isPlaying = true) }
        applyVolume()
        try {
            mediaPlayer?.let { player ->
                if (!player.isPlaying) {
                    player.start()
                }
            }
        } catch (e: IllegalStateException) {
            Log.w(TAG, "Unable to start playback", e)
        }
    }

    fun playGeneratedFile(file: File, trackLabel: String) {
        releasePlayerOnly()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(file.absolutePath)
                isLooping = true
                prepare()
            }
            mediaPlayer = player
            _state.update {
                it.copy(
                    hasInteracted = true,
                    isPlaying = true,
                    isMuted = false,
                    activeTrackLabel = trackLabel,
                    isCustomAiTrack = true,
                )
            }
            applyVolume()
            player.start()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play generated AI audio file", e)
            switchToDefaultTrack()
        }
    }

    fun switchToDefaultTrack() {
        releasePlayerOnly()
        ensureDefaultPrepared()
        _state.update {
            it.copy(
                hasInteracted = true,
                isPlaying = true,
                activeTrackLabel = "Twilight Rose Garden (Original)",
                isCustomAiTrack = false,
            )
        }
        applyVolume()
        try {
            mediaPlayer?.start()
        } catch (e: IllegalStateException) {
            Log.w(TAG, "Unable to start default track", e)
        }
    }

    fun toggleMute() {
        val current = _state.value
        if (!current.hasInteracted) {
            startFromUserInteraction()
            return
        }
        _state.update { it.copy(isMuted = !it.isMuted) }
        applyVolume()
    }

    fun togglePlayPause() {
        val current = _state.value
        if (!current.hasInteracted) {
            startFromUserInteraction()
            return
        }
        val nextPlaying = !current.isPlaying
        _state.update { it.copy(isPlaying = nextPlaying) }
        try {
            mediaPlayer?.let { player ->
                if (nextPlaying) {
                    applyVolume()
                    if (!player.isPlaying) player.start()
                } else {
                    if (player.isPlaying) player.pause()
                }
            }
        } catch (e: IllegalStateException) {
            Log.w(TAG, "Unable to toggle playback", e)
        }
    }

    fun setVolume(newVolume: Float) {
        val clamped = newVolume.coerceIn(0f, 1f)
        _state.update {
            it.copy(
                volume = clamped,
                isMuted = if (clamped > 0.01f) false else it.isMuted
            )
        }
        applyVolume()
    }

    fun onLifecyclePause() {
        try {
            mediaPlayer?.let { player ->
                if (player.isPlaying) {
                    player.pause()
                    pausedByLifecycle = true
                }
            }
        } catch (e: IllegalStateException) {
            Log.w(TAG, "Pause on lifecycle failed", e)
        }
    }

    fun onLifecycleResume() {
        if (pausedByLifecycle && _state.value.isPlaying) {
            pausedByLifecycle = false
            try {
                applyVolume()
                mediaPlayer?.start()
            } catch (e: IllegalStateException) {
                Log.w(TAG, "Resume on lifecycle failed", e)
            }
        }
    }

    fun release() {
        releasePlayerOnly()
    }

    private fun releasePlayerOnly() {
        try {
            mediaPlayer?.stop()
        } catch (_: IllegalStateException) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    private fun ensureDefaultPrepared() {
        if (mediaPlayer != null) return
        try {
            val player = MediaPlayer.create(appContext, R.raw.universe_music)
            if (player != null) {
                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                player.isLooping = true
                mediaPlayer = player
            }
        } catch (e: Exception) {
            Log.w(TAG, "Audio resource could not be initialized; continuing silently", e)
        }
    }

    private fun applyVolume() {
        val s = _state.value
        val effective = if (s.isMuted) 0f else s.volume
        try {
            mediaPlayer?.setVolume(effective, effective)
        } catch (_: IllegalStateException) {
        }
    }

    companion object {
        private const val TAG = "MusicController"
    }
}
