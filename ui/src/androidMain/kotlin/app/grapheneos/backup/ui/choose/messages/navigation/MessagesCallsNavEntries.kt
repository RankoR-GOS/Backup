package app.grapheneos.backup.ui.choose.messages.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.choose.messages.screen.MessagesCallsScreen
import app.grapheneos.backup.ui.choose.messages.screen.MessagesCallsViewModel
import app.grapheneos.backup.ui.choose.navigation.ChooseDataNavKey
import app.grapheneos.backup.ui.connect.navigation.newConnectPhoneNavKey
import app.grapheneos.backup.ui.navigation.LocalNavigator
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<NavKey>.messagesCallsEntries() {
    entry<MessagesCallsNavKey> { key ->
        val navigator = LocalNavigator.current

        MessagesCallsScreen(
            screenModel = koinViewModel<MessagesCallsViewModel>(
                parameters = { parametersOf(key.connectionId) },
            ),
            layout = currentWindowLayout(),
            onBackClick = navigator::back,
            onPhoneDisconnect = {
                // Only the top screen navigates: the effect can arrive just after Back.
                if (navigator.backStack.lastOrNull() == key) {
                    // Choose belongs to the lost connection too, so Connect replaces both.
                    navigator.replaceFrom(
                        from = ChooseDataNavKey(connectionId = key.connectionId),
                        destination = newConnectPhoneNavKey(),
                    )
                }
            },
        )
    }
}
