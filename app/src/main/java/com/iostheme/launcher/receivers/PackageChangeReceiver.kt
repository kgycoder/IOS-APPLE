package com.iostheme.launcher.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PackageChangeReceiver(private val onChanged: () -> Unit) : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        onChanged()
    }
}
