package app.tailender.account

import app.tailender.MockSupabase
import app.tailender.json
import io.ktor.http.HttpStatusCode
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.MemorySessionManager
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserSession
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.ktor.client.engine.mock.MockEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class SupabaseAccountRepositoryTest {
    @Test
    fun sendEmailCodeNormalisesEmail() = runTest {
        val mock = MockSupabase { _, _ -> json("{}") }
        SupabaseAccountRepository(mock.client, backgroundScope).sendEmailCode(" Rahul@Gmail.com")
        val (path, body) = mock.calls.single()
        assertEquals("/auth/v1/otp", path)
        assertTrue("\"email\":\"rahul@gmail.com\"" in body, body)
        assertTrue("\"create_user\":true" in body, body)
    }

    @Test
    fun wrongCodeMapsToAuthFailure() = runTest {
        val expired = MockSupabase { _, _ -> json("""{"code":403,"error_code":"otp_expired","msg":"Token has expired or is invalid"}""", HttpStatusCode.Forbidden) }
        val e = assertFailsWith<AuthFailure> { SupabaseAccountRepository(expired.client, backgroundScope).verifyEmailCode("rahul@gmail.com", "123456") }
        assertEquals(AuthFailure.Reason.WRONG_OR_EXPIRED_CODE, e.reason)

        val limited = MockSupabase { _, _ -> json("""{"code":429,"error_code":"over_email_send_rate_limit","msg":"slow down"}""", HttpStatusCode.TooManyRequests) }
        val r = assertFailsWith<AuthFailure> { SupabaseAccountRepository(limited.client, backgroundScope).sendEmailCode("rahul@gmail.com") }
        assertEquals(AuthFailure.Reason.RATE_LIMITED, r.reason)
    }

    @Test
    fun expiredStoredSessionWhileOfflineStillCountsAsSignedIn() = runTest {
        val session = Json { ignoreUnknownKeys = true }.decodeFromString(
            UserSession.serializer(),
            """{"access_token":"a","refresh_token":"r","expires_in":3600,"token_type":"bearer","user":{"id":"u1","aud":"authenticated"}}""",
        ).copy(expiresAt = kotlin.time.Instant.fromEpochSeconds(1_600_000_000))
        val client = createSupabaseClient("https://test.supabase.co", "anon") {
            httpEngine = MockEngine { throw kotlinx.io.IOException("no signal") }
            install(Auth) { sessionManager = MemorySessionManager(session) }
            install(Postgrest)
        }
        val repo = SupabaseAccountRepository(client, backgroundScope)
        // The stored session has expired and there is no signal, so refreshing fails. That must not sign the rider out.
        withContext(Dispatchers.Default) { withTimeout(10_000) { client.auth.sessionStatus.first { it is SessionStatus.RefreshFailure } } }
        withContext(Dispatchers.Default) { withTimeout(10_000) { repo.signedInUserId.first { it != null } } }
        assertEquals("u1", repo.signedInUserId.value)
    }

    @Test
    fun anonymousSessionIsNotARider() = runTest {
        val session = Json { ignoreUnknownKeys = true }.decodeFromString(
            UserSession.serializer(),
            """{"access_token":"a","refresh_token":"r","expires_in":3600,"token_type":"bearer","user":{"id":"anon1","aud":"authenticated","is_anonymous":true}}""",
        )
        val client = createSupabaseClient("https://test.supabase.co", "anon") {
            httpEngine = MockEngine { throw kotlinx.io.IOException("no signal") }
            install(Auth) { sessionManager = MemorySessionManager(session) }
            install(Postgrest)
        }
        val repo = SupabaseAccountRepository(client, backgroundScope)
        withContext(Dispatchers.Default) { withTimeout(10_000) { client.auth.sessionStatus.first { it is SessionStatus.Authenticated } } }
        withContext(Dispatchers.Default) { kotlinx.coroutines.delay(200) }
        assertEquals(null, repo.signedInUserId.value)
    }
}
