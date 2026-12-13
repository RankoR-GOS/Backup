package app.grapheneos.backup.ui.choose.data.model

internal data class MessagesSelection(
    val sms: Boolean = true,
    val attachments: Boolean = true,
    val calls: Boolean = true,
) {
    // Attachments keep their own value while SMS is off.
    fun includesAttachments(): Boolean {
        return sms && attachments
    }

    fun isEmpty(): Boolean {
        return !sms && !calls
    }
}

internal fun MessagesSelection.orEverything(): MessagesSelection {
    return when {
        isEmpty() -> MessagesSelection()
        else -> this
    }
}
