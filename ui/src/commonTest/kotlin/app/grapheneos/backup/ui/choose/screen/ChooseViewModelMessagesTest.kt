package app.grapheneos.backup.ui.choose.screen

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.messagesInventory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.MessagesSelection
import app.grapheneos.backup.ui.choose.data.selectionUpdates
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.MessagesCallsIncluded
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class ChooseViewModelMessagesTest {
    @Test
    fun messagesSelection_callsOff_summarizesSmsOnly(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val selection = selectionUpdates()
            val viewModel = createChooseViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
                selectionRepository = selectionRepositoryOf(selection = selection),
            )

            inventory.send(fullInventory)
            selection.send(DataSelection(messages = MessagesSelection(calls = false)))
            runCurrent()

            assertEquals(expected = smsOnlySummary, actual = viewModel.messagesSummary())
        }
    }

    private fun ChooseViewModel.messagesSummary(): CategorySummary? {
        val row = uiState.value.categories.first { row ->
            row.category == DataCategory.MESSAGES_CALLS
        }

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
