// Glory be to name of LORD GOD
package com.den.steward.ui.components.fields

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.den.steward.R
import com.den.steward.backend.entitles.AccountType
import com.den.steward.helper.formatToAmount

@Composable
fun AccountField(
    colorResId: Int,
    selectedAccount: AccountType,
    accounts: List<AccountType>,
    onAccountSelected: (AccountType) -> Unit
) {
    val color = colorResource(id = colorResId)
    val accountSample = accounts.take(3)
    var showAllAccountsState by remember { mutableStateOf(false) }


    TransactionFieldCard(
        title = "Account",
        headlineContent = {
            Text(
                text = selectedAccount.accountName.ifEmpty { "Cash" },
                style = MaterialTheme.typography.labelMedium,
            )
        },
        leadingContent = {
            Image(
                painter = painterResource(id = R.drawable.payment),
                contentDescription = "account",
                modifier = Modifier.size(ICON_SIZE)
            )
        },
        trailingContent = {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                LazyRow(
                    modifier = Modifier.width(150.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    accountSample.forEach { accountType ->
                        val isSelected = accountType.accountName == selectedAccount.accountName
                        val border = if (isSelected) BorderStroke(1.dp, color) else null

                        item(
                            key = accountType.accountName
                        ) {
                            OutlinedIconButton(
                                onClick = { onAccountSelected(accountType) },
                                border = border
                            ) {
                                Image(
                                    painter = painterResource(id = accountType.icon),
                                    contentDescription = accountType.accountName,
                                    modifier = Modifier.size(ICON_SIZE)
                                )
                            }
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = {
                                showAllAccountsState = true
                            },
                            border = BorderStroke(1.dp, color)
                        ) {
                            Text(
                                text = "+More",
                                style = MaterialTheme.typography.labelMedium,
                                color = color
                            )
                        }
                    }
                }
            }
        }
    ) {
//        val currentIndex = accountSample.indexOfFirst { it.accountName == selectedAccount.accountName }
//        if (currentIndex != -1 && accountSample.isNotEmpty()) {
//            val nextIndex = (currentIndex + 1) % accountSample.size
//            onAccountSelected(accountSample[nextIndex])
//        }

        showAllAccountsState = true
    }

    if (showAllAccountsState) {
        Dialog(
            onDismissRequest = { showAllAccountsState = false },
        ) {
            Card(
                modifier = Modifier
                    .width(300.dp)
                    .height(400.dp),
                shape = MaterialTheme.shapes.extraLarge,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "Accounts",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                "Select an account for this transaction",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }

                        Spacer(
                            modifier = Modifier.size(5.dp)
                        )

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            contentPadding = PaddingValues(5.dp)
                        ) {
                            items(accounts.size) { index ->
                                val account = accounts[index]
                                val isSelected = account.accountName == selectedAccount.accountName
                                val border = if (isSelected) BorderStroke(1.dp, color) else null

                                Surface(
                                    modifier = Modifier.width(20.dp),
                                    shape = MaterialTheme.shapes.medium,
                                    onClick = {
                                        onAccountSelected(account)
                                        showAllAccountsState = false
                                    },
                                    border = border
                                ) {
                                    Column(
                                        modifier = Modifier.padding(5.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Image(
                                            painter = painterResource(id = account.icon),
                                            contentDescription = account.accountName,
                                            modifier = Modifier.size(30.dp)
                                        )

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = account.accountName,
                                                style = MaterialTheme.typography.labelMedium,
                                            )

                                            Text(
                                                text = account.amount.formatToAmount(),
                                                style = MaterialTheme.typography.labelLarge,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }


                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 40.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { showAllAccountsState = false }
                        ) {
                            Text(
                                "Cancel",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = color
                                )
                            )
                        }

                        Text(
                            "|",
                            color = color

                        )

                        TextButton(
                            onClick = { showAllAccountsState = false }
                        ) {
                            Text(
                                "Done",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = color
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
