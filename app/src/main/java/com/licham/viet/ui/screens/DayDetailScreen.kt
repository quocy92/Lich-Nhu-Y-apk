package com.licham.viet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.licham.viet.data.AppRepository
import com.licham.viet.data.LunarCalendarEngine
import com.licham.viet.ui.components.SubScreenTopBar
import com.licham.viet.ui.theme.CoralAlert
import com.licham.viet.ui.theme.EmeraldPrimary
import com.licham.viet.ui.theme.GoldAccent
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayDetailScreen(
    initialDate: LocalDate,
    repository: AppRepository,
    onBack: () -> Unit
) {
    var date by remember { mutableStateOf(initialDate) }
    val details = remember(date) { LunarCalendarEngine.getDayDetails(date) }
    val isSaved = repository.savedDates.contains(date)
    val birthDate = repository.userProfile.birthDate
    val userYearCanChi = remember(birthDate) {
        birthDate?.let { LunarCalendarEngine.getYearCanChi(it.year) }
    }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "Ngày ${date.dayOfMonth}, Tháng ${date.monthValue}, ${date.year}",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { repository.toggleSavedDate(date) }) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Lưu ngày",
                            tint = if (isSaved) GoldAccent else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Day Navigation: mũi tên nằm hai bên ô Dương lịch / Âm lịch, sát mép thẻ
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 14.dp, bottom = 12.dp)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(details.weekdayName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Dương lịch ${date.dayOfMonth}/${date.monthValue}/${date.year}  •  Âm lịch ${details.lunarDate.day}/${details.lunarDate.month}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { date = date.minusDays(1) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.ChevronLeft,
                                    contentDescription = "Ngày trước",
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("DƯƠNG LỊCH", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text("${date.dayOfMonth}", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                                        Text("Tháng ${date.monthValue}/${date.year}", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("ÂM LỊCH", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = CoralAlert)
                                        Text("${details.lunarDate.day}", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = CoralAlert)
                                        Text("Tháng ${details.lunarDate.month} ${details.yearCanChi}", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                            IconButton(
                                onClick = { date = date.plusDays(1) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = "Ngày sau",
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Can Chi, Nap Am, Tiết Khí, Tuổi Xung
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Thông tin chi tiết", style = MaterialTheme.typography.titleMedium)
                        DetailInfoRow("Ngày / Tháng / Năm", "${details.dayCanChi} / ${details.monthCanChi} / ${details.yearCanChi}")
                        DetailInfoRow("Tiết khí", details.tietKhi)
                        DetailInfoRow("Ngũ hành nạp âm", "${details.napAm} (${details.hanh})")
                        DetailInfoRow("Sao & Trực", "Sao ${details.sao}, ${details.truc}")
                        DetailInfoRow("Tuổi xung ngày", details.tuoiXung.joinToString(", "))
                    }
                }
            }

            // Luận giải ngày + Điểm đánh giá
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (userYearCanChi != null) {
                                    "Luận giải theo tuổi $userYearCanChi"
                                } else {
                                    "Luận giải chung trong ngày"
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Surface(
                                color = if (details.score >= 65) EmeraldPrimary else GoldAccent,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    "${details.score}%",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { details.score / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (details.score >= 65) EmeraldPrimary else GoldAccent
                        )
                        Text(
                            text = "Đánh giá chung: ${details.scoreLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text("Yếu tố tốt:", style = MaterialTheme.typography.titleMedium, color = EmeraldPrimary)
                        details.goodFactors.forEach { factor ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(factor, style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Text("Yếu tố cần lưu ý:", style = MaterialTheme.typography.titleMedium, color = CoralAlert)
                        details.badFactors.forEach { factor ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(Icons.Rounded.Cancel, contentDescription = null, tint = CoralAlert, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(factor, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            // Việc nên làm / Việc không nên làm + Màu hợp / Số may mắn
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Việc nên làm", style = MaterialTheme.typography.titleMedium, color = EmeraldPrimary)
                        details.shouldDo.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }

                        Spacer(Modifier.height(4.dp))
                        Text("Việc nên tránh", style = MaterialTheme.typography.titleMedium, color = CoralAlert)
                        details.shouldAvoid.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium) }

                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Màu hợp: ${details.luckyColors.joinToString(", ")}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                details.luckyNumbers.forEach { num ->
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("$num", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Giờ Hoàng Đạo grid
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Giờ Hoàng Đạo trong ngày", style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            details.gioHoangDao.forEach { gio ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(gio.range, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        Text(gio.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                        Text(gio.hanh, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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

@Composable
private fun DetailInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
