package app.grapheneos.backup.ui.choose.screen

import androidx.compose.ui.test.ComposeUiTest
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.CategoryUiModel
import app.grapheneos.backup.ui.choose.screen.model.ChooseEffect
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.MessagesCallsIncluded
import app.grapheneos.backup.ui.choose.screen.model.StorageSelection
import app.grapheneos.backup.ui.choose.screen.model.StorageUiModel
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.compactLayout
import io.mockk.every
import io.mockk.mockk
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow

internal val everyCategoryCounting = ChooseUiState.Choosing(
    categories = DataCategory.entries
        .map { category -> CategoryUiModel(category = category, checked = true) }
        .toPersistentList(),
    storage = StorageUiModel(
        selection = StorageSelection.Counting,
        freeBytes = null,
    ),
    canStart = true,
)

internal val everyCategoryOff = ChooseUiState.Choosing(
    categories = DataCategory.entries
        .map { category -> CategoryUiModel(category = category, checked = false) }
        .toPersistentList(),
    storage = StorageUiModel(
        selection = StorageSelection.Empty,
        freeBytes = null,
    ),
    canStart = false,
)

internal val everyCategoryCounted = ChooseUiState.Choosing(
    categories = persistentListOf(
        CategoryUiModel(
            category = DataCategory.CONTACTS,
            checked = true,
            summary = CategorySummary.Contacts(
                count = 312,
                accounts = persistentListOf("Google", "phone"),
                sizeBytes = 40_000_000,
            ),
        ),
        CategoryUiModel(
            category = DataCategory.MESSAGES_CALLS,
            checked = true,
            summary = CategorySummary.MessagesCalls(
                smsCount = 4_812,
                callCount = 1_240,
                included = MessagesCallsIncluded.SMS_AND_CALLS,
                sizeBytes = 560_000_000,
            ),
        ),
        CategoryUiModel(
            category = DataCategory.APPS,
            checked = true,
            summary = CategorySummary.Apps(
                count = 47,
                withDataCount = 32,
                sizeBytes = 2_100_000_000,
            ),
        ),
        CategoryUiModel(
            category = DataCategory.PHOTOS,
            checked = true,
            summary = CategorySummary.Photos(
                count = 8_412,
                sizeBytes = 23_400_000_000,
            ),
        ),
        CategoryUiModel(
            category = DataCategory.FILES,
            checked = true,
            summary = CategorySummary.Files(
                sizeBytes = 1_800_000_000,
            ),
        ),
        CategoryUiModel(
            category = DataCategory.SETTINGS,
            checked = true,
            summary = CategorySummary.Settings(
                groupCount = 2,
                sizeBytes = 1_000_000,
            ),
        ),
    ),
    storage = StorageUiModel(
        selection = StorageSelection.Selected(
            bytes = 27_900_000_000,
            freeSpaceFraction = 0.3f,
        ),
        freeBytes = 98_000_000_000,
    ),
    canStart = true,
)

internal fun createChooseScreenModel(
    initialUiState: ChooseUiState,
    effects: Flow<ChooseEffect> = emptyFlow(),
): ChooseScreenModel {
    val screenModel = mockk<ChooseScreenModel>(relaxed = true)

    every { screenModel.uiState } returns MutableStateFlow(value = initialUiState)
    every { screenModel.effects } returns effects

    return screenModel
}

internal fun ComposeUiTest.setChooseScreen(
    screenModel: ChooseScreenModel,
    layout: WindowLayout = compactLayout,
    onCategoryClick: (DataCategory) -> Unit = {},
    onStartTransfer: () -> Unit = {},
    onPhoneDisconnect: () -> Unit = {},
) {
    setContent {
        DeviceTheme {
            ChooseScreen(
                screenModel = screenModel,
                layout = layout,
                onCategoryClick = onCategoryClick,
                onStartTransfer = onStartTransfer,
                onPhoneDisconnect = onPhoneDisconnect,
            )
        }
    }
}
