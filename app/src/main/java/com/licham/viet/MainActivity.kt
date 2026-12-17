package com.licham.viet

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import com.licham.viet.data.AppBgPreset
import com.licham.viet.data.AppColorPreset
import com.licham.viet.data.AppRepository
import com.licham.viet.data.ThemePreference
import com.licham.viet.reminder.EventReminderScheduler
import com.licham.viet.ui.LichAmApp
import com.licham.viet.ui.theme.LichAmTheme

class MainActivity : ComponentActivity() {

    private lateinit var updateChecker: UpdateChecker

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            // Đã xử lý yêu cầu quyền vị trí
        }

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            // Đã xử lý yêu cầu quyền thông báo (Android 13+)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        runCatching { EventReminderScheduler.createNotificationChannel(this) }
        runCatching { requestNotificationPermissionIfNeeded() }
        runCatching { requestLocationPermissionIfNeeded() }
        runCatching { MidnightWidgetAlarmReceiver.scheduleNextMidnight(this) }

        val versionUrl =
            "https://raw.githubusercontent.com/quocy92/Lich-Nhu-Y-apk/main/version.json"
        updateChecker = UpdateChecker(
            activity = this,
            versionJsonUrl = versionUrl
        )

        setContent {
            val repository = remember { AppRepository(applicationContext) }

            LaunchedEffect(Unit) {
                runCatching {
                    updateChecker.checkForUpdate(showNoUpdateToastOrDialog = false)
                }
            }

            val resolvedTheme = ThemePreference.entries.firstOrNull {
                it.name.equals(repository.themePreference, ignoreCase = true)
            } ?: ThemePreference.DEFAULT

            val resolvedColor = AppColorPreset.entries.getOrElse(repository.appColorPreset) {
                AppColorPreset.JADE
            }

            val resolvedBg = AppBgPreset.entries.getOrElse(repository.appBgPreset) {
                AppBgPreset.PAPER
            }

            LichAmTheme(
                themePreference = resolvedTheme,
                colorPreset = resolvedColor,
                bgPreset = resolvedBg,
                fontScale = repository.appFontScale
            ) {
                LichAmApp(repository = repository)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::updateChecker.isInitialized) {
            runCatching { updateChecker.resumePendingDownloadIfPermitted() }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val isGranted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!isGranted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun requestLocationPermissionIfNeeded() {
        val hasFine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
}
