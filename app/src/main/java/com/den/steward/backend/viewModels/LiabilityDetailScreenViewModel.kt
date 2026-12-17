package com.den.steward.backend.viewModels

import android.content.Context
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.backend.states.DataState
import com.den.steward.backend.states.liabilityDetailScreenState.LiabilityDetailUiState
import com.den.steward.backend.useCase.AddDataUseCase
import com.den.steward.backend.useCase.DataDeletionUseCase
import com.den.steward.backend.useCase.DataFetchUseCase
import com.den.steward.backend.useCase.UpdateTransactionUseCase
import com.den.steward.ui.components.fields.TransactionFieldState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject


@HiltViewModel
class LiabilityDetailScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val deletionUseCase: DataDeletionUseCase,
    private val addDataUseCase: AddDataUseCase,
    val updateTransaction: UpdateTransactionUseCase,
    private val dataFetchUseCase: DataFetchUseCase
) : ViewModel() {
    private val _liabilityDetailUiState = MutableStateFlow(LiabilityDetailUiState())
    val liabilityDetailUiState = _liabilityDetailUiState.asStateFlow()
    private val transactionFlows = ConcurrentHashMap<String, StateFlow<DataState<Transaction>>>()
    val dataUpdateState = updateTransaction.dataUpdateState

    fun getTransaction(transactionId: String): StateFlow<DataState<Transaction>> {
        return transactionFlows.getOrPut(transactionId) {
            dataFetchUseCase.fetchAllTransactions
                .map { dataState ->
                    when (dataState) {
                        is DataState.Success -> {
                            val found = dataState.data.firstOrNull { it.id == transactionId }
                            if (found != null) {
                                DataState.Success(found)
                            } else {
                                val fetched =
                                    dataFetchUseCase.getTransaction(transactionId).getOrNull()
                                if (fetched != null) {
                                    DataState.Success(fetched)
                                } else {
                                    DataState.Error("Liability not found")
                                }
                            }
                        }

                        is DataState.Error -> DataState.Error(dataState.message)
                        is DataState.Loading -> DataState.Loading
                    }
                }
                .distinctUntilChanged()
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000),
                    initialValue = DataState.Loading
                )
        }
    }

    fun fetchFulfillmentTransactions(
        transaction: Transaction,
        fulfillment: TransactionType
    ): StateFlow<DataState<List<Transaction>>> {
        return dataFetchUseCase.fetchAllFulfillment(
            transaction,
            fulfillmentType = fulfillment
        )
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = DataState.Loading
            )
    }

    fun onUpdateTransaction() {
        viewModelScope.launch {
            if (updateTransaction.updateTransaction()) {
                updateTransaction.onReset()
            }
        }
    }

    fun reset() {
        val newState = LiabilityDetailUiState()

        // Clear the edit buffer of each TextFieldState
        newState.amount.clearText()

        _liabilityDetailUiState.value = newState
    }

    // ===================== Delete =====================
    fun deleteTransaction(transactionToBeDeleted: SnapshotStateList<Transaction>? = null) {
        viewModelScope.launch {
            val transaction =
                liabilityDetailUiState.value.selectedTransactionToDelete ?: return@launch
            runCatching {
                deletionUseCase.deleteTransaction(transaction)
            }.onSuccess {
                transactionToBeDeleted?.removeIf { it.id == transaction.id }
            }
        }

        // Reset the state
        updateSelectedTransactionToDelete(null)
        updateOpenDeleteDialog(false)
    }

    fun updateCorrectAmount(amount: String) {
        val amountValue = amount.toDoubleOrNull()
        val isValid = amount.isNotEmpty() && amountValue != null && amountValue > 0.0
        _liabilityDetailUiState.update {
            it.copy(
                currentAmount = amount,
                isAmountCorrect = if (isValid) TransactionFieldState.Success else TransactionFieldState.Initial
            )
        }
    }

    fun updateLocalDateCreatedAt(localDateCreatedAt: LocalDate) {
        _liabilityDetailUiState.update { it.copy(localDateCreatedAt = localDateCreatedAt) }
    }

    fun updateLocalTimeCreatedAt(localTimeCreatedAt: LocalTime) {
        _liabilityDetailUiState.update { it.copy(localTimeCreatedAt = localTimeCreatedAt) }
    }

    fun updateShowFulfillmentTransactionAdditionBottomSheet(show: Boolean) {
        _liabilityDetailUiState.update { it.copy(showFulfillmentTransactionAdditionBottomSheet = show) }
    }

    fun updateSelectedTransactionToDelete(transaction: Transaction?) {
        _liabilityDetailUiState.update {
            it.copy(
                selectedTransactionToDelete = transaction,
                openDeleteDialog = transaction != null
            )
        }
    }

    fun updateOpenDeleteDialog(show: Boolean) {
        _liabilityDetailUiState.update {
            it.copy(openDeleteDialog = show)
        }
    }

    fun updateOpenDeleteAllDialog(show: Boolean) {
        _liabilityDetailUiState.update {
            it.copy(openDeleteAllDialog = show)
        }
    }

    fun updateSelectedTransaction(transaction: Transaction?) {
        updateTransaction.updateSelectedTransaction(transaction = transaction)
    }
}