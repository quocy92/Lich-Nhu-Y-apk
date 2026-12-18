package com.licham.viet.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.licham.viet.data.AppRepository
import com.licham.viet.ui.screens.DateConverterScreen
import com.licham.viet.ui.screens.DayDetailScreen
import com.licham.viet.ui.screens.EventsScreen
import com.licham.viet.ui.screens.GoodDaysFinderScreen
import com.licham.viet.ui.screens.HomeScreen
import com.licham.viet.ui.screens.ProfileScreen
import com.licham.viet.ui.screens.SettingsScreen
import com.licham.viet.ui.screens.TuViChartScreen
import com.licham.viet.ui.screens.VanKhanScreen
import java.time.LocalDate

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun LichAmApp(repository: AppRepository) {
    val navController = rememberNavController()
    val tabs = listOf(
        BottomNavTab("home", "Trang chủ", Icons.Rounded.Home),
        BottomNavTab("events", "Sự kiện", Icons.Rounded.Event),
        BottomNavTab("profile", "Cá nhân", Icons.Rounded.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in tabs.map { it.route }

    val navigateToEvents: () -> Unit = {
        navController.navigate("events") {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navigateToTool: (String) -> Unit = { route ->
        when (route) {
            "date_converter", "convert_date", "life_convert_date" -> {
                navController.navigate("tool/date_converter")
            }
            "month_calendar", "event_month_cal", "year_calendar", "events_list", "anniversary_reminder" -> {
                navigateToEvents()
            }
            "settings" -> navController.navigate("tool/settings")
            "good_bad_days" -> navController.navigate("tool/good_days/Tất cả")
            "wedding", "engagement" -> navController.navigate("tool/good_days/Kết hôn")
            "groundbreaking" -> navController.navigate("tool/good_days/Động thổ")
            "depart" -> navController.navigate("tool/good_days/Xuất hành")
            "housewarming", "house_blessing" -> navController.navigate("tool/good_days/Nhập trạch")
            "buy_house" -> navController.navigate("tool/good_days/Mua nhà")
            "buy_car" -> navController.navigate("tool/good_days/Mua xe")
            "grand_opening" -> navController.navigate("tool/good_days/Khai trương")
            "sign_contract", "paperwork" -> navController.navigate("tool/good_days/Ký hợp đồng")
            "exam_interview", "new_job" -> navController.navigate("tool/good_days/Thi cử")
            "reburial", "move_altar", "setup_altar", "star_worship", "peace_prayer" -> {
                navController.navigate("tool/good_days/Tất cả")
            }
            "tu_vi", "tu_vi_chart", "astro_tu_vi", "daily_horoscope", "elder_sage" -> {
                navController.navigate("tool/astro/tu_vi")
            }
            "zodiac", "zodiac_12" -> navController.navigate("tool/astro/zodiac")
            "numerology" -> navController.navigate("tool/astro/numerology")
            "van_khan", "prayers", "life_prayers" -> navController.navigate("tool/astro/van_khan")
            "baby_name", "baby_naming", "life_baby_naming" -> navController.navigate("tool/astro/baby_name")
            "age_compatibility" -> navController.navigate("tool/astro/compatibility")
            else -> when {
                route.startsWith("good_days") -> {
                    val purpose = route.substringAfter(":", "Tất cả")
                    navController.navigate("tool/good_days/$purpose")
                }
                route.startsWith("feng_shui") -> {
                    val title = route.substringAfter(":", "")
                    navController.navigate("tool/feng_shui/$title")
                }
                else -> navController.navigate("tool/astro/$route")
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    repository = repository,
                    onOpenDayDetail = { date -> navController.navigate("day_detail/$date") },
                    onOpenTool = navigateToTool,
                    onOpenEventsTab = navigateToEvents
                )
            }
            composable("events") {
                EventsScreen(
                    repository = repository,
                    onOpenDayDetail = { date -> navController.navigate("day_detail/$date") }
                )
            }
            composable("profile") {
                ProfileScreen(
                    repository = repository,
                    onOpenDayDetail = { date -> navController.navigate("day_detail/$date") }
                )
            }
            composable("day_detail/{date}") { backStack ->
                val dateStr = backStack.arguments?.getString("date")
                val date = runCatching { LocalDate.parse(dateStr) }.getOrElse { LocalDate.now() }
                DayDetailScreen(
                    initialDate = date,
                    repository = repository,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("tool/date_converter") {
                DateConverterScreen(
                    repository = repository,
                    onOpenDayDetail = { date -> navController.navigate("day_detail/$date") },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("tool/good_days/{purpose}") { backStack ->
                val purpose = backStack.arguments?.getString("purpose") ?: "Tất cả"
                GoodDaysFinderScreen(
                    purposeInitial = purpose,
                    onOpenDayDetail = { date -> navController.navigate("day_detail/$date") },
                    onBack = { navController.popBackStack() }
                )
            }
            composable("tool/astro/{section}") { backStack ->
                when (backStack.arguments?.getString("section")) {
                    "van_khan", "prayers", "life_prayers" -> VanKhanScreen(
                        onBack = { navController.popBackStack() }
                    )
                    "tu_vi", "tu_vi_chart", "astro_tu_vi", "daily_horoscope", "elder_sage" -> TuViChartScreen(
                        repository = repository,
                        onBack = { navController.popBackStack() }
                    )
                    else -> TuViChartScreen(
                        repository = repository,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
            composable("tool/settings") {
                SettingsScreen(
                    repository = repository,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
