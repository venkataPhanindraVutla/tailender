package app.tailender

import kotlin.test.Test
import kotlin.test.assertTrue

class SmokeTest {
    @Test
    fun platformNameIsKnown() {
        assertTrue(platformName() in setOf("Android", "iOS", "JVM"), "got ${platformName()}")
    }
}
