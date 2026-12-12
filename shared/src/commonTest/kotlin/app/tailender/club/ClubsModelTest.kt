package app.tailender.club

import app.tailender.fakes.FakeClubRepository
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ClubsModelTest {
    private val hyd = Club("c1", "Hyderabad Riders", "HK7Q2M")
    private val repo = FakeClubRepository()

    @Test
    fun joinByCodeWhenAlreadyMember() = runTest {
        repo.clubs = listOf(hyd to Role.rider); repo.joinResult = JoinResult.ALREADY_MEMBER
        val m = ClubsModel(repo, this); advanceUntilIdle()
        m.joinByCode("hk7-q2m"); advanceUntilIdle()
        assertEquals("You're already in Hyderabad Riders.", m.state.value.message?.en)
    }

    @Test
    fun riderSeesNoRequests() = runTest {
        repo.clubs = listOf(hyd to Role.rider)
        val m = ClubsModel(repo, this); advanceUntilIdle()
        m.open("c1"); advanceUntilIdle()
        val open = m.state.value.open!!
        assertTrue(open.requests.isEmpty())
        assertFalse(open.isLeadOrCoLead)
        assertEquals(0, repo.pendingRequestCalls)
    }

    @Test
    fun roleCounts() = runTest {
        repo.clubs = listOf(hyd to Role.lead)
        repo.membersOf = mapOf("c1" to listOf(Role.lead, Role.co_lead, Role.sweep, Role.marshal, Role.marshal, Role.rider)
            .mapIndexed { i, r -> Member("u$i", "Rider $i", r) })
        val m = ClubsModel(repo, this); advanceUntilIdle()
        m.open("c1"); advanceUntilIdle()
        val open = m.state.value.open!!
        assertEquals(2, open.roleCounts[Role.marshal])
        assertEquals(6, open.memberCount)
        assertTrue(open.isLeadOrCoLead)
        assertEquals(1, repo.pendingRequestCalls)
    }

    @Test
    fun lastLeadLeaving() = runTest {
        repo.clubs = listOf(hyd to Role.lead); repo.leaveFails = true
        val m = ClubsModel(repo, this); advanceUntilIdle()
        m.leave("c1"); advanceUntilIdle()
        assertEquals("Make someone else a lead first.", m.state.value.message?.en)
    }

    @Test
    fun shortClubNameIsRefused() = runTest {
        val m = ClubsModel(repo, this); advanceUntilIdle()
        m.create(" A "); advanceUntilIdle()
        assertEquals("Club names are 2 to 40 characters.", m.state.value.message?.en)
        assertNull(m.state.value.open)
    }

    @Test
    fun demotingTheLastLeadIsRefused() = runTest {
        repo.clubs = listOf(hyd to Role.lead); repo.setRoleFails = true
        val m = ClubsModel(repo, this); advanceUntilIdle()
        m.open("c1"); advanceUntilIdle()
        m.setRole("u0", Role.rider); advanceUntilIdle()
        assertEquals("Make someone else a lead first.", m.state.value.message?.en)
    }
}
