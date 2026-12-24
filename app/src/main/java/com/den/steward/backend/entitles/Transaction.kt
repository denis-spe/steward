package com.den.steward.backend.entitles

import androidx.compose.runtime.Stable
import com.den.steward.R
import com.den.steward.backend.states.Affected
import com.den.steward.helper.calculateFlow
import com.den.steward.helper.formatToAmount
import com.den.steward.helper.title
import com.den.steward.helper.toLocalDateTime
import com.den.steward.ui.components.SelectedIcon
import com.den.steward.ui.components.icons
import java.time.LocalDateTime

@Stable
sealed class Transaction {
    abstract val id: String
    abstract val type: TransactionType
    abstract val createdAt: Long

    @Stable
    data class Plan(
        override val id: String = "",
        val label: String = "",
        val note: String = "",
        val initialValue: Double = 0.0,
        override val type: TransactionType = TransactionType.PLAN,
        override val createdAt: Long = System.currentTimeMillis(),
        val selectedIcon: Int = R.drawable.plan,
        val transactions: List<PlanFulfillment> = emptyList(),
        val plannedAt: Long = System.currentTimeMillis(),
        val endAt: Long = System.currentTimeMillis(),
        val status: PlanStatus = PlanStatus.NOT_YET,
    ) : Transaction() {
        val totalFulfillment: Double get() = transactions.sumOf { it.value }
    }

    @Stable
    data class PlanFulfillment(
        override val id: String = "",
        val label: String = "",
        val note: String = "",
        val value: Double = 0.0,
        val fulfillmentType: TransactionType = TransactionType.EARNINGS,
        override val type: TransactionType = TransactionType.PLAN_FULFILLMENT,
        override val createdAt: Long = System.currentTimeMillis(),
        val plan: Plan = Plan(),
        val status: PlanStatus = PlanStatus.PENDING,
    ) : Transaction()

    @Stable
    data class Exchange(
        override val id: String = "",
        val label: String = "",
        val note: String = "",
        override val type: TransactionType = TransactionType.EXCHANGE,
        override val createdAt: Long = System.currentTimeMillis(),
        val from: PaymentMethod = PaymentMethod.CARD,
        val to: PaymentMethod = PaymentMethod.CASH,
        val amount: Double = 0.0
    ) : Transaction()

    @Stable
    data class Earnings(
        override val id: String = "",
        val label: String = "",
        val note: String = "",
        val amount: Double = 0.0,
        override val type: TransactionType = TransactionType.EARNINGS,
        override val createdAt: Long = System.currentTimeMillis(),
        val selectedIcon: Int = R.drawable.earnings,
        val paymentMethod: PaymentMethod = PaymentMethod.CASH,
        val accountType: AccountType = AccountType(),
        val affectAmount: Boolean = false,
    ) : Transaction()

    @Stable
    data class Expense(
        override val id: String = "",
        val label: String = "",
        val note: String = "",
        val amount: Double = 0.0,
        override val type: TransactionType = TransactionType.EXPENSE,
        override val createdAt: Long = System.currentTimeMillis(),
        val selectedIcon: Int = R.drawable.expense,
        val paymentMethod: PaymentMethod = PaymentMethod.CASH,
        val accountType: AccountType = AccountType(),
        val affectAmount: Boolean = false,
    ) : Transaction()

    @Stable
    data class Savings(
        override val id: String = "",
        val label: String = "",
        val note: String = "",
        val amount: Double = 0.0,
        override val type: TransactionType = TransactionType.SAVINGS,
        override val createdAt: Long = System.currentTimeMillis(),
        val selectedIcon: Int = R.drawable.savings,
        val paymentMethod: PaymentMethod = PaymentMethod.CASH,
        val accountType: AccountType = AccountType(),
        val affectAmount: Boolean = false,
    ) : Transaction()

