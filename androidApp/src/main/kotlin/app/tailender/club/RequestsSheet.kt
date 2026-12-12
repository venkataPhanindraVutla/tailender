package app.tailender.club

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.tailender.R
import app.tailender.ui.components.ButtonKind
import app.tailender.ui.components.TButton
import app.tailender.ui.components.TTextButton
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestsSheet(requests: List<JoinRequest>, onDecide: (String, Boolean) -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = T.palette.surfaceRaised.color) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.club_requests_title), style = T.type.section)
            if (requests.isEmpty()) Text(stringResource(R.string.club_requests_none), style = T.type.body, color = T.palette.textSecondary.color)
            requests.forEach { r ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(r.displayName.ifBlank { stringResource(R.string.club_unnamed_rider) }, style = T.type.row, modifier = Modifier.weight(1f))
                    TTextButton(stringResource(R.string.club_decline), { onDecide(r.id, false) }, color = T.palette.textSecondary.color)
                    TButton(stringResource(R.string.club_let_in), { onDecide(r.id, true) }, Modifier.width(104.dp), kind = ButtonKind.GHOST)
                }
            }
        }
    }
}
