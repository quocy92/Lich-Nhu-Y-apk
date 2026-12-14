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
import com.licham.viet.data.WidgetPrefsReader
import java.time.LocalDate
import java.util.Locale

private val SheetWhite = Color(0xFFFFFFFF)
private val DayBlue = Color(0xFF0B3B8C)
private val RedBlock = Color(0xFFA80A00)
private val InkDark = Color(0xFF111111)

class SmallLunarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        val details = LunarCalendarEngine.getDayDetails(today)
        val style = WidgetPrefsReader.read(context)
        val scale = style.fontScale

        val useCustomBg = style.bgPreset.isDarkSurface
        val outerBg = if (useCustomBg) Color(style.bgPreset.bgHex) else SheetWhite
        val primaryInk = if (useCustomBg) Color.White else InkDark
        val solarDayColor = if (useCustomBg) Color(0xFF7EB6FF) else DayBlue
        val accentRed = if (useCustomBg) Color(0xFFFF6B5B) else RedBlock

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
                // 1. Dải đỏ trên cùng: THÁNG 12 - 2026
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .background(ColorProvider(RedBlock)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = monthYearText,
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = (13f * scale).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 2. Thứ trong tuần căn giữa: THỨ 2
                    Text(
                        text = weekdayText,
                        style = TextStyle(
                            color = ColorProvider(primaryInk),
                            fontSize = (15.5f * scale).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )

                    Spacer(GlanceModifier.height(2.dp))

                    // 3. Hàng giữa: Trái là số ngày xanh lớn (14), Phải là BÍNH NGỌ + HOÀNG ĐẠO
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = GlanceModifier.defaultWeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = solarDayText,
                                style = TextStyle(
                                    color = ColorProvider(solarDayColor),
                                    fontSize = (60f * scale).sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }

                        Spacer(GlanceModifier.width(4.dp))

                        Column(
                            modifier = GlanceModifier.defaultWeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = yearCanChiText,
                                style = TextStyle(
                                    color = ColorProvider(accentRed),
                                    fontSize = (13f * scale).sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                            Spacer(GlanceModifier.height(2.dp))
                            Text(
                                text = daoStatusText,
                                style = TextStyle(
                                    color = ColorProvider(primaryInk),
                                    fontSize = (12f * scale).sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(GlanceModifier.height(2.dp))

                    // 4. Hàng dưới: Âm Lịch + 06 Tháng 11
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Âm Lịch",
                            style = TextStyle(
                                color = ColorProvider(primaryInk),
                                fontSize = (13.5f * scale).sp,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1
                        )

                        Spacer(GlanceModifier.width(8.dp))

                        Text(
                            text = lunarMonthDayText,
                            style = TextStyle(
                                color = ColorProvider(accentRed),
                                fontSize = (16.5f * scale).sp,
                                fontWeight = FontWeight.Bold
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
