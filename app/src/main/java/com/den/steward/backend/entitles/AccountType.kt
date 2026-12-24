// Love the LORD your GOD with all your soul and with all your mind and love
// your neighbor as yourself
package com.den.steward.backend.entitles

import androidx.compose.runtime.Stable
import com.den.steward.R

@Stable
data class AccountType(
    val id: String = "",
    val accountName: String = "",
    val accountIconName: String = "",
    var amount: Double = 0.0
) {
    companion object {
        val icons = mapOf(
            "Cash" to R.drawable.cash,
            "Credit card" to R.drawable.credit_card,
            "Savings" to R.drawable.savings_2,
            "ATM" to R.drawable.atm,
            "Payment" to R.drawable.payment_2,
            "Money Transfer" to R.drawable.money_transfer,
            "Account" to R.drawable.account
        )
    }

    val toMap: Map<String, String>
        get() {
            return mapOf(
                "accountName" to accountName,
                "accountIconName" to accountIconName
            )
        }

    val icon: Int get() = icons[this.accountIconName] ?: R.drawable.cash
}
