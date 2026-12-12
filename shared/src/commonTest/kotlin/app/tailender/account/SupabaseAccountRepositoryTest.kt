package app.tailender.account

import app.tailender.MockSupabase
import app.tailender.json
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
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
}
