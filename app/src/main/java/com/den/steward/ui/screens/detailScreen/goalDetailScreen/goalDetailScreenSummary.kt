// Praise be the LORD for LORD is good and mercy endures forever
package com.den.steward.ui.screens.detailScreen.goalDetailScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.StackedLineChart
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.zIndex
import com.den.steward.backend.entitles.GoalStatus
import com.den.steward.backend.entitles.Recurrence
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.helper.formatToAmount
import com.den.steward.helper.formatedDateTime
import com.den.steward.helper.formattedDate
import com.den.steward.helper.formattedTime
import com.den.steward.helper.getCurrencySymbol
import com.den.steward.helper.getStartOfDayMillis
import com.den.steward.helper.iqr
import com.den.steward.helper.kurtosis
import com.den.steward.helper.mean
import com.den.steward.helper.mode
import com.den.steward.helper.skewness
import com.den.steward.helper.std
import com.den.steward.helper.title
import com.den.steward.helper.toLocalDateTime
import com.developerstring.jetco.ui.charts.linegraph.LineGraph
import com.developerstring.jetco.ui.charts.linegraph.config.LineGraphDefaults
import io.androidpoet.drafter.gauge.GaugeChart
import io.androidpoet.drafter.gauge.GaugeChartRenderer
import io.androidpoet.drafter.gauge.model.GaugeData
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields
import java.util.Locale

private enum class SummaryType {
    OBJECTIVE, STAT
}

private const val SUMMARY_HEIGHT = 0.5f
private const val STAT_HEIGHT = 0.8f
private val SUMMARY_SPACE = 10.dp


@Composable
fun GoalDetailScreenSummary(
    transaction: Transaction.Goal
) {
    val pager = rememberPagerState { SummaryType.entries.size }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .zIndex(1f),
        shadowElevation = 10.dp,
        shape = MaterialTheme.shapes.small
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            HorizontalPager(
                pager
            ) { page ->
                when (page) {
                    SummaryType.OBJECTIVE.ordinal -> {
                        GoalDetailMainSummary(transaction)
                    }

                    SummaryType.STAT.ordinal -> {
                        GoalDetailStatSummary(transaction)
                    }
                }
            }

            SummarySelector(pager)
        }
    }
}


@Composable
private fun SummaryRow(
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(0.8f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall
        )
    }
}

