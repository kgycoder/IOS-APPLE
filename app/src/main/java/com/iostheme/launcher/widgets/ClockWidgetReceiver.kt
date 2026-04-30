package com.iostheme.launcher.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.iostheme.launcher.R
import java.text.SimpleDateFormat
import java.util.*

class ClockWidgetReceiver : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_calendar)
            val now = Calendar.getInstance()
            views.setTextViewText(R.id.tvCalendarDay, now.get(Calendar.DAY_OF_MONTH).toString())
            views.setTextViewText(R.id.tvCalendarMonth, SimpleDateFormat("MMMM", Locale.getDefault()).format(now.time))
            appWidgetManager.updateAppWidget(id, views)
        }
    }
}
