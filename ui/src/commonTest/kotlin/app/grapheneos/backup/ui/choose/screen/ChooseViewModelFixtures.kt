package app.grapheneos.backup.ui.choose.screen

import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.FreeSpaceSource
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.freeSpaceReadings
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.spy
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope

internal fun createChooseViewModel(
    dispatcher: CoroutineDispatcher,
    inventory: ReceiveChannel<List<CategoryInventory>> = inventoryUpdates(),
    freeSpace: ReceiveChannel<Long> = freeSpaceReadings(),
    selectionRepository: SelectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl()),
): ChooseViewModel {
    val inventorySource = mock<InventorySource> {
        every { observeInventory() } returns inventory.receiveAsFlow()
    }
    val freeSpaceSource = mock<FreeSpaceSource> {
        every { observeFreeSpace() } returns freeSpace.receiveAsFlow()
    }

    return ChooseViewModel(
        connectionId = sampleConnectionId,
        inventorySource = inventorySource,
        freeSpaceSource = freeSpaceSource,
        selectionRepository = selectionRepository,
        reducer = ChooseReducerImpl(),
        mainDispatcher = dispatcher,
    )
}

internal fun selectionRepositoryOf(selection: ReceiveChannel<DataSelection>): SelectionRepository {
    return mock<SelectionRepository> {
        every { observeSelection(connectionId = sampleConnectionId) } returns
            selection.receiveAsFlow()
    }
}

internal fun ChooseViewModel.switchOffEveryCategory() {
    DataCategory.entries.forEach { category ->
        onCategoryCheckedChange(category = category, checked = false)
    }
}

internal fun TestScope.showScreen(
    viewModel: ChooseViewModel,
    dispatcher: CoroutineDispatcher,
): Job {
    return backgroundScope.launch(dispatcher) {
        viewModel.uiState.collect()
    }
}
