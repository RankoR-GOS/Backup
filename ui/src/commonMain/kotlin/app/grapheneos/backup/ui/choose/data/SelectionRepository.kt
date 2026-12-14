package app.grapheneos.backup.ui.choose.data

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.data.model.MessagesSelection
import app.grapheneos.backup.ui.choose.data.model.orEverything
import app.grapheneos.backup.ui.connect.navigation.ConnectionId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal interface SelectionRepository {
    fun observeSelection(connectionId: ConnectionId): Flow<DataSelection>

    fun setCategoryChecked(connectionId: ConnectionId, category: DataCategory, checked: Boolean)

    // Switches the category on, or off once nothing in it is left.
    fun setMessagesPartChecked(connectionId: ConnectionId, part: MessagesPart, checked: Boolean)

    // A category screen calls this when it opens; resetting at once would flip its switches back.
    fun resetEmptySelections(connectionId: ConnectionId)

    fun clearSelection(connectionId: ConnectionId)
}

internal class SelectionRepositoryImpl : SelectionRepository {
    private val selections = MutableStateFlow<Map<ConnectionId, DataSelection>>(value = emptyMap())

    override fun observeSelection(connectionId: ConnectionId): Flow<DataSelection> {
        return selections
            .map { current -> current.selectionOf(connectionId = connectionId) }
            .distinctUntilChanged()
    }

    override fun setCategoryChecked(
        connectionId: ConnectionId,
        category: DataCategory,
        checked: Boolean,
    ) {
        updateSelection(connectionId = connectionId) { current ->
            val switchesMessagesOn = checked && category == DataCategory.MESSAGES_CALLS
            val messages = when {
                switchesMessagesOn -> current.messages.orEverything()
                else -> current.messages
            }

            current.copy(
                checkedCategories = current.checkedCategories.with(
                    category = category,
                    checked = checked,
                ),
                messages = messages,
            )
        }
    }

    override fun setMessagesPartChecked(
        connectionId: ConnectionId,
        part: MessagesPart,
        checked: Boolean,
    ) {
        updateSelection(connectionId = connectionId) { current ->
            val messages = current.messages.with(part = part, checked = checked)

            current.copy(
                checkedCategories = current.checkedCategories.with(
                    category = DataCategory.MESSAGES_CALLS,
                    checked = !messages.isEmpty(),
                ),
                messages = messages,
            )
        }
    }

    override fun resetEmptySelections(connectionId: ConnectionId) {
        updateSelection(connectionId = connectionId) { current ->
            current.copy(messages = current.messages.orEverything())
        }
    }

    override fun clearSelection(connectionId: ConnectionId) {
        selections.update { current -> current - connectionId }
    }

    private fun updateSelection(
        connectionId: ConnectionId,
        change: (DataSelection) -> DataSelection,
    ) {
        selections.update { current ->
            val selection = change(current.selectionOf(connectionId = connectionId))

            current + (connectionId to selection)
        }
    }
}

private fun Map<ConnectionId, DataSelection>.selectionOf(
    connectionId: ConnectionId,
): DataSelection {
    return get(connectionId) ?: DataSelection()
}

private fun Set<DataCategory>.with(category: DataCategory, checked: Boolean): Set<DataCategory> {
    return when {
        checked -> this + category
        else -> this - category
    }
}

private fun MessagesSelection.with(part: MessagesPart, checked: Boolean): MessagesSelection {
    return when (part) {
        MessagesPart.SMS -> copy(sms = checked)
        MessagesPart.ATTACHMENTS -> copy(attachments = checked)
        MessagesPart.CALLS -> copy(calls = checked)
    }
}
