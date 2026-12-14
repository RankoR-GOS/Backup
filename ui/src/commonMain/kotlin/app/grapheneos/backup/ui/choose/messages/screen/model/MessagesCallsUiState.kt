package app.grapheneos.backup.ui.choose.messages.screen.model

import androidx.compose.runtime.Immutable

@Immutable
internal data class MessagesCallsUiState(
    val smsChecked: Boolean,
    val attachmentsChecked: Boolean,
    val attachmentsEnabled: Boolean,
    val callsChecked: Boolean,
    // Null while the other phone is still counting its messages and calls.
    val counts: MessagesCallsCounts?,
)
