// Glory be to the name LORD GOD
package com.den.steward.ui.screens.detailScreen.liabilityDetailScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.backend.viewModels.LiabilityDetailScreenViewModel
import com.den.steward.helper.formatResult
import com.den.steward.ui.components.bottomDrawerSheet.BottomDrawerSheet
import com.den.steward.ui.components.fields.TransactionAffectAmount
import com.den.steward.ui.components.fields.TransactionAmountField
import com.den.steward.ui.components.fields.TransactionDateField
import com.den.steward.ui.components.fields.TransactionFieldState
import com.den.steward.ui.components.fields.TransactionNoteField
import com.den.steward.ui.components.fields.TransactionPaymentMethodField
import com.den.steward.ui.components.fields.TransactionTimeField
import com.den.steward.ui.components.transactionbuttons.TransactionButtons

@Composable
fun LiabilityDetailScreenAddFulfillment(
    transaction: Transaction,
    viewModel: LiabilityDetailScreenViewModel
) {
    val liabilityDetailUiState by viewModel.liabilityDetailUiState.collectAsStateWithLifecycle()
    val fulfillTransactionType = when (transaction.type) {
        TransactionType.LENT -> TransactionType.REPAYMENT
        TransactionType.DEBT -> TransactionType.SETTLEMENT
        else -> null
    }

    if (fulfillTransactionType == null) return

    if (!liabilityDetailUiState.showFulfillmentTransactionAdditionBottomSheet) return

    // Map fulfillment type to parent transaction type
    val parentType = transaction.type


    val transactionValidationState = when {
        liabilityDetailUiState.isFulfillmentValid is TransactionFieldState.Error -> {
            liabilityDetailUiState.isFulfillmentValid
        }

        liabilityDetailUiState.isAmountCorrect is TransactionFieldState.Error -> {
            liabilityDetailUiState.isAmountCorrect
        }

        else -> {
            TransactionFieldState.Initial
        }
    }

    val selectedTypeLabel = stringResource(id = fulfillTransactionType.label)

    BottomDrawerSheet(
        title = selectedTypeLabel,
        description = stringResource(id = fulfillTransactionType.description),
        show = true,
        transactionType = fulfillTransactionType,
        onDismissRequest = viewModel::reset
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TransactionAmountField(
                state = liabilityDetailUiState.amount,
                placeholder = transaction.getRemaining?.formatResult ?: "0.0",
                isAmountCorrect = transactionValidationState,
                updateIsAmountCorrect = viewModel::updateIsAmountCorrect,
                displayState = liabilityDetailUiState.currentAmount,
                updateDisplayState = viewModel::updateCorrectAmount,
                transactionName = stringResource(id = parentType.label),
                colorResId = fulfillTransactionType.color,
            )


            TransactionAffectAmount(
                colorResId = fulfillTransactionType.color,
                isAffectingAmount = liabilityDetailUiState.isAffectingAmount,
                onCheckedChange = viewModel::updateIsAffectingAmount
            )
            TransactionNoteField(
                title = "Note",
                description = "Add more details (optional)",
                state = liabilityDetailUiState.note,
                displayText = liabilityDetailUiState.currentNote,
                onDisplayTextChange = viewModel::updateCorrectNote,
                placeholder = "note...",
                colorResId = fulfillTransactionType.color,
            )


            TransactionDateField(
                title = selectedTypeLabel,
                colorResId = fulfillTransactionType.color,
                localDateState = liabilityDetailUiState.localDateCreatedAt,
                onLocalDateChange = viewModel::updateLocalDateCreatedAt
            )

            TransactionTimeField(
                title = selectedTypeLabel,
                colorResId = fulfillTransactionType.color,
                localTime = liabilityDetailUiState.localTimeCreatedAt,
                onLocalTimeChange = viewModel::updateLocalTimeCreatedAt
            )

            TransactionPaymentMethodField(
                colorResId = fulfillTransactionType.color,
                selectedPaymentMethod = liabilityDetailUiState.paymentMethod,
                onPaymentMethodChange = viewModel::updatePaymentMethod
            )



            TransactionButtons(
                colorResId = fulfillTransactionType.color,
                modifier = Modifier.padding(vertical = 16.dp),
                transactionType = fulfillTransactionType,
                isErrors = liabilityDetailUiState.isAmountCorrect is TransactionFieldState.Error ||
                        liabilityDetailUiState.isFulfillBtnClick ||
                        liabilityDetailUiState.isFulfillmentValid is TransactionFieldState.Error,
                isLoading = liabilityDetailUiState.isSaving,
                onClick = {
                    viewModel.addFulfillmentTransaction(transaction)
                }
            )
        }
    }
}