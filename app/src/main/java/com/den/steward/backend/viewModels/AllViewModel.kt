package com.den.steward.backend.viewModels

import android.content.Context
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.den.steward.backend.datastore.SearchHistoryManager
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.backend.states.Affected
import com.den.steward.backend.states.DataState
import com.den.steward.backend.states.Filter
import com.den.steward.backend.states.LineChartDataCollection
import com.den.steward.backend.states.OrderBy
import com.den.steward.backend.states.PeriodType
import com.den.steward.backend.states.SortAndFilterState
import com.den.steward.backend.states.SortBy
import com.den.steward.backend.states.allTabState.AllTabDataState
import com.den.steward.backend.states.allTabState.AllTransactionSummary
import com.den.steward.backend.states.allTabState.AllUiState
import com.den.steward.backend.useCase.DataDeletionUseCase
import com.den.steward.backend.useCase.DataFetchUseCase
import com.den.steward.backend.useCase.PeriodDataHandleUseCase
import com.den.steward.backend.useCase.UpdateTransactionUseCase
import com.den.steward.helper.calculateFlow
import com.den.steward.helper.formattedDate
import com.den.steward.helper.toLocalDateTime
import com.developerstring.jetco.ui.charts.linegraph.model.LineGraphSeries
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.time.debounce
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Month
import java.time.temporal.IsoFields
import javax.inject.Inject

/**
 * Pairs a transaction with its already-parsed LocalDateTime so downstream
 * grouping/filtering never has to call [toLocalDateTime] more than once
 * per transaction per emission.
 */
private data class TimedTransaction(
    val transaction: Transaction,
    val dateTime: LocalDateTime
)

// 1. Define distinct data classes for your criteria
private data class FilterCriteria(val filter: Filter, val orderBy: OrderBy, val sortBy: SortBy)
private data class UiCriteria(
    val selectedDate: LocalDate,
    val periodType: PeriodType,
    val weekNumber: Int?
)
private data class TransactionCriteria(
    val selectedDate: LocalDate,
    val periodType: PeriodType,
    val isTransactionListSort: OrderBy,
)

private data class Controllers(
    val selectedDate: LocalDate,
    val periodType: PeriodType,
    val triple: Triple<List<Filter>, OrderBy, SortBy>,
    val isTransactionListSort: OrderBy,
    val search: String
)

