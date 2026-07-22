package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.SchedulesScreen
import com.example.ui.screens.TrackerScreen
import com.example.ui.theme.CelestialPrimary
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.OnCelestialPrimary
import com.example.ui.viewmodel.MainViewModel

enum class AppScreen {
    DASHBOARD,
    TRACKER,
    EXPORT,
    SCHEDULES
}

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                var currentScreen by remember { mutableStateOf(AppScreen.DASHBOARD) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier.testTag("bottom_nav_bar")
                        ) {
                            NavigationBarItem(
                                selected = currentScreen == AppScreen.DASHBOARD,
                                onClick = { currentScreen = AppScreen.DASHBOARD },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Dashboard,
                                        contentDescription = "首页"
                                    )
                                },
                                label = { Text("安全岛首页") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnCelestialPrimary,
                                    selectedTextColor = CelestialPrimary,
                                    indicatorColor = CelestialPrimary
                                ),
                                modifier = Modifier.testTag("nav_dashboard")
                            )

                            NavigationBarItem(
                                selected = currentScreen == AppScreen.TRACKER,
                                onClick = { currentScreen = AppScreen.TRACKER },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.EditCalendar,
                                        contentDescription = "状态"
                                    )
                                },
                                label = { Text("日常随记") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnCelestialPrimary,
                                    selectedTextColor = CelestialPrimary,
                                    indicatorColor = CelestialPrimary
                                ),
                                modifier = Modifier.testTag("nav_tracker")
                            )

                            NavigationBarItem(
                                selected = currentScreen == AppScreen.EXPORT,
                                onClick = { currentScreen = AppScreen.EXPORT },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = "报告"
                                    )
                                },
                                label = { Text("复诊报告") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnCelestialPrimary,
                                    selectedTextColor = CelestialPrimary,
                                    indicatorColor = CelestialPrimary
                                ),
                                modifier = Modifier.testTag("nav_export")
                            )

                            NavigationBarItem(
                                selected = currentScreen == AppScreen.SCHEDULES,
                                onClick = { currentScreen = AppScreen.SCHEDULES },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Assignment,
                                        contentDescription = "方案"
                                    )
                                },
                                label = { Text("用药方案") },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = OnCelestialPrimary,
                                    selectedTextColor = CelestialPrimary,
                                    indicatorColor = CelestialPrimary
                                ),
                                modifier = Modifier.testTag("nav_schedules")
                            )
                        }
                    }
                ) { innerPadding ->
                    val modifier = Modifier.padding(innerPadding)
                    when (currentScreen) {
                        AppScreen.DASHBOARD -> {
                            DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToRecord = { currentScreen = AppScreen.TRACKER },
                                modifier = modifier
                            )
                        }
                        AppScreen.TRACKER -> {
                            TrackerScreen(
                                viewModel = viewModel,
                                modifier = modifier
                            )
                        }
                        AppScreen.EXPORT -> {
                            ExportScreen(
                                viewModel = viewModel,
                                modifier = modifier
                            )
                        }
                        AppScreen.SCHEDULES -> {
                            SchedulesScreen(
                                viewModel = viewModel,
                                modifier = modifier
                            )
                        }
                    }
                }
            }
        }
    }
}
