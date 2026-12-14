package app.grapheneos.backup.ui.choose.messages.screen

import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.ui.choose.data.model.MessagesSelection
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsCounts
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsUiState

internal interface MessagesCallsReducer {
    fun initialState(): MessagesCallsUiState

    fun onSelectionChange(
        state: MessagesCallsUiState,
        selection: MessagesSelection,
    ): MessagesCallsUiState

    /** [counted] leaves out the categories still being counted. */
    fun onInventoryChange(
        state: MessagesCallsUiState,
        counted: List<CategoryInventory>,
    ): MessagesCallsUiState
}

internal class MessagesCallsReducerImpl : MessagesCallsReducer {
    override fun initialState(): MessagesCallsUiState {
        return messagesCallsUiStateOf(selection = MessagesSelection(), counts = null)
    }

    override fun onSelectionChange(
        state: MessagesCallsUiState,
        selection: MessagesSelection,
    ): MessagesCallsUiState {
        return messagesCallsUiStateOf(selection = selection, counts = state.counts)
    }

    override fun onInventoryChange(
        state: MessagesCallsUiState,
        counted: List<CategoryInventory>,
    ): MessagesCallsUiState {
        return state.copy(counts = messagesCountsOf(counted = counted))
    }
}

private fun messagesCallsUiStateOf(
    selection: MessagesSelection,
    counts: MessagesCallsCounts?,
): MessagesCallsUiState {
    return MessagesCallsUiState(
        smsChecked = selection.sms,
        attachmentsChecked = selection.includesAttachments(),
        attachmentsEnabled = selection.sms,
        callsChecked = selection.calls,
        counts = counts,
    )
}

private fun messagesCountsOf(counted: List<CategoryInventory>): MessagesCallsCounts? {
    return counted
        .filterIsInstance<CategoryInventory.MessagesCalls>()
        .firstOrNull()
        ?.let { messages ->
            MessagesCallsCounts(
                smsCount = messages.smsCount,
                callCount = messages.callCount,
                attachmentBytes = messages.attachmentBytes,
            )
        }
}
