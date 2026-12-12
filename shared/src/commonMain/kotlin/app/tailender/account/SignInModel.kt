package app.tailender.account

import app.tailender.Msg
import app.tailender.Notice
import app.tailender.notice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SignInState {
    data class EnterEmail(val error: Notice? = null, val sending: Boolean = false) : SignInState
    data class CodeSent(val email: String, val resendAvailableAtMillis: Long, val error: Notice? = null, val verifying: Boolean = false) : SignInState
    data object SignedIn : SignInState
}

class SignInModel(private val repo: AccountRepository, private val scope: CoroutineScope, private val clock: () -> Long) {
    private val _state = MutableStateFlow<SignInState>(SignInState.EnterEmail())
    val state: StateFlow<SignInState> = _state.asStateFlow()

    fun sendCode(raw: String) {
        val email = normaliseEmail(raw)
        if (!isValidEmail(email)) { _state.value = SignInState.EnterEmail(Notice(Msg.ENTER_FULL_EMAIL)); return }
        _state.value = SignInState.EnterEmail(sending = true)
        scope.launch {
            _state.value = try {
                repo.sendEmailCode(email)
                SignInState.CodeSent(email, clock() + RESEND_LOCK_MS)
            } catch (e: AuthFailure) {
                SignInState.EnterEmail(e.notice())
            }
        }
    }

    fun resend() {
        val s = _state.value as? SignInState.CodeSent ?: return
        if (clock() < s.resendAvailableAtMillis) return
        _state.value = s.copy(resendAvailableAtMillis = clock() + RESEND_LOCK_MS, error = null) // lock at once: no double sends
        scope.launch {
            try { repo.sendEmailCode(s.email) } catch (e: AuthFailure) { update { it.copy(error = e.notice()) } }
        }
    }

    fun verify(code: String) {
        val s = _state.value as? SignInState.CodeSent ?: return
        if (!isValidCode(code) || s.verifying) return
        _state.value = s.copy(verifying = true, error = null)
        scope.launch {
            try {
                repo.verifyEmailCode(s.email, code)
                _state.value = SignInState.SignedIn
            } catch (e: AuthFailure) {
                update { it.copy(error = e.notice(), verifying = false) }
            }
        }
    }

    /** Back from the code step to change the email. */
    fun changeEmail() { _state.value = SignInState.EnterEmail() }

    fun googleToken(idToken: String, rawNonce: String) {
        scope.launch {
            _state.value = try {
                repo.signInWithGoogleIdToken(idToken, rawNonce)
                SignInState.SignedIn
            } catch (e: AuthFailure) {
                SignInState.EnterEmail(e.notice())
            }
        }
    }

    /** Google's sheet failed for a reason other than the rider backing out. */
    fun googleFailed() { _state.value = SignInState.EnterEmail(Notice(Msg.SOMETHING_WRONG)) }

    private inline fun update(f: (SignInState.CodeSent) -> SignInState.CodeSent) {
        (_state.value as? SignInState.CodeSent)?.let { _state.value = f(it) }
    }

    companion object { const val RESEND_LOCK_MS = 30_000L }
}
