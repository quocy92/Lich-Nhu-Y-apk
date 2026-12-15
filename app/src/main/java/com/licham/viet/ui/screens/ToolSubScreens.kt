package com.licham.viet.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.licham.viet.data.AppRepository
import com.licham.viet.data.EventCategory
import com.licham.viet.data.LunarCalendarEngine
import com.licham.viet.data.VanKhanData
import com.licham.viet.ui.components.MonthlyCalendarGrid
import com.licham.viet.ui.components.SubScreenTopBar
import com.licham.viet.ui.theme.CoralAlert
import com.licham.viet.ui.theme.EmeraldPrimary
import com.licham.viet.ui.theme.GoldAccent
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// 1. Date Converter Screen
@Composable
fun DateConverterScreen(
    repository: AppRepository,
    onOpenDayDetail: (LocalDate) -> Unit,
    onBack: () -> Unit
) {
    var modeTab by remember { mutableIntStateOf(0) } // 0: DL->AL, 1: AL->DL
    var selectedDate by remember { mutableStateOf(repository.selectedDate) }
    var visibleMonth by remember { mutableStateOf(YearMonth.from(selectedDate)) }

    var inputDay by remember { mutableStateOf("${selectedDate.dayOfMonth}") }
    var inputMonth by remember { mutableStateOf("${selectedDate.monthValue}") }
    var inputYear by remember { mutableStateOf("${selectedDate.year}") }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    val details = remember(selectedDate) { LunarCalendarEngine.getDayDetails(selectedDate) }

    Scaffold(
        topBar = { SubScreenTopBar(title = "Đổi Ngày Âm - Dương", onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                TabRow(selectedTabIndex = modeTab) {
                    Tab(selected = modeTab == 0, onClick = { modeTab = 0 }, text = { Text("Dương sang Âm") })
                    Tab(selected = modeTab == 1, onClick = { modeTab = 1 }, text = { Text("Âm sang Dương") })
                }
            }

            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            if (modeTab == 0) "Nhập ngày Dương lịch" else "Nhập ngày Âm lịch",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = inputDay,
                                onValueChange = { inputDay = it.filter(Char::isDigit).take(2) },
                                label = { Text("Ngày") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = inputMonth,
                                onValueChange = { inputMonth = it.filter(Char::isDigit).take(2) },
                                label = { Text("Tháng") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = inputYear,
                                onValueChange = { inputYear = it.filter(Char::isDigit).take(4) },
                                label = { Text("Năm") },
                                singleLine = true,
                                modifier = Modifier.weight(1.3f)
                            )
                        }
                        Button(
                            onClick = {
                                val d = (inputDay.toIntOrNull() ?: 1).coerceIn(1, 31)
                                val m = (inputMonth.toIntOrNull() ?: 1).coerceIn(1, 12)
                                val y = (inputYear.toIntOrNull() ?: 2026).coerceIn(1900, 2100)
                                val converted = if (modeTab == 0) {
                                    runCatching { LocalDate.of(y, m, d.coerceAtMost(YearMonth.of(y, m).lengthOfMonth())) }
                                        .getOrElse { LocalDate.now() }
                                } else {
                                    LunarCalendarEngine.convertLunar2Solar(d.coerceAtMost(30), m, y)
                                }
                                selectedDate = converted
                                visibleMonth = YearMonth.from(converted)
                                statusMsg = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Quy đổi ngay")
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("KẾT QUẢ QUY ĐỔI", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(
                            "Dương lịch: ${selectedDate.dayOfMonth}-${selectedDate.monthValue}-${selectedDate.year} (${details.weekdayName})",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Âm lịch: ${details.lunarDate.day}-${details.lunarDate.month}-${details.lunarDate.year}" +
                                if (details.lunarDate.isLeap) " (nhuận)" else "",
                            style = MaterialTheme.typography.titleMedium,
                            color = CoralAlert
                        )
                        Text(
                            "Ngày ${details.dayCanChi}, tháng ${details.monthCanChi}, năm ${details.yearCanChi}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    repository.addEvent(
                                        title = "Sự kiện ngày ${details.lunarDate.day}/${details.lunarDate.month} ÂL",
                                        date = selectedDate,
                                        category = EventCategory.CA_NHAN,
                                        isLunar = true
                                    )
                                    statusMsg = "Đã lưu vào danh sách Sự kiện!"
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Tạo sự kiện", fontSize = 12.sp)
                            }
                            Button(
                                onClick = { onOpenDayDetail(selectedDate) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Xem luận giải", fontSize = 12.sp)
                            }
                        }
                        if (statusMsg != null) {
                            Text(statusMsg!!, color = EmeraldPrimary, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { visibleMonth = visibleMonth.minusMonths(1) }) {
                                Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                            }
                            Text("Tháng ${visibleMonth.monthValue} - ${visibleMonth.year}", style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { visibleMonth = visibleMonth.plusMonths(1) }) {
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                            }
                        }
                        MonthlyCalendarGrid(
                            currentMonth = visibleMonth,
                            selectedDate = selectedDate,
                            onDateSelected = { selectedDate = it }
                        )
                    }
                }
            }
        }
    }
}

