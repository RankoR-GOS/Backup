package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsEffect
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_messages_calls
import app.grapheneos.backup.ui.resources.cd_back
import app.grapheneos.backup.ui.resources.msgs_whole_note
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class MessagesCallsScreenTest {
    @Test
    fun topBar_shown_showsCategoryTitle() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounting)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.cat_messages_calls)).assertIsDisplayed()
        }
    }

    @Test
    fun note_shown_saysCopiedAsWhole() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounting)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.msgs_whole_note)).assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land")
    fun topBar_shortWindow_showsCategoryTitle() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.cat_messages_calls)).assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land")
    fun note_shortWindow_scrollsIntoView() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.msgs_whole_note))
                .performScrollTo()
                .assertIsDisplayed()
        }
    }

    @Test
    fun backButton_click_callsOnBackClick() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounting)
            var backClicked = false

            setMessagesCallsScreen(
                screenModel = screenModel,
                onBackClick = { backClicked = true },
            )
            onNodeWithContentDescription(getString(Res.string.cd_back)).performClick()

            runOnIdle {
                assertTrue(actual = backClicked)
            }
        }
    }

    @Test
    fun phoneDisconnectedEffect_sent_callsOnPhoneDisconnect() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(
                initialUiState = everyPartCounting,
                effects = flowOf(MessagesCallsEffect.PhoneDisconnected),
            )
            var disconnected = false

            setMessagesCallsScreen(
                screenModel = screenModel,
                onPhoneDisconnect = { disconnected = true },
            )

            runOnIdle {
                assertTrue(actual = disconnected)
            }
        }
    }
}
