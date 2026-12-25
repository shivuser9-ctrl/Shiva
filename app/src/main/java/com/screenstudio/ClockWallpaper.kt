package com.screenstudio

import android.graphics.*
import android.os.*
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder

class ClockWallpaper : WallpaperService() {
    override fun onCreateEngine(): Engine = ClockEngine()

    private inner class ClockEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val bg = Paint()
        private var shown = false
        private val tick = Runnable { frame() }

        private fun frame() {
            handler.removeCallbacks(tick)
            if (!shown) return
            val c = surfaceHolder.lockCanvas() ?: return
            try {
                val w = c.width.toFloat()
                val h = c.height.toFloat()
                bg.shader = LinearGradient(0f, 0f, w, h, 0xFF0F0C29.toInt(), 0xFF5B3FA8.toInt(), Shader.TileMode.CLAMP)
                c.drawPaint(bg)
                Clocks.draw(c, w / 2, h * 0.5f, w, Clocks.style(this@ClockWallpaper))
            } finally {
                surfaceHolder.unlockCanvasAndPost(c)
            }
            handler.postDelayed(tick, 1000)
        }

        override fun onVisibilityChanged(visible: Boolean) { shown = visible; frame() }
        override fun onSurfaceChanged(h: SurfaceHolder, f: Int, w: Int, ht: Int) { frame() }
        override fun onSurfaceDestroyed(h: SurfaceHolder) { shown = false; handler.removeCallbacks(tick) }
    }
}