// 2. Good Days Finder
@Composable
fun GoodDaysFinderScreen(
    purposeInitial: String,
    onOpenDayDetail: (LocalDate) -> Unit,
    onBack: () -> Unit
) {
    val purposes = listOf(
        "Tất cả", "Kết hôn", "Động thổ", "Xuất hành", "Nhập trạch",
        "Mua nhà", "Mua xe", "Khai trương", "Ký hợp đồng", "Thi cử", "Cắt tóc"
    )
    var taskQuery by remember {
        mutableStateOf(if (purposeInitial.equals("Tất cả", true)) "" else purposeInitial)
    }
    var onlyGoodDays by remember { mutableStateOf(true) }
    var targetMonth by remember { mutableStateOf(YearMonth.now()) }

    val activeTask = taskQuery.ifBlank { "Tất cả" }

    val evaluatedDays = remember(targetMonth, activeTask, onlyGoodDays) {
        (1..targetMonth.lengthOfMonth()).map { day ->
            val d = LunarCalendarEngine.getDayDetails(targetMonth.atDay(day))
            val eval = LunarCalendarEngine.evaluateDayForTask(d, activeTask)
            d to eval
        }.filter { (_, eval) ->
            !onlyGoodDays || eval.isRecommended
        }.sortedByDescending { (_, eval) -> eval.score }
    }

    Scaffold(
        topBar = { SubScreenTopBar(title = "Xem Ngày Tốt Xấu", onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { targetMonth = targetMonth.minusMonths(1) }) {
                                Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                            }
                            Text("Tháng ${targetMonth.monthValue} / ${targetMonth.year}", style = MaterialTheme.typography.titleMedium)
                            IconButton(onClick = { targetMonth = targetMonth.plusMonths(1) }) {
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                            }
                        }

                        OutlinedTextField(
                            value = taskQuery,
                            onValueChange = { taskQuery = it },
                            placeholder = { Text("Nhập việc cần xem (VD: cắt tóc, mua xe, cưới...)") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (taskQuery.isNotEmpty()) {
                                    IconButton(onClick = { taskQuery = "" }) {
                                        Icon(Icons.Rounded.Clear, contentDescription = "Xóa")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(purposes) { p ->
                                val isSel = if (p == "Tất cả") taskQuery.isBlank() else taskQuery.equals(p, true)
                                FilterChip(
                                    selected = isSel,
                                    onClick = { taskQuery = if (p == "Tất cả") "" else p },
                                    label = { Text(p, fontSize = 11.sp) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Kết quả: ${evaluatedDays.size} ngày phù hợp",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = onlyGoodDays,
                                    onClick = { onlyGoodDays = true },
                                    label = { Text("Chỉ ngày tốt", fontSize = 11.sp) }
                                )
                                FilterChip(
                                    selected = !onlyGoodDays,
                                    onClick = { onlyGoodDays = false },
                                    label = { Text("Cả tháng", fontSize = 11.sp) }
                                )
                            }
                        }
                    }
                }
            }

            items(evaluatedDays) { (item, eval) ->
                Card(
                    onClick = { onOpenDayDetail(item.solarDate) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                "${item.weekdayName}, ${item.solarDate.dayOfMonth}/${item.solarDate.monthValue}/${item.solarDate.year}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "Âm lịch ${item.lunarDate.day}/${item.lunarDate.month} • Ngày ${item.dayCanChi}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CoralAlert
                            )
                            Text(
                                "${item.truc} • Sao ${item.sao} • ${if (item.isHoangDao) "Hoàng Đạo" else "Bình hòa"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "${eval.matchedTask}: ${eval.advice}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (eval.isRecommended) MaterialTheme.colorScheme.primary else CoralAlert
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            color = when {
                                eval.score >= 70 -> MaterialTheme.colorScheme.primary
                                eval.score >= 55 -> GoldAccent
                                else -> CoralAlert
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "${eval.score}%",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 3. Feng Shui Direction Screen (Bat Trach)
@Composable
fun FengShuiDirectionScreen(
    titleSuffix: String,
    repository: AppRepository,
    onBack: () -> Unit
) {
    var birthYearStr by remember { mutableStateOf("${repository.userProfile.birthDate.year}") }
    var isMale by remember { mutableStateOf(repository.userProfile.isMale) }
    val year = (birthYearStr.toIntOrNull() ?: 1992).coerceIn(1920, 2040)
    val result = remember(year, isMale) { LunarCalendarEngine.calculateBatTrach(year, isMale) }

    Scaffold(
        topBar = { SubScreenTopBar(title = if (titleSuffix.isBlank()) "Xem Hướng Phong Thủy" else "Xem $titleSuffix", onBack = onBack) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("THÔNG TIN GIA CHỦ", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        OutlinedTextField(
                            value = birthYearStr,
                            onValueChange = { birthYearStr = it.filter(Char::isDigit).take(4) },
                            label = { Text("Năm sinh âm/dương (VD: 1992)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("Nam") })
                            FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("Nữ") })
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Text("Tuổi ${result.lunarYearCanChi} • Mệnh ${result.napAm}", fontWeight = FontWeight.Bold)
                                Text("Cung Phi: ${result.cungPhi}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            items(result.directions) { dir ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hướng ${dir.direction}", style = MaterialTheme.typography.titleMedium)
                            Text(dir.meaning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            color = if (dir.isGood) EmeraldPrimary else CoralAlert.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = dir.starName,
                                color = if (dir.isGood) Color.White else CoralAlert,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// 4. Lo Ban Ruler Screen
@Composable
fun LoBanRulerScreen(onBack: () -> Unit) {
    var rulerTab by remember { mutableIntStateOf(0) }
    var lengthCm by remember { mutableFloatStateOf(128f) }
    val result = remember(rulerTab, lengthCm) {
        LunarCalendarEngine.calculateLoBan(rulerTab, lengthCm.toDouble())
    }

    Scaffold(
        topBar = { SubScreenTopBar(title = "Thước Lỗ Ban", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TabRow(selectedTabIndex = rulerTab) {
                Tab(selected = rulerTab == 0, onClick = { rulerTab = 0 }, text = { Text("52.2 cm") })
                Tab(selected = rulerTab == 1, onClick = { rulerTab = 1 }, text = { Text("42.9 cm") })
                Tab(selected = rulerTab == 2, onClick = { rulerTab = 2 }, text = { Text("38.8 cm") })
            }

            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(result.rulerName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${((lengthCm * 10).roundToInt() / 10.0)} cm",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (result.segment.isGood) EmeraldPrimary else CoralAlert
                    )
                    Slider(
                        value = lengthCm,
                        onValueChange = { lengthCm = it },
                        valueRange = 20f..350f
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { lengthCm = (lengthCm - 1f).coerceAtLeast(10f) }, modifier = Modifier.weight(1f)) {
                            Text("-1 cm")
                        }
                        OutlinedButton(onClick = { lengthCm = (lengthCm + 1f).coerceAtMost(400f) }, modifier = Modifier.weight(1f)) {
                            Text("+1 cm")
                        }
                    }

                    Surface(
                        color = if (result.segment.isGood) EmeraldPrimary.copy(alpha = 0.12f) else CoralAlert.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Cung ${result.segment.name} — ${if (result.segment.isGood) "ĐẠI CÁT (TỐT)" else "CUNG XẤU (NÊN TRÁNH)"}",
                                fontWeight = FontWeight.Bold,
                                color = if (result.segment.isGood) EmeraldPrimary else CoralAlert
                            )
                            Text(result.segment.description, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "Các tiểu cung: ${result.segment.subSegments.joinToString(" • ")}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

// 5. Phong Thuy Compass Screen
@Composable
fun CompassScreen(
    repository: AppRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (rotSensor == null) {
            hasSensor = false
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val rotMatrix = FloatArray(9)
                    val orientation = FloatArray(3)
                    SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                    SensorManager.getOrientation(rotMatrix, orientation)
                    val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
                    azimuthDeg = deg
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sensorManager.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sensorManager.unregisterListener(listener) }
        }
    }

    val directionName = when {
        azimuthDeg < 22.5 || azimuthDeg >= 337.5 -> "Bắc"
        azimuthDeg < 67.5 -> "Đông Bắc"
        azimuthDeg < 112.5 -> "Đông"
        azimuthDeg < 157.5 -> "Đông Nam"
        azimuthDeg < 202.5 -> "Nam"
        azimuthDeg < 247.5 -> "Tây Nam"
        azimuthDeg < 292.5 -> "Tây"
        else -> "Tây Bắc"
    }

    val batTrach = remember(repository.userProfile) {
        LunarCalendarEngine.calculateBatTrach(repository.userProfile.birthDate.year, repository.userProfile.isMale)
    }
    val dirAdvice = batTrach.directions.find { it.direction == directionName }

    Scaffold(
        topBar = { SubScreenTopBar(title = "La Bàn Phong Thủy", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                "${azimuthDeg.roundToInt()}° — Hướng $directionName",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )

            Box(
                modifier = Modifier.size(250.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 12f
                    drawCircle(color = EmeraldPrimary.copy(alpha = 0.1f), radius = radius, center = center)
                    drawCircle(color = EmeraldPrimary, radius = radius, center = center, style = Stroke(width = 6f))

                    // Needle rotated by -azimuth
                    val rad = Math.toRadians((-azimuthDeg - 90).toDouble())
                    val tip = Offset(
                        center.x + (radius * 0.72f * cos(rad)).toFloat(),
                        center.y + (radius * 0.72f * sin(rad)).toFloat()
                    )
                    val tail = Offset(
                        center.x - (radius * 0.45f * cos(rad)).toFloat(),
                        center.y - (radius * 0.45f * sin(rad)).toFloat()
                    )
                    drawLine(CoralAlert, center, tip, strokeWidth = 10f, cap = StrokeCap.Round)
                    drawLine(Color.Gray, center, tail, strokeWidth = 8f, cap = StrokeCap.Round)
                    drawCircle(GoldAccent, radius = 14f, center = center)
                }
            }

            if (!hasSensor) {
                Text(
                    "Thiết bị không có cảm biến la bàn. Kéo thanh dưới để mô phỏng góc quay:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Slider(value = azimuthDeg, onValueChange = { azimuthDeg = it }, valueRange = 0f..359f)
            }

            if (dirAdvice != null) {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Theo tuổi ${batTrach.lunarYearCanChi} (${batTrach.cungPhi})", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "${dirAdvice.direction}: ${dirAdvice.starName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (dirAdvice.isGood) EmeraldPrimary else CoralAlert
                        )
                        Text(dirAdvice.meaning, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

// 6. Gieo Que Screen
@Composable
fun GieoQueScreen(
    repository: AppRepository,
    onBack: () -> Unit
) {
    var result by remember { mutableStateOf(repository.lastQueResult) }

    Scaffold(
        topBar = { SubScreenTopBar(title = "Gieo Quẻ Hôm Nay", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CoralAlert, modifier = Modifier.size(48.dp))
                    Text("Cây Phúc Lành: ${repository.gieoQueStreak}/7 ngày", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (1..7).forEach { day ->
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(if (day <= repository.gieoQueStreak) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                if (day <= repository.gieoQueStreak) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                } else {
                                    Text("$day", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { result = repository.drawFortune() },
                        colors = ButtonDefaults.buttonColors(containerColor = CoralAlert),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Gieo Quẻ Ngay", fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (result != null) {
                val que = result!!
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "LỜI BÌNH QUẺ HÔM NAY",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            que.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            que.summary,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            que.advice,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

// 7. Tu Vi / Zodiac / Numerology / Van Khan / Baby Name / Compatibility
@Composable
fun AstroTextToolScreen(
    mode: String,
    repository: AppRepository,
    onBack: () -> Unit
) {
    val profile = repository.userProfile
    val batTrach = remember(profile) { LunarCalendarEngine.calculateBatTrach(profile.birthDate.year, profile.isMale) }
    val zodiac = remember(profile) { LunarCalendarEngine.calculateWesternZodiac(profile.birthDate.dayOfMonth, profile.birthDate.monthValue) }
    val lifePath = remember(profile) { LunarCalendarEngine.calculateLifePathNumber(profile.birthDate) }

    var partnerYear by remember { mutableStateOf("1994") }

    // Văn khấn: ô tìm kiếm, nhóm đang chọn, bài đang mở
    var vkQuery by remember { mutableStateOf("") }
    var vkCategory by remember { mutableStateOf(VanKhanData.ALL) }
    var vkExpanded by remember { mutableStateOf<String?>(null) }
    val todayDetails = remember { LunarCalendarEngine.getDayDetails(LocalDate.now()) }

    val title = when (mode) {
        "tu_vi" -> "Lá Số Tử Vi Cá Nhân"
        "zodiac" -> "12 Cung Hoàng Đạo"
        "numerology" -> "Thần Số Học"
        "van_khan" -> "Văn Khấn Cổ Truyền"
        "baby_name" -> "Đặt Tên Cho Con"
        else -> "Xem Tuổi Hợp Nhau"
    }

    Scaffold(topBar = { SubScreenTopBar(title = title, onBack = onBack) }) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (mode) {
                "tu_vi" -> {
                    item {
                        InfoBlockCard(
                            "Tổng quan bản mệnh (${profile.name})",
                            "• Tuổi âm lịch: ${batTrach.lunarYearCanChi}\n• Ngũ hành nạp âm: ${batTrach.napAm}\n• Cung phi Bát Trạch: ${batTrach.cungPhi}\n• Cung Hoàng Đạo: $zodiac\n• Con số chủ đạo: ${lifePath.first}"
                        )
                    }
                    item {
                        InfoBlockCard(
                            "Hướng cát lợi",
                            batTrach.directions.filter { it.isGood }.joinToString("\n") { "• ${it.direction} (${it.starName}): ${it.meaning}" }
                        )
                    }
                    item {
                        TuViGiaCard(repository = repository)
                    }
                }
                "zodiac" -> {
                    val allSigns = listOf(
                        "Bạch Dương", "Kim Ngưu", "Song Tử", "Cự Giải", "Sư Tử", "Xử Nữ",
                        "Thiên Bình", "Bọ Cạp", "Nhân Mã", "Ma Kết", "Bảo Bình", "Song Ngư"
                    )
                    items(allSigns) { sign ->
                        InfoBlockCard(
                            if (sign == zodiac) "$sign (Cung của bạn)" else sign,
                            LunarCalendarEngine.getZodiacHoroscope(sign, LocalDate.now())
                        )
                    }
                }
                "numerology" -> {
                    item {
                        InfoBlockCard(
                            "Con số chủ đạo của bạn: ${lifePath.first}",
                            lifePath.second
                        )
                    }
                }
                "van_khan" -> {
                    vanKhanSection(
                        query = vkQuery,
                        onQueryChange = { vkQuery = it },
                        selectedCategory = vkCategory,
                        onCategoryChange = { vkCategory = it },
                        expandedId = vkExpanded,
                        onToggle = { id -> vkExpanded = if (vkExpanded == id) null else id },
                        render = { raw ->
                            VanKhanData.render(
                                raw,
                                profile.name,
                                todayDetails.lunarDate.day,
                                todayDetails.lunarDate.month,
                                todayDetails.yearCanChi
                            )
                        }
                    )
                }
                "baby_name" -> {
                    val (_, hanh) = LunarCalendarEngine.getYearNapAm(LocalDate.now().year)
                    item {
                        InfoBlockCard(
                            "Gợi ý đặt tên bé sinh năm ${LunarCalendarEngine.getYearCanChi(LocalDate.now().year)} (Hành $hanh)",
                            "• Bé trai hợp mệnh: Minh Khôi, Gia Bảo, Đức Anh, Quang Huy, Bảo Long, Thiên Phúc.\n• Bé gái hợp mệnh: Minh Châu, Bảo Ngọc, An Nhiên, Thảo Linh, Gia Hân, Khánh Vy.\n• Lưu ý: Tránh trùng tên kỵ húy trong gia tộc và ưu tiên thanh bằng trắc hài hòa."
                        )
                    }
                }
                else -> {
                    item {
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = partnerYear,
                                    onValueChange = { partnerYear = it.filter(Char::isDigit).take(4) },
                                    label = { Text("Năm sinh của đối phương (VD: 1994)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                val y2 = (partnerYear.toIntOrNull() ?: 1994).coerceIn(1930, 2030)
                                val (score, desc) = LunarCalendarEngine.checkCompatibility(profile.birthDate.year, y2)
                                Text("Mức độ hòa hợp: $score%", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                                Text(desc, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoBlockCard(title: String, body: String) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
