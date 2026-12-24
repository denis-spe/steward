package com.den.steward.helper

import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.entitles.Transaction.Achievement
import com.den.steward.backend.entitles.Transaction.Attain
import com.den.steward.backend.entitles.Transaction.Debt
import com.den.steward.backend.entitles.Transaction.Earnings
import com.den.steward.backend.entitles.Transaction.Exchange
import com.den.steward.backend.entitles.Transaction.Expense
import com.den.steward.backend.entitles.Transaction.Goal
import com.den.steward.backend.entitles.Transaction.Lent
import com.den.steward.backend.entitles.Transaction.Plan
import com.den.steward.backend.entitles.Transaction.PlanFulfillment
import com.den.steward.backend.entitles.Transaction.Repayment
import com.den.steward.backend.entitles.Transaction.Savings
import com.den.steward.backend.entitles.Transaction.Settlement
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue

val Transaction.toMap: MutableMap<String, Any>
    get() {
        val mapping = mutableMapOf(
            "id" to this.id,
            "type" to this.type.name,
            "createdAt" to if (this.createdAt < System.currentTimeMillis() - 1000) {
                Timestamp(java.util.Date(this.createdAt))
            } else {
                FieldValue.serverTimestamp()
            }
        )

        when(this) {

            is Exchange -> {
                mapping["amount"] = this.amount
                mapping["label"] = this.label
                mapping["note"] = this.note
                mapping["to"] = this.to.name
                mapping["from"] = this.from.name
            }

            is Earnings -> {
                mapping["amount"] = this.amount
                mapping["label"] = this.label
                mapping["note"] = this.note
                mapping["paymentMethod"] = this.paymentMethod.name
                mapping["affectAmount"] = this.affectAmount
                mapping["selectedIcon"] = this.getSelectedIcon.name
                mapping["accountName"] = this.accountType.accountName
                mapping["accountIconName"] = this.accountType.accountIconName
            }

            is Expense -> {
                mapping["amount"] = this.amount
                mapping["label"] = this.label
                mapping["note"] = this.note
                mapping["paymentMethod"] = this.paymentMethod.name
                mapping["affectAmount"] = this.affectAmount
                mapping["selectedIcon"] = this.getSelectedIcon.name
                mapping["accountName"] = this.accountType.accountName
                mapping["accountIconName"] = this.accountType.accountIconName
            }

            is Lent -> {
                mapping["amount"] = this.amount
                mapping["label"] = this.label
                mapping["note"] = this.note
                mapping["paymentMethod"] = this.paymentMethod.name
                mapping["affectAmount"] = this.affectAmount
                mapping["selectedIcon"] = this.getSelectedIcon.name
                mapping["accountName"] = this.accountType.accountName
                mapping["accountIconName"] = this.accountType.accountIconName
            }

            is Debt -> {
                mapping["amount"] = this.amount
                mapping["label"] = this.label
                mapping["note"] = this.note
                mapping["paymentMethod"] = this.paymentMethod.name
                mapping["affectAmount"] = this.affectAmount
                mapping["selectedIcon"] = this.getSelectedIcon.name
                mapping["accountName"] = this.accountType.accountName
                mapping["accountIconName"] = this.accountType.accountIconName
            }

            is Savings -> {
                mapping["amount"] = this.amount
                mapping["label"] = this.label
                mapping["note"] = this.note
                mapping["paymentMethod"] = this.paymentMethod.name
                mapping["affectAmount"] = this.affectAmount
                mapping["selectedIcon"] = this.getSelectedIcon.name
                mapping["accountName"] = this.accountType.accountName
                mapping["accountIconName"] = this.accountType.accountIconName
            }

            is Goal -> {
                mapping["value"] = this.value
                mapping["label"] = this.label
                mapping["note"] = this.note
                mapping["goalType"] = this.goalType.name
                mapping["status"] = this.status.name
                mapping["repeatable"] = this.repeatable.toMap
                mapping["startedAt"] = Timestamp(java.util.Date(this.startedAt))
                mapping["endAt"] = Timestamp(java.util.Date(this.endAt))
                mapping["selectedIcon"] = this.getSelectedIcon.name
            }

            is Attain -> {
                mapping["value"] = this.value
            }

            is Settlement -> {
                mapping["amount"] = this.amount
                mapping["label"] = this.label
                mapping["note"] = this.note
                mapping["paymentMethod"] = this.paymentMethod.name
                mapping["affectAmount"] = this.affectAmount
                mapping["accountName"] = this.accountType.accountName
                mapping["accountIconName"] = this.accountType.accountIconName
            }

            is Repayment -> {
                mapping["amount"] = this.amount
                mapping["label"] = this.label
                mapping["note"] = this.note
                mapping["paymentMethod"] = this.paymentMethod.name
                mapping["affectAmount"] = this.affectAmount
                mapping["accountName"] = this.accountType.accountName
                mapping["accountIconName"] = this.accountType.accountIconName
            }

            is Achievement -> {
                mapping["value"] = this.value
                mapping["status"] = this.status.name
                mapping["startAt"] = Timestamp(java.util.Date(this.startAt))
                mapping["endAt"] = Timestamp(java.util.Date(this.endAt))
            }

            is Plan -> {
                mapping["initialValue"] = this.initialValue
                mapping["label"] = this.label
                mapping["note"] = this.note
                mapping["plannedAt"] = Timestamp(java.util.Date(this.plannedAt))
                mapping["endAt"] = Timestamp(java.util.Date(this.endAt))
                mapping["status"] = this.status.name
                mapping["selectedIcon"] = this.getSelectedIcon.name
            }

            is PlanFulfillment -> {
                mapping["value"] = this.value
                mapping["label"] = this.label
                mapping["note"] = this.note
                mapping["status"] = this.status.name
                mapping["fulfillmentType"] = this.fulfillmentType.name
            }
        }
        return mapping
    }
