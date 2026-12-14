package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.ui.test.ComposeUiTest
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsCounts
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsEffect
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsUiState
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.compactLayout
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow

internal val everyPartCounting = MessagesCallsUiState(
    smsChecked = true,
    attachmentsChecked = true,
    attachmentsEnabled = true,
    callsChecked = true,
    counts = null,
)

internal val everyPartCounted = everyPartCounting.copy(
    counts = MessagesCallsCounts(
        smsCount = 4_812,
        callCount = 1_240,
        attachmentBytes = 1_100_000_000,
    ),
)

internal val smsOff = everyPartCounted.copy(
    smsChecked = false,
    attachmentsChecked = false,
    attachmentsEnabled = false,
)

internal fun createMessagesCallsScreenModel(
    initialUiState: MessagesCallsUiState,
    effects: Flow<MessagesCallsEffect> = emptyFlow(),
): MessagesCallsScreenModel {
    val screenModel = mockk<MessagesCallsScreenModel>(relaxed = true)

    every { screenModel.uiState } returns MutableStateFlow(value = initialUiState)
    every { screenModel.effects } returns effects

    return screenModel
}

internal fun ComposeUiTest.setMessagesCallsScreen(
    screenModel: MessagesCallsScreenModel,
    layout: WindowLayout = compactLayout,
    onBackClick: () -> Unit = {},
    onPhoneDisconnect: () -> Unit = {},
) {
    setContent {
        DeviceTheme {
            MessagesCallsScreen(
                screenModel = screenModel,
                layout = layout,
                onBackClick = onBackClick,
                onPhoneDisconnect = onPhoneDisconnect,
            )
        }
    }
}
