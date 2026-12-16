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
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.licham.viet.MainActivity
import com.licham.viet.data.LunarCalendarEngine
import com.licham.viet.data.WidgetEventHelper
import java.time.LocalDate
import java.util.Locale

private val SheetWhite = Color(0xFFFFFFFF)
private val InkDark = Color(0xFF111111)

class SmallLunarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        val details = LunarCalendarEngine.getDayDetails(today)
        val style = WidgetPrefsReader.read(context)
        val scale = style.fontScale.coerceIn(0.85f, 1.15f)
        val event = WidgetEventHelper.nextEvent(today)

        val isDark = style.isDark
        val outerBg = if (style.bgPreset.ordinal == 0 && !style.isDark) {
            SheetWhite
        } else {
            Color(style.bgHex)
        }
        val primaryInk = if (isDark) Color.White else InkDark
        val accentColor = Color(style.primaryHex)

        val monthYearText = String.format(
            Locale.getDefault(),
            "THÁNG %02d - %d",
            today.monthValue,
            today.year
        )
        val weekdayText = details.weekdayName.uppercase(Locale("vi", "VN"))
        val solarDayText = if (today.dayOfMonth < 10) {
            today.dayOfMonth.toString()
        } else {
            String.format(Locale.getDefault(), "%02d", today.dayOfMonth)
        }
        val yearCanChiText = details.yearCanChi.uppercase(Locale("vi", "VN"))
        val daoStatusText = if (details.isHoangDao) "HOÀNG ĐẠO" else "HẮC ĐẠO"
        val lunarMonthDayText = String.format(
            Locale.getDefault(),
            "%02d Tháng %02d",
            details.lunarDate.day,
            details.lunarDate.month
        )

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(16.dp)
                    .background(ColorProvider(outerBg))
                    .clickable(actionStartActivity(MainActivity::class.java)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .background(ColorProvider(accentColor)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = monthYearText,
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = (10f * scale).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = weekdayText,
                        style = TextStyle(
                            color = ColorProvider(primaryInk),
                            fontSize = (10f * scale).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )

                    Spacer(GlanceModifier.height(2.dp))

                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = GlanceModifier.defaultWeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = solarDayText,
                                style = TextStyle(
                                    color = ColorProvider(accentColor),
                                    fontSize = (58f * scale).sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }

                        Spacer(GlanceModifier.width(2.dp))

                        Column(
                            modifier = GlanceModifier.defaultWeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = yearCanChiText,
                                style = TextStyle(
                                    color = ColorProvider(primaryInk),
                                    fontSize = (10f * scale).sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Spacer(GlanceModifier.height(2.dp))
                            Text(
                                text = daoStatusText,
                                style = TextStyle(
                                    color = ColorProvider(primaryInk),
                                    fontSize = (10f * scale).sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(GlanceModifier.height(2.dp))

                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ÂL",
                            style = TextStyle(
                                color = ColorProvider(primaryInk),
                                fontSize = (12f * scale).sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )

                        Spacer(GlanceModifier.width(2.dp))

                        Text(
                            text = lunarMonthDayText,
                            style = TextStyle(
                                color = ColorProvider(accentColor),
                                fontSize = (14f * scale).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }

                    if (style.showEvents) {
                        Spacer(GlanceModifier.height(2.dp))
                        Text(
                            text = if (event != null) "${event.name} • ${event.countdownText}" else "Chưa có sự kiện",
                            style = TextStyle(
                                color = ColorProvider(primaryInk),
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

class SmallLunarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SmallLunarWidget()
}
