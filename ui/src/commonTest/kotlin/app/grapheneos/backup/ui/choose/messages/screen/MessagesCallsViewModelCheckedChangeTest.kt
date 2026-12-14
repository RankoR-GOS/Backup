package app.grapheneos.backup.ui.choose.messages.screen

import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsUiState
import app.grapheneos.backup.ui.testutil.runViewModelTest
import dev.mokkery.spy
import dev.mokkery.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class MessagesCallsViewModelCheckedChangeTest {
    @Test
    fun smsCheckedChange_off_unchecksAndDisablesAttachments(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createMessagesCallsViewModel(dispatcher = dispatcher)

            viewModel.onSmsCheckedChange(checked = false)
            runCurrent()

            assertEquals(
                expected = MessagesCallsUiState(
                    smsChecked = false,
                    attachmentsChecked = false,
                    attachmentsEnabled = false,
                    callsChecked = true,
                    counts = null,
                ),
                actual = viewModel.uiState.value,
            )
        }
    }

    @Test
    fun smsCheckedChange_onAfterAttachmentsOff_keepsAttachmentsOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createMessagesCallsViewModel(dispatcher = dispatcher)

            viewModel.onAttachmentsCheckedChange(checked = false)
            viewModel.onSmsCheckedChange(checked = false)
            viewModel.onSmsCheckedChange(checked = true)
            runCurrent()

            assertFalse(actual = viewModel.uiState.value.attachmentsChecked)
        }
    }

    @Test
    fun smsCheckedChange_onAgain_checksAttachmentsAgain(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createMessagesCallsViewModel(dispatcher = dispatcher)

            viewModel.onSmsCheckedChange(checked = false)
            viewModel.onSmsCheckedChange(checked = true)
            runCurrent()

            assertTrue(actual = viewModel.uiState.value.attachmentsChecked)
        }
    }

    @Test
    fun smsCheckedChange_off_switchesSmsOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )

            viewModel.onSmsCheckedChange(checked = false)

            verify {
                selectionRepository.setMessagesPartChecked(
                    connectionId = sampleConnectionId,
                    part = MessagesPart.SMS,
                    checked = false,
                )
            }
        }
    }

    @Test
    fun attachmentsCheckedChange_off_switchesAttachmentsOff(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )

            viewModel.onAttachmentsCheckedChange(checked = false)

            verify {
                selectionRepository.setMessagesPartChecked(
                    connectionId = sampleConnectionId,
                    part = MessagesPart.ATTACHMENTS,
                    checked = false,
                )
            }
        }
    }

    @Test
    fun callsCheckedChange_on_switchesCallsOn(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            val viewModel = createMessagesCallsViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )

            viewModel.onCallsCheckedChange(checked = true)

            verify {
                selectionRepository.setMessagesPartChecked(
                    connectionId = sampleConnectionId,
                    part = MessagesPart.CALLS,
                    checked = true,
                )
            }
        }
    }
}
