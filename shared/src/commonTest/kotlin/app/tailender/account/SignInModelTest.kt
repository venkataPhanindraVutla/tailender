package app.tailender.account

import app.tailender.Msg
import app.tailender.fakes.FakeAccountRepository
import app.tailender.fakes.MapStore
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SignInModelTest {
    private val repo = FakeAccountRepository()
    private var now = 1_000L

    @Test
    fun emailIsTrimmedAndLowercased() = runTest {
        val m = SignInModel(repo, this) { now }
        m.sendCode(" Rahul@Gmail.com"); advanceUntilIdle()
        assertEquals(listOf("rahul@gmail.com"), repo.sentCodes)
        assertEquals("rahul@gmail.com", assertIs<SignInState.CodeSent>(m.state.value).email)
    }

    @Test
    fun invalidEmailStaysOnEnterEmail() = runTest {
        val m = SignInModel(repo, this) { now }
        m.sendCode("rahul@"); advanceUntilIdle()
        assertEquals(Msg.ENTER_FULL_EMAIL, assertIs<SignInState.EnterEmail>(m.state.value).error?.msg)
        assertEquals("Enter a full email address.", m.state.value.let { (it as SignInState.EnterEmail).error?.en })
        assertTrue(repo.sentCodes.isEmpty())
    }

    @Test
    fun wrongCodeKeepsEmailAndShowsError() = runTest {
        val m = SignInModel(repo, this) { now }
        m.sendCode("rahul@gmail.com"); advanceUntilIdle()
        repo.failVerify = AuthFailure(AuthFailure.Reason.WRONG_OR_EXPIRED_CODE)
        m.verify("123456"); advanceUntilIdle()
        val s = assertIs<SignInState.CodeSent>(m.state.value)
        assertEquals("rahul@gmail.com", s.email)
        assertEquals("That code didn't work. Check it or send a new one.", s.error?.en)
        assertEquals(false, s.verifying)
    }

    @Test
    fun resendLockedFor30s() = runTest {
        val m = SignInModel(repo, this) { now }
        m.sendCode("rahul@gmail.com"); advanceUntilIdle()
        assertEquals(31_000L, assertIs<SignInState.CodeSent>(m.state.value).resendAvailableAtMillis)
        now = 30_999; m.resend(); advanceUntilIdle()
        assertEquals(1, repo.sentCodes.size)
        now = 31_000; m.resend(); advanceUntilIdle()
        assertEquals(2, repo.sentCodes.size)
        assertEquals(61_000L, assertIs<SignInState.CodeSent>(m.state.value).resendAvailableAtMillis)
    }

    @Test
    fun verifyIgnoresIncompleteCode() = runTest {
        val m = SignInModel(repo, this) { now }
        m.sendCode("rahul@gmail.com"); advanceUntilIdle()
        m.verify("12345"); advanceUntilIdle()
        assertTrue(repo.verified.isEmpty())
    }

    @Test
    fun rightCodeSignsIn() = runTest {
        val m = SignInModel(repo, this) { now }
        m.sendCode("rahul@gmail.com"); advanceUntilIdle()
        m.verify("482915"); advanceUntilIdle()
        assertEquals(SignInState.SignedIn, m.state.value)
    }

    @Test
    fun codeStepSurvivesRestart() = runTest {
        val store = MapStore()
        SignInModel(repo, this, store) { now }.sendCode("rahul@gmail.com"); advanceUntilIdle()
        val again = SignInModel(repo, this, store) { now }
        val s = assertIs<SignInState.CodeSent>(again.state.value)
        assertEquals("rahul@gmail.com", s.email)
        assertEquals(31_000L, s.resendAvailableAtMillis)
        again.verify("482915"); advanceUntilIdle()
        assertEquals(null, SignInModel(repo, this, store) { now }.state.value.let { (it as? SignInState.CodeSent)?.email })
    }
}
