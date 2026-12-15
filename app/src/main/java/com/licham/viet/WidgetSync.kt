package com.licham.viet

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

object WidgetSync {

    fun refreshAllNow(context: Context) {
        val appContext = context.applicationContext
        val appWidgetManager = AppWidgetManager.getInstance(appContext)

        // Danh sách các class AppWidgetProvider (2x1, 2x2, 4x2, 4x4)
        val providers = listOf(
            Widget2x1Provider::class.java,
            Widget2x2Provider::class.java,
            Widget4x2Provider::class.java,
            Widget4x4Provider::class.java
        )

        for (providerClass in providers) {
            val componentName = ComponentName(appContext, providerClass)
            val widgetIds = appWidgetManager.getAppWidgetIds(componentName)
            if (widgetIds.isNotEmpty()) {
                val intent = Intent(appContext, providerClass).apply {
                    action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, widgetIds)
                }
                appContext.sendBroadcast(intent)
            }
        }
    }
}
