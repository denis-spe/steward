// I Worship the LORD GOD of hosts and I bless his holy name
package com.den.steward.ui.screens.detailScreen.goalDetailScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.den.steward.backend.viewModels.GoalDetailScreenViewModel
import com.den.steward.helper.pop
import com.den.steward.ui.components.BackButton
import com.den.steward.ui.components.DataDeletionDialog
import com.den.steward.ui.dataUpdate.UpdateTransactionBottomDrawerSheet
import kotlinx.coroutines.launch

@Composable
fun GoalDetailScreen(
    transactionId: String,
    viewModel: GoalDetailScreenViewModel,
    backStack: NavBackStack<NavKey>
) {
    val goalTransactionFlow = remember(transactionId) {
        viewModel.getTransaction(transactionId)
    }
    val goalTransaction by goalTransactionFlow.collectAsStateWithLifecycle()

    when (val state = goalTransaction) {
        is DataState.Loading -> {
            GoalDetailScreenLoading()
        }

        is DataState.Success -> {
            GoalDetailScreenContent(
                viewModel = viewModel,
                backStack = backStack,
                transaction = state.data
            )
        }

        is DataState.Error -> {
            GoalDetailScreenError(state.message)
        }
    }
}

@Composable
private fun GoalDetailScreenError(message: String) {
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
private fun GoalDetailScreenContent(
    backStack: NavBackStack<NavKey>,
    transaction: Transaction,
    viewModel: GoalDetailScreenViewModel
) {
    if (transaction !is Transaction.Goal) return

    val swipedState = remember { mutableStateOf<SwipeToDismissBoxState?>(null) }
    val scope = rememberCoroutineScope()
    val dataUpdateState by viewModel.dataUpdateState.collectAsStateWithLifecycle()
    val goalDetailUiState by viewModel.goalDetailUiState.collectAsStateWithLifecycle()
    val transactionToBeDeleted = remember { mutableStateListOf<Transaction>() }

    val goalDataFlow = remember(transaction) {
        viewModel.fetchFulfillmentTransactions(transaction)
    }
    val goalData by goalDataFlow.collectAsStateWithLifecycle()
    val achievement by viewModel.achievements.collectAsStateWithLifecycle()
    val weeklyAchievement by viewModel.achievementsByWeek.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            GoalDetailScreenTopBar(
                backStack = backStack,
                transaction = transaction
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.updateShowFulfillmentTransactionAdditionBottomSheet(true)
                },
                containerColor = colorResource(TransactionType.ATTAIN.color)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add"
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(
                key = "GoalDetailScreenSummary"
            ) {
                GoalDetailScreenSummary(
                    modifier = Modifier.fillParentMaxHeight(0.63f),
                    transaction = transaction,
                    achievement = achievement,
                    weeklyAchievement = weeklyAchievement
                )
            }

            item(
                key = "GoalDetailAttainAchieveLists"
            ) {
                GoalDetailAttainAchieveLists(
                    goalData = goalData,
                    swipedState = swipedState,
                    updateSelectedTransaction = viewModel.updateTransaction::updateSelectedTransaction,
                    updateSelectedTransactionToDelete = viewModel::updateSelectedTransactionToDelete,
                )
            }
        }
    }


    AttainTransactionBottomDrawerSheet(
        amount = goalDetailUiState.amount,
        selectedTransactionType = TransactionType.ATTAIN,
        isSaving = goalDetailUiState.isSaving,
        isFulfillBtnClick = goalDetailUiState.isFulfillBtnClick,
        showFulfillmentTransactionAdditionBottomSheet = goalDetailUiState.showFulfillmentTransactionAdditionBottomSheet,
        isFulfillmentValid = goalDetailUiState.isFulfillmentValid,
        isAmountCorrect = goalDetailUiState.isAmountCorrect,
        updateIsAmountCorrect = viewModel::updateIsAmountCorrect,
        currentAmount = goalDetailUiState.currentAmount,
        updateCorrectAmount = viewModel::updateCorrectAmount,
        localDateCreatedAt = goalDetailUiState.localDateCreatedAt,
        localTimeCreatedAt = goalDetailUiState.localTimeCreatedAt,
        onLocalDateChange = viewModel::updateLocalDateCreatedAt,
        onLocalTimeChange = viewModel::updateLocalTimeCreatedAt,
        isStartNotEqualToEndDateTime = goalDetailUiState.isStartNotEqualToEndDateTime,
        addFulfillmentTransaction = {
            viewModel.addAttainTransaction(transaction)
        },
        onDismissRequest = viewModel::reset
    )

    // Show the delete dialog for single transaction
    DataDeletionDialog(
        transaction = goalDetailUiState.selectedTransactionToDelete,
        onDialogShow = goalDetailUiState.openDeleteDialog,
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
private fun GoalDetailScreenTopBar(
    backStack: NavBackStack<NavKey>,
    transaction: Transaction,
    moreOptionClick: () -> Unit = {}
) {
    val isExpand = remember { mutableStateOf(false) }
    val icon = remember(isExpand.value) {
        if (isExpand.value) Icons.Default.ExpandLess else Icons.Default.ExpandMore
    }

    CenterAlignedTopAppBar(
        title = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            color = colorResource(transaction.type.color).copy(0.4f),
                            shape = CircleShape
                        )
                        .border(
                            2.dp,
                            Color.Black.copy(0.4f),
                            CircleShape
                        )
                ) {
                    Image(
                        painter = painterResource(id = transaction.getSelectedIcon.icon),
                        contentDescription = null,
                        modifier = Modifier
                            .padding(7.dp)
                            .size(25.dp)
                    )
                }

                Column {
                    Text(
                        text = transaction.getLabel,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        },
        navigationIcon = {
            BackButton {
                backStack.pop()
            }
        },
        actions = {
            IconButton(
                onClick = {
                    isExpand.value = !isExpand.value
                }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "More"
                )
            }
        }
    )
}



@Composable
private fun GoalDetailScreenLoading() {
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
                    text = "Loading your goal",
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
