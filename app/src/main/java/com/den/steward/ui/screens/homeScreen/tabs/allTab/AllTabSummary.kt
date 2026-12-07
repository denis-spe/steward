// Bless be the name of the LORD GOD
package com.den.steward.ui.screens.homeScreen.tabs.allTab

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.den.steward.R
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.backend.states.DataState
import com.den.steward.backend.states.LineChartDataCollection
import com.den.steward.backend.states.PeriodType
import com.den.steward.backend.states.allTabState.AllTransactionSummary
import com.den.steward.helper.formatToAmount
import com.den.steward.helper.formattedDate
import com.den.steward.helper.getCurrencySymbol
import com.den.steward.helper.title
import com.den.steward.ui.componentExtenison.shimmerEffect
import com.developerstring.jetco.ui.charts.linegraph.MultiLineGraph
import com.developerstring.jetco.ui.charts.linegraph.config.LineGraphDefaults
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun AllTabSummaryCard(
    allTransactionChartData: DataState<LineChartDataCollection>,
    allTransactionSummary: DataState<AllTransactionSummary>,
    selectedDate: LocalDate,
    periodType: PeriodType
) {
    val tabs = listOf(
        "Summary",
        "Trend Chart",
    )

    val pager = rememberPagerState {
        tabs.size
    }

    val periodText = remember(periodType, selectedDate) {
        when (periodType) {
            PeriodType.DAY -> selectedDate.formattedDate
            PeriodType.WEEK -> "Weekly Summary"
            PeriodType.MONTH -> "${selectedDate.month.name.title} Summary"
            PeriodType.YEAR -> "${selectedDate.year} Summary"
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = periodText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HorizontalPager(
                    state = pager,
                    modifier = Modifier.fillMaxWidth(),
                    pageSpacing = 16.dp,
                    verticalAlignment = Alignment.Top
                ) { page ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        when (page) {
                            0 -> AllTabSummary(allTransactionSummary = allTransactionSummary)
                            1 -> AllTabSummaryChart(
                                allTransactionChartData = allTransactionChartData,
                                periodType = periodType
                            )
                        }
                    }
                }

                AllTabSummarySelectorTabs(
                    tabs = tabs,
                    pager = pager
                )

            }

        }
    }
}

@Composable
fun AllTabSummaryChart(
    allTransactionChartData: DataState<LineChartDataCollection>,
    periodType: PeriodType
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (allTransactionChartData) {
            is DataState.Success -> {
                val chartData = allTransactionChartData.data

                if (chartData.xAxisLabels.isEmpty() || chartData.lineGraphSeries.isEmpty()) {
                    AllTabSummaryChartEmptyView()
                } else {
                    val labels = remember(chartData) { chartData.xAxisLabels }
                    val seriesList = remember(chartData) { chartData.lineGraphSeries }

                    MultiLineGraph(
                        labels = labels,
                        seriesList = seriesList,
                        scrollEnabled = labels.size > 5,
                        chartHeight = 180.dp,
                        modifier = Modifier.fillMaxWidth(),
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
                        enableLegend = false,
                        customPointMarker = { name, label, value, offset, color ->
                            if (value > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .background(
                                            MaterialTheme.colorScheme.background,
                                            CircleShape
                                        )
                                        .border(2.dp, color, CircleShape)
                                )
                            }
                        },
                        customPopup = { name, label, value, onDismiss ->
                            val transactionType = TransactionType.entries.firstOrNull {
                                it.name.title.equals(name, ignoreCase = true)
                            } ?: TransactionType.EARNINGS
                            val color = colorResource(transactionType.color)

                            if (value > 0) {
                                Popup(
                                    alignment = Alignment.Center,
                                    onDismissRequest = onDismiss
                                ) {
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        elevation = CardDefaults.cardElevation(8.dp),
                                        colors = CardDefaults.cardColors()
                                            .copy(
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
                                                name,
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
                            }
                        },
                        liveUpdateConfig = LineGraphDefaults.liveUpdateConfig(enabled = true)
                    )
//                    ComposeLineChart(
//                        labels = remember { chartData.xAxisLabels },
//                        data = remember {
//                            chartData.lineData
//                        }
//                    )
//                    VicoLineChart(
//                        chartDataCollection = chartData,
//                        modifier = Modifier.fillMaxSize(),
//                        horizontalItemPlacer = remember {
//                            HorizontalAxis.ItemPlacer.aligned(spacing = { 1 })
//                        },
//                        xValueFormatter = { value: Double ->
//                            when (periodType) {
//                                PeriodType.DAY -> "${value.toInt()}h"
//                                PeriodType.WEEK -> {
//                                    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
//                                    val index = value.toInt() - 1
//                                    days.getOrElse(index) { " " }
//                                }
//
//                                PeriodType.MONTH -> value.toInt().toString()
//                                PeriodType.YEAR -> {
//                                    val months = listOf(
//                                        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
//                                        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
//                                    )
//                                    val index = value.toInt() - 1
//                                    months.getOrElse(index) { " " }
//                                }
//                            }
//                        },
//                        yValueFormatter = { value: Double ->
//                            value.toInt().formatToAmount()
//                        }
//                    )
                }
            }

            is DataState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(MaterialTheme.shapes.medium)
                        .shimmerEffect()
                )
            }

            is DataState.Error -> {
                Text(
                    text = allTransactionChartData.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun AllTabSummaryChartEmptyView() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.PieChart,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = Color.LightGray
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "No transactions available for this period",
            style = MaterialTheme.typography.labelMedium,
            color = Color.LightGray
        )
    }
}

