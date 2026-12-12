package app.tailender.account

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,
    @SerialName("display_name") val displayName: String,
    val phone: String? = null,
    @SerialName("preferred_colour") val preferredColour: Int = 1,
    @SerialName("past_rides_visible_to") val pastRidesVisibleTo: String = "club",
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class Bike(
    // Never sent as null: the database makes the id.
    @EncodeDefault(EncodeDefault.Mode.NEVER) val id: String? = null,
    @SerialName("owner_id") val ownerId: String,
    val name: String,
    @SerialName("fuel_range_km") val fuelRangeKm: Int,
)

class AuthFailure(val reason: Reason, cause: Throwable? = null) : Exception(reason.name, cause) {
    enum class Reason { WRONG_OR_EXPIRED_CODE, RATE_LIMITED, NETWORK, OTHER }
}
