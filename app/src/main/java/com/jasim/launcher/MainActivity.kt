package com.jasim.launcher

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity() {

    private lateinit var clockText: TextView
    private lateinit var dateText: TextView
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(48, 90, 48, 40)
        }

        // Dot-matrix style clock
        clockText = TextView(this).apply {
            textSize = 64f
            setTextColor(Color.WHITE)
            typeface = Typeface.MONOSPACE
            letterSpacing = 0.15f
        }
        dateText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.LTGRAY)
            typeface = Typeface.MONOSPACE
            letterSpacing = 0.2f
            setPadding(6, 0, 0, 50)
        }
        root.addView(clockText)
        root.addView(dateText)

        // App grid
        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply { columnCount = 4 }
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        setContentView(root)
        startClock()
        loadApps(grid)
    }

    private fun startClock() {
        handler.post(object : Runnable {
            override fun run() {
                clockText.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                dateText.text = SimpleDateFormat("EEE  dd MMM", Locale.getDefault()).format(Date()).uppercase()
                handler.postDelayed(this, 1000)
            }
        })
    }

    private fun loadApps(grid: GridLayout) {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(intent, 0)
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }

        val grayFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
        val size = resources.displayMetrics.widthPixels / 4 - 70

        for (app in apps) {
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(10, 26, 10, 26)
                setOnClickListener {
                    val launch = packageManager.getLaunchIntentForPackage(app.activityInfo.packageName)
                    if (launch != null) startActivity(launch)
                }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(app.loadIcon(packageManager))
                colorFilter = grayFilter // monochrome Nothing style
                layoutParams = LinearLayout.LayoutParams(size, size)
            }
            val label = TextView(this).apply {
                text = app.loadLabel(packageManager)
                textSize = 11f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                maxLines = 1
                setPadding(0, 10, 0, 0)
            }
            item.addView(icon)
            item.addView(label)
            grid.addView(item, GridLayout.LayoutParams().apply {
                width = resources.displayMetrics.widthPixels / 4 - 24
            })
        }
    }

    override fun onBackPressed() {
        // Launcher: back button does nothing on home screen
    }
}
