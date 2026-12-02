package com.example.playback

import android.media.audiofx.Equalizer
import android.util.Log
import com.example.data.model.EqPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val TAG = "EqualizerManager"

data class EqualizerState(
    val isHardwareSupported: Boolean = false,
    val activePreset: EqPreset = EqPreset.FLAT,
    val bandLabels: List<String> = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz"),
    val bandLevelsMb: List<Int> = listOf(0, 0, 0, 0, 0),
    val minLevelMb: Int = -1500,
    val maxLevelMb: Int = 1500
)

object EqualizerManager {
    private var equalizer: Equalizer? = null
    private var attachedSessionId: Int = 0

    private val _state = MutableStateFlow(EqualizerState())
    val state: StateFlow<EqualizerState> = _state.asStateFlow()

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == attachedSessionId) return
        release()
        attachedSessionId = audioSessionId
        try {
            val eq = Equalizer(0, audioSessionId).apply {
                enabled = true
            }
            equalizer = eq
            val numBands = eq.numberOfBands.toInt().coerceIn(1, 5)
            val range = eq.bandLevelRange
            val minMb = range[0].toInt()
            val maxMb = range[1].toInt()
            val labels = (0 until numBands).map { idx ->
                val hz = eq.getCenterFreq(idx.toShort()) / 1000
                if (hz >= 1000) "${hz / 1000}kHz" else "${hz}Hz"
            }
            val currentBands = _state.value.bandLevelsMb.take(numBands).toMutableList()
            while (currentBands.size < numBands) currentBands.add(0)

            for (i in 0 until numBands) {
                val clamped = currentBands[i].coerceIn(minMb, maxMb).toShort()
                eq.setBandLevel(i.toShort(), clamped)
            }

            _state.update {
                it.copy(
                    isHardwareSupported = true,
                    bandLabels = labels,
                    bandLevelsMb = currentBands,
                    minLevelMb = minMb,
                    maxLevelMb = maxMb
                )
            }
            Log.d(TAG, "Equalizer attached to audioSessionId=$audioSessionId with $numBands bands")
        } catch (e: Exception) {
            Log.w(TAG, "Hardware Equalizer unavailable on this device/emulator: ${e.message}")
            _state.update { it.copy(isHardwareSupported = false) }
        }
    }

    fun applyPreset(preset: EqPreset) {
        val current = _state.value
        val count = current.bandLabels.size
        val levels = (0 until count).map { idx ->
            preset.bandOffsetsMb.getOrElse(idx) { 0 }
                .coerceIn(current.minLevelMb, current.maxLevelMb)
        }
        applyBandsToHardware(levels)
        _state.update {
            it.copy(
                activePreset = preset,
                bandLevelsMb = levels
            )
        }
    }

    fun setBandLevel(bandIndex: Int, levelMb: Int) {
        val current = _state.value
        if (bandIndex !in current.bandLevelsMb.indices) return
        val clamped = levelMb.coerceIn(current.minLevelMb, current.maxLevelMb)
        val updated = current.bandLevelsMb.toMutableList().apply {
            this[bandIndex] = clamped
        }
        try {
            equalizer?.setBandLevel(bandIndex.toShort(), clamped.toShort())
        } catch (e: Exception) {
            Log.w(TAG, "Failed setting EQ band $bandIndex: ${e.message}")
        }
        _state.update {
            it.copy(bandLevelsMb = updated)
        }
    }

    private fun applyBandsToHardware(levels: List<Int>) {
        val eq = equalizer ?: return
        try {
            val count = minOf(eq.numberOfBands.toInt(), levels.size)
            for (i in 0 until count) {
                eq.setBandLevel(i.toShort(), levels[i].toShort())
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed applying EQ preset: ${e.message}")
        }
    }

    fun release() {
        try {
            equalizer?.release()
        } catch (_: Exception) {
        } finally {
            equalizer = null
            attachedSessionId = 0
        }
    }
}
