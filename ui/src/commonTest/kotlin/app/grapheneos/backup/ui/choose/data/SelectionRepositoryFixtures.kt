package app.grapheneos.backup.ui.choose.data

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import kotlinx.coroutines.channels.Channel

internal val everyCategoryButMessages = DataCategory.entries.toSet() - DataCategory.MESSAGES_CALLS

internal fun selectionUpdates(): Channel<DataSelection> {
    return Channel(capacity = Channel.UNLIMITED)
}
