package app.tailender.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.tailender.Notice
import app.tailender.R
import app.tailender.ui.components.TButton
import app.tailender.ui.components.TField
import app.tailender.ui.text
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color

/** Bike name and range on a full tank; the co-rider uses the range for fuel reminders. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBikeSheet(bike: Bike?, error: Notice?, onSave: (String, Int) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(bike?.name.orEmpty()) }
    var range by remember { mutableStateOf(bike?.fuelRangeKm?.toString().orEmpty()) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = T.palette.surfaceRaised.color) {
        Column(Modifier.padding(start = 20.dp, end = 20.dp, bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.bike_title), style = T.type.section)
            TField(name, { name = it }, stringResource(R.string.bike_name_label))
            TField(
                range, { range = it.filter(Char::isDigit).take(4) }, stringResource(R.string.bike_range_label),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            error?.let { Text(it.text(), style = T.type.caption, color = T.palette.danger.color) }
            TButton(stringResource(R.string.bike_save), { onSave(name, range.toIntOrNull() ?: 0) })
        }
    }
}
