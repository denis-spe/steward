// Glory be to LORD our GOD
package com.den.steward.backend.states.todayTabState

import androidx.compose.runtime.Immutable
import com.den.steward.backend.entitles.AccountType
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Immutable
data class BalanceStatStates(
    val flow: Double = 0.0,
    val accountTypes: ImmutableList<AccountType> = persistentListOf()
)