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
import java.time.LocalDate
import java.time.YearMonth

class LargeMonthWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        val month = YearMonth.from(today)
        val firstDay = month.atDay(1)
        val leadingBlanks = firstDay.dayOfWeek.value - 1
        val daysInMonth = month.lengthOfMonth()
        val totalRows = ((leadingBlanks + daysInMonth + 6) / 7).coerceAtMost(6)
        val dayLabels = listOf("Hai", "Ba", "Tư", "Năm", "Sáu", "Bảy", "CN")

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(22.dp)
                    .background(ColorProvider(Color(0xFFFFFFFF)))
                    .clickable(actionStartActivity(MainActivity::class.java))
            ) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(ColorProvider(Color(0xFF0B6E4F)))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tháng ${today.monthValue} - ${today.year}",
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(modifier = GlanceModifier.fillMaxWidth()) {
                        dayLabels.forEachIndexed { idx, lbl ->
                            Column(
                                modifier = GlanceModifier.defaultWeight(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = lbl,
                                    style = TextStyle(
                                        color = if (idx == 6) ColorProvider(Color(0xFFD94A38)) else ColorProvider(Color(0xFF4F5E57)),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(GlanceModifier.height(4.dp))

                    for (r in 0 until totalRows) {
                        Row(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .defaultWeight(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (c in 0 until 7) {
                                val cellDay = r * 7 + c - leadingBlanks + 1
                                if (cellDay in 1..daysInMonth) {
                                    val cellDate = month.atDay(cellDay)
                                    val lunar = LunarCalendarEngine.convertSolar2Lunar(cellDate)
                                    val isToday = cellDate == today
                                    Column(
                                        modifier = GlanceModifier
                                            .defaultWeight()
                                            .cornerRadius(8.dp)
                                            .background(
                                                if (isToday) ColorProvider(Color(0xFF0B6E4F))
                                                else ColorProvider(Color.Transparent)
                                            )
                                            .padding(vertical = 3.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "$cellDay",
                                            style = TextStyle(
                                                color = when {
                                                    isToday -> ColorProvider(Color.White)
                                                    c == 6 -> ColorProvider(Color(0xFFD94A38))
                                                    else -> ColorProvider(Color(0xFF121C18))
                                                },
                                                fontSize = 12.sp,
                                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (lunar.day == 1) "1/${lunar.month}" else "${lunar.day}",
                                            style = TextStyle(
                                                color = when {
                                                    isToday -> ColorProvider(Color(0xFFD7F5E9))
                                                    lunar.day == 1 || lunar.day == 15 -> ColorProvider(Color(0xFFD94A38))
                                                    else -> ColorProvider(Color(0xFF6B7B74))
                                                },
                                                fontSize = 9.sp
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                } else {
                                    Column(modifier = GlanceModifier.defaultWeight()) {}
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

class LargeMonthWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = LargeMonthWidget()
}
