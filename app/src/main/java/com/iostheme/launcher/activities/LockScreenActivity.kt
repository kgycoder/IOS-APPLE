package com.iostheme.launcher.activities

import android.app.WallpaperManager
import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.iostheme.launcher.R
import com.iostheme.launcher.utils.WindowUtils
import java.text.SimpleDateFormat
import java.util.*

class LockScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowUtils.setFullscreen(window)
        setContentView(R.layout.activity_lock_screen)
        setupClock()
        setupWallpaper()
    }

    private fun setupClock() {
        val tvTime = findViewById<TextView>(R.id.tvLockTime)
        val tvDate = findViewById<TextView>(R.id.tvLockDate)
        val now = Calendar.getInstance()
        tvTime?.text = SimpleDateFormat("h:mm", Locale.getDefault()).format(now.time)
        tvDate?.text = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now.time)
    }

    private fun setupWallpaper() {
        try {
            val wm = WallpaperManager.getInstance(this)
            findViewById<android.widget.ImageView>(R.id.ivLockWallpaper)?.setImageDrawable(wm.drawable)
        } catch (e: Exception) { }
    }
}