@Composable
fun AllTabSummarySelectorTabs(
    tabs: List<String>,
    pager: PagerState
) {
    val scope = rememberCoroutineScope()


    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedCard(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary.copy(0.2f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        ) {
            Row(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, title ->
                    val selected = pager.currentPage == index

                    Box(
                        modifier = Modifier
                            .width(80.dp) // Increased width for text
                            .height(36.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable {
                                scope.launch { pager.animateScrollToPage(index) }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AllTabSummary(
    allTransactionSummary: DataState<AllTransactionSummary>
) {
    val isLoading = allTransactionSummary !is DataState.Success
    val summary = (allTransactionSummary as? DataState.Success)?.data

    // Extract raw target values
    val flowTarget = summary?.flow ?: 0.0
    val transactionSizeTarget = summary?.transactionSize ?: 0
    val totalReceivedTarget = summary?.totalReceived ?: 0.0
    val totalSpentTarget = summary?.totalSpent ?: 0.0
    val totalSavingsTarget = summary?.totalSavings ?: 0.0

    // Master progress animation (0f -> 1f) with an smooth easing curve
    val progress by animateFloatAsState(
        targetValue = if (isLoading) 0f else 1f,
        animationSpec = tween(
            durationMillis = 1000,
            easing = FastOutSlowInEasing
        ),
        label = "summaryCountUpProgress"
    )

    // Compute live animated numerical values
    val animatedFlow = (flowTarget * progress).toLong()
    val animatedTransactionSize = (transactionSizeTarget * progress).toLong()
    val animatedTotalReceived = (totalReceivedTarget * progress).toLong()
    val animatedTotalSpent = (totalSpentTarget * progress).toLong()
    val animatedTotalSavings = (totalSavingsTarget * progress).toLong()



    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
    ) {
        AllTabSummaryCardContent(
            flow = animatedFlow,
            transactionSize = animatedTransactionSize,
            totalReceived = animatedTotalReceived,
            totalSpent = animatedTotalSpent,
            totalSavings = animatedTotalSavings
        )
    }
}

@Composable
private fun AllTabSummaryCardContent(
    flow: Long,
    transactionSize: Long,
    totalReceived: Long,
    totalSpent: Long,
    totalSavings: Long
) {
    val error = MaterialTheme.colorScheme.error
    val green = colorResource(R.color.earnings)

    val flowIconColor = remember(flow) {
        if (flow > 0) green else {
            if (flow == 0L) Color.DarkGray else error
        }
    }
    val flowIcon = remember(flow) {
        if (flow >= 0) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown
    }


    val finalFlow = remember(flow) {
        flow.formatToAmount()
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 3.dp,
                    vertical = 3.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "Net Flow",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = flowIcon,
                    contentDescription = "trend",
                    tint = flowIconColor
                )
                Text(
                    text = finalFlow,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = flowIconColor
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AllTabSummaryTransactionCard(
                icon = Icons.Default.ArrowUpward,
                text = "Total Received",
                amount = totalReceived,
                color = colorResource(R.color.earnings),
            )
            Spacer(
                modifier = Modifier.width(3.dp)
            )

            AllTabSummaryTransactionCard(
                icon = Icons.Default.ArrowDownward,
                text = "Total Spent",
                amount = totalSpent,
                color = colorResource(R.color.expense),
            )
        }

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AllTabSummaryTransactionCard(
                icon = Icons.Default.Savings,
                text = "Savings",
                amount = totalSavings,
                color = colorResource(R.color.debt),
            )

            Spacer(
                modifier = Modifier.width(3.dp)
            )

            AllTabSummaryTransactionCard(
                icon = Icons.Default.AcUnit,
                text = "Transaction Count",
                amount = transactionSize,
                color = colorResource(R.color.purple_200),
            )
        }
    }
}

@Composable
private fun AllTabSummaryTransactionCard(
    icon: ImageVector,
    text: String,
    amount: Long,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val formattedAmount = remember(amount) { amount.formatToAmount() }

    Surface(
        modifier = Modifier
            .width(130.dp)
            .height(100.dp),
        shape = MaterialTheme.shapes.large,
        shadowElevation = 1.dp,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            color.copy(
                                alpha = 0.2f
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .padding(3.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = color
                        )
                    }
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = formattedAmount,
                style = MaterialTheme.typography.labelMedium
                    .copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun AllTabSummaryCardContentShimmer(
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "Net Flow",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Box(
                modifier = Modifier
                    .width(55.dp)
                    .height(35.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .shimmerEffect()
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AllTabSummaryTransactionCardShimmer()

            Spacer(
                modifier = Modifier.width(3.dp)
            )

            AllTabSummaryTransactionCardShimmer()
        }

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AllTabSummaryTransactionCardShimmer()

            Spacer(
                modifier = Modifier.width(3.dp)
            )

            AllTabSummaryTransactionCardShimmer()
        }
    }
}

@Composable
private fun AllTabSummaryTransactionCardShimmer(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = Modifier
            .width(130.dp)
            .height(100.dp),
        shape = MaterialTheme.shapes.large,
        shadowElevation = 1.dp,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .shimmerEffect()
                    )
                }

                Box(
                    modifier = Modifier
                        .width(75.dp)
                        .height(16.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .shimmerEffect()
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(26.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .shimmerEffect()
            )
        }
    }
}