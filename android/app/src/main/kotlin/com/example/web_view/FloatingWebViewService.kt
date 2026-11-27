package com.example.web_view

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout

class FloatingWebViewService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var windowContainer: LinearLayout
    private lateinit var webView: WebView
    private lateinit var layoutParams: WindowManager.LayoutParams
    private var isAttached = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(1, createNotification())
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (isAttached) {
            val url = intent?.getStringExtra("url")
            if (!url.isNullOrEmpty()) webView.loadUrl(url)
            return START_NOT_STICKY
        }
        val url = intent?.getStringExtra("url") ?: "https://www.google.com"
        showFloatingWebView(url)
        return START_NOT_STICKY
    }

    private fun createNotification(): Notification {
        val channelId = "floating_webview_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Floating WebView",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
        return Notification.Builder(this, channelId)
            .setContentTitle("Floating WebView is running")
            .setContentText("Displaying a web page in a floating window")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun setFocusable(focusable: Boolean) {
        if (!isAttached) return
        val nf = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        layoutParams.flags = if (focusable) layoutParams.flags and nf.inv() else layoutParams.flags or nf
        windowManager.updateViewLayout(windowContainer, layoutParams)
    }

    private fun showFloatingWebView(url: String) {
        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels
        val windowWidth = (screenWidth * 0.9).toInt()
        val windowHeight = (screenHeight * 0.75).toInt()

        windowContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = dp(18).toFloat()
                setColor(0xFF1E1E2E.toInt())
            }
            clipToOutline = true
            elevation = dp(12).toFloat()
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(8), dp(8))
            background = GradientDrawable().apply {
                cornerRadius = dp(14).toFloat()
                setColor(0xFF2A2A3E.toInt())
            }
        }

        val dragPill = View(this).apply {
            background = GradientDrawable().apply {
                cornerRadius = dp(4).toFloat()
                setColor(0xFF6B6B85.toInt())
            }
        }
        
        val pillWrapper = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, dp(40), 1f)
            setOnTouchListener(makeDragListener())
            addView(dragPill, FrameLayout.LayoutParams(dp(40), dp(6), Gravity.CENTER))
        }
        topBar.addView(pillWrapper)

        val backBtn = makeCircleButton(
            android.R.drawable.ic_media_previous,
            0xFF3B3B52.toInt()
        )
        backBtn.setOnClickListener {
            if (webView.canGoBack()) webView.goBack() else stopSelf()
        }
        topBar.addView(backBtn)

        val closeBtn = makeCircleButton(
            android.R.drawable.ic_menu_close_clear_cancel,
            0xFFE5484D.toInt()
        )
        closeBtn.setOnClickListener { stopSelf() }
        topBar.addView(closeBtn)

        windowContainer.addView(
            topBar,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            setBackgroundColor(Color.WHITE)
            webViewClient = WebViewClient()
            loadUrl(url)
        }

        webView.setOnTouchListener { _, _ ->
            setFocusable(true)
            false
        }

        windowContainer.addView(
            webView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        layoutParams = WindowManager.LayoutParams(
            windowWidth,
            windowHeight,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (screenWidth - windowWidth) / 2
            y = (screenHeight - windowHeight) / 2
            softInputMode =
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        }

        windowManager.addView(windowContainer, layoutParams)
        isAttached = true
    }

    private fun makeCircleButton(iconRes: Int, bgColor: Int): ImageButton {
        return ImageButton(this).apply {
            setImageResource(iconRes)
            setColorFilter(Color.WHITE)
            scaleType = ImageView.ScaleType.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(bgColor)
            }
            layoutParams = LinearLayout.LayoutParams(dp(36), dp(36)).apply {
                marginStart = dp(8)
            }
        }
    }

    private fun makeDragListener(): View.OnTouchListener {
        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var isDragging = false

        return View.OnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    setFocusable(false)
                    initialX = layoutParams.x
                    initialY = layoutParams.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    isDragging = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (Math.abs(dx) > 10 || Math.abs(dy) > 10) isDragging = true
                    if (isDragging) {
                        layoutParams.x = initialX + dx
                        layoutParams.y = initialY + dy
                        windowManager.updateViewLayout(windowContainer, layoutParams)
                    }
                    true
                }
                else -> isDragging
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isAttached) {
            try {
                windowManager.removeView(windowContainer)
            } catch (_: Exception) {
            }
            isAttached = false
        }
        if (::webView.isInitialized) webView.destroy()
    }
}