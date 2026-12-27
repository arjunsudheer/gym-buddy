package com.arjunsudheer.gymbuddy.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Top-level destinations rendered in [BottomNavBar], pairing display metadata with nav routes.
 */
sealed class BottomNavItem(val title: String, val icon: ImageVector, val route: String) {
    data object Workouts : BottomNavItem("Workouts", Icons.Filled.FitnessCenter, "workouts")
    data object Timers : BottomNavItem("Timers", Icons.Filled.Timer, "timers")
    data object Settings : BottomNavItem("Settings", Icons.Filled.Settings, "settings")
}
