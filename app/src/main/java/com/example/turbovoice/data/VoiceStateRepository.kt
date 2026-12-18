package com.example.turbovoice.data

import android.content.Context
import com.example.turbovoice.audio.VoiceChangerEngine
import com.example.turbovoice.model.VoicePreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VoiceUiState(
    val selectedPreset: VoicePreset = VoicePreset.NORMAL,
    val pitchRate: Float = VoicePreset.NORMAL.defaultPitch,
    val frequencyHz: Int = VoicePreset.NORMAL.defaultFreqHz,
    val isMicActive: Boolean = false,
    val audioLevel: Float = 0f,
    val isOverlayRunning: Boolean = false,
    val ramBoostCount: Int = 0
)

object VoiceStateRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val engine = VoiceChangerEngine()

    private val _state = MutableStateFlow(VoiceUiState())
    val state: StateFlow<VoiceUiState> = _state.asStateFlow()

    init {
        scope.launch {
            engine.isRunning.collect { running ->
                _state.update { it.copy(isMicActive = running) }
            }
        }
        scope.launch {
            engine.audioLevel.collect { level ->
                _state.update { it.copy(audioLevel = level) }
            }
        }
    }

    fun selectPreset(preset: VoicePreset) {
        _state.update {
            it.copy(
                selectedPreset = preset,
                pitchRate = preset.defaultPitch,
                frequencyHz = preset.defaultFreqHz
            )
        }
        engine.updateParameters(preset, preset.defaultPitch, preset.defaultFreqHz)
    }

    fun setPitch(pitch: Float) {
        val clamped = pitch.coerceIn(0.65f, 1.45f)
        _state.update { it.copy(pitchRate = clamped) }
        val current = _state.value
        engine.updateParameters(current.selectedPreset, clamped, current.frequencyHz)
    }

    fun setFrequency(freqHz: Int) {
        val clamped = freqHz.coerceIn(350, 4500)
        _state.update { it.copy(frequencyHz = clamped) }
        val current = _state.value
        engine.updateParameters(current.selectedPreset, current.pitchRate, clamped)
    }

    fun toggleMic(context: Context): Boolean {
        return if (engine.isRunning.value) {
            engine.stop()
            true
        } else {
            val current = _state.value
            engine.updateParameters(current.selectedPreset, current.pitchRate, current.frequencyHz)
            engine.start(context)
        }
    }

    fun stopMic() {
        engine.stop()
    }

    fun setOverlayRunning(running: Boolean) {
        _state.update { it.copy(isOverlayRunning = running) }
    }

    fun triggerRamBoost() {
        System.gc()
        _state.update { it.copy(ramBoostCount = it.ramBoostCount + 1) }
    }
}
