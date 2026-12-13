package app.grapheneos.backup.ui.choose.screen

import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.source.d2d.data.model.Folder
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.MessagesSelection
import app.grapheneos.backup.ui.choose.data.model.orEverything
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.CategoryUiModel
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.MessagesCallsIncluded
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import app.grapheneos.backup.ui.choose.screen.model.StorageUiModel
import kotlinx.collections.immutable.toPersistentList

internal interface ChooseReducer {
    fun initialState(): ChooseUiState

    /** [counted] leaves out the categories still being counted. */
    fun onInventoryChange(
        state: ChooseUiState,
        counted: List<CategoryInventory>,
        selection: DataSelection,
    ): ChooseUiState

    fun onFreeSpaceChange(
        state: ChooseUiState,
        freeBytes: Long,
    ): ChooseUiState

    fun onPhoneDisconnected(state: ChooseUiState): ChooseUiState.Disconnected
}

internal class ChooseReducerImpl : ChooseReducer {
    override fun initialState(): ChooseUiState {
        return choosingOf(
            categories = categoriesOf(counted = emptyList(), selection = DataSelection()),
            freeBytes = null,
        )
    }

    override fun onInventoryChange(
        state: ChooseUiState,
        counted: List<CategoryInventory>,
        selection: DataSelection,
    ): ChooseUiState {
        val categories = categoriesOf(counted = counted, selection = selection)

        return when (state) {
            is ChooseUiState.Choosing -> {
                choosingOf(
                    categories = categories,
                    freeBytes = state.storage.freeBytes,
                )
            }

            is ChooseUiState.Disconnected -> {
                state.copy(
                    categories = categories.toPersistentList(),
                    storage = storageOf(
                        categories = categories,
                        freeBytes = state.storage.freeBytes,
                    ),
                )
            }
        }
    }

    override fun onFreeSpaceChange(
        state: ChooseUiState,
        freeBytes: Long,
    ): ChooseUiState {
        val storage = storageOf(categories = state.categories, freeBytes = freeBytes)

        return when (state) {
            is ChooseUiState.Choosing -> state.copy(storage = storage)
            is ChooseUiState.Disconnected -> state.copy(storage = storage)
        }
    }

    override fun onPhoneDisconnected(state: ChooseUiState): ChooseUiState.Disconnected {
        return ChooseUiState.Disconnected(
            categories = state.categories,
            storage = state.storage,
        )
    }
}

private fun choosingOf(
    categories: List<CategoryUiModel>,
    freeBytes: Long?,
): ChooseUiState.Choosing {
    return ChooseUiState.Choosing(
        categories = categories.toPersistentList(),
        storage = storageOf(categories = categories, freeBytes = freeBytes),
        canStart = categories.any(CategoryUiModel::checked),
    )
}

private fun categoriesOf(
    counted: List<CategoryInventory>,
    selection: DataSelection,
): List<CategoryUiModel> {
    val summaries = counted.associate { inventory ->
        inventory.category to inventory.toSummary(selection = selection)
    }

    return DataCategory.entries.map { category ->
        CategoryUiModel(
            category = category,
            checked = category in selection.checkedCategories,
            summary = summaries[category],
        )
    }
}

private fun storageOf(
    categories: List<CategoryUiModel>,
    freeBytes: Long?,
): StorageUiModel {
    val switchedOn = categories.filter(CategoryUiModel::checked)
    val selectedBytes = switchedOn.sumOf { row -> row.summary?.sizeBytes ?: 0L }
    val counting = switchedOn.any { row -> row.summary == null }
    val selection = when {
        switchedOn.isEmpty() -> StorageSelection.Empty
        counting -> StorageSelection.Counting

        else -> {
            StorageSelection.Selected(
                bytes = selectedBytes,
                freeSpaceFraction = fractionOf(bytes = selectedBytes, freeBytes = freeBytes),
            )
        }
    }

    return StorageUiModel(
        selection = selection,
        freeBytes = freeBytes,
    )
}

private fun fractionOf(
    bytes: Long,
    freeBytes: Long?,
): Float? {
    return when {
        freeBytes == null -> null
        bytes <= 0L -> 0f
        bytes >= freeBytes -> 1f
        else -> bytes.toFloat() / freeBytes
    }
}

private fun CategoryInventory.toSummary(selection: DataSelection): CategorySummary {
    return when (this) {
        is CategoryInventory.Contacts -> {
            CategorySummary.Contacts(
                count = count,
                accounts = accounts.toPersistentList(),
                sizeBytes = sizeBytes,
            )
        }

        is CategoryInventory.MessagesCalls -> toSummary(selection = selection.messages)

        is CategoryInventory.Apps -> {
            CategorySummary.Apps(
                count = packageBytes.size,
                withDataCount = packageBytes.keys.count(withDataPackages::contains),
                sizeBytes = sizeBytes,
            )
        }

        is CategoryInventory.Photos -> {
            CategorySummary.Photos(
                count = folders.sumOf(Folder::itemCount),
                sizeBytes = sizeBytes,
            )
        }

        is CategoryInventory.Files -> CategorySummary.Files(sizeBytes = sizeBytes)

        is CategoryInventory.Settings -> {
            CategorySummary.Settings(
                groupCount = groupBytes.size,
                sizeBytes = sizeBytes,
            )
        }
    }
}

// An emptied selection resets only when its screen opens again; the summary shows it reset already.
private fun CategoryInventory.MessagesCalls.toSummary(
    selection: MessagesSelection,
): CategorySummary.MessagesCalls {
    val shown = selection.orEverything()
    val selectedBytes = listOfNotNull(
        smsBytes.takeIf { shown.sms },
        attachmentBytes.takeIf { shown.includesAttachments() },
        callBytes.takeIf { shown.calls },
    ).sum()

    return CategorySummary.MessagesCalls(
        smsCount = smsCount,
        callCount = callCount,
        included = shown.included(),
        sizeBytes = selectedBytes,
    )
}

private fun MessagesSelection.included(): MessagesCallsIncluded {
    return when {
        !calls -> MessagesCallsIncluded.SMS
        !sms -> MessagesCallsIncluded.CALLS
        else -> MessagesCallsIncluded.SMS_AND_CALLS
    }
}
