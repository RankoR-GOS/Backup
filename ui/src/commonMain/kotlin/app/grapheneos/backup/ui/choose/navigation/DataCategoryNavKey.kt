package app.grapheneos.backup.ui.choose.navigation

import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.messages.navigation.MessagesCallsNavKey
import app.grapheneos.backup.ui.connect.navigation.ConnectionId

internal fun DataCategory.navKey(connectionId: ConnectionId): NavKey? {
    return when (this) {
        DataCategory.MESSAGES_CALLS -> MessagesCallsNavKey(connectionId = connectionId)

        // These categories have no screens yet.
        DataCategory.CONTACTS,
        DataCategory.APPS,
        DataCategory.PHOTOS,
        DataCategory.FILES,
        DataCategory.SETTINGS,
        -> null
    }
}