    @Stable
    data class Lent(
        override val id: String = "",
        val label: String = "",
        val note: String = "",
        val amount: Double = 0.0,
        override val type: TransactionType = TransactionType.LENT,
        val repayment: List<Repayment> = emptyList(),
        override val createdAt: Long = System.currentTimeMillis(),
        val selectedIcon: Int = R.drawable.lent,
        val paymentMethod: PaymentMethod = PaymentMethod.CASH,
        val affectAmount: Boolean = false,
        val liabilitiesStatus: LiabilitiesStatus = LiabilitiesStatus.UNPAID,
        val accountType: AccountType = AccountType(),
    ) : Transaction() {
        val totalRepayment: Double get() = repayment.sumOf { it.amount }
        val remainingAmount: Double get() = amount - totalRepayment
        val percentage: Double get() = if (amount > 0) (totalRepayment / amount) * 100 else 0.0

        val status: LiabilitiesStatus
            get() {
                return when {
                    remainingAmount <= 0.0 -> LiabilitiesStatus.PAID
                    remainingAmount == amount -> LiabilitiesStatus.UNPAID
                    else -> LiabilitiesStatus.PAYING
                }
            }
    }

    @Stable
    data class Debt(
        override val id: String = "",
        val label: String = "",
        val note: String = "",
        val amount: Double = 0.0,
        override val type: TransactionType = TransactionType.DEBT,
        val settlement: List<Settlement> = emptyList(),
        override val createdAt: Long = System.currentTimeMillis(),
        val selectedIcon: Int = R.drawable.debt,
        val paymentMethod: PaymentMethod = PaymentMethod.CASH,
        val accountType: AccountType = AccountType(),
        val affectAmount: Boolean = false,
        val liabilitiesStatus: LiabilitiesStatus = LiabilitiesStatus.UNPAID
    ) : Transaction() {
        val totalRefund: Double get() = settlement.sumOf { it.amount }
        val remainingAmount: Double get() = amount - totalRefund
        val percentage: Double get() = if (amount > 0) (totalRefund / amount) * 100 else 0.0

        val status: LiabilitiesStatus
            get() {
                return when {
                    remainingAmount <= 0.0 -> LiabilitiesStatus.PAID
                    remainingAmount == amount -> LiabilitiesStatus.UNPAID
                    else -> LiabilitiesStatus.PAYING
                }
            }
    }


    @Stable
    data class Settlement(
        override val id: String = "",
        val label: String = "",
        val note: String = "",
        val amount: Double = 0.0,
        override val type: TransactionType = TransactionType.SETTLEMENT,
        override val createdAt: Long = System.currentTimeMillis(),
        val paymentMethod: PaymentMethod = PaymentMethod.CASH,
        val accountType: AccountType = AccountType(),
        val affectAmount: Boolean = false,
        val debt: Debt = Debt()
    ) : Transaction()

    @Stable
    data class Repayment(
        override val id: String = "",
        val label: String = "",
        val note: String = "",
        val amount: Double = 0.0,
        override val type: TransactionType = TransactionType.REPAYMENT,
        override val createdAt: Long = System.currentTimeMillis(),
        val paymentMethod: PaymentMethod = PaymentMethod.CASH,
        val accountType: AccountType = AccountType(),
        val affectAmount: Boolean = false,
        val lentId: String = "",
        val lent: Lent = Lent()
    ) : Transaction()

    @Stable
    data class Goal(
        override val id: String = "",
        val label: String = "",
        val note: String = "",
        val value: Double = 0.0,
        override val type: TransactionType = TransactionType.GOAL,
        val attain: List<Attain> = emptyList(),
        val achievement: List<Achievement> = emptyList(),
        val goalType: GoalType = GoalType.AMOUNT,
        override val createdAt: Long = System.currentTimeMillis(),
        val selectedIcon: Int = R.drawable.tag_goal,
        val startedAt: Long = System.currentTimeMillis(),
        val endAt: Long = System.currentTimeMillis(),
        val repeatable: Recurrence = Recurrence.NONE,
        val accountType: AccountType = AccountType(),
    ) : Transaction() {
        val totalAttain get() = attain.sumOf { it.value }
        val remainingValue: Double
            get() {
                val remainder = value - totalAttain
                return if (remainder < 0) 0.0 else remainder
            }
        val totalAchievement get() = achievement.groupBy { it.status }
        val percentage: Double get() = if (value > 0) (totalAttain / value) * 100 else 0.0

        val isGoalExpired: Boolean
            get() {
                val now = LocalDateTime.now()
                return now.isAfter(endAt.toLocalDateTime())
            }

        val status: GoalStatus
            get() {
                val time = System.currentTimeMillis()
                return when {
                    remainingValue <= 0.0 -> GoalStatus.COMPLETED
                    time > endAt -> GoalStatus.FAILED
                    totalAttain == 0.0 && time < startedAt -> GoalStatus.NOT_STARTED
                    else -> GoalStatus.IN_PROGRESS
                }
            }
    }

