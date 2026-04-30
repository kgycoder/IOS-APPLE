package com.iostheme.launcher.activities

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.*
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.iostheme.launcher.R
import com.iostheme.launcher.databinding.ActivityHomeBinding
import com.iostheme.launcher.utils.*
import com.iostheme.launcher.widgets.HomePageAdapter
import com.iostheme.launcher.receivers.PackageChangeReceiver
import java.text.SimpleDateFormat
import java.util.*

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var appManager: AppManager
    private lateinit var homePageAdapter: HomePageAdapter
    private val clockHandler = Handler(Looper.getMainLooper())
    private var packageReceiver: PackageChangeReceiver? = null

    private var touchStartY = 0f
    private var touchStartX = 0f
    private val SWIPE_THRESHOLD = 100f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowUtils.setFullscreen(window)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        appManager = AppManager(this)
        setupWallpaper()
        setupClock()
        setupAppGrid()
        setupDock()
        setupGestures()
        setupWidgets()
        registerPackageReceiver()
    }

    private fun setupWallpaper() {
        try {
            val wm = WallpaperManager.getInstance(this)
            binding.wallpaperView.setImageDrawable(wm.drawable)
        } catch (e: Exception) {
            binding.wallpaperView.setBackgroundColor(0xFF1C1C2E.toInt())
        }
    }

    private fun setupClock() {
        val clockRunnable = object : Runnable {
            override fun run() {
                updateDateTime()
                clockHandler.postDelayed(this, 1000)
            }
        }
        clockHandler.post(clockRunnable)
    }

    private fun updateDateTime() {
        val now = Calendar.getInstance()
        binding.tvTime.text = SimpleDateFormat("h:mm", Locale.getDefault()).format(now.time)
        binding.tvDate.text = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now.time)
    }

    private fun setupAppGrid() {
        val allApps = appManager.getInstalledApps()
        val pages = allApps.chunked(20)
        homePageAdapter = HomePageAdapter(this, pages) { appInfo -> launchApp(appInfo.packageName) }
        binding.appGrid.adapter = homePageAdapter
        binding.appGrid.orientation = ViewPager2.ORIENTATION_HORIZONTAL
        binding.appGrid.offscreenPageLimit = 2
        setupPageIndicator(pages.size)
        binding.appGrid.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) { updatePageIndicator(position) }
        })
    }

    private fun setupPageIndicator(count: Int) {
        binding.pageIndicator.removeAllViews()
        repeat(count) { i ->
            val dot = View(this).apply {
                val size = if (i == 0) dpToPx(8) else dpToPx(6)
                layoutParams = LinearLayout.LayoutParams(size, size).apply { setMargins(dpToPx(4), 0, dpToPx(4), 0) }
                background = GlassDrawable.createDot(context, i == 0)
            }
            binding.pageIndicator.addView(dot)
        }
    }

    private fun updatePageIndicator(selected: Int) {
        for (i in 0 until binding.pageIndicator.childCount) {
            val dot = binding.pageIndicator.getChildAt(i)
            val isSelected = i == selected
            val size = if (isSelected) dpToPx(8) else dpToPx(6)
            (dot.layoutParams as LinearLayout.LayoutParams).apply {
                width = size; height = size
            }
            dot.requestLayout()
            dot.background = GlassDrawable.createDot(this, isSelected)
        }
    }

    private fun setupDock() {
        val dockApps = appManager.getDockApps()
        binding.dockApps.removeAllViews()
        dockApps.forEach { app ->
            val iconView = layoutInflater.inflate(R.layout.item_app_icon, binding.dockApps, false)
            iconView.findViewById<ImageView>(R.id.ivAppIcon).setImageDrawable(app.icon)
            iconView.findViewById<TextView>(R.id.tvAppLabel).visibility = View.GONE
            iconView.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            iconView.setOnClickListener { launchApp(app.packageName) }
            IOSAnimator.applyIconPressAnimation(iconView)
            binding.dockApps.addView(iconView)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupGestures() {
        binding.rootLayout.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> { touchStartY = event.rawY; touchStartX = event.rawX; false }
                MotionEvent.ACTION_UP -> {
                    val dy = touchStartY - event.rawY
                    val dx = touchStartX - event.rawX
                    when {
                        dy > SWIPE_THRESHOLD && Math.abs(dy) > Math.abs(dx) -> { openAppDrawer(); true }
                        dy < -SWIPE_THRESHOLD && touchStartX > resources.displayMetrics.widthPixels * 0.5f -> { openControlCenter(); true }
                        else -> false
                    }
                }
                else -> false
            }
        }
        binding.rootLayout.setOnLongClickListener { enterEditMode(); true }
    }

    private fun setupWidgets() {
        val calDay = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        val calMonth = SimpleDateFormat("MMMM", Locale.getDefault()).format(Date())
        binding.root.findViewById<TextView>(R.id.tvCalendarDay)?.text = calDay.toString()
        binding.root.findViewById<TextView>(R.id.tvCalendarMonth)?.text = calMonth
    }

    private fun openAppDrawer() {
        startActivity(Intent(this, AppDrawerActivity::class.java))
        overridePendingTransition(R.anim.slide_up_in, R.anim.fade_stay)
    }

    private fun openControlCenter() {
        startActivity(Intent(this, ControlCenterActivity::class.java))
        overridePendingTransition(R.anim.slide_down_in, R.anim.fade_stay)
    }

    private fun enterEditMode() {
        homePageAdapter.setEditMode(true)
        IOSAnimator.startWiggle(binding.appGrid)
    }

    private fun launchApp(packageName: String) {
        try { packageManager.getLaunchIntentForPackage(packageName)?.let { startActivity(it) } }
        catch (e: Exception) { /* ignore */ }
    }

    private fun registerPackageReceiver() {
        packageReceiver = PackageChangeReceiver { appManager.refresh(); setupAppGrid() }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }
        registerReceiver(packageReceiver, filter)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (homePageAdapter.isEditMode()) {
            homePageAdapter.setEditMode(false)
            IOSAnimator.stopWiggle(binding.appGrid)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        clockHandler.removeCallbacksAndMessages(null)
        packageReceiver?.let { unregisterReceiver(it) }
    }

    private fun dpToPx(dp: Int) = (dp * resources.displayMetrics.density).toInt()
}
