package com.zenin.ampy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.zenin.ampy.ui.components.LocalBottomBarInset
import com.zenin.ampy.ui.components.glassRim
import com.zenin.ampy.ui.components.glassStyle
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.ui.graphics.Color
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

                val haze = rememberHazeState()
                val showTabs = tabs.any { it.route == currentRoute }
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceContainer)) {
                  CompositionLocalProvider(LocalBottomBarInset provides if (showTabs) TabBarSpace else 0.dp) {
                    NavHost(
                        navController = nav,
                        startDestination = Routes.BATTERY,
                        modifier = Modifier.fillMaxSize().hazeSource(haze)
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
                  if (showTabs) {
                      GlassTabBar(currentRoute, haze, { nav.switchTab(it) }, Modifier.align(Alignment.BottomCenter))
                  }
                }
            }
        }
    }
}

/** Space a page leaves at the bottom so its last item can scroll clear of the floating bar. */
private val TabBarSpace = 92.dp

/** Floating liquid-glass tab bar; the page scrolls and blurs behind it. */
@Composable
private fun GlassTabBar(current: String?, haze: HazeState, onSelect: (String) -> Unit, modifier: Modifier) {
    val shape = RoundedCornerShape(32.dp)
    Row(
        modifier
            .navigationBarsPadding()
            .padding(bottom = 12.dp)
            .shadow(12.dp, shape, ambientColor = Color.Black.copy(alpha = 0.15f), spotColor = Color.Black.copy(alpha = 0.15f))
            .clip(shape)
            .hazeEffect(haze, glassStyle())
            .glassRim(shape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEach { tab ->
            val selected = tab.route == current
            val tint = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
            Column(
                Modifier
                    .clip(RoundedCornerShape(26.dp))
                    .background(if (selected) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f) else Color.Transparent)
                    .selectable(selected = selected, role = Role.Tab) { onSelect(tab.route) }
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(painterResource(if (selected) tab.selectedIcon else tab.icon), contentDescription = null, tint = tint)
                Text(stringResource(tab.label), style = MaterialTheme.typography.labelMedium, color = tint)
            }
        }
    }
}
private fun NavHostController.switchTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}
