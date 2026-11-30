package org.example.memosm.ui.component.item

import org.example.memosm.model.MemoEditGesture

internal data class MemoCardActions(
    val onClick: () -> Unit,
    val onDoubleClick: (() -> Unit)? = null,
    val onLongClick: (() -> Unit)? = null,
    val onOpenDetailsFromMenu: (() -> Unit)? = null,
)

internal fun memoCardActions(
    gesture: MemoEditGesture,
    onOpenDetails: (() -> Unit)?,
    onEdit: (() -> Unit)?,
): MemoCardActions? {
    if (onOpenDetails == null) return null
    if (onEdit == null) return MemoCardActions(onOpenDetails)

    return when (gesture) {
        MemoEditGesture.NONE -> MemoCardActions(onOpenDetails)
        MemoEditGesture.SINGLE_TAP -> MemoCardActions(onEdit, onOpenDetailsFromMenu = onOpenDetails)
        MemoEditGesture.DOUBLE_TAP -> MemoCardActions(onOpenDetails, onDoubleClick = onEdit)
        MemoEditGesture.LONG_PRESS -> MemoCardActions(onOpenDetails, onLongClick = onEdit)
    }
}
