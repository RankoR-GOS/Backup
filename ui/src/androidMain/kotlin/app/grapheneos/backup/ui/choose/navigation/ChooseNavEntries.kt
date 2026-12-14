package app.grapheneos.backup.ui.choose.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.choose.screen.ChooseScreen
import app.grapheneos.backup.ui.choose.screen.ChooseViewModel
import app.grapheneos.backup.ui.connect.navigation.newConnectPhoneNavKey
import app.grapheneos.backup.ui.navigation.LocalNavigator
import app.grapheneos.backup.ui.navigation.currentWindowLayout
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<NavKey>.chooseEntries() {
    entry<ChooseDataNavKey> { key ->
        val navigator = LocalNavigator.current

        // The transfer and the no-space problem don't exist yet.
        ChooseScreen(
            screenModel = koinViewModel<ChooseViewModel>(
                parameters = { parametersOf(key.connectionId) },
            ),
            layout = currentWindowLayout(),
            onCategoryClick = { category ->
                val destination = category.navKey(connectionId = key.connectionId)

                if (destination != null) {
                    navigator.push(destination = destination)
                }
            },
            onStartTransfer = {},
            onPhoneDisconnect = {
                // Only the top screen navigates: the effect can arrive just after Back.
                if (navigator.backStack.lastOrNull() == key) {
                    navigator.replaceTop(destination = newConnectPhoneNavKey())
                }
            },
        )
    }
}
