package app.tailender.account

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import app.tailender.theme.Theme
import app.tailender.ui.theme.TailenderTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProfileScreenTest {
    @get:Rule val rule = createComposeRule()

    private fun show() = rule.setContent {
        TailenderTheme(Theme.NIGHT) {
            ProfileContent(
                ProfileState(profile = Profile("u1", "Rahul M", phone = "+919876543210", preferredColour = 1)),
                onColour = {}, onSaveBike = { _, _ -> }, onOpenSettings = {}, onOpenClubs = {},
            )
        }
    }

    @Test
    fun showsMaskedPhoneAndStats() {
        show()
        rule.onNodeWithText("+91 ••••• 43210").assertExists()
        rule.onNodeWithText("0 rides").assertExists()
        rule.onNodeWithText("0 km").assertExists()
        rule.onNodeWithText("—").assertExists()
    }

    @Test
    fun colourSwatchesAreLabelled() {
        show()
        rule.onNodeWithContentDescription("Colour 1, blue").assertIsSelected()
        rule.onNodeWithContentDescription("Colour 8, sand").assertIsNotSelected()
    }
}
