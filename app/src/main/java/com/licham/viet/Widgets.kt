package com.licham.viet

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.*
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.layout.*
import androidx.glance.text.*
import androidx.glance.unit.ColorProvider
import java.time.LocalDate

private val DAY_KEY = longPreferencesKey("epochDay")
private val Teal = Color(0xFF00897B)

abstract class LichWidget(private val cols: Int, private val rows: Int) : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
        // Đọc state trong composition để widget vẽ lại khi sang ngày mới
        currentState(DAY_KEY)
        Content(LunarCalendar.today())
        }
    }

    @Composable
    private fun Content(d: LocalDate) {
        val l = LunarCalendar.toLunar(d)
        val root = GlanceModifier.fillMaxSize().background(Color.White).cornerRadius(16.dp)
            .clickable(actionStartActivity<MainActivity>())
        val solar = "${d.dayOfMonth}/${d.monthValue}/${d.year}"
        val canChi = "Ngày ${LunarCalendar.canChiDay(d)}"
        if (rows == 1) {
            Column(root.padding(horizontal = 8.dp), Alignment.CenterVertically, Alignment.CenterHorizontally) {
                Line("DL $solar", 13, Teal)
                Line("ÂL ${l.text} - ${LunarCalendar.canChiDay(d)}", 11)
            }
            return
        }
        Column(root, horizontalAlignment = Alignment.CenterHorizontally) {
            Box(GlanceModifier.fillMaxWidth().background(Teal).padding(4.dp), Alignment.Center) {
                Line("Tháng ${d.monthValue}/${d.year}", 13, Color.White)
            }
            val info = "Âm ${l.text} năm ${LunarCalendar.canChiYear(l)}"
            if (rows == 4) {
                Line("Dương $solar - $info", 12)
                Line(canChi, 12)
                MonthGrid(d)
            } else if (cols == 4) {
                Row(GlanceModifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Box(GlanceModifier.width(96.dp), Alignment.Center) { Line("${d.dayOfMonth}", 44, Teal) }
                    Column {
                        Line("Dương $solar", 13)
                        Line(info, 13)
                        Line(canChi, 13)
                    }
                }
            } else {
                Line("${d.dayOfMonth}", 30, Teal)
                Line("Âm ${l.text}", 12)
                Line(canChi, 11)
            }
        }
    }

    @Composable
    private fun ColumnScope.MonthGrid(today: LocalDate) {
        val first = today.withDayOfMonth(1)
        val offset = first.dayOfWeek.value - 1
        val weeks = (offset + first.lengthOfMonth() + 6) / 7
        Row(GlanceModifier.fillMaxWidth()) {
            listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEach {
                Box(GlanceModifier.defaultWeight(), Alignment.Center) { Line(it, 11, Teal) }
            }
        }
        repeat(weeks) { w ->
            Row(GlanceModifier.fillMaxWidth().defaultWeight()) {
                repeat(7) { c ->
                    val n = w * 7 + c - offset + 1
                    val bg = if (n == today.dayOfMonth) Color(0xFFB2DFDB) else Color.Transparent
                    Column(GlanceModifier.defaultWeight().fillMaxHeight().background(bg),
                        Alignment.CenterVertically, Alignment.CenterHorizontally) {
                        if (n in 1..first.lengthOfMonth()) {
                            val al = LunarCalendar.toLunar(first.withDayOfMonth(n))
                            Line("$n", 12)
                            Line(if (al.day == 1) "${al.day}/${al.month}" else "${al.day}", 8, Color.Gray)
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun Line(text: String, size: Int, color: Color = Color(0xFF212121)) =
        Text(text, style = TextStyle(color = ColorProvider(color), fontSize = size.sp), maxLines = 1)

    suspend fun refresh(context: Context) {
        GlanceAppWidgetManager(context).getGlanceIds(javaClass).forEach { id ->
            updateAppWidgetState(context, id) { it[DAY_KEY] = LunarCalendar.today().toEpochDay() }
            update(context, id)
        }
    }
}

class Widget2x1 : LichWidget(2, 1)
class Widget2x2 : LichWidget(2, 2)
class Widget4x2 : LichWidget(4, 2)
class Widget4x4 : LichWidget(4, 4)

class Receiver2x1 : GlanceAppWidgetReceiver() { override val glanceAppWidget = Widget2x1() }
class Receiver2x2 : GlanceAppWidgetReceiver() { override val glanceAppWidget = Widget2x2() }
class Receiver4x2 : GlanceAppWidgetReceiver() { override val glanceAppWidget = Widget4x2() }
class Receiver4x4 : GlanceAppWidgetReceiver() { override val glanceAppWidget = Widget4x4() }

suspend fun refreshAllWidgets(context: Context) =
    listOf(Widget2x1(), Widget2x2(), Widget4x2(), Widget4x4()).forEach { it.refresh(context) }
