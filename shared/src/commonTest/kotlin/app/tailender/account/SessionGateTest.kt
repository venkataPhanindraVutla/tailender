package app.tailender.account

import app.tailender.fakes.FakeAccountRepository
import app.tailender.fakes.MapStore
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class SessionGateTest {
    @Test
    fun signedOutGoesToSignIn() = runTest {
        val gate = SessionGate(FakeAccountRepository(), MapStore(), backgroundScope)
        runCurrent()
        assertEquals(Destination.SIGN_IN, gate.destination.value)
    }

    @Test
    fun storedSessionSkipsSignInWhileOffline() = runTest {
        val store = MapStore()
        val online = FakeAccountRepository().apply { signedInUserId.value = "u1" }
        SessionGate(online, store, backgroundScope); runCurrent() // caches the profile

        val offline = FakeAccountRepository().apply {
            signedInUserId.value = "u1"
            failProfile = AuthFailure(AuthFailure.Reason.NETWORK)
        }
        val gate = SessionGate(offline, store, backgroundScope); runCurrent()
        assertEquals(Destination.HOME, gate.destination.value)
    }

    @Test
    fun newUserGoesToFirstRun() = runTest {
        val repo = FakeAccountRepository().apply { profile = profile.copy(displayName = ""); signedInUserId.value = "u1" }
        val gate = SessionGate(repo, MapStore(), backgroundScope); runCurrent()
        assertEquals(Destination.FIRST_RUN, gate.destination.value)
    }

    @Test
    fun unexpectedErrorDoesNotCrash() = runTest {
        val repo = FakeAccountRepository().apply { signedInUserId.value = "u1"; failProfile = NoSuchElementException("no profile row") }
        val gate = SessionGate(repo, MapStore(), backgroundScope); runCurrent()
        assertEquals(Destination.FIRST_RUN, gate.destination.value)
    }

    @Test
    fun cachedProfileIsShared() = runTest {
        val store = MapStore()
        val gate = SessionGate(FakeAccountRepository().apply { signedInUserId.value = "u1" }, store, backgroundScope); runCurrent()
        assertEquals("Rahul", gate.cachedProfile()?.displayName)
    }
}
