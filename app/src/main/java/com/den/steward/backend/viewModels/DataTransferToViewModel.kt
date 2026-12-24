package com.den.steward.backend.viewModels

import androidx.compose.runtime.Immutable
import com.den.steward.backend.entitles.AccountType
import com.den.steward.backend.entitles.PaymentMethod
import com.den.steward.backend.entitles.Recurrence
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.helper.toEpochMillis
import com.den.steward.ui.components.SelectedIcon
import java.time.LocalDateTime

@Immutable
data class DataTransferToViewModel(
    val transactionType: TransactionType,
    val label: String = "",
    val amount: String = "0.0",
    val note: String = "",
    val createdAt: Long,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val accountType: AccountType = AccountType(),
    val endAt: Long = LocalDateTime.now().toEpochMillis(),
    val startedAt: Long = LocalDateTime.now().toEpochMillis(),
    val repeatable: Recurrence = Recurrence.NONE,
    val isAffectingAmount: Boolean? = null,
    val selectedIcon: SelectedIcon = SelectedIcon(),
    val fromPaymentMethod: PaymentMethod = PaymentMethod.CARD,
    val toPaymentMethod: PaymentMethod = PaymentMethod.CASH,
)