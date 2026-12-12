package app.tailender.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.tailender.R
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color

private val FieldShape = RoundedCornerShape(14.dp)

/** DESIGN-SPEC §5.6: 52 dp, radius 14, surface fill; label above, error below. */
@Composable
fun TField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val p = T.palette
    var focused by remember { mutableStateOf(false) }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = T.type.caption, color = p.textSecondary.color)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = T.type.body.copy(color = p.text.color),
            cursorBrush = SolidColor(p.text.color),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .onFocusChanged { focused = it.isFocused }
                .semantics { contentDescription = label; if (error != null) error(error) },
            decorationBox = { inner ->
                Box(
                    Modifier
                        .background(p.surface.color, FieldShape)
                        .border(if (focused) 2.dp else 1.dp, (if (error != null) p.danger else if (focused) p.borderFocus else p.borderStrong).color, FieldShape)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) { inner() }
            },
        )
        if (error != null) Text(error, style = T.type.caption, color = p.danger.color)
    }
}

/** The 6-box sign-in code (§5.6). One hidden field drives the boxes, so paste and SMS-style autofill fill all six. */
@Composable
fun CodeBoxes(value: String, onValueChange: (String) -> Unit, error: Boolean, modifier: Modifier = Modifier, onDone: () -> Unit = {}) {
    val p = T.palette
    val description = stringResource(R.string.code_boxes_description)
    BasicTextField(
        value = value,
        onValueChange = { onValueChange(it.filter(Char::isDigit).take(6)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        modifier = modifier.fillMaxWidth().semantics { contentDescription = description },
        decorationBox = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(6) { i ->
                    val active = i == value.length.coerceAtMost(5)
                    Box(
                        Modifier
                            .weight(1f)
                            .height(56.dp)
                            .background(p.surface.color, FieldShape)
                            .border(if (active) 2.dp else 1.dp, (if (error) p.danger else if (active) p.borderFocus else p.borderStrong).color, FieldShape),
                        contentAlignment = Alignment.Center,
                    ) { Text(value.getOrNull(i)?.toString().orEmpty(), style = T.type.code, color = p.text.color, textAlign = TextAlign.Center) }
                }
            }
        },
    )
}
