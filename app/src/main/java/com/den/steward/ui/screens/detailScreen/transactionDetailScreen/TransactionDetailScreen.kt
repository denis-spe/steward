package com.den.steward.ui.screens.detailScreen.transactionDetailScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Update
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.states.DataState
import com.den.steward.backend.viewModels.TransactionDetailScreenViewModel
import com.den.steward.helper.formattedDate
import com.den.steward.helper.formattedTime
import com.den.steward.helper.pop
import com.den.steward.helper.title
import com.den.steward.helper.toLocalDateTime
import com.den.steward.ui.components.BackButton
import com.den.steward.ui.components.DataDeletionDialog
import com.den.steward.ui.dataUpdate.UpdateTransactionBottomDrawerSheet
import com.den.steward.ui.theme.ExtendedTheme
import kotlinx.coroutines.launch

@Composable
fun TransactionDetailScreen(
    transactionId: String,
    viewModel: TransactionDetailScreenViewModel,
    backStack: NavBackStack<NavKey>
) {
    val goalTransactionFlow = remember(transactionId) {
        viewModel.getTransaction(transactionId)
    }
    val goalTransaction by goalTransactionFlow.collectAsStateWithLifecycle()

    when (val state = goalTransaction) {
        is DataState.Loading -> {
            TransactionDetailScreenLoading()
        }

        is DataState.Success -> {
            TransactionDetailScreenContent(
                viewModel = viewModel,
                backStack = backStack,
                transaction = state.data
            )
        }

        is DataState.Error -> {
            if (state.message == "Transaction not found") {
                TransactionDetailScreenDelete()
                backStack.pop()

            } else {
                TransactionDetailScreenError(state.message)
            }
        }
    }
}

@Composable
private fun TransactionDetailScreenError(message: String) {
    Surface {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    modifier = Modifier.size(60.dp),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )

                Text(
                    text = message,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@Composable
private fun TransactionDetailScreenContent(
    viewModel: TransactionDetailScreenViewModel,
    backStack: NavBackStack<NavKey>,
    transaction: Transaction
) {
    val dataUpdateState by viewModel.dataUpdateState.collectAsStateWithLifecycle()
    val transactionDetailUiState by viewModel.transactionDetailUiState.collectAsStateWithLifecycle()
    val transactionToBeDeleted = remember { mutableStateListOf<Transaction>() }
    val swipedState = remember { mutableStateOf<SwipeToDismissBoxState?>(null) }
    val scope = rememberCoroutineScope()
    val color = colorResource(transaction.type.color)
    val dateTime = transaction.createdAt.toLocalDateTime()
    val scroll = rememberScrollState()

    Scaffold(
        topBar = {
            TransactionDetailScreenTopBar(
                backStack = backStack,
                onDelete = {
                    viewModel.updateOpenDeleteDialog(true)
                    viewModel.updateSelectedTransactionToDelete(transaction)
                },
                onUpdate = {
                    viewModel.updateSelectedTransaction(transaction)
                }
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            OutlinedCard(
                modifier = Modifier
                    .padding(50.dp),
                elevation = CardDefaults.cardElevation(4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                border = BorderStroke(1.dp, color.copy(0.3f))
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(300.dp)
                        .padding(10.dp, 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(
                            painter = painterResource(transaction.getSelectedIcon.icon),
                            contentDescription = "Transaction Icon",
                            modifier = Modifier.size(100.dp)
                        )
                        Text(
                            transaction.getLabel,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            transaction.type.name.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            transaction.getFormattedAmountOrValue,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            dateTime.formattedTime,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            dateTime.formattedDate,
                            style = MaterialTheme.typography.titleMedium
                        )
                        transaction.getAffectedAmount?.let {
                            Text(
                                "${it.label} Account",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.Gray
                                )
                            )
                        }
                    }

                    if (transaction.getNote.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .widthIn(300.dp)
                                .heightIn(max = 200.dp)
                                .verticalScroll(scroll),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                transaction.getNote,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Surface(
                            color = color.copy(0.2f),
                            shape = CircleShape
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(transaction.type.icon),
                                    contentDescription = "Payment Method Icon",
                                    colorFilter = ColorFilter.tint(color),
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                        }

                        transaction.getPaymentMethodOrNull?.let {
                            Surface(
                                color = ExtendedTheme.colors.lightGray.copy(0.8f),
                                shape = CircleShape
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(it.icon),
                                        contentDescription = "Payment Method Icon",
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Show the delete dialog for single transaction
    DataDeletionDialog(
        transaction = transactionDetailUiState.selectedTransactionToDelete,
        onDialogShow = transactionDetailUiState.openDeleteDialog,
        onDelete = {
            viewModel.deleteTransaction(transactionToBeDeleted)
            scope.launch {
                swipedState.value?.reset()
            }
        },
    ) {
        viewModel.updateOpenDeleteDialog(false)
        scope.launch {
            swipedState.value?.reset()
        }
    }

    UpdateTransactionBottomDrawerSheet(
        dataUpdateState = dataUpdateState,
        updateCorrectNote = viewModel.updateTransaction::updateCurrentNote,
        updateCorrectLabel = viewModel.updateTransaction::updateCurrentLabel,
        updateSelectedIcon = viewModel.updateTransaction::updateSelectedIcon,
        updatePaymentMethod = viewModel.updateTransaction::updatePaymentMethod,
        updateCorrectAmount = viewModel.updateTransaction::updateCurrentAmount,
        updateIsLabelCorrect = viewModel.updateTransaction::updateIsLabelCorrect,
        updateIsAmountCorrect = viewModel.updateTransaction::updateIsAmountCorrect,
        updateIsAffectingAmount = viewModel.updateTransaction::updateIsAffectingAmount,
        onLocalTimeChange = viewModel.updateTransaction::onLocalTimeChangeUpdate,
        onLocalDateChange = viewModel.updateTransaction::onLocalDateChangeUpdate,
        onExchange = viewModel.updateTransaction::onExchange,
        onTransactionUpdate = {
            viewModel.onUpdateTransaction()
            scope.launch {
                swipedState.value?.reset()
            }
        },
        reset = {
            viewModel.updateTransaction.onReset()
            scope.launch {
                swipedState.value?.reset()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionDetailScreenTopBar(
    backStack: NavBackStack<NavKey>,
    onDelete: () -> Unit,
    onUpdate: () -> Unit
) {
    TopAppBar(
        title = {

        },
        navigationIcon = {
            BackButton {
                backStack.pop()
            }
        },
        actions = {

            IconButton(
                onClick = onUpdate
            ) {
                Icon(
                    imageVector = Icons.Default.Update,
                    contentDescription = "Update",
                )
            }

            IconButton(
                onClick = {
                    onDelete()
                }
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = "Delete",
                )
            }
        }
    )
}

@Composable
private fun TransactionDetailScreenLoading() {
    Surface {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun TransactionDetailScreenDelete() {
    Surface {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator()
                Text(
                    text = "Deleting transaction...",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}