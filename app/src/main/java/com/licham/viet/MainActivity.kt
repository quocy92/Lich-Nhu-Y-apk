package com.licham.viet

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.launch
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(lightColorScheme(primary = Color(0xFF00796B),
                primaryContainer = Color(0xFFB2DFDB))) { CalendarScreen() }
        }
    }
}

@Composable
fun CalendarScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var today by remember { mutableStateOf(LunarCalendar.today()) }
    var selected by remember { mutableStateOf(today) }

    LifecycleResumeEffect(Unit) {
        val now = LunarCalendar.today()
        if (selected == today) selected = now
        today = now
        Scheduler.schedule(context)
        scope.launch { refreshAllWidgets(context) }
        onPauseOrDispose { }
    }

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton({ selected = selected.minusMonths(1) }) { Text("‹", fontSize = 28.sp) }
                Text("Tháng ${selected.monthValue}/${selected.year}", Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge)
                TextButton({ selected = today }) { Text("Hôm nay") }
                TextButton({ selected = selected.plusMonths(1) }) { Text("›", fontSize = 28.sp) }
            }
            MonthView(selected, today) { selected = it }
            DayCard(selected)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Widget", style = MaterialTheme.typography.titleMedium)
                    Text("Nhấn giữ màn hình chính > Tiện ích > Lịch Như Ý, chọn 2x1, 2x2, 4x2 hoặc 4x4. " +
                        "Nếu widget chưa đổi ngày, bấm nút cập nhật và cho phép ứng dụng chạy nền trong cài đặt pin.")
                    Button({ scope.launch { refreshAllWidgets(context) } }) { Text("Cập nhật widget ngay") }
                    if (Build.VERSION.SDK_INT >= 31 && !Scheduler.canExact(context)) {
                        OutlinedButton({
                            context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                Uri.parse("package:${context.packageName}")))
                        }) { Text("Cho phép cập nhật đúng 0h00") }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthView(selected: LocalDate, today: LocalDate, onPick: (LocalDate) -> Unit) {
    val first = selected.withDayOfMonth(1)
    val offset = first.dayOfWeek.value - 1
    Column {
        Row {
            listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEach {
                Box(Modifier.weight(1f), Alignment.Center) { Text(it, color = MaterialTheme.colorScheme.primary) }
            }
        }
        repeat((offset + first.lengthOfMonth() + 6) / 7) { w ->
            Row {
                repeat(7) { c ->
                    val n = w * 7 + c - offset + 1
                    if (n !in 1..first.lengthOfMonth()) Spacer(Modifier.weight(1f))
                    else {
                        val date = first.withDayOfMonth(n)
                        val lunar = LunarCalendar.toLunar(date)
                        val bg = when (date) {
                            selected -> MaterialTheme.colorScheme.primaryContainer
                            today -> MaterialTheme.colorScheme.surfaceVariant
                            else -> Color.Transparent
                        }
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(bg)
                            .clickable { onPick(date) }.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$n", fontSize = 17.sp,
                                color = if (c == 6) Color(0xFFC62828) else Color.Unspecified)
                            Text(if (lunar.day == 1) "1/${lunar.month}" else "${lunar.day}", fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCard(d: LocalDate) {
    val l = LunarCalendar.toLunar(d)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Dương lịch ${d.dayOfMonth}/${d.monthValue}/${d.year}",
                style = MaterialTheme.typography.titleMedium)
            Text("Âm lịch ${l.text}/${l.year}")
            Text("Ngày ${LunarCalendar.canChiDay(d)}, tháng ${LunarCalendar.canChiMonth(l)}, " +
                "năm ${LunarCalendar.canChiYear(l)}")
            Text("Tiết khí: ${LunarCalendar.solarTerm(d)}")
            Text("Giờ hoàng đạo: ${LunarCalendar.goodHours(d)}")
            LunarCalendar.holiday(d)?.let { Text("Sự kiện: $it", color = MaterialTheme.colorScheme.primary) }
        }
    }
}
