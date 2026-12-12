package app.tailender.account

import app.tailender.Msg
import app.tailender.Notice
import app.tailender.notice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileState(
    val profile: Profile? = null,
    val bike: Bike? = null,
    val saving: Boolean = false,
    val error: Notice? = null,
) {
    val maskedPhone: String? get() = maskPhone(profile?.phone)
}

class ProfileModel(private val repo: AccountRepository, private val scope: CoroutineScope, cached: Profile? = null) {
    private val _state = MutableStateFlow(ProfileState(profile = cached))
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    init { reload() }

    fun reload() = run { _state.value = _state.value.copy(profile = repo.myProfile(), bike = repo.myBike()) }

    fun rename(name: String) {
        val n = name.trim()
        if (n.isEmpty()) { fail(Msg.ENTER_NAME); return }
        save { it.copy(displayName = n) }
    }

    fun setColour(index: Int) { if (index in 1..8) save { it.copy(preferredColour = index) } }

    fun setPastRidesVisibleTo(value: String) { if (value in VISIBILITY) save { it.copy(pastRidesVisibleTo = value) } }

    fun saveBike(name: String, fuelRangeKm: Int) {
        val n = name.trim()
        if (n.isEmpty()) { fail(Msg.ENTER_BIKE_NAME); return }
        if (fuelRangeKm <= 0) { fail(Msg.ENTER_RANGE); return }
        val owner = _state.value.profile?.id ?: return
        run {
            val bike = Bike(_state.value.bike?.id, owner, n, fuelRangeKm)
            repo.saveBike(bike)
            _state.value = _state.value.copy(bike = bike)
        }
    }

    private fun save(change: (Profile) -> Profile) {
        val p = _state.value.profile ?: return
        run {
            val next = change(p)
            repo.updateProfile(next)
            _state.value = _state.value.copy(profile = next)
        }
    }

    private fun fail(msg: Msg) { _state.value = _state.value.copy(error = Notice(msg)) }

    private fun run(block: suspend () -> Unit) {
        _state.value = _state.value.copy(saving = true, error = null)
        scope.launch {
            val error = try { block(); null } catch (e: AuthFailure) { e.notice() }
            _state.value = _state.value.copy(saving = false, error = error)
        }
    }

    companion object { val VISIBILITY = listOf("club", "riders", "only_me") }
}
