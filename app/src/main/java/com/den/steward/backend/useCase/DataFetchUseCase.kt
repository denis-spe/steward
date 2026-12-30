// Glory be to LORD our GOD
package com.den.steward.backend.useCase

import com.den.steward.backend.entitles.AccountType
import com.den.steward.backend.entitles.AccountTypes
import com.den.steward.backend.entitles.AmountExchange
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.backend.services.service.Account
import com.den.steward.backend.services.service.Storage
import com.den.steward.backend.states.DataState
import com.den.steward.helper.calculateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private data class AccountTypeData(
    val accountTypes: List<AccountType>,
    val transactions: DataState<List<Transaction>>,
    val amountExchange: List<AmountExchange>
)

class DataFetchUseCase @Inject constructor(
    accountService: Account,
    private val storageService: Storage
) {
    private val userId = accountService.currentUserId

    val fetchAllTransactions = storageService.fetchAllTransactions(userId)
        // Safety net: guarantees this flow emits something immediately, even if the
        // upstream StorageService flow stalls for some other reason (a new/uncached
        // Firestore listener, a slow cold start, etc). Without this, a stall upstream
        // means the collector (ViewModel/UI) never receives ANY value — not success,
        // not error — and is left on its initial loading state indefinitely.
        .distinctUntilChanged()
        .map { result ->
            val originalTransactions = result.getOrThrow()

            val dataList = buildList {
                originalTransactions.forEach { transaction ->
                    add(transaction)
                    when (transaction) {
                        is Transaction.Lent -> {
                            transaction.repayment.forEach { add(it.copy(lent = transaction)) }
                        }
                        is Transaction.Debt -> {
                            transaction.settlement.forEach { add(it.copy(debt = transaction)) }
                        }
                        is Transaction.Goal -> {
                            transaction.attain.forEach { add(it.copy(goal = transaction)) }
                        }
                        else -> {}
                    }
                }
            }

            DataState.Success(dataList) as DataState<List<Transaction>>
        }
        .catch { e ->
            // 4. Provide a fallback for null messages
            emit(DataState.Error(e.message ?: "An unknown error occurred"))
        }.flowOn(Dispatchers.IO)

    val fetchAllAccountTypes: Flow<DataState<List<AccountType>>> =
        combine(
            storageService.fetchAllAccountTypes(userId),
            storageService.fetchAllAmountExchange(userId),
            fetchAllTransactions
        ) { accountTypesResult, amountExchangeResult, transactionsState ->
            AccountTypeData(
                accountTypesResult.getOrNull().orEmpty(),
                transactionsState,
                amountExchangeResult.getOrNull().orEmpty()
            )
        }
            .distinctUntilChanged()
            .map { (accountTypesResult, transactionsState, amountExchange) ->
                when (transactionsState) {
                    is DataState.Error -> DataState.Error(transactionsState.message)
                    is DataState.Loading -> DataState.Loading
                    is DataState.Success -> {
                        val dbAccounts = accountTypesResult
                        val transactions = transactionsState.data
                        val txAccountTypes = transactions.mapNotNull { it.getAccountType }
                            .filter { it.accountName.isNotBlank() }

                        val allAccounts = (dbAccounts + txAccountTypes)
                            .distinctBy { it.accountName.trim().lowercase() }

                        val transactionsByAccount = transactions.groupBy {
                            it.getAccountType?.accountName?.trim()?.lowercase()
                        }

                        val fromExchangesByAccount = amountExchange.groupBy {
                            it.fromAccount.accountName.trim().lowercase()
                        }
                        val toExchangesByAccount = amountExchange.groupBy {
                            it.toAccount.accountName.trim().lowercase()
                        }

                        val updatedAccounts = allAccounts.map { account ->
                            val key = account.accountName.trim().lowercase()
                            val flow = if (account.accountType == AccountTypes.SAVINGS) {
                                transactionsByAccount[key].orEmpty()
                                    .filter { it.type == TransactionType.SAVINGS }
                                    .sumOf { it.getAmountOrValue ?: 0.0 }
                            } else {
                                transactionsByAccount[key].orEmpty().calculateFlow
                            }

                            val addedFromExchange =
                                toExchangesByAccount[key].orEmpty().sumOf { it.amount }
                            val subtractedFromExchange =
                                fromExchangesByAccount[key].orEmpty().sumOf { it.amount }
                            val totalAmount =
                                (account.amount + flow + addedFromExchange) - subtractedFromExchange

                            account.copy(
                                amount = totalAmount,
                            )
                        }

                        DataState.Success(updatedAccounts)
                    }
                }
            }
            .catch { e ->
                emit(DataState.Error(e.message ?: "An unknown error occurred"))
            }.flowOn(Dispatchers.IO)

    suspend fun getTransaction(transactionId: String): Result<Transaction?> {
        return storageService.getTransaction(userId, transactionId)
    }

    fun fetchAllFulfillment(
        transaction: Transaction,
        fulfillmentType: TransactionType? = null
    ): Flow<DataState<List<Transaction>>> {
        return storageService.fetchTransactionFulfillment(
            userId,
            transaction,
            fulfillmentType = fulfillmentType
        )
            .distinctUntilChanged()
            .map {
                val originalTransactions = it.getOrThrow()
                DataState.Success(originalTransactions) as DataState<List<Transaction>>
            }
            .catch { e ->
                // 4. Provide a fallback for null messages
                emit(DataState.Error(e.message ?: "An unknown error occurred"))
            }.flowOn(Dispatchers.IO)
    }
}