package com.licham.viet.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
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
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.licham.viet.MainActivity
import com.licham.viet.data.LunarCalendarEngine
import com.licham.viet.data.WidgetEventHelper
import com.licham.viet.data.WidgetPrefsReader
import java.time.LocalDate

/**
 * Widget 2x2 "Ngày hôm nay" - bố cục theo mẫu:
 * tháng/năm, thứ, số ngày lớn, âm lịch + can chi năm, ô sự kiện sắp tới.
 */
class SmallLunarWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        val details = LunarCalendarEngine.getDayDetails(today)
        val lunar = details.lunarDate
        val hoangDao = WidgetEventHelper.isHoangDao(today, lunar.month)
        val event = WidgetEventHelper.nextEvent(today)

        val style = WidgetPrefsReader.read(context)
        val isDark = style.bgPreset.isDarkSurface
        val bgColor = if (isDark) Color(style.bgPreset.bgHex) else Color(0xFFFFF4E0)
        val redColor = if (isDark) Color(0xFFFFB4A2) else Color(0xFFB71C1C)
        val deepRed = if (isDark) Color(0xFFFFD6A5) else Color(0xFF9B0000)
        val textColor = if (isDark) Color.White else Color(0xFF1A1A1A)
        val borderColor = if (isDark) Color.White.copy(alpha = 0.40f) else Color(0xFF9B0000)
        val scale = style.fontScale.coerceIn(0.85f, 1.15f)

        val weekday = WidgetEventHelper.weekdayLabel(today)
        val lunarDayText = String.format("%02d", lunar.day)

        provideContent {
            val compact = LocalSize.current.height < 140.dp

            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(22.dp)
                    .background(ColorProvider(bgColor))
                    .clickable(actionStartActivity(MainActivity::class.java))
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Ô tháng - năm (khung đỏ)
                OutlinedGlanceBox(
                    borderColor = borderColor,
                    fillColor = bgColor,
                    radius = 7.dp
                ) {
                    Text(
                        text = if (compact) "$weekday • THÁNG ${today.monthValue}/${today.year}"
                        else "THÁNG ${today.monthValue} - ${today.year}",
                        style = TextStyle(
                            color = ColorProvider(textColor),
                            fontSize = (11f * scale).sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        maxLines = 1,
                        modifier = GlanceModifier.padding(vertical = 3.dp)
                    )
                }

                if (!compact) {
                    Spacer(GlanceModifier.height(2.dp))
                    Text(
                        text = weekday,
                        style = TextStyle(
                            color = ColorProvider(textColor),
                            fontSize = (13f * scale).sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1
                    )
                }

                // Số ngày lớn (trái) + âm lịch (phải)
                Row(
                    modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = GlanceModifier.defaultWeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${today.dayOfMonth}",
                            style = TextStyle(
                                color = ColorProvider(redColor),
                                fontSize = ((if (compact) 40f else 50f) * scale).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                    Column(
                        modifier = GlanceModifier.defaultWeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ÂM LỊCH",
                            style = TextStyle(
                                color = ColorProvider(textColor),
                                fontSize = (10f * scale).sp
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "$lunarDayText THÁNG ${lunar.month}",
                            style = TextStyle(
                                color = ColorProvider(redColor),
                                fontSize = (11f * scale).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = details.yearCanChi.uppercase(),
                            style = TextStyle(
                                color = ColorProvider(deepRed),
                                fontSize = (9f * scale).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                    }
                }

                // Ô sự kiện sắp tới (khung đỏ)
                OutlinedGlanceBox(
                    borderColor = borderColor,
                    fillColor = bgColor,
                    radius = 9.dp
                ) {
                    Column(
                        modifier = GlanceModifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (hoangDao) "HOÀNG ĐẠO" else "HẮC ĐẠO",
                            style = TextStyle(
                                color = ColorProvider(deepRed),
                                fontSize = (8f * scale).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = event?.name ?: "Chưa có sự kiện",
                            style = TextStyle(
                                color = ColorProvider(textColor),
                                fontSize = (12f * scale).sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            ),
                            maxLines = 1
                        )
                        if (event != null) {
                            Text(
                                text = event.countdownText,
                                style = TextStyle(
                                    color = ColorProvider(redColor),
                                    fontSize = (10f * scale).sp,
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
}

/** Ô có viền mảnh: Glance không có Modifier.border nên chồng 2 Box lệch 1dp. */
@Composable
internal fun OutlinedGlanceBox(
    borderColor: Color,
    fillColor: Color,
    radius: Dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = GlanceModifier
            .fillMaxWidth()
            .cornerRadius(radius)
            .background(ColorProvider(borderColor))
            .padding(1.dp)
    ) {
        Box(
            modifier = GlanceModifier
                .fillMaxWidth()
                .cornerRadius(radius - 1.dp)
                .background(ColorProvider(fillColor)),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

class SmallLunarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SmallLunarWidget()
}
