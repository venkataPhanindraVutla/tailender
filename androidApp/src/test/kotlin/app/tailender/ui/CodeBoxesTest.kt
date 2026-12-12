package app.tailender.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTextReplacement
import app.tailender.ui.components.CodeBoxes
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class CodeBoxesTest {
    @get:Rule val rule = createComposeRule()

    private fun typed(text: String): String {
        var got = ""
        rule.setContent { CodeBoxes(value = "", onValueChange = { got = it }, error = false) }
        rule.onNodeWithContentDescription("Sign-in code, 6 digits").performTextReplacement(text)
        return got
    }

    @Test fun pastingSixDigitsFillsAllBoxes() = assertEquals("482915", typed("482915"))
    @Test fun lettersAreDropped() = assertEquals("489", typed("48a9"))
    @Test fun moreThanSixIsCut() = assertEquals("123456", typed("12345678"))
}
