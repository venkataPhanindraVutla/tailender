package app.tailender.club

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Club(val id: String, val name: String, val code: String)

@Suppress("EnumEntryName") // names match the SQL role values
@Serializable
enum class Role { lead, co_lead, sweep, marshal, rider }

@Serializable
data class Member(@SerialName("user_id") val userId: String, @SerialName("display_name") val displayName: String, val role: Role)

@Serializable
data class JoinRequest(val id: String, @SerialName("user_id") val userId: String, @SerialName("display_name") val displayName: String)

enum class JoinResult { REQUESTED, ALREADY_MEMBER, ALREADY_PENDING, NOT_FOUND }

class LastLeadException : Exception("last_lead")
