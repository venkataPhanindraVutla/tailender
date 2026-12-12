package app.tailender.settings

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import app.tailender.theme.Theme
import app.tailender.theme.ThemeSetting
import app.tailender.ui.theme.TailenderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SettingsScreenTest {
    @get:Rule val rule = createComposeRule()

    private val settings = Settings(object : KeyValueStore {
        val map = mutableMapOf<String, String>()
        override fun get(key: String) = map[key]
        override fun put(key: String, value: String) { map[key] = value }
        override fun remove(key: String) { map.remove(key) }
    })

    private fun show() = rule.setContent {
        TailenderTheme(Theme.NIGHT) {
            SettingsContent(settings, pastRidesVisibleTo = "club", onVisibility = {}, onBack = {}, onSignOut = {}, onRiskTests = null)
        }
    }

    @Test
    fun locationIsAFactNotASwitch() {
        show()
        rule.onNodeWithText("Only during a ride. Stops when the ride ends.").assertExists()
        rule.onAllNodes(isToggleable()).assertCountEquals(2) // glance mode and voice only
    }

    @Test
    fun themeChangeAppliesAtOnce() {
        show()
        rule.onNodeWithText("Day").performClick()
        assertEquals(ThemeSetting.DAY, settings.themeSetting.value)
    }

    @Test
    fun deleteAccountIsQuiet() {
        show()
        rule.onAllNodes(hasClickAction()).onLast().assertTextEquals("Delete account")
    }
}
