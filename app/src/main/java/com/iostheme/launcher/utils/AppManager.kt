package com.iostheme.launcher.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable
)

class AppManager(private val context: Context) {

    private var cachedApps: List<AppInfo> = emptyList()

    // Default dock: Phone, Messages, Safari(Browser), Camera
    private val defaultDockPackages = listOf(
        "com.samsung.android.dialer",
        "com.samsung.android.messaging",
        "com.android.chrome",
        "com.sec.android.app.camera",
        "com.google.android.dialer",
        "com.google.android.apps.messaging"
    )

    fun getInstalledApps(): List<AppInfo> {
        if (cachedApps.isNotEmpty()) return cachedApps
        return loadApps()
    }

    private fun loadApps(): List<AppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val apps = pm.queryIntentActivities(intent, PackageManager.GET_META_DATA)
            .filter { it.activityInfo.packageName != context.packageName }
            .map { ri ->
                AppInfo(
                    packageName = ri.activityInfo.packageName,
                    label = ri.loadLabel(pm).toString(),
                    icon = ri.loadIcon(pm)
                )
            }
            .sortedBy { it.label.lowercase() }
        cachedApps = apps
        return apps
    }

    fun getDockApps(): List<AppInfo> {
        val allApps = getInstalledApps()
        val dockApps = mutableListOf<AppInfo>()
        for (pkg in defaultDockPackages) {
            val found = allApps.find { it.packageName == pkg }
            if (found != null) dockApps.add(found)
            if (dockApps.size >= 4) break
        }
        // Fill with first apps if dock not full
        if (dockApps.size < 4) {
            allApps.filter { app -> dockApps.none { it.packageName == app.packageName } }
                .take(4 - dockApps.size)
                .forEach { dockApps.add(it) }
        }
        return dockApps.take(4)
    }

    fun refresh() { cachedApps = emptyList() }
}
