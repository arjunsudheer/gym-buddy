package com.arjunsudheer.gymbuddy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.arjunsudheer.gymbuddy.navigation.BottomNavItem
import com.arjunsudheer.gymbuddy.navigation.BottomNavBar
import com.arjunsudheer.gymbuddy.settings.SettingsScreen
import com.arjunsudheer.gymbuddy.settings.SettingsViewModel
import com.arjunsudheer.gymbuddy.settings.SettingsViewModelFactory
import com.arjunsudheer.gymbuddy.timers.TimersScreen
import com.arjunsudheer.gymbuddy.timers.TimersViewModel
import com.arjunsudheer.gymbuddy.timers.TimersViewModelFactory
import com.arjunsudheer.gymbuddy.ui.theme.GymbuddyTheme
import com.arjunsudheer.gymbuddy.workouts.WorkoutsScreen


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            GymbuddyTheme {
                MainScreen()
            }
        }
    }
}

/**
 * Root composable hosting the bottom navigation bar and destination screens.
 *
 * Scopes [SettingsViewModel] here so unit preference changes made in [SettingsScreen] flow
 * immediately into [WorkoutsScreen].
 */
@Composable
fun MainScreen() {
    val navController = androidx.navigation.compose.rememberNavController()
    val context = LocalContext.current
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModelFactory(context)
    )
    val timersViewModel: TimersViewModel = viewModel(
        factory = TimersViewModelFactory(context)
    )
    val weightUnit by settingsViewModel.weightUnit.collectAsState()
    val distanceUnit by settingsViewModel.distanceUnit.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = { BottomNavBar(navController = navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Workouts.route,
            modifier = Modifier
                .padding(innerPadding)
                // Consume insets applied by the outer Scaffold so nested Scaffolds do not
                // double-pad for system bars or the bottom navigation bar under edge-to-edge.
                .consumeWindowInsets(innerPadding)
        ) {
            composable(BottomNavItem.Workouts.route) {
                WorkoutsScreen(
                    weightUnit = weightUnit,
                    distanceUnit = distanceUnit
                )
            }
            composable(BottomNavItem.Timers.route) {
                TimersScreen(viewModel = timersViewModel)
            }
            composable(BottomNavItem.Settings.route) {
                SettingsScreen(viewModel = settingsViewModel)
            }
        }
    }
}