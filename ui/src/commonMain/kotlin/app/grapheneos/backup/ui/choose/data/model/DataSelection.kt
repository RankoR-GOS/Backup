package app.grapheneos.backup.ui.choose.data.model

import app.grapheneos.backup.source.d2d.data.model.DataCategory

internal data class DataSelection(
    val checkedCategories: Set<DataCategory> = DataCategory.entries.toSet(),
    val messages: MessagesSelection = MessagesSelection(),
)
