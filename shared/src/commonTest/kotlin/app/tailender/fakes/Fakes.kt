package app.tailender.fakes

import app.tailender.account.AccountRepository
import app.tailender.account.AuthFailure
import app.tailender.account.Bike
import app.tailender.account.Profile
import app.tailender.club.Club
import app.tailender.club.ClubRepository
import app.tailender.club.JoinRequest
import app.tailender.club.JoinResult
import app.tailender.club.LastLeadException
import app.tailender.club.Member
import app.tailender.club.Role
import app.tailender.settings.KeyValueStore
import kotlinx.coroutines.flow.MutableStateFlow

class MapStore : KeyValueStore {
    val map = mutableMapOf<String, String>()
    override fun get(key: String) = map[key]
    override fun put(key: String, value: String) { map[key] = value }
    override fun remove(key: String) { map.remove(key) }
}

class FakeAccountRepository : AccountRepository {
    override val signedInUserId = MutableStateFlow<String?>(null)
    val sentCodes = mutableListOf<String>()
    val verified = mutableListOf<Pair<String, String>>()
    var failSend: AuthFailure? = null
    var failVerify: AuthFailure? = null
    var failProfile: AuthFailure? = null
    var profile = Profile("u1", "Rahul")
    var bike: Bike? = null
    val profileUpdates = mutableListOf<Profile>()
    val savedBikes = mutableListOf<Bike>()

    override suspend fun awaitLoaded() {}
    override suspend fun sendEmailCode(email: String) { failSend?.let { throw it }; sentCodes += email }
    override suspend fun verifyEmailCode(email: String, code: String) {
        failVerify?.let { throw it }; verified += email to code; signedInUserId.value = profile.id
    }
    override suspend fun signInWithGoogleIdToken(idToken: String, rawNonce: String) { signedInUserId.value = profile.id }
    override suspend fun signOut() { signedInUserId.value = null }
    override suspend fun myProfile(): Profile { failProfile?.let { throw it }; return profile }
    override suspend fun updateProfile(p: Profile) { profileUpdates += p; profile = p }
    override suspend fun myBike() = bike
    override suspend fun saveBike(b: Bike) { savedBikes += b; bike = b }
}

class FakeClubRepository : ClubRepository {
    var clubs = listOf<Pair<Club, Role>>()
    var membersOf = mapOf<String, List<Member>>()
    var requests = listOf<JoinRequest>()
    var joinResult = JoinResult.REQUESTED
    var leaveFails = false
    var setRoleFails = false
    var pendingRequestCalls = 0
    val reviewed = mutableListOf<Pair<String, Boolean>>()

    override suspend fun myClubs() = clubs
    override suspend fun members(clubId: String) = membersOf[clubId].orEmpty()
    override suspend fun pendingRequests(clubId: String): List<JoinRequest> { pendingRequestCalls++; return requests }
    override suspend fun createClub(name: String) = Club("new", name, "ABC234").also { clubs = clubs + (it to Role.lead) }
    override suspend fun requestJoin(code: String) = joinResult
    override suspend fun review(requestId: String, approve: Boolean) { reviewed += requestId to approve }
    override suspend fun leave(clubId: String) { if (leaveFails) throw LastLeadException() }
    override suspend fun setRole(clubId: String, userId: String, role: Role) { if (setRoleFails) throw LastLeadException() }
}
