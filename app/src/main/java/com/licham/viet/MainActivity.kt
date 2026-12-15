package com.licham.viet

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import com.licham.viet.data.AppRepository
import com.licham.viet.ui.LichAmApp
import com.licham.viet.ui.theme.LichAmTheme

class MainActivity : ComponentActivity() {

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
            // Quyền đã được xử lý; vị trí/thời tiết trong app hoặc widget sẽ dùng khi mở lại hoặc làm mới
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        requestLocationPermissionIfNeeded()

        setContent {
            val repository = remember { AppRepository(applicationContext) }

            LaunchedEffect(Unit) {
                val versionUrl =
                    "https://raw.githubusercontent.com/quocy92/Lich-Nhu-Y-apk/main/version.json"
                UpdateChecker(
                    activity = this@MainActivity,
                    versionJsonUrl = versionUrl
                ).checkForUpdate(showNoUpdateToastOrDialog = false)
            }

            LichAmTheme(
                themePreference = repository.themePreference,
                colorPreset = repository.appColorPreset,
                bgPreset = repository.appBgPreset,
                fontScale = repository.appFontScale
            ) {
                LichAmApp(repository = repository)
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
