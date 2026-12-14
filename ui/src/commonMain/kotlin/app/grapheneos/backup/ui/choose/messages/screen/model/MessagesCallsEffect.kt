package app.grapheneos.backup.ui.choose.messages.screen.model

internal sealed interface MessagesCallsEffect {
    data object PhoneDisconnected : MessagesCallsEffect
}
