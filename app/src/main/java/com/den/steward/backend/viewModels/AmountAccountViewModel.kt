package com.den.steward.backend.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.den.steward.backend.entitles.AccountType
import com.den.steward.backend.entitles.AmountExchange
import com.den.steward.backend.states.AccountUiState
import com.den.steward.backend.states.DataNotifier
import com.den.steward.backend.states.DataState
import com.den.steward.backend.useCase.AddDataUseCase
import com.den.steward.backend.useCase.DataDeletionUseCase
import com.den.steward.backend.useCase.DataFetchUseCase
import com.den.steward.backend.useCase.UpdateDateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AmountAccountViewModel @Inject constructor(
    private val deletionUseCase: DataDeletionUseCase,
    private val updateDateUseCase: UpdateDateUseCase,
    private val addDataUseCase: AddDataUseCase,
    dataFetchUseCase: DataFetchUseCase
) : ViewModel() {
    private val _accountUiState = MutableStateFlow(AccountUiState())
    val accountUiState = _accountUiState.asStateFlow()

    val accountTypes = dataFetchUseCase.fetchAllAccountTypes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DataState.Loading
        )

    fun setSelectedAccountTypeToDelete(accountType: AccountType?) {
        _accountUiState.value = _accountUiState.value.copy(
            selectedAccountTypeToDelete = accountType
        )
    }

    fun setSelectedAccountTypeToUpdate(accountType: AccountType?) {
        _accountUiState.value = _accountUiState.value.copy(
            selectedAccountTypeToUpdate = accountType
        )
    }

    fun updateShowAddAccountBottomSheet(show: Boolean) {
        _accountUiState.value = _accountUiState.value.copy(
            showAddAccountBottomSheet = show
        )
    }

    fun updateShowExchangeAmountBottomSheet(show: Boolean) {
        _accountUiState.value = _accountUiState.value.copy(
            showExchangeAmountBottomSheet = show
        )
    }

    fun addAmountAccount(accountType: AccountType) {
        if (accountType.accountName.isBlank() ||
            accountType.accountIconName.isBlank()
        ) return

        viewModelScope.launch {
            addDataUseCase.addAccountType(accountType)
        }
    }

    fun deleteAccount() {
        val accountUiStateValue = _accountUiState.value
        val toDelete = accountUiStateValue.selectedAccountTypeToDelete ?: return
        if (toDelete.id.isBlank()) return

        viewModelScope.launch {
            deletionUseCase.deleteAccountType(toDelete.id)
        }
    }

    fun updateAccountType() {
        val accountUiStateValue = _accountUiState.value
        val toUpdate = accountUiStateValue.selectedAccountTypeToUpdate ?: return
        if (toUpdate.id.isBlank()) return

        viewModelScope.launch {
            updateDateUseCase.updateAccountType(
                toUpdate.id,
                toUpdate
            )
        }
    }


    fun exchangeAmount(
        exchangeValue: Double,
        fromAccount: AccountType,
        toAccount: AccountType
    ): Boolean {
        val message = when {
            exchangeValue <= 0.0 -> {
                "Exchange amount must be greater than 0"
            }

            fromAccount.id == toAccount.id -> {
                "Cannot exchange to the same account"
            }

            fromAccount.amount < exchangeValue -> {
                "Insufficient funds"
            }

            else -> null
        }

        if (message == null) {
            viewModelScope.launch {
                addDataUseCase.addAmountExchange(
                    AmountExchange(
                        fromAccount = fromAccount,
                        toAccount = toAccount,
                        amount = exchangeValue
                    )
                )
                updateShowExchangeAmountBottomSheet(false)
            }
            _accountUiState.update {
                it.copy(
                    notifier = DataNotifier(
                        text = "Successfully exchanged",
                    )
                )
            }
            return true
        } else {
            _accountUiState.update {
                it.copy(
                    notifier = DataNotifier(
                        text = message,
                    )
                )
            }
            return false
        }
    }
}