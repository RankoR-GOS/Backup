package app.grapheneos.backup.ui.di

import android.os.Environment
import android.os.StatFs
import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.InventorySourceImpl
import app.grapheneos.backup.source.d2d.data.PhoneConnectionSource
import app.grapheneos.backup.source.d2d.data.PhoneConnectionSourceImpl
import app.grapheneos.backup.ui.choose.data.FreeSpaceSource
import app.grapheneos.backup.ui.choose.data.FreeSpaceSourceImpl
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.SelectionRepositoryImpl
import app.grapheneos.backup.ui.choose.messages.screen.MessagesCallsReducer
import app.grapheneos.backup.ui.choose.messages.screen.MessagesCallsReducerImpl
import app.grapheneos.backup.ui.choose.messages.screen.MessagesCallsViewModel
import app.grapheneos.backup.ui.choose.screen.ChooseReducer
import app.grapheneos.backup.ui.choose.screen.ChooseReducerImpl
import app.grapheneos.backup.ui.choose.screen.ChooseViewModel
import app.grapheneos.backup.ui.connect.screen.ConnectReducer
import app.grapheneos.backup.ui.connect.screen.ConnectReducerImpl
import app.grapheneos.backup.ui.connect.screen.ConnectViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

public val deviceUiModule: Module = module {
    single<PhoneConnectionSource> { PhoneConnectionSourceImpl() }

    factory<ConnectReducer> { ConnectReducerImpl() }

    viewModel {
        ConnectViewModel(
            phoneConnectionSource = get(),
            reducer = get(),
            mainDispatcher = get(qualifier = MainDispatcher),
        )
    }

    single<FreeSpaceSource> {
        FreeSpaceSourceImpl(
            ioDispatcher = get(qualifier = IoDispatcher),
            readFreeSpace = { StatFs(Environment.getDataDirectory().path).availableBytes },
        )
    }

    single<InventorySource> { InventorySourceImpl() }

    single<SelectionRepository> { SelectionRepositoryImpl() }

    factory<ChooseReducer> { ChooseReducerImpl() }

    viewModel { parameters ->
        ChooseViewModel(
            connectionId = parameters.get(),
            inventorySource = get(),
            freeSpaceSource = get(),
            selectionRepository = get(),
            reducer = get(),
            mainDispatcher = get(qualifier = MainDispatcher),
        )
    }

    factory<MessagesCallsReducer> { MessagesCallsReducerImpl() }

    viewModel { parameters ->
        MessagesCallsViewModel(
            connectionId = parameters.get(),
            inventorySource = get(),
            selectionRepository = get(),
            reducer = get(),
            mainDispatcher = get(qualifier = MainDispatcher),
        )
    }
}