@Composable
private fun GoalDetailMainSummary(
    transaction: Transaction.Goal
) {
    val statusColor = colorResource(transaction.getStatusColor)
    val attainColor = colorResource(TransactionType.ATTAIN.color)
    val errorColor = MaterialTheme.colorScheme.error

    val state = remember(transaction) {
        val totalCount = transaction.achievement.size
        val achievedCount = transaction.achievement.count { it.status == GoalStatus.COMPLETED }
        val fieldCount = transaction.achievement.count { it.status == GoalStatus.FAILED }
        val remaining = transaction.remainingValue
        val statusLabel = transaction.getStatus ?: ""
        val durationDate = transaction.endAt.toLocalDateTime()
        val now = LocalDateTime.now()
        val startOfYesterday = getStartOfDayMillis(-1)
        val startOfToday = getStartOfDayMillis(0)
        val startOfTomorrow = getStartOfDayMillis(1)
        val startOfDayAfterTomorrow = getStartOfDayMillis(2)

        val isToday = transaction.endAt in startOfToday until startOfTomorrow
        val isTomorrow = transaction.endAt in startOfTomorrow until startOfDayAfterTomorrow
        val isYesterday = transaction.endAt in startOfYesterday until startOfToday

        val datePrefix = when {
            isToday -> "Today"
            isTomorrow -> "Tomorrow"
            isYesterday -> "Yesterday"
            else -> durationDate.formattedDate
        }

        val formattedTimeWithDay = "$datePrefix At ${durationDate.formattedTime}"

        object {
            val percentage = transaction.percentage
            val statusColor = statusColor
            val statusLabel = statusLabel
            val achievedCount = achievedCount
            val fieldCount = fieldCount
            val achievedCountPercent = if (totalCount > 0) (achievedCount * 100) / totalCount else 0
            val fieldCountPercent = if (totalCount > 0) (fieldCount * 100) / totalCount else 0
            val amount = transaction.getFormattedAmountOrValue
            val createdDate = transaction.createdAt.toLocalDateTime().formatedDateTime
            val remaining = buildAnnotatedString {
                when {
                    0.0 == remaining -> append("You have achieved your goal")
                    transaction.value == remaining && transaction.status == GoalStatus.IN_PROGRESS ->
                        append("You haven't fulfilled your goal")

                    transaction.value == remaining || transaction.status == GoalStatus.FAILED ->
                        withStyle(
                            style = SpanStyle(
                                color = errorColor,
                            )
                        ) {
                            append("You have failed your goal")
                        }

                    else -> {
                        append("You are currently remaining ")
                        withStyle(
                            style = SpanStyle(
                                color = attainColor,
                                fontWeight = FontWeight.Medium
                            )
                        ) {
                            append((remaining ?: 0.0).formatToAmount())
                        }
                    }
                }
            }

            val scheduleType = transaction.repeatable.name
            val duration = when (val rep = transaction.repeatable) {
                is Recurrence.OnDays -> "${durationDate.dayOfWeek.name.title} At ${durationDate.formattedTime}"

                is Recurrence.Every -> {
                    when (rep.unit) {
                        ChronoUnit.DAYS -> formattedTimeWithDay
                        ChronoUnit.WEEKS -> durationDate.formattedDate
                        ChronoUnit.MONTHS -> durationDate.month.name.title
                        ChronoUnit.YEARS -> durationDate.year.toString()
                        else -> formattedTimeWithDay
                    }
                }

                Recurrence.Once -> durationDate.formatedDateTime
            }

            val durationLabel = if (now.isAfter(durationDate)) "Finished At"
            else "Next Duration"
        }
    }

    val percentage = state.percentage.toFloat().coerceIn(0f, 100f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(SUMMARY_HEIGHT),
        verticalArrangement = Arrangement.spacedBy(SUMMARY_SPACE)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Your Objective",
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                text = state.amount,
                style = MaterialTheme.typography.titleLarge
            )

            Box(
                modifier = Modifier
                    .border(
                        1.dp, state.statusColor,
                        MaterialTheme.shapes.small
                    )
            ) {
                Row(
                    modifier = Modifier.padding(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Status",
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.labelSmall
                    )

                    Spacer(
                        modifier = Modifier.size(2.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(
                                state.statusColor,
                                CircleShape
                            )
                    )


                    Spacer(
                        modifier = Modifier.size(2.dp)
                    )

                    Text(
                        state.statusLabel,
                        color = state.statusColor,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GaugeChart(
                GaugeChartRenderer(
                    GaugeData(
                        value = percentage,
                        label = "Attain (%)"
                    )
                ),
                modifier = Modifier
                    .height(120.dp)
                    .fillMaxWidth()
            )

            SummaryRow(
                title = "You completed",
                value = "${state.achievedCount} (${state.achievedCountPercent}%)"
            )

            SummaryRow(
                title = "You failed",
                value = "${state.fieldCount} (${state.fieldCountPercent}%)"
            )

            SummaryRow(
                title = "Schedule Type",
                value = state.scheduleType
            )

            SummaryRow(
                title = state.durationLabel,
                value = state.duration
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = state.remaining,
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = "Created At ${state.createdDate}",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

data class Mean(
    val name: String,
    val mean: String,
)

@Composable
private fun GoalDetailStatistic(
    transaction: Transaction.Goal
) {
    val state = remember {
        val achievement = transaction.achievement
        val recurrence = transaction.repeatable
        val weekFields = WeekFields.of(Locale.getDefault())

        val groupedByWeekNumber = achievement
            .groupBy { transaction ->
                val dateTime = transaction.createdAt.toLocalDateTime()
                val year = dateTime.get(weekFields.weekBasedYear())
                val weekNumber = dateTime.get(weekFields.weekOfWeekBasedYear())
                "Week $weekNumber, $year" // e.g. "Week 8, 2025"
            }
            .mapValues { (_, transaction) ->
                transaction.mean { it.value }
            }
        val groupedByMonth = achievement
            .groupBy { transaction ->
                transaction.createdAt.toLocalDateTime().month.name.title
            }
            .mapValues { (_, transaction) ->
                transaction.mean { it.value }
            }

        val groupedByYear = achievement
            .groupBy { transaction ->

                transaction.createdAt.toLocalDateTime().year
            }
            .mapValues { (_, transaction) ->
                transaction.mean { it.value }
            }

        val scheduledDays = (recurrence as? Recurrence.OnDays)?.days.orEmpty()

        val groupedBySchedule = achievement
            .filter { achieve ->
                val day = achieve.createdAt.toLocalDateTime().dayOfWeek
                scheduledDays.isEmpty() || day in scheduledDays
            }
            .groupBy { achieve ->
                achieve.createdAt.toLocalDateTime().dayOfWeek
            }
            .mapValues { (_, items) ->
                items.mean { it.value }
            }

        val achieveDouble = achievement.map { it.value }

        object {
            val avg = when (recurrence) {
                Recurrence.Daily -> {
                    Mean(
                        "Daily",
                        achievement.mean { it.value }.formatToAmount()
                    )
                }

                Recurrence.Weekly -> {
                    Mean(
                        "Weekly",
                        groupedByWeekNumber.values.average().formatToAmount()
                    )
                }

                Recurrence.Monthly -> {
                    Mean(
                        "Monthly",
                        groupedByMonth.values.average().formatToAmount()
                    )
                }

                Recurrence.Yearly -> {
                    Mean(
                        "Yearly",
                        groupedByYear.values.average().formatToAmount()
                    )
                }

                Recurrence.Once -> {
                    Mean(
                        "Once",
                        achievement.mean { it.value }.formatToAmount()
                    )
                }

                is Recurrence.OnDays -> {
                    Mean(
                        name = "Schedule",
                        mean = if (groupedBySchedule.isNotEmpty())
                            groupedBySchedule.values.average().formatToAmount()
                        else achievement.mean { it.value }.formatToAmount()
                    )
                }

                else -> {
                    Mean(
                        "Schedule",
                        achievement.mean { it.value }.formatToAmount()
                    )
                }
            }

            val sum = achievement.sumOf { it.value }.formatToAmount()
            val std = achieveDouble.std.formatToAmount()
            val skewness = achieveDouble.skewness().formatToAmount()
            val iqr = achieveDouble.iqr().formatToAmount()
            val kurtosis = achieveDouble.kurtosis().formatToAmount()
            val mode = achieveDouble.mode()
                .getOrElse(0, { 0.0 })
                .formatToAmount()
        }
    }

    Column(
        modifier = Modifier.fillMaxHeight(STAT_HEIGHT),
        verticalArrangement = Arrangement.spacedBy(SUMMARY_SPACE),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Statistic",
            style = MaterialTheme.typography.titleSmall
        )

        Text(
            text = state.avg.name,
            style = MaterialTheme.typography.titleMedium
        )


        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp
                    )
                ) {
                    append("Avg ")
                }

                append(state.avg.mean)
            },
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(
            modifier = Modifier.size(SUMMARY_SPACE)
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            SummaryRow(
                title = "Total Value",
                value = state.sum
            )

            SummaryRow(
                title = "Mode",
                value = state.mode
            )

            SummaryRow(
                title = "Standard Deviation",
                value = state.std
            )

            SummaryRow(
                title = "Skewness",
                value = state.skewness
            )

            SummaryRow(
                title = "IQR",
                value = state.iqr
            )

            SummaryRow(
                title = "Kurtosis",
                value = state.kurtosis
            )
        }
    }
}

@Composable
private fun GoalDetailChart(
    transaction: Transaction.Goal
) {
    val state = remember(transaction) {
        val achievement = transaction.attain
        val groupedAchieve = when (transaction.repeatable) {
            Recurrence.Daily -> {
                achievement.groupBy { it.createdAt.toLocalDateTime().dayOfMonth }
                    .toSortedMap()
                    .mapKeys { (key, _) ->
                        when (key) {
                            1 -> "1st"
                            2 -> "2nd"
                            else -> "${key}th"
                        }
                    }
                    .mapValues { (_, value) -> value.sumOf { it.value } }
            }

            Recurrence.Once -> {
                achievement.groupBy { it.createdAt.toLocalDateTime().dayOfMonth }
                    .toSortedMap()
                    .mapKeys { (key, _) ->
                        when (key) {
                            1 -> "1st"
                            2 -> "2nd"
                            else -> "${key}th"
                        }
                    }
                    .mapValues { (_, value) -> value.sumOf { it.value } }
            }

            else -> {
                achievement.groupBy { it.createdAt.toLocalDateTime().dayOfWeek }
                    .toSortedMap()
                    .mapKeys { (key, _) -> key.name.title.take(3) }
                    .mapValues { (_, value) -> value.sumOf { it.value } }
            }
        }.mapValues { (_, value) -> value.toFloat() }

        object {
            val chartData = groupedAchieve
            val values = groupedAchieve.values.toList()
            val keys = groupedAchieve.keys.toList()
        }
    }
    Column(
        modifier = Modifier.fillMaxHeight(STAT_HEIGHT),
        verticalArrangement = Arrangement.spacedBy(SUMMARY_SPACE),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Chart",
            style = MaterialTheme.typography.titleSmall
        )
        Text(
            text = "Analysis your achievements by visualizing them",
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center
        )

        val color = colorResource(TransactionType.ATTAIN.color)

        val scrollState = rememberScrollState()
        var zoomScale by remember { mutableFloatStateOf(1f) }

        val baseSlotWidth = 48.dp
        val scaledSlotWidth = baseSlotWidth * zoomScale
        val extraEndBuffer = 36.dp
        val chartWidth = (scaledSlotWidth * state.chartData.size + extraEndBuffer)

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
        ) {
            val effectiveWidth = max(maxWidth, chartWidth)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoom, _ ->
                            zoomScale = (zoomScale * zoom).coerceIn(0.5f, 3f)
                        }
                    }
                    .horizontalScroll(scrollState),
            ) {
                LineGraph(
                    modifier = Modifier.width(effectiveWidth),
                    chartData = state.chartData,
                    chartHeight = 160.dp,
                    horizontalDrawPadding = 10.dp,
                    yAxisConfig = LineGraphDefaults.yAxisConfig(
                        axisScaleCount = 5,
                        isAxisLineEnabled = false,
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        textPrefix = getCurrencySymbol()
                    ),
                    xAxisConfig = LineGraphDefaults.xAxisConfig(
                        textStyle = TextStyle(
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    ),
                    customPopup = { label, value, onDismiss ->
                        Popup(
                            alignment = Alignment.Center,
                            onDismissRequest = onDismiss
                        ) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                elevation = CardDefaults.cardElevation(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelSmall
                                    )

                                    Text(
                                        value.formatToAmount(),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    },
                    liveUpdateConfig = LineGraphDefaults.liveUpdateConfig(enabled = true)
                )
            }
        }
    }
}

