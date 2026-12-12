package app.tailender.account

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.tailender.R
import app.tailender.design.Tokens
import app.tailender.ui.Screen
import app.tailender.ui.components.Eyebrow
import app.tailender.ui.components.TCard
import app.tailender.ui.components.TRow
import app.tailender.ui.text
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color

@Composable
fun ProfileScreen(model: ProfileModel, onOpenSettings: () -> Unit, onOpenClubs: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    ProfileContent(state, model::setColour, model::saveBike, onOpenSettings, onOpenClubs)
}

@Composable
fun ProfileContent(
    state: ProfileState,
    onColour: (Int) -> Unit,
    onSaveBike: (String, Int) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenClubs: () -> Unit,
) {
    val p = T.palette
    val profile = state.profile
    var editingBike by remember { mutableStateOf(false) }
    Screen(stringResource(R.string.nav_profile), action = {
        IconButton(onOpenSettings) { Icon(Icons.Outlined.Settings, stringResource(R.string.settings_title), tint = p.text.color) }
    }) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                Modifier.size(64.dp).background(Tokens.riderColours[((profile?.preferredColour ?: 1) - 1).coerceIn(0, 7)].color, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Text(initials(profile?.displayName.orEmpty()), style = T.type.section, color = Tokens.riderInitials.color) }
            Column {
                Text(profile?.displayName.orEmpty(), style = T.type.section)
                state.maskedPhone?.let { Text(it, style = T.type.mono, color = p.textSecondary.color) }
            }
        }

        // Ride history arrives in M3; until then the stats read zero.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat(stringResource(R.string.stat_rides), number(0, pluralStringResource(R.plurals.rides_count, 0, 0)), Modifier.weight(1f))
            Stat(stringResource(R.string.stat_distance), number(0, stringResource(R.string.km_value, 0)), Modifier.weight(1f))
            Stat(stringResource(R.string.stat_ride_most), buildAnnotatedString { append("—") }, Modifier.weight(1f))
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Eyebrow(stringResource(R.string.garage))
            TCard {
                val bike = state.bike
                if (bike == null) TRow(stringResource(R.string.bike_add), stringResource(R.string.bike_add_detail), onClick = { editingBike = true })
                else TRow(bike.name, stringResource(R.string.bike_range, bike.fuelRangeKm), onClick = { editingBike = true })
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Eyebrow(stringResource(R.string.your_colour))
            val names = stringArrayResource(R.array.colour_names)
            Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.SpaceBetween) {
                Tokens.riderColours.forEachIndexed { i, c ->
                    val selected = profile?.preferredColour == i + 1
                    val label = stringResource(R.string.colour_label, i + 1, names[i])
                    Box(
                        Modifier.size(44.dp).semantics { contentDescription = label }.selectable(selected, role = Role.RadioButton) { onColour(i + 1) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier.size(32.dp).background(c.color, CircleShape)
                                .then(if (selected) Modifier.border(2.dp, p.text.color, CircleShape).padding(4.dp) else Modifier),
                        )
                    }
                }
            }
            Text(stringResource(R.string.colour_hint), style = T.type.caption, color = p.textSecondary.color)
        }

        TCard {
            TRow(stringResource(R.string.emergency_contacts), stringResource(R.string.emergency_contacts_detail))
            TRow(stringResource(R.string.nav_clubs), onClick = onOpenClubs)
        }
        state.error?.let { Text(it.text(), style = T.type.caption, color = p.danger.color) }
    }
    if (editingBike) EditBikeSheet(state.bike, state.error, onSave = { name, km -> onSaveBike(name, km); editingBike = false }, onDismiss = { editingBike = false })
}

@Composable
private fun Stat(label: String, value: androidx.compose.ui.text.AnnotatedString, modifier: Modifier) {
    TCard(modifier) {
        Eyebrow(label)
        Text(value, style = T.type.body)
    }
}

/** "0 rides" with the number in Geist Mono. */
@Composable
private fun number(n: Int, full: String) = buildAnnotatedString {
    val digits = n.toString()
    val at = full.indexOf(digits)
    if (at < 0) { append(full); return@buildAnnotatedString }
    append(full.substring(0, at))
    withStyle(SpanStyle(fontFamily = T.type.mono.fontFamily, fontFeatureSettings = "tnum")) { append(digits) }
    append(full.substring(at + digits.length))
}

private fun initials(name: String) = name.split(' ').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
