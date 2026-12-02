package com.fixmate.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.fixmate.app.data.AppState
import com.fixmate.app.data.Catalog
import com.fixmate.app.data.DataStoreManager
import com.fixmate.app.data.Role
import com.fixmate.app.navigation.AppNavGraph
import com.fixmate.app.navigation.Routes
import com.fixmate.app.ui.theme.FixMateTheme
import com.fixmate.app.utils.NotificationHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        NotificationHelper.createNotificationChannel(this)
        val store = DataStoreManager(this)

        setContent {
            FixMateTheme {
                val navController = rememberNavController()
                val scope = rememberCoroutineScope()

                val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }

                AppNavGraph(
                    navController = navController,
                    modifier = Modifier.fillMaxSize(),
                    resolveStart = {
                        val saved = store.getRole.first()
                        if (!saved.isNullOrBlank()) {
                            val role = Role.valueOf(saved)
                            AppState.role = role
                            val trade = store.getTrade.first().orEmpty()
                            if (role == Role.Provider && trade.isNotBlank()) {
                                Catalog.pros.firstOrNull { it.categoryId == trade }?.let { AppState.providerId = it.id }
                            }
                            when (role) {
                                Role.Customer -> Routes.CUSTOMER
                                Role.Provider -> Routes.PROVIDER
                                Role.Admin -> Routes.ADMIN
                            }
                        } else if (store.onboarded.first()) Routes.PORTALS else Routes.ONBOARDING
                    },
                    onLogin = { role, trade ->
                        AppState.role = role
                        if (role == Role.Provider) {
                            Catalog.pros.firstOrNull { it.categoryId == trade }?.let { AppState.providerId = it.id }
                        }
                        scope.launch { store.saveRole(role.name, trade) }
                    },
                    onOnboarded = { scope.launch { store.setOnboarded() } },
                    onLogout = {
                        AppState.role = null
                        scope.launch { store.saveRole("", "") }
                        navController.navigate(Routes.PORTALS) { popUpTo(0) { inclusive = true } }
                    },
                    onNotify = { title, msg -> NotificationHelper.show(this@MainActivity, title, msg) }
                )
            }
        }
    }
}
