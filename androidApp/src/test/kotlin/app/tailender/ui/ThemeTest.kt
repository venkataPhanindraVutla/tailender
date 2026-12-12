package app.tailender.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import app.tailender.design.Tokens
import app.tailender.theme.Theme
import app.tailender.ui.theme.T
import app.tailender.ui.theme.TailenderTheme
import app.tailender.ui.theme.color
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ThemeTest {
    @get:Rule val rule = createComposeRule()

    @Test
    fun dayPaletteAppliesInDayTheme() {
        var bg = 0L
        var text = Color.Unspecified
        rule.setContent { TailenderTheme(Theme.DAY) { bg = T.palette.bg; text = T.palette.text.color } }
        assertEquals(Tokens.day.bg, bg)
        assertEquals(Color(Tokens.day.text), text)
    }
}
