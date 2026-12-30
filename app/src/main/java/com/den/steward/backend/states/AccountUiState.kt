// Grace and truth came through JESUS Our LORD
package com.den.steward.backend.states

import androidx.compose.runtime.Stable
import com.den.steward.backend.entitles.AccountType

@Stable
data class AccountUiState(
    val showAddAccountBottomSheet: Boolean = false,
    val showExchangeAmountBottomSheet: Boolean = false,
    val selectedAccountTypeToDelete: AccountType? = null,
    val selectedAccountTypeToUpdate: AccountType? = null,
    val notifier: DataNotifier? = null
)
