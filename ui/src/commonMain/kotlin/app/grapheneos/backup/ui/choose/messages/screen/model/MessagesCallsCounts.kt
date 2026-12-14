package app.grapheneos.backup.ui.choose.messages.screen.model

import androidx.compose.runtime.Immutable

@Immutable
internal data class MessagesCallsCounts(
    val smsCount: Int,
    val callCount: Int,
    val attachmentBytes: Long,
)
