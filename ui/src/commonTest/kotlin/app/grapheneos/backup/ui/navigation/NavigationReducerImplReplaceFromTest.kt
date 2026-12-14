package app.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlin.test.Test
import kotlin.test.assertEquals

internal class NavigationReducerImplReplaceFromTest {
    private val reducer: NavigationReducer = NavigationReducerImpl()

    @Test
    fun replaceFrom_fromInBackStack_replacesItAndEveryDestinationAbove() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey, SecondTestNavKey)

        reducer.replaceFrom(
            backStack = backStack,
            from = TestNavKey,
            destination = ReplacementTestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start, ReplacementTestNavKey),
            actual = backStack,
        )
    }

    @Test
    fun replaceFrom_fromFirst_replacesWholeBackStack() {
        val backStack = mutableListOf<NavKey>(TestNavKey, SecondTestNavKey)

        reducer.replaceFrom(
            backStack = backStack,
            from = TestNavKey,
            destination = ReplacementTestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(ReplacementTestNavKey),
            actual = backStack,
        )
    }

    @Test
    fun replaceFrom_fromMissing_replacesOnlyTop() {
        val backStack = mutableListOf<NavKey>(BackupNavKey.Start, SecondTestNavKey)

        reducer.replaceFrom(
            backStack = backStack,
            from = TestNavKey,
            destination = ReplacementTestNavKey,
        )

        assertEquals(
            expected = listOf<NavKey>(BackupNavKey.Start, ReplacementTestNavKey),
            actual = backStack,
        )
    }
}
