package app.tailender.account

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.tailender.AppGraph
import app.tailender.BuildConfig
import app.tailender.R
import app.tailender.ui.components.ButtonKind
import app.tailender.ui.components.CodeBoxes
import app.tailender.ui.components.TButton
import app.tailender.ui.components.TField
import app.tailender.ui.components.TTextButton
import app.tailender.ui.text
import app.tailender.ui.theme.T
import app.tailender.ui.theme.color
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SignInScreen(graph: AppGraph) {
    val scope = rememberCoroutineScope()
    val model = remember { SignInModel(graph.accounts, scope, graph.store, System::currentTimeMillis) }
    val state by model.state.collectAsStateWithLifecycle()
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val resendAt = (state as? SignInState.CodeSent)?.resendAvailableAtMillis
    LaunchedEffect(resendAt) {
        now = System.currentTimeMillis()
        while (resendAt != null && now < resendAt) { delay(1_000); now = System.currentTimeMillis() }
    }
    val activity = LocalActivity.current
    SignInContent(
        state, now,
        onGoogle = {
            scope.launch {
                runCatching { activity?.let { googleIdToken(it, BuildConfig.GOOGLE_WEB_CLIENT_ID) } }
                    .onSuccess { token -> token?.let { (id, nonce) -> model.googleToken(id, nonce) } }
                    .onFailure { model.googleFailed() }
            }
        },
        onSendCode = model::sendCode,
        onVerify = model::verify,
        onResend = model::resend,
        onChangeEmail = model::changeEmail,
    )
}

@Composable
fun SignInContent(
    state: SignInState,
    nowMillis: Long,
    onGoogle: () -> Unit,
    onSendCode: (String) -> Unit,
    onVerify: (String) -> Unit,
    onResend: () -> Unit,
    onChangeEmail: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        when (state) {
            is SignInState.CodeSent -> CodeStep(state, nowMillis, onVerify, onResend, onChangeEmail)
            is SignInState.EnterEmail -> EmailStep(state, onGoogle, onSendCode)
            SignInState.SignedIn -> Unit
        }
    }
}

@Composable
private fun EmailStep(state: SignInState.EnterEmail, onGoogle: () -> Unit, onSendCode: (String) -> Unit) {
    val p = T.palette
    var email by remember { mutableStateOf("") }
    Text(stringResource(R.string.signin_title), style = T.type.title, modifier = Modifier.semantics { heading() })
    Text(stringResource(R.string.signin_lead), style = T.type.body, color = p.textSecondary.color)
    TButton(stringResource(R.string.signin_google), onGoogle, kind = ButtonKind.GHOST)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.weight(1f).height(1.dp).background(p.border.color))
        Text(stringResource(R.string.signin_or), style = T.type.caption, color = p.textMuted.color)
        Box(Modifier.weight(1f).height(1.dp).background(p.border.color))
    }
    TField(
        email, { email = it }, stringResource(R.string.signin_email_label),
        error = state.error?.text(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = { onSendCode(email) }),
    )
    TButton(stringResource(R.string.signin_send), { onSendCode(email) }, enabled = !state.sending)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Outlined.Lock, contentDescription = null, tint = p.textMuted.color, modifier = Modifier.size(16.dp))
        Text(stringResource(R.string.signin_privacy), style = T.type.caption, color = p.textSecondary.color)
    }
}

@Composable
private fun CodeStep(state: SignInState.CodeSent, nowMillis: Long, onVerify: (String) -> Unit, onResend: () -> Unit, onChangeEmail: () -> Unit) {
    val p = T.palette
    var code by remember(state.email) { mutableStateOf("") }
    // A failed try clears the boxes so the rider can type again.
    LaunchedEffect(state.error) { if (state.error != null) code = "" }
    Text(stringResource(R.string.code_title), style = T.type.title, modifier = Modifier.semantics { heading() })
    Text(stringResource(R.string.code_sent_to, state.email), style = T.type.body, color = p.textSecondary.color)
    CodeBoxes(code, { code = it; if (it.length == 6) onVerify(it) }, error = state.error != null, onDone = { onVerify(code) })
    state.error?.let { Text(it.text(), style = T.type.caption, color = p.danger.color) }
    TButton(stringResource(R.string.code_verify), { onVerify(code) }, enabled = code.length == 6 && !state.verifying)
    val wait = ((state.resendAvailableAtMillis - nowMillis + 999) / 1000).coerceAtLeast(0)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        TTextButton(
            if (wait > 0) stringResource(R.string.code_resend_in, "%d:%02d".format(wait / 60, wait % 60)) else stringResource(R.string.code_resend),
            onResend, enabled = wait == 0L,
        )
        TTextButton(stringResource(R.string.code_change_email), onChangeEmail, color = p.textSecondary.color)
    }
}
