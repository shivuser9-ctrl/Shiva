package com.screenstudio

import android.app.Activity
import android.app.WallpaperManager
import android.content.*
import android.content.pm.ResolveInfo
import android.graphics.Canvas
import android.graphics.Color
import android.os.*
import android.provider.Settings
import android.view.*
import android.widget.*

class MainActivity : Activity() {
    private lateinit var grid: GridView
    private lateinit var clock: View
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() { clock.invalidate(); handler.postDelayed(this, 1000) }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        clock = object : View(this) {
            override fun onDraw(c: Canvas) =
                Clocks.draw(c, width / 2f, height * 0.65f, width.toFloat(), Clocks.style(context))
        }
        clock.setOnClickListener { Clocks.next(this); clock.invalidate() }

        val bar = LinearLayout(this)
        fun button(label: String, action: () -> Unit) = bar.addView(Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { open(action) }
        }, LinearLayout.LayoutParams(0, -2, 1f))
        button("Default home") { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
        button("Wallpaper") { startActivity(Intent(Intent.ACTION_SET_WALLPAPER)) }
        button("Lock clock") {
            startActivity(Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(this, ClockWallpaper::class.java)))
        }

        grid = GridView(this).apply { numColumns = 4; verticalSpacing = dp(16) }
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; fitsSystemWindows = true }
        root.addView(clock, LinearLayout.LayoutParams(-1, dp(220)))
        root.addView(grid, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(bar)
        setContentView(root)
    }

    private fun open(action: () -> Unit) {
        try { action() } catch (e: Exception) {
            Toast.makeText(this, "Yeh phone par nahi khul raha", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadApps() {
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(query, 0)
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        grid.adapter = object : ArrayAdapter<ResolveInfo>(this, 0, apps) {
            override fun getView(i: Int, old: View?, parent: ViewGroup): View {
                val t = old as? TextView ?: TextView(context).apply {
                    gravity = Gravity.CENTER
                    maxLines = 1
                    setTextColor(Color.WHITE)
                    setShadowLayer(6f, 0f, 2f, Color.BLACK)
                }
                val app = apps[i]
                t.text = app.loadLabel(packageManager)
                val icon = app.loadIcon(packageManager)
                icon.setBounds(0, 0, dp(52), dp(52))
                t.setCompoundDrawables(null, icon, null, null)
                return t
            }
        }
        grid.setOnItemClickListener { _, _, i, _ ->
            val a = apps[i].activityInfo
            open { startActivity(Intent(query).setClassName(a.packageName, a.name)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
    }

    override fun onResume() { super.onResume(); loadApps(); handler.post(tick) }
    override fun onPause() { super.onPause(); handler.removeCallbacks(tick) }

    @Deprecated("Home screen stays open on back")
    override fun onBackPressed() {}
}
