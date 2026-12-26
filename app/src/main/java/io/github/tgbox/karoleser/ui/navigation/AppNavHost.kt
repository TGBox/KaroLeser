package io.github.tgbox.karoleser.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.github.tgbox.karoleser.ui.creator.CreatorRoute
import io.github.tgbox.karoleser.ui.scanner.ScannerRoute

private object AppRoutes {
    const val SCANNER = "scanner"
    const val CREATOR = "creator"
}

/**
 * Top-level Compose Navigation graph. The app starts directly in the scanner.
 */
@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = AppRoutes.SCANNER,
    ) {
        composable(AppRoutes.SCANNER) {
            ScannerRoute(
                onCreateCode = { navController.navigate(AppRoutes.CREATOR) { launchSingleTop = true } },
            )
        }
        composable(AppRoutes.CREATOR) {
            // Naming the target keeps a double tap from closing the scanner, too.
            CreatorRoute(onBack = { navController.popBackStack(AppRoutes.SCANNER, inclusive = false) })
        }
    }
}
