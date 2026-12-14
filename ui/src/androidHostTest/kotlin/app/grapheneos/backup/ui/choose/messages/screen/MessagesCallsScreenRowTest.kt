package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.msgs_attachments
import app.grapheneos.backup.ui.resources.msgs_calls
import app.grapheneos.backup.ui.resources.msgs_sms
import io.mockk.verify
import kotlin.test.Test
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h915dp-port")
internal class MessagesCallsScreenRowTest {
    @Test
    fun smsRow_shown_isSwitch() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.msgs_sms))
                .assert(
                    SemanticsMatcher.expectValue(
                        key = SemanticsProperties.Role,
                        expectedValue = Role.Switch,
                    ),
                )
        }
    }

    @Test
    fun attachmentsRow_shown_isCheckbox() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.msgs_attachments))
                .assert(
                    SemanticsMatcher.expectValue(
                        key = SemanticsProperties.Role,
                        expectedValue = Role.Checkbox,
                    ),
                )
        }
    }

    @Test
    fun callsRow_shown_isSwitch() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.msgs_calls))
                .assert(
                    SemanticsMatcher.expectValue(
                        key = SemanticsProperties.Role,
                        expectedValue = Role.Switch,
                    ),
                )
        }
    }

    @Test
    fun smsRow_checked_isOn() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.msgs_sms)).assertIsOn()
        }
    }

    @Test
    fun smsRow_click_callsOnSmsCheckedChange() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)

            setMessagesCallsScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.msgs_sms)).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onSmsCheckedChange(checked = false) }
            }
        }
    }

    @Test
    fun attachmentsRow_click_callsOnAttachmentsCheckedChange() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted)

            setMessagesCallsScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.msgs_attachments)).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onAttachmentsCheckedChange(checked = false) }
            }
        }
    }

    @Test
    fun callsRow_clickWhileOff_callsOnCallsCheckedChange() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(
                initialUiState = everyPartCounted.copy(callsChecked = false),
            )

            setMessagesCallsScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.msgs_calls)).performClick()

            runOnIdle {
                verify(exactly = 1) { screenModel.onCallsCheckedChange(checked = true) }
            }
        }
    }

    @Test
    fun attachmentsRow_smsOff_isDisabled() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = smsOff)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.msgs_attachments)).assertIsNotEnabled()
        }
    }

    @Test
    fun attachmentsRow_smsOff_isOff() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = smsOff)

            setMessagesCallsScreen(screenModel = screenModel)

            onNodeWithText(getString(Res.string.msgs_attachments)).assertIsOff()
        }
    }

    @Test
    fun attachmentsRow_clickWhileSmsOff_ignoresClick() {
        runComposeUiTest {
            val screenModel = createMessagesCallsScreenModel(initialUiState = smsOff)

            setMessagesCallsScreen(screenModel = screenModel)
            onNodeWithText(getString(Res.string.msgs_attachments)).performClick()

            runOnIdle {
                verify(exactly = 0) { screenModel.onAttachmentsCheckedChange(checked = any()) }
            }
        }
    }
}
