// Bless be the name of the LORD GOD
package com.den.steward.ui.screens.amountAccountScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.den.steward.R
import com.den.steward.backend.entitles.AccountType
import com.den.steward.backend.states.DataState
import com.den.steward.backend.viewModels.AmountAccountViewModel
import com.den.steward.helper.pop
import com.den.steward.ui.screens.amountAccountScreen.components.AmountAccountScreenControlsAndSummary
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmountAccountScreen(
    viewModel: AmountAccountViewModel,
    backStack: NavBackStack<NavKey>
) {
    val accountTypes by viewModel.accountTypes.collectAsStateWithLifecycle()
    val accountUiState by viewModel.accountUiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                modifier = Modifier.padding(5.dp),
                title = {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        onClick = { backStack.pop() },
                        shadowElevation = 4.dp
                    ) {
                        Text(
                            "Accounts",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                },
                navigationIcon = {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        onClick = { backStack.pop() },
                        shadowElevation = 4.dp
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBackIosNew,
                            contentDescription = null,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val state = accountTypes) {
                is DataState.Loading -> {
                    AmountAccountScreenLoading()
                }

                is DataState.Success -> {
                    val data = state.data
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        AmountAccountScreenControlsAndSummary(
                            accountTypes = data,
                            onAddAccountClick = {
                                viewModel.updateShowAddAccountBottomSheet(true)
                                scope.launch {
                                    sheetState.show()
                                }
                            },
                            onExchangeClick = {
                                viewModel.updateShowExchangeAmountBottomSheet(true)
                            }
                        )
                        if (data.isEmpty()) {
                            AmountAccountScreenLazyListEmpty()
                        } else {
                            AmountAccountScreenLazyList(
                                accountTypes = data,
                                accountUiState = accountUiState,
                                viewModel = viewModel
                            )
                        }
                    }

                    ExchangeAmountBottomSheet(
                        visible = accountUiState.showExchangeAmountBottomSheet,
                        scope = scope,
                        sheetState = sheetState,
                        accountType = data.toImmutableList(),
                        onDismiss = { viewModel.updateShowExchangeAmountBottomSheet(false) },
                        onSubmit = viewModel::exchangeAmount
                    )
                }

                is DataState.Error -> {
                    AmountAccountScreenError(message = state.message)
                }
            }
        }
    }

    AddAccountTypeBottomSheet(
        visible = accountUiState.showAddAccountBottomSheet,
        onDismiss = { viewModel.updateShowAddAccountBottomSheet(false) },
        scope = scope,
        sheetState = sheetState
    ) { accountName, initialAmount, selectedAccountName, accountTypes ->
        viewModel.addAmountAccount(
            accountType = AccountType(
                accountName = accountName,
                amount = initialAmount.toDoubleOrNull() ?: 0.0,
                accountIconName = selectedAccountName,
                accountType = accountTypes
            )
        )
        scope.launch {
            sheetState.hide()
        }
    }
}

@Composable
fun AmountAccountScreenError(message: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.circle_error),
                contentDescription = null
            )
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AmountAccountScreenLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()

            Text(
                text = "Loading...",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AmountAccountScreenLazyListEmpty(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.empty_list),
                contentDescription = null
            )

            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No Account found",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Add an account to start",
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
