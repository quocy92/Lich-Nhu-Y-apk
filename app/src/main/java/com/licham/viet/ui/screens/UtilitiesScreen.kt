package com.licham.viet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.SwapHoriz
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
private val CardBorderGray = Color(0xFFE5E7EB)
private val BadgeHotRed = Color(0xFFFF3B30)
private val BadgeNewRed = Color(0xFFE53935)

fun defaultUtilityTools(): List<UtilityToolItem> = listOf(
    UtilityToolItem("convert_date", "Đổi Ngày Âm - Dương", "Tiện Ích", Icons.Outlined.SwapHoriz, Color(0xFF1E88E5)),
    UtilityToolItem("tu_vi_chart", "Lá Số Tử Vi", "Tiện Ích", Icons.Outlined.SelfImprovement, Color(0xFF2E7D32), ToolBadge.HOT),
    UtilityToolItem("prayers", "Văn Khấn", "Tiện Ích", Icons.Outlined.MenuBook, Color(0xFFC62828)),
    UtilityToolItem("good_bad_days", "Ngày Tốt Xấu", "Tiện Ích", Icons.Outlined.EventAvailable, BrandGreen)
)

@Composable
fun UtilitiesSection(
    tools: List<UtilityToolItem>,
    onToolClick: (UtilityToolItem) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(bottom = 24.dp)
) {
    var searchQuery by remember { mutableStateOf("") }

    val sections: List<UtilityGroupSection> = remember(tools, searchQuery) {
        val trimmedQuery = searchQuery.trim()
        val matchingTools = tools.filter { tool ->
            trimmedQuery.isEmpty() || tool.title.contains(trimmedQuery, ignoreCase = true)
        }

        if (matchingTools.isEmpty()) {
            emptyList()
        } else {
            listOf(
                UtilityGroupSection(
                    title = if (trimmedQuery.isNotEmpty()) "Kết quả tìm kiếm" else "Tiện Ích",
                    items = matchingTools
                )
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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

                    val rows = section.items.chunked(2)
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
                                repeat(2 - rowTools.size) {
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
                    .padding(horizontal = 8.dp, vertical = 10.dp),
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
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 16.sp,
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
