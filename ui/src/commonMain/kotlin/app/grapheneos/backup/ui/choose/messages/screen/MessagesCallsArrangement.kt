package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.WindowWidthClass

@Immutable
internal data class MessagesCallsArrangement(
    val contentPadding: PaddingValues,
    val itemSpacing: Dp,
)

// Wide windows open the category full screen until they get the list-detail layout.
internal fun messagesCallsArrangementOf(layout: WindowLayout): MessagesCallsArrangement {
    return when (layout.widthClass) {
        WindowWidthClass.Compact,
        WindowWidthClass.Medium,
        WindowWidthClass.Expanded,
        -> {
            when (layout.short) {
                true -> shortArrangement()
                false -> tallArrangement()
            }
        }
    }
}

private fun tallArrangement(): MessagesCallsArrangement {
    return MessagesCallsArrangement(
        contentPadding = PaddingValues(start = 24.dp, top = 8.dp, end = 24.dp, bottom = 24.dp),
        itemSpacing = 16.dp,
    )
}

private fun shortArrangement(): MessagesCallsArrangement {
    return MessagesCallsArrangement(
        contentPadding = PaddingValues(start = 24.dp, top = 0.dp, end = 24.dp, bottom = 12.dp),
        itemSpacing = 12.dp,
    )
}
