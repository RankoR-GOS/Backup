package app.grapheneos.backup.ui.choose.messages.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.grapheneos.backup.source.d2d.data.InventorySource
import app.grapheneos.backup.source.d2d.data.model.PhoneDisconnectedException
import app.grapheneos.backup.ui.choose.data.SelectionRepository
import app.grapheneos.backup.ui.choose.data.model.MessagesPart
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsEffect
import app.grapheneos.backup.ui.choose.messages.screen.model.MessagesCallsUiState
import app.grapheneos.backup.ui.connect.navigation.ConnectionId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal interface MessagesCallsScreenModel {
    val uiState: StateFlow<MessagesCallsUiState>
    val effects: Flow<MessagesCallsEffect>

    fun onSmsCheckedChange(checked: Boolean)
    fun onAttachmentsCheckedChange(checked: Boolean)
    fun onCallsCheckedChange(checked: Boolean)
}

internal class MessagesCallsViewModel(
    private val connectionId: ConnectionId,
    private val inventorySource: InventorySource,
    private val selectionRepository: SelectionRepository,
    private val reducer: MessagesCallsReducer,
    private val mainDispatcher: CoroutineDispatcher,
) : ViewModel(),
    MessagesCallsScreenModel {

    private val _uiState = MutableStateFlow(reducer.initialState())
    override val uiState: StateFlow<MessagesCallsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<MessagesCallsEffect>(Channel.BUFFERED)
    override val effects: Flow<MessagesCallsEffect> = _effects.receiveAsFlow()

    init {
        selectionRepository.resetEmptySelections(connectionId = connectionId)

        viewModelScope.launch(mainDispatcher) {
            selectionRepository.observeSelection(connectionId = connectionId)
                .map { selection -> selection.messages }
                .collect { messages ->
                    _uiState.update { current ->
                        reducer.onSelectionChange(state = current, selection = messages)
                    }
                }
        }

        viewModelScope.launch(mainDispatcher) {
            inventorySource.observeInventory()
                .catch { cause ->
                    when (cause) {
                        is PhoneDisconnectedException -> {
                            _effects.send(MessagesCallsEffect.PhoneDisconnected)
                        }

                        else -> throw cause
                    }
                }
                .collect { counted ->
                    _uiState.update { current ->
                        reducer.onInventoryChange(state = current, counted = counted)
                    }
                }
        }
    }

    override fun onSmsCheckedChange(checked: Boolean) {
        setPartChecked(part = MessagesPart.SMS, checked = checked)
    }

    override fun onAttachmentsCheckedChange(checked: Boolean) {
        setPartChecked(part = MessagesPart.ATTACHMENTS, checked = checked)
    }

    override fun onCallsCheckedChange(checked: Boolean) {
        setPartChecked(part = MessagesPart.CALLS, checked = checked)
    }

    private fun setPartChecked(part: MessagesPart, checked: Boolean) {
        selectionRepository.setMessagesPartChecked(
            connectionId = connectionId,
            part = part,
            checked = checked,
        )
    }
}
