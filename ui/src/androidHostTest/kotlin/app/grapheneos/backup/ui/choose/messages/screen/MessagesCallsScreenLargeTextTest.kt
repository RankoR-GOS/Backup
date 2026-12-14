package app.grapheneos.backup.ui.choose.messages.screen

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import app.grapheneos.backup.ui.navigation.WindowLayout
import app.grapheneos.backup.ui.navigation.shortCompactLayout
import app.grapheneos.backup.ui.navigation.shortExpandedLayout
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.cat_messages_calls
import app.grapheneos.backup.ui.resources.cd_back
import kotlin.test.Test
import kotlin.test.assertEquals
import org.jetbrains.compose.resources.getString
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// Text keeps its real size only with native graphics.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
internal class MessagesCallsScreenLargeTextTest {
    @Test
    @Config(qualifiers = "w256dp-h276dp-port-xhdpi", fontScale = 2f)
    fun title_narrowShortWindowLargeText_staysInView() {
        assertTitleStaysInView(layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w256dp-h276dp-port-xhdpi", fontScale = 2f)
    fun backButton_narrowShortWindowLargeText_staysInView() {
        assertBackButtonStaysInView(layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w320dp-h248dp-land-xhdpi", fontScale = 2f)
    fun title_smallShortWindowLargeText_staysInView() {
        assertTitleStaysInView(layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w320dp-h248dp-land-xhdpi", fontScale = 2f)
    fun backButton_smallShortWindowLargeText_staysInView() {
        assertBackButtonStaysInView(layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land-xhdpi", fontScale = 2f)
    fun title_wideShortWindowLargeText_staysInView() {
        assertTitleStaysInView(layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w568dp-h252dp-land-xhdpi", fontScale = 2f)
    fun backButton_wideShortWindowLargeText_staysInView() {
        assertBackButtonStaysInView(layout = shortCompactLayout)
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land-xhdpi", fontScale = 2f)
    fun title_phoneLandscapeLargeText_staysInView() {
        assertTitleStaysInView(layout = shortExpandedLayout)
    }

    @Test
    @Config(qualifiers = "w880dp-h412dp-land-xhdpi", fontScale = 2f)
    fun backButton_phoneLandscapeLargeText_staysInView() {
        assertBackButtonStaysInView(layout = shortExpandedLayout)
    }

    private fun assertTitleStaysInView(layout: WindowLayout) {
        runComposeUiTest {
            setMessagesCallsScreen(
                screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted),
                layout = layout,
            )

            assertUnclipped(node = onNodeWithText(getString(Res.string.cat_messages_calls)))
        }
    }

    private fun assertBackButtonStaysInView(layout: WindowLayout) {
        runComposeUiTest {
            setMessagesCallsScreen(
                screenModel = createMessagesCallsScreenModel(initialUiState = everyPartCounted),
                layout = layout,
            )

            assertUnclipped(node = onNodeWithContentDescription(getString(Res.string.cd_back)))
        }
    }

    private fun assertUnclipped(node: SemanticsNodeInteraction) {
        assertEquals(
            expected = node.getUnclippedBoundsInRoot(),
            actual = node.getBoundsInRoot(),
        )
    }
}
