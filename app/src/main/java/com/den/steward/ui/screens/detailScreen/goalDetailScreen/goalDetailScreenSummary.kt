// Praise be the LORD for LORD is good and mercy endures forever
package com.den.steward.ui.screens.detailScreen.goalDetailScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.twotone.Help
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.StackedLineChart
import androidx.compose.material.icons.filled.Summarize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.zIndex
import com.den.steward.R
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
import com.den.steward.helper.mode
import com.den.steward.helper.quartiles
import com.den.steward.helper.skewness
import com.den.steward.helper.std
import com.den.steward.helper.title
import com.den.steward.helper.toLocalDateTime
import com.developerstring.jetco.ui.charts.linegraph.LineGraph
import com.developerstring.jetco.ui.charts.linegraph.config.LineGraphDefaults
import io.androidpoet.drafter.gauge.GaugeChart
import io.androidpoet.drafter.gauge.GaugeChartRenderer
import io.androidpoet.drafter.gauge.model.GaugeData
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

private enum class SummaryType {
    OBJECTIVE, STAT
}

private const val SUMMARY_HEIGHT = 0.5f
private const val STAT_HEIGHT = 0.8f
private val SUMMARY_SPACE = 10.dp


@Composable
fun GoalDetailScreenSummary(
    modifier: Modifier = Modifier,
    transaction: Transaction.Goal,
    achievement: ImmutableMap<String, Float>,
    weeklyAchievement: Map<String, ImmutableMap<String, Float>>,
) {
    val pager = rememberPagerState { SummaryType.entries.size }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .zIndex(1f),
        shadowElevation = 10.dp,
        shape = MaterialTheme.shapes.small
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            HorizontalPager(
                pager
            ) { page ->
                when (page) {
                    SummaryType.OBJECTIVE.ordinal -> {
                        GoalDetailMainSummary(
                            transaction = transaction
                        )
                    }

                    SummaryType.STAT.ordinal -> {
                        GoalDetailStatSummary(
                            transaction = transaction,
                            achievement = achievement,
                            weeklyAchievement = weeklyAchievement
                        )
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
    modifier: Modifier = Modifier,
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
                            append(remaining.formatToAmount())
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
        modifier = modifier
            .fillMaxWidth(),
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
    modifier: Modifier = Modifier,
    transaction: Transaction.Goal,
    achievementMap: ImmutableMap<String, Float>
) {
    val state = remember(transaction, achievementMap) {
        val recurrence = transaction.repeatable
        val values = achievementMap.values.map { it.toDouble() }

        val avgVal = if (values.isNotEmpty()) values.average() else 0.0
        val sumVal = values.sum()
        val stdVal = values.std
        val skewnessVal = values.skewness()
        val iqrVal = values.iqr()
        val kurtosisVal = values.kurtosis()
        val modeVal = values.mode().getOrElse(0) { 0.0 }
        val medianVal = values.quartiles().second

        object {
            val avg = Mean(recurrence.name, avgVal.formatToAmount())
            val sum = sumVal.formatToAmount()
            val std = stdVal.formatToAmount()
            val skewness = skewnessVal.formatToAmount()
            val iqr = iqrVal.formatToAmount()
            val kurtosis = kurtosisVal.formatToAmount()
            val mode = modeVal.formatToAmount()
            val median = medianVal.formatToAmount()
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SUMMARY_SPACE),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.TwoTone.Help,
                contentDescription = "help"
            )
            Text(
                text = "Statistic",
                style = MaterialTheme.typography.titleSmall
            )
        }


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
                title = "Median",
                value = state.median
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
    modifier: Modifier = Modifier,
    achievement: ImmutableMap<String, Float>,
    target: Double,
    isOverAll: Boolean,
    recurrence: Recurrence
) {
    val color = colorResource(R.color.achievement)
    val recurrenceLabel = when (recurrence) {
        Recurrence.Once -> "Achieved"
        else -> "Average Achievement"
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(SUMMARY_SPACE),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Chart",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "Analyze your achievements by visualizing them",
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center
        )

        if (achievement.isNotEmpty()) {
            LineGraph(
                modifier = Modifier.fillMaxWidth(),
                chartData = remember(achievement) { achievement },
                chartHeight = 160.dp,
                horizontalDrawPadding = 10.dp,
                scrollEnabled = achievement.size > 5,
                lineConfig = LineGraphDefaults.lineConfig().copy(
                    lineColor = color
                ),
                areaFillConfig = LineGraphDefaults.areaFillConfig(
                    brush = Brush.verticalGradient(
                        listOf(
                            color.copy(alpha = 0.4f),
                            Color.Transparent
                        )
                    )
                ),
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
                customPointMarker = { _, value, _ ->
                    val pointColor = colorResource(
                        when {
                            isOverAll -> R.color.achievement
                            value >= target -> GoalStatus.COMPLETED.color
                            else -> GoalStatus.FAILED.color
                        }
                    )

                    if (value > 0) {

                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .background(MaterialTheme.colorScheme.background, CircleShape)
                                .border(2.dp, pointColor, CircleShape)
                        )
                    }
                },
                customPopup = { label, value, onDismiss ->
                    val status = if (value > target) GoalStatus.COMPLETED else GoalStatus.FAILED

                    if (value > 0) {
                        Popup(
                            alignment = Alignment.Center,
                            onDismissRequest = onDismiss
                        ) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                elevation = CardDefaults.cardElevation(8.dp),
                                colors = CardDefaults.cardColors().copy(
                                    containerColor = color,
                                    contentColor = Color.White
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelSmall
                                    )

                                    HorizontalDivider(
                                        modifier = Modifier
                                            .width(50.dp)
                                            .padding(vertical = 2.dp),
                                        color = Color.White
                                    )

                                    Text(
                                        value.formatToAmount(),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )

                                    if (isOverAll) {
                                        Text(
                                            recurrenceLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    } else {
                                        Text(
                                            status.name.title,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colorResource(status.color)
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                liveUpdateConfig = LineGraphDefaults.liveUpdateConfig(enabled = true)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No achievement data to display",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
private fun GoalDetailStatSummary(
    modifier: Modifier = Modifier,
    transaction: Transaction.Goal,
    achievement: ImmutableMap<String, Float>,
    weeklyAchievement: Map<String, ImmutableMap<String, Float>>,
) {
    val statType = listOf("statistic", "chart")
    val pagerState = rememberPagerState { statType.size }
    val scope = rememberCoroutineScope()
    val weeklyAchievementEntries =
        remember(weeklyAchievement) { weeklyAchievement.entries.toList() }
    val idx = remember { mutableIntStateOf(0) }

    val maxIdx = (weeklyAchievementEntries.size - 1).coerceAtLeast(0)
    val safeIdx = idx.intValue.coerceIn(0, maxIdx)
    val currentEntry = weeklyAchievementEntries.getOrNull(safeIdx)

    val achievementFetchLabel = when (transaction.repeatable) {
        is Recurrence.OnDays, Recurrence.Weekly, Recurrence.Daily -> currentEntry?.key ?: "OverAll"
        else -> "OverAll"
    }

    val achievements = currentEntry?.value ?: achievement

    Column(
        modifier = modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SUMMARY_SPACE),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (weeklyAchievementEntries.size > 1 &&
            (transaction.repeatable is Recurrence.OnDays ||
                    transaction.repeatable == Recurrence.Weekly ||
                    transaction.repeatable == Recurrence.Daily
                    )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (safeIdx > 0) {
                            idx.intValue = safeIdx - 1
                        }
                    },
                    enabled = safeIdx > 0
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBackIosNew,
                        contentDescription = "Previous week",
                        modifier = Modifier.size(14.dp)
                    )
                }

                Text(
                    text = achievementFetchLabel,
                    style = MaterialTheme.typography.titleMedium
                )

                IconButton(
                    onClick = {
                        if (safeIdx < weeklyAchievementEntries.size - 1) {
                            idx.intValue = safeIdx + 1
                        }
                    },
                    enabled = safeIdx < weeklyAchievementEntries.size - 1
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                        contentDescription = "Next week",
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        } else {
            Text(
                text = achievementFetchLabel,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }

        HorizontalPager(
            pagerState
        ) { page ->
            when (page) {
                0 -> GoalDetailStatistic(
                    transaction = transaction,
                    achievementMap = achievements
                )

                1 -> GoalDetailChart(
                    target = transaction.value,
                    achievement = achievements,
                    isOverAll = achievementFetchLabel == "OverAll",
                    recurrence = transaction.repeatable
                )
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