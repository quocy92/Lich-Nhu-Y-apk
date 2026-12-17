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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.licham.viet.data.AppRepository
import com.licham.viet.data.EventCategory
import com.licham.viet.data.LunarCalendarEngine
import com.licham.viet.reminder.EventReminderScheduler
import com.licham.viet.ui.theme.CoralAlert
import com.licham.viet.ui.theme.EmeraldPrimary
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    repository: AppRepository,
    onOpenDayDetail: (LocalDate) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Tất cả", "Ngày giỗ", "Ngày sinh nhật")
    var showAddDialog by remember { mutableStateOf(false) }

    val today = LocalDate.now()
    val systemHolidays = remember(today) {
        LunarCalendarEngine.getUpcomingHolidays(today, 90)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("SỰ KIỆN", fontWeight = FontWeight.Bold) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = EmeraldPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Thêm sự kiện")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, fontWeight = FontWeight.SemiBold) }
                    )
                }
            }

            val filteredCustom = repository.customEvents.filter { ev ->
                when (selectedTab) {
                    1 -> ev.category == EventCategory.GIO
                    2 -> ev.category == EventCategory.SINH_NHAT
                    else -> true
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (filteredCustom.isNotEmpty()) {
                    item {
                        Text(
                            text = "Sự kiện cá nhân & gia đình",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(filteredCustom, key = { it.id }) { event ->
                        val lunar = LunarCalendarEngine.convertSolar2Lunar(event.solarDate)
                        val daysDiff = ChronoUnit.DAYS.between(today, event.solarDate)
                        val diffLabel = when {
                            daysDiff == 0L -> "Hôm nay"
                            daysDiff > 0L -> "$daysDiff ngày nữa"
                            else -> "${-daysDiff} ngày trước"
                        }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDayDetail(event.solarDate) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = event.category.label,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(diffLabel, style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(event.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${event.solarDate.dayOfMonth}-${event.solarDate.monthValue}-${event.solarDate.year} (${lunar.day}-${lunar.month} âm lịch)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (event.note.isNotBlank()) {
                                        Text(
                                            event.note,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        EventReminderScheduler.cancelReminder(context, event.id.hashCode())
                                        repository.removeEvent(event.id)
                                    }
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Xóa", tint = CoralAlert)
                                }
                            }
                        }
                    }
                }

                if (selectedTab == 0) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Ngày lễ & Mùng 1 / Rằm sắp tới",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(systemHolidays) { holiday ->
                        val daysDiff = ChronoUnit.DAYS.between(today, holiday.solarDate)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenDayDetail(holiday.solarDate) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.Event,
                                        contentDescription = null,
                                        tint = if (holiday.isLunarHoliday) CoralAlert else EmeraldPrimary
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(holiday.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = if (daysDiff == 0L) "Hôm nay" else "$daysDiff ngày nữa",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "${holiday.solarDate.dayOfMonth}-${holiday.solarDate.monthValue}-${holiday.solarDate.year}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        holiday.lunarLabel,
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
    }

    if (showAddDialog) {
        AddEventDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, day, month, year, cat, isLunar, note ->
                val solar = if (isLunar) {
                    LunarCalendarEngine.convertLunar2Solar(day, month, year)
                } else {
                    runCatching { LocalDate.of(year, month, day) }.getOrElse { LocalDate.now() }
                }
                repository.addEvent(
                    title = title,
                    solarDate = solar,
                    category = cat,
                    note = note,
                    date = solar,
                    isLunar = isLunar
                )

                val createdEvent = repository.customEvents.lastOrNull {
                    it.title == title && it.solarDate == solar
                }
                val reminderId = createdEvent?.id?.hashCode() ?: "$title-$solar".hashCode()
                val lunar = LunarCalendarEngine.convertSolar2Lunar(solar)
                val dateLabel = if (isLunar) {
                    "$day/$month/$year ÂL (${solar.dayOfMonth}/${solar.monthValue}/${solar.year} DL)"
                } else {
                    "${solar.dayOfMonth}/${solar.monthValue}/${solar.year} DL (${lunar.day}/${lunar.month} ÂL)"
                }

                EventReminderScheduler.scheduleReminder(
                    context = context,
                    notificationId = reminderId,
                    triggerAt = solar.atTime(7, 30),
                    title = "Nhắc ${cat.label}: $title",
                    message = if (note.isNotBlank()) "$dateLabel • $note" else "Ngày $dateLabel"
                )
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddEventDialog(
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, Int, EventCategory, Boolean, String) -> Unit
) {
    val today = LocalDate.now()
    var title by remember { mutableStateOf("") }
    var dayStr by remember { mutableStateOf("${today.dayOfMonth}") }
    var monthStr by remember { mutableStateOf("${today.monthValue}") }
    var yearStr by remember { mutableStateOf("${today.year}") }
    var note by remember { mutableStateOf("") }
    var isLunar by remember { mutableStateOf(false) }
    var category by remember { mutableStateOf(EventCategory.GIO) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm sự kiện mới") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên sự kiện (VD: Giỗ ông bà)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayStr,
                        onValueChange = { dayStr = it.filter(Char::isDigit).take(2) },
                        label = { Text("Ngày") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = monthStr,
                        onValueChange = { monthStr = it.filter(Char::isDigit).take(2) },
                        label = { Text("Tháng") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = yearStr,
                        onValueChange = { yearStr = it.filter(Char::isDigit).take(4) },
                        label = { Text("Năm") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Nhập theo ngày Âm lịch")
                    Switch(checked = isLunar, onCheckedChange = { isLunar = it })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(EventCategory.GIO, EventCategory.SINH_NHAT, EventCategory.CA_NHAN).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú (tùy chọn)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val d = (dayStr.toIntOrNull() ?: today.dayOfMonth).coerceIn(1, 31)
                    val m = (monthStr.toIntOrNull() ?: today.monthValue).coerceIn(1, 12)
                    val y = (yearStr.toIntOrNull() ?: today.year).coerceIn(1900, 2100)
                    if (title.isNotBlank()) {
                        onSave(title, d, m, y, category, isLunar, note)
                    }
                }
            ) { Text("Lưu") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}
