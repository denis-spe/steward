// Bless be the name of LORD GOD
package com.den.steward.backend.states.liabilityDetailScreenState

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Immutable
import com.den.steward.backend.entitles.PaymentMethod
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.states.DataNotifier
import com.den.steward.ui.components.fields.TransactionFieldState
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@Immutable
data class LiabilityDetailUiState(
    val currentLiabilityTransaction: Transaction? = null,
    val selectedTransactionToDelete: Transaction? = null,
    val openDeleteDialog: Boolean = false,
    val openDeleteAllDialog: Boolean = false,

    // Transaction amount
    val amount: TextFieldState = TextFieldState(),
    val currentAmount: String = "",
    val isAmountCorrect: TransactionFieldState = TransactionFieldState.Initial,

    val isFulfillmentValid: TransactionFieldState = TransactionFieldState.Initial,

    // Transaction date and time created at
    val localDateCreatedAt: LocalDate = LocalDate.now(),
    val localTimeCreatedAt: LocalTime = LocalTime.now(),
    val localDateTimeCreatedAt: LocalDateTime = localDateCreatedAt.atTime(localTimeCreatedAt),

    val dataNotifier: DataNotifier? = null,

    // Is saving transaction
    val isSaving: Boolean = false,

    val isFulfillBtnClick: Boolean = false,

    val showFulfillmentTransactionAdditionBottomSheet: Boolean = false,
    val isStartNotEqualToEndDateTime: TransactionFieldState = TransactionFieldState.Initial,

    // Transaction payment method
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,

    // Transaction affect amount
    val isAffectingAmount: Boolean = true,

    // Transaction note
    val note: TextFieldState = TextFieldState(),
    val currentNote: String = "",

    )
