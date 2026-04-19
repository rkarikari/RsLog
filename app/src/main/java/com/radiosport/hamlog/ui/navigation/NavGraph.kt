package com.radiosport.hamlog.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.radiosport.hamlog.ui.adif.AdifScreen
import com.radiosport.hamlog.ui.admin.AdminScreen
import com.radiosport.hamlog.ui.auth.AuthScreen
import com.radiosport.hamlog.ui.log.LogScreen
import com.radiosport.hamlog.ui.logbook.LogbookScreen
import com.radiosport.hamlog.ui.lotw.LotwScreen
import com.radiosport.hamlog.ui.qsl.QslScreen
import com.radiosport.hamlog.ui.settings.SettingsScreen
import com.radiosport.hamlog.ui.stats.StatsScreen
import com.radiosport.hamlog.ui.sync.SyncScreen

sealed class Route(val path: String) {
    object Auth     : Route("auth")
    object Log      : Route("log")
    object Logbook  : Route("logbook")
    object Stats    : Route("stats")
    object Adif     : Route("adif")
    object Lotw     : Route("lotw")
    object Qsl      : Route("qsl")
    object Settings : Route("settings")
    object Sync     : Route("sync")
    object Admin    : Route("admin")
}

@Composable
fun HamLogNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController    = navController,
        startDestination = startDestination,
        modifier         = modifier
    ) {
        composable(Route.Auth.path) {
            AuthScreen(
                onLoginSuccess = {
                    navController.navigate(Route.Log.path) {
                        popUpTo(Route.Auth.path) { inclusive = true }
                    }
                }
            )
        }
        composable(Route.Log.path) {
            LogScreen(
                onNavigate = { navController.navigate(it) }
            )
        }
        composable(Route.Logbook.path) {
            LogbookScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Route.Stats.path) {
            StatsScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Route.Adif.path) {
            AdifScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Route.Lotw.path) {
            LotwScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Route.Qsl.path) {
            QslScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Route.Settings.path) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToAdmin = { navController.navigate(Route.Admin.path) }
            )
        }
        composable(Route.Sync.path) {
            SyncScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Route.Admin.path) {
            AdminScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
