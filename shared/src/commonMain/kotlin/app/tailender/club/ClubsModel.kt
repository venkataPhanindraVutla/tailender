package app.tailender.club

import app.tailender.Msg
import app.tailender.Notice
import app.tailender.account.normaliseClubCode
import app.tailender.notice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OpenClub(val club: Club, val myRole: Role, val members: List<Member>, val requests: List<JoinRequest>) {
    val memberCount: Int get() = members.size
    val roleCounts: Map<Role, Int> get() = members.groupingBy { it.role }.eachCount()
    val isLeadOrCoLead: Boolean get() = myRole == Role.lead || myRole == Role.co_lead
}

data class ClubsState(
    val clubs: List<Pair<Club, Role>> = emptyList(),
    val open: OpenClub? = null,
    val busy: Boolean = false,
    val message: Notice? = null,
)

class ClubsModel(private val repo: ClubRepository, private val scope: CoroutineScope) {
    private val _state = MutableStateFlow(ClubsState())
    val state: StateFlow<ClubsState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() = run { _state.value = _state.value.copy(clubs = repo.myClubs()) }

    fun open(clubId: String) = run { load(clubId) }

    fun close() { _state.value = _state.value.copy(open = null) }

    fun create(name: String) {
        val n = name.trim()
        if (n.length !in 2..40) { say(Notice(Msg.CLUB_NAME_LENGTH)); return }
        run {
            val club = repo.createClub(n)
            _state.value = _state.value.copy(clubs = repo.myClubs())
            load(club.id)
        }
    }

    fun joinByCode(code: String) = run {
        val notice = when (repo.requestJoin(code)) {
            JoinResult.REQUESTED -> Notice(Msg.JOIN_REQUESTED)
            JoinResult.ALREADY_PENDING -> Notice(Msg.ALREADY_PENDING)
            JoinResult.NOT_FOUND -> Notice(Msg.CLUB_NOT_FOUND)
            JoinResult.ALREADY_MEMBER -> Notice(Msg.ALREADY_MEMBER, _state.value.clubs.firstOrNull { it.first.code == normaliseClubCode(code) }?.first?.name)
        }
        say(notice)
    }

    fun review(requestId: String, approve: Boolean) = run {
        val open = _state.value.open ?: return@run
        repo.review(requestId, approve)
        load(open.club.id)
    }

    fun setRole(userId: String, role: Role) = run {
        val open = _state.value.open ?: return@run
        repo.setRole(open.club.id, userId, role)
        load(open.club.id)
    }

    fun leave(clubId: String) = run {
        repo.leave(clubId)
        _state.value = _state.value.copy(open = null, clubs = repo.myClubs())
    }

    fun dismissMessage() { _state.value = _state.value.copy(message = null) }

    private suspend fun load(clubId: String) {
        val role = _state.value.clubs.firstOrNull { it.first.id == clubId }?.second ?: return
        val club = _state.value.clubs.first { it.first.id == clubId }.first
        val open = OpenClub(club, role, repo.members(clubId), emptyList())
        _state.value = _state.value.copy(open = if (open.isLeadOrCoLead) open.copy(requests = repo.pendingRequests(clubId)) else open)
    }

    private fun say(n: Notice) { _state.value = _state.value.copy(message = n) }

    private fun run(block: suspend () -> Unit) {
        _state.value = _state.value.copy(busy = true)
        scope.launch {
            try {
                block()
            } catch (e: LastLeadException) {
                say(Notice(Msg.LAST_LEAD))
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                say(e.notice())
            }
            _state.value = _state.value.copy(busy = false)
        }
    }
}
