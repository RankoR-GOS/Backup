package app.grapheneos.backup.ui.choose.data

import app.cash.turbine.test
import app.grapheneos.backup.source.d2d.data.model.DataCategory
import app.grapheneos.backup.ui.choose.data.model.DataSelection
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.data.model.MessagesSelection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest

internal class SelectionRepositoryTest {
    @Test
    fun observeSelection_initially_selectsEverything(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.observeSelection().test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun setCategoryChecked_off_leavesCategoryOut(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setCategoryChecked(category = DataCategory.PHOTOS, checked = false)

            repository.observeSelection().test {
                assertEquals(
                    expected = DataSelection(
                        checkedCategories = DataCategory.entries.toSet() - DataCategory.PHOTOS,
                    ),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setCategoryChecked_onAgain_selectsEverything(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setCategoryChecked(category = DataCategory.PHOTOS, checked = false)
            repository.setCategoryChecked(category = DataCategory.PHOTOS, checked = true)

            repository.observeSelection().test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun setCategoryChecked_offAndOnAgain_keepsMessagesSelection(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setMessagesPartChecked(part = MessagesPart.CALLS, checked = false)
            repository.setCategoryChecked(category = DataCategory.MESSAGES_CALLS, checked = false)
            repository.setCategoryChecked(category = DataCategory.MESSAGES_CALLS, checked = true)

            repository.observeSelection().test {
                assertEquals(
                    expected = DataSelection(messages = MessagesSelection(calls = false)),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setCategoryChecked_onWithEmptyMessages_selectsEveryPart(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryMessagesPart()
            repository.setCategoryChecked(category = DataCategory.MESSAGES_CALLS, checked = true)

            repository.observeSelection().test {
                assertEquals(expected = DataSelection(), actual = awaitItem())
            }
        }
    }

    @Test
    fun setMessagesPartChecked_callsOff_keepsCategoryOn(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setMessagesPartChecked(part = MessagesPart.CALLS, checked = false)

            repository.observeSelection().test {
                assertEquals(
                    expected = DataSelection(messages = MessagesSelection(calls = false)),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setMessagesPartChecked_whileCategoryOff_switchesCategoryOn(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setCategoryChecked(category = DataCategory.MESSAGES_CALLS, checked = false)
            repository.setMessagesPartChecked(part = MessagesPart.ATTACHMENTS, checked = false)

            repository.observeSelection().test {
                assertEquals(
                    expected = DataSelection(messages = MessagesSelection(attachments = false)),
                    actual = awaitItem(),
                )
            }
        }
    }

    @Test
    fun setMessagesPartChecked_everyPartOff_switchesCategoryOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryMessagesPart()

            repository.observeSelection().test {
                assertEquals(
                    expected = everyCategoryButMessages,
                    actual = awaitItem().checkedCategories,
                )
            }
        }
    }

    @Test
    fun setMessagesPartChecked_everyPartOff_keepsEmptySelection(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryMessagesPart()

            repository.observeSelection().test {
                assertEquals(
                    expected = MessagesSelection(sms = false, calls = false),
                    actual = awaitItem().messages,
                )
            }
        }
    }

    @Test
    fun setMessagesPartChecked_partOnAfterEveryPartOff_keepsOtherPartsOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryMessagesPart()
            repository.setMessagesPartChecked(part = MessagesPart.SMS, checked = true)

            repository.observeSelection().test {
                assertEquals(
                    expected = MessagesSelection(calls = false),
                    actual = awaitItem().messages,
                )
            }
        }
    }

    @Test
    fun resetEmptySelections_emptyMessages_selectsEveryPart(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryMessagesPart()
            repository.resetEmptySelections()

            repository.observeSelection().test {
                assertEquals(expected = MessagesSelection(), actual = awaitItem().messages)
            }
        }
    }

    @Test
    fun resetEmptySelections_emptyMessages_leavesCategoryOff(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.uncheckEveryMessagesPart()
            repository.resetEmptySelections()

            repository.observeSelection().test {
                assertEquals(
                    expected = everyCategoryButMessages,
                    actual = awaitItem().checkedCategories,
                )
            }
        }
    }

    @Test
    fun resetEmptySelections_partialMessages_keepsThem(): TestResult {
        return runTest {
            val repository = SelectionRepositoryImpl()

            repository.setMessagesPartChecked(part = MessagesPart.SMS, checked = false)
            repository.resetEmptySelections()

            repository.observeSelection().test {
                assertEquals(
                    expected = DataSelection(messages = MessagesSelection(sms = false)),
                    actual = awaitItem(),
                )
            }
        }
    }

    private fun SelectionRepository.uncheckEveryMessagesPart() {
        setMessagesPartChecked(part = MessagesPart.SMS, checked = false)
        setMessagesPartChecked(part = MessagesPart.CALLS, checked = false)
    }
}
