package app.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.test.Test
import kotlin.test.assertEquals

internal class NavigatorImplTest {
    private val backStack = mutableListOf<NavKey>(BackupNavKey.Start, TestNavKey)
    private val navigationReducer = mock<NavigationReducer>(mode = MockMode.autoUnit)
    private var finishCount = 0

    private val navigator = NavigatorImpl(
        backStack = backStack,
        navigationReducer = navigationReducer,
        onFinish = { finishCount++ },
    )

    @Test
    fun push_always_appliesReducerToBackStack() {
        navigator.push(SecondTestNavKey)

        verify {
            navigationReducer.push(
                backStack = backStack,
                destination = SecondTestNavKey,
            )
        }
    }

    @Test
    fun replaceTop_always_appliesReducerToBackStack() {
        navigator.replaceTop(SecondTestNavKey)

        verify {
            navigationReducer.replaceTop(
                backStack = backStack,
                destination = SecondTestNavKey,
            )
        }
    }

    @Test
    fun reset_always_appliesReducerToBackStack() {
        val destinations = listOf<NavKey>(BackupNavKey.Start, SecondTestNavKey)

        navigator.reset(destinations)

        verify {
            navigationReducer.reset(
                backStack = backStack,
                destinations = destinations,
            )
        }
    }

    @Test
    fun replaceFrom_always_appliesReducerToBackStack() {
        navigator.replaceFrom(from = TestNavKey, destination = SecondTestNavKey)

        verify {
            navigationReducer.replaceFrom(
                backStack = backStack,
                from = TestNavKey,
                destination = SecondTestNavKey,
            )
        }
    }

    @Test
    fun back_reducerPops_doesNotFinish() {
        every { navigationReducer.pop(backStack = any()) } returns true

        navigator.back()

        assertEquals(expected = 0, actual = finishCount)
    }

    @Test
    fun back_reducerKeepsRoot_finishes() {
        every { navigationReducer.pop(backStack = any()) } returns false

        navigator.back()

        assertEquals(expected = 1, actual = finishCount)
    }

    @Test
    fun finish_always_callsOnFinish() {
        navigator.finish()

        assertEquals(expected = 1, actual = finishCount)
    }
}
