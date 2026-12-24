// Glory be to the name of LORD GOD
package com.den.steward.ui.screens.detailScreen.liabilityDetailScreen

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.den.steward.R
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.backend.states.DataState
import com.den.steward.backend.useCase.UpdateTransactionUseCase
import com.den.steward.helper.formatedWeekDayDateTime
import com.den.steward.helper.toLocalDateTime
import com.den.steward.ui.componentExtenison.shimmerEffect
import com.den.steward.ui.components.SwipeDismiss
import com.den.steward.ui.theme.ExtendedTheme

@Composable
fun LiabilityDetailScreenLazyList(
    fulfillData: DataState<List<Transaction>>,
    transaction: Transaction,
    updateTransaction: UpdateTransactionUseCase,
    swipedState: MutableState<SwipeToDismissBoxState?>,
    updateSelectedTransactionToDelete: (transaction: Transaction) -> Unit
) {
    val fulfillmentTitle = if (transaction is Transaction.Debt) {
        "Settlements"
    } else {
        "Repayments"
    }

    val fulfillmentIcon = if (transaction is Transaction.Debt) {
        painterResource(R.drawable.ic_refund)
    } else {
        painterResource(R.drawable.ic_repayment)
    }

    val color = colorResource(
        if (transaction is Transaction.Debt) {
            TransactionType.SETTLEMENT.color
        } else {
            TransactionType.REPAYMENT.color
        }
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        stickyHeader(key = "LiabilityDetailScreenSummary") {
            LiabilityDetailScreenSummary(transaction)
        }

        when (fulfillData) {
            is DataState.Success -> {
                val data = fulfillData.data
                if (data.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.size(10.dp))
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = color.copy(0.2f),
                                shape = CircleShape

                            ) {
                                Box(
                                    modifier = Modifier.size(30.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = fulfillmentIcon,
                                        contentDescription = "Icon",
                                        modifier = Modifier.size(18.dp),
                                        colorFilter = ColorFilter.tint(color)
                                    )
                                }
                            }

                            Text(
                                text = fulfillmentTitle,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                            )
                        }
                    }

                    items(data.size, key = { data[it].id }) {
                        val fulfillmentTransaction = data[it]
                        val dismissState = rememberSwipeToDismissBoxState(
                            positionalThreshold = { distance: Float ->
                                distance * 0.5f
                            }
                        )

                        FulfillmentTransactionCard(
                            modifier = Modifier
                                .padding(bottom = 5.dp)
                                .animateItem(),
                            fulfillmentTransaction = fulfillmentTransaction,
                            dismissState = dismissState,
                            onUpdate = {
                                swipedState.value = dismissState
                                updateTransaction.updateSelectedTransaction(fulfillmentTransaction)
                            },
                            onDelete = {
                                swipedState.value = dismissState
                                updateSelectedTransactionToDelete(fulfillmentTransaction)
                            }
                        )
                    }
                } else {
                    item(key = "NoFulfillmentTransactions") {
                        Box(
                            modifier = Modifier
                                .fillParentMaxHeight(0.6f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            NoFulfillmentTransactions()
                        }
                    }
                }
            }

            is DataState.Error -> {
                item(key = "FulfillmentTransactionsError") {
                    LiabilityDetailScreenLazyListError(fulfillData.message)
                }
            }

            is DataState.Loading -> {
                item {
                    Spacer(modifier = Modifier.size(10.dp))
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = color.copy(0.2f),
                            shape = CircleShape

                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .shimmerEffect(),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .widthIn(min = 100.dp)
                                .height(20.dp)
                                .clip(CircleShape)
                                .shimmerEffect()
                        )
                    }
                }

                items(5, key = { it }) {
                    FulfillmentTransactionCardShimmer(
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
fun NoFulfillmentTransactions(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_empty_transactions),
                contentDescription = "Empty Transactions",
                modifier = Modifier.size(100.dp),
            )
            Spacer(modifier = Modifier.size(5.dp))
            Text(
                text = "No Fulfillment Transactions",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}


@Composable
fun LiabilityDetailScreenLazyListError(message: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.WarningAmber,
            contentDescription = "Error",
            modifier = Modifier.size(100.dp),
            tint = Color(0xFFDC3030)
        )

        Spacer(modifier = Modifier.size(5.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun FulfillmentTransactionCardShimmer(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 5.dp),
        color = ExtendedTheme.colors.lightGray,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column {
            Column(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(30.dp)
                        .clip(CircleShape)
                        .shimmerEffect()
                )
            }
            HorizontalDivider()
            Surface(
                color = ExtendedTheme.colors.lightGray,
                modifier = modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(160.dp)
                            .height(20.dp)
                            .clip(CircleShape)
                            .shimmerEffect()
                    )
                }
            }
        }
    }
}

@Composable
fun FulfillmentTransactionCard(
    modifier: Modifier = Modifier,
    fulfillmentTransaction: Transaction,
    dismissState: SwipeToDismissBoxState,
    onUpdate: () -> Unit = {},
    onDelete: () -> Unit = {},
    onClick: () -> Unit = {}
) {
    val state = remember {
        object {
            val type = fulfillmentTransaction.type
            val selectedIcon = fulfillmentTransaction.getSelectedIcon
            val label = fulfillmentTransaction.getLabel
            val amount = fulfillmentTransaction.getFormattedAmountOrValue
            val createdAt =
                fulfillmentTransaction.createdAt.toLocalDateTime().formatedWeekDayDateTime
        }
    }

    val color = colorResource(state.type.color)
    val shape = RoundedCornerShape(10.dp)

    SwipeDismiss(
        dismissState = dismissState,
        shape = shape,
        onUpdate = onUpdate,
        onDelete = onDelete,
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(),
            color = ExtendedTheme.colors.lightGray,
            shape = shape,
            onClick = onClick
        ) {
            Column {
                Text(
                    text = state.amount,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 5.dp)
                )
                HorizontalDivider()
                Surface(
                    color = ExtendedTheme.colors.lightGray,
                    modifier = modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.createdAt,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 5.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiabilityDetailScreenSummary(transaction: Transaction) {
    val state = remember(transaction) {
        object {
            val type = transaction.type
            val selectedIcon = transaction.getSelectedIcon
            val label = transaction.getLabel
            val amount = transaction.getFormattedAmountOrValue
            val totalFulfill = transaction.getTotalFulfil
            val remaining = transaction.getRemaining
            val fulfillLabel = when (transaction.type) {
                TransactionType.DEBT -> "Settled"
                else -> "Repaid"
            }
            val fulfillAvg = transaction.getFulfillAverage
            val createdAt = transaction.createdAt.toLocalDateTime().formatedWeekDayDateTime
        }
    }

    Card(
        colors = CardDefaults.cardColors().copy(
            containerColor = colorResource(state.type.color)
                .copy(0.2f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Image(
                    painter = painterResource(state.selectedIcon.icon),
                    contentDescription = "Icon",
                    modifier = Modifier.size(60.dp)
                )
            }

            Column {
                Text(
                    text = state.label,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    )
                )

                Column {
                    Text(
                        text = transaction.getFormattedAmountOrValue,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        "${state.fulfillLabel}: ${state.totalFulfill}",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        "Remaining: ${state.remaining}",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        state.createdAt,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.Gray
                        )
                    )
                }
            }
        }
    }
}