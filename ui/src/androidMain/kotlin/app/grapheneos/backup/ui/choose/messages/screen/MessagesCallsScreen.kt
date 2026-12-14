package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsCounts
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsEffect
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsUiState
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.core.PreviewDeviceSizes
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.currentWindowLayout

@Composable
internal fun MessagesCallsScreen(
    screenModel: MessagesCallsScreenModel,
    layout: WindowLayout,
    onBackClick: () -> Unit,
    onPhoneDisconnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by screenModel.uiState.collectAsStateWithLifecycle()
    val currentOnPhoneDisconnect by rememberUpdatedState(
        newValue = onPhoneDisconnect,
    )

    LaunchedEffect(
        key1 = screenModel,
    ) {
        screenModel.effects.collect { effect ->
            when (effect) {
                MessagesCallsEffect.PhoneDisconnected -> currentOnPhoneDisconnect()
            }
        }
    }

    MessagesCallsContent(
        state = uiState,
        layout = layout,
        onBackClick = onBackClick,
        onSmsCheckedChange = screenModel::onSmsCheckedChange,
        onAttachmentsCheckedChange = screenModel::onAttachmentsCheckedChange,
        onCallsCheckedChange = screenModel::onCallsCheckedChange,
        modifier = modifier,
    )
}

@PreviewDeviceSizes
@Composable
private fun MessagesCallsScreenSizesPreview() {
    DeviceTheme {
        MessagesCallsContent(
            state = MessagesCallsUiState(
                smsChecked = true,
                attachmentsChecked = true,
                attachmentsEnabled = true,
                callsChecked = true,
                counts = MessagesCallsCounts(
                    smsCount = 4_812,
                    callCount = 1_240,
                    attachmentBytes = 1_100_000_000,
                ),
            ),
            layout = currentWindowLayout(),
            onBackClick = {},
            onSmsCheckedChange = {},
            onAttachmentsCheckedChange = {},
            onCallsCheckedChange = {},
        )
    }
}
