package app.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey
import app.grapheneos.backup.ui.choose.messages.navigation.MessagesCallsNavKey
import app.grapheneos.backup.ui.choose.navigation.ChooseDataNavKey
import app.grapheneos.backup.ui.connect.navigation.ConnectPhoneNavKey
import app.grapheneos.backup.ui.connect.navigation.ConnectionId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

/**
 * The back stack saves each key with the polymorphic serializer of [NavKey], which looks up the
 * serializer of a key in [backStackConfiguration]: by its class to save it and by its serial name
 * to restore it. These tests check both lookups rather than saving a back stack: on Android that
 * needs a Bundle, and commonTest runs on the Android host without Robolectric.
 */
internal class BackStackConfigurationTest {
    @Test
    fun backStackConfiguration_startKey_hasSerializerToSave() {
        val serialName = serializer<BackupNavKey.Start>().descriptor.serialName

        val serializer = backStackConfiguration.serializersModule.getPolymorphic(
            baseClass = NavKey::class,
            value = BackupNavKey.Start,
        )

        assertEquals(
            expected = serialName,
            actual = serializer?.descriptor?.serialName,
        )
    }

    @Test
    fun backStackConfiguration_startSerialName_hasSerializerToRestore() {
        val serialName = serializer<BackupNavKey.Start>().descriptor.serialName

        val deserializer = backStackConfiguration.serializersModule.getPolymorphic(
            baseClass = NavKey::class,
            serializedClassName = serialName,
        )

        assertEquals(
            expected = serialName,
            actual = deserializer?.descriptor?.serialName,
        )
    }

    @Test
    fun backStackConfiguration_connectPhoneKey_hasSerializerToSave() {
        val serialName = serializer<ConnectPhoneNavKey>().descriptor.serialName

        val serializer = backStackConfiguration.serializersModule.getPolymorphic(
            baseClass = NavKey::class,
            value = ConnectPhoneNavKey(connectionId = ConnectionId(value = "1")),
        )

        assertEquals(
            expected = serialName,
            actual = serializer?.descriptor?.serialName,
        )
    }

    @Test
    fun backStackConfiguration_connectPhoneSerialName_hasSerializerToRestore() {
        val serialName = serializer<ConnectPhoneNavKey>().descriptor.serialName

        val deserializer = backStackConfiguration.serializersModule.getPolymorphic(
            baseClass = NavKey::class,
            serializedClassName = serialName,
        )

        assertEquals(
            expected = serialName,
            actual = deserializer?.descriptor?.serialName,
        )
    }

    @Test
    fun backStackConfiguration_chooseDataKey_hasSerializerToSave() {
        val serialName = serializer<ChooseDataNavKey>().descriptor.serialName

        val serializer = backStackConfiguration.serializersModule.getPolymorphic(
            baseClass = NavKey::class,
            value = ChooseDataNavKey(connectionId = ConnectionId(value = "1")),
        )

        assertEquals(
            expected = serialName,
            actual = serializer?.descriptor?.serialName,
        )
    }

    @Test
    fun backStackConfiguration_chooseDataSerialName_hasSerializerToRestore() {
        val serialName = serializer<ChooseDataNavKey>().descriptor.serialName

        val deserializer = backStackConfiguration.serializersModule.getPolymorphic(
            baseClass = NavKey::class,
            serializedClassName = serialName,
        )

        assertEquals(
            expected = serialName,
            actual = deserializer?.descriptor?.serialName,
        )
    }

    @Test
    fun backStackConfiguration_messagesCallsKey_hasSerializerToSave() {
        val serialName = serializer<MessagesCallsNavKey>().descriptor.serialName

        val serializer = backStackConfiguration.serializersModule.getPolymorphic(
            baseClass = NavKey::class,
            value = MessagesCallsNavKey(connectionId = ConnectionId(value = "1")),
        )

        assertEquals(
            expected = serialName,
            actual = serializer?.descriptor?.serialName,
        )
    }

    @Test
    fun backStackConfiguration_messagesCallsSerialName_hasSerializerToRestore() {
        val serialName = serializer<MessagesCallsNavKey>().descriptor.serialName

        val deserializer = backStackConfiguration.serializersModule.getPolymorphic(
            baseClass = NavKey::class,
            serializedClassName = serialName,
        )

        assertEquals(
            expected = serialName,
            actual = deserializer?.descriptor?.serialName,
        )
    }
}
