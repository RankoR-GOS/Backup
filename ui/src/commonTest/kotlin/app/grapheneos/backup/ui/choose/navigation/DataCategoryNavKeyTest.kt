package app.grapheneos.backup.ui.choose.navigation

import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.messages.navigation.MessagesCallsNavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

internal class DataCategoryNavKeyTest {
    @Test
    fun navKey_messagesCalls_opensMessagesCallsForConnection() {
        val navKey = DataCategory.MESSAGES_CALLS.navKey(connectionId = sampleConnectionId)

        assertEquals(
            expected = MessagesCallsNavKey(connectionId = sampleConnectionId),
            actual = navKey,
        )
    }

    @Test
    fun navKey_contacts_opensNothing() {
        val navKey = DataCategory.CONTACTS.navKey(connectionId = sampleConnectionId)

        assertNull(actual = navKey)
    }
}
