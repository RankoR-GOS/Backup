package app.grapheneos.backup.ui.choose.screen

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.FULL_INVENTORY_BYTES
import app.grapheneos.backup.ui.choose.data.everyCategoryButMessages
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.messagesInventory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.MessagesSelection
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.MessagesCallsIncluded
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import kotlin.test.Test
import kotlin.test.assertEquals

internal class ChooseReducerImplMessagesTest {
    private val reducer = ChooseReducerImpl()

    @Test
    fun onInventoryChange_callsOff_summarizesSmsOnly() {
        val state =
            countedWith(selection = DataSelection(messages = MessagesSelection(calls = false)))

        assertEquals(expected = smsOnlySummary, actual = state.messagesSummary())
    }

    @Test
    fun onInventoryChange_smsOff_summarizesCallsOnly() {
        val state =
            countedWith(selection = DataSelection(messages = MessagesSelection(sms = false)))

        assertEquals(
            expected = CategorySummary.MessagesCalls(
                smsCount = 4_812,
                callCount = 1_240,
                included = MessagesCallsIncluded.CALLS,
                sizeBytes = messagesInventory.callBytes,
            ),
            actual = state.messagesSummary(),
        )
    }

    @Test
    fun onInventoryChange_attachmentsOff_leavesTheirSizeOutOfStorage() {
        val state = countedWith(
            selection = DataSelection(messages = MessagesSelection(attachments = false)),
        )

        assertEquals(
            expected = StorageSelection.Selected(
                bytes = FULL_INVENTORY_BYTES - messagesInventory.attachmentBytes,
                freeSpaceFraction = null,
            ),
            actual = state.storage.selection,
        )
    }

    @Test
    fun onInventoryChange_categoryOffWithCallsOff_keepsSmsOnlySummary() {
        val state = countedWith(
            selection = DataSelection(
                checkedCategories = everyCategoryButMessages,
                messages = MessagesSelection(calls = false),
            ),
        )

        assertEquals(expected = smsOnlySummary, actual = state.messagesSummary())
    }

    @Test
    fun onInventoryChange_everyPartOff_summarizesEveryPart() {
        val state = countedWith(
            selection = DataSelection(
                checkedCategories = everyCategoryButMessages,
                messages = MessagesSelection(sms = false, calls = false),
            ),
        )

        assertEquals(
            expected = CategorySummary.MessagesCalls(
                smsCount = 4_812,
                callCount = 1_240,
                included = MessagesCallsIncluded.SMS_AND_CALLS,
                sizeBytes = messagesInventory.sizeBytes,
            ),
            actual = state.messagesSummary(),
        )
    }

    private fun countedWith(selection: DataSelection): ChooseUiState {
        return reducer.onInventoryChange(
            state = reducer.initialState(),
            counted = fullInventory,
            selection = selection,
        )
    }

    private fun ChooseUiState.messagesSummary(): CategorySummary? {
        val row = categories.first { row -> row.category == DataCategory.MESSAGES_CALLS }

        return row.summary
    }

    private companion object {
        val smsOnlySummary = CategorySummary.MessagesCalls(
            smsCount = 4_812,
            callCount = 1_240,
            included = MessagesCallsIncluded.SMS,
            sizeBytes = messagesInventory.smsBytes + messagesInventory.attachmentBytes,
        )
    }
}
