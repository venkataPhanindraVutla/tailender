package app.tailender.club

import app.tailender.account.mapped
import app.tailender.account.normaliseClubCode
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.exception.PostgrestRestException
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable private class Name(@SerialName("display_name") val displayName: String = "")
@Serializable private class MemberRow(@SerialName("user_id") val userId: String, val role: Role, val profiles: Name? = null)
@Serializable private class RequestRow(val id: String, @SerialName("user_id") val userId: String, val profiles: Name? = null)
@Serializable private class MyClubRow(val role: Role, val clubs: Club)

class SupabaseClubRepository(private val client: SupabaseClient) : ClubRepository {
    private val db get() = client.postgrest

    override suspend fun myClubs() = mapped {
        val me = client.auth.currentUserOrNull()?.id ?: return@mapped emptyList()
        client.from("club_members").select(Columns.raw("role,clubs(id,name,code)")) { filter { eq("user_id", me) } }
            .decodeList<MyClubRow>().map { it.clubs to it.role }
    }

    override suspend fun members(clubId: String) = mapped {
        client.from("club_members").select(Columns.raw("user_id,role,profiles(display_name)")) { filter { eq("club_id", clubId) } }
            .decodeList<MemberRow>().map { Member(it.userId, it.profiles?.displayName ?: "", it.role) }
    }

    override suspend fun pendingRequests(clubId: String) = mapped {
        client.from("club_join_requests").select(Columns.raw("id,user_id,profiles(display_name)")) {
            filter { eq("club_id", clubId); eq("status", "pending") }
        }.decodeList<RequestRow>().map { JoinRequest(it.id, it.userId, it.profiles?.displayName ?: "") }
    }

    override suspend fun createClub(name: String) = mapped {
        db.rpc("create_club", buildJsonObject { put("p_name", name.trim()) }).decodeAs<Club>()
    }

    override suspend fun requestJoin(code: String) = mapped {
        when (db.rpc("request_join", buildJsonObject { put("p_code", normaliseClubCode(code)) }).decodeAs<String>()) {
            "requested" -> JoinResult.REQUESTED
            "already_member" -> JoinResult.ALREADY_MEMBER
            "already_pending" -> JoinResult.ALREADY_PENDING
            else -> JoinResult.NOT_FOUND
        }
    }

    override suspend fun review(requestId: String, approve: Boolean) = mapped {
        db.rpc("review_join_request", buildJsonObject { put("p_request_id", requestId); put("p_approve", approve) })
        Unit
    }

    override suspend fun leave(clubId: String) = mapped {
        try {
            db.rpc("leave_club", buildJsonObject { put("p_club_id", clubId) })
            Unit
        } catch (e: PostgrestRestException) {
            if (e.error == "last_lead") throw LastLeadException() else throw e
        }
    }

    override suspend fun setRole(clubId: String, userId: String, role: Role) = mapped {
        try {
            db.rpc("set_member_role", buildJsonObject { put("p_club_id", clubId); put("p_user_id", userId); put("p_role", role.name) })
            Unit
        } catch (e: PostgrestRestException) {
            if (e.error == "last_lead") throw LastLeadException() else throw e
        }
    }
}
