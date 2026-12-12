package app.tailender.club

interface ClubRepository {
    suspend fun myClubs(): List<Pair<Club, Role>>
    suspend fun members(clubId: String): List<Member>
    suspend fun pendingRequests(clubId: String): List<JoinRequest>
    suspend fun createClub(name: String): Club
    suspend fun requestJoin(code: String): JoinResult
    suspend fun review(requestId: String, approve: Boolean)
    suspend fun leave(clubId: String)
    suspend fun setRole(clubId: String, userId: String, role: Role)
}
