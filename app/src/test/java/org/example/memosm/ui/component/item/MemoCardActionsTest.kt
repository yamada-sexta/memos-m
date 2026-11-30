package org.example.memosm.ui.component.item

import org.example.memosm.model.Memo
import org.example.memosm.model.MemoEditGesture
import org.example.memosm.model.isOwnedBy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class MemoCardActionsTest {
    private val events = mutableListOf<String>()
    private val openDetails: () -> Unit = { events.add("details") }
    private val edit: () -> Unit = { events.add("edit") }

    @Test
    fun `no edit gesture preserves the default tap`() {
        val actions = requireNotNull(memoCardActions(MemoEditGesture.NONE, openDetails, edit))
        actions.onClick()
        assertEquals(listOf("details"), events)
        assertNull(actions.onDoubleClick)
        assertNull(actions.onLongClick)
        assertNull(actions.onOpenDetailsFromMenu)
    }

    @Test
    fun `single tap edits and details move to the menu`() {
        val actions = requireNotNull(memoCardActions(MemoEditGesture.SINGLE_TAP, openDetails, edit))
        actions.onClick()
        requireNotNull(actions.onOpenDetailsFromMenu)()
        assertEquals(listOf("edit", "details"), events)
    }

    @Test
    fun `double tap and long press each edit while a single tap opens details`() {
        val doubleTap = requireNotNull(memoCardActions(MemoEditGesture.DOUBLE_TAP, openDetails, edit))
        val longPress = requireNotNull(memoCardActions(MemoEditGesture.LONG_PRESS, openDetails, edit))
        doubleTap.onClick()
        requireNotNull(doubleTap.onDoubleClick)()
        assertNull(doubleTap.onLongClick)
        longPress.onClick()
        requireNotNull(longPress.onLongClick)()
        assertNull(longPress.onDoubleClick)
        assertEquals(listOf("details", "edit", "details", "edit"), events)
    }

    @Test
    fun `previews without edit permission open details for every preference`() {
        assertFalse(Memo(content = "Unknown creator").isOwnedBy(null))
        assertFalse(Memo(content = "Shared memo", creator = "users/2").isOwnedBy("users/1"))
        MemoEditGesture.entries.forEach { gesture ->
            val actions = requireNotNull(memoCardActions(gesture, openDetails, onEdit = null))
            actions.onClick()
            assertNull(actions.onDoubleClick)
            assertNull(actions.onLongClick)
            assertNull(actions.onOpenDetailsFromMenu)
        }
        assertEquals(List(MemoEditGesture.entries.size) { "details" }, events)
    }

    @Test
    fun `detail cards retain their existing text interactions`() {
        assertNull(memoCardActions(MemoEditGesture.LONG_PRESS, onOpenDetails = null, onEdit = edit))
    }
}
