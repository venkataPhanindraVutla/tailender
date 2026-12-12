package app.tailender.account

import app.tailender.fakes.FakeAccountRepository
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProfileModelTest {
    private val repo = FakeAccountRepository().apply { profile = profile.copy(phone = "+919876543210") }

    @Test
    fun colourIsOneToEight() = runTest {
        val m = ProfileModel(repo, this); advanceUntilIdle()
        m.setColour(9); advanceUntilIdle()
        assertTrue(repo.profileUpdates.isEmpty())
        m.setColour(3); advanceUntilIdle()
        assertEquals(3, repo.profileUpdates.single().preferredColour)
        assertEquals("+91 ••••• 43210", m.state.value.maskedPhone)
    }

    @Test
    fun bikeNeedsPositiveRange() = runTest {
        val m = ProfileModel(repo, this); advanceUntilIdle()
        m.saveBike("Himalayan 450", 0); advanceUntilIdle()
        assertEquals("Enter the range on a full tank, in km.", m.state.value.error?.en)
        assertTrue(repo.savedBikes.isEmpty())
        m.saveBike("Himalayan 450", 380); advanceUntilIdle()
        assertEquals(380, repo.savedBikes.single().fuelRangeKm)
    }

    @Test
    fun blankNameIsRefused() = runTest {
        val m = ProfileModel(repo, this); advanceUntilIdle()
        m.rename("   "); advanceUntilIdle()
        assertEquals("Enter your name.", m.state.value.error?.en)
        m.rename(" Rahul M "); advanceUntilIdle()
        assertEquals("Rahul M", repo.profileUpdates.single().displayName)
    }

    @Test
    fun offlineShowsCachedProfile() = runTest {
        val offline = FakeAccountRepository().apply { failProfile = AuthFailure(AuthFailure.Reason.NETWORK) }
        val m = ProfileModel(offline, this, cached = Profile("u1", "Rahul M", preferredColour = 4)); advanceUntilIdle()
        assertEquals("Rahul M", m.state.value.profile?.displayName)
        assertEquals(4, m.state.value.profile?.preferredColour)
    }
}
