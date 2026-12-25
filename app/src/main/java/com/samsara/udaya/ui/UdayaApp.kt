package com.samsara.udaya.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.samsara.udaya.ui.calendar.CalendarScreen
import com.samsara.udaya.ui.components.CityPickerSheet
import com.samsara.udaya.ui.components.TopLevelTab
import com.samsara.udaya.ui.components.UdayaBottomBar
import com.samsara.udaya.ui.holidays.HolidaysScreen
import com.samsara.udaya.ui.settings.SettingsScreen
import com.samsara.udaya.ui.settings.WidgetPreviewScreen
import com.samsara.udaya.ui.state.UdayaViewModel
import com.samsara.udaya.ui.theme.UdayaMotion
import com.samsara.udaya.ui.theme.UdayaTheme
import com.samsara.udaya.ui.today.TodayScreen

private object Routes {
    const val TODAY = "today"
    const val CALENDAR = "calendar"
    const val HOLIDAYS = "holidays"
    const val SETTINGS = "settings"
    const val WIDGETS = "widgets"
}

// Material Design 3 Fade Through easing tokens
// Reference: m3.material.io/styles/motion/transitions/transition-patterns
private val M3AccelerateEasing = CubicBezierEasing(0.3f, 0.0f, 1.0f, 1.0f)
private val M3EmphasizedDecelerateEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)

private fun m3FadeThroughEnter() =
    fadeIn(
        animationSpec = tween(
            durationMillis = 210,
            delayMillis = 90,
            easing = M3EmphasizedDecelerateEasing
        )
    ) + scaleIn(
        initialScale = 0.92f,
        animationSpec = tween(
            durationMillis = 210,
            delayMillis = 90,
            easing = M3EmphasizedDecelerateEasing
        )
    )

private fun m3FadeThroughExit() =
    fadeOut(
        animationSpec = tween(
            durationMillis = 90,
            easing = M3AccelerateEasing
        )
    )

@Composable
fun UdayaApp(
    viewModel: UdayaViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.TODAY

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onLocationPermissionResult(granted)
    }

    val selectedTab = when (currentRoute) {
        Routes.CALENDAR -> TopLevelTab.CALENDAR
        Routes.HOLIDAYS -> TopLevelTab.HOLIDAYS
        else -> TopLevelTab.TODAY
    }
    val showBottomBar = currentRoute in setOf(Routes.TODAY, Routes.CALENDAR, Routes.HOLIDAYS)

    UdayaTheme(
        themeMode = state.prefs.themeMode,
        useDynamicColor = state.prefs.useDynamicColor
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.TODAY,
                // M3 Fade Through for peer top-level destinations (Today / Calendar / Holidays)
                enterTransition = { m3FadeThroughEnter() },
                exitTransition = { m3FadeThroughExit() },
                popEnterTransition = { m3FadeThroughEnter() },
                popExitTransition = { m3FadeThroughExit() }
            ) {
                composable(Routes.TODAY) {
                    TodayScreen(
                        state = state,
                        onCityClick = { viewModel.setCityPickerVisible(true) },
                        onSyncClick = { viewModel.syncNow() },
                        onThemeToggle = { viewModel.cycleThemeQuick() },
                        onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                        onViewAllHolidays = {
                            navController.navigate(Routes.HOLIDAYS) {
                                launchSingleTop = true
                                popUpTo(Routes.TODAY) { saveState = true }
                                restoreState = true
                            }
                        }
                    )
                }

                composable(Routes.CALENDAR) {
                    CalendarScreen(
                        state = state,
                        onCityClick = { viewModel.setCityPickerVisible(true) },
                        onSyncClick = { viewModel.syncNow() },
                        onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                        onMonthChange = { viewModel.selectMonth(it) },
                        onDateSelect = { viewModel.selectDate(it) },
                        onToggleMonthSystem = { viewModel.toggleMonthSystem() }
                    )
                }

                composable(Routes.HOLIDAYS) {
                    HolidaysScreen(
                        state = state,
                        onCityClick = { viewModel.setCityPickerVisible(true) },
                        onSyncClick = { viewModel.syncNow() },
                        onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                        onHolidayClick = { date ->
                            viewModel.selectDate(date)
                            navController.navigate(Routes.CALENDAR) {
                                launchSingleTop = true
                                popUpTo(Routes.TODAY) { saveState = true }
                                restoreState = true
                            }
                        }
                    )
                }

                composable(
                    route = Routes.SETTINGS,
                    enterTransition = {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Start,
                            animationSpec = tween(300, easing = M3EmphasizedDecelerateEasing)
                        ) + fadeIn(tween(210, delayMillis = 60, easing = M3EmphasizedDecelerateEasing))
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.End,
                            animationSpec = tween(250, easing = M3AccelerateEasing)
                        ) + fadeOut(tween(90, easing = M3AccelerateEasing))
                    }
                ) {
                    SettingsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onOpenWidgets = { navController.navigate(Routes.WIDGETS) },
                        onLanguageSelect = { viewModel.setLanguage(it) },
                        onCityClick = { viewModel.setCityPickerVisible(true) },
                        onMonthSystemSelect = { viewModel.setMonthSystem(it) },
                        onSunriseConventionSelect = { viewModel.setSunriseConvention(it) },
                        onSyncToggle = { viewModel.setOnlineSyncEnabled(it) },
                        onSyncNow = { viewModel.syncNow() },
                        onCategoryToggle = { cat, enabled -> viewModel.toggleCategory(cat, enabled) },
                        onDynamicColorToggle = { viewModel.setUseDynamicColor(it) },
                        onThemeModeSelect = { viewModel.setThemeMode(it) }
                    )
                }

                composable(Routes.WIDGETS) {
                    WidgetPreviewScreen(
                        state = state,
                        onWidgetThemeSelect = { viewModel.setWidgetThemeMode(it) },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            if (showBottomBar) {
                UdayaBottomBar(
                    selectedTab = selectedTab,
                    onSelect = { tab ->
                        val target = when (tab) {
                            TopLevelTab.TODAY -> Routes.TODAY
                            TopLevelTab.CALENDAR -> Routes.CALENDAR
                            TopLevelTab.HOLIDAYS -> Routes.HOLIDAYS
                        }
                        if (target != currentRoute) {
                            navController.navigate(target) {
                                launchSingleTop = true
                                popUpTo(Routes.TODAY) { saveState = true }
                                restoreState = true
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }

            if (state.showCityPicker) {
                CityPickerSheet(
                    cities = state.bundledCities,
                    selectedCity = state.prefs.location,
                    savedDetectedLocation = state.prefs.savedDetectedLocation,
                    locationDeniedMessage = state.locationPermissionDenied,
                    onSelectCity = { viewModel.selectCity(it) },
                    onRequestAutoDetect = {
                        permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    onDismiss = { viewModel.setCityPickerVisible(false) }
                )
            }
        }
    }
}
