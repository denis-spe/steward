package com.den.steward.backend.entitles

import androidx.compose.runtime.Stable
import com.den.steward.R

val accountsMap = mapOf(
    "Cash" to R.drawable.cash,
    "Credit Card" to R.drawable.credit_card
)

@Stable
data class Account(
    val name: String = "Cash",
    val icon: Int = R.drawable.cash
) {
    val label: String get() = name

    companion object {
        val CASH = Account("Cash", R.drawable.cash)
        val CARD = Account("Credit Card", R.drawable.credit_card)

        val presets: List<Account> = listOf(CASH, CARD)

        fun fromName(rawName: String?): Account {
            if (rawName.isNullOrBlank()) return CASH
            return when (rawName.trim().lowercase()) {
                "card", "credit card", "credit_card" -> CARD
                "cash" -> CASH
                else -> {
                    val iconRes = accountsMap[rawName] ?: CASH.icon
                    Account(name = rawName, icon = iconRes)
                }
            }
        }
    }
}

typealias PaymentMethod = Account