    @Stable
    data class Attain(
        override val id: String = "",
        val value: Double = 0.0,
        override val type: TransactionType = TransactionType.ATTAIN,
        override val createdAt: Long = System.currentTimeMillis(),
        val goal: Goal = Goal()
    ) : Transaction()

    @Stable
    data class Achievement(
        override val id: String = "",
        val value: Double = 0.0,
        override val type: TransactionType = TransactionType.ACHIEVEMENT,
        override val createdAt: Long = System.currentTimeMillis(),
        val startAt: Long = System.currentTimeMillis(),
        val endAt: Long = System.currentTimeMillis(),
        val goal: Goal = Goal(),
        val status: GoalStatus = GoalStatus.NOT_STARTED
    ) : Transaction()

    val getLabel: String
        get() {
            return when (this) {
                is Earnings -> this.label.title
                is Expense -> this.label.title
                is Lent -> this.label.title
                is Debt -> this.label.title
                is Goal -> this.label.title
                is Settlement -> this.label.title
                is Repayment -> this.label.title
                is Attain -> "${this.goal.label.title} Attainment"
                is Achievement -> "${this.goal.label.title} Achievement"
                is Savings -> this.label.title
                is Plan -> this.label.title
                is PlanFulfillment -> this.label.title
                is Exchange -> this.label.title
            }
        }

    val getPaymentMethodOrNull: PaymentMethod?
        get() {
            return when (this) {
                is Earnings -> this.paymentMethod
                is Expense -> this.paymentMethod
                is Lent -> this.paymentMethod
                is Debt -> this.paymentMethod
                is Goal -> null
                is Settlement -> this.paymentMethod
                is Repayment -> this.paymentMethod
                is Savings -> this.paymentMethod
                is PlanFulfillment -> null
                is Plan -> null
                is Attain -> null
                is Achievement -> null
                is Exchange -> null
            }
        }

    val getAccountType: AccountType?
        get() {
            return when (this) {
                is Earnings -> this.accountType
                is Expense -> this.accountType
                is Lent -> this.accountType
                is Debt -> this.accountType
                is Goal -> this.accountType
                is Settlement -> this.accountType
                is Repayment -> this.accountType
                is Savings -> this.accountType
                is PlanFulfillment -> null
                is Plan -> null
                is Attain -> null
                is Achievement -> null
                is Exchange -> null
            }
        }

    val getNote: String
        get() {
            return when (this) {
                is Earnings -> this.note
                is Expense -> this.note
                is Lent -> this.note
                is Debt -> this.note
                is Goal -> this.note
                is Settlement -> this.note
                is Repayment -> this.note
                is Savings -> this.note
                is Plan -> this.note
                is PlanFulfillment -> "A plan fulfillment ${this.label}"
                is Attain -> "Attained ${this.value} of ${this.goal.value}"
                is Achievement -> "Achieved ${this.value} of ${this.goal.value}"
                is Exchange -> this.note
            }
        }
    val getAmountOrValue: Double?
        get() {
            return when (this) {
                is Earnings -> this.amount
                is Expense -> this.amount
                is Lent -> this.amount
                is Savings -> this.amount
                is Debt -> this.amount
                is Goal -> this.value
                is Settlement -> this.amount
                is Repayment -> this.amount
                is Attain -> this.value
                is Plan -> {
                    val initialAmount = this.initialValue
                    if (initialAmount > 0) {
                        initialAmount + this.transactions.calculateFlow
                    } else {
                        this.transactions.calculateFlow
                    }
                }

                is PlanFulfillment -> this.value
                is Achievement -> this.value
                is Exchange -> this.amount
            }
        }

    val getFormattedAmountOrValue: String
        get() {
            return when (this) {
                is Earnings -> this.amount.formatToAmount()
                is Expense -> this.amount.formatToAmount()
                is Lent -> this.amount.formatToAmount()
                is Debt -> this.amount.formatToAmount()
                is Savings -> this.amount.formatToAmount()
                is Goal -> {
                    if (this.goalType == GoalType.AMOUNT) this.value.formatToAmount()
                    else this.value.toString()
                }

                is Settlement -> this.amount.formatToAmount()
                is Repayment -> this.amount.formatToAmount()
                is Attain -> {
                    if (this.goal.goalType == GoalType.AMOUNT) this.value.formatToAmount()
                    else this.value.toString()
                }

                is Achievement -> {
                    if (this.goal.goalType == GoalType.AMOUNT) this.value.formatToAmount()
                    else this.value.toString()
                }

                is Plan -> (this.getAmountOrValue ?: this.initialValue).formatToAmount()
                is PlanFulfillment -> this.value.formatToAmount()
                is Exchange -> this.amount.formatToAmount()
            }
        }

