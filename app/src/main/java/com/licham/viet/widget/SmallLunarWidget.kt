package com.licham.viet.widget

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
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
import androidx.glance.layout.ContentScale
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
import com.licham.viet.R
import com.licham.viet.data.LunarCalendarEngine
import com.licham.viet.data.WidgetPrefsReader
import java.time.LocalDate
import java.util.Locale

private val SheetWhite = Color(0xFFFFFFFF)
private val RedBlock = Color(0xFFB81D13)
private val HeaderRed = Color(0xFF9E0B00)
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
        val lunarMonthDayText = String.format(
            Locale.getDefault(),
            "%02d Tháng %02d",
            details.lunarDate.day,
            details.lunarDate.month
        )
        val daoStatusText = if (details.isHoangDao) "HOÀNG ĐẠO" else "HẮC ĐẠO"
        val yearCanChiText = details.yearCanChi.uppercase(Locale("vi", "VN"))

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(16.dp)
                    .background(ColorProvider(outerBg))
                    .clickable(actionStartActivity(MainActivity::class.java))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (!useCustomBg) {
                        Image(
                            provider = ImageProvider(R.drawable.bg_widget_2x2_red_header),
                            contentDescription = null,
                            contentScale = ContentScale.FillBounds,
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .height(28.dp)
                        )
                    } else {
                        Box(
                            modifier = GlanceModifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .cornerRadius(6.dp)
                                .background(ColorProvider(HeaderRed))
                        ) {}
                    }
                    Text(
                        text = monthYearText,
                        modifier = GlanceModifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = TextStyle(
                            color = ColorProvider(Color.White),
                            fontSize = (12.5f * scale).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                Spacer(GlanceModifier.height(4.dp))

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
                                color = ColorProvider(accentRed),
                                fontSize = (62f * scale).sp,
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
                            text = "ÂM LỊCH",
                            style = TextStyle(
                                color = ColorProvider(primaryInk),
                                fontSize = (12.5f * scale).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Spacer(GlanceModifier.height(2.dp))
                        Text(
                            text = lunarMonthDayText,
                            style = TextStyle(
                                color = ColorProvider(accentRed),
                                fontSize = (13.5f * scale).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }

                Spacer(GlanceModifier.height(4.dp))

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
                            text = daoStatusText,
                            style = TextStyle(
                                color = ColorProvider(primaryInk),
                                fontSize = (12f * scale).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }

                    Spacer(GlanceModifier.width(4.dp))

                    Box(
                        modifier = GlanceModifier.defaultWeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = yearCanChiText,
                            style = TextStyle(
                                color = ColorProvider(primaryInk),
                                fontSize = (12f * scale).sp,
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
```[cite: 8, 27]

### Kiểm tra sau khi build và đặt widget 2x2
* Mở widget 2x2 trên màn hình chính và xác nhận thanh tiêu đề đỏ viền đen hiển thị `THÁNG 12 - 2026`, bên dưới là `THỨ 2`, số ngày lớn màu đỏ ở trái, `ÂM LỊCH` + `06 Tháng 11` ở phải, và đáy là `HOÀNG ĐẠO` + `BÍNH NGỌ`[cite: 6, 8, 27].
* Nếu máy có DPI cao làm số ngày lớn (`62f * scale`) chạm mép hoặc chữ `06 Tháng 11` bị sát lề phải khi phóng to cỡ chữ widget, chỉnh `62f` về `54f` và `13.5f` về `12f`[cite: 6, 18, 27].
