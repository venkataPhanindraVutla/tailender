package app.tailender.club

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.tailender.R
import app.tailender.ui.Screen
import app.tailender.ui.components.ButtonKind
import app.tailender.ui.components.Eyebrow
import app.tailender.ui.components.TButton
import app.tailender.ui.components.TCard
import app.tailender.ui.components.TField
import app.tailender.ui.components.TRow
import app.tailender.ui.text
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color

/** My clubs, join by code, start a club. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubsScreen(model: ClubsModel, onOpen: (String) -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    var code by remember { mutableStateOf("") }
    var creating by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { model.refresh() }
    // Open a new club only once it exists; if creating fails the rider stays here and sees why.
    var awaitingNew by remember { mutableStateOf(false) }
    LaunchedEffect(awaitingNew, state.open, state.busy) {
        if (!awaitingNew || state.busy) return@LaunchedEffect
        awaitingNew = false
        state.open?.let { onOpen(it.club.id) }
    }
    Screen(stringResource(R.string.nav_clubs)) {
        if (state.clubs.isNotEmpty()) TCard {
            state.clubs.forEach { (club, role) -> TRow(club.name, roleName(role), onClick = { onOpen(club.id) }) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Eyebrow(stringResource(R.string.club_join))
            TField(
                code, { code = it.uppercase().take(8); model.dismissMessage() }, stringResource(R.string.club_code_label),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
            )
            state.message?.let { Text(it.text(), style = T.type.caption, color = T.palette.textSecondary.color) }
        }
        TButton(stringResource(R.string.club_ask_to_join), { model.joinByCode(code) }, enabled = code.isNotBlank() && !state.busy)
        TButton(stringResource(R.string.club_start), { creating = true }, kind = ButtonKind.GHOST)
    }
    if (creating) {
        var name by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { creating = false }, containerColor = T.palette.surfaceRaised.color) {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(R.string.club_start), style = T.type.section)
                TField(name, { name = it }, stringResource(R.string.club_name_label), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
                Text(stringResource(R.string.club_start_detail), style = T.type.caption, color = T.palette.textSecondary.color)
                TButton(stringResource(R.string.club_create), {
                    model.close()
                    model.create(name)
                    creating = false
                    awaitingNew = true
                })
            }
        }
    }
}


@Composable
fun roleName(role: Role): String = stringResource(
    when (role) {
        Role.lead -> R.string.role_lead
        Role.co_lead -> R.string.role_co_lead
        Role.sweep -> R.string.role_sweep
        Role.marshal -> R.string.role_marshal
        Role.rider -> R.string.role_rider
    },
)
