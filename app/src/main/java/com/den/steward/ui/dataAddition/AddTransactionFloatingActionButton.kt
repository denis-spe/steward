// Glory be to LORD our GOD
package com.den.steward.ui.dataAddition

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.backend.states.DataAdditionState
import com.den.steward.backend.viewModels.DataAdditionViewModel
import com.den.steward.ui.components.bottomDrawerSheet.BottomDrawerSheet
import com.den.steward.ui.components.bottomDrawerSheet.BottomDrawerSheetItem
import com.den.steward.ui.components.dialogs.AddAccountDialog
import com.den.steward.ui.components.fields.AccountField
import com.den.steward.ui.components.fields.TransactionAffectAmount
import com.den.steward.ui.components.fields.TransactionAmountField
import com.den.steward.ui.components.fields.TransactionDateField
import com.den.steward.ui.components.fields.TransactionFieldState
import com.den.steward.ui.components.fields.TransactionIconSelector
import com.den.steward.ui.components.fields.TransactionLabelField
import com.den.steward.ui.components.fields.TransactionNoteField
import com.den.steward.ui.components.fields.TransactionRecurrenceField
import com.den.steward.ui.components.fields.TransactionTimeField
import com.den.steward.ui.components.transactionbuttons.TransactionButtons
import com.den.steward.ui.theme.ExtendedTheme

@Composable
fun AddTransactionFloatingActionButton(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    dataAdditionViewModel: DataAdditionViewModel
) {
    // The state of data addition for textField, validation and button state
    val dataAdditionState by dataAdditionViewModel.dataAdditionState.collectAsStateWithLifecycle()

    FloatingActionButton(
        onClick = { dataAdditionViewModel.updateShowTransactionTypeBottomSheet(true) },
        shape = shape,
        elevation = elevation,
        modifier = modifier,
        containerColor = ExtendedTheme.colors.tertiary,
        contentColor = MaterialTheme.colorScheme.onSecondary
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
            contentDescription = "Add Transaction"
        )
    }

    // 1. Selection of Transaction Type Bottom Drawer Sheet
    BottomDrawerSheet(
        title = "Transactions",
        description = "Select the type of transaction you're adding",
        show = dataAdditionState.showTransactionTypeBottomSheet,
        onDismissRequest = {dataAdditionViewModel.updateShowTransactionTypeBottomSheet(false)},
    ) {
        dataAdditionState.coreEntries.forEach { type ->
            val label = stringResource(id = type.label)
            BottomDrawerSheetItem(
                title = label,
                description = stringResource(id = type.description),
                icon = {
                    Icon(
                        painter = painterResource(id = type.icon),
                        contentDescription = label,
                        tint = colorResource(id = type.color)
                    )
                }
            ) {
                dataAdditionViewModel.onBottomDrawerSheetItemClick(type)
            }
        }
    }

    // 2. Show the Transaction Bottom Drawer Sheet
    TransactionBottomDrawerSheet(
        dataAdditionState = dataAdditionState,
        dataAdditionViewModel = dataAdditionViewModel,
    )
}


