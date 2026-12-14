package app.grapheneos.backup.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

@Stable
internal interface Navigator {
    /** The destinations from the first to the one shown. Composition that reads it follows it. */
    val backStack: List<NavKey>

    fun push(destination: NavKey)

    fun replaceTop(destination: NavKey)

    /**
     * Replaces the whole back stack with [destinations], from the first to the one shown. An empty
     * list changes nothing.
     */
    fun reset(destinations: List<NavKey>)

    /** Replaces [from] and every destination above it, or only the top without [from]. */
    fun replaceFrom(from: NavKey, destination: NavKey)

    fun back()

    fun finish()
}

internal class NavigatorImpl(
    override val backStack: MutableList<NavKey>,
    private val navigationReducer: NavigationReducer,
    private val onFinish: () -> Unit,
) : Navigator {
    override fun push(destination: NavKey) {
        navigationReducer.push(
            backStack = backStack,
            destination = destination,
        )
    }

    override fun replaceTop(destination: NavKey) {
        navigationReducer.replaceTop(
            backStack = backStack,
            destination = destination,
        )
    }

    override fun reset(destinations: List<NavKey>) {
        navigationReducer.reset(
            backStack = backStack,
            destinations = destinations,
        )
    }

    override fun replaceFrom(from: NavKey, destination: NavKey) {
        navigationReducer.replaceFrom(
            backStack = backStack,
            from = from,
            destination = destination,
        )
    }

    override fun back() {
        if (navigationReducer.pop(backStack = backStack)) {
            return
        }

        onFinish()
    }

    override fun finish() {
        onFinish()
    }
}

@Composable
internal fun rememberNavigator(
    backStack: NavBackStack<NavKey>,
    navigationReducer: NavigationReducer,
    onFinish: () -> Unit,
): Navigator {
    val currentOnFinish by rememberUpdatedState(
        newValue = onFinish,
    )

    return remember(
        key1 = backStack,
        key2 = navigationReducer,
    ) {
        NavigatorImpl(
            backStack = backStack,
            navigationReducer = navigationReducer,
            onFinish = { currentOnFinish() },
        )
    }
}

internal val LocalNavigator = staticCompositionLocalOf<Navigator> {
    error("No Navigator was provided")
}
