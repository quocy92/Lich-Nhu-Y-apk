package com.licham.viet

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.licham.viet.widget.LargeMonthWidget
import com.licham.viet.widget.MediumWeekWidget
import com.licham.viet.widget.SmallLunarWidget
import com.licham.viet.widget.TinyLunarWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object WidgetSync {

    private val syncScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun refreshAllNow(context: Context) {
        val appContext = context.applicationContext
        syncScope.launch {
            runCatching { TinyLunarWidget().updateAll(appContext) }
            runCatching { SmallLunarWidget().updateAll(appContext) }
            runCatching { MediumWeekWidget().updateAll(appContext) }
            runCatching { LargeMonthWidget().updateAll(appContext) }
        }
    }
}
