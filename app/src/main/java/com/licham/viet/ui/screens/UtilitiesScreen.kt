package com.licham.viet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TempleBuddhist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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

enum class ToolBadge {
    NONE,
    HOT,
    NEW
}

data class UtilityToolItem(
    val id: String,
    val title: String,
    val category: String,
    val icon: ImageVector,
    val iconTint: Color,
    val badge: ToolBadge = ToolBadge.NONE
)

data class UtilityGroupSection(
    val title: String,
    val items: List<UtilityToolItem>
)

private val BrandGreen = Color(0xFF1B8A4B)
private val SoftGreenBg = Color(0xFFE8F5EC)
private val CardBorderGray = Color(0xFFE5E7EB)
private val BadgeHotRed = Color(0xFFFF3B30)
private val BadgeNewRed = Color(0xFFE53935)

fun defaultUtilityTools(): List<UtilityToolItem> = listOf(
    // Tiện Ích Phổ Biến
    UtilityToolItem("convert_date", "Đổi Ngày Âm - Dương", "Tiện Ích Phổ Biến", Icons.Outlined.SwapHoriz, Color(0xFF1E88E5)),
    UtilityToolItem("month_calendar", "Lịch Tháng", "Tiện Ích Phổ Biến", Icons.Outlined.CalendarMonth, BrandGreen),
    UtilityToolItem("elder_sage", "Thầy Lão Đại", "Tiện Ích Phổ Biến", Icons.Outlined.PersonSearch, Color(0xFF8D6E63)),
    UtilityToolItem("prayers", "Văn Khấn", "Tiện Ích Phổ Biến", Icons.Outlined.MenuBook, Color(0xFFC62828)),
    UtilityToolItem("zodiac_12", "12 Cung Hoàng Đạo", "Tiện Ích Phổ Biến", Icons.Outlined.AutoAwesome, Color(0xFF3949AB)),
    UtilityToolItem("tu_vi_chart", "Lá Số Tử Vi", "Tiện Ích Phổ Biến", Icons.Outlined.SelfImprovement, Color(0xFF2E7D32), ToolBadge.HOT),
    UtilityToolItem("baby_naming", "Đặt Tên Cho Con", "Tiện Ích Phổ Biến", Icons.Outlined.ChildCare, Color(0xFF00897B), ToolBadge.NEW),
    UtilityToolItem("daily_horoscope", "Bản Tin Tử Vi", "Tiện Ích Phổ Biến", Icons.Outlined.ArticleIcon(), Color(0xFF5E35B1)),

    // Lịch Và Sự Kiện
    UtilityToolItem("event_month_cal", "Lịch Tháng", "Lịch Và Sự Kiện", Icons.Outlined.CalendarMonth, BrandGreen),
    UtilityToolItem("year_calendar", "Lịch Năm", "Lịch Và Sự Kiện", Icons.Outlined.EventAvailable, Color(0xFF00796B)),
    UtilityToolItem("events_list", "Sự Kiện", "Lịch Và Sự Kiện", Icons.Outlined.Cake, Color(0xFFD81B60)),

    // Xem Ngày Tốt
    UtilityToolItem("good_bad_days", "Ngày Tốt Xấu", "Xem Ngày Tốt", Icons.Outlined.EventAvailable, BrandGreen),
    UtilityToolItem("wedding", "Kết Hôn", "Xem Ngày Tốt", Icons.Outlined.FavoriteBorder, Color(0xFFE53935)),
    UtilityToolItem("engagement", "Dạm Ngõ", "Xem Ngày Tốt", Icons.Outlined.PeopleOutline, Color(0xFF8E24AA)),
    UtilityToolItem("groundbreaking", "Động Thổ", "Xem Ngày Tốt", Icons.Outlined.Home, Color(0xFF6D4C41)),
    UtilityToolItem("depart", "Xuất Hành", "Xem Ngày Tốt", Icons.Outlined.FlightTakeoff, Color(0xFF0288D1)),
    UtilityToolItem("housewarming", "Nhập Trạch", "Xem Ngày Tốt", Icons.Outlined.Home, BrandGreen),
    UtilityToolItem("buy_house", "Mua Nhà", "Xem Ngày Tốt", Icons.Outlined.Home, Color(0xFF1565C0)),
    UtilityToolItem("buy_car", "Mua Xe", "Xem Ngày Tốt", Icons.Outlined.DirectionsCar, Color(0xFF2E7D32)),
    UtilityToolItem("exam_interview", "Thi Cử - Phỏng Vấn", "Xem Ngày Tốt", Icons.Outlined.School, Color(0xFF5C6BC0)),
    UtilityToolItem("paperwork", "Làm Giấy Tờ", "Xem Ngày Tốt", Icons.Outlined.Description, Color(0xFF00838F)),
    UtilityToolItem("grand_opening", "Khai Trương", "Xem Ngày Tốt", Icons.Outlined.ContentCut, Color(0xFFD84315)),
    UtilityToolItem("sign_contract", "Ký Hợp Đồng", "Xem Ngày Tốt", Icons.Outlined.EditNote, Color(0xFF283593)),
    UtilityToolItem("reburial", "Sang Cát", "Xem Ngày Tốt", Icons.Outlined.TempleBuddhist, Color(0xFF4E342E)),
    UtilityToolItem("move_altar", "Dời Bàn Thờ", "Xem Ngày Tốt", Icons.Outlined.LocalFireDepartment, Color(0xFFBF360C)),
    UtilityToolItem("setup_altar", "Lập Bàn Thờ", "Xem Ngày Tốt", Icons.Outlined.TempleBuddhist, Color(0xFFB71C1C)),
    UtilityToolItem("star_worship", "Cúng Sao Giải Hạn", "Xem Ngày Tốt", Icons.Outlined.Spa, Color(0xFF6A1B9A)),
    UtilityToolItem("house_blessing", "Trấn Trạch", "Xem Ngày Tốt", Icons.Outlined.Explore, Color(0xFF00695C)),
    UtilityToolItem("peace_prayer", "Cầu An - Làm Phúc", "Xem Ngày Tốt", Icons.Outlined.SelfImprovement, BrandGreen),
    UtilityToolItem("new_job", "Nhận Công Việc Mới", "Xem Ngày Tốt", Icons.Outlined.BusinessCenter, Color(0xFF1976D2)),

    // Phong Thuỷ
    UtilityToolItem("house_direction", "Xem Hướng Nhà", "Phong Thuỷ", Icons.Outlined.Home, BrandGreen),
    UtilityToolItem("altar_direction", "Xem Hướng Bàn Thờ", "Phong Thuỷ", Icons.Outlined.TempleBuddhist, Color(0xFFD84315)),
    UtilityToolItem("kitchen_direction", "Xem Hướng Bếp Nấu", "Phong Thuỷ", Icons.Outlined.LocalFireDepartment, Color(0xFFE65100)),
    UtilityToolItem("bedroom_direction", "Xem Hướng Phòng Ngủ", "Phong Thuỷ", Icons.Outlined.Bed, Color(0xFF5E35B1)),
    UtilityToolItem("desk_direction", "Xem Hướng Làm Việc", "Phong Thuỷ", Icons.Outlined.BusinessCenter, Color(0xFF0277BD)),
    UtilityToolItem("luban_ruler", "Thước Lỗ Ban", "Phong Thuỷ", Icons.Outlined.Straighten, Color(0xFFC62828)),
    UtilityToolItem("fengshui_compass", "La Bàn Phong Thuỷ", "Phong Thuỷ", Icons.Outlined.Explore, Color(0xFF2E7D32)),

    // Tử Vi và Chiêm Tinh
    UtilityToolItem("astro_tu_vi", "Lá Số Tử Vi", "Tử Vi và Chiêm Tinh", Icons.Outlined.SelfImprovement, Color(0xFF2E7D32), ToolBadge.HOT),

    // Tiện Ích Cuộc Sống
    UtilityToolItem("life_convert_date", "Đổi Ngày Âm - Dương", "Tiện Ích Cuộc Sống", Icons.Outlined.SwapHoriz, BrandGreen),
    UtilityToolItem("life_prayers", "Văn Khấn", "Tiện Ích Cuộc Sống", Icons.Outlined.MenuBook, Color(0xFFC62828)),
    UtilityToolItem("anniversary_reminder", "Nhắc Ngày Giỗ", "Tiện Ích Cuộc Sống", Icons.Outlined.NotificationsActive, Color(0xFF00897B)),
    UtilityToolItem("life_baby_naming", "Đặt Tên Cho Con", "Tiện Ích Cuộc Sống", Icons.Outlined.ChildCare, Color(0xFF00897B), ToolBadge.NEW),
    UtilityToolItem("age_compatibility", "Xem Tuổi Hợp Nhau", "Tiện Ích Cuộc Sống", Icons.Outlined.PeopleOutline, Color(0xFFD81B60))
)

