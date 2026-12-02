package com.tasbih.companion.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    data object Counter : Screen("counter", "التسبيح", Icons.Default.Home)
    data object Azkar : Screen("azkar", "الأذكار", Icons.Default.List)
    data object Stats : Screen("stats", "الإحصاءات", Icons.Default.DateRange)
    data object Settings : Screen("settings", "الإعدادات", Icons.Default.Settings)

    companion object {
        val tabs: List<Screen> = listOf(Counter, Azkar, Stats, Settings)
    }
}
