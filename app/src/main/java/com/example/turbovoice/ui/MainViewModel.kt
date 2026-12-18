package com.example.turbovoice.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.turbovoice.R
import com.example.turbovoice.data.VoiceStateRepository
import com.example.turbovoice.data.VoiceUiState
import com.example.turbovoice.model.VoicePreset
import com.example.turbovoice.service.FloatingSidebarService
import com.example.turbovoice.util.GameLauncher
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    val voiceState: StateFlow<VoiceUiState> = VoiceStateRepository.state

    private val _isSidebarOpen = MutableStateFlow(false)
    val isSidebarOpen: StateFlow<Boolean> = _isSidebarOpen.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun openSidebar() {
        _isSidebarOpen.value = true
    }

    fun closeSidebar() {
        _isSidebarOpen.value = false
    }

    fun selectPreset(preset: VoicePreset) {
        VoiceStateRepository.selectPreset(preset)
    }

    fun updatePitch(pitch: Float) {
        VoiceStateRepository.setPitch(pitch)
    }

    fun updateFrequency(freqHz: Int) {
        VoiceStateRepository.setFrequency(freqHz)
    }

    fun hasRecordAudioPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun toggleMic(context: Context) {
        val started = VoiceStateRepository.toggleMic(context)
        if (!started) {
            emitMessage(context.getString(R.string.toast_mic_permission_needed))
        }
    }

    fun startOverlay(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            emitMessage(context.getString(R.string.toast_overlay_permission))
        } else {
            val serviceIntent = Intent(context, FloatingSidebarService::class.java)
            ContextCompat.startForegroundService(context, serviceIntent)
            emitMessage(context.getString(R.string.toast_overlay_started))
        }
    }

    fun stopOverlay(context: Context) {
        context.stopService(Intent(context, FloatingSidebarService::class.java))
        VoiceStateRepository.setOverlayRunning(false)
        emitMessage(context.getString(R.string.toast_overlay_stopped))
    }

    fun launchFreeFire(context: Context) {
        if (!GameLauncher.launchFreeFire(context)) {
            emitMessage(context.getString(R.string.toast_ff_not_installed))
        }
    }

    fun boostRam(context: Context) {
        VoiceStateRepository.triggerRamBoost()
        emitMessage(context.getString(R.string.toast_ram_boost))
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            _events.emit(message)
        }
    }
}
