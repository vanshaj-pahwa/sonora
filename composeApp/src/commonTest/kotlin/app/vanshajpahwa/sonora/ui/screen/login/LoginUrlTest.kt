package app.vanshajpahwa.sonora.ui.screen.login

import app.vanshajpahwa.common.Config
import kotlin.test.Test
import kotlin.test.assertEquals

class LoginUrlTest {
    @Test
    fun noAccountOpensThePlainPage() {
        assertEquals(Config.LOG_IN_URL, loginUrl(null))
    }

    @Test
    fun theAccountIsEscapedIntoTheAddress() {
        assertEquals("${Config.LOG_IN_URL}&Email=a%2Bb%40example.com", loginUrl("a+b@example.com"))
    }
}
