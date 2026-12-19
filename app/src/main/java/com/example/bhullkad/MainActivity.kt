package com.example.bhullkad

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bhullkad.data.ThemeMode
import com.example.bhullkad.notifications.NotificationHelper
import com.example.bhullkad.ui.navigation.MainScreen
import com.example.bhullkad.ui.screens.SettingsScreen
import com.example.bhullkad.ui.theme.BhullkadTheme
import com.example.bhullkad.ui.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {

    private var pendingTargetTab by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display?.supportedModes?.maxByOrNull { it.refreshRate }?.let { highResMode ->
                window.attributes = window.attributes.apply {
                    preferredDisplayModeId = highResMode.modeId
                }
            }
        }

        enableEdgeToEdge()
        pendingTargetTab = intent?.getStringExtra(NotificationHelper.EXTRA_TARGET_TAB)

        setContent {
            val app = application as BhullkadApp
            val themeMode by app.preferences.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)

            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission(),
                onResult = { /* Permission result handled cleanly on next check */ },
            )

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.POST_NOTIFICATIONS,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            BhullkadTheme(themeMode = themeMode) {
                val nav = rememberNavController()

                LaunchedEffect(pendingTargetTab) {
                    if (pendingTargetTab != null && nav.currentDestination?.route != "main") {
                        nav.popBackStack("main", inclusive = false)
                    }
                }

                NavHost(navController = nav, startDestination = "main") {
                    composable("main") {
                        MainScreen(
                            onOpenSettings = { nav.navigate("settings") },
                            requestedTab = pendingTargetTab,
                            onTabHandled = { pendingTargetTab = null },
                        )
                    }
                    composable("settings") {
                        val settingsVm: SettingsViewModel = viewModel(
                            factory = SettingsViewModel.Factory(
                                app.preferences,
                                app.resetManager,
                                app.notificationScheduler,
                            )
                        )
                        SettingsScreen(viewModel = settingsVm, onBack = { nav.popBackStack() })
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(NotificationHelper.EXTRA_TARGET_TAB)?.let { targetTab ->
            pendingTargetTab = targetTab
        }
    }
}
