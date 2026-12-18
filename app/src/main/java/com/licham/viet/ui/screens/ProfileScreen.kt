package com.licham.viet.ui.screens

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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.licham.viet.data.AppRepository
import com.licham.viet.data.LunarCalendarEngine
import com.licham.viet.ui.theme.CoralAlert
import com.licham.viet.ui.theme.GoldAccent
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun ProfileScreen(
    repository: AppRepository,
    onOpenDayDetail: (LocalDate) -> Unit
) {
    val profile = repository.userProfile
    val birthDate = profile.birthDate

    val lunarBirth = remember(birthDate) {
        birthDate?.let { LunarCalendarEngine.convertSolar2Lunar(it) }
    }
    val yearCanChi = remember(lunarBirth?.year) {
        lunarBirth?.let { LunarCalendarEngine.getYearCanChi(it.year) }
    }
    val batTrach = remember(birthDate, profile.isMale) {
        birthDate?.let { LunarCalendarEngine.calculateBatTrach(it.year, profile.isMale) }
    }
    val zodiac = remember(birthDate) {
        birthDate?.let {
            LunarCalendarEngine.calculateWesternZodiac(it.dayOfMonth, it.monthValue)
        }
    }

    var showEditDialog by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(repository.currentColorPreset.darkHex),
                                Color(repository.currentColorPreset.primaryHex)
                            )
                        )
                    )
                    .padding(horizontal = 18.dp, vertical = 22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(GoldAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = profile.name.trim().firstOrNull()?.uppercase() ?: "U",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = profile.name.ifBlank { "Người dùng" },
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                val birthLabel = birthDate?.let {
                                    "${it.dayOfMonth}/${it.monthValue}/${it.year}"
                                } ?: "Chưa cập nhật ngày sinh"
                                Text(
                                    text = "$birthLabel • ${if (profile.isMale) "Nam" else "Nữ"}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Sửa hồ sơ",
                                tint = Color.White
                            )
                        }
                    }

                    if (birthDate != null && lunarBirth != null && batTrach != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Ngày sinh âm lịch: ${lunarBirth.day}/${lunarBirth.month} năm ${yearCanChi.orEmpty()}",
                            color = Color(0xFFFFEBA8),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Mệnh: ${batTrach.napAm}",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Cung Phi: ${batTrach.cungPhi}",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Cung hoàng đạo (phương Tây): ${zodiac.orEmpty()}",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = "Bấm biểu tượng sửa để cập nhật ngày sinh và xem Mệnh / Cung Phi.",
                            color = Color(0xFFFFEBA8),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Appearance & Widget Settings
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                AppearanceAndWidgetSettingsCards(repository = repository)
            }
        }

        // Reset data
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { confirmReset = true },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CoralAlert.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = CoralAlert
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Khôi phục dữ liệu mặc định",
                        color = CoralAlert,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        var name by remember(profile.name) { mutableStateOf(profile.name) }
        var day by remember(birthDate) { mutableStateOf(birthDate?.dayOfMonth?.toString().orEmpty()) }
        var month by remember(birthDate) { mutableStateOf(birthDate?.monthValue?.toString().orEmpty()) }
        var year by remember(birthDate) { mutableStateOf(birthDate?.year?.toString().orEmpty()) }
        var isMale by remember(profile.isMale) { mutableStateOf(profile.isMale) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Cập nhật hồ sơ cá nhân") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Họ tên") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = day,
                            onValueChange = { day = it.filter(Char::isDigit).take(2) },
                            label = { Text("Ngày") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = month,
                            onValueChange = { month = it.filter(Char::isDigit).take(2) },
                            label = { Text("Tháng") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = year,
                            onValueChange = { year = it.filter(Char::isDigit).take(4) },
                            label = { Text("Năm") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = isMale,
                            onClick = { isMale = true },
                            label = { Text("Nam") }
                        )
                        FilterChip(
                            selected = !isMale,
                            onClick = { isMale = false },
                            label = { Text("Nữ") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleanName = name.trim().ifBlank { "Người dùng" }
                        val parsedYear = year.trim().toIntOrNull()
                        val parsedMonth = month.trim().toIntOrNull()
                        val parsedDay = day.trim().toIntOrNull()

                        val resolvedBirthDate = when {
                            parsedYear != null && parsedMonth != null && parsedDay != null -> {
                                val y = parsedYear.coerceIn(1920, 2099)
                                val m = parsedMonth.coerceIn(1, 12)
                                val maxDay = YearMonth.of(y, m).lengthOfMonth()
                                val d = parsedDay.coerceIn(1, maxDay)
                                LocalDate.of(y, m, d)
                            }
                            day.isBlank() && month.isBlank() && year.isBlank() -> null
                            else -> repository.userProfile.birthDate
                        }

                        repository.updateProfile(cleanName, resolvedBirthDate, isMale)
                        showEditDialog = false
                    }
                ) {
                    Text("Lưu")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Xác nhận đặt lại") },
            text = { Text("Thao tác này sẽ xóa các sự kiện cá nhân và ngày đã lưu.") },
            confirmButton = {
                Button(
                    onClick = {
                        repository.resetAllData()
                        confirmReset = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralAlert)
                ) {
                    Text("Đồng ý")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}
