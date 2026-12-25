package com.screenstudio

import android.content.Context
import android.graphics.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.*

object Clocks {
    private val colors = intArrayOf(Color.WHITE, 0xFF7DF9FF.toInt(), 0xFFFFD166.toInt(), 0xFFFF7AC6.toInt())
    private val fonts = arrayOf("sans-serif-thin", "sans-serif-black", "serif", "monospace", "cursive")
    // 5 fonts x 4 colours + 4 analog
    const val COUNT = 24

    fun prefs(c: Context) = c.getSharedPreferences("studio", Context.MODE_PRIVATE)
    fun style(c: Context) = prefs(c).getInt("style", 0).coerceIn(0, COUNT - 1)
    fun next(c: Context) = prefs(c).edit().putInt("style", (style(c) + 1) % COUNT).apply()

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    fun draw(canvas: Canvas, cx: Float, cy: Float, w: Float, style: Int) {
        val now = LocalDateTime.now()
        p.reset(); p.isAntiAlias = true
        p.textAlign = Paint.Align.CENTER
        p.setShadowLayer(8f, 0f, 2f, 0x99000000.toInt())
        if (style < 20) {
            p.color = colors[style % 4]
            p.typeface = Typeface.create(fonts[style / 4], Typeface.NORMAL)
            p.textSize = w * 0.22f
            canvas.drawText(now.format(DateTimeFormatter.ofPattern("HH:mm")), cx, cy, p)
        } else {
            p.color = colors[style - 20]
            val r = w * 0.2f
            p.style = Paint.Style.STROKE
            p.strokeCap = Paint.Cap.ROUND
            p.strokeWidth = r * 0.04f
            canvas.drawCircle(cx, cy - r * 0.4f, r, p)
            fun hand(turn: Double, len: Float, width: Float) {
                val a = turn * 2 * PI - PI / 2
                p.strokeWidth = r * width
                canvas.drawLine(cx, cy - r * 0.4f, cx + (cos(a) * r * len).toFloat(),
                    cy - r * 0.4f + (sin(a) * r * len).toFloat(), p)
            }
            hand((now.hour % 12 + now.minute / 60.0) / 12, 0.5f, 0.09f)
            hand(now.minute / 60.0, 0.75f, 0.06f)
            hand(now.second / 60.0, 0.85f, 0.02f)
            p.style = Paint.Style.FILL
        }
        p.typeface = Typeface.DEFAULT
        p.textSize = w * 0.045f
        canvas.drawText(now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")), cx, cy + w * 0.11f, p)
    }
}
