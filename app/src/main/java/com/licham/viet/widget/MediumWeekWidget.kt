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
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.licham.viet.MainActivity
import com.licham.viet.data.LunarCalendarEngine
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

class MediumWeekWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        val details = LunarCalendarEngine.getDayDetails(today)
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekDays = (0..6).map { monday.plusDays(it.toLong()) }
        val dayLabels = listOf("Hai", "Ba", "Tư", "Năm", "Sáu", "Bảy", "CN")

        val style = WidgetPrefsReader.read(context)
        val bgColor = Color(style.bgPreset.bgHex)
        val isDark = style.bgPreset.isDarkSurface
        val headerColor = Color(style.accentPreset.primaryHex)
        val mainTextColor = if (isDark) Color.White else Color(0xFF121C18)
        val subTextColor = if (isDark) Color.White.copy(alpha = 0.78f) else Color(0xFF5A6862)
        val todayBgColor = if (isDark) Color.White.copy(alpha = 0.22f) else headerColor
        val scale = style.fontScale.coerceIn(0.85f, 1.15f)

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(20.dp)
                    .background(ColorProvider(bgColor))
                    .clickable(actionStartActivity(MainActivity::class.java))
            ) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(ColorProvider(headerColor))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tháng ${today.monthValue} - ${today.year}",
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = (14f * scale).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        weekDays.forEachIndexed { idx, d ->
                            val lDate = LunarCalendarEngine.convertSolar2Lunar(d)
                            val isToday = d == today
                            Column(
                                modifier = GlanceModifier
                                    .defaultWeight()
                                    .cornerRadius(10.dp)
                                    .background(
                                        if (isToday) ColorProvider(todayBgColor)
                                        else ColorProvider(Color.Transparent)
                                    )
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = dayLabels[idx],
                                    style = TextStyle(
                                        color = when {
                                            isToday -> ColorProvider(Color.White)
                                            idx == 6 -> ColorProvider(if (isDark) Color(0xFFFFB4A2) else Color(0xFFD94A38))
                                            else -> ColorProvider(subTextColor)
                                        },
                                        fontSize = (10f * scale).sp
                                    ),
                                    maxLines = 1
                                )
                                Text(
                                    text = "${d.dayOfMonth}",
                                    style = TextStyle(
                                        color = if (isToday) ColorProvider(Color.White) else ColorProvider(mainTextColor),
                                        fontSize = (14f * scale).sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1
                                )
                                Text(
                                    text = if (lDate.day == 1) "1/${lDate.month}" else "${lDate.day}",
                                    style = TextStyle(
                                        color = if (isToday) ColorProvider(Color(0xFFFFEBA8)) else ColorProvider(subTextColor),
                                        fontSize = (10f * scale).sp
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    if (style.showCanChi) {
                        Spacer(GlanceModifier.height(6.dp))
                        Text(
                            text = "Ngày ${details.dayCanChi} • Tháng ${details.monthCanChi} • Năm ${details.yearCanChi}",
                            style = TextStyle(
                                color = ColorProvider(subTextColor),
                                fontSize = (10f * scale).sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

class MediumWeekWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = MediumWeekWidget()
}
