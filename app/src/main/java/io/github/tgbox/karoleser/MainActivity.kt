package io.github.tgbox.karoleser

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.tgbox.karoleser.ui.navigation.AppNavHost
import io.github.tgbox.karoleser.ui.theme.KaroLeserTheme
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