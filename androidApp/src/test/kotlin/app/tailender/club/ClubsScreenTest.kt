package app.tailender.club

import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import app.tailender.theme.Theme
import app.tailender.ui.theme.TailenderTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ClubsScreenTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun failedCreateStaysOnClubsAndSaysWhy() {
        val opened = mutableListOf<String>()
        rule.setContent {
            val scope = rememberCoroutineScope()
            val model = remember { ClubsModel(FakeClubs(createFails = true), scope) }
            TailenderTheme(Theme.NIGHT) { ClubsScreen(model) { opened += it } }
        }
        rule.onNodeWithText("Start a club").performClick()
        rule.onNodeWithContentDescription("Club name").performTextInput("Hyderabad Riders")
        rule.onNodeWithText("Create club").performClick()
        rule.waitForIdle()
        assertEquals(emptyList<String>(), opened)
        rule.onNodeWithText("No signal. Try again when you're back online.").assertExists()
    }

    @Test
    fun createdClubOpens() {
        val opened = mutableListOf<String>()
        rule.setContent {
            val scope = rememberCoroutineScope()
            val model = remember { ClubsModel(FakeClubs(), scope) }
            TailenderTheme(Theme.NIGHT) { ClubsScreen(model) { opened += it } }
        }
        rule.onNodeWithText("Start a club").performClick()
        rule.onNodeWithContentDescription("Club name").performTextInput("Hyderabad Riders")
        rule.onNodeWithText("Create club").performClick()
        rule.waitForIdle()
        assertEquals(listOf("new"), opened)
    }

    @Test
    fun unknownClubStillHasBack() {
        rule.setContent {
            val scope = rememberCoroutineScope()
            val model = remember { ClubsModel(FakeClubs(), scope) }
            TailenderTheme(Theme.NIGHT) { ClubScreen(model, "missing", onBack = {}, onMembers = {}) }
        }
        rule.onNodeWithContentDescription("Back").assertExists()
    }
}
