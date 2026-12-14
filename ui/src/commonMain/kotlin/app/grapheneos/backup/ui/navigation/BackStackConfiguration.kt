package app.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import app.grapheneos.backup.ui.choose.messages.navigation.MessagesCallsNavKey
import app.grapheneos.backup.ui.choose.navigation.ChooseDataNavKey
import app.grapheneos.backup.ui.connect.navigation.ConnectPhoneNavKey
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/**
 * How the back stack is saved and restored. Outside Android nothing finds the serializer of a
 * key by reflection, so every key is registered here. A key in a feature package can't extend
 * the sealed [BackupNavKey], so each one is added by itself.
 */
internal val backStackConfiguration: SavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclassesOfSealed<BackupNavKey>()

            subclass(ConnectPhoneNavKey::class)

            subclass(ChooseDataNavKey::class)

            subclass(MessagesCallsNavKey::class)
        }
    }
}
