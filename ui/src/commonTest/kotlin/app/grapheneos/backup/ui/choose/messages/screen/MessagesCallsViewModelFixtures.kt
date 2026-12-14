package app.grapheneos.backup.ui.choose.messages.screen

import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.spy
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.receiveAsFlow

internal fun createMessagesCallsViewModel(
    dispatcher: CoroutineDispatcher,
    inventory: ReceiveChannel<List<CategoryInventory>> = inventoryUpdates(),
    selectionRepository: SelectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl()),
): MessagesCallsViewModel {
    val inventorySource = mock<InventorySource> {
        every { observeInventory() } returns inventory.receiveAsFlow()
    }

    return MessagesCallsViewModel(
        connectionId = sampleConnectionId,
        inventorySource = inventorySource,
        selectionRepository = selectionRepository,
        reducer = MessagesCallsReducerImpl(),
        mainDispatcher = dispatcher,
    )
}
