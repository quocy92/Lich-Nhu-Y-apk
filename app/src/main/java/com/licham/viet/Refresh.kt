package com.licham.viet

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

object Scheduler {
    fun canExact(context: Context) = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    fun schedule(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java)
        val next = LunarCalendar.today().plusDays(1).atStartOfDay(LunarCalendar.zone)
            .toInstant().toEpochMilli() + 1_000
        val pi = PendingIntent.getBroadcast(context, 0,
            Intent(context, MidnightAlarmReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        if (canExact(context)) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)

        // Dự phòng khi hệ thống trì hoãn hoặc huỷ báo thức
        WorkManager.getInstance(context).enqueueUniquePeriodicWork("refresh",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<RefreshWorker>(1, TimeUnit.HOURS).build())
    }
}

class RefreshWorker(c: Context, p: WorkerParameters) : CoroutineWorker(c, p) {
    override suspend fun doWork(): Result {
        refreshAllWidgets(applicationContext)
        return Result.success()
    }
}

private fun BroadcastReceiver.refreshAndReschedule(context: Context) {
    Scheduler.schedule(context)
    val pending = goAsync()
    CoroutineScope(Dispatchers.Default).launch {
        try { refreshAllWidgets(context.applicationContext) } finally { pending.finish() }
    }
}

class MidnightAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) = refreshAndReschedule(context)
}

class BootReceiver : BroadcastReceiver() {
    private val actions = setOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED,
        Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED,
        "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED")

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action in actions) refreshAndReschedule(context)
    }
}
