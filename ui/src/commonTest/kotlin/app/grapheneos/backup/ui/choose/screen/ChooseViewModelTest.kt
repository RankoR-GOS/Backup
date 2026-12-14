package app.grapheneos.backup.ui.choose.screen

import androidx.lifecycle.ViewModelStore
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.FULL_INVENTORY_BYTES
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.data.contactsInventory
import app.grapheneos.backup.ui.choose.data.fullInventory
import app.grapheneos.backup.ui.choose.data.inventoryUpdates
import app.grapheneos.backup.ui.choose.data.photosInventory
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.CategoryUiModel
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.MessagesCallsIncluded
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import app.grapheneos.backup.ui.testutil.createViewModel
import app.grapheneos.backup.ui.testutil.runViewModelTest
import dev.mokkery.spy
import dev.mokkery.verify
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runCurrent

internal class ChooseViewModelTest {
    @Test
    fun uiState_initial_switchesOnEveryCategory(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createChooseViewModel(dispatcher = dispatcher)

            runCurrent()

            assertEquals(
                expected = DataCategory.entries.map { category ->
                    CategoryUiModel(category = category, checked = true)
                },
                actual = viewModel.uiState.value.categories,
            )
        }
    }

    @Test
    fun uiState_initial_showsCounting(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createChooseViewModel(dispatcher = dispatcher)

            runCurrent()

            assertEquals(
                expected = StorageSelection.Counting,
                actual = viewModel.uiState.value.storage.selection,
            )
        }
    }

    @Test
    fun inventory_oneCategoryCounted_fillsItsSummary(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(listOf(contactsInventory))
            runCurrent()

            assertEquals(
                expected = listOf(
                    CategorySummary.Contacts(
                        count = 312,
                        accounts = persistentListOf("Google", "phone"),
                        sizeBytes = 1_000,
                    ),
                    null,
                    null,
                    null,
                    null,
                    null,
                ),
                actual = viewModel.uiState.value.categories.map(CategoryUiModel::summary),
            )
        }
    }

    @Test
    fun inventory_everyCategoryCounted_summarizesEachCategory(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(fullInventory)
            runCurrent()

            assertEquals(
                expected = listOf(
                    CategorySummary.Contacts(
                        count = 312,
                        accounts = persistentListOf("Google", "phone"),
                        sizeBytes = 1_000,
                    ),
                    CategorySummary.MessagesCalls(
                        smsCount = 4_812,
                        callCount = 1_240,
                        included = MessagesCallsIncluded.SMS_AND_CALLS,
                        sizeBytes = 2_000,
                    ),
                    CategorySummary.Apps(count = 3, withDataCount = 2, sizeBytes = 3_000),
                    CategorySummary.Photos(count = 8_412, sizeBytes = 4_000),
                    CategorySummary.Files(sizeBytes = 5_000),
                    CategorySummary.Settings(groupCount = 2, sizeBytes = 1_000),
                ),
                actual = viewModel.uiState.value.categories.map(CategoryUiModel::summary),
            )
        }
    }

    @Test
    fun inventory_everyCategoryCounted_selectsTheirTotalSize(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(fullInventory)
            runCurrent()

            assertEquals(
                expected = StorageSelection.Selected(
                    bytes = FULL_INVENTORY_BYTES,
                    freeSpaceFraction = null,
                ),
                actual = viewModel.uiState.value.storage.selection,
            )
        }
    }

    @Test
    fun selection_categoryOff_leavesItsSizeOut(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(fullInventory)
            viewModel.onCategoryCheckedChange(category = DataCategory.PHOTOS, checked = false)
            runCurrent()

            assertEquals(
                expected = StorageSelection.Selected(
                    bytes = FULL_INVENTORY_BYTES - photosInventory.sizeBytes,
                    freeSpaceFraction = null,
                ),
                actual = viewModel.uiState.value.storage.selection,
            )
        }
    }

    @Test
    fun selection_countingCategoryOff_selectsCountedSize(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(fullInventory - photosInventory)
            viewModel.onCategoryCheckedChange(category = DataCategory.PHOTOS, checked = false)
            runCurrent()

            assertEquals(
                expected = StorageSelection.Selected(
                    bytes = FULL_INVENTORY_BYTES - photosInventory.sizeBytes,
                    freeSpaceFraction = null,
                ),
                actual = viewModel.uiState.value.storage.selection,
            )
        }
    }

    @Test
    fun selection_categoryOff_keepsItsSummary(): TestResult {
        return runViewModelTest { dispatcher ->
            val inventory = inventoryUpdates()
            val viewModel = createChooseViewModel(dispatcher = dispatcher, inventory = inventory)

            inventory.send(fullInventory)
            viewModel.onCategoryCheckedChange(category = DataCategory.FILES, checked = false)
            runCurrent()

            assertEquals(
                expected = CategoryUiModel(
                    category = DataCategory.FILES,
                    checked = false,
                    summary = CategorySummary.Files(sizeBytes = 5_000),
                ),
                actual = viewModel.uiState.value.categories.first { row ->
                    row.category == DataCategory.FILES
                },
            )
        }
    }

    @Test
    fun selection_everyCategoryOff_selectsNothing(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createChooseViewModel(dispatcher = dispatcher)

            viewModel.switchOffEveryCategory()
            runCurrent()

            assertEquals(
                expected = StorageSelection.Empty,
                actual = viewModel.uiState.value.storage.selection,
            )
        }
    }

    @Test
    fun selection_everyCategoryOff_cannotStart(): TestResult {
        return runViewModelTest { dispatcher ->
            val viewModel = createChooseViewModel(dispatcher = dispatcher)

            viewModel.switchOffEveryCategory()
            runCurrent()

            val state = assertIs<ChooseUiState.Choosing>(value = viewModel.uiState.value)

            assertFalse(actual = state.canStart)
        }
    }

    @Test
    fun categoryCheckedChange_off_unchecksCategory(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            val viewModel = createChooseViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )

            viewModel.onCategoryCheckedChange(category = DataCategory.PHOTOS, checked = false)

            verify {
                selectionRepository.setCategoryChecked(
                    connectionId = sampleConnectionId,
                    category = DataCategory.PHOTOS,
                    checked = false,
                )
            }
        }
    }

    @Test
    fun categoryCheckedChange_on_checksCategory(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            val viewModel = createChooseViewModel(
                dispatcher = dispatcher,
                selectionRepository = selectionRepository,
            )

            viewModel.onCategoryCheckedChange(category = DataCategory.APPS, checked = true)

            verify {
                selectionRepository.setCategoryChecked(
                    connectionId = sampleConnectionId,
                    category = DataCategory.APPS,
                    checked = true,
                )
            }
        }
    }

    @Test
    fun onCleared_summaryLeft_clearsSelection(): TestResult {
        return runViewModelTest { dispatcher ->
            val selectionRepository = spy<SelectionRepository>(SelectionRepositoryImpl())
            val store = ViewModelStore()

            store.createViewModel {
                createChooseViewModel(
                    dispatcher = dispatcher,
                    selectionRepository = selectionRepository,
                )
            }

            store.clear()

            verify { selectionRepository.clearSelection(connectionId = sampleConnectionId) }
        }
    }
}
