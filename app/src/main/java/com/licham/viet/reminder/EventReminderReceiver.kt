package com.licham.viet.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class EventReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                // Gọi hàm đồng bộ lại các lịch nhắc từ danh sách sự kiện đã lưu của bạn
                // Ví dụ: resyncAllReminders(context)
            }
            else -> {
                val id = intent.getIntExtra(EventReminderScheduler.EXTRA_NOTIFICATION_ID, 1001)
                val title = intent.getStringExtra(EventReminderScheduler.EXTRA_TITLE)
                    ?: "Nhắc nhở Lịch Âm"
                val message = intent.getStringExtra(EventReminderScheduler.EXTRA_MESSAGE)
                    ?: "Hôm nay có sự kiện quan trọng cần lưu ý."

                EventReminderScheduler.showNotification(
                    context = context,
                    notificationId = id,
                    title = title,
                    message = message
                )
            }
        }
    }
}
