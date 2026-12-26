// Grace and truth came through JESUS CHRIST
package com.den.steward.backend.viewModels

import android.util.Log
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.den.steward.R
import com.den.steward.backend.entitles.AccountType
import com.den.steward.backend.entitles.GoalStatus
import com.den.steward.backend.entitles.PaymentMethod
import com.den.steward.backend.entitles.Recurrence
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.backend.states.DataAdditionState
import com.den.steward.backend.states.DataNotifier
import com.den.steward.backend.states.DataState
import com.den.steward.backend.useCase.AddDataUseCase
import com.den.steward.backend.useCase.DataFetchUseCase
import com.den.steward.helper.formatToAmount
import com.den.steward.helper.toEpochMillis
import com.den.steward.helper.toLocalDateTime
import com.den.steward.ui.components.SelectedIcon
import com.den.steward.ui.components.fields.TransactionFieldState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class DataAdditionViewModel @Inject constructor(
    private val addDataUseCase: AddDataUseCase,
    private val dataFetchUseCase: DataFetchUseCase
) : ViewModel() {
    companion object {
        private const val TAG = "DataAdditionViewModel"
    }

    // ==================== States ====================
    private val _dataAdditionState = MutableStateFlow(DataAdditionState())
    val dataAdditionState = _dataAdditionState.asStateFlow()

    init {
        viewModelScope.launch {
            dataFetchUseCase.fetchAllAccountTypes.collect { result ->
                if (result is DataState.Success) {
                    val customAccounts = result.data

                    if (customAccounts.isEmpty()) {
                        addAccount("Anonymous", "Anonymous")
                    }

                    val combined = customAccounts.distinctBy { it.accountName }
                    _dataAdditionState.update { state ->
                        val updatedSelected =
                            combined.find { it.accountName == state.selectedAccount.accountName }
                                ?: state.selectedAccount
                        state.copy(
                            accounts = combined,
                            selectedAccount = updatedSelected
                        )
                    }
                }
            }
        }
    }

    // ============= State updates ===========
    fun updateSelectedAccount(accountType: AccountType) {
        _dataAdditionState.update { state ->
            state.copy(
                selectedAccount = accountType,
                paymentMethod = com.den.steward.backend.entitles.Account.fromName(accountType.accountName)
            )
        }
    }

    fun updateShowAddAccountDialog(show: Boolean) {
        _dataAdditionState.update { it.copy(showAddAccountDialog = show) }
    }

    fun addAccount(accountName: String, accountIconName: String) {
        val name = accountName.trim()
        if (name.isEmpty()) return
        viewModelScope.launch {
            val newAccount = AccountType(accountName = name, accountIconName = accountIconName)
            val result = addDataUseCase.addAccountType(newAccount)
            if (result.isSuccess) {
                val accountWithId = newAccount.copy(id = result.getOrThrow())
                _dataAdditionState.update { state ->
                    val updatedAccounts =
                        (state.accounts + accountWithId).distinctBy { it.accountName }
                    state.copy(
                        accounts = updatedAccounts,
                        selectedAccount = accountWithId,
                        paymentMethod = com.den.steward.backend.entitles.Account.fromName(
                            accountWithId.accountName
                        ),
                        showAddAccountDialog = false
                    )
                }
            } else {
                Log.e(TAG, "Failed to add account: ${result.exceptionOrNull()?.message}")
            }
        }
    }
    /**
     * Updates the show transaction addition bottom sheet state
     * @param show The new value for showTransactionAdditionBottomSheet
     */
    fun updateShowTransactionAdditionBottomSheet(show: Boolean) {
        _dataAdditionState.update { it.copy(showTransactionAdditionBottomSheet = show) }
    }

    fun getDefaultIconForType(type: TransactionType?): SelectedIcon = when (type) {
        TransactionType.GOAL -> SelectedIcon("Target", R.drawable.tag_goal)
        TransactionType.PLAN -> SelectedIcon("Plan", R.drawable.account)
        TransactionType.EARNINGS -> SelectedIcon("Earnings", R.drawable.earnings_2)
        TransactionType.EXPENSE -> SelectedIcon("Expense", R.drawable.expense_2)
        TransactionType.LENT -> SelectedIcon("Lent", R.drawable.pay_date)
        TransactionType.DEBT -> SelectedIcon("Debt", R.drawable.debt_2)
        TransactionType.SAVINGS -> SelectedIcon("Savings", R.drawable.savings_2)
        TransactionType.REPAYMENT, TransactionType.SETTLEMENT -> SelectedIcon(
            "Payment",
            R.drawable.payment_2
        )

        TransactionType.ATTAIN -> SelectedIcon("Achievement", R.drawable.achievement)
        else -> SelectedIcon()
    }

    /**
     * Updates the show transaction type bottom sheet state
     * @param show The new value for showTransactionTypeBottomSheet
     */
    fun updateShowTransactionTypeBottomSheet(show: Boolean) {
        _dataAdditionState.update { it.copy(showTransactionTypeBottomSheet = show) }
    }

    /**
     * Updates the correct label field state
     * @param state The new value for transaction field state for label
     */
    fun updateIsLabelCorrect(state: TransactionFieldState) {
        _dataAdditionState.update { it.copy(isLabelCorrect = state) }
    }

    /**
     * Updates the transaction amount field state
     * @param state The new value for isAmountCorrect
     */
    fun updateIsAmountCorrect(state: TransactionFieldState) {
        _dataAdditionState.update { it.copy(isAmountCorrect = state) }
    }

    /**
     * Updates the transaction payment method
     * @param paymentMethod The new value for paymentMethod
     */
    fun updatePaymentMethod(paymentMethod: PaymentMethod) {
        _dataAdditionState.update { it.copy(paymentMethod = paymentMethod) }
    }

    /**
     * Updates the transaction affect amount
     * @param isAffectingAmount The new value for isAffectingAmount
     */
    fun updateIsAffectingAmount(isAffectingAmount: Boolean) {
        _dataAdditionState.update { it.copy(isAffectingAmount = isAffectingAmount) }
    }

    fun updateCorrectLabel(label: String) {
        _dataAdditionState.update { it.copy(
            currentLabel = label,
            isLabelCorrect = if (label.isNotEmpty()) TransactionFieldState.Success else TransactionFieldState.Initial
        ) }
    }

    fun updateCorrectNote(note: String) {
        _dataAdditionState.update { it.copy(currentNote = note) }
    }

    fun updateCorrectAmount(amount: String) {
        val amountValue = amount.toDoubleOrNull()
        val isValid = amount.isNotEmpty() && amountValue != null && amountValue > 0.0
        _dataAdditionState.update { it.copy(
            currentAmount = amount,
            isAmountCorrect = if (isValid) TransactionFieldState.Success else TransactionFieldState.Initial
        ) }
    }

    fun updateLocalDateCreatedAt(localDateCreatedAt: LocalDate) {
        _dataAdditionState.update { it.copy(localDateCreatedAt = localDateCreatedAt) }
    }

    fun updateLocalTimeCreatedAt(localTimeCreatedAt: LocalTime) {
        _dataAdditionState.update { it.copy(localTimeCreatedAt = localTimeCreatedAt) }
    }

    fun updateStartAt(startAt: LocalDateTime) {
        _dataAdditionState.update { it.copy(
            startAt = startAt,
            isStartNotEqualToEndDateTime = TransactionFieldState.Initial
        ) }
    }

    fun updateEndAt(endAt: LocalDateTime) {
        _dataAdditionState.update { it.copy(
            endAt = endAt,
            isStartNotEqualToEndDateTime = TransactionFieldState.Initial
        ) }
    }

    fun updateRecurrence(recurrence: Recurrence) {
        _dataAdditionState.update { it.copy(recurrence = recurrence) }
    }


    fun updateIsStartNotEqualToEndDateTime(isStartNotEqualToEndDateTime: TransactionFieldState) {
        _dataAdditionState.update { it.copy(isStartNotEqualToEndDateTime = isStartNotEqualToEndDateTime) }
    }

    fun updateMainBottomSheetState(show: Boolean) {
        _dataAdditionState.update { it.copy(showMainBottomSheet = show) }
    }

    fun onBottomDrawerSheetItemClick(transactionType: TransactionType) {
        _dataAdditionState.update { it.copy(
            showTransactionAdditionBottomSheet = true,
            showTransactionTypeBottomSheet = false,
            selectedTransactionType = transactionType,
            selectedIcon = getDefaultIconForType(transactionType)
        ) }
    }

    fun updateSelectedFulfillmentTransactionType(transactionType: TransactionType?) {
        _dataAdditionState.update { it.copy(selectedFulfillmentTransactionType = transactionType) }
    }

    fun updateSelectedPlanFulfillmentType(transactionType: TransactionType) {
        _dataAdditionState.update { it.copy(selectedPlanFulfillmentType = transactionType) }
    }

    fun updateSelectedParentTransaction(transaction: Transaction?) {
        _dataAdditionState.update { it.copy(selectedParentTransaction = transaction) }
    }

    fun updateShowFulfillmentTransactionAdditionBottomSheet(show: Boolean) {
        _dataAdditionState.update { it.copy(showFulfillmentTransactionAdditionBottomSheet = show) }
    }

    fun fetchTransactionByType(transactionType: TransactionType): StateFlow<DataState<List<Transaction>>> {
        return dataFetchUseCase.fetchAllTransactions
            .map { state ->
                if (state is DataState.Success) {
                    val transactions = state.data.filter { it.type == transactionType }
                        .filter {
                            when (it) {
                                is Transaction.Lent -> it.remainingAmount > 0.0
                                is Transaction.Debt -> it.remainingAmount > 0.0
                                is Transaction.Goal -> it.remainingValue > 0.0
                                else -> false
                            }
                        }
                    DataState.Success(transactions)
                } else {
                    state
                }
            }
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = DataState.Loading
            )
    }

    fun reset() {
        val currentState = _dataAdditionState.value
        val newState = DataAdditionState(
            accounts = currentState.accounts,
            selectedAccount = currentState.selectedAccount
        )

        // Clear the edit buffer of each TextFieldState
        newState.label.clearText()
        newState.amount.clearText()
        newState.note.clearText()

        _dataAdditionState.value = newState
    }

    fun updateShowFulfillmentTransactionTypeBottomSheet(expanded: Boolean) {
        _dataAdditionState.update { it.copy(showFulfillmentTransactionTypeBottomSheet = expanded) }
    }

    fun updateIsFulfillmentValid(transactionFieldState: TransactionFieldState) {
        _dataAdditionState.update {
            it.copy(
                isFulfillmentValid = transactionFieldState
            )
        }
    }

    fun updateSelectedIcon(selectedIcon: SelectedIcon) {
        _dataAdditionState.update {
            it.copy(
                selectedIcon = selectedIcon
            )
        }
    }

    // ============= Data Addition ===========
    fun addRampingTransaction() {
        val currentState = _dataAdditionState.value

        // Guard against multiple clicks
        if (currentState.isSaving) return

        // 1. Immediately update state to indicate saving and close the sheet
        // This provides instant feedback to the user and prevents double clicks
        _dataAdditionState.update { it.copy(
            isSaving = true,
            showTransactionAdditionBottomSheet = false,
            showMainBottomSheet = false
        ) }

        val isAmountInvalid = currentState.amount.text.isEmpty()

        if (isAmountInvalid) {
            _dataAdditionState.update {
                it.copy(
                    isAmountCorrect =  TransactionFieldState.Error("Amount cannot be empty or 0")
                )
            }
            return
        }

        val label = if (currentState.toPayment == PaymentMethod.CASH) {
            "Withdrawn"
        } else {
            "Deposited"
        }

        val amount = currentState.amount.text.toString().ifEmpty { currentState.currentAmount }
        val note = currentState.note.text.toString().ifEmpty { currentState.currentNote }
        val createdAt =
            currentState.localDateCreatedAt.atTime(currentState.localTimeCreatedAt).toEpochMillis()
        val transactionType = TransactionType.EXCHANGE
        val fromPaymentMethod = currentState.fromPayment
        val toPaymentMethod = currentState.toPayment

        // 2. Show notification INSTANTLY and reset UI input fields
        val notifier = DataNotifier(
            text = "Exchange to $toPaymentMethod ",
            icon = toPaymentMethod.icon,
            color = transactionType.color,
            amount = amount.toDoubleOrNull()?.formatToAmount() ?: ""
        )

        // 2. Reset the state IMMEDIATELY (wiping UI fields)
        reset()
        _dataAdditionState.update { it.copy(dataNotifier = notifier) }

        viewModelScope.launch {
            try {
                // 2. Perform the database operation
                addDataUseCase.addTransaction(
                    DataTransferToViewModel(
                        label = label,
                        amount = amount,
                        note = note,
                        createdAt = createdAt,
                        transactionType = transactionType,
                        fromPaymentMethod = fromPaymentMethod,
                        toPaymentMethod = toPaymentMethod
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error adding transaction of type EXCHANGE", e)
                // 4. In case of error, stop the loading state and maybe keep the sheet closed or notify user
                _dataAdditionState.update { it.copy(isSaving = false) }
            }
        }

        // 4. Automatically clear notification state after 4 seconds
        viewModelScope.launch {
            delay(4000.milliseconds)
            _dataAdditionState.update { it.copy(dataNotifier = null) }
        }
    }


    fun addCoreEntriesTransaction() {
        val currentState = _dataAdditionState.value
        
        // Guard against multiple clicks
        if (currentState.isSaving) return

        val isLabelEmpty = currentState.currentLabel.isEmpty()
        val amountValue = currentState.currentAmount.toDoubleOrNull()
        val isAmountInvalid = currentState.currentAmount.isEmpty() ||
                amountValue == null ||
                (amountValue == 0.0)
        val isGoalInvalid = currentState.selectedTransactionType == TransactionType.GOAL &&
                currentState.endAt.toEpochMillis() <= currentState.startAt.toEpochMillis()
        val isPlanType = currentState.selectedTransactionType == TransactionType.PLAN

        if ((isLabelEmpty) || (!isPlanType && isAmountInvalid) || isGoalInvalid) {
            _dataAdditionState.update { it.copy(
                isLabelCorrect = if (isLabelEmpty) TransactionFieldState.Error("Label cannot be empty") else TransactionFieldState.Success,
                isAmountCorrect = when {
                    isPlanType -> TransactionFieldState.Success
                    isAmountInvalid -> TransactionFieldState.Error("Amount cannot be empty or 0")
                    else -> TransactionFieldState.Success
                },
                isStartNotEqualToEndDateTime = if (isGoalInvalid) TransactionFieldState.Error("End time must be after start time") else TransactionFieldState.Success
            ) }
            return
        }

        // 1. Capture current values into local variables
        val transactionType = currentState.selectedTransactionType ?: return
        val labelText = currentState.label.text.toString().ifEmpty { currentState.currentLabel }
        val amountText = currentState.amount.text.toString().ifEmpty { currentState.currentAmount }
        val noteText = currentState.note.text.toString().ifEmpty { currentState.currentNote }
        val createdAt =
            currentState.localDateCreatedAt.atTime(currentState.localTimeCreatedAt).toEpochMillis()
        val paymentMethod = currentState.paymentMethod
        val isAffectingAmount = currentState.isAffectingAmount
        val startAt = currentState.startAt.toEpochMillis()
        val endAt = currentState.endAt.toEpochMillis()
        val recurrence = currentState.recurrence
        val selectedIcon = currentState.selectedIcon
        val selectedAccount = currentState.selectedAccount
        val fromPayment = currentState.fromPayment
        val toPayment = currentState.toPayment

        // 2. Show notification INSTANTLY and reset UI input fields
        val notifier = DataNotifier(
            text = "$labelText added successfully",
            icon = selectedIcon.icon,
            color = transactionType.color,
            amount = amountText.toDoubleOrNull()?.formatToAmount() ?: ""
        )

        reset()
        _dataAdditionState.update { it.copy(dataNotifier = notifier) }

        // 3. Perform asynchronous database operation in background
        viewModelScope.launch {
            try {
                addDataUseCase.addTransaction(
                    DataTransferToViewModel(
                        label = labelText,
                        amount = amountText,
                        note = noteText,
                        createdAt = createdAt,
                        paymentMethod = paymentMethod,
                        accountType = selectedAccount,
                        isAffectingAmount = isAffectingAmount,
                        transactionType = transactionType,
                        startedAt = startAt,
                        endAt = endAt,
                        repeatable = recurrence,
                        selectedIcon = selectedIcon,
                        fromPaymentMethod = fromPayment,
                        toPaymentMethod = toPayment
                    )
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error adding transaction of type $transactionType", e)
            }
        }

        // 4. Automatically clear notification state after 4 seconds
        viewModelScope.launch {
            delay(4000.milliseconds)
            _dataAdditionState.update { it.copy(dataNotifier = null) }
        }
    }

    fun addFulfillmentTransaction() {
        _dataAdditionState.update { it.copy(isFulfillmentValid = TransactionFieldState.Initial) }

        val currentState = _dataAdditionState.value
        val amountText = currentState.amount.text.toString()
        val noteText = currentState.note.text.toString()

        if (currentState.isSaving || currentState.selectedParentTransaction == null) {
            _dataAdditionState.update {
                it.copy(
                    isFulfillBtnClick = true,
                    isSaving = false,
                    isFulfillmentValid = TransactionFieldState.Error("Select transaction to fulfill")
                )
            }
            return
        }

        val amountValue = amountText.toDoubleOrNull()
        val isAmountInvalid = amountText.isEmpty() || amountValue == null || amountValue == 0.0

        if (isAmountInvalid) {
            _dataAdditionState.update { it.copy(
                isAmountCorrect = TransactionFieldState.Error("Amount cannot be empty or 0")
            ) }
            return
        }

        val parent = currentState.selectedParentTransaction
        val createdAt = currentState.localDateCreatedAt.atTime(currentState.localTimeCreatedAt).toEpochMillis()

        val fulfillment = try {
            when (currentState.selectedFulfillmentTransactionType) {
                TransactionType.REPAYMENT -> {
                    if (parent !is Transaction.Lent) throw IllegalArgumentException("Parent must be Lent")
                    Transaction.Repayment(
                        amount = amountValue,
                        createdAt = createdAt,
                        lent = parent,
                        paymentMethod = currentState.paymentMethod,
                        accountType = currentState.selectedAccount,
                        affectAmount = currentState.isAffectingAmount,
                        label = "${parent.label} repayment",
                        note = noteText
                    )
                }

                TransactionType.SETTLEMENT -> {
                    if (parent !is Transaction.Debt) throw IllegalArgumentException("Parent must be Debt")
                    Transaction.Settlement(
                        amount = amountValue,
                        createdAt = createdAt,
                        debt = parent,
                        paymentMethod = currentState.paymentMethod,
                        accountType = currentState.selectedAccount,
                        affectAmount = currentState.isAffectingAmount,
                        label = "${parent.label} settlement",
                        note = noteText
                    )
                }

                TransactionType.ATTAIN -> {
                    if (parent !is Transaction.Goal) throw IllegalArgumentException("Parent must be Goal")
                    if (amountValue <= 0.0) throw IllegalArgumentException("Amount must be greater than 0")
                    if (parent.status == GoalStatus.COMPLETED) throw IllegalArgumentException("Goal is already completed")
                    if (parent.status == GoalStatus.FAILED) throw IllegalArgumentException("Goal is already failed")
                    if (createdAt.toLocalDateTime().isAfter(parent.endAt.toLocalDateTime()))
                        throw IllegalArgumentException("Creation time can not be greater then deadline time")

                    Transaction.Attain(
                        value = amountValue,
                        createdAt = createdAt,
                        goal = parent
                    )
                }
                else -> throw IllegalArgumentException("Invalid fulfillment type")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error building fulfillment transaction", e)
            _dataAdditionState.update {
                it.copy(
                    isSaving = false,
                    isFulfillmentValid = TransactionFieldState.Error(e.message ?: "Invalid fulfillment")
                )
            }
            return
        }

        // Immediately update state to indicate saving and close the sheet with instant notification
        val notifier = DataNotifier(
            text = "${currentState.selectedFulfillmentTransactionType.name.lowercase().replaceFirstChar { it.uppercase() }} added successfully",
            icon = parent.getSelectedIcon.icon,
            amount = amountValue.formatToAmount()
        )

        reset()
        _dataAdditionState.update { it.copy(dataNotifier = notifier) }

        viewModelScope.launch {
            try {
                // Perform the database operation
                addDataUseCase.addFulfillment(
                    parent.id,
                    fulfillment
                )

            } catch (e: Exception) {
                Log.e(TAG, "Error adding fulfillment transaction", e)
                _dataAdditionState.update { it.copy(isSaving = false) }
            }
        }

        // Automatically clear notification state after 4 seconds
        viewModelScope.launch {
            delay(4000.milliseconds)
            _dataAdditionState.update { it.copy(dataNotifier = null) }
        }
    }

    fun updateShowRampingBottomSheet(show: Boolean) {
        if (!show) {
            _dataAdditionState.update {
                DataAdditionState()
            }
        } else {
            _dataAdditionState.update {
                it.copy(
                    selectedTransactionType = TransactionType.EXCHANGE
                )
            }
        }
        _dataAdditionState.update { it.copy(showRampingBottomSheet = show) }
    }

    fun onExchange() {
        val fromPayment = _dataAdditionState.value.fromPayment
        val toPayment = _dataAdditionState.value.toPayment

        _dataAdditionState.update {
            it.copy(
                fromPayment = toPayment,
                toPayment = fromPayment
            )
        }
    }
}