package com.licham.viet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.licham.viet.data.AppRepository
import com.licham.viet.ui.LichAmApp
import com.licham.viet.ui.theme.LichAmTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val repository = remember { AppRepository(applicationContext) }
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
}
