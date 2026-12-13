package app.grapheneos.backup.ui.choose.data

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.data.model.MessagesSelection
import app.grapheneos.backup.ui.choose.data.model.orEverything
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal interface SelectionRepository {
    fun observeSelection(): Flow<DataSelection>

    fun setCategoryChecked(category: DataCategory, checked: Boolean)

    // Switches the category on, or off once nothing in it is left.
    fun setMessagesPartChecked(part: MessagesPart, checked: Boolean)

    // A category screen calls this when it opens; resetting at once would flip its switches back.
    fun resetEmptySelections()
}

internal class SelectionRepositoryImpl : SelectionRepository {
    private val selection = MutableStateFlow(DataSelection())

    override fun observeSelection(): Flow<DataSelection> {
        return selection.asStateFlow()
    }

    override fun setCategoryChecked(category: DataCategory, checked: Boolean) {
        selection.update { current ->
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

    override fun setMessagesPartChecked(part: MessagesPart, checked: Boolean) {
        selection.update { current ->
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

    override fun resetEmptySelections() {
        selection.update { current ->
            current.copy(messages = current.messages.orEverything())
        }
    }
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
