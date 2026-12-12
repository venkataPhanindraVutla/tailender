package app.tailender.club

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.tailender.R
import app.tailender.ui.Screen
import app.tailender.ui.components.Segmented
import app.tailender.ui.components.TCard
import app.tailender.ui.components.TRow
import app.tailender.ui.text
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color

private val RoleOrder = listOf(Role.rider, Role.marshal, Role.sweep, Role.co_lead, Role.lead)

/** Everyone in the club. A lead taps a member to set their role. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembersScreen(model: ClubsModel, onBack: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    val open = state.open ?: return
    var editing by remember { mutableStateOf<Member?>(null) }
    Column {
        IconButton(onBack, Modifier.padding(start = 8.dp)) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back), tint = T.palette.text.color) }
        Screen(stringResource(R.string.club_members)) {
            state.message?.let { Text(it.text(), style = T.type.caption, color = T.palette.textSecondary.color) }
            TCard {
                open.members.forEach { m ->
                    TRow(m.displayName.ifBlank { stringResource(R.string.club_unnamed_rider) }, roleName(m.role), onClick = if (open.myRole == Role.lead) ({ editing = m }) else null)
                }
            }
        }
    }
    editing?.let { m ->
        ModalBottomSheet(onDismissRequest = { editing = null }, containerColor = T.palette.surfaceRaised.color) {
            Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(m.displayName, style = T.type.section)
                Segmented(RoleOrder.map { roleName(it) }, RoleOrder.indexOf(m.role), { i -> model.setRole(m.userId, RoleOrder[i]); editing = null })
            }
        }
    }
}
