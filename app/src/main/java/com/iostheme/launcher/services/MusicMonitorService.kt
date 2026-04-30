package com.iostheme.launcher.services

import android.app.Service
import android.content.Intent
import android.media.session.MediaSessionManager
import android.os.IBinder

class MusicMonitorService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }
}
