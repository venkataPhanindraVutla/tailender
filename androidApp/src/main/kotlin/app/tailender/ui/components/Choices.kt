package app.tailender.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color

/** 30 dp pill; selected = ink fill (§5.6). The touch area is 44 dp tall. */
@Composable
fun TChip(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = T.palette
    val shape = RoundedCornerShape(50)
    Box(modifier.heightIn(min = 44.dp).selectable(selected, role = Role.RadioButton, onClick = onClick), contentAlignment = Alignment.Center) {
        Box(
            Modifier.height(30.dp).clip(shape).background((if (selected) p.ink else p.surfaceRaised).color)
                .border(1.dp, (if (selected) p.ink else p.border).color, shape).padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) { Text(text, style = T.type.caption, color = (if (selected) p.onInk else p.text).color) }
    }
}

/** Inset track with a raised selected segment, 36 dp segments (§5.6). */
@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val p = T.palette
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(p.surfaceInset.color).padding(4.dp).selectableGroup(),
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(9.dp))
                    .then(if (on) Modifier.background(p.surfaceRaised.color).border(1.dp, p.border.color, RoundedCornerShape(9.dp)) else Modifier)
                    .selectable(on, role = Role.RadioButton) { onSelect(i) },
                contentAlignment = Alignment.Center,
            ) { Text(label, style = T.type.caption, color = (if (on) p.text else p.textSecondary).color) }
        }
    }
}
