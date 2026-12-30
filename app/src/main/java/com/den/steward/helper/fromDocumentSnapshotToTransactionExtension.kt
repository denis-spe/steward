// Grace and truth came through JESUS
package com.den.steward.helper

import android.util.Log
import com.den.steward.R
import com.den.steward.backend.entitles.Account
import com.den.steward.backend.entitles.AccountType
import com.den.steward.backend.entitles.AccountTypes
import com.den.steward.backend.entitles.AmountExchange
import com.den.steward.backend.entitles.GoalStatus
import com.den.steward.backend.entitles.GoalType
import com.den.steward.backend.entitles.LiabilitiesStatus
import com.den.steward.backend.entitles.PlanStatus
import com.den.steward.backend.entitles.Recurrence
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.ui.components.icons
import com.google.firebase.firestore.DocumentSnapshot

private val goalTypeMap = GoalType.entries.associateBy { it.name }
private val goalStatusMap = GoalStatus.entries.associateBy { it.name }
private val transactionTypeMap = TransactionType.entries.associateBy { it.name }
private val liabilitiesStatusMap = LiabilitiesStatus.entries.associateBy { it.name }
private val planStatusMap = PlanStatus.entries.associateBy { it.name }

private fun getDefaultIconIntForType(type: String): Int = when (type) {
    TransactionType.GOAL.name -> R.drawable.tag_goal
    TransactionType.PLAN.name -> R.drawable.account
    TransactionType.EARNINGS.name -> R.drawable.earnings_2
    TransactionType.EXPENSE.name -> R.drawable.expense_2
    TransactionType.LENT.name -> R.drawable.pay_date
    TransactionType.DEBT.name -> R.drawable.debt_2
    TransactionType.SAVINGS.name -> R.drawable.savings_2
    else -> R.drawable.apple
}

private fun DocumentSnapshot.resolveSelectedIconInt(type: String): Int {
    val raw = get("selectedIcon")
    if (raw is String && raw.isNotBlank()) {
        val mappedRes = icons[raw]
        if (mappedRes != null) return mappedRes
    }
    // Legacy documents stored raw integer IDs from older builds.
    // Because AAPT2 re-indexes integer IDs on every compilation, old numeric IDs in Firestore
    // now point to different drawables. We fall back to the default icon for the transaction type.
    return getDefaultIconIntForType(type)
}

fun DocumentSnapshot.getDoubleOrNull(field: String): Double? {
    val value = get(field) ?: return null
    return when (value) {
        is Number -> value.toDouble()
        is String -> value.toDoubleOrNull()
        else -> null
    }
}

fun DocumentSnapshot.getBooleanOrFalse(field: String): Boolean {
    val value = get(field) ?: return false
    return when (value) {
        is Boolean -> value
        is String -> value.toBooleanStrictOrNull() ?: false
        else -> false
    }
}

val DocumentSnapshot.toAccountType: AccountType
    get() {
        val idField = getString("id")
        val accountId = if (!idField.isNullOrBlank() && reference.parent.id == "Accounts") {
            idField
        } else if (reference.parent.id == "Accounts") {
            this.id
        } else {
            getString("accountId") ?: ""
        }

        val rawAccountName = getString("accountName")
            ?.takeIf { it.isNotBlank() }
            ?: getString("paymentMethod")
            ?: getString("account")
            ?: ""

        val normalizedAccount = Account.fromName(rawAccountName)
        val finalAccountName =
            if (getString("accountName").isNullOrBlank() && rawAccountName.isNotBlank()) {
                normalizedAccount.name
            } else {
                rawAccountName
            }

        val iconName = getString("accountIconName")
            ?.takeIf { it.isNotBlank() }
            ?: AccountType.icons.keys.firstOrNull { it.equals(finalAccountName, ignoreCase = true) }
            ?: when (normalizedAccount) {
                Account.CARD -> "Credit card"
                Account.CASH -> "Cash"
                else -> "Cash"
            }

        return AccountType(
            id = accountId,
            accountName = finalAccountName,
            accountIconName = iconName,
            accountType = getString("accountType")?.let { name ->
                runCatching { AccountTypes.valueOf(name) }.getOrNull()
            } ?: AccountTypes.CURRENT,
            amount = getDoubleOrNull("amount") ?: 0.0,
        )
    }

