package com.licham.viet.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.GridView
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
import com.licham.viet.ui.screens.AstroTextToolScreen
import com.licham.viet.ui.screens.CompassScreen
import com.licham.viet.ui.screens.DateConverterScreen
import com.licham.viet.ui.screens.DayDetailScreen
import com.licham.viet.ui.screens.EventsScreen
import com.licham.viet.ui.screens.FengShuiDirectionScreen
import com.licham.viet.ui.screens.GieoQueScreen
import com.licham.viet.ui.screens.GoodDaysFinderScreen
import com.licham.viet.ui.screens.HomeScreen
import com.licham.viet.ui.screens.LoBanRulerScreen
import com.licham.viet.ui.screens.ProfileScreen
import com.licham.viet.ui.screens.SettingsScreen
import com.licham.viet.ui.screens.UtilitiesScreen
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
        BottomNavTab("utilities", "Tiện ích", Icons.Rounded.GridView),
        BottomNavTab("profile", "Cá nhân", Icons.Rounded.Person)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in tabs.map { it.route }

    val navigateToTool: (String) -> Unit = { route ->
        when {
            route == "date_converter" || route == "convert_date" -> {
                navController.navigate("tool/date_converter")
            }
            route.startsWith("good_days") || route == "good_bad_days" -> {
                val purpose = route.substringAfter(":", "Tất cả")
                navController.navigate("tool/good_days/$purpose")
            }
            route.startsWith("feng_shui") -> {
                val title = route.substringAfter(":", "")
                navController.navigate("tool/feng_shui/$title")
            }
            route == "lo_ban" -> navController.navigate("tool/lo_ban")
            route == "compass" -> navController.navigate("tool/compass")
            route == "gieo_que" -> navController.navigate("tool/gieo_que")
            route == "settings" -> navController.navigate("tool/settings")
            else -> navController.navigate("tool/astro/$route")
        }
    }

    val navigateToEvents: () -> Unit = {
        navController.navigate("events") {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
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
            composable("utilities") {
                UtilitiesScreen(
                    onOpenTool = navigateToTool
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
            composable("tool/feng_shui/{suffix}") { backStack ->
                val suffix = backStack.arguments?.getString("suffix") ?: ""
                FengShuiDirectionScreen(
                    titleSuffix = suffix,
                    repository = repository,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("tool/lo_ban") {
                LoBanRulerScreen(onBack = { navController.popBackStack() })
            }
            composable("tool/compass") {
                CompassScreen(
                    repository = repository,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("tool/gieo_que") {
                GieoQueScreen(
                    repository = repository,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("tool/settings") {
                SettingsScreen(
                    repository = repository,
                    onBack = { navController.popBackStack() }
                )
            }
            composable("tool/astro/{mode}") { backStack ->
                val mode = backStack.arguments?.getString("mode") ?: "tu_vi"
                AstroTextToolScreen(
                    mode = mode,
                    repository = repository,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
