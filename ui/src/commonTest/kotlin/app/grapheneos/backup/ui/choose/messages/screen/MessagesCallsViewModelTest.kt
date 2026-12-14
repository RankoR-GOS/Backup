package app.grapheneos.backup.ui.choose.messages.screen

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsCounts
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsEffect
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class MessagesCallsViewModelTest {
    @Test
    fun init_everyPartOff_checksEveryPartAgain(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = SelectionRepositoryImpl()
            selectionRepository.switchOffEveryPart()

            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )
            runCurrent()

            assertEquals(expected = everyPartChecked, actual = viewModel.uiState.value)
        }
    }

    @Test
    fun init_categoryOff_showsRememberedSelection(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = SelectionRepositoryImpl()
            selectionRepository.setMessagesPartChecked(
                connectionId = sampleConnectionId,
                part = MessagesPart.CALLS,
                checked = false,
            )
            selectionRepository.setCategoryChecked(
                connectionId = sampleConnectionId,
                category = DataCategory.MESSAGES_CALLS,
                checked = false,
            )

            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )
            runCurrent()

            assertEquals(
                expected = everyPartChecked.copy(callsChecked = false),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun inventory_messagesCounted_fillsCounts(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
            )

            inventory.send(fullInventory)
            runCurrent()

            assertEquals(
                expected = MessagesCallsCounts(
                    smsCount = 4_812,
                    callCount = 1_240,
                    attachmentBytes = 1_000,
                ),
                actual = viewModel.uiState.value.counts,
            )
        }
    }

    @Test
    fun inventory_phoneDisconnected_sendsPhoneDisconnected(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                inventory = inventory,
            )

            inventory.close(cause = PhoneDisconnectedException())

            viewModel.effects.test {
                assertEquals(
                    expected = MessagesCallsEffect.PhoneDisconnected,
                    actual = awaitItem(),
                )
            }
        }
    }

    private fun SelectionRepository.switchOffEveryPart() {
        MessagesPart.entries.forEach { part ->
            setMessagesPartChecked(connectionId = sampleConnectionId, part = part, checked = false)
        }
    }

    private companion object {
        val everyPartChecked = MessagesCallsUiState(
            smsChecked = true,
            attachmentsChecked = true,
            attachmentsEnabled = true,
            callsChecked = true,
            counts = null,
        )
    }
}
