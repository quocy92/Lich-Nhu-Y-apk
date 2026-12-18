package com.licham.viet

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import com.licham.viet.widget.LargeMonthWidget
import com.licham.viet.widget.MediumWeekWidget
import com.licham.viet.widget.SmallLunarWidget
import com.licham.viet.widget.TinyLunarWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch

object WidgetSync {

    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun refreshAllNow(context: Context) {
        val appContext = context.applicationContext
        syncScope.launch {
            listOf(
                async { runCatching { TinyLunarWidget().updateAll(appContext) } },
                async { runCatching { SmallLunarWidget().updateAll(appContext) } },
                async { runCatching { MediumWeekWidget().updateAll(appContext) } },
                async { runCatching { LargeMonthWidget().updateAll(appContext) } }
            ).awaitAll()

            notifyReceivers(appContext)
        }
    }

    private fun notifyReceivers(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val receiverNames = listOf(
            "com.licham.viet.widget.TinyLunarWidgetReceiver",
            "com.licham.viet.widget.SmallLunarWidgetReceiver",
            "com.licham.viet.widget.MediumWeekWidgetReceiver",
            "com.licham.viet.widget.LargeMonthWidgetReceiver"
        )
        receiverNames.forEach { className ->
            runCatching {
                val component = ComponentName(context, className)
                val ids = manager.getAppWidgetIds(component)
                if (ids.isNotEmpty()) {
                    val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
                       this.component = component
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids)
                    }
                    context.sendBroadcast(intent)
                }
            }
        }
    }
}
