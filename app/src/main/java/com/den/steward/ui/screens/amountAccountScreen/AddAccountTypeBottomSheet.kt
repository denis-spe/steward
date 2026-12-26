package com.den.steward.ui.screens.amountAccountScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import com.den.steward.R
import com.den.steward.backend.entitles.AccountType
import com.den.steward.backend.entitles.AccountTypes
import com.den.steward.helper.formatToAmount
import com.den.steward.helper.title
import com.den.steward.ui.screens.amountAccountScreen.components.AccountTypeIconDialog
import com.den.steward.ui.screens.amountAccountScreen.components.AmountFieldDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountTypeBottomSheet(
    visible: Boolean,
    scope: CoroutineScope,
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onSubmit: (
        accountName: String,
        initialAmount: String,
        selectedAccountName: String,
        accountTypes: AccountTypes
    ) -> Unit
) {
    if (!visible) return
    val accountTypesIcon = AccountType.icons
    val onShowAccountIconDialog = remember { mutableStateOf(false) }
    val selectedAccountName = remember { mutableStateOf("") }
    val initialAmount = rememberTextFieldState()
    val showAmountDialog = remember { mutableStateOf(false) }
    val state = rememberTextFieldState()
    val accountTypesState = remember { mutableStateOf(AccountTypes.CURRENT) }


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
                    .fillMaxWidth()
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
                            "Account",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            "Create a new account",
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
                    OutlinedTextField(
                        state = state,
                        label = {
                            Text(
                                "Add Your Account Name",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        inputTransformation = InputTransformation.maxLength(16),
                        shape = CardDefaults.shape
                    )

                    Card(
                        onClick = {
                            onShowAccountIconDialog.value = true
                        },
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
                            if (selectedAccountName.value.isEmpty()) {
                                Text(
                                    "Select Account Icon",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            } else {
                                Text(
                                    selectedAccountName.value,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )

                                Image(
                                    painter = painterResource(
                                        id = accountTypesIcon
                                            .getOrElse(
                                                selectedAccountName.value
                                            ) { R.drawable.cash }
                                    ),
                                    contentDescription = null,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }

                    Card(
                        onClick = {
                            showAmountDialog.value = true
                        },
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
                            if (initialAmount.text.isEmpty() || showAmountDialog.value) {
                                Text(
                                    "Initial Amount",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            } else {
                                Text(
                                    "Your Initial Amount",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )

                                Text(
                                    initialAmount.text
                                        .toString()
                                        .toDouble()
                                        .formatToAmount(),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }

                    Card(
                        onClick = {
                            accountTypesState.value =
                                if (accountTypesState.value == AccountTypes.CURRENT) {
                                    AccountTypes.SAVINGS
                                } else {
                                    AccountTypes.CURRENT
                                }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(2.dp),
                        colors = CardDefaults.cardColors().copy(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                "Account Type",
                                style = MaterialTheme.typography.labelMedium
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AccountTypes.entries.forEach { accountType ->
                                    FilterChip(
                                        selected = accountTypesState.value == accountType,
                                        onClick = {
                                            accountTypesState.value = accountType
                                        },
                                        label = {
                                            Text(
                                                accountType.name.title,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    )
                                }

                            }
                        }
                    }
                }
            }

            Card(
                onClick = {
                    onSubmit(
                        state.text.toString(),
                        initialAmount.text.toString(),
                        selectedAccountName.value,
                        accountTypesState.value
                    )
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
                        "Create Account",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                    )
                }
            }

        }
    }

    AccountTypeIconDialog(
        visible = onShowAccountIconDialog.value,
        onDismiss = { onShowAccountIconDialog.value = false },
        onConfirm = {
            selectedAccountName.value = it.accountName
            onShowAccountIconDialog.value = false
        }
    )

    AmountFieldDialog(
        visible = showAmountDialog.value,
        state = initialAmount,
        onDismiss = { showAmountDialog.value = false }
    )
}