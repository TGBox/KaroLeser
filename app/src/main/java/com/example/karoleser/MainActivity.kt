package com.example.karoleser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.karoleser.ui.navigation.AppNavHost
import com.example.karoleser.ui.theme.KaroLeserTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main activity hosting the Jetpack Compose UI.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KaroLeserTheme {
                AppNavHost()
            }
        }
    }
}