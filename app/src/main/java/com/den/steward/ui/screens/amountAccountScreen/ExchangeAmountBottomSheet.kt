// Bless be the name of the LORD GOD
package com.den.steward.ui.screens.amountAccountScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.den.steward.backend.entitles.AccountType
import com.den.steward.helper.formatResult
import com.den.steward.ui.screens.amountAccountScreen.components.AccountDialog
import com.den.steward.ui.screens.amountAccountScreen.components.AmountFieldButton
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExchangeAmountBottomSheet(
    visible: Boolean,
    scope: CoroutineScope,
    sheetState: SheetState,
    accountType: ImmutableList<AccountType>,
    onDismiss: () -> Unit,
    onSubmit: (
        exchangeValue: Double,
        fromAccount: AccountType,
        toAccount: AccountType
    ) -> Boolean
) {
    if (!visible || accountType.size < 2) return
    val fromAccount = remember(accountType) { mutableStateOf(accountType[0]) }
    val toAccount = remember(accountType) { mutableStateOf(accountType[1]) }
    val onFromAccountClickState = remember { mutableStateOf(false) }
    val onToAccountClickState = remember { mutableStateOf(false) }
    val amountState = rememberTextFieldState()


    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
        dragHandle = {}
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Account Exchange",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            "Exchange amount between accounts",
                            style = MaterialTheme.typography.labelSmall

                        )
                    }

                    Card(
                        onClick = {
                            scope.launch {
                                sheetState.hide()
                                onDismiss()
                            }
                        },
                        shape = MaterialTheme.shapes.extraLarge,
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = null,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    AmountFieldButton(
                        initialText = "Amount To Exchange",
                        text = "Amount",
                        textState = amountState,
                        placeholder = fromAccount.value.amount.formatResult
                    )

                    ExchangeButton(
                        fromAccount = fromAccount.value,
                        toAccountType = toAccount.value,
                        onFromAccountClick = {
                            onFromAccountClickState.value = true
                        },
                        onToAccountClick = {
                            onToAccountClickState.value = true
                        }
                    )

                }
            }

            Card(
                onClick = {
                    val exchangeValue = amountState.text.toString().toDoubleOrNull() ?: 0.0

                    val isSubmitted = onSubmit(
                        exchangeValue,
                        fromAccount.value,
                        toAccount.value
                    )

                    if (isSubmitted) {
                        scope.launch {
                            sheetState.hide()
                            onDismiss()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                colors = CardDefaults.cardColors().copy(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Proceed",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                    )
                }
            }

        }
    }

    AccountDialog(
        visible = onFromAccountClickState.value,
        onDismiss = {
            onFromAccountClickState.value = false
        },
        description = "From which account?",
        selectedAccountType = fromAccount.value,
        accountTypes = accountType,
        onConfirm = {
            fromAccount.value = it
        }
    )

    AccountDialog(
        visible = onToAccountClickState.value,
        onDismiss = {
            onToAccountClickState.value = false
        },
        description = "To which account?",
        selectedAccountType = toAccount.value,
        accountTypes = accountType,
        onConfirm = {
            toAccount.value = it
        }
    )
}

@Composable
fun ExchangeButton(
    fromAccount: AccountType,
    toAccountType: AccountType,
    onFromAccountClick: () -> Unit,
    onToAccountClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors().copy(
            containerColor = MaterialTheme.colorScheme.background
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ExchangeButtonPart("From", fromAccount, onClick = onFromAccountClick)
            Text(
                "->",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            )
            ExchangeButtonPart("To", toAccountType, onClick = onToAccountClick)
        }
    }
}

@Composable
fun ExchangeButtonPart(
    label: String,
    accountType: AccountType,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Image(
                    painter = painterResource(accountType.icon),
                    contentDescription = null,
                    modifier = Modifier.size(30.dp)
                )

                Text(
                    accountType.accountName,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
