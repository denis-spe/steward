// Glory be to LORD GOD of hosts
package com.den.steward.ui.dataAddition

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.backend.states.DataAdditionState
import com.den.steward.backend.states.DataState
import com.den.steward.backend.viewModels.DataAdditionViewModel
import com.den.steward.ui.components.bottomDrawerSheet.BottomDrawerSheet
import com.den.steward.ui.components.bottomDrawerSheet.BottomDrawerSheetItem
import com.den.steward.ui.components.dialogs.AddAccountDialog
import com.den.steward.ui.components.fields.AccountField
import com.den.steward.ui.components.fields.TransactionAffectAmount
import com.den.steward.ui.components.fields.TransactionAmountField
import com.den.steward.ui.components.fields.TransactionDateField
import com.den.steward.ui.components.fields.TransactionFieldState
import com.den.steward.ui.components.fields.TransactionNoteField
import com.den.steward.ui.components.fields.TransactionTimeField
import com.den.steward.ui.components.transactionbuttons.TransactionButtons
import com.den.steward.ui.theme.ExtendedTheme
import kotlinx.coroutines.flow.MutableStateFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFulfillmentTransactionFloatingActionButton(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    dataAdditionViewModel: DataAdditionViewModel
) {
    val dataAdditionState by dataAdditionViewModel.dataAdditionState.collectAsStateWithLifecycle()

    FloatingActionButton(
        onClick = { dataAdditionViewModel.updateShowFulfillmentTransactionTypeBottomSheet(true) },
        modifier = modifier,
        shape = shape,
        elevation = elevation,
        containerColor = ExtendedTheme.colors.secondary,
        contentColor = MaterialTheme.colorScheme.onSecondary
    ) {
        Icon(
            imageVector = Icons.Rounded.AssignmentTurnedIn,
            contentDescription = "Add Fulfillment"
        )
    }

    BottomDrawerSheet(
        title = "Fulfillment",
        description = "Choose the type of fulfillment you're adding",
        show = dataAdditionState.showFulfillmentTransactionTypeBottomSheet,
        onDismissRequest = { dataAdditionViewModel.updateShowFulfillmentTransactionTypeBottomSheet(false) },
    ) {
        TransactionType.entries.filter {
            it == TransactionType.REPAYMENT ||
                    it == TransactionType.SETTLEMENT ||
                    it == TransactionType.ATTAIN
        }.forEach { type ->
            val label = stringResource(id = type.label)
            val parentType = when (type) {
                TransactionType.REPAYMENT -> TransactionType.LENT
                TransactionType.SETTLEMENT -> TransactionType.DEBT
                TransactionType.ATTAIN -> TransactionType.GOAL
                else -> null
            } ?: return@forEach
            val parentTypeLabel = stringResource(parentType.label)


            BottomDrawerSheetItem(
                title = "$parentTypeLabel $label",
                description = stringResource(id = type.description),
                icon = {
                    Icon(
                        painter = painterResource(id = type.icon),
                        contentDescription = label,
                        tint = colorResource(type.color)
                    )
                },
                onClick = {
                    dataAdditionViewModel.updateSelectedFulfillmentTransactionType(type)
                    dataAdditionViewModel.updateShowFulfillmentTransactionAdditionBottomSheet(true)
                    dataAdditionViewModel.updateShowFulfillmentTransactionTypeBottomSheet(false)
                },
            )
        }
    }

    // Show the transaction addition bottom sheet
    FulfillmentTransactionBottomDrawerSheet(
        dataAdditionViewModel = dataAdditionViewModel,
        dataAdditionState = dataAdditionState
    )
}

