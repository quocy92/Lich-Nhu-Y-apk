package com.licham.viet.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.licham.viet.MainActivity
import com.licham.viet.data.LunarCalendarEngine
import com.licham.viet.data.WidgetEventHelper
import java.time.LocalDate

/** Widget 2x1: số ngày lớn + âm lịch + sự kiện sắp tới. */
class TinyLunarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        val details = LunarCalendarEngine.getDayDetails(today)
        val lunar = details.lunarDate
        val event = WidgetEventHelper.nextEvent(today)

        val style = WidgetPrefsReader.read(context)
        val isDark = style.isDark
        val bgColor = if (style.bgPreset.ordinal == 0 && !isDark) {
            Color(0xFFFFFFFF)
        } else {
            Color(style.bgHex)
        }
        val accentColor = Color(style.primaryHex)
        val textColor = if (isDark) Color.White else Color(0xFF1A1A1A)
        val subColor = if (isDark) Color.White.copy(alpha = 0.75f) else Color(0xFF5A6862)
        val scale = style.fontScale.coerceIn(0.85f, 1.15f)

        val weekday = WidgetEventHelper.weekdayLabel(today)
        val lunarSummary = if (style.showCanChi) {
            "${lunar.day}/${lunar.month} ÂL • ${details.yearCanChi}"
        } else {
            "${lunar.day}/${lunar.month} Âm lịch"
        }

        provideContent {
            Row(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(18.dp)
                    .background(ColorProvider(bgColor))
                    .clickable(actionStartActivity(MainActivity::class.java))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = weekday,
                        style = TextStyle(
                            color = ColorProvider(textColor),
                            fontSize = (9f * scale).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "${today.dayOfMonth}",
                        style = TextStyle(
                            color = ColorProvider(accentColor),
                            fontSize = (34f * scale).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }
                Spacer(GlanceModifier.width(8.dp))
                Column(modifier = GlanceModifier.defaultWeight()) {
                    Text(
                        text = "Tháng ${today.monthValue}/${today.year}",
                        style = TextStyle(
                            color = ColorProvider(subColor),
                            fontSize = (9f * scale).sp
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = lunarSummary,
                        style = TextStyle(
                            color = ColorProvider(accentColor),
                            fontSize = (11f * scale).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                    if (style.showEvents) {
                        Text(
                            text = if (event != null) "${event.name} • ${event.countdownText}" else "Chưa có sự kiện",
                            style = TextStyle(
                                color = ColorProvider(textColor),
                                fontSize = (10f * scale).sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

class TinyLunarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TinyLunarWidget()
}
