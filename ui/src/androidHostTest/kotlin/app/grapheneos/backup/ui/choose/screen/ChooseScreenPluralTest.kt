package app.grapheneos.backup.ui.choose.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.CategoryUiModel
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.MessagesCallsIncluded
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class ChooseScreenPluralTest {
    @Test
    fun countLine_oneCall_showsCallInSingular() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = messagesWithCalls(count = 1),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("4,812 SMS · 1 call").assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "ru-rRU-w412dp-h915dp-port")
    fun countLine_russianSystemManyCalls_showsCallsInEnglishPlural() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = messagesWithCalls(count = 21),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("4,812 SMS · 21 calls").assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "ja-rJP-w412dp-h915dp-port")
    fun countLine_japaneseSystemOneCall_showsCallInSingular() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = messagesWithCalls(count = 1),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("4,812 SMS · 1 call").assertIsDisplayed()
        }
    }

    @Test
    fun countLine_oneCallWithoutSms_showsCallInSingular() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = messagesWithCalls(
                    count = 1,
                    included = MessagesCallsIncluded.CALLS,
                ),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("1 call").assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "ja-rJP-w412dp-h915dp-port")
    fun countLine_japaneseSystemOneCallWithoutSms_showsCallInSingular() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = messagesWithCalls(
                    count = 1,
                    included = MessagesCallsIncluded.CALLS,
                ),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("1 call").assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "ru-rRU-w412dp-h915dp-port")
    fun countLine_russianSystemManyGroups_showsGroupsInEnglishPlural() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = settingsWithGroups(count = 21),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("Supported: 21 groups").assertIsDisplayed()
        }
    }

    @Test
    @Config(qualifiers = "ja-rJP-w412dp-h915dp-port")
    fun countLine_japaneseSystemOneGroup_showsGroupInSingular() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = settingsWithGroups(count = 1),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("Supported: 1 group").assertIsDisplayed()
        }
    }

    private fun messagesWithCalls(
        count: Int,
        included: MessagesCallsIncluded = MessagesCallsIncluded.SMS_AND_CALLS,
    ): ChooseUiState {
        val messages = CategoryUiModel(
            category = DataCategory.MESSAGES_CALLS,
            checked = true,
            summary = CategorySummary.MessagesCalls(
                smsCount = 4_812,
                callCount = count,
                included = included,
                sizeBytes = 560_000_000,
            ),
        )

        return everyCategoryCounted.copy(categories = persistentListOf(messages))
    }

    private fun settingsWithGroups(count: Int): ChooseUiState {
        val settings = CategoryUiModel(
            category = DataCategory.SETTINGS,
            checked = true,
            summary = CategorySummary.Settings(
                groupCount = count,
                sizeBytes = 1_000_000,
            ),
        )

        return everyCategoryCounted.copy(categories = persistentListOf(settings))
    }
}
