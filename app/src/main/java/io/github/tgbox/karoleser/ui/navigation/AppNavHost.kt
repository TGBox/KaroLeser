package io.github.tgbox.karoleser.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.github.tgbox.karoleser.ui.scanner.ScannerScreen

private object AppRoutes {
    const val SCANNER = "scanner"
}

/**
 * Top-level Compose Navigation graph. The app starts directly in the scanner.
 */
@Composable
fun AppNavHost() {
    NavHost(
        navController = rememberNavController(),
        startDestination = AppRoutes.SCANNER,
    ) {
        composable(AppRoutes.SCANNER) {
            ScannerScreen()
        }
    }
}
