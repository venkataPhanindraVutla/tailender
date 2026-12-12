package app.tailender.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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

/** A list row: name, optional detail line, and a chevron when it opens something. */
@Composable
fun TRow(title: String, detail: String? = null, onClick: (() -> Unit)? = null, leading: @Composable (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        leading?.invoke()
        Column(Modifier.weight(1f)) {
            Text(title, style = T.type.row)
            if (detail != null) Text(detail, style = T.type.caption, color = T.palette.textSecondary.color)
        }
        if (onClick != null) Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = T.palette.textMuted.color)
    }
}

/** A row with a switch; the whole row toggles and is announced as one switch. */
@Composable
fun TSwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit, detail: String? = null) {
    val p = T.palette
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).toggleable(checked, role = Role.Switch, onValueChange = onChange).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = T.type.row)
            if (detail != null) Text(detail, style = T.type.caption, color = p.textSecondary.color)
        }
        Switch(
            checked, onCheckedChange = null,
            colors = SwitchDefaults.colors(checkedTrackColor = p.ink.color, checkedThumbColor = p.onInk.color, uncheckedTrackColor = p.surfaceInset.color),
        )
    }
}

/** Bottom sheet with a title, a line of text and one closing button (§5.5). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InfoSheet(title: String, body: String, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = T.palette.surfaceRaised.color) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(title, style = T.type.section)
            Text(body, style = T.type.body, color = T.palette.textSecondary.color)
            TButton(stringResource(R.string.done), onDismiss, kind = ButtonKind.GHOST)
        }
    }
}
