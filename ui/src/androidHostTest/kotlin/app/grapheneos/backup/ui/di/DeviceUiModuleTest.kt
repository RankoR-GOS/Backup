package app.grapheneos.backup.ui.di

import android.os.Environment
import androidx.lifecycle.viewModelScope
import app.grapheneos.backup.ui.choose.data.FreeSpaceSource
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.sampleConnectionId
import app.grapheneos.backup.ui.choose.messages.screen.MessagesCallsViewModel
import app.grapheneos.backup.ui.choose.screen.ChooseViewModel
import app.grapheneos.backup.ui.connect.screen.ConnectViewModel
import app.grapheneos.backup.ui.testutil.runViewModelTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowStatFs

@RunWith(RobolectricTestRunner::class)
internal class DeviceUiModuleTest {
    @Test
    fun deviceUiModule_addedToUiModule_resolvesConnectViewModel() {
        runViewModelTest { dispatcher ->
            val application = koinApplication {
                modules(
                    modules = listOf(
                        uiModule,
                        deviceUiModule,
                        module {
                            single<CoroutineDispatcher>(qualifier = IoDispatcher) { dispatcher }
                        },
                    ),
                )
            }

            val viewModel = application.koin.getOrNull<ConnectViewModel>()
            viewModel?.viewModelScope?.cancel()
            application.close()

            assertNotNull(actual = viewModel)
        }
    }

    @Test
    fun deviceUiModule_freeSpaceSource_readsDataDirectory() {
        runTest {
            ShadowStatFs.registerStats(
                Environment.getDataDirectory(),
                BLOCK_COUNT,
                AVAILABLE_BLOCKS,
                AVAILABLE_BLOCKS,
            )
            val ioDispatcher = StandardTestDispatcher(scheduler = testScheduler)
            val application = koinApplication {
                modules(
                    modules = listOf(
                        deviceUiModule,
                        module {
                            single<CoroutineDispatcher>(qualifier = IoDispatcher) { ioDispatcher }
                        },
                    ),
                )
            }

            val freeBytes = application.koin.get<FreeSpaceSource>().observeFreeSpace().first()
            application.close()

            assertEquals(
                expected = AVAILABLE_BLOCKS.toLong() * ShadowStatFs.BLOCK_SIZE,
                actual = freeBytes,
            )
        }
    }

    @Test
    fun deviceUiModule_addedToUiModule_resolvesChooseViewModel() {
        runViewModelTest { dispatcher ->
            val application = koinApplication {
                modules(
                    modules = listOf(
                        uiModule,
                        deviceUiModule,
                        module {
                            single<CoroutineDispatcher>(qualifier = IoDispatcher) { dispatcher }
                        },
                    ),
                )
            }

            val viewModel = application.koin.getOrNull<ChooseViewModel>(
                parameters = { parametersOf(sampleConnectionId) },
            )
            viewModel?.viewModelScope?.cancel()
            application.close()

            assertNotNull(actual = viewModel)
        }
    }

    @Test
    fun deviceUiModule_addedToUiModule_resolvesMessagesCallsViewModel() {
        runViewModelTest { dispatcher ->
            val application = koinApplication {
                modules(
                    modules = listOf(
                        uiModule,
                        deviceUiModule,
                        module {
                            single<CoroutineDispatcher>(qualifier = IoDispatcher) { dispatcher }
                        },
                    ),
                )
            }

            val viewModel = application.koin.getOrNull<MessagesCallsViewModel>(
                parameters = { parametersOf(sampleConnectionId) },
            )
            viewModel?.viewModelScope?.cancel()
            application.close()

            assertNotNull(actual = viewModel)
        }
    }

    @Test
    fun deviceUiModule_selectionRepository_resolvesOneInstance() {
        val application = koinApplication {
            modules(modules = listOf(deviceUiModule))
        }

        val first = application.koin.get<SelectionRepository>()
        val second = application.koin.get<SelectionRepository>()
        application.close()

        assertSame(expected = first, actual = second)
    }

    private companion object {
        private const val BLOCK_COUNT = 1_000
        private const val AVAILABLE_BLOCKS = 10
    }
}
