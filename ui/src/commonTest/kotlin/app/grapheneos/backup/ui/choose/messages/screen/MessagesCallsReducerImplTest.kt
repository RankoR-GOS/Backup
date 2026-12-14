package app.grapheneos.backup.ui.choose.messages.screen

import app.grapheneos.backup.ui.choose.data.contactsInventory
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.model.MessagesSelection
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsCounts
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

internal class MessagesCallsReducerImplTest {
    private val reducer = MessagesCallsReducerImpl()

    @Test
    fun initialState_beforeCounting_checksEveryPart() {
        assertEquals(expected = everyPartChecked, actual = reducer.initialState())
    }

    @Test
    fun onSelectionChange_smsOff_unchecksAndDisablesAttachments() {
        val state = reducer.onSelectionChange(
            state = reducer.initialState(),
            selection = MessagesSelection(sms = false),
        )

        assertEquals(
            expected = everyPartChecked.copy(
                smsChecked = false,
                attachmentsChecked = false,
                attachmentsEnabled = false,
            ),
            actual = state,
        )
    }

    @Test
    fun onSelectionChange_attachmentsOff_keepsAttachmentsEnabled() {
        val state = reducer.onSelectionChange(
            state = reducer.initialState(),
            selection = MessagesSelection(attachments = false),
        )

        assertEquals(
            expected = everyPartChecked.copy(attachmentsChecked = false),
            actual = state,
        )
    }

    @Test
    fun onSelectionChange_everyPartOff_unchecksEveryPart() {
        val state = reducer.onSelectionChange(
            state = reducer.initialState(),
            selection = MessagesSelection(sms = false, calls = false),
        )

        assertEquals(
            expected = MessagesCallsUiState(
                smsChecked = false,
                attachmentsChecked = false,
                attachmentsEnabled = false,
                callsChecked = false,
                counts = null,
            ),
            actual = state,
        )
    }

    @Test
    fun onSelectionChange_afterCounted_keepsCounts() {
        val counted = reducer.onInventoryChange(
            state = reducer.initialState(),
            counted = fullInventory,
        )

        val state = reducer.onSelectionChange(
            state = counted,
            selection = MessagesSelection(sms = false),
        )

        assertEquals(expected = fullCounts, actual = state.counts)
    }

    @Test
    fun onInventoryChange_messagesCounted_fillsCounts() {
        val state = reducer.onInventoryChange(
            state = reducer.initialState(),
            counted = fullInventory,
        )

        assertEquals(expected = fullCounts, actual = state.counts)
    }

    @Test
    fun onInventoryChange_messagesNotCountedYet_keepsCounting() {
        val state = reducer.onInventoryChange(
            state = reducer.initialState(),
            counted = listOf(contactsInventory),
        )

        assertNull(actual = state.counts)
    }

    @Test
    fun onInventoryChange_afterSmsOff_keepsSmsOff() {
        val smsOff = reducer.onSelectionChange(
            state = reducer.initialState(),
            selection = MessagesSelection(sms = false),
        )

        val state = reducer.onInventoryChange(state = smsOff, counted = fullInventory)

        assertFalse(actual = state.smsChecked)
    }

    private companion object {
        val everyPartChecked = MessagesCallsUiState(
            smsChecked = true,
            attachmentsChecked = true,
            attachmentsEnabled = true,
            callsChecked = true,
            counts = null,
        )

        val fullCounts = MessagesCallsCounts(
            smsCount = 4_812,
            callCount = 1_240,
            attachmentBytes = 1_000,
        )
    }
}
