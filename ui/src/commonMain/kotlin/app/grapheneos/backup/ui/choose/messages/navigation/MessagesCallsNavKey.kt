package app.grapheneos.backup.ui.choose.messages.navigation

import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.connect.navigation.ConnectionId
import kotlinx.serialization.Serializable

@Serializable
internal data class MessagesCallsNavKey(
    val connectionId: ConnectionId,
) : NavKey
