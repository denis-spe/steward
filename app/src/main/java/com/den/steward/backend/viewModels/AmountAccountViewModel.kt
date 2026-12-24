package com.den.steward.backend.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.den.steward.backend.entitles.AccountType
import com.den.steward.backend.states.DataState
import com.den.steward.backend.useCase.AddDataUseCase
import com.den.steward.backend.useCase.DataFetchUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class AmountAccountViewModel @Inject constructor(
    private val addDataUseCase: AddDataUseCase,
    private val dataFetchUseCase: DataFetchUseCase
) : ViewModel() {
    val accountTypes = dataFetchUseCase.fetchAllAccountTypes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DataState.Loading
        )

    fun addAmountAccount(accountType: AccountType) {
        viewModelScope.launch {
            addDataUseCase.addAccountType(accountType)
        }
    }
}