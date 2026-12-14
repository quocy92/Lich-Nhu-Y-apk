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
import androidx.glance.text.FontFamily
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.licham.viet.MainActivity
import com.licham.viet.data.LunarCalendarEngine
import com.licham.viet.data.WidgetPrefsReader
import java.time.DayOfWeek
import java.time.LocalDate

class SmallLunarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        val details = LunarCalendarEngine.getDayDetails(today)
        val scale = WidgetPrefsReader.read(context).fontScale

        // Màu theo ảnh mẫu
        val creamBg = ColorProvider(Color(0xFFFDF6E7))
        val headerBg = ColorProvider(Color(0xFFFFF8EB))
        val red = ColorProvider(Color(0xFFB71C1C))      // số ngày
        val darkRed = ColorProvider(Color(0xFFA80000))  // âm lịch, can chi
        val black = ColorProvider(Color(0xFF111111))

        val headerText = "THÁNG ${today.monthValue} - ${today.year}"
        val weekdayText =
            if (today.dayOfWeek == DayOfWeek.SUNDAY) "CHỦ NHẬT"
            else "THỨ ${today.dayOfWeek.value + 1}"
        val lunarDay = details.lunarDate.day.toString().padStart(2, '0')
        val lunarText = "$lunarDay THÁNG ${details.lunarDate.month}"
        val canChiText = details.yearCanChi.uppercase()

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(20.dp)
                    .background(creamBg)
                    .clickable(actionStartActivity(MainActivity::class.java))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Khung "THÁNG 12 - 2026"
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .cornerRadius(6.dp)
                        .background(headerBg)
                        .padding(vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = headerText,
                        style = TextStyle(
                            color = black,
                            fontSize = (9f * scale).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                Spacer(GlanceModifier.height(2.dp))

                // THỨ 2
                Text(
                    text = weekdayText,
                    style = TextStyle(
                        color = black,
                        fontSize = (13f * scale).sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )

                // Số ngày lớn màu đỏ
                Text(
                    text = "${today.dayOfMonth}",
                    style = TextStyle(
                        color = red,
                        fontSize = (50f * scale).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )

                // ÂM LỊCH  06 THÁNG 11
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ÂM LỊCH",
                        style = TextStyle(
                            color = black,
                            fontSize = (9f * scale).sp,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1
                    )
                    Spacer(GlanceModifier.width(4.dp))
                    Text(
                        text = lunarText,
                        style = TextStyle(
                            color = darkRed,
                            fontSize = (12f * scale).sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        ),
                        maxLines = 1
                    )
                }

                Spacer(GlanceModifier.height(1.dp))

                // BÍNH NGỌ
                Text(
                    text = canChiText,
                    style = TextStyle(
                        color = darkRed,
                        fontSize = (10f * scale).sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Serif
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

class SmallLunarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SmallLunarWidget()
}
