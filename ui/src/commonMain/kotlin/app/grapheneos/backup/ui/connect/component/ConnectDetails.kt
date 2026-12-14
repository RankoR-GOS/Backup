package app.grapheneos.backup.ui.connect.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import app.grapheneos.backup.source.d2d.data.model.SourcePhone
import app.grapheneos.backup.ui.common.components.ActionNote
import app.grapheneos.backup.ui.common.components.WaitingStatus
import app.grapheneos.backup.ui.common.components.format.englishPluralOf
import app.grapheneos.backup.ui.common.components.keyboardFocusRing
import app.grapheneos.backup.ui.common.components.segmentedListItemColors
import app.grapheneos.backup.ui.common.components.segmentedListItemShape
import app.grapheneos.backup.ui.common.components.segmentedListItemShapes
import app.grapheneos.backup.ui.common.icons.CableIcon
import app.grapheneos.backup.ui.common.icons.LockOpenIcon
import app.grapheneos.backup.ui.common.icons.SmartphoneIcon
import app.grapheneos.backup.ui.common.icons.TouchAppIcon
import app.grapheneos.backup.ui.common.icons.UsbIcon
import app.grapheneos.backup.ui.connect.screen.model.ConnectUiState
import app.grapheneos.backup.ui.resources.Res
import app.grapheneos.backup.ui.resources.connect_again_body_device
import app.grapheneos.backup.ui.resources.connect_choose_body_one
import app.grapheneos.backup.ui.resources.connect_choose_body_other
import app.grapheneos.backup.ui.resources.connect_confirm_note
import app.grapheneos.backup.ui.resources.connect_confirm_status
import app.grapheneos.backup.ui.resources.connect_notfound_cable
import app.grapheneos.backup.ui.resources.connect_notfound_cable_sub
import app.grapheneos.backup.ui.resources.connect_notfound_port
import app.grapheneos.backup.ui.resources.connect_notfound_unlock
import app.grapheneos.backup.ui.resources.connect_permission_body
import app.grapheneos.backup.ui.resources.connect_step_cable_device
import app.grapheneos.backup.ui.resources.connect_step_unlock_device
import app.grapheneos.backup.ui.resources.p_access_body
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private const val CHECKLIST_ITEM_COUNT = 3

private val ListIconContainerSize = 40.dp

@Composable
internal fun ConnectDetails(
    state: ConnectUiState,
    declinedTextActions: Boolean,
    onPhoneClick: (SourcePhone) -> Unit,
    onCloseClick: () -> Unit,
    onCheckCableClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        when (state) {
            ConnectUiState.Searching -> {
                Instruction(
                    icon = CableIcon,
                    title = Res.string.connect_step_cable_device,
                )
                Instruction(
                    icon = LockOpenIcon,
                    title = Res.string.connect_step_unlock_device,
                )
            }

            ConnectUiState.NotFound -> PhoneNotFoundChecklist()

            is ConnectUiState.Choose -> {
                PhoneList(
                    state = state,
                    onPhoneClick = onPhoneClick,
                )
            }

            is ConnectUiState.Permission -> {
                Text(
                    text = stringResource(Res.string.connect_permission_body),
                )
            }

            is ConnectUiState.AccessAgain -> {
                Text(
                    text = stringResource(Res.string.connect_again_body_device),
                )
            }

            is ConnectUiState.Declined -> {
                DeclinedDetails(
                    declinedTextActions = declinedTextActions,
                    onCloseClick = onCloseClick,
                    onCheckCableClick = onCheckCableClick,
                )
            }

            is ConnectUiState.Confirm -> {
                // TODO(design Q3): the note names the confirm button on the other phone, whose label
                //  differs between Android versions and vendors.
                ActionNote(
                    icon = TouchAppIcon,
                    title = Res.string.connect_confirm_note,
                    modifier = Modifier
                        .fillMaxWidth(),
                )
                // Indented like the icon inside the note, so the loader lines up with it.
                WaitingStatus(
                    label = Res.string.connect_confirm_status,
                    modifier = Modifier
                        .padding(start = 20.dp),
                )
            }

            // The reading step replaces the panes, so it has no details.
            is ConnectUiState.Reading -> Unit
        }
    }
}

