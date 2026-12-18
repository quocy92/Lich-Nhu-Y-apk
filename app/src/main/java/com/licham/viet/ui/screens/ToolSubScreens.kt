package com.licham.viet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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

// 1. Đổi ngày Âm - Dương
@Composable
fun DateConverterScreen(
    repository: AppRepository,
    onOpenDayDetail: (LocalDate) -> Unit,
    onBack: () -> Unit
) {
    var modeTab by remember { mutableIntStateOf(0) } // 0: DL -> AL, 1: AL -> DL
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
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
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
                                val y = (inputYear.toIntOrNull() ?: LocalDate.now().year).coerceIn(1900, 2100)
                                val converted = if (modeTab == 0) {
                                    runCatching {
                                        LocalDate.of(y, m, d.coerceAtMost(YearMonth.of(y, m).lengthOfMonth()))
                                    }.getOrElse { LocalDate.now() }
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
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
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
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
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

// 2. Ngày tốt xấu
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
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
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

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for ((dayItem, eval) in evaluatedDays) {
                        key(dayItem.solarDate) {
                            Card(
                                onClick = { onOpenDayDetail(dayItem.solarDate) },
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
                                            "${dayItem.weekdayName}, ${dayItem.solarDate.dayOfMonth}/${dayItem.solarDate.monthValue}/${dayItem.solarDate.year}",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            "Âm lịch ${dayItem.lunarDate.day}/${dayItem.lunarDate.month} • Ngày ${dayItem.dayCanChi}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CoralAlert
                                        )
                                        Text(
                                            "${dayItem.truc} • Sao ${dayItem.sao} • ${if (dayItem.isHoangDao) "Hoàng Đạo" else "Bình hòa"}",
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
        }
    }
}

// 3. Văn Khấn
@Composable
fun VanKhanScreen(
    onBack: () -> Unit
) {
    val entries: List<String> = remember {
        runCatching {
            val source: Any = VanKhanData.items
            when (source) {
                is Iterable<*> -> source.mapNotNull { it?.toString() }
                is Array<*> -> source.mapNotNull { it?.toString() }
                else -> listOf(source.toString())
            }
        }.getOrDefault(emptyList())
    }
    var expandedIndex by remember { mutableStateOf<Int?>(0) }

    Scaffold(
        topBar = { SubScreenTopBar(title = "Văn Khấn Cổ Truyền", onBack = onBack) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            for (i in entries.indices) {
                val rawText = entries[i]
                val isExpanded = expandedIndex == i
                val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
                val titleText = lines.firstOrNull().orEmpty().ifBlank { "Bài văn khấn #${i + 1}" }
                val bodyText = if (lines.size > 1) lines.drop(1).joinToString("\n") else rawText

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedIndex = if (isExpanded) null else i }
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = titleText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (isExpanded) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = bodyText,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 22.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// 4. Lá số tử vi
@Composable
fun TuViChartScreen(
    repository: AppRepository,
    onBack: () -> Unit
) {
    val profile = repository.userProfile
    val birthDate = profile.birthDate

    var dayText by remember(birthDate) { mutableStateOf(birthDate?.dayOfMonth?.toString().orEmpty()) }
    var monthText by remember(birthDate) { mutableStateOf(birthDate?.monthValue?.toString().orEmpty()) }
    var yearText by remember(birthDate) { mutableStateOf(birthDate?.year?.toString().orEmpty()) }
    var isMale by remember(profile.isMale) { mutableStateOf(profile.isMale) }

    val parsedDate = remember(dayText, monthText, yearText) {
        val d = dayText.toIntOrNull()
        val m = monthText.toIntOrNull()
        val y = yearText.toIntOrNull()
        if (d != null && m != null && y != null && y in 1920..2099 && m in 1..12) {
            val safeDay = d.coerceIn(1, YearMonth.of(y, m).lengthOfMonth())
            LocalDate.of(y, m, safeDay)
        } else {
            null
        }
    }

    val lunarBirth = remember(parsedDate) {
        parsedDate?.let { LunarCalendarEngine.convertSolar2Lunar(it) }
    }
    val yearCanChi = remember(lunarBirth) {
        lunarBirth?.let { LunarCalendarEngine.getYearCanChi(it.year) }
    }
    val batTrach = remember(parsedDate, isMale) {
        parsedDate?.let { LunarCalendarEngine.calculateBatTrach(it.year, isMale) }
    }
    val zodiac = remember(parsedDate) {
        parsedDate?.let { LunarCalendarEngine.calculateWesternZodiac(it.dayOfMonth, it.monthValue) }
    }

    Scaffold(
        topBar = { SubScreenTopBar(title = "Lá Số Tử Vi", onBack = onBack) }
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
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Thông tin lập lá số", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = dayText,
                                onValueChange = { dayText = it.filter(Char::isDigit).take(2) },
                                label = { Text("Ngày") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = monthText,
                                onValueChange = { monthText = it.filter(Char::isDigit).take(2) },
                                label = { Text("Tháng") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = yearText,
                                onValueChange = { yearText = it.filter(Char::isDigit).take(4) },
                                label = { Text("Năm") },
                                singleLine = true,
                                modifier = Modifier.weight(1.3f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("Nam") })
                            FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("Nữ") })
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (parsedDate != null && lunarBirth != null && batTrach != null) {
                            Text("Hồ sơ: ${profile.name.ifBlank { "Người dùng" }}", style = MaterialTheme.typography.titleMedium)
                            Text("Dương lịch: ${parsedDate.dayOfMonth}/${parsedDate.monthValue}/${parsedDate.year}")
                            Text(
                                "Âm lịch: ${lunarBirth.day}/${lunarBirth.month}/${lunarBirth.year} • Tuổi ${yearCanChi.orEmpty()}",
                                color = CoralAlert,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text("Nạp âm / Mệnh: ${batTrach.napAm}")
                            Text("Cung Phi: ${batTrach.cungPhi}")
                            Text("Cung hoàng đạo: ${zodiac.orEmpty()}")
                        } else {
                            Text(
                                "Chưa có đủ ngày sinh hợp lệ để lập lá số. Hãy nhập Ngày / Tháng / Năm ở trên hoặc cập nhật trong Hồ sơ.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
