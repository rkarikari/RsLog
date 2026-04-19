package com.radiosport.hamlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.radiosport.hamlog.ui.navigation.HamLogNavHost
import com.radiosport.hamlog.ui.navigation.Route
import com.radiosport.hamlog.ui.theme.BgBase
import com.radiosport.hamlog.ui.theme.HamLogTheme
import com.radiosport.hamlog.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.runBlocking

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HamLogTheme {
                Surface(
                    modifier = Modifier.fillMaxSize().background(BgBase),
                    color    = MaterialTheme.colorScheme.background
                ) {
                    HamLogRoot()
                }
            }
        }
    }
}

@Composable
fun HamLogRoot(authVm: AuthViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val userCall by authVm.currentUserCall.collectAsState()

    // Determine start destination: if session exists → Log, else → Auth
    val startDest = remember(userCall) {
        if (!userCall.isNullOrBlank()) Route.Log.path else Route.Auth.path
    }

    HamLogNavHost(
        navController    = navController,
        startDestination = startDest
    )
}
