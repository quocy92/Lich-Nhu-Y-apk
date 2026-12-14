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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.licham.viet.ui.theme.CoralAlert
import com.licham.viet.ui.theme.EmeraldPrimary
import com.licham.viet.ui.theme.GoldAccent

data class UtilityToolItem(
    val id: String,
    val title: String,
    val category: String,
    val icon: ImageVector,
    val tint: Color,
    val route: String,
    val badge: String? = null
)

@Composable
fun UtilitiesScreen(
    onOpenTool: (String) -> Unit,
    onOpenEventsTab: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tất cả") }

    val categories = listOf(
        "Tất cả",
        "Xem Ngày Tốt",
        "Phong Thủy",
        "Tử Vi & Chiêm Tinh",
        "Tiện Ích Cuộc Sống"
    )

    val allTools = remember {
        listOf(
            // Xem Ngay Tot
            UtilityToolItem("good_all", "Ngày Tốt Xấu", "Xem Ngày Tốt", Icons.Rounded.EventAvailable, EmeraldPrimary, "good_days"),
            UtilityToolItem("good_wedding", "Kết Hôn", "Xem Ngày Tốt", Icons.Rounded.Favorite, CoralAlert, "good_days:Kết hôn"),
            UtilityToolItem("good_ground", "Động Thổ", "Xem Ngày Tốt", Icons.Rounded.HomeWork, Color(0xFF7B5EA7), "good_days:Động thổ"),
            UtilityToolItem("good_travel", "Xuất Hành", "Xem Ngày Tốt", Icons.Rounded.FlightTakeoff, EmeraldPrimary, "good_days:Xuất hành"),
            UtilityToolItem("good_move", "Nhập Trạch", "Xem Ngày Tốt", Icons.Rounded.Home, GoldAccent, "good_days:Nhập trạch"),
            UtilityToolItem("good_house", "Mua Nhà", "Xem Ngày Tốt", Icons.Rounded.Business, Color(0xFF2B6CB0), "good_days:Mua nhà"),
            UtilityToolItem("good_car", "Mua Xe", "Xem Ngày Tốt", Icons.Rounded.DirectionsCar, Color(0xFF2C7A7B), "good_days:Mua xe"),
            UtilityToolItem("good_exam", "Thi Cử - Phỏng Vấn", "Xem Ngày Tốt", Icons.Rounded.School, Color(0xFF4A5568), "good_days:Thi cử"),
            UtilityToolItem("good_open", "Khai Trương", "Xem Ngày Tốt", Icons.Rounded.Storefront, CoralAlert, "good_days:Khai trương"),
            UtilityToolItem("good_contract", "Ký Hợp Đồng", "Xem Ngày Tốt", Icons.Rounded.EditNote, EmeraldPrimary, "good_days:Ký hợp đồng"),
            // Phong Thuy
            UtilityToolItem("fs_house", "Xem Hướng Nhà", "Phong Thủy", Icons.Rounded.Home, EmeraldPrimary, "feng_shui:Hướng nhà"),
            UtilityToolItem("fs_altar", "Xem Hướng Bàn Thờ", "Phong Thủy", Icons.Rounded.VerifiedUser, GoldAccent, "feng_shui:Hướng bàn thờ"),
            UtilityToolItem("fs_kitchen", "Xem Hướng Bếp", "Phong Thủy", Icons.Rounded.HomeWork, CoralAlert, "feng_shui:Hướng bếp"),
            UtilityToolItem("fs_desk", "Hướng Bàn Làm Việc", "Phong Thủy", Icons.Rounded.Business, Color(0xFF2B6CB0), "feng_shui:Bàn làm việc"),
            UtilityToolItem("fs_loban", "Thước Lỗ Ban", "Phong Thủy", Icons.Rounded.Straighten, EmeraldPrimary, "lo_ban"),
            UtilityToolItem("fs_compass", "La Bàn Phong Thủy", "Phong Thủy", Icons.Rounded.Explore, GoldAccent, "compass"),
            // Tu Vi & Chiem Tinh
            UtilityToolItem("tv_laso", "Lá Số Tử Vi", "Tử Vi & Chiêm Tinh", Icons.Rounded.AutoAwesome, CoralAlert, "tu_vi", "Hot"),
            UtilityToolItem("tv_zodiac", "12 Cung Hoàng Đạo", "Tử Vi & Chiêm Tinh", Icons.Rounded.Star, Color(0xFF3D5A80), "zodiac"),
            UtilityToolItem("tv_num", "Thần Số Học", "Tử Vi & Chiêm Tinh", Icons.Rounded.Calculate, EmeraldPrimary, "numerology"),
            UtilityToolItem("tv_gieoque", "Gieo Quẻ Hôm Nay", "Tử Vi & Chiêm Tinh", Icons.Rounded.AutoAwesome, CoralAlert, "gieo_que"),
            // Tien Ich Cuoc Song
            UtilityToolItem("util_convert", "Đổi Ngày Âm - Dương", "Tiện Ích Cuộc Sống", Icons.Rounded.SwapHoriz, EmeraldPrimary, "date_converter"),
            UtilityToolItem("util_vankhan", "Văn Khấn Cổ Truyền", "Tiện Ích Cuộc Sống", Icons.Rounded.MenuBook, GoldAccent, "van_khan"),
            UtilityToolItem("util_gio", "Nhắc Ngày Giỗ", "Tiện Ích Cuộc Sống", Icons.Rounded.NotificationsActive, Color(0xFF7B5EA7), "events"),
            UtilityToolItem("util_name", "Đặt Tên Cho Con", "Tiện Ích Cuộc Sống", Icons.Rounded.ChildCare, Color(0xFFE07A5F), "baby_name", "Mới"),
            UtilityToolItem("util_match", "Xem Tuổi Hợp Nhau", "Tiện Ích Cuộc Sống", Icons.Rounded.Favorite, CoralAlert, "compatibility"),
            UtilityToolItem("util_month", "Lịch Tháng & Sự Kiện", "Tiện Ích Cuộc Sống", Icons.Rounded.CalendarMonth, EmeraldPrimary, "date_converter"),
            UtilityToolItem("util_event", "Danh Sách Sự Kiện", "Tiện Ích Cuộc Sống", Icons.Rounded.Event, Color(0xFF2B6CB0), "events")
        )
    }

    val filteredTools = allTools.filter { tool ->
        val matchesCategory = selectedCategory == "Tất cả" || tool.category == selectedCategory
        val matchesSearch = searchQuery.isBlank() ||
            tool.title.contains(searchQuery, ignoreCase = true) ||
            tool.category.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    val grouped = filteredTools.groupBy { it.category }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Tìm kiếm công cụ (La bàn, Lỗ Ban, Tử vi...)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            grouped.forEach { (categoryName, tools) ->
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = categoryName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        val rows = tools.chunked(3)
                        rows.forEach { rowTools ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowTools.forEach { tool ->
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                if (tool.route == "events") onOpenEventsTab()
                                                else onOpenTool(tool.route)
                                            },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 14.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(tool.tint.copy(alpha = 0.14f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = tool.icon,
                                                        contentDescription = tool.title,
                                                        tint = tool.tint,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Text(
                                                    text = tool.title,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    textAlign = TextAlign.Center,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    minLines = 2
                                                )
                                            }
                                            if (tool.badge != null) {
                                                Surface(
                                                    color = CoralAlert,
                                                    shape = RoundedCornerShape(bottomStart = 10.dp),
                                                    modifier = Modifier.align(Alignment.TopEnd)
                                                ) {
                                                    Text(
                                                        text = tool.badge,
                                                        color = Color.White,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                repeat(3 - rowTools.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