@Suppress("UNCHECKED_CAST")
fun Map<String, Any>?.toAccountTypeFromMap(): AccountType {
    if (this == null) return AccountType()
    val id = get("id") as? String ?: ""
    val name = get("accountName") as? String ?: ""
    val icon = get("accountIconName") as? String ?: ""
    val typeStr = get("accountType") as? String
    val type = typeStr?.let { runCatching { AccountTypes.valueOf(it) }.getOrNull() }
        ?: AccountTypes.CURRENT
    val amount = (get("amount") as? Number)?.toDouble() ?: 0.0

    return AccountType(
        id = id,
        accountName = name,
        accountIconName = icon,
        accountType = type,
        amount = amount,
    )
}

val DocumentSnapshot.toAmountExchange: AmountExchange
    get() {
        val id = this.id
        val amount = getDoubleOrNull("amount") ?: 0.0

        @Suppress("UNCHECKED_CAST")
        val fromMap = get("fromAccount") as? Map<String, Any>

        @Suppress("UNCHECKED_CAST")
        val toMap = get("toAccount") as? Map<String, Any>

        return AmountExchange(
            id = id,
            amount = amount,
            fromAccount = fromMap.toAccountTypeFromMap(),
            toAccount = toMap.toAccountTypeFromMap()
        )
    }

