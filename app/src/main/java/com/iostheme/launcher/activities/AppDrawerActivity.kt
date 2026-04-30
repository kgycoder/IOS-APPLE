package com.iostheme.launcher.activities

import android.app.WallpaperManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.iostheme.launcher.databinding.ActivityAppDrawerBinding
import com.iostheme.launcher.utils.*
import com.iostheme.launcher.widgets.AppDrawerAdapter

class AppDrawerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppDrawerBinding
    private lateinit var appManager: AppManager
    private lateinit var adapter: AppDrawerAdapter
    private var allApps = listOf<AppInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowUtils.setFullscreen(window)
        binding = ActivityAppDrawerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        appManager = AppManager(this)
        setupBackground()
        setupRecycler()
        setupSearch()
        setupDismissGesture()
        animateIn()
    }

    private fun setupBackground() {
        try {
            binding.drawerBlurBg.setImageDrawable(WallpaperManager.getInstance(this).drawable)
        } catch (e: Exception) {
            binding.drawerBlurBg.setBackgroundColor(0xFF1C1C2E.toInt())
        }
    }

    private fun setupRecycler() {
        allApps = appManager.getInstalledApps()
        adapter = AppDrawerAdapter(allApps) { app ->
            try { packageManager.getLaunchIntentForPackage(app.packageName)?.let { startActivity(it) } }
            catch (e: Exception) { /* ignore */ }
        }
        binding.rvApps.layoutManager = GridLayoutManager(this, 4)
        binding.rvApps.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString()?.lowercase() ?: ""
                val filtered = if (query.isEmpty()) allApps
                    else allApps.filter { it.label.lowercase().contains(query) }
                adapter.updateList(filtered)
            }
        })
    }

    private fun setupDismissGesture() {
        var startY = 0f
        binding.drawerRoot.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> { startY = event.rawY; false }
                MotionEvent.ACTION_UP -> {
                    if (event.rawY - startY > 120f) { dismissDrawer(); true } else false
                }
                else -> false
            }
        }
    }

    private fun animateIn() {
        binding.drawerRoot.translationY = 300f
        binding.drawerRoot.alpha = 0f
        binding.drawerRoot.animate().translationY(0f).alpha(1f).setDuration(350)
            .setInterpolator(android.view.animation.DecelerateInterpolator(2f)).start()
    }

    private fun dismissDrawer() {
        binding.drawerRoot.animate().translationY(300f).alpha(0f).setDuration(280).withEndAction { finish() }.start()
        overridePendingTransition(0, 0)
    }

    override fun onBackPressed() { dismissDrawer() }
}
