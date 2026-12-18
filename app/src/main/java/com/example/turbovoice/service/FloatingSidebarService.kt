package com.example.turbovoice.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.example.turbovoice.MainActivity
import com.example.turbovoice.R
import com.example.turbovoice.data.VoiceStateRepository
import com.example.turbovoice.model.VoicePreset
import com.example.turbovoice.util.GameLauncher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.abs

class FloatingSidebarService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private lateinit var windowManager: WindowManager
    private var handleView: View? = null
    private var panelView: View? = null
    private lateinit var handleParams: WindowManager.LayoutParams
    private lateinit var panelParams: WindowManager.LayoutParams

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(NOTIFICATION_ID, createNotification())
        VoiceStateRepository.setOverlayRunning(true)
        showHandle()
        observeVoiceState()
    }

    private fun observeVoiceState() {
        serviceScope.launch {
            VoiceStateRepository.state.collect { uiState ->
                val panel = panelView ?: return@collect
                panel.findViewById<TextView>(R.id.tvOverlayMicStatus)?.text = if (uiState.isMicActive) {
                    getString(R.string.mic_status_on)
                } else {
                    getString(R.string.mic_status_off)
                }
                panel.findViewById<ProgressBar>(R.id.pbOverlayAudioMeter)?.progress =
                    (uiState.audioLevel * 100).toInt().coerceIn(0, 100)

                val micButton = panel.findViewById<Button>(R.id.btnOverlayToggleMic)
                micButton?.backgroundTintList = ColorStateList.valueOf(
                    if (uiState.isMicActive) Color.parseColor("#DC2626")
                    else Color.parseColor("#FF6700")
                )

                val presetButtons = mapOf(
                    VoicePreset.NORMAL to R.id.btnPresetNormal,
                    VoicePreset.GIRL to R.id.btnPresetGirl,
                    VoicePreset.DEEP to R.id.btnPresetDeep,
                    VoicePreset.ROBOT to R.id.btnPresetRobot,
                    VoicePreset.CHIPMUNK to R.id.btnPresetKid,
                    VoicePreset.ECHO to R.id.btnPresetEcho
                )
                presetButtons.forEach { (preset, viewId) ->
                    val btn = panel.findViewById<Button>(viewId)
                    val isSelected = uiState.selectedPreset == preset
                    btn?.backgroundTintList = ColorStateList.valueOf(
                        if (isSelected) Color.parseColor("#FF6700") else Color.parseColor("#1E2736")
                    )
                    btn?.setTextColor(
                        if (isSelected) Color.WHITE else Color.parseColor("#F3F6FA")
                    )
                }
            }
        }
    }

    private fun createNotification(): Notification {
        val channelId = "game_turbo_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(getString(R.string.notif_text))
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    @SuppressLint("ClickableViewAccessibility", "InflateParams")
    private fun showHandle() {
        if (handleView != null) return
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        handleParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.START or Gravity.TOP
            x = 0
            y = 320
        }

        handleView = LayoutInflater.from(this).inflate(R.layout.overlay_handle, null)

        var startX = 0f
        var startY = 0f
        var initialY = 0

        handleView?.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX
                    startY = event.rawY
                    initialY = handleParams.y
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dy = (event.rawY - startY).toInt()
                    handleParams.y = initialY + dy
                    windowManager.updateViewLayout(handleView, handleParams)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    val dx = event.rawX - startX
                    val dy = abs(event.rawY - startY)
                    if (dx > 40 || (abs(dx) < 18 && dy < 18)) {
                        togglePanel()
                    }
                    true
                }
                else -> false
            }
        }

        windowManager.addView(handleView, handleParams)
    }

    private fun togglePanel() {
        if (panelView == null) showPanel() else removePanel()
    }

    @SuppressLint("InflateParams")
    private fun showPanel() {
        if (panelView != null) return
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        panelParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            x = 16
        }

        val view = LayoutInflater.from(this).inflate(R.layout.overlay_panel, null)

        view.findViewById<Button>(R.id.btnClosePanel)?.setOnClickListener {
            removePanel()
        }

        val presetBindings = listOf(
            R.id.btnPresetNormal to VoicePreset.NORMAL,
            R.id.btnPresetGirl to VoicePreset.GIRL,
            R.id.btnPresetDeep to VoicePreset.DEEP,
            R.id.btnPresetRobot to VoicePreset.ROBOT,
            R.id.btnPresetKid to VoicePreset.CHIPMUNK,
            R.id.btnPresetEcho to VoicePreset.ECHO
        )
        presetBindings.forEach { (btnId, preset) ->
            view.findViewById<Button>(btnId)?.setOnClickListener {
                VoiceStateRepository.selectPreset(preset)
                Toast.makeText(this, "ভয়েস মোড: ${preset.displayName}", Toast.LENGTH_SHORT).show()
            }
        }

        view.findViewById<Button>(R.id.btnOverlayToggleMic)?.setOnClickListener {
            val started = VoiceStateRepository.toggleMic(this)
            if (!started) {
                Toast.makeText(this, getString(R.string.toast_mic_permission_needed), Toast.LENGTH_SHORT).show()
            }
        }

        view.findViewById<Button>(R.id.btnOverlayLaunchFF)?.setOnClickListener {
            if (!GameLauncher.launchFreeFire(this)) {
                Toast.makeText(this, getString(R.string.toast_ff_not_installed), Toast.LENGTH_SHORT).show()
            }
            removePanel()
        }

        view.findViewById<Button>(R.id.btnOverlayRamBoost)?.setOnClickListener {
            VoiceStateRepository.triggerRamBoost()
            Toast.makeText(this, getString(R.string.toast_ram_boost), Toast.LENGTH_SHORT).show()
        }

        view.findViewById<Button>(R.id.btnOpenApp)?.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
            removePanel()
        }

        panelView = view
        windowManager.addView(view, panelParams)
    }

    private fun removePanel() {
        panelView?.let {
            windowManager.removeView(it)
            panelView = null
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
        VoiceStateRepository.setOverlayRunning(false)
        removePanel()
        handleView?.let {
            windowManager.removeView(it)
            handleView = null
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val NOTIFICATION_ID = 101
    }
}
