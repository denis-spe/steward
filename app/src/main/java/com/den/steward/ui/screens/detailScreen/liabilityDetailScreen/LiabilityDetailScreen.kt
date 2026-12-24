// Glory be to name of the LORD GOD
package com.den.steward.ui.screens.detailScreen.liabilityDetailScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.den.steward.R
import com.den.steward.backend.entitles.Transaction
import com.den.steward.backend.entitles.TransactionType
import com.den.steward.backend.states.DataState
import com.den.steward.backend.viewModels.LiabilityDetailScreenViewModel
import com.den.steward.helper.pop
import com.den.steward.helper.title
import com.den.steward.ui.components.BackButton
import com.den.steward.ui.components.DataDeletionDialog
import com.den.steward.ui.dataUpdate.UpdateTransactionBottomDrawerSheet
import kotlinx.coroutines.launch

@Composable
fun LiabilityDetailScreen(
    transactionId: String,
    viewModel: LiabilityDetailScreenViewModel,
    backStack: NavBackStack<NavKey>
) {
    val goalTransactionFlow = remember(transactionId) {
        viewModel.getTransaction(transactionId)
    }
    val goalTransaction by goalTransactionFlow.collectAsStateWithLifecycle()

    when (val state = goalTransaction) {
        is DataState.Loading -> {
            LiabilityDetailScreenLoading()
        }

        is DataState.Success -> {
            LiabilityDetailScreenContent(
                viewModel = viewModel,
                backStack = backStack,
                transaction = state.data
            )
        }

        is DataState.Error -> {
            if (state.message == "Liability not found") {
                LiabilityDetailScreenOnDeleting()
                backStack.pop()
            } else {
                LiabilityDetailScreenError(state.message)
            }
        }
    }
}

@Composable
fun LiabilityDetailScreenError(message: String) {
    Surface {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(
                    painter = painterResource(R.drawable.circle_error),
                    contentDescription = "Error",
                    modifier = Modifier.size(100.dp)
                )

                Text(
                    text = message,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun LiabilityDetailScreenContent(
    viewModel: LiabilityDetailScreenViewModel,
    backStack: NavBackStack<NavKey>,
    transaction: Transaction
) {
    val dataUpdateState by viewModel.dataUpdateState.collectAsStateWithLifecycle()
    val liabilityDetailUiState by viewModel.liabilityDetailUiState.collectAsStateWithLifecycle()
    val transactionToBeDeleted = remember { mutableStateListOf<Transaction>() }
    val swipedState = remember { mutableStateOf<SwipeToDismissBoxState?>(null) }
    val scope = rememberCoroutineScope()
    val fulfillTransactionType = if (transaction is Transaction.Debt)
        TransactionType.SETTLEMENT else TransactionType.REPAYMENT

    val fulfillDataFlow = remember(transaction) {
        viewModel.fetchFulfillmentTransactions(
            transaction,
            fulfillment = fulfillTransactionType
        )
    }
    val fulfillData by fulfillDataFlow.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            LiabilityDetailScreenTopBar(
                backStack = backStack,
                transaction = transaction,
                onDelete = {
                    viewModel.updateOpenDeleteDialog(true)
                    viewModel.updateSelectedTransactionToDelete(transaction)
                },
                onUpdate = {
                    viewModel.updateSelectedTransaction(transaction)
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.updateShowFulfillmentTransactionAdditionBottomSheet(true)
                },
                containerColor = colorResource(fulfillTransactionType.color)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LiabilityDetailScreenLazyList(
                transaction = transaction,
                fulfillData = fulfillData,
                updateTransaction = viewModel.updateTransaction,
                swipedState = swipedState,
                updateSelectedTransactionToDelete = viewModel::updateSelectedTransactionToDelete
            )
        }
    }


    // Show the delete dialog for single transaction
    DataDeletionDialog(
        transaction = liabilityDetailUiState.selectedTransactionToDelete,
        onDialogShow = liabilityDetailUiState.openDeleteDialog,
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

    LiabilityDetailScreenAddFulfillment(
        transaction = transaction,
        viewModel = viewModel
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LiabilityDetailScreenTopBar(
    backStack: NavBackStack<NavKey>,
    transaction: Transaction,
    onDelete: () -> Unit = {},
    onUpdate: () -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                "${transaction.type.name.title} Liability",
                style = MaterialTheme.typography.titleMedium
            )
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
private fun LiabilityDetailScreenLoading() {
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
private fun LiabilityDetailScreenOnDeleting() {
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
                    text = "Deleting Liability...",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}