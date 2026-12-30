// Glory be to name of the LORD GOD
package com.den.steward.backend.entitles

import androidx.compose.runtime.Stable

@Stable
data class AmountExchange(
    val id: String = "",
    val amount: Double = 0.0,
    val fromAccount: AccountType = AccountType(),
    val toAccount: AccountType = AccountType()
) {
    val toMap: Map<String, Any>
        get() {
            return mapOf(
                "id" to id,
                "amount" to amount,
                "fromAccount" to fromAccount.toMap,
                "toAccount" to toAccount.toMap
            )
        }
}