@Composable
fun FulfillmentTransactionBottomDrawerSheet(
    dataAdditionViewModel: DataAdditionViewModel,
    dataAdditionState: DataAdditionState,
) {
    val selectedTransactionType = dataAdditionState.selectedFulfillmentTransactionType ?: return
    
    // Map fulfillment type to parent transaction type
    val parentType = when (selectedTransactionType) {
        TransactionType.REPAYMENT -> TransactionType.LENT
        TransactionType.SETTLEMENT -> TransactionType.DEBT
        TransactionType.ATTAIN -> TransactionType.GOAL
        else -> null
    }

    val transactions by remember(parentType) {
        if (parentType != null) {
            dataAdditionViewModel.fetchTransactionByType(parentType)
        } else {
            MutableStateFlow(DataState.Success(emptyList<Transaction>()))
        }
    }.collectAsStateWithLifecycle()

    val transactionValidationState = when {
        dataAdditionState.isFulfillmentValid is TransactionFieldState.Error -> {
            dataAdditionState.isFulfillmentValid
        }

        dataAdditionState.isAmountCorrect is TransactionFieldState.Error -> {
            dataAdditionState.isAmountCorrect
        }

        else -> {
            TransactionFieldState.Initial
        }
    }

    val selectedTypeLabel = stringResource(id = selectedTransactionType.label)

    BottomDrawerSheet(
        title = selectedTypeLabel,
        description = stringResource(id = selectedTransactionType.description),
        show = dataAdditionState.showFulfillmentTransactionAdditionBottomSheet,
        transactionType = selectedTransactionType,
        onDismissRequest = dataAdditionViewModel::reset
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TransactionAmountField(
                state = dataAdditionState.amount,
                placeholder = "0.0",
                isAmountCorrect = transactionValidationState,
                updateIsAmountCorrect = dataAdditionViewModel::updateIsAmountCorrect,
                displayState = dataAdditionState.currentAmount,
                updateDisplayState = dataAdditionViewModel::updateCorrectAmount,
                transactionName = parentType?.let { stringResource(id = it.label) },
                transactions = when (val state = transactions) {
                    is DataState.Success -> state.data
                    else -> emptyList()
                },
                colorResId = selectedTransactionType.color,
                onSetItem = { transaction ->
                    dataAdditionViewModel.updateSelectedParentTransaction(transaction)
                    dataAdditionViewModel.updateIsFulfillmentValid(TransactionFieldState.Initial)
                },
            )

            if (
                selectedTransactionType !in listOf(
                    TransactionType.GOAL,
                    TransactionType.ACHIEVEMENT
                )
            ) {

                if (selectedTransactionType != TransactionType.ATTAIN) {
                    TransactionAffectAmount(
                        colorResId = selectedTransactionType.color,
                        isAffectingAmount = dataAdditionState.isAffectingAmount,
                        onCheckedChange = dataAdditionViewModel::updateIsAffectingAmount
                    )
                    TransactionNoteField(
                        title = "Note",
                        description = "Add more details (optional)",
                        state = dataAdditionState.note,
                        displayText = dataAdditionState.currentNote,
                        onDisplayTextChange = dataAdditionViewModel::updateCorrectNote,
                        placeholder = "note...",
                        colorResId = selectedTransactionType.color,
                    )
                }


                TransactionDateField(
                    title = selectedTypeLabel,
                    colorResId = selectedTransactionType.color,
                    localDateState = dataAdditionState.localDateCreatedAt,
                    onLocalDateChange = dataAdditionViewModel::updateLocalDateCreatedAt
                )

                TransactionTimeField(
                    title = selectedTypeLabel,
                    colorResId = selectedTransactionType.color,
                    localTime = dataAdditionState.localTimeCreatedAt,
                    onLocalTimeChange = dataAdditionViewModel::updateLocalTimeCreatedAt
                )

                if (selectedTransactionType != TransactionType.ATTAIN) {
                    AccountField(
                        colorResId = selectedTransactionType.color,
                        selectedAccount = dataAdditionState.selectedAccount,
                        accounts = dataAdditionState.accounts,
                        onAccountSelected = dataAdditionViewModel::updateSelectedAccount
                    )
                }

                TransactionButtons(
                    colorResId = selectedTransactionType.color,
                    modifier = Modifier.padding(vertical = 16.dp),
                    transactionType = selectedTransactionType,
                    isErrors = dataAdditionState.isAmountCorrect is TransactionFieldState.Error ||
                            dataAdditionState.isFulfillBtnClick && dataAdditionState.selectedParentTransaction == null ||
                            dataAdditionState.isFulfillmentValid is TransactionFieldState.Error ||
                            (if (selectedTransactionType == TransactionType.GOAL)
                                dataAdditionState.isStartNotEqualToEndDateTime is TransactionFieldState.Error
                            else false),
                    isLoading = dataAdditionState.isSaving,
                    onClick = dataAdditionViewModel::addFulfillmentTransaction
                )
            }
        }
    }

    AddAccountDialog(
        show = dataAdditionState.showAddAccountDialog,
        color = colorResource(id = selectedTransactionType.color),
        onDismiss = { dataAdditionViewModel.updateShowAddAccountDialog(false) },
        onAddAccount = dataAdditionViewModel::addAccount
    )
}