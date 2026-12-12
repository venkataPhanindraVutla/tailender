package app.tailender.account

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.providers.builtin.OTP
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class SupabaseAccountRepository(private val client: SupabaseClient, scope: CoroutineScope) : AccountRepository {
    private val auth = client.auth

    // A stored session whose refresh failed (no signal) still counts as signed in: read it from storage,
    // since currentSessionOrNull() is null in that state. Anonymous sessions (M0 risk tests) are not riders.
    override val signedInUserId: StateFlow<String?> = auth.sessionStatus.map {
        when (it) {
            is SessionStatus.Authenticated -> it.session.user?.riderId()
            is SessionStatus.RefreshFailure -> auth.sessionManager.loadSessionOrNull()?.user?.riderId()
            else -> null
        }
    }.stateIn(scope, SharingStarted.Eagerly, null)

    private fun UserInfo.riderId() = id.takeIf { isAnonymous != true }

    private fun uid() = auth.currentUserOrNull()?.id ?: auth.currentSessionOrNull()?.user?.id
        ?: throw AuthFailure(AuthFailure.Reason.OTHER)

    override suspend fun awaitLoaded() = auth.awaitInitialization()

    override suspend fun sendEmailCode(email: String) = mapped {
        auth.signInWith(OTP) {
            this.email = normaliseEmail(email)
            createUser = true
        }
    }

    override suspend fun verifyEmailCode(email: String, code: String) = mapped {
        auth.verifyEmailOtp(OtpType.Email.EMAIL, email = normaliseEmail(email), token = code)
        Unit
    }

    override suspend fun signInWithGoogleIdToken(idToken: String, rawNonce: String) = mapped {
        auth.signInWith(IDToken) {
            this.idToken = idToken
            provider = Google
            nonce = rawNonce
        }
    }

    override suspend fun signOut() = mapped { auth.signOut() }

    override suspend fun myProfile(): Profile = mapped {
        client.from("profiles").select { filter { eq("id", uid()) } }.decodeSingle<Profile>()
    }

    override suspend fun updateProfile(p: Profile) = mapped {
        client.from("profiles").update(p) { filter { eq("id", uid()) } }
        Unit
    }

    override suspend fun myBike(): Bike? = mapped {
        client.from("bikes").select { filter { eq("owner_id", uid()) } }.decodeSingleOrNull<Bike>()
    }

    override suspend fun saveBike(b: Bike) = mapped {
        client.from("bikes").upsert(b.copy(ownerId = uid())) { onConflict = "owner_id" }
        Unit
    }
}

internal suspend fun <T> mapped(block: suspend () -> T): T = try {
    block()
} catch (e: AuthFailure) {
    throw e
} catch (e: AuthRestException) {
    throw AuthFailure(
        when (e.errorCode) {
            AuthErrorCode.OtpExpired -> AuthFailure.Reason.WRONG_OR_EXPIRED_CODE
            AuthErrorCode.OverEmailSendRateLimit, AuthErrorCode.OverRequestRateLimit -> AuthFailure.Reason.RATE_LIMITED
            else -> if (e.statusCode == 429) AuthFailure.Reason.RATE_LIMITED else AuthFailure.Reason.OTHER
        }, e,
    )
} catch (e: HttpRequestException) {
    throw AuthFailure(AuthFailure.Reason.NETWORK, e)
} catch (e: RestException) {
    throw AuthFailure(if (e.statusCode == 429) AuthFailure.Reason.RATE_LIMITED else AuthFailure.Reason.OTHER, e)
}
