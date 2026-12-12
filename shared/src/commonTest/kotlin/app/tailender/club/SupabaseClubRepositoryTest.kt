package app.tailender.club

import app.tailender.MockSupabase
import app.tailender.json
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class SupabaseClubRepositoryTest {
    @Test
    fun requestJoinMapsResults() = runTest {
        val mock = MockSupabase { _, _ -> json("\"already_member\"") }
        assertEquals(JoinResult.ALREADY_MEMBER, SupabaseClubRepository(mock.client).requestJoin("hk7-q2m"))
        val (path, body) = mock.calls.single()
        assertEquals("/rest/v1/rpc/request_join", path)
        assertTrue("\"p_code\":\"HK7Q2M\"" in body, body)
    }

    @Test
    fun leaveMapsLastLead() = runTest {
        val mock = MockSupabase { _, _ -> json("""{"code":"P0001","details":null,"hint":null,"message":"last_lead"}""", HttpStatusCode.BadRequest) }
        assertFailsWith<LastLeadException> { SupabaseClubRepository(mock.client).leave("club-1") }
    }

    @Test
    fun membersDecodesRoles() = runTest {
        val mock = MockSupabase { _, _ -> json("""[{"user_id":"u2","role":"co_lead","profiles":{"display_name":"Co Lead"}}]""") }
        assertEquals(listOf(Member("u2", "Co Lead", Role.co_lead)), SupabaseClubRepository(mock.client).members("club-1"))
        assertTrue(mock.calls.single().first.endsWith("/rest/v1/club_members"))
    }
}
