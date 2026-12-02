package com.tasbih.companion.navigation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.tasbih.companion.feature.azkar.AzkarScreen
import com.tasbih.companion.feature.counter.CounterScreen
import com.tasbih.companion.feature.settings.SettingsScreen
import com.tasbih.companion.feature.stats.StatsScreen

@Composable
fun TasbihNavHost(
    navController: NavHostController,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Counter.route,
        modifier = modifier
    ) {
        composable(Screen.Counter.route) {
            CounterScreen(
                onOpenAzkar = { navController.navigate(Screen.Azkar.route) },
                snackbarHostState = snackbarHostState
            )
        }
        composable(Screen.Azkar.route) {
            AzkarScreen(
                onUseInCounter = { navController.navigate(Screen.Counter.route) }
            )
        }
        composable(Screen.Stats.route) {
            StatsScreen()
        }
        composable(Screen.Settings.route) {
            SettingsScreen()
        }
    }
}
