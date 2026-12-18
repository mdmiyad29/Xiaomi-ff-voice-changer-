package com.example.misecurityvoice

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.Toast
import androidx.core.app.NotificationCompat

class FloatingSidebarService : Service() {

    private lateinit var windowManager: WindowManager
    private var handleView: View? = null
    private var panelView: View? = null
    private lateinit var handleParams: WindowManager.LayoutParams
    private lateinit var panelParams: WindowManager.LayoutParams

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(101, createNotification())
        showHandle()
    }

    private fun createNotification(): Notification {
        val channelId = "game_turbo_overlay"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Game Turbo Floating Sidebar",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Game Turbo Sidebar চালু আছে")
            .setContentText("বাম কিনারায় কমলা হ্যান্ডেলে ট্যাপ বা সোয়াইপ করুন")
            .setSmallIcon(android.R.drawable.ic_menu_manage)
            .build()
    }

    @SuppressLint("ClickableViewAccessibility", "InflateParams")
    private fun showHandle() {
        if (handleView != null) return
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE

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
                    val dy = kotlin.math.abs(event.rawY - startY)
                    if (dx > 40 || (kotlin.math.abs(dx) < 15 && dy < 15)) {
                        showPanel()
                    }
                    true
                }
                else -> false
            }
        }

        windowManager.addView(handleView, handleParams)
    }

    @SuppressLint("InflateParams")
    private fun showPanel() {
        if (panelView != null) return
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE

        panelParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            x = 12
        }

        panelView = LayoutInflater.from(this).inflate(R.layout.overlay_panel, null)

        panelView?.findViewById<Button>(R.id.btnClosePanel)?.setOnClickListener {
            removePanel()
        }
        panelView?.findViewById<Button>(R.id.btnPresetNormal)?.setOnClickListener {
            Toast.makeText(this, "ভয়েস মোড: Normal", Toast.LENGTH_SHORT).show()
        }
        panelView?.findViewById<Button>(R.id.btnPresetGirl)?.setOnClickListener {
            Toast.makeText(this, "ভয়েস মোড: Girl / Sweet", Toast.LENGTH_SHORT).show()
        }
        panelView?.findViewById<Button>(R.id.btnPresetDeep)?.setOnClickListener {
            Toast.makeText(this, "ভয়েস মোড: Deep / Monster", Toast.LENGTH_SHORT).show()
        }
        panelView?.findViewById<Button>(R.id.btnOpenApp)?.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
            removePanel()
        }

        windowManager.addView(panelView, panelParams)
    }

    private fun removePanel() {
        panelView?.let {
            windowManager.removeView(it)
            panelView = null
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        removePanel()
        handleView?.let {
            windowManager.removeView(it)
            handleView = null
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