    val getAffectedAmount: Affected?
        get() {
            val affectAmount = when (this) {
                is Earnings -> this.affectAmount
                is Expense -> this.affectAmount
                is Lent -> this.affectAmount
                is Debt -> this.affectAmount
                is Savings -> this.affectAmount
                is Goal -> null
                is Settlement -> this.affectAmount
                is Repayment -> this.affectAmount
                is Plan -> null
                is Attain -> null
                is Achievement -> null
                is PlanFulfillment -> null
                is Exchange -> null
            }

            if (affectAmount == null) return null
            return if (affectAmount) Affected.AFFECTED else Affected.NEUTRAL
        }

    val getIcon: Int
        get() {
            return when (this) {
                is Earnings -> this.selectedIcon
                is Expense -> this.selectedIcon
                is Lent -> this.selectedIcon
                is Debt -> this.selectedIcon
                is Goal -> this.selectedIcon
                is Savings -> this.selectedIcon
                is Plan -> this.selectedIcon
                is Attain -> this.goal.selectedIcon
                is Achievement -> this.goal.selectedIcon
                is Settlement -> this.debt.selectedIcon
                is Repayment -> this.lent.selectedIcon
                is PlanFulfillment -> this.plan.selectedIcon
                is Exchange -> R.drawable.ic_cash
            }
        }

    val getStatus: String?
        get() = when (this) {
            is Lent -> this.status.label
            is Goal -> this.status.label
            is Debt -> this.status.label
            is Plan -> this.status.label
            is Achievement -> this.status.label
            is PlanFulfillment -> this.status.label
            else -> null
        }

    val getStatusColor: Int
        get() {
            return when (this) {
                is Lent -> this.status.color
                is Debt -> this.status.color
                is Goal -> this.status.color
                is Plan -> this.status.color
                is Achievement -> this.status.color
                is PlanFulfillment -> this.status.color
                else -> this.type.color
            }
        }

    val getPercentage: Double?
        get() {
            return when (this) {
                is Lent -> this.percentage
                is Debt -> this.percentage
                is Goal -> this.percentage
                else -> null
            }
        }

    val getParentTransaction: Transaction?
        get() {
            return when (this) {
                is Settlement -> this.debt
                is Repayment -> this.lent
                is Attain -> this.goal
                is Achievement -> this.goal
                else -> null
            }
        }

    val getSelectedIcon: SelectedIcon
        get() {
            return run {
                val iconRes = this.getIcon
                val iconName = icons.entries.firstOrNull { (_, v) -> v == iconRes }?.key
                    ?: SelectedIcon().name
                SelectedIcon(
                    name = iconName,
                    icon = iconRes
                )
            }
        }

    val getFulfillmentTotalSum: Double?
        get() {
            return when (this) {
                is Debt -> {
                    this.totalRefund
                }

                is Lent -> {
                    this.totalRepayment
                }

                is Goal -> {
                    this.totalAttain
                }

                else -> null
            }
        }

    val getRemaining: Double?
        get() {
            return when (this) {
                is Debt -> {
                    if (this.remainingAmount < 0) 0.0
                    else this.remainingAmount
                }

                is Lent -> {
                    if (this.remainingAmount < 0) 0.0
                    else this.remainingAmount
                }

                is Goal -> {
                    if (this.remainingValue < 0) 0.0
                    else this.remainingValue
                }

                else -> null
            }
        }

    val getTotalFulfil: String
        get() {
            return when (this) {
                is Debt -> {
                    this.totalRefund.formatToAmount()
                }

                is Lent -> {
                    this.totalRepayment.formatToAmount()
                }

                else -> ""
            }
        }

    val getFulfillAverage: String
        get() {
            return when (this) {
                is Debt -> {
                    this.settlement.map { it.amount }.average().formatToAmount()
                }

                is Lent -> {
                    this.repayment.map { it.amount }.average().formatToAmount()
                }

                else -> ""
            }
        }
}