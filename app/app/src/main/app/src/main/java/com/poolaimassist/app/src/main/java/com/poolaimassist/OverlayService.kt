package com.poolaimassist

import android.app.Service
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout

class OverlayService : Service() {

    private lateinit var wm: WindowManager
    private var panel: View? = null
    private var guide: GuideView? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (panel != null) return START_STICKY

        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        val type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY

        guide = GuideView()

        val guideParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        wm.addView(guide, guideParams)

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xCC202020.toInt())

            addView(Button(this@OverlayService).apply {
                text = "Ángulo +"
                setOnClickListener {
                    guide?.angle = (guide?.angle ?: 0f) + 5f
                    guide?.invalidate()
                }
            })

            addView(Button(this@OverlayService).apply {
                text = "Ángulo -"
                setOnClickListener {
                    guide?.angle = (guide?.angle ?: 0f) - 5f
                    guide?.invalidate()
                }
            })

            addView(Button(this@OverlayService).apply {
                text = "Largo +"
                setOnClickListener {
                    guide?.lengthFactor =
                        ((guide?.lengthFactor ?: 0.5f) + 0.05f).coerceAtMost(0.95f)
                    guide?.invalidate()
                }
            })

            addView(Button(this@OverlayService).apply {
                text = "Cerrar"
                setOnClickListener { stopSelf() }
            })
        }

        panel = controls

        val panelParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 16
            y = 120
        }

        wm.addView(controls, panelParams)

        return START_STICKY
    }

    override fun onDestroy() {
        panel?.let { wm.removeView(it) }
        guide?.let { wm.removeView(it) }
        panel = null
        guide = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    inner class GuideView : View(this@OverlayService) {

        var angle = 0f
        var lengthFactor = 0.5f

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.GREEN
            strokeWidth = 5f
            style = Paint.Style.STROKE
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val cx = width * 0.5f
            val cy = height * 0.58f
            val length = height * lengthFactor

            val radians = Math.toRadians((angle - 90f).toDouble())

            val ex = cx + (kotlin.math.cos(radians) * length).toFloat()
            val ey = cy + (kotlin.math.sin(radians) * length).toFloat()

            canvas.drawLine(cx, cy, ex, ey, paint)
            canvas.drawCircle(cx, cy, 12f, paint)
        }
    }
}