@HiltViewModel
class AllViewModel @Inject constructor(
    private val periodDataHandleUseCase: PeriodDataHandleUseCase,
    private val deletionUseCase: DataDeletionUseCase,
    dataFetchUseCase: DataFetchUseCase,
    val updateTransaction: UpdateTransactionUseCase,
    private val searchHistoryManager: SearchHistoryManager,
    @ApplicationContext private val context: Context
) : ViewModel() {
    private val _allUiState = MutableStateFlow(AllUiState())
    val allUiState = _allUiState.asStateFlow()

    val dataUpdateState = updateTransaction.dataUpdateState

    private val _sortAndFilterState = MutableStateFlow(SortAndFilterState())
    val sortAndFilterState = _sortAndFilterState.asStateFlow()

    // Extract ONLY query criteria to avoid re-triggering calculations on sheet expansion toggles
    private val filterCriteriaFlow = _sortAndFilterState
        .map { Triple(it.filter, it.orderBy, it.sortBy) }
        .distinctUntilChanged()

    private val allUiStateCriteriaFlow = _allUiState
        .map { UiCriteria(
            it.selectedDate,
            it.periodType,
            it.weekNumber,
        ) }
        .distinctUntilChanged()

    private val allUiStateCriteriaFlowForTransaction = _allUiState
        .map { TransactionCriteria(
            it.selectedDate,
            it.periodType,
            it.isTransactionListSort,
        ) }
        .distinctUntilChanged()

    @OptIn(FlowPreview::class)
    private val debouncedSearchQueryFlow = snapshotFlow { _allUiState.value.search.text }
        .map { it.toString().trim() } // Convert CharSequence to String and trim spaces
        .distinctUntilChanged()       // Don't re-trigger if text variations match
        .debounce(java.time.Duration.ofMillis(300))

    // Color/label resolution for each TransactionType is fixed for the lifetime of the
    // ViewModel (context doesn't change), so resolve it once instead of on every chart
    // recomputation.
    private val typeStyle: Map<TransactionType, Pair<Color, String>> by lazy {
        TransactionType.entries.associateWith { type ->
            Color(ContextCompat.getColor(context, type.color)) to
                    ContextCompat.getString(context, type.label)
        }
    }

    fun getWeekDaysForPage(page: Int): List<LocalDate> {
        return periodDataHandleUseCase.getWeekDaysForPage(
            page = page
        )
    }

    fun onPageChange(page: Int) {
        val localDates = getWeekDaysForPage(page)
        _allUiState.update {
            it.copy(
                selectedDate = localDates[0],
                periodType = PeriodType.WEEK,
                weekNumber = localDates[0].get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
            )
        }
    }

    fun onUpdateTransaction() {
        viewModelScope.launch {
            if (updateTransaction.updateTransaction()) {
                updateTransaction.onReset()
            }
        }
    }

    fun updateSelectedDate(date: LocalDate) {
        _allUiState.update {
            it.copy(
                selectedDate = date,
                periodType = PeriodType.DAY
            )
        }
    }

    fun updateSelectedMonth(date: LocalDate) {
        _allUiState.update {
            it.copy(
                selectedDate = date,
                periodType = PeriodType.MONTH
            )
        }
    }

    fun updateSelectedYear(date: LocalDate) {
        _allUiState.update {
            it.copy(
                selectedDate = date,
                periodType = PeriodType.YEAR
            )
        }
    }

    fun updatePeriodType(periodType: PeriodType) {
        _allUiState.update {
            it.copy(
                periodType = periodType
            )
        }
    }

    fun updateSort(orderBy: OrderBy) {
        _sortAndFilterState.update {
            it.copy(
                orderBy = orderBy
            )
        }
    }

    fun updateFilter(filter: Filter) {
        _sortAndFilterState.update { state ->
            val currentFilters = state.filter.toMutableList()
            val newFilters = if (filter == Filter.ALL) {
                listOf(Filter.ALL)
            } else {
                currentFilters.remove(Filter.ALL)
                if (currentFilters.contains(filter)) {
                    currentFilters.remove(filter)
                } else {
                    currentFilters.add(filter)
                }
                if (currentFilters.isEmpty()) {
                    listOf(Filter.ALL)
                } else {
                    currentFilters
                }
            }
            state.copy(filter = newFilters)
        }
    }

    fun updateIsTransactionListOrderExpanded(isExpanded: Boolean) {
        _allUiState.update {
            it.copy(
                isTransactionListSortExpanded = isExpanded
            )
        }
    }

    fun updateIsTransactionListOrder(order: OrderBy) {
        _allUiState.update {
            it.copy(
                isTransactionListSort = order
            )
        }
    }

    fun updateSortType(sortBy: SortBy) {
        _sortAndFilterState.update {
            it.copy(
                sortBy = sortBy
            )
        }
    }

    fun updateSelectedTransactionForView(transaction: Transaction?) {
        _allUiState.update {
            it.copy(
                selectedTransactionForView = transaction
            )
        }
    }

    fun updateIsFilterExpanded(isExpanded: Boolean) {
        _sortAndFilterState.update { it.copy(isFilterExpanded = isExpanded) }
    }

    fun updateIsOrderByExpanded(isExpanded: Boolean) {
        _sortAndFilterState.update { it.copy(isOrderByExpanded = isExpanded) }
    }

    fun updateIsSortByExpanded(isExpanded: Boolean) {
        _sortAndFilterState.update { it.copy(isSortByExpanded = isExpanded) }
    }


    fun updateIsPeriodTypeExpanded(expend: Boolean) {
        _allUiState.update { it.copy(isPeriodTypeExpanded = expend) }
    }

    // ===================== Delete =====================
    fun deleteTransaction() {
        viewModelScope.launch {
            val transaction = _allUiState.value.selectedTransactionToDelete ?: return@launch
            deletionUseCase.deleteTransaction(transaction)
        }

        // Reset the state
        updateSelectedTransactionToDelete(null)
        updateOpenDeleteDialog(false)
    }

    fun updateSelectedTransactionToDelete(transaction: Transaction?) {
        _allUiState.update {
            it.copy(
                selectedTransactionToDelete = transaction,
                openDeleteDialog = transaction != null
            )
        }
    }

    fun updateOpenDeleteDialog(show: Boolean) {
        _allUiState.update {
            it.copy(openDeleteDialog = show)
        }
    }

    fun updateIsSearchExpanded(show: Boolean) {
        if (!show) {
            _allUiState.value.search.clearText()
        }
        _allUiState.update {
            it.copy(isSearchExpanded = show)
        }
    }

    fun updateIsRecentSearchExpanded(show: Boolean) {
        _allUiState.update {
            it.copy(isRecentSearchExpanded = show)
        }
    }

    fun saveSearchQuery(query: String) {
        viewModelScope.launch {
            searchHistoryManager.saveSearchQuery(query)
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            searchHistoryManager.clearRecentSearches()
        }
    }

    val recentSearches = searchHistoryManager.recentSearches
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList<String>().toImmutableList()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allTabDataState: StateFlow<DataState<AllTabDataState>> = combine(
        debouncedSearchQueryFlow, allUiStateCriteriaFlow, filterCriteriaFlow
    ) {search, (selectedDate, periodType, _,), (filter, orderBy, sortBy) ->
        Controllers(
            selectedDate,
            periodType,
            Triple(filter, orderBy, sortBy),
            OrderBy.DESCENDING,
            search
        )
    }.flatMapLatest { (selectedDate, periodType, sortAndFilter, _, search) ->
        val (filter, orderBy, sortBy) = sortAndFilter
        periodDataHandleUseCase.getTransactionsForPeriod(
            date = selectedDate,
            periodType = periodType,
            orderBy = orderBy,
            filter = filter,
            sortBy = sortBy,
            search = search
        )
            .distinctUntilChanged()
            .map { stateResult ->
                when (stateResult) {
                    is DataState.Success -> {
                        val data = stateResult.data

                        // Parse each transaction's date/time exactly once, then reuse
                        // it for grouping, the summary calc, and the chart builder
                        // instead of reparsing per pass.
                        val timedTransactions = data.map {
                            TimedTransaction(it, it.createdAt.toLocalDateTime())
                        }

                        val transactions = timedTransactions
                            .groupBy { it.dateTime.toLocalDate() }
                            .toSortedMap()
                            .mapKeys { (key, value) ->
                                val today = LocalDate.now()
                                val yesterday = today.minusDays(1)

                                when (key) {
                                    today -> "Today"
                                    yesterday -> "Yesterday"
                                    else -> key.formattedDate
                                }
                            }
                            .mapValues { (_, grouped) -> grouped.map { it.transaction } }
                            .toImmutableMap()

                        val lineChartDataCollection = when (periodType) {
                            PeriodType.DAY -> buildHourlyChartData(timedTransactions)
                            PeriodType.WEEK -> buildWeekdayChartData(timedTransactions)
                            PeriodType.MONTH -> buildDayOfMonthChartData(timedTransactions)
                            PeriodType.YEAR -> buildMonthlyChartData(timedTransactions)
                        }

                        val allTransactionSummary = handleAllTabSummary(timedTransactions)

                        DataState.Success(
                            AllTabDataState(
                                transactions = transactions,
                                lineChartDataCollection = lineChartDataCollection,
                                allTransactionSummary = allTransactionSummary
                            )
                        )
                    }

                    is DataState.Error -> DataState.Error(stateResult.message)
                    is DataState.Loading -> DataState.Loading
                }
            }.onStart { emit(DataState.Loading) }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DataState.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val transactions: StateFlow<DataState<ImmutableMap<String, List<Transaction>>>> = combine(
        debouncedSearchQueryFlow,allUiStateCriteriaFlowForTransaction, filterCriteriaFlow
    ) { search, (selectedDate, periodType, isTransactionListSort), (filter, orderBy, sortBy) ->
        Controllers(
            selectedDate,
            periodType,
            Triple(filter, orderBy, sortBy),
            isTransactionListSort,
            search
        )
    }.flatMapLatest { (selectedDate, periodType, sortAndFilter, isTransactionListSort, search) ->
        val (filter, orderBy, sortBy) = sortAndFilter
        periodDataHandleUseCase.getTransactionsForPeriod(
            date = selectedDate,
            periodType = periodType,
            orderBy = orderBy,
            sortBy = sortBy,
            filter = filter,
            search = search
        )
            .distinctUntilChanged()
            .map { stateResult ->
                when (stateResult) {
                    is DataState.Success -> {
                        val data = stateResult.data

                        // Parse each transaction's date/time exactly once, then reuse
                        // it for grouping, the summary calc, and the chart builder
                        // instead of re-parsing per pass.
                        val timedTransactions = data.map {
                            TimedTransaction(it, it.createdAt.toLocalDateTime())
                        }

                        val transactions = timedTransactions
                            .groupBy { it.dateTime.toLocalDate() }
                            .toSortedMap { date1, date2 ->
                                if (isTransactionListSort == OrderBy.DESCENDING) {
                                    date2.compareTo(date1)
                                } else {
                                    date1.compareTo(date2)
                                }
                            }
                            .mapKeys { (key, value) ->
                                val today = LocalDate.now()
                                val yesterday = today.minusDays(1)

                                when (key) {
                                    today -> "Today"
                                    yesterday -> "Yesterday"
                                    else -> key.formattedDate
                                }
                            }
                            .mapValues { (_, grouped) -> grouped.map { it.transaction } }
                            .toImmutableMap()

                        DataState.Success(
                            transactions
                        )
                    }

                    is DataState.Error -> DataState.Error(stateResult.message)
                    is DataState.Loading -> DataState.Loading
                }
            }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DataState.Loading
        )

    // Bounded, access-ordered cache: only keeps the most recently used pages'
    // count flows alive. Without a cap this map (and every flow chain inside it)
    // grows for the lifetime of the ViewModel as the user swipes through weeks.
    private val maxCachedCountPages = 15

    private val countsCache =
        object : LinkedHashMap<Int, StateFlow<ImmutableList<Pair<Int?, Int>>>>(
            maxCachedCountPages, 0.75f, true
        ) {
            override fun removeEldestEntry(
                eldest: MutableMap.MutableEntry<Int, StateFlow<ImmutableList<Pair<Int?, Int>>>>
            ): Boolean = size > maxCachedCountPages
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun transactionCounts(page: Int): StateFlow<ImmutableList<Pair<Int?, Int>>> =
        countsCache.getOrPut(page) {
            combine(
                debouncedSearchQueryFlow,allUiStateCriteriaFlowForTransaction, filterCriteriaFlow
            ) { search, (selectedDate, periodType, isTransactionListSort), (filter, orderBy, sortBy) ->
                Controllers(
                    selectedDate,
                    periodType,
                    Triple(filter, orderBy, sortBy),
                    isTransactionListSort,
                    search
                )
            }.flatMapLatest { (_, _, sortAndFilter, _, search) ->
                val (filter, orderBy, sortBy) = sortAndFilter

                val weekDate = getWeekDaysForPage(page).first()
                periodDataHandleUseCase.weeklyTransactions(
                    now = weekDate, orderBy = orderBy, filter = filter, sortBy = sortBy, search = search
                ).distinctUntilChanged().map { stateResult ->
                    when (stateResult) {
                        is DataState.Success -> {
                            val groupedTransaction = stateResult.data
                                .groupBy { it.createdAt.toLocalDateTime().toLocalDate() }
                            val counts = groupedTransaction.mapValues { it.value.size }
                            val flow = groupedTransaction.mapValues {
                                val flow = it.value.calculateFlow
                                if (flow < 0) -1 else {
                                    if (flow > 0) 1 else 0
                                }
                            }

                            getWeekDaysForPage(page).map { date ->
                                flow[date] to (counts[date] ?: 0)
                            }.toImmutableList()
                        }

                        is DataState.Error, is DataState.Loading -> persistentListOf()
                    }
                }
            }.flowOn(Dispatchers.Default)
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5_000),
                    persistentListOf()
                )
        }

    val transactionCountsByDate: StateFlow<Pair<Map<LocalDate, Int>, Map<LocalDate, Int>>> =
        dataFetchUseCase.fetchAllTransactions.distinctUntilChanged().map { stateResult ->
            when (stateResult) {
                is DataState.Success -> {
                    val groupedTransaction = stateResult.data
                        .groupBy { it.createdAt.toLocalDateTime().toLocalDate() }
                    val counts = groupedTransaction.mapValues { it.value.size }
                    val flow = groupedTransaction.mapValues {
                        if (it.value.calculateFlow < 0) -1 else {
                            if (it.value.calculateFlow > 0) 1 else 0
                        }
                    }

                    Pair(flow, counts)
                }

                is DataState.Error, is DataState.Loading -> Pair(
                    emptyMap<LocalDate, Int>(), emptyMap<LocalDate, Int>()
                )
            }
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                Pair(
                    emptyMap(), emptyMap()
                )
            )

    val transactionCountsByMonth: StateFlow<Pair<Map<Month, Int>, Map<Month, Int>>> =
        dataFetchUseCase.fetchAllTransactions.distinctUntilChanged().map { stateResult ->
            when (stateResult) {
                is DataState.Success -> {
                    val groupedTransaction = stateResult.data
                        .groupBy { it.createdAt.toLocalDateTime().toLocalDate().month }
                    val counts = groupedTransaction.mapValues { it.value.size }
                    val flow = groupedTransaction.mapValues {
                        if (it.value.calculateFlow < 0) -1 else 1
                    }

                    Pair(flow, counts)
                }

                is DataState.Error, is DataState.Loading -> Pair(
                    emptyMap<Month, Int>(), emptyMap<Month, Int>()
                )
            }
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                Pair(
                    emptyMap(), emptyMap()
                )
            )

    val transactionCountsByYear: StateFlow<Pair<Map<Int, Int>, Map<Int, Int>>> =
        dataFetchUseCase.fetchAllTransactions.distinctUntilChanged().map { stateResult ->
            when (stateResult) {
                is DataState.Success -> {
                    val groupedTransaction = stateResult.data
                        .groupBy { it.createdAt.toLocalDateTime().toLocalDate().year }
                    val counts = groupedTransaction.mapValues { it.value.size }
                    val flow = groupedTransaction.mapValues {
                        if (it.value.calculateFlow < 0) -1 else 1
                    }

                    Pair(flow, counts)
                }

                is DataState.Error, is DataState.Loading -> Pair(
                    emptyMap<Int, Int>(), emptyMap<Int, Int>()
                )
            }
        }
            .flowOn(Dispatchers.Default)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                Pair(
                    emptyMap(), emptyMap()
                )
            )

    private fun handleAllTabSummary(timedTransactions: List<TimedTransaction>): AllTransactionSummary {
        val transactions = timedTransactions.map { it.transaction }
        val flow = transactions.calculateFlow
        val transactionSize = timedTransactions.size
        var totalReceived = 0.0
        var totalSpent = 0.0
        var totalSavings = 0.0

        timedTransactions.forEach { (transaction, _) ->
            if (transaction.getAffectedAmount == Affected.AFFECTED) {
                when (transaction) {
                    is Transaction.Earnings -> totalReceived += transaction.amount
                    is Transaction.Savings -> totalSavings += transaction.amount
                    is Transaction.Debt -> totalReceived += transaction.amount
                    is Transaction.Repayment -> totalReceived += transaction.amount
                    is Transaction.Expense -> totalSpent += transaction.amount
                    is Transaction.Lent -> totalSpent += transaction.amount
                    is Transaction.Settlement -> totalSpent += transaction.amount
                    else -> {}
                }
            }
        }

        val dayCountOfTransaction = timedTransactions
            .groupBy { it.dateTime.toLocalDate() }
            .mapValues { it.value.size }
            .toImmutableMap()

        return AllTransactionSummary(
            flow = flow,
            transactionSize = transactionSize,
            totalReceived = totalReceived,
            totalSpent = totalSpent,
            totalSavings = totalSavings,
            dayCountOfTransaction = dayCountOfTransaction
        )
    }

    /**
     * Shared implementation for all four "chart data by X" builders. Only the
     * key extracted from each transaction's LocalDateTime differs between them
     * (hour / day-of-week / day-of-month / month), so the filter -> group ->
     * series-build pipeline is written once instead of four times.
     */
    private fun buildChartDataCollection(
        timedTransactions: List<TimedTransaction>,
        keyOf: (LocalDateTime) -> Int,
        labelFormat: (Int) -> String
    ): LineChartDataCollection {

        val totals = mutableMapOf<TransactionType, MutableMap<Int, Double>>()
        val uniqueKeys = sortedSetOf<Int>()

        // Aggregate transactions in one pass.
        timedTransactions.forEach { timed ->

            val transaction = timed.transaction

            if (
                transaction.type == TransactionType.GOAL ||
                transaction.type == TransactionType.ATTAIN ||
                transaction.getAffectedAmount != Affected.AFFECTED
            ) return@forEach

            val key = keyOf(timed.dateTime)

            uniqueKeys.add(key)

            val typeTotals = totals.getOrPut(transaction.type) {
                mutableMapOf()
            }

            typeTotals[key] = (typeTotals[key] ?: 0.0) +
                    (transaction.getAmountOrValue ?: 0.0)
        }

        // Ensure at least two X-axis points.
        val keys = when (uniqueKeys.size) {
            0 -> emptyList()
            1 -> {
                val key = uniqueKeys.first()
                if (key > 0) listOf(key - 1, key)
                else listOf(key, key + 1)
            }

            else -> uniqueKeys.toList()
        }

        val lineData = totals.map { (type, keyedTotals) ->

            val (color, label) = typeStyle.getValue(type)

            val points = keys.map { key ->
                (keyedTotals[key] ?: 0.0).toFloat()
            }

            LineGraphSeries(
                data = points,
                color = color,
                name = label
            )
        }.toImmutableList()

        return LineChartDataCollection(
            lineGraphSeries = lineData,
            xAxisLabels = keys.map(labelFormat).toImmutableList()
        )
    }

    private fun buildHourlyChartData(timedTransactions: List<TimedTransaction>): LineChartDataCollection =
        buildChartDataCollection(timedTransactions, keyOf = { it.hour }) { "${it}hr" }

    private fun buildWeekdayChartData(timedTransactions: List<TimedTransaction>): LineChartDataCollection =
        buildChartDataCollection(timedTransactions, { it.dayOfWeek.value }) {
            when (it) {
                1 -> "Mon"
                2 -> "Tue"
                3 -> "Wed"
                4 -> "Thu"
                5 -> "Fri"
                6 -> "Sat"
                7 -> "Sun"
                else -> ""
            }
        }

    private fun buildDayOfMonthChartData(timedTransactions: List<TimedTransaction>): LineChartDataCollection =
        buildChartDataCollection(timedTransactions, { it.dayOfMonth }) {
            when (it) {
                1 -> "1st"
                2 -> "2nd"
                3 -> "3rd"
                else -> "${it}th"
            }
        }

    private fun buildMonthlyChartData(timedTransactions: List<TimedTransaction>): LineChartDataCollection =
        buildChartDataCollection(timedTransactions, { it.monthValue }) {
            when (it) {
                1 -> "Jan"
                2 -> "Feb"
                3 -> "Mar"
                4 -> "Apr"
                5 -> "May"
                6 -> "Jun"
                7 -> "Jul"
                8 -> "Aug"
                9 -> "Sep"
                10 -> "Oct"
                11 -> "Nov"
                12 -> "Dec"
                else -> ""
            }
        }

}