package com.heibaihaiermao.grouptext

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.heibaihaiermao.grouptext.core.design.GroupTextTheme
import com.heibaihaiermao.grouptext.core.navigation.GroupTextApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            // The status bar overlays the teal artwork, so its icons must be light.
            isAppearanceLightStatusBars = false
            // The system navigation area is white, so use dark navigation icons.
            isAppearanceLightNavigationBars = true
        }

        setContent {
            GroupTextTheme {
                GroupTextApp()
            }
        }
    }
}