@Composable
private fun TransactionBottomDrawerSheet(
    dataAdditionViewModel: DataAdditionViewModel,
    dataAdditionState: DataAdditionState,
) {
    val type = dataAdditionState.selectedTransactionType ?: return
    val label = stringResource(id = type.label)

    BottomDrawerSheet(
        title = label,
        description = stringResource(id = type.description),
        show = dataAdditionState.showTransactionAdditionBottomSheet,
        transactionType = type,
        onDismissRequest = dataAdditionViewModel::reset
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TransactionLabelField(
                title = "Title",
                description = "Give your ${label.lowercase()} a label",
                state = dataAdditionState.label,
                displayText = dataAdditionState.currentLabel,
                onDisplayTextChange = dataAdditionViewModel::updateCorrectLabel,
                updateWasSuccess = dataAdditionViewModel::updateIsLabelCorrect,
                placeholder = "label...",
                colorResId = type.color,
                wasSuccess = dataAdditionState.isLabelCorrect
            )
            TransactionAmountField(
                state = dataAdditionState.amount,
                placeholder = "0.0",
                isAmountCorrect = dataAdditionState.isAmountCorrect,
                updateIsAmountCorrect = dataAdditionViewModel::updateIsAmountCorrect,
                displayState = dataAdditionState.currentAmount,
                colorResId = type.color,
                updateDisplayState = dataAdditionViewModel::updateCorrectAmount,
            )

            if (
                type !in listOf(
                    TransactionType.GOAL,
                    TransactionType.PLAN,
                )
            ) {
                TransactionAffectAmount(
                    colorResId = type.color,
                    isAffectingAmount = dataAdditionState.isAffectingAmount,
                    onCheckedChange = dataAdditionViewModel::updateIsAffectingAmount
                )
            }

            TransactionNoteField(
                title = "Note",
                description = "Add more details (optional)",
                state = dataAdditionState.note,
                displayText = dataAdditionState.currentNote,
                onDisplayTextChange = dataAdditionViewModel::updateCorrectNote,
                placeholder = "note...",
                colorResId = type.color,
            )

            TransactionDateField(
                title = label,
                colorResId = type.color,
                localDateState = dataAdditionState.localDateCreatedAt,
                onLocalDateChange = dataAdditionViewModel::updateLocalDateCreatedAt
            )

            TransactionTimeField(
                title = label,
                colorResId = type.color,
                localTime = dataAdditionState.localTimeCreatedAt,
                onLocalTimeChange = dataAdditionViewModel::updateLocalTimeCreatedAt
            )

            TransactionIconSelector(
                colorResId = type.color,
                selectedIcon = dataAdditionState.selectedIcon,
                onIconSelected = dataAdditionViewModel::updateSelectedIcon
            )

            // Only show account field for non-goal/plan transactions
            if (type != TransactionType.GOAL && type != TransactionType.PLAN) {
                AccountField(
                    colorResId = type.color,
                    selectedAccount = dataAdditionState.selectedAccount,
                    accounts = dataAdditionState.accounts,
                    onAccountSelected = dataAdditionViewModel::updateSelectedAccount
                )
            }

            // Only show recurrence field for goal transactions
            if (type == TransactionType.GOAL) {
                TransactionRecurrenceField(
                    colorResId = type.color,
                    recurrence = dataAdditionState.recurrence,
                    isStartNotEqualToEndDateTime = dataAdditionState.isStartNotEqualToEndDateTime,
                    onStartTimeChange = dataAdditionViewModel::updateStartAt,
                    onEndTimeChange = dataAdditionViewModel::updateEndAt,
                    onRecurrenceChange = dataAdditionViewModel::updateRecurrence,
                    onIsStartNotEqualToEndDateTimeChange = dataAdditionViewModel::updateIsStartNotEqualToEndDateTime
                )
            }

            TransactionButtons(
                colorResId = type.color,
                modifier = Modifier.padding(vertical = 16.dp),
                transactionType = type,
                isErrors = dataAdditionState.isLabelCorrect is TransactionFieldState.Error ||
                        dataAdditionState.isAmountCorrect is TransactionFieldState.Error ||
                        (type == TransactionType.GOAL && dataAdditionState.isStartNotEqualToEndDateTime is TransactionFieldState.Error),
                isLoading = dataAdditionState.isSaving,
                onClick = dataAdditionViewModel::addCoreEntriesTransaction
            )
        }
    }

    AddAccountDialog(
        show = dataAdditionState.showAddAccountDialog,
        color = colorResource(id = type.color),
        onDismiss = { dataAdditionViewModel.updateShowAddAccountDialog(false) },
        onAddAccount = dataAdditionViewModel::addAccount
    )
}
