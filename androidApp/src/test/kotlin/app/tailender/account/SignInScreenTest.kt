package app.tailender.account

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertCountEquals
import app.tailender.theme.Theme
import app.tailender.ui.theme.TailenderTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SignInScreenTest {
    @get:Rule val rule = createComposeRule()

    private fun show(state: SignInState, now: Long = 0L) = rule.setContent {
        TailenderTheme(Theme.NIGHT) {
            SignInContent(state, now, onGoogle = {}, onSendCode = {}, onVerify = {}, onResend = {}, onChangeEmail = {})
        }
    }

    @Test
    fun continueWithGoogleIsFirst() {
        show(SignInState.EnterEmail())
        val buttons = rule.onAllNodes(hasClickAction())
        buttons[0].assertTextEquals("Continue with Google")
        rule.onNodeWithText("or").assertExists()
        rule.onNodeWithContentDescription("Your email").assertExists()
        rule.onAllNodesWithText("Email me a code").assertCountEquals(1)
    }

    @Test
    fun codeStepShowsEmailAndResendCountdown() {
        show(SignInState.CodeSent("rahul.m@gmail.com", resendAvailableAtMillis = 30_000), now = 0L)
        rule.onNodeWithText("We sent a code to rahul.m@gmail.com").assertExists()
        rule.onNodeWithText("Send a new code in 0:30").assertIsNotEnabled()
    }

    @Test
    fun privacyLineShown() {
        show(SignInState.EnterEmail())
        rule.onNodeWithText("Riders see your location only while a ride is on.").assertExists()
    }
}
