package io.github.tgbox.karoleser

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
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
        // The UI is always dark, so the system bar icons must stay light.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            KaroLeserTheme {
                AppNavHost()
            }
        }
    }
}