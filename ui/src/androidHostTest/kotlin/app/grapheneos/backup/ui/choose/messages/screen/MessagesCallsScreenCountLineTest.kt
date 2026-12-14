package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsCounts
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.choose_counting
import kotlin.test.Test
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class MessagesCallsScreenCountLineTest {
    @Test
    fun countLines_beingCounted_showCountingInEveryRow() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounting)

            setMessagesCallsScreen(screenModel = screenModel)

            onAllNodesWithText(getString(Res.string.choose_counting))
                .assertCountEquals(ROW_COUNT)
        }
    }

    @Test
    fun smsRow_counted_showsMessageCount() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText("4,812 messages").assertIsDisplayed()
        }
    }

    @Test
    fun smsRow_oneMessage_showsSingular() {
        runComposeUiTest {
            val counts = MessagesCallsCounts(smsCount = 1, callCount = 2, attachmentBytes = 0)
            val screenModel = createMessagesCallsScreenModel(
                initialUiState = everyPartCounted.copy(counts = counts),
            )

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText("1 message").assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "ja-rJP-w412dp-h915dp-port")
    fun smsRow_japaneseSystemOneMessage_showsSingular() {
        runComposeUiTest {
            val counts = MessagesCallsCounts(smsCount = 1, callCount = 2, attachmentBytes = 0)
            val screenModel = createMessagesCallsScreenModel(
                initialUiState = everyPartCounted.copy(counts = counts),
            )

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText("1 message").assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "ru-rRU-w412dp-h915dp-port")
    fun callsRow_russianSystemTwentyOneCalls_showsPlural() {
        runComposeUiTest {
            val counts = MessagesCallsCounts(smsCount = 2, callCount = 21, attachmentBytes = 0)
            val screenModel = createMessagesCallsScreenModel(
                initialUiState = everyPartCounted.copy(counts = counts),
            )

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText("21 calls").assertIsDisplayed()
        }
    }

    @Test
    fun attachmentsRow_counted_showsSizeAndSource() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText("1.1 GB · photos and videos from MMS").assertIsDisplayed()
        }
    }

    @Test
    fun callsRow_counted_showsCallCount() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText("1,240 calls").assertIsDisplayed()
        }
    }

    private companion object {
        const val ROW_COUNT = 3
    }
}
