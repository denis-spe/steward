// Love the LORD your GOD with all your soul and with all your mind and love
// your neighbor as yourself
package com.den.steward.backend.entitles

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import com.den.steward.R


@Stable
data class AccountType(
    val id: String = "",
    val accountName: String = "",
    val accountIconName: String = "",
    val accountType: AccountTypes = AccountTypes.CURRENT,
    var amount: Double = 0.0,
) {
    companion object {
        val icons = mapOf(
            "Cash" to R.drawable.cash,
            "Credit card" to R.drawable.credit_card,
            "Savings" to R.drawable.savings_2,
            "ATM" to R.drawable.atm,
            "Payment" to R.drawable.payment_2,
            "Money Transfer" to R.drawable.money_transfer,
            "Account" to R.drawable.account,
            "Anonymous" to R.drawable.cash
        )
    }

    fun colorFormKey(
        saturation: Float = 0.65f,
        lightness: Float = 0.5f
    ): Color {
        val hue = Math.floorMod(id.hashCode(), 360).toFloat()
        return Color.hsl(
            hue,
            saturation.coerceIn(0f, 1f),
            lightness.coerceIn(0f, 1f)
        )
    }

    val toMap: Map<String, Any>
        get() {
            return mapOf(
                "id" to id,
                "accountName" to accountName,
                "accountIconName" to accountIconName,
                "accountType" to accountType.name,
                "amount" to amount,
            )
        }

    val toUpdateMap: Map<String, Any>
        get() {
            return mapOf(
                "id" to id,
                "accountName" to accountName,
                "accountIconName" to accountIconName,
                "accountType" to accountType.name,
            )
        }

    val icon: Int get() = icons[this.accountIconName] ?: R.drawable.cash
}
