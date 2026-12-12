package app.tailender

import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.tailender.account.Destination
import app.tailender.spike.RiskTestsScreen
import app.tailender.theme.Theme
import app.tailender.ui.Screen
import app.tailender.ui.components.BottomNav
import app.tailender.ui.components.TTextButton
import app.tailender.ui.theme.T
import app.tailender.ui.theme.TailenderTheme
import app.tailender.ui.theme.color
import app.tailender.ui.theme.rememberResolvedTheme

@Composable
fun App(graph: AppGraph) {
    val setting by graph.settings.themeSetting.collectAsStateWithLifecycle()
    val theme = rememberResolvedTheme(setting)
    val activity = LocalActivity.current as? ComponentActivity
    LaunchedEffect(theme) {
        val bars = if (theme == Theme.DAY) SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT) else SystemBarStyle.dark(Color.TRANSPARENT)
        activity?.enableEdgeToEdge(bars, bars)
    }
    TailenderTheme(theme) {
        val destination by graph.gate.destination.collectAsStateWithLifecycle()
        Box(Modifier.fillMaxSize().background(T.palette.bg.color)) {
            when (destination) {
                Destination.LOADING -> Unit
                Destination.SIGN_IN -> Box(Modifier.statusBarsPadding()) { Text("Sign in") } // Task 6
                Destination.FIRST_RUN -> Box(Modifier.statusBarsPadding()) { Text("First run") } // Task 6
                Destination.HOME -> MainShell(graph)
            }
        }
    }
}

private val TopLevel = setOf("rides", "clubs", "profile")

@Composable
private fun MainShell(graph: AppGraph) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    Column(Modifier.fillMaxSize()) {
        NavHost(nav, startDestination = "rides", modifier = Modifier.weight(1f).statusBarsPadding()) {
            composable("rides") {
                Screen(stringResource(R.string.nav_rides)) {
                    Text(stringResource(R.string.rides_empty), style = T.type.body, color = T.palette.textSecondary.color)
                }
            }
            composable("clubs") { Screen(stringResource(R.string.nav_clubs)) {} } // Task 8
            composable("profile") {
                Screen(stringResource(R.string.nav_profile)) { // Task 7
                    if (BuildConfig.DEBUG) TTextButton(stringResource(R.string.risk_tests), { nav.navigate("risk-tests") })
                }
            }
            composable("risk-tests") { RiskTestsScreen() }
        }
        if (route in TopLevel) BottomNav(route) { target ->
            nav.navigate(target) {
                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
}
