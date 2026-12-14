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
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.licham.viet.MainActivity
import com.licham.viet.data.LunarCalendarEngine
import com.licham.viet.data.WidgetPrefsReader
import java.time.LocalDate

class SmallLunarWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val today = LocalDate.now()
        val details = LunarCalendarEngine.getDayDetails(today)
        val style = WidgetPrefsReader.read(context)
        val bgColor = Color(style.bgPreset.bgHex)
        val isDark = style.bgPreset.isDarkSurface
        val accentColor = if (isDark) Color.White else Color(style.accentPreset.primaryHex)
        val mainTextColor = if (isDark) Color.White else Color(0xFF121C18)
        val lunarTextColor = if (isDark) Color(0xFFFFD6A5) else Color(0xFFD94A38)
        val subTextColor = if (isDark) Color.White.copy(alpha = 0.8f) else Color(0xFF5A6862)
        val scale = style.fontScale

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .cornerRadius(20.dp)
                    .background(ColorProvider(bgColor))
                    .clickable(actionStartActivity(MainActivity::class.java))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = details.weekdayName,
                    style = TextStyle(
                        color = ColorProvider(accentColor),
                        fontSize = (13f * scale).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Text(
                    text = "${today.dayOfMonth}",
                    style = TextStyle(
                        color = ColorProvider(mainTextColor),
                        fontSize = (38f * scale).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    text = "${details.lunarDate.day} tháng ${details.lunarDate.month}, ${details.yearCanChi}",
                    style = TextStyle(
                        color = ColorProvider(lunarTextColor),
                        fontSize = (11f * scale).sp,
                        fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1
                )
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    text = "Ngày ${details.dayCanChi}",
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

class SmallLunarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SmallLunarWidget()
}
