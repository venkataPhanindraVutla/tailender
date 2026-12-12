package app.tailender.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.tailender.R
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color

// shortcut: Material outlined icons stand in for the canvas's 1.8-stroke set; swap when the icon set is exported.
private val Tabs = listOf(
    Triple("rides", R.string.nav_rides, Icons.Outlined.Place),
    Triple("clubs", R.string.nav_clubs, Icons.Outlined.Home),
    Triple("profile", R.string.nav_profile, Icons.Outlined.Person),
)

/** Rides, Clubs, Profile; 84 dp with a top hairline (§5.6). */
@Composable
fun BottomNav(current: String?, onSelect: (String) -> Unit) {
    val p = T.palette
    Column(Modifier.fillMaxWidth().background(p.bg.color).navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(p.border.color))
        Row(Modifier.fillMaxWidth().height(83.dp).selectableGroup()) {
            Tabs.forEach { (route, label, icon) ->
                val on = current == route
                val tint = (if (on) p.text else p.textMuted).color
                Column(
                    Modifier.weight(1f).fillMaxHeight().selectable(on, role = Role.Tab) { onSelect(route) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                ) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                    Text(stringResource(label), style = T.type.caption, color = tint)
                }
            }
        }
    }
}
