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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import app.tailender.ui.components.ButtonKind
import app.tailender.ui.components.TButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.tailender.account.Destination
import app.tailender.account.FirstRunScreen
import app.tailender.account.ProfileModel
import app.tailender.account.ProfileScreen
import app.tailender.settings.SettingsContent
import app.tailender.club.ClubScreen
import app.tailender.club.ClubsModel
import app.tailender.club.ClubsScreen
import app.tailender.club.MembersScreen
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import app.tailender.account.SignInScreen
import app.tailender.spike.RiskTestsScreen
import app.tailender.theme.Theme
import app.tailender.ui.Screen
import app.tailender.ui.components.BottomNav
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
                Destination.SIGN_IN -> SignInScreen(graph)
                Destination.FIRST_RUN -> FirstRunScreen(graph)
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
    val scope = rememberCoroutineScope()
    val profile = remember { ProfileModel(graph.accounts, scope, graph.gate.cachedProfile()) }
    val clubs = remember { ClubsModel(graph.clubs, scope) }
    Column(Modifier.fillMaxSize()) {
        NavHost(nav, startDestination = "rides", modifier = Modifier.weight(1f).statusBarsPadding()) {
            composable("rides") { RidesHome(onJoinClub = { nav.navigate("clubs") }) }
            composable("clubs") { ClubsScreen(clubs) { id -> nav.navigate("clubs/$id") } }
            composable("clubs/{id}") { entry ->
                ClubScreen(clubs, entry.arguments?.getString("id").orEmpty(), onBack = { nav.popBackStack() }, onMembers = { nav.navigate("club-members") })
            }
            composable("club-members") { MembersScreen(clubs) { nav.popBackStack() } }
            composable("profile") { ProfileScreen(profile, onOpenSettings = { nav.navigate("settings") }, onOpenClubs = { nav.navigate("clubs") }) }
            composable("settings") {
                val state by profile.state.collectAsStateWithLifecycle()
                SettingsContent(
                    graph.settings,
                    pastRidesVisibleTo = state.profile?.pastRidesVisibleTo ?: "club",
                    onVisibility = profile::setPastRidesVisibleTo,
                    onBack = { nav.popBackStack() },
                    onSignOut = { scope.launch { runCatching { graph.accounts.signOut() } } },
                    onRiskTests = if (BuildConfig.DEBUG) ({ nav.navigate("risk-tests") }) else null,
                )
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

/** M1 has no rides yet, so Rides is always the first-run state: join a club or plan (planning lands in M2). */
@Composable
private fun RidesHome(onJoinClub: () -> Unit) {
    var planTapped by remember { mutableStateOf(false) }
    Screen(stringResource(R.string.nav_rides)) {
        Text(stringResource(R.string.rides_empty), style = T.type.body, color = T.palette.textSecondary.color)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TButton(stringResource(R.string.rides_join_club), onJoinClub)
            TButton(stringResource(R.string.rides_plan_first), { planTapped = true }, kind = ButtonKind.GHOST)
            if (planTapped) Text(stringResource(R.string.rides_plan_soon), style = T.type.caption, color = T.palette.textSecondary.color)
        }
    }
}
