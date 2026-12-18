package com.example.misecurityvoice

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        requestAppPermissions()

        webView = findViewById(R.id.webView)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }

        webView.addJavascriptInterface(object {
            @JavascriptInterface
            fun startOverlay() {
                runOnUiThread {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this@MainActivity)) {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")
                        )
                        startActivity(intent)
                        Toast.makeText(
                            this@MainActivity,
                            "অনুগ্রহ করে 'Display over other apps' অনুমতি চালু করুন।",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        val serviceIntent = Intent(this@MainActivity, FloatingSidebarService::class.java)
                        ContextCompat.startForegroundService(this@MainActivity, serviceIntent)
                        Toast.makeText(this@MainActivity, "ফ্লোটিং সাইডবার চালু হয়েছে!", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            @JavascriptInterface
            fun stopOverlay() {
                runOnUiThread {
                    stopService(Intent(this@MainActivity, FloatingSidebarService::class.java))
                    Toast.makeText(this@MainActivity, "ফ্লোটিং সাইডবার বন্ধ করা হয়েছে।", Toast.LENGTH_SHORT).show()
                }
            }

            @JavascriptInterface
            fun openFreeFire() {
                runOnUiThread {
                    val packages = listOf("com.dts.freefireth", "com.dts.freefiremax")
                    var launched = false
                    for (pkg in packages) {
                        val intent = packageManager.getLaunchIntentForPackage(pkg)
                        if (intent != null) {
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(intent)
                            launched = true
                            break
                        }
                    }
                    if (!launched) {
                        Toast.makeText(
                            this@MainActivity,
                            "ফোনে Free Fire বা Free Fire MAX ইনস্টল করা নেই।",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }, "AndroidBridge")

        webView.webViewClient = WebViewClient()
        webView.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) {
                runOnUiThread {
                    val hasAudioPermission = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasAudioPermission) request.grant(request.resources) else request.deny()
                }
            }
        }

        webView.loadUrl("file:///android_asset/index.html")
    }

    private fun requestAppPermissions() {
        val permissions = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}
