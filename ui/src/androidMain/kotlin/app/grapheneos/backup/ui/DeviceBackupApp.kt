package app.grapheneos.backup.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import app.grapheneos.backup.ui.choose.messages.navigation.messagesCallsEntries
import app.grapheneos.backup.ui.choose.navigation.chooseEntries
import app.grapheneos.backup.ui.connect.navigation.connectEntries
import app.grapheneos.backup.ui.core.DeviceTheme
import app.grapheneos.backup.ui.navigation.BackupNavHost
import app.grapheneos.backup.ui.start.navigation.deviceStartEntries

/**
 * The Android application, which opens on the Start screen. [onFinish] closes the app when a
 * screen finishes the flow; system Back on the first destination closes it without [onFinish].
 */
@Composable
public fun DeviceBackupApp(
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DeviceTheme {
        val entries = remember {
            entryProvider {
                deviceStartEntries()

                connectEntries()

                chooseEntries()

                messagesCallsEntries()
            }
        }

        BackupNavHost(
            entryProvider = entries,
            modifier = modifier,
            onFinish = onFinish,
        )
    }
}
