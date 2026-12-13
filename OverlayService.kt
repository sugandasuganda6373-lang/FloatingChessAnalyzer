package com.example.floatingchess

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.widget.*

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: android.view.View? = null
    private lateinit var fenInput: EditText
    private lateinit var output: TextView
    private lateinit var engine: StockfishEngine

    override fun onCreate() {
        super.onCreate()
        engine = StockfishEngine(this)
        startForeground(41, notification())
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        buildPanel()
    }

    private fun notification(): Notification {
        val channelId = "chess_overlay"
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(channelId, "Chess analyzer", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        return Notification.Builder(this, channelId)
            .setContentTitle("Floating Chess Analyzer")
            .setContentText("Analyzer panel is running")
            .setSmallIcon(android.R.drawable.ic_menu_search)
            .build()
    }

    private fun buildPanel() {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(0xFFF3F3F3.toInt())
        }
        val title = TextView(this).apply {
            text = "FLOATING CHESS ANALYZER   ✕"
            textSize = 16f
            setTextColor(0xFF111111.toInt())
            setOnClickListener { stopSelf() }
        }
        box.addView(title)
        fenInput = EditText(this).apply {
            textSize = 12f
            hint = "Paste FEN position here"
            setText("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
        }
        box.addView(fenInput)
        val analyze = Button(this).apply {
            text = "Analyze best move"
            setOnClickListener {
                output.text = "Analyzing…"
                Thread {
                    val result = engine.analyze(fenInput.text.toString().trim())
                    Handler(Looper.getMainLooper()).post { output.text = result }
                }.start()
            }
        }
        box.addView(analyze)
        output = TextView(this).apply {
            text = "Enter a FEN position and tap Analyze."
            textSize = 14f
            setTextColor(0xFF111111.toInt())
        }
        box.addView(output)
        val close = Button(this).apply {
            text = "Close floating panel"
            setOnClickListener { stopSelf() }
        }
        box.addView(close)
        panel = box
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                   else WindowManager.LayoutParams.TYPE_PHONE
        val params = WindowManager.LayoutParams(
            (resources.displayMetrics.widthPixels * 0.88).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT, type,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL; y = 80 }
        wm.addView(box, params)
    }

    override fun onDestroy() {
        try { panel?.let { wm.removeView(it) } } catch (_: Exception) {}
        engine.close()
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
