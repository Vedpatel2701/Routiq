package com.mindarc.routiq

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.rememberNavController
import com.mindarc.routiq.notifications.NotificationHelper
import com.mindarc.routiq.ui.navigation.MainNavScreen
import com.mindarc.routiq.ui.navigation.ScreenRoute
import com.mindarc.routiq.ui.theme.RoutiqTheme

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        // Permission result handled
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as RoutiqApplication
        checkNotificationPermission()

        setContent {
            val userSettings by app.preferencesRepository.userSettingsFlow.collectAsState(initial = com.mindarc.routiq.domain.model.UserSettings())
            val navController = rememberNavController()

            // Handle deep link / intent extras from notification tap
            val navTarget = intent?.getStringExtra(NotificationHelper.EXTRA_NAV_TARGET)
            if (navTarget != null) {
                when (navTarget) {
                    NotificationHelper.NAV_ATTENDANCE -> navController.navigate(ScreenRoute.History.route)
                    NotificationHelper.NAV_BREAKFAST -> navController.navigate(ScreenRoute.Breakfast.route)
                }
            }

            RoutiqTheme(appTheme = userSettings.theme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainNavScreen(
                        navController = navController,
                        app = app
                    )
                }
            }
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
