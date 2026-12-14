package app.grapheneos.backup.ui.navigation

import androidx.navigation3.runtime.NavKey

internal interface NavigationReducer {
    fun push(
        backStack: MutableList<NavKey>,
        destination: NavKey,
    )

    fun pop(
        backStack: MutableList<NavKey>,
    ): Boolean

    fun replaceTop(
        backStack: MutableList<NavKey>,
        destination: NavKey,
    )

    fun reset(
        backStack: MutableList<NavKey>,
        destinations: List<NavKey>,
    )

    fun replaceFrom(
        backStack: MutableList<NavKey>,
        from: NavKey,
        destination: NavKey,
    )
}

internal class NavigationReducerImpl : NavigationReducer {
    override fun push(
        backStack: MutableList<NavKey>,
        destination: NavKey,
    ) {
        if (destination != backStack.lastOrNull()) {
            backStack.add(destination)
        }
    }

    override fun pop(
        backStack: MutableList<NavKey>,
    ): Boolean {
        if (backStack.size <= 1) {
            return false
        }

        backStack.removeAt(backStack.lastIndex)

        return true
    }

    override fun replaceTop(
        backStack: MutableList<NavKey>,
        destination: NavKey,
    ) {
        when {
            backStack.isEmpty() -> backStack.add(destination)
            else -> backStack[backStack.lastIndex] = destination
        }
    }

    override fun reset(
        backStack: MutableList<NavKey>,
        destinations: List<NavKey>,
    ) {
        if (destinations.isEmpty() || backStack.toList() == destinations) {
            return
        }

        backStack.clear()
        backStack.addAll(destinations)
    }

    override fun replaceFrom(
        backStack: MutableList<NavKey>,
        from: NavKey,
        destination: NavKey,
    ) {
        val fromIndex = backStack.indexOf(from)

        when {
            fromIndex < 0 -> replaceTop(backStack = backStack, destination = destination)

            else -> {
                reset(
                    backStack = backStack,
                    destinations = backStack.take(fromIndex) + destination,
                )
            }
        }
    }
}
