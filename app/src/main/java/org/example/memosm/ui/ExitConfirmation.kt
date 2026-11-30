package org.example.memosm.ui

private const val EXIT_CONFIRMATION_WINDOW_MILLIS = 2_000L

internal class ExitConfirmation {
    private var lastBackAt: Long? = null

    fun onBack(now: Long): Boolean {
        val previous = lastBackAt
        if (previous != null && now - previous < EXIT_CONFIRMATION_WINDOW_MILLIS) {
            reset()
            return true
        }
        lastBackAt = now
        return false
    }

    fun reset() {
        lastBackAt = null
    }
}
