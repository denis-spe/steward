package com.den.steward.backend.useCase

import android.util.Log
import com.den.steward.backend.entitles.AccountType
import com.den.steward.backend.entitles.AmountExchange
import com.den.steward.backend.entitles.Recurrence
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.backend.services.service.Account
import com.den.steward.backend.services.service.Storage
import com.den.steward.backend.viewModels.DataTransferToViewModel
import com.den.steward.helper.toLocalDateTime
import javax.inject.Inject

class AddDataUseCase @Inject constructor(
    private val accountService: Account,
    private val storageService: Storage,
    private val goalToolUseCase: GoalToolUseCase
) {
    private val userId get() = accountService.currentUserId

    companion object {
        private const val TAG = "AddDataUseCase"
    }

    suspend fun addAccountType(accountType: AccountType): Result<String> {
        return storageService.addAccountType(userId, accountType)
    }

    suspend fun addAmountExchange(amountExchange: AmountExchange): Result<String> {
        return storageService.addAmountExchange(userId, amountExchange)
    }

    suspend fun addFulfillment(transactionId: String, fulfillment: Transaction) {
        storageService.addFulfillment(userId, transactionId, fulfillment)
    }

    suspend fun addTransaction(dataTransferToViewModel: DataTransferToViewModel) {
        val amount = dataTransferToViewModel.amount.toDoubleOrNull() ?: 0.0

        Log.d(TAG, "addTransaction: type=${dataTransferToViewModel.transactionType.name}, amount=$amount")

        val transaction = try {
            when (dataTransferToViewModel.transactionType) {
                TransactionType.EARNINGS -> Transaction.Earnings(
                    label = dataTransferToViewModel.label,
                    amount = amount,
                    note = dataTransferToViewModel.note,
                    createdAt = dataTransferToViewModel.createdAt,
                    paymentMethod = dataTransferToViewModel.paymentMethod,
                    accountType = dataTransferToViewModel.accountType,
                    affectAmount = dataTransferToViewModel.isAffectingAmount ?: false,
                    selectedIcon = dataTransferToViewModel.selectedIcon.icon
                )
                TransactionType.EXPENSE -> Transaction.Expense(
                    label = dataTransferToViewModel.label,
                    amount = amount,
                    note = dataTransferToViewModel.note,
                    createdAt = dataTransferToViewModel.createdAt,
                    paymentMethod = dataTransferToViewModel.paymentMethod,
                    accountType = dataTransferToViewModel.accountType,
                    affectAmount = dataTransferToViewModel.isAffectingAmount ?: false,
                    selectedIcon = dataTransferToViewModel.selectedIcon.icon
                )
                TransactionType.LENT -> Transaction.Lent(
                    label = dataTransferToViewModel.label,
                    amount = amount,
                    note = dataTransferToViewModel.note,
                    createdAt = dataTransferToViewModel.createdAt,
                    paymentMethod = dataTransferToViewModel.paymentMethod,
                    accountType = dataTransferToViewModel.accountType,
                    affectAmount = dataTransferToViewModel.isAffectingAmount ?: false,
                    selectedIcon = dataTransferToViewModel.selectedIcon.icon
                )
                TransactionType.DEBT -> Transaction.Debt(
                    label = dataTransferToViewModel.label,
                    amount = amount,
                    note = dataTransferToViewModel.note,
                    createdAt = dataTransferToViewModel.createdAt,
                    paymentMethod = dataTransferToViewModel.paymentMethod,
                    accountType = dataTransferToViewModel.accountType,
                    affectAmount = dataTransferToViewModel.isAffectingAmount ?: false,
                    selectedIcon = dataTransferToViewModel.selectedIcon.icon
                )
                TransactionType.SAVINGS -> Transaction.Savings(
                    label = dataTransferToViewModel.label,
                    amount = amount,
                    note = dataTransferToViewModel.note,
                    createdAt = dataTransferToViewModel.createdAt,
                    paymentMethod = dataTransferToViewModel.paymentMethod,
                    accountType = dataTransferToViewModel.accountType,
                    affectAmount = dataTransferToViewModel.isAffectingAmount ?: false,
                    selectedIcon = dataTransferToViewModel.selectedIcon.icon
                )
                TransactionType.GOAL -> {
                    val localTime = dataTransferToViewModel.endAt.toLocalDateTime()
                        .toLocalTime()

                    val endAt = if (dataTransferToViewModel.repeatable is Recurrence.OnDays) {
                        val millis = dataTransferToViewModel.repeatable.toMillis(localTime)
                            .sorted()
                        millis.first()
                    } else {
                        dataTransferToViewModel.endAt
                    }

                    Transaction.Goal(
                        label = dataTransferToViewModel.label,
                        value = amount,
                        note = dataTransferToViewModel.note,
                        createdAt = dataTransferToViewModel.createdAt,
                        startedAt = dataTransferToViewModel.startedAt,
                        endAt = endAt,
                        repeatable = dataTransferToViewModel.repeatable,
                        selectedIcon = dataTransferToViewModel.selectedIcon.icon
                    )
                }
                TransactionType.PLAN -> Transaction.Plan(
                    label = dataTransferToViewModel.label,
                    initialValue = amount,
                    note = dataTransferToViewModel.note,
                    createdAt = dataTransferToViewModel.createdAt,
                    selectedIcon = dataTransferToViewModel.selectedIcon.icon
                )

                TransactionType.EXCHANGE -> Transaction.Exchange(
                    label = dataTransferToViewModel.label,
                    amount = amount,
                    note = dataTransferToViewModel.note,
                    createdAt = dataTransferToViewModel.createdAt,
                    from = dataTransferToViewModel.fromPaymentMethod,
                    to = dataTransferToViewModel.toPaymentMethod
                )

                else -> throw IllegalArgumentException("Invalid transaction type: ${dataTransferToViewModel.transactionType}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception building transaction for type=${dataTransferToViewModel.transactionType.name}", e)
            null
        } ?: return


        val result = try {
            Log.d(TAG, "Starting addTransaction for type: ${transaction.type.name} (user: $userId)")
            storageService.addTransaction(userId, transaction)
        } catch (e: Exception) {
            Log.e(TAG, "Exception in addTransaction for type: ${transaction.type.name}", e)
            Result.failure(e)
        }
        
        if (result.isSuccess) {
            val transactionId = result.getOrThrow()
            Log.i(TAG, "Transaction saved successfully: $transactionId")
            if (transaction is Transaction.Goal) {
                Log.i(TAG, "Scheduling Goal worker for $transactionId")
                goalToolUseCase.schedule(transactionId, transaction.endAt, transaction.repeatable)
            }
        } else {
            Log.e(TAG, "Failed to save transaction: ${result.exceptionOrNull()?.message}")
        }
    }
}