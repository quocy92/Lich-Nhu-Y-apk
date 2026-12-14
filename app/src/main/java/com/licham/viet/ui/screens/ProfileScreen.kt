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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FamilyRestroom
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
import androidx.compose.material3.Surface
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
import com.licham.viet.data.ThemePreference
import com.licham.viet.ui.theme.CoralAlert
import com.licham.viet.ui.theme.EmeraldDark
import com.licham.viet.ui.theme.EmeraldPrimary
import com.licham.viet.ui.theme.GoldAccent
import java.time.LocalDate

@Composable
fun ProfileScreen(
    repository: AppRepository,
    onOpenDayDetail: (LocalDate) -> Unit
) {
    val profile = repository.userProfile
    val lunarBirth = remember(profile.birthDate) { LunarCalendarEngine.convertSolar2Lunar(profile.birthDate) }
    val yearCanChi = remember(lunarBirth.year) { LunarCalendarEngine.getYearCanChi(lunarBirth.year) }
    val batTrach = remember(profile) { LunarCalendarEngine.calculateBatTrach(profile.birthDate.year, profile.isMale) }
    val zodiac = remember(profile.birthDate) {
        LunarCalendarEngine.calculateWesternZodiac(profile.birthDate.dayOfMonth, profile.birthDate.monthValue)
    }

    var showEditDialog by remember { mutableStateOf(false) }
    var showAddFamilyDialog by remember { mutableStateOf(false) }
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
                    .background(Brush.verticalGradient(listOf(EmeraldDark, EmeraldPrimary)))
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
                                    text = profile.name.firstOrNull()?.uppercase() ?: "U",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(profile.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(
                                    "${profile.birthDate.dayOfMonth}/${profile.birthDate.monthValue}/${profile.birthDate.year} • ${if (profile.isMale) "Nam" else "Nữ"}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Sửa hồ sơ", tint = Color.White)
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Ngày sinh âm lịch: ${lunarBirth.day}/${lunarBirth.month} năm $yearCanChi",
                        color = Color(0xFFFFEBA8),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("Mệnh: ${batTrach.napAm}", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    Text("Cung Phi: ${batTrach.cungPhi}", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    Text("Cung hoàng đạo (phương Tây): $zodiac", color = Color.White, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Theme selector
        item {
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Giao diện hiển thị", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemePreference.entries.forEach { pref ->
                            FilterChip(
                                selected = repository.themePreference == pref,
                                onClick = { repository.updateTheme(pref) },
                                label = { Text(pref.label, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        }

        // Family Members
        item {
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.FamilyRestroom, contentDescription = null, tint = EmeraldPrimary)
                            Spacer(Modifier.width(8.dp))
                            Text("Hồ Sơ Thành Viên Gia Đình", style = MaterialTheme.typography.titleMedium)
                        }
                        IconButton(onClick = { showAddFamilyDialog = true }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Thêm thành viên")
                        }
                    }
                    if (repository.familyMembers.isEmpty()) {
                        Text("Chưa có thành viên nào.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        repository.familyMembers.forEach { member ->
                            val mBt = LunarCalendarEngine.calculateBatTrach(member.birthDate.year, member.isMale)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${member.name} (${member.relation})", fontWeight = FontWeight.SemiBold)
                                    Text(
                                        "${member.birthDate.year} • ${mBt.lunarYearCanChi} • ${mBt.napAm}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { repository.removeFamilyMember(member.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Xóa", tint = CoralAlert)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Saved Dates
        item {
            Card(
                modifier = Modifier.padding(horizontal = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = GoldAccent)
                        Spacer(Modifier.width(8.dp))
                        Text("Ngày đã lưu (${repository.savedDates.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    if (repository.savedDates.isEmpty()) {
                        Text("Nhấn biểu tượng lưu ở màn hình Chi Tiết Ngày để đánh dấu ngày đẹp.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        repository.savedDates.forEach { date ->
                            val lunar = LunarCalendarEngine.convertSolar2Lunar(date)
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenDayDetail(date) }
                            ) {
                                Text(
                                    "${date.dayOfMonth}/${date.monthValue}/${date.year} (${lunar.day}/${lunar.month} ÂL)",
                                    modifier = Modifier.padding(10.dp),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Reset data
        item {
            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .clickable { confirmReset = true },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CoralAlert.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = CoralAlert)
                    Spacer(Modifier.width(10.dp))
                    Text("Khôi phục dữ liệu mặc định", color = CoralAlert, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(profile.name) }
        var day by remember { mutableStateOf("${profile.birthDate.dayOfMonth}") }
        var month by remember { mutableStateOf("${profile.birthDate.monthValue}") }
        var year by remember { mutableStateOf("${profile.birthDate.year}") }
        var isMale by remember { mutableStateOf(profile.isMale) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Cập nhật hồ sơ cá nhân") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Họ tên") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = day, onValueChange = { day = it.filter(Char::isDigit).take(2) }, label = { Text("Ngày") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = month, onValueChange = { month = it.filter(Char::isDigit).take(2) }, label = { Text("Tháng") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = year, onValueChange = { year = it.filter(Char::isDigit).take(4) }, label = { Text("Năm") }, modifier = Modifier.weight(1.3f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("Nam") })
                        FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("Nữ") })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val d = (day.toIntOrNull() ?: 1).coerceIn(1, 28)
                    val m = (month.toIntOrNull() ?: 1).coerceIn(1, 12)
                    val y = (year.toIntOrNull() ?: 1992).coerceIn(1920, 2025)
                    repository.updateProfile(name, LocalDate.of(y, m, d), isMale)
                    showEditDialog = false
                }) { Text("Lưu") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Hủy") } }
        )
    }

    if (showAddFamilyDialog) {
        var name by remember { mutableStateOf("") }
        var relation by remember { mutableStateOf("Con") }
        var year by remember { mutableStateOf("2020") }
        var isMale by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showAddFamilyDialog = false },
            title = { Text("Thêm thành viên gia đình") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Họ tên") }, singleLine = true)
                    OutlinedTextField(value = relation, onValueChange = { relation = it }, label = { Text("Quan hệ (VD: Vợ, Con, Bố)") }, singleLine = true)
                    OutlinedTextField(value = year, onValueChange = { year = it.filter(Char::isDigit).take(4) }, label = { Text("Năm sinh") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("Nam") })
                        FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("Nữ") })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val y = (year.toIntOrNull() ?: 2000).coerceIn(1920, 2026)
                    if (name.isNotBlank()) {
                        repository.addFamilyMember(name, relation, LocalDate.of(y, 1, 1), isMale)
                    }
                    showAddFamilyDialog = false
                }) { Text("Thêm") }
            },
            dismissButton = { TextButton(onClick = { showAddFamilyDialog = false }) { Text("Hủy") } }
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
                ) { Text("Đồng ý") }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Hủy") } }
        )
    }
}
