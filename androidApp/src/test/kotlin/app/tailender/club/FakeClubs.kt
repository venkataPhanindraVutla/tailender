package app.tailender.club

import app.tailender.account.AuthFailure

class FakeClubs(var clubs: List<Pair<Club, Role>> = emptyList(), val createFails: Boolean = false) : ClubRepository {
    override suspend fun myClubs() = clubs
    override suspend fun members(clubId: String) = emptyList<Member>()
    override suspend fun pendingRequests(clubId: String) = emptyList<JoinRequest>()
    override suspend fun createClub(name: String): Club {
        if (createFails) throw AuthFailure(AuthFailure.Reason.NETWORK)
        return Club("new", name, "ABC234").also { clubs = clubs + (it to Role.lead) }
    }
    override suspend fun requestJoin(code: String) = JoinResult.REQUESTED
    override suspend fun review(requestId: String, approve: Boolean) {}
    override suspend fun leave(clubId: String) {}
    override suspend fun setRole(clubId: String, userId: String, role: Role) {}
}