@Composable
private fun Icons.Outlined.ArticleIcon(): ImageVector = Icons.Outlined.Description

@Composable
fun UtilitiesSection(
    tools: List<UtilityToolItem>,
    onToolClick: (UtilityToolItem) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(bottom = 24.dp)
) {
    var searchQuery by remember { mutableStateOf("") }
    val chipCategories = remember(tools) {
        val distinct = tools.map { it.category }.distinct()
        listOf("Tất cả") + distinct
    }
    var selectedCategory by remember { mutableStateOf("Tất cả") }

    val sections: List<UtilityGroupSection> = remember(tools, searchQuery, selectedCategory) {
        val trimmedQuery = searchQuery.trim()
        val matchingTools = tools.filter { tool ->
            val matchCategory = selectedCategory == "Tất cả" || tool.category == selectedCategory
            val matchQuery = trimmedQuery.isEmpty() ||
                tool.title.contains(trimmedQuery, ignoreCase = true) ||
                tool.category.contains(trimmedQuery, ignoreCase = true)
            matchCategory && matchQuery
        }

        if (trimmedQuery.isNotEmpty()) {
            listOf(UtilityGroupSection("Kết quả tìm kiếm", matchingTools))
        } else if (selectedCategory == "Tất cả") {
            matchingTools.groupBy { it.category }.map { (cat, list) ->
                UtilityGroupSection(title = cat, items = list)
            }
        } else {
            listOf(UtilityGroupSection(title = selectedCategory, items = matchingTools))
        }.filter { it.items.isNotEmpty() }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Thanh tìm kiếm công cụ
        item(key = "search_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .border(1.dp, CardBorderGray, RoundedCornerShape(10.dp)),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    placeholder = {
                        Text(
                            text = "Tìm kiếm công cụ",
                            color = Color(0xFF9CA3AF),
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Xóa tìm kiếm",
                                    tint = Color(0xFF6B7280)
                                )
                            }
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = BrandGreen
                    )
                )

                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = BrandGreen
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Tìm kiếm",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Dải thẻ lọc danh mục ngang
        item(key = "category_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                chipCategories.forEach { category ->
                    val isSelected = selectedCategory == category
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedCategory = category },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) SoftGreenBg else Color(0xFFF3F4F6)
                    ) {
                        Text(
                            text = category,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            color = if (isSelected) BrandGreen else Color(0xFF4B5563),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (sections.isEmpty()) {
            item(key = "empty_state") {
                Text(
                    text = "Không tìm thấy công cụ phù hợp.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    textAlign = TextAlign.Center,
                    color = Color(0xFF6B7280),
                    fontSize = 14.sp
                )
            }
        } else {
            items(sections, key = { it.title }) { section ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    val rows = section.items.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowTools ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowTools.forEach { tool ->
                                    UtilityTileCard(
                                        tool = tool,
                                        onClick = { onToolClick(tool) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(3 - rowTools.size) {
                                    Spacer(modifier = Modifier.weight(1f))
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
private fun UtilityTileCard(
    tool: UtilityToolItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, CardBorderGray, RoundedCornerShape(12.dp))
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(12.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = tool.icon,
                    contentDescription = tool.title,
                    tint = tool.iconTint,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = tool.title,
                    color = Color(0xFF1F2937),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 15.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (tool.badge != ToolBadge.NONE) {
            val (badgeText, badgeColor) = when (tool.badge) {
                ToolBadge.HOT -> "Hot" to BadgeHotRed
                ToolBadge.NEW -> "NEW" to BadgeNewRed
                ToolBadge.NONE -> "" to Color.Transparent
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-6).dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(badgeColor)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badgeText,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun UtilitiesScreen(
    onOpenTool: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tools = remember { defaultUtilityTools() }
    UtilitiesSection(
        tools = tools,
        onToolClick = { tool -> onOpenTool(tool.id) },
        modifier = modifier
    )
}