@Composable
private fun DeclinedDetails(
    declinedTextActions: Boolean,
    onCloseClick: () -> Unit,
    onCheckCableClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(Res.string.p_access_body),
        )

        if (declinedTextActions) {
            DeclinedTextActions(
                onCloseClick = onCloseClick,
                onCheckCableClick = onCheckCableClick,
                alignment = Alignment.Start,
            )
        }
    }
}

@Composable
private fun PhoneNotFoundChecklist(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
    ) {
        ChecklistItem(
            icon = CableIcon,
            title = Res.string.connect_notfound_cable,
            shapes = segmentedListItemShapes(
                index = 0,
                count = CHECKLIST_ITEM_COUNT,
            ),
            detail = Res.string.connect_notfound_cable_sub,
        )
        ChecklistItem(
            icon = LockOpenIcon,
            title = Res.string.connect_notfound_unlock,
            shapes = segmentedListItemShapes(
                index = 1,
                count = CHECKLIST_ITEM_COUNT,
            ),
        )
        ChecklistItem(
            icon = UsbIcon,
            title = Res.string.connect_notfound_port,
            shapes = segmentedListItemShapes(
                index = 2,
                count = CHECKLIST_ITEM_COUNT,
            ),
        )
    }
}

@Composable
private fun ChecklistItem(
    icon: ImageVector,
    title: StringResource,
    shapes: ListItemShapes,
    modifier: Modifier = Modifier,
    detail: StringResource? = null,
) {
    SegmentedListItem(
        shapes = shapes,
        modifier = modifier,
        leadingContent = {
            ListIcon(
                icon = icon,
            )
        },
        supportingContent = detail?.let { resource ->
            {
                Text(
                    text = stringResource(resource),
                )
            }
        },
        colors = segmentedListItemColors(),
    ) {
        Text(
            text = stringResource(title),
        )
    }
}

@Composable
private fun Instruction(
    icon: ImageVector,
    title: StringResource,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
        )
        Text(
            text = stringResource(title),
        )
    }
}

@Composable
private fun PhoneList(
    state: ConnectUiState.Choose,
    onPhoneClick: (SourcePhone) -> Unit,
    modifier: Modifier = Modifier,
) {
    val phoneCount = state.phones.size
    val body = englishPluralOf(
        count = phoneCount,
        one = Res.string.connect_choose_body_one,
        other = Res.string.connect_choose_body_other,
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(body, phoneCount),
        )
        Column(
            modifier = Modifier
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
        ) {
            state.phones.forEachIndexed { index, phone ->
                // Keyboard focus stays on the same phone when another one joins the list above it.
                key(phone.id) {
                    PhoneOption(
                        phone = phone,
                        selected = state.selected.id == phone.id,
                        shape = segmentedListItemShape(
                            index = index,
                            count = phoneCount,
                        ),
                        onClick = { onPhoneClick(phone) },
                    )
                }
            }
        }
    }
}

@Composable
private fun PhoneOption(
    phone: SourcePhone,
    selected: Boolean,
    shape: CornerBasedShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SegmentedListItem(
        selected = selected,
        onClick = onClick,
        shapes = segmentedListItemShapes(
            shape = shape,
        ),
        modifier = modifier
            .keyboardFocusRing(
                shape = shape,
            ),
        leadingContent = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = selected,
                    onClick = null,
                )
                ListIcon(
                    icon = SmartphoneIcon,
                )
            }
        },
        supportingContent = phone.detail?.let { text ->
            {
                Text(
                    text = text,
                )
            }
        },
        colors = segmentedListItemColors(),
    ) {
        Text(
            text = phone.name,
        )
    }
}

@Composable
private fun ListIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(ListIconContainerSize)
            .background(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}
