package app.grapheneos.backup.ui.testutil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

// clear() then calls onCleared, as navigation does when the entry leaves the back stack.
internal inline fun <reified T : ViewModel> ViewModelStore.createViewModel(
    noinline create: () -> T,
): T {
    val factory = viewModelFactory {
        initializer { create() }
    }

    return ViewModelProvider.create(store = this, factory = factory)[T::class]
}