@Composable
private fun GoalDetailStatSummary(
    transaction: Transaction.Goal
) {
    val statType = listOf("statistic", "chart")
    val pagerState = rememberPagerState { statType.size }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(SUMMARY_HEIGHT),
        verticalArrangement = Arrangement.spacedBy(SUMMARY_SPACE),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        HorizontalPager(
            pagerState
        ) { page ->
            when (page) {
                0 -> GoalDetailStatistic(transaction)
                1 -> GoalDetailChart(transaction)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(0)
                    }
                },
                colors = IconButtonDefaults.iconButtonColors().copy(
                    containerColor = if (pagerState.currentPage == 0)
                        MaterialTheme.colorScheme.primary else Color.Transparent
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Summarize,
                    contentDescription = "Stat",
                    modifier = Modifier.size(25.dp)
                )
            }

            IconButton(
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(1)
                    }
                },
                colors = IconButtonDefaults.iconButtonColors().copy(
                    containerColor = if (pagerState.currentPage == 1)
                        MaterialTheme.colorScheme.primary else Color.Transparent
                )
            ) {
                Icon(
                    imageVector = Icons.Default.StackedLineChart,
                    contentDescription = "Line chart",
                    modifier = Modifier.size(25.dp)
                )
            }
        }
    }
}

@Composable
private fun SummarySelector(
    pagerState: PagerState
) {
    val scope = rememberCoroutineScope()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryType.entries.forEach { summaryType ->
                val color =
                    if (pagerState.currentPage == summaryType.ordinal) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.background
                Surface(
                    shape = RoundedCornerShape(1.dp),
                    color = color,
                    border = BorderStroke(1.dp, color),
                ) {
                    Box(
                        modifier = Modifier
                            .padding(5.dp)
                            .clickable {
                                scope.launch {
                                    pagerState.animateScrollToPage(summaryType.ordinal)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = summaryType.name.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold
                            ),
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SummaryType.entries.forEach { summaryType ->
                InputChip(
                    selected = pagerState.currentPage == summaryType.ordinal,
                    label = {},
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(summaryType.ordinal)
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}