package com.licham.viet.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.licham.viet.R
import com.licham.viet.data.AppRepository
import com.licham.viet.data.AppWallpaperMode
import com.licham.viet.data.LunarCalendarEngine
import com.licham.viet.ui.components.MonthlyCalendarGrid
import com.licham.viet.ui.components.SectionHeader
import com.licham.viet.ui.theme.CoralAlert
import com.licham.viet.ui.theme.EmeraldPrimary
import com.licham.viet.ui.theme.GoldAccent
import java.io.File
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

private data class HomeQuickTool(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val tint: Color
)

@Composable
fun HomeScreen(
    repository: AppRepository,
    onOpenDayDetail: (LocalDate) -> Unit,
    onOpenTool: (String) -> Unit,
    onOpenEventsTab: () -> Unit = {}
) {
    val selectedDate = repository.selectedDate
    val details = remember(selectedDate) { LunarCalendarEngine.getDayDetails(selectedDate) }
    val profile = repository.userProfile
    val birthDate = profile.birthDate
    val zodiacSign = remember(birthDate) {
        birthDate?.let {
            LunarCalendarEngine.calculateWesternZodiac(it.dayOfMonth, it.monthValue)
        }
    }
    val userYearCanChi = remember(birthDate) {
        birthDate?.let {
            LunarCalendarEngine.getYearCanChi(it.year)
        }
    }

    val wallpaperMode = repository.currentWallpaperMode
    val customPath = repository.appWallpaperCustomPath
    val customBitmap = remember(wallpaperMode, customPath) {
        if (wallpaperMode == AppWallpaperMode.CUSTOM && customPath.isNotBlank()) {
            val file = File(customPath)
            if (file.exists()) {
                runCatching {
                    val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                    BitmapFactory.decodeFile(customPath, opts)?.asImageBitmap()
                }.getOrNull()
            } else null
        } else null
    }

    var showMonthCalendar by remember { mutableStateOf(false) }
    var visibleMonth by remember(selectedDate) { mutableStateOf(YearMonth.from(selectedDate)) }
    var aiAnswer by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val quickTools = remember {
        listOf(
            HomeQuickTool(
                id = "convert_date",
                title = "Đổi ngày Âm - Dương",
                icon = Icons.Rounded.SwapHoriz,
                tint = Color(0xFF1E88E5)
            ),
            HomeQuickTool(
                id = "prayers",
                title = "Văn khấn",
                icon = Icons.Rounded.MenuBook,
                tint = Color(0xFFC62828)
            ),
            HomeQuickTool(
                id = "good_bad_days",
                title = "Ngày tốt xấu",
                icon = Icons.Rounded.EventAvailable,
                tint = Color(0xFF1B8A4B)
            ),
            HomeQuickTool(
                id = "tu_vi_chart",
                title = "Lá số tử vi",
                icon = Icons.Rounded.SelfImprovement,
                tint = Color(0xFF2E7D32)
            )
        )
    }

    val filteredTools = remember(searchQuery, quickTools) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            quickTools
        } else {
            quickTools.filter { it.title.contains(q, ignoreCase = true) }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        val weekScores = remember(selectedDate) {
            (0..6).map { offset ->
                val d = selectedDate.plusDays(offset.toLong())
                d to LunarCalendarEngine.getDayDetails(d)
            }
        }
        val upcomingHolidays = remember(selectedDate) {
            LunarCalendarEngine.getUpcomingHolidays(selectedDate, 45).take(4)
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (wallpaperMode == AppWallpaperMode.MOON_CLOUD) {
                Image(
                    painter = painterResource(id = R.drawable.bg_moon_cloud),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.72f))
                )
            } else if (wallpaperMode == AppWallpaperMode.CUSTOM && customBitmap != null) {
                Image(
                    bitmap = customBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.68f))
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (wallpaperMode == AppWallpaperMode.NONE) MaterialTheme.colorScheme.background
                        else Color.Transparent
                    )
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showMonthCalendar = !showMonthCalendar }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Tháng ${selectedDate.monthValue}, ${selectedDate.year}",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (selectedDate != LocalDate.now()) {
                                AssistChip(
                                    onClick = { repository.selectedDate = LocalDate.now() },
                                    label = { Text("Hôm nay") }
                                )
                            }
                            IconButton(onClick = { onOpenTool("settings") }) {
                                Icon(
                                    Icons.Rounded.Settings,
                                    contentDescription = "Cài đặt",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(visible = showMonthCalendar) {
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
                                    Text(
                                        text = "Tháng ${visibleMonth.monthValue} / ${visibleMonth.year}",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    IconButton(onClick = { visibleMonth = visibleMonth.plusMonths(1) }) {
                                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                                    }
                                }
                                MonthlyCalendarGrid(
                                    currentMonth = visibleMonth,
                                    selectedDate = selectedDate,
                                    onDateSelected = {
                                        repository.selectedDate = it
                                        visibleMonth = YearMonth.from(it)
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(repository.currentColorPreset.darkHex),
                                                Color(repository.currentColorPreset.primaryHex)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 8.dp, vertical = 20.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 36.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = if (details.isHoangDao) GoldAccent else Color.White.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = if (details.isHoangDao) "Ngày Hoàng Đạo" else "Ngày Hắc Đạo",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = "Tiết ${details.tietKhi}",
                                            color = Color.White.copy(alpha = 0.88f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = "${selectedDate.dayOfMonth}",
                                        fontSize = 64.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        lineHeight = 66.sp
                                    )
                                    Text(
                                        text = details.weekdayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White.copy(alpha = 0.95f)
                                    )
                                    if (details.holidayName != null) {
                                        Spacer(Modifier.height(6.dp))
                                        Surface(
                                            color = Color.White.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = details.holidayName,
                                                color = Color(0xFFFFEBA8),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = { repository.selectedDate = selectedDate.minusDays(1) },
                                    modifier = Modifier.align(Alignment.CenterStart)
                                ) {
                                    Icon(
                                        Icons.Rounded.ChevronLeft,
                                        contentDescription = "Ngày trước",
                                        tint = Color.White.copy(alpha = 0.9f)
                                    )
                                }

                                IconButton(
                                    onClick = { repository.selectedDate = selectedDate.plusDays(1) },
                                    modifier = Modifier.align(Alignment.CenterEnd)
                                ) {
                                    Icon(
                                        Icons.Rounded.ChevronRight,
                                        contentDescription = "Ngày sau",
                                        tint = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = "Năm ${details.yearCanChi}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Tháng ${details.monthCanChi}",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "Ngày ${details.dayCanChi} • Giờ ${details.hourCanChi}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${details.lunarDate.day}",
                                            fontSize = 38.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CoralAlert,
                                            lineHeight = 40.sp
                                        )
                                        Text(
                                            text = buildString {
                                                append("Tháng ${details.lunarDate.month}")
                                                if (details.lunarDate.isLeap) append(" nhuận")
                                                append(" (${if (details.lunarDate.monthLength == 30) "đủ" else "thiếu"})")
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Hành ${details.hanh} (${details.napAm}) | Sao ${details.sao} | ${details.truc}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.Schedule,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Giờ Hoàng Đạo: " + details.gioHoangDao.joinToString(", ") {
                                                    "${it.name.substringAfter(' ')} (${it.range})"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = { onOpenDayDetail(selectedDate) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text("Xem chi tiết ngày & luận giải", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SectionHeader(title = "TIỆN ÍCH NHANH")

                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                leadingIcon = {
                                    Icon(
                                        Icons.Rounded.Search,
                                        contentDescription = "Tìm kiếm tiện ích"
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = "Xóa từ khóa"
                                            )
                                        }
                                    }
                                },
                                placeholder = {
                                    Text(
                                        text = "Tìm kiếm tiện ích (đổi ngày, văn khấn, tử vi...)",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )

                            if (filteredTools.isEmpty()) {
                                Text(
                                    text = "Không tìm thấy tiện ích phù hợp.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                filteredTools.chunked(2).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowItems.forEach { tool ->
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { onOpenTool(tool.id) },
                                                shape = RoundedCornerShape(14.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(34.dp)
                                                            .clip(CircleShape)
                                                            .background(tool.tint.copy(alpha = 0.14f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = tool.icon,
                                                            contentDescription = tool.title,
                                                            tint = tool.tint,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = tool.title,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                        if (rowItems.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SectionHeader(title = "ĐIỂM NGÀY TỐT 7 NGÀY TỚI")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                weekScores.forEach { (date, dInfo) ->
                                    val isSelected = date == selectedDate
                                    val barColor = when {
                                        isSelected -> MaterialTheme.colorScheme.primary
                                        dInfo.score >= 65 -> GoldAccent
                                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onOpenDayDetail(date) }
                                            .padding(horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Bottom
                                    ) {
                                        Text(
                                            text = "${dInfo.score}%",
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(22.dp)
                                                .height((dInfo.score * 0.85f).dp)
                                                .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                                .background(barColor)
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = "${date.dayOfMonth}/${date.monthValue}",
                                            fontSize = 10.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SectionHeader(
                                title = "NGÀY SẮP TỚI",
                                actionText = "Xem thêm",
                                onActionClick = onOpenEventsTab
                            )
                            upcomingHolidays.forEach { item ->
                                val daysLeft = ChronoUnit.DAYS.between(selectedDate, item.solarDate)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onOpenDayDetail(item.solarDate) }
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = if (daysLeft == 0L) "Hôm nay" else "$daysLeft ngày nữa",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${item.solarDate.dayOfMonth}-${item.solarDate.monthValue}-${item.solarDate.year}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = item.lunarLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SectionHeader(
                                title = "TỬ VI HÀNG NGÀY - 12 CUNG HOÀNG ĐẠO",
                                actionText = "Chi tiết",
                                onActionClick = { onOpenTool("zodiac") }
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = GoldAccent)
                                Spacer(Modifier.width(8.dp))
                                val zodiacLabel = zodiacSign ?: "Chưa rõ cung"
                                val ageLabel = userYearCanChi?.let { " • Tuổi $it" }.orEmpty()
                                Text(
                                    text = "$zodiacLabel$ageLabel",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                text = LunarCalendarEngine.getZodiacHoroscope(
                                    zodiacSign ?: "Bạch Dương",
                                    selectedDate
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (aiAnswer != null) {
        AlertDialog(
            onDismissRequest = { aiAnswer = null },
            title = { Text("Lời khuyên từ Tử Vi Gia") },
            text = { Text(aiAnswer ?: "") },
            confirmButton = {
                Button(
                    onClick = { aiAnswer = null },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("Đã hiểu")
                }
            }
        )
    }
}
