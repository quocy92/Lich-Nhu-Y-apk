package com.licham.viet

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.licham.viet.widget.LargeMonthWidget
import com.licham.viet.widget.MediumWeekWidget
import com.licham.viet.widget.SmallLunarWidget
import com.licham.viet.widget.TinyLunarWidget

object WidgetSync {

    fun refreshAllNow(context: Context) {
        val appContext = context.applicationContext
        val appWidgetManager = AppWidgetManager.getInstance(appContext)

        val providers = listOf(
            TinyLunarWidget::class.java,
            SmallLunarWidget::class.java,
            MediumWeekWidget::class.java,
            LargeMonthWidget::class.java
        )

        for (providerClass in providers) {
            val componentName = ComponentName(appContext, providerClass)
            val widgetIds = appWidgetManager.getAppWidgetIds(componentName)
            if (widgetIds.isNotEmpty()) {
                val updateIntent = Intent(appContext, providerClass).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, widgetIds)
                }
                appContext.sendBroadcast(updateIntent)
            }
        }
    }
}