val DocumentSnapshot.toTransaction: Transaction?
    get() {
        val id = this.id
        val label = getString("label") ?: ""
        val type = getString("type") ?: ""
        val note = getString("note") ?: ""
        val createdAt = getTimestamp("createdAt")?.toDate()?.time ?: System.currentTimeMillis()
        val affectAmount = getBooleanOrFalse("affectAmount")
        val amount = getDoubleOrNull("amount") ?: 0.0
        val paymentMethodStr = getString("paymentMethod") ?: getString("account")
        val paymentMethod = Account.fromName(paymentMethodStr)
        val selectedIcon = resolveSelectedIconInt(type)

        return when (type) {
            TransactionType.EXCHANGE.name -> {
                val from = Account.fromName(getString("from"))
                val to = Account.fromName(getString("to"))

                Transaction.Exchange(
                    id = id,
                    label = label,
                    note = note,
                    createdAt = createdAt,
                    from = from,
                    to = to,
                    amount = amount
                )
            }

            TransactionType.GOAL.name -> {
                val value = getDoubleOrNull("value") ?: 0.0
                val goalType = getString("goalType")?.let { name ->
                    goalTypeMap[name]
                } ?: GoalType.AMOUNT
                val startedAt = getTimestamp("startedAt")?.toDate()?.time ?: createdAt
                val endAt = getTimestamp("endAt")?.toDate()?.time ?: createdAt
                val repeatable = toRecurrence

                Transaction.Goal(
                    id = id,
                    label = label,
                    value = value,
                    note = note,
                    goalType = goalType,
                    startedAt = startedAt,
                    endAt = endAt,
                    createdAt = createdAt,
                    repeatable = repeatable,
                    selectedIcon = selectedIcon
                )
            }

            TransactionType.ATTAIN.name -> {
                val value = getDoubleOrNull("value") ?: 0.0
                val goalId = reference.parent.parent?.id ?: ""
                Transaction.Attain(
                    id = id,
                    value = value,
                    createdAt = createdAt,
                    goal = Transaction.Goal(id = goalId)
                )
            }

            TransactionType.ACHIEVEMENT.name -> {
                val value = getDoubleOrNull("value") ?: 0.0
                val startAt = getTimestamp("startAt")?.toDate()?.time ?: createdAt
                val endAt = getTimestamp("endAt")?.toDate()?.time ?: createdAt
                val status = getString("status")?.let { name ->
                    goalStatusMap[name]
                } ?: GoalStatus.NOT_STARTED
                val goalId = reference.parent.parent?.id ?: ""
                Transaction.Achievement(
                    id = id,
                    value = value,
                    createdAt = createdAt,
                    startAt = startAt,
                    endAt = endAt,
                    status = status,
                    goal = Transaction.Goal(id = goalId)
                )
            }

            TransactionType.EARNINGS.name -> {
                Transaction.Earnings(
                    id = id,
                    label = label,
                    amount = amount,
                    note = note,
                    createdAt = createdAt,
                    paymentMethod = paymentMethod,
                    affectAmount = affectAmount,
                    selectedIcon = selectedIcon,
                    accountType = toAccountType
                )
            }

            TransactionType.EXPENSE.name -> {
                Transaction.Expense(
                    id = id,
                    label = label,
                    amount = amount,
                    note = note,
                    createdAt = createdAt,
                    paymentMethod = paymentMethod,
                    affectAmount = affectAmount,
                    selectedIcon = selectedIcon,
                    accountType = toAccountType
                )
            }

            TransactionType.SAVINGS.name -> {
                Transaction.Savings(
                    id = id,
                    label = label,
                    amount = amount,
                    note = note,
                    createdAt = createdAt,
                    paymentMethod = paymentMethod,
                    affectAmount = affectAmount,
                    selectedIcon = selectedIcon,
                    accountType = toAccountType
                )
            }

            TransactionType.LENT.name -> {
                Transaction.Lent(
                    id = id,
                    label = label,
                    amount = amount,
                    note = note,
                    createdAt = createdAt,
                    paymentMethod = paymentMethod,
                    affectAmount = affectAmount,
                    selectedIcon = selectedIcon,
                    accountType = toAccountType
                )
            }

            TransactionType.DEBT.name -> {
                Transaction.Debt(
                    id = id,
                    label = label,
                    amount = amount,
                    note = note,
                    createdAt = createdAt,
                    paymentMethod = paymentMethod,
                    affectAmount = affectAmount,
                    selectedIcon = selectedIcon,
                    accountType = toAccountType
                )
            }

            TransactionType.SETTLEMENT.name -> {
                val parentId = reference.parent.parent?.id ?: ""
                Transaction.Settlement(
                    id = id,
                    label = label,
                    amount = amount,
                    note = note,
                    createdAt = createdAt,
                    paymentMethod = paymentMethod,
                    affectAmount = affectAmount,
                    debt = Transaction.Debt(id = parentId),
                    accountType = toAccountType
                )
            }

            TransactionType.REPAYMENT.name -> {
                val parentId = reference.parent.parent?.id ?: ""
                Transaction.Repayment(
                    id = id,
                    label = label,
                    amount = amount,
                    note = note,
                    createdAt = createdAt,
                    paymentMethod = paymentMethod,
                    affectAmount = affectAmount,
                    lent = Transaction.Lent(id = parentId),
                    accountType = toAccountType
                )
            }

            TransactionType.PLAN.name -> {
                val initialValue = getDoubleOrNull("initialValue") ?: 0.0
                val plannedAt = getTimestamp("plannedAt")?.toDate()?.time ?: createdAt
                val endAt = getTimestamp("endAt")?.toDate()?.time ?: createdAt
                val status = getString("status")?.let { name ->
                    planStatusMap[name]
                } ?: PlanStatus.NOT_YET

                Transaction.Plan(
                    id = id,
                    label = label,
                    initialValue = initialValue,
                    note = note,
                    createdAt = createdAt,
                    plannedAt = plannedAt,
                    endAt = endAt,
                    status = status,
                    selectedIcon = selectedIcon
                )
            }

        TransactionType.PLAN_FULFILLMENT.name -> {
            val planId = reference.parent.parent?.id ?: ""
            val fulfillmentType = getString("fulfillmentType")?.let { name ->
                transactionTypeMap[name]
            } ?: TransactionType.EARNINGS
            val value = getDoubleOrNull("value") ?: 0.0
            val status = getString("status")?.let { name ->
                planStatusMap[name]
            } ?: PlanStatus.NOT_YET

            Transaction.PlanFulfillment(
                id = id,
                label = label,
                value = value,
                note = note,
                createdAt = createdAt,
                fulfillmentType = fulfillmentType,
                plan = Transaction.Plan(id = planId),
                status = status
            )
        }

        else -> {
            Log.w("ToTransaction", "Unknown transaction type '$type' on document ${this.id}, dropping")
            null
        }
    }
}

val DocumentSnapshot.toRecurrence: Recurrence
    get() = Recurrence.fromMap(get("repeatable"))

