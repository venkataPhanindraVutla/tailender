package app.tailender.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.tailender.AppGraph
import app.tailender.R
import app.tailender.ui.components.TButton
import app.tailender.ui.components.TField
import app.tailender.ui.text
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color

/** First run asks only for a name (prefilled from Google). Joining a club or planning comes after, from Home. */
@Composable
fun FirstRunScreen(graph: AppGraph) {
    val scope = rememberCoroutineScope()
    val model = remember { ProfileModel(graph.accounts, scope) }
    val state by model.state.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf<String?>(null) }
    var submitted by remember { mutableStateOf(false) }
    LaunchedEffect(state.profile?.id) { if (name == null) state.profile?.let { name = it.displayName } }
    LaunchedEffect(state.saving, state.profile?.displayName) {
        if (submitted && !state.saving && state.error == null && !state.profile?.displayName.isNullOrBlank()) graph.gate.refresh()
    }
    Column(
        Modifier.fillMaxSize().statusBarsPadding().imePadding().padding(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text(stringResource(R.string.firstrun_title), style = T.type.title, modifier = Modifier.semantics { heading() })
        Text(stringResource(R.string.firstrun_lead), style = T.type.body, color = T.palette.textSecondary.color)
        TField(
            name.orEmpty(), { name = it }, stringResource(R.string.firstrun_name_label),
            error = state.error?.text(),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
        )
        TButton(stringResource(R.string.firstrun_continue), { submitted = true; model.rename(name.orEmpty()) }, enabled = !state.saving && state.profile != null)
    }
}
