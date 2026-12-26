// Love the LORD your GOD with all your heart and with all your soul and with
// all your might and love your neighbor as yourself
package com.den.steward.ui.screens.amountAccountScreen.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.den.steward.R
import com.den.steward.backend.entitles.AccountType
import com.den.steward.helper.formatToAmount
import kotlinx.collections.immutable.ImmutableList

@Composable
fun AccountTypeIconDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (accountType: AccountType) -> Unit
) {
    if (!visible) return

    val accountTypesIcon = AccountType.icons
    val selectedAccountName = remember { mutableStateOf("") }


    Dialog(
        onDismissRequest = onDismiss,
    ) {
        Card(
            modifier = Modifier
                .width(300.dp)
                .height(460.dp),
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
                        modifier = Modifier.fillMaxHeight(0.9f),
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        contentPadding = PaddingValues(5.dp)
                    ) {
                        items(accountTypesIcon.size) { index ->
                            val keys = accountTypesIcon.keys.toList()
                            val values = accountTypesIcon.values.toList()
                            val accountName = keys[index]

                            val isSelected = accountName == selectedAccountName.value
                            val border = if (isSelected) BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary
                            ) else null

                            Surface(
                                modifier = Modifier.width(20.dp),
                                shape = MaterialTheme.shapes.medium,
                                onClick = {
                                    selectedAccountName.value = accountName
                                },
                                border = border
                            ) {
                                Column(
                                    modifier = Modifier.padding(5.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        painter = painterResource(
                                            id = accountTypesIcon
                                                .getOrElse(
                                                    accountName
                                                ) { R.drawable.cash }
                                        ),
                                        contentDescription = accountName,
                                        modifier = Modifier.size(30.dp)
                                    )

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = accountName,
                                            style = MaterialTheme.typography.labelMedium,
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
                        onClick = { onDismiss() }
                    ) {
                        Text(
                            "Cancel",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    Text(
                        "|",
                        color = MaterialTheme.colorScheme.primary
                    )

                    TextButton(
                        onClick = {
                            onConfirm(
                                AccountType(
                                    accountName = selectedAccountName.value,
                                    accountIconName = selectedAccountName.value,
                                )
                            )
                            onDismiss()
                        }
                    ) {
                        Text(
                            "Done",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AccountDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    description: String,
    selectedAccountType: AccountType,
    accountTypes: ImmutableList<AccountType>,
    onConfirm: (accountType: AccountType) -> Unit
) {
    if (!visible) return
    val selectedAccountState = remember { mutableStateOf(selectedAccountType) }

    Dialog(
        onDismissRequest = onDismiss,
    ) {
        Card(
            modifier = Modifier
                .width(300.dp)
                .height(460.dp),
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
                            description,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }

                    Spacer(
                        modifier = Modifier.size(5.dp)
                    )

                    LazyVerticalGrid(
                        modifier = Modifier.fillMaxHeight(0.9f),
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        contentPadding = PaddingValues(5.dp)
                    ) {
                        items(accountTypes.size) { index ->
                            val account = accountTypes[index]
                            val amount = account.amount.toString()
                            val accountName = account.accountName

                            val formattedAmount = remember(amount) {
                                (amount.toDoubleOrNull() ?: 0.0).formatToAmount()
                            }

                            val isSelected = accountName == selectedAccountState.value.accountName
                            val border = if (isSelected) BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.primary
                            ) else null

                            Surface(
                                modifier = Modifier.width(20.dp),
                                shape = MaterialTheme.shapes.medium,
                                onClick = {
                                    selectedAccountState.value = account
                                },
                                border = border
                            ) {
                                Column(
                                    modifier = Modifier.padding(5.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        painter = painterResource(
                                            id = account.icon
                                        ),
                                        contentDescription = accountName,
                                        modifier = Modifier.size(30.dp)
                                    )

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = accountName,
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                        Text(
                                            text = formattedAmount,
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
                        onClick = { onDismiss() }
                    ) {
                        Text(
                            "Cancel",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    Text(
                        "|",
                        color = MaterialTheme.colorScheme.primary
                    )

                    TextButton(
                        onClick = {
                            onConfirm(
                                selectedAccountState.value
                            )
                            onDismiss()
                        }
                    ) {
                        Text(
                            "Done",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }
    }
}