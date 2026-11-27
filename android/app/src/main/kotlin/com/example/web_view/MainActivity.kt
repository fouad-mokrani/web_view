package com.example.web_view

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

class MainActivity : FlutterActivity() {
    private val CHANNEL = "com.example.web_view/overlay"

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL)
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "hasPermission" -> {
                        result.success(Settings.canDrawOverlays(this))
                    }

                    "requestPermission" -> {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")
                        )
                        startActivity(intent)
                        result.success(true)
                    }

                    "showOverlay" -> {
                        if (!Settings.canDrawOverlays(this)) {
                            result.error(
                                "NO_PERMISSION",
                                "Overlay permission is not granted",
                                null
                            )
                            return@setMethodCallHandler
                        }
                        val url = call.argument<String>("url")
                            ?: "https://www.google.com"
                        val intent = Intent(
                            this,
                            FloatingWebViewService::class.java
                        ).apply {
                            putExtra("url", url)
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            startForegroundService(intent)
                        } else {
                            startService(intent)
                        }
                        result.success(true)
                    }

                    "closeOverlay" -> {
                        stopService(
                            Intent(this, FloatingWebViewService::class.java)
                        )
                        result.success(true)
                    }

                    else -> result.notImplemented()
                }
            }
    }
}