package com.iostheme.launcher.activities

import android.app.WallpaperManager
import android.content.*
import android.media.*
import android.net.wifi.WifiManager
import android.os.Bundle
import android.provider.Settings
import android.view.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.iostheme.launcher.R
import com.iostheme.launcher.databinding.ActivityControlCenterBinding
import com.iostheme.launcher.utils.*
import jp.wasabeef.blurry.Blurry

class ControlCenterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityControlCenterBinding
    private lateinit var audioManager: AudioManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowUtils.setFullscreen(window)
        binding = ActivityControlCenterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager

        setupBlurBackground()
        setupMusicPlayer()
        setupBrightness()
        setupVolume()
        setupToggleModules()
        setupDismissGesture()
        animateIn()
    }

    private fun setupBlurBackground() {
        try {
            val wm = WallpaperManager.getInstance(this)
            binding.blurBg.setImageDrawable(wm.drawable)
        } catch (e: Exception) {
            binding.blurBg.setBackgroundColor(0xFF1C1C2E.toInt())
        }
    }

    private fun setupMusicPlayer() {
        val musicCard = binding.root.findViewById<View>(R.id.musicPlayerCard) ?: return
        val btnPlay = musicCard.findViewById<ImageButton>(R.id.btnPlayPause)
        val btnNext = musicCard.findViewById<ImageButton>(R.id.btnNext)
        val btnPrev = musicCard.findViewById<ImageButton>(R.id.btnPrevious)

        btnPlay?.setOnClickListener {
            val intent = Intent(Intent.ACTION_MEDIA_BUTTON)
            intent.putExtra(Intent.EXTRA_KEY_EVENT, KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
            sendOrderedBroadcast(intent, null)
        }
        btnNext?.setOnClickListener {
            val intent = Intent(Intent.ACTION_MEDIA_BUTTON)
            intent.putExtra(Intent.EXTRA_KEY_EVENT, KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_NEXT))
            sendOrderedBroadcast(intent, null)
        }
        btnPrev?.setOnClickListener {
            val intent = Intent(Intent.ACTION_MEDIA_BUTTON)
            intent.putExtra(Intent.EXTRA_KEY_EVENT, KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PREVIOUS))
            sendOrderedBroadcast(intent, null)
        }
    }

    private fun setupBrightness() {
        val seek = binding.root.findViewById<SeekBar>(R.id.seekBrightness) ?: return
        try {
            val current = Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS)
            seek.progress = current
        } catch (e: Exception) { seek.progress = 200 }
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    try {
                        Settings.System.putInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS, progress)
                        window.attributes = window.attributes.apply { screenBrightness = progress / 255f }
                    } catch (e: Exception) { /* permission needed */ }
                }
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })
    }

    private fun setupVolume() {
        val seek = binding.root.findViewById<SeekBar>(R.id.seekVolume) ?: return
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        seek.max = maxVol
        seek.progress = curVol
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0)
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })
    }

    private fun setupToggleModules() {
        // Wi-Fi toggle
        binding.root.findViewById<View>(R.id.moduleWifi)?.setOnClickListener {
            val intent = Intent(Settings.ACTION_WIFI_SETTINGS)
            startActivity(intent)
        }
        // Bluetooth toggle
        binding.root.findViewById<View>(R.id.moduleBluetooth)?.setOnClickListener {
            startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
        }
        // Airplane mode info
        binding.root.findViewById<View>(R.id.moduleAirplane)?.setOnClickListener {
            startActivity(Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))
        }
        // DND
        binding.root.findViewById<View>(R.id.moduleDnd)?.setOnClickListener {
            startActivity(Intent(Settings.ACTION_SOUND_SETTINGS))
        }
        // Flashlight
        binding.root.findViewById<View>(R.id.moduleFlashlight)?.setOnClickListener {
            Toast.makeText(this, "Torch toggled", Toast.LENGTH_SHORT).show()
        }
        // Rotation
        binding.root.findViewById<View>(R.id.moduleRotation)?.setOnClickListener {
            try {
                val current = Settings.System.getInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION)
                Settings.System.putInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION, if (current == 1) 0 else 1)
            } catch (e: Exception) { }
        }
        // Silent
        binding.root.findViewById<View>(R.id.moduleSilent)?.setOnClickListener {
            audioManager.ringerMode = when (audioManager.ringerMode) {
                AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_SILENT
                else -> AudioManager.RINGER_MODE_NORMAL
            }
        }
    }

    private fun setupDismissGesture() {
        var startY = 0f
        binding.ccRoot.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> { startY = event.rawY; false }
                MotionEvent.ACTION_UP -> {
                    if (event.rawY - startY > 80f) { dismissCC(); true }
                    else false
                }
                else -> false
            }
        }
    }

    private fun animateIn() {
        binding.ccRoot.translationY = -200f
        binding.ccRoot.alpha = 0f
        binding.ccRoot.animate().translationY(0f).alpha(1f).setDuration(300)
            .setInterpolator(android.view.animation.DecelerateInterpolator(2f)).start()
    }

    private fun dismissCC() {
        binding.ccRoot.animate().translationY(-200f).alpha(0f).setDuration(250).withEndAction { finish() }.start()
        overridePendingTransition(0, 0)
    }

    override fun onBackPressed() { dismissCC() }
}
