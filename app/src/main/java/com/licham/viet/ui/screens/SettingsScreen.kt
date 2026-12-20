package com.licham.viet.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import com.licham.viet.WidgetSync
import com.licham.viet.data.AppBgPreset
import com.licham.viet.data.AppColorPreset
import com.licham.viet.data.AppRepository
import com.licham.viet.data.AppWallpaperMode
import com.licham.viet.data.LunarCalendarEngine
import com.licham.viet.data.ThemePreference
import com.licham.viet.data.WallpaperStorage
import com.licham.viet.ui.components.SubScreenTopBar
import com.licham.viet.widget.LargeMonthWidget
import com.licham.viet.widget.MediumWeekWidget
import com.licham.viet.widget.SmallLunarWidget
import com.licham.viet.widget.TinyLunarWidget
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    repository: AppRepository,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = { SubScreenTopBar(title = "Cài Đặt Giao Diện & Widget", onBack = onBack) }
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
                AppearanceAndWidgetSettingsCards(repository = repository)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceAndWidgetSettingsCards(repository: AppRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val pickWallpaperLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = WallpaperStorage.importFromUri(context, uri)
            if (savedPath != null) {
                repository.updateCustomWallpaperPath(savedPath)
            }
        }
    }

    val syncWidgets: () -> Unit = {
        WidgetSync.refreshAllNow(context)
        scope.launch {
            runCatching { TinyLunarWidget().updateAll(context) }
            runCatching { SmallLunarWidget().updateAll(context) }
            runCatching { MediumWeekWidget().updateAll(context) }
            runCatching { LargeMonthWidget().updateAll(context) }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Giao diện & Màu sắc trong App", style = MaterialTheme.typography.titleMedium)
                }

                Text(
                    "Chế độ Sáng / Tối",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemePreference.entries.forEach { pref ->
                        FilterChip(
                            selected = repository.currentThemePreference == pref,
                            onClick = {
                                repository.updateTheme(pref)
                                syncWidgets()
                            },
                            label = { Text(pref.label, fontSize = 12.sp) }
                        )
                    }
                }

                Text(
                    "Màu chủ đạo",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppColorPreset.entries.forEach { preset ->
                        val selected = repository.currentColorPreset == preset
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    repository.updateAppColorPreset(preset)
                                    syncWidgets()
                                }
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(preset.primaryHex))
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(preset.label, fontSize = 10.sp)
                        }
                    }
                }

                Text(
                    "Màu nền App (khi ở chế độ Sáng)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AppBgPreset.entries.forEach { bg ->
                        val selected = repository.currentBgPreset == bg
                        FilterChip(
                            selected = selected,
                            onClick = { repository.updateAppBgPreset(bg) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(bg.colorHex))
                                        .border(1.dp, Color.Gray.copy(alpha = 0.4f), CircleShape)
                                )
                            },
                            label = { Text(bg.label, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Hình nền App", style = MaterialTheme.typography.titleMedium)
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = repository.currentWallpaperMode == AppWallpaperMode.NONE,
                        onClick = { repository.updateAppWallpaperMode(AppWallpaperMode.NONE) },
                        label = { Text("Màu nền thuần", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = repository.currentWallpaperMode == AppWallpaperMode.MOON_CLOUD,
                        onClick = { repository.updateAppWallpaperMode(AppWallpaperMode.MOON_CLOUD) },
                        label = { Text("Trăng Mây (có sẵn)", fontSize = 11.sp) }
                    )
                    if (repository.appWallpaperCustomPath.isNotBlank()) {
                        FilterChip(
                            selected = repository.currentWallpaperMode == AppWallpaperMode.CUSTOM,
                            onClick = { repository.updateAppWallpaperMode(AppWallpaperMode.CUSTOM) },
                            label = { Text("Ảnh đã chọn", fontSize = 11.sp) }
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            pickWallpaperLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Text("Chọn ảnh từ điện thoại")
                    }
                    if (repository.appWallpaperCustomPath.isNotBlank()) {
                        TextButton(onClick = { repository.clearCustomWallpaper() }) {
                            Text("Xóa ảnh")
                        }
                    }
                }
            }
        }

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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.FormatSize, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Kích thước chữ trong App", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "${(repository.appFontScale * 100).roundToInt()}%",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Slider(
                    value = repository.appFontScale,
                    onValueChange = { repository.updateAppFontScale(it) },
                    valueRange = 0.85f..1.30f
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Nhỏ" to 0.85f, "Vừa" to 1.0f, "Lớn" to 1.15f, "Rất lớn" to 1.30f).forEach { (lbl, scale) ->
                        FilterChip(
                            selected = kotlin.math.abs(repository.appFontScale - scale) < 0.04f,
                            onClick = { repository.updateAppFontScale(scale) },
                            label = { Text(lbl, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("Tùy chỉnh Widget Màn Hình Chính", style = MaterialTheme.typography.titleMedium)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Kích thước chữ Widget",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        "${(repository.widgetFontScale * 100).roundToInt()}%",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Slider(
                    value = repository.widgetFontScale,
                    onValueChange = { repository.updateWidgetFontScale(it) },
                    onValueChangeFinished = { syncWidgets() },
                    valueRange = 0.85f..1.30f
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Nhỏ" to 0.85f, "Vừa" to 1.0f, "Lớn" to 1.15f, "Rất lớn" to 1.30f).forEach { (lbl, scale) ->
                        FilterChip(
                            selected = kotlin.math.abs(repository.widgetFontScale - scale) < 0.04f,
                            onClick = {
                                repository.updateWidgetFontScale(scale)
                                syncWidgets()
                            },
                            label = { Text(lbl, fontSize = 11.sp) }
                        )
                    }
                }

                val today = LocalDate.now()
                val details = LunarCalendarEngine.getDayDetails(today)
                val activeColor = repository.currentColorPreset
                val isDarkWidget = repository.currentThemePreference == ThemePreference.DARK
                val wBgColor = if (isDarkWidget) Color(0xFF181A20) else Color(0xFFF5F7FC)
                val wTitleColor = if (isDarkWidget) Color.White else Color(activeColor.primaryHex)
                val wMainColor = if (isDarkWidget) Color.White else Color(0xFF121C18)
                val wSubColor = if (isDarkWidget) Color(0xFFFFD6A5) else Color(0xFFD94A38)
                val wScale = repository.widgetFontScale

                Text(
                    "Xem trước Widget 2×2:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = wBgColor,
                        shape = RoundedCornerShape(22.dp),
                        tonalElevation = 2.dp,
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .size(164.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(22.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = details.weekdayName,
                                color = wTitleColor,
                                fontSize = (13f * wScale).sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "${today.dayOfMonth}",
                                color = wMainColor,
                                fontSize = (38f * wScale).sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Text(
                                text = "${details.lunarDate.day}/${details.lunarDate.month} ${details.yearCanChi}",
                                color = wSubColor,
                                fontSize = (11f * wScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                text = "Ngày ${details.dayCanChi}",
                                color = if (isDarkWidget) Color.White.copy(alpha = 0.78f) else Color(0xFF5A6862),
                                fontSize = (10f * wScale).sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
