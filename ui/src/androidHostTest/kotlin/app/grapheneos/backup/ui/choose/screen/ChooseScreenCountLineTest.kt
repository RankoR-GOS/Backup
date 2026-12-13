package app.grapheneos.backup.ui.choose.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.screen.model.CategorySummary
import app.grapheneos.backup.ui.choose.screen.model.CategoryUiModel
import app.grapheneos.backup.ui.choose.screen.model.ChooseUiState
import app.grapheneos.backup.ui.choose.screen.model.MessagesCallsIncluded
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_contacts
import app.grapheneos.backup.ui.resources.choose_counting
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class ChooseScreenCountLineTest {
    @Test
    fun countLine_beingCounted_showsCounting() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounting)

            setChooseScreen(screenModel = screenModel)

            val title = getString(Res.string.cat_contacts)
            val counting = getString(Res.string.choose_counting)

            onNode(hasText(title) and hasText(counting)).assertIsDisplayed()
        }
    }

    @Test
    fun countLine_contactsCounted_showsCountAndAccounts() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("312 · Google, phone").assertIsDisplayed()
        }
    }

    @Test
    fun countLine_contactsWithoutAccount_showsCountOnly() {
        runComposeUiTest {
            val contacts = CategoryUiModel(
                category = DataCategory.CONTACTS,
                checked = true,
                summary = CategorySummary.Contacts(
                    count = 312,
                    accounts = persistentListOf(),
                    sizeBytes = 40_000_000,
                ),
            )
            val screenModel = createChooseScreenModel(
                initialUiState = everyCategoryCounted.copy(categories = persistentListOf(contacts)),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("312").assertIsDisplayed()
        }
    }

    @Test
    fun countLine_messagesCounted_showsSmsAndCalls() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("4,812 SMS · 1,240 calls").assertIsDisplayed()
        }
    }

    @Test
    fun countLine_messagesWithoutCalls_showsSmsOnly() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = messagesIncluding(included = MessagesCallsIncluded.SMS),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("4,812 SMS").assertIsDisplayed()
        }
    }

    @Test
    fun countLine_messagesWithoutSms_showsCallsOnly() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(
                initialUiState = messagesIncluding(included = MessagesCallsIncluded.CALLS),
            )

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("1,240 calls").assertIsDisplayed()
        }
    }

    @Test
    fun countLine_appsCounted_showsAppsWithData() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("47 · 32 with data").assertIsDisplayed()
        }
    }

    @Test
    fun countLine_photosCounted_showsItemsAndSize() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("8,412 · 23.4 GB").performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun countLine_filesCounted_showsSize() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("1.8 GB").performScrollTo().assertIsDisplayed()
        }
    }

    @Test
    fun countLine_settingsCounted_showsGroups() {
        runComposeUiTest {
            val screenModel = createChooseScreenModel(initialUiState = everyCategoryCounted)

            setChooseScreen(screenModel = screenModel)

            onNodeWithText("Supported: 2 groups").performScrollTo().assertIsDisplayed()
        }
    }

    private fun messagesIncluding(included: MessagesCallsIncluded): ChooseUiState {
        val messages = CategoryUiModel(
            category = DataCategory.MESSAGES_CALLS,
            checked = true,
            summary = CategorySummary.MessagesCalls(
                smsCount = 4_812,
                callCount = 1_240,
                included = included,
                sizeBytes = 560_000_000,
            ),
        )

        return everyCategoryCounted.copy(categories = persistentListOf(messages))
    }
}
