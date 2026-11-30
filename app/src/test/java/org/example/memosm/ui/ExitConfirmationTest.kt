package org.example.memosm.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExitConfirmationTest {
    private val confirmation = ExitConfirmation()

    @Test
    fun secondBackWithinTwoSecondsConfirmsExit() {
        assertFalse(confirmation.onBack(0))
        assertTrue(confirmation.onBack(1_999))
        assertFalse(confirmation.onBack(2_000))
    }

    @Test
    fun expiredPressStartsAnotherWindow() {
        assertFalse(confirmation.onBack(100))
        assertFalse(confirmation.onBack(2_100))
        assertTrue(confirmation.onBack(2_101))
    }

    @Test
    fun leavingTheScreenClearsConfirmation() {
        assertFalse(confirmation.onBack(100))
        confirmation.reset()
        assertFalse(confirmation.onBack(101))
    }
}
