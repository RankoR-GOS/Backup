package app.grapheneos.backup.ui.choose.data

import app.grapheneos.backup.source.d2d.data.model.CategoryInventory
import app.grapheneos.backup.source.d2d.data.model.Folder
import app.grapheneos.backup.source.d2d.data.model.SettingsGroup
import kotlinx.coroutines.channels.Channel

internal val contactsInventory = CategoryInventory.Contacts(
    count = 312,
    accounts = listOf("Google", "phone"),
    sizeBytes = 1_000,
)

internal val messagesInventory = CategoryInventory.MessagesCalls(
    smsCount = 4_812,
    callCount = 1_240,
    smsBytes = 400,
    attachmentBytes = 1_000,
    callBytes = 600,
)

internal val appsInventory = CategoryInventory.Apps(
    packageBytes = mapOf(
        "org.example.bank" to 2_000L,
        "org.example.maps" to 800L,
        "org.example.weather" to 200L,
    ),
    withDataPackages = setOf("org.example.bank", "org.example.maps"),
)

internal val photosInventory = CategoryInventory.Photos(
    folders = listOf(
        Folder(path = "DCIM/Camera", itemCount = 6_412, sizeBytes = 3_000),
        Folder(path = "Pictures/Screenshots", itemCount = 2_000, sizeBytes = 1_000),
    ),
)

internal val filesInventory = CategoryInventory.Files(
    folders = listOf(
        Folder(path = null, itemCount = 3, sizeBytes = 500),
        Folder(path = "Documents", itemCount = 12, sizeBytes = 1_500),
        Folder(path = "Download", itemCount = 40, sizeBytes = 3_000),
    ),
)

internal val settingsInventory = CategoryInventory.Settings(
    groupBytes = mapOf(
        SettingsGroup.APPEARANCE to 600L,
        SettingsGroup.TEXT_SIZE to 400L,
    ),
)

internal val fullInventory = listOf(
    contactsInventory,
    messagesInventory,
    appsInventory,
    photosInventory,
    filesInventory,
    settingsInventory,
)

internal val FULL_INVENTORY_BYTES = fullInventory.sumOf(CategoryInventory::sizeBytes)

internal fun inventoryUpdates(): Channel<List<CategoryInventory>> {
    return Channel(capacity = Channel.UNLIMITED)
}
