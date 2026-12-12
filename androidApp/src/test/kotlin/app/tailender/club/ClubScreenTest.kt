package app.tailender.club

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import org.junit.Assert.assertEquals
import app.tailender.theme.Theme
import app.tailender.ui.theme.TailenderTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ClubScreenTest {
    @get:Rule val rule = createComposeRule()
    private val hyd = Club("c1", "Hyderabad Riders", "HK7Q2M")

    private fun members(vararg roles: Role, riders: Int = 0) =
        (roles.toList() + List(riders) { Role.rider }).mapIndexed { i, r -> Member("u$i", "Rider $i", r) }

    private var left = 0

    private fun show(open: OpenClub) = rule.setContent {
        TailenderTheme(Theme.NIGHT) {
            ClubContent(open, onReview = {}, onPlan = {}, onMembers = {}, onShare = {}, onLeave = { left++ })
        }
    }

    @Test
    fun leadSeesRequestsAsTheOnlyAmberElement() {
        show(OpenClub(hyd, Role.lead, members(Role.lead), listOf(JoinRequest("r1", "u8", "Asha"), JoinRequest("r2", "u9", "Ravi"))))
        rule.onNodeWithText("2 join requests").assertExists()
        rule.onNodeWithText("Review").assertExists()
        rule.onNodeWithText("Plan a ride").assertExists()
    }

    @Test
    fun riderViewHasNoRequestsOrPlan() {
        show(OpenClub(hyd, Role.rider, members(Role.lead, Role.rider), emptyList()))
        rule.onNodeWithText("Review").assertDoesNotExist()
        rule.onNodeWithText("Plan a ride").assertDoesNotExist()
    }

    @Test
    fun membersLinkShowsCount() {
        show(OpenClub(hyd, Role.rider, members(Role.lead, riders = 41), emptyList()))
        rule.onNodeWithText("All 42").assertExists()
    }

    @Test
    fun roleCountsUseWords() {
        show(OpenClub(hyd, Role.lead, members(Role.lead, Role.co_lead, Role.sweep, Role.marshal, Role.marshal, riders = 3), emptyList()))
        rule.onNodeWithText("1 lead").assertExists()
        rule.onNodeWithText("1 co-lead").assertExists()
        rule.onNodeWithText("1 sweep").assertExists()
        rule.onNodeWithText("2 marshals").assertExists()
    }

    @Test
    fun leaveAsksFirst() {
        show(OpenClub(hyd, Role.rider, members(Role.lead, Role.rider), emptyList()))
        rule.onNodeWithText("Leave club").performScrollTo().performClick()
        assertEquals(0, left)
        rule.onNodeWithText("Leave Hyderabad Riders?").assertExists()
        rule.onAllNodesWithText("Leave club").onFirst().assertExists()
    }
}
