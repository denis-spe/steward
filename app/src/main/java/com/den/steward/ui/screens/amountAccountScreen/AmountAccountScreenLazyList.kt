// Bless be the name of the LORD GOD
package com.den.steward.ui.screens.amountAccountScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.den.steward.backend.entitles.AccountType
import com.den.steward.backend.states.AccountUiState
import com.den.steward.backend.viewModels.AmountAccountViewModel
import com.den.steward.helper.formatToAmount
import com.den.steward.helper.title
import com.den.steward.ui.components.AccountDeletionDialog
import com.den.steward.ui.components.SwipeDismiss
import kotlinx.coroutines.launch

@Composable
fun AmountAccountScreenLazyList(
    modifier: Modifier = Modifier,
    accountTypes: List<AccountType>,
    viewModel: AmountAccountViewModel,
    accountUiState: AccountUiState
) {
    var swipedState by remember { mutableStateOf<SwipeToDismissBoxState?>(null) }
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Spacer(
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
        items(accountTypes.size, key = { it }) {
            val dismissState = rememberSwipeToDismissBoxState(
                positionalThreshold = { distance: Float ->
                    distance * 0.5f
                }
            )
            val accountType = accountTypes[it]

            AmountAccountScreenLazyListItem(
                accountType = accountType,
                dismissState = dismissState,
                onDelete = {
                    swipedState = dismissState
                    viewModel.setSelectedAccountTypeToDelete(accountType)
                },

                onUpdate = {
                    swipedState = dismissState
                    viewModel.setSelectedAccountTypeToUpdate(accountType)
                }
            )
        }

        item {
            Spacer(
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
    }

    AccountDeletionDialog(
        accountType = accountUiState.selectedAccountTypeToDelete,
        onDialogShow = accountUiState.selectedAccountTypeToDelete != null,
        onDelete = {
            viewModel.deleteAccount()
        },
    ) {
        viewModel.setSelectedAccountTypeToDelete(null)
        scope.launch {
            swipedState?.reset()
        }
    }
}

@Composable
private fun AmountAccountScreenLazyListItem(
    accountType: AccountType,
    onUpdate: () -> Unit = {},
    onDelete: (accountType: AccountType) -> Unit = {},
    dismissState: SwipeToDismissBoxState,
) {
    val color = remember(accountType) { accountType.colorFormKey() }
    val lightColor = color.copy(0.5f).compositeOver(MaterialTheme.colorScheme.background)


    SwipeDismiss(
        shape = CardDefaults.shape,
        dismissState = dismissState,
        onUpdate = onUpdate,
        onDelete = { onDelete(accountType) },
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors().copy(
                containerColor = color
            ),
            elevation = CardDefaults.cardElevation(5.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.fillMaxHeight(),
                    shape = MaterialTheme.shapes.medium,
                    color = lightColor
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(accountType.icon),
                            contentDescription = null,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(0.7f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = accountType.accountName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White
                            )
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = lightColor
                            ) {
                                Text(
                                    text = accountType.accountType.name.title,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White
                                    ),
                                    modifier = Modifier.padding(5.dp)
                                )

                            }
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 2.dp),
                        color = Color.LightGray
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = accountType.amount.formatToAmount(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}