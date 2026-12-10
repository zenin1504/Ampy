package com.zenin.ampy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zenin.ampy.ui.screen.BatteryMonitor
import com.zenin.ampy.ui.screen.Dashboard
import com.zenin.ampy.ui.screen.FloatingWindowSettings
import com.zenin.ampy.ui.screen.History
import com.zenin.ampy.ui.screen.RootData
import com.zenin.ampy.ui.screen.Settings
import com.zenin.ampy.ui.screen.UniversalSupportLogcat
import com.zenin.ampy.ui.theme.AmpyTheme
import com.zenin.ampy.vm.BatteryInfoViewModel
import com.zenin.ampy.vm.BatteryLogViewModel
import com.zenin.ampy.vm.BatteryMonitorSettingsViewModel
import com.zenin.ampy.vm.FloatingWindowSettingsViewModel
import com.zenin.ampy.vm.HistoryInfoViewModel
import com.zenin.ampy.vm.SettingsViewModel
import dagger.hilt.android.AndroidEntryPoint

private object Routes {
    const val BATTERY = "dashboard"
    const val MONITOR = "battery_monitor"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val FLOATING = "floating_window_settings"
    const val LOGCAT = "battery_logcat_experiment"
    const val ROOT = "root_data"
}

private data class Tab(
    val route: String,
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
    @DrawableRes val selectedIcon: Int
)

private val tabs = listOf(
    Tab(Routes.BATTERY, R.string.battery_short, R.drawable.home_24dp_1f1f1f_fill0_wght400_grad0_opsz24, R.drawable.home_24dp_1f1f1f_fill1_wght400_grad0_opsz24),
    Tab(Routes.MONITOR, R.string.monitor, R.drawable.speed_24dp_1f1f1f_fill0_wght400_grad0_opsz24, R.drawable.speed_24dp_1f1f1f_fill1_wght400_grad0_opsz24),
    Tab(Routes.HISTORY, R.string.nav_history, R.drawable.library_books_24dp_1f1f1f_fill0_wght400_grad0_opsz24, R.drawable.library_books_24dp_1f1f1f_fill1_wght400_grad0_opsz24)
)

@AndroidEntryPoint
class ZeninMainActivity : ComponentActivity() {

    private val settingsViewModel: SettingsViewModel by viewModels()
    private val battMonViewModel: BatteryMonitorSettingsViewModel by viewModels()
    private val floatingWindowSettingsViewModel: FloatingWindowSettingsViewModel by viewModels()
    private val batteryInfoViewModel: BatteryInfoViewModel by viewModels()
    private val historyInfoViewModel: HistoryInfoViewModel by viewModels()
    private val batteryLogViewModel: BatteryLogViewModel by viewModels()

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AmpyTheme(darkTheme = (application as MainApplication).useDarkTheme) {
                val nav = rememberNavController()
                val currentRoute = nav.currentBackStackEntryAsState().value?.destination?.route
                val openSettings = { nav.navigate(Routes.SETTINGS) }
                val back: () -> Unit = { nav.popBackStack() }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    bottomBar = {
                        if (tabs.any { it.route == currentRoute }) {
                            ShortNavigationBar {
                                tabs.forEach { tab ->
                                    val selected = tab.route == currentRoute
                                    ShortNavigationBarItem(
                                        selected = selected,
                                        onClick = { nav.switchTab(tab.route) },
                                        icon = { Icon(painterResource(if (selected) tab.selectedIcon else tab.icon), null) },
                                        label = { Text(stringResource(tab.label)) }
                                    )
                                }
                            }
                        }
                    }
                ) { padding ->
                    // Screens draw their own top bar; only the bottom bar's space is taken here.
                    val bottom = PaddingValues(bottom = padding.calculateBottomPadding())
                    NavHost(
                        navController = nav,
                        startDestination = Routes.BATTERY,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom)
                            .consumeWindowInsets(bottom)
                    ) {
                        composable(Routes.BATTERY) {
                            Dashboard(
                                batteryInfoViewModel,
                                settingsViewModel,
                                batteryLogViewModel,
                                onOpenLogcatDetails = { nav.navigate(Routes.LOGCAT) },
                                onOpenSettings = openSettings,
                                onOpenRootData = { nav.navigate(Routes.ROOT) }
                            )
                        }
                        composable(Routes.MONITOR) {
                            BatteryMonitor(
                                battMonViewModel,
                                onOpenFloatingWindowSettings = { nav.navigate(Routes.FLOATING) },
                                onOpenSettings = openSettings
                            )
                        }
                        composable(Routes.HISTORY) { History(historyInfoViewModel, openSettings) }
                        composable(Routes.SETTINGS) {
                            Settings(settingsViewModel, onBack = back, onOpenLogcat = { nav.navigate(Routes.LOGCAT) })
                        }
                        composable(Routes.FLOATING) { FloatingWindowSettings(floatingWindowSettingsViewModel, back) }
                        composable(Routes.LOGCAT) { UniversalSupportLogcat(batteryLogViewModel, back) }
                        composable(Routes.ROOT) { RootData(settingsViewModel, back) }
                    }
                }
            }
        }
    }
}

private fun NavHostController.switchTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
