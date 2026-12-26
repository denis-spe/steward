// Bless be the name of the LORD GOD
package com.den.steward.ui.screens.amountAccountScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.den.steward.R
import com.den.steward.backend.entitles.AccountType
import com.den.steward.backend.states.AccountUiState
import com.den.steward.backend.states.DataState
import com.den.steward.backend.viewModels.AmountAccountViewModel
import com.den.steward.helper.formatToAmount
import com.den.steward.helper.pop
import com.den.steward.helper.setTextAndPlaceCursorAtEnd
import com.den.steward.ui.components.AccountDeletionDialog
import com.den.steward.ui.components.CustomAmountKeyBoard
import com.den.steward.ui.components.SwipeDismiss
import com.den.steward.ui.components.fields.AMOUNT_FONT_SIZE
import com.den.steward.ui.components.fields.CustomInputTransformation
import com.den.steward.ui.components.fields.CustomOutputTransformation
import kotlinx.coroutines.CoroutineScope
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
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountTypeBottomSheet(
    visible: Boolean,
    scope: CoroutineScope,
    sheetState: SheetState,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    val accountTypesIcon = AccountType.icons
    val onShowAccountIconDialog = remember { mutableStateOf(false) }
    val selectedAccountName = remember { mutableStateOf("") }
    val initialAmount = rememberTextFieldState()
    val showAmountDialog = remember { mutableStateOf(false) }


    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.fillMaxSize(),
        shape = RectangleShape,
        dragHandle = {}
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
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
                    state = rememberTextFieldState(),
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


@Composable
fun AmountFieldDialog(
    visible: Boolean,
    state: TextFieldState = rememberTextFieldState(),
    onDismiss: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    if (!visible) return
    Dialog(
        onDismissRequest = onDismiss,
    ) {
        Card(
            modifier = Modifier
                .width(300.dp)
                .height(460.dp),
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    OutlinedTextField(
                        modifier = Modifier
                            .focusRequester(focusRequester)
                            .onFocusChanged {
                                if (it.isFocused) {
                                    keyboardController?.hide()
                                }
                            },
                        state = state,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        placeholder = {
                            Text(
                                text = "0.0".toDouble().formatToAmount(),
                                fontWeight = FontWeight.Bold,
                                fontSize = AMOUNT_FONT_SIZE
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors().copy(
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        textStyle = TextStyle(
                            fontWeight = FontWeight.Bold,
                            fontSize = AMOUNT_FONT_SIZE
                        ),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            showKeyboardOnFocus = false,
                            imeAction = ImeAction.Done
                        ),
                        inputTransformation = CustomInputTransformation(),
                        outputTransformation = CustomOutputTransformation(),
                    )
                }

                item {
                    CustomAmountKeyBoard(
                        state = state,
                        focusRequester = focusRequester,
                        visible = visible,
                        contentColor = MaterialTheme.colorScheme.onBackground,
                        onDone = {
                            if (state.text.isNotEmpty()) {
                                onDismiss()
                                state.setTextAndPlaceCursorAtEnd(state.text.toString())
                            }
                        },
                        onCancel = {
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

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
                            style = MaterialTheme.typography.labelMedium.copy(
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
                            style = MaterialTheme.typography.labelMedium.copy(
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
fun AmountAccountScreenControlsAndSummary(
    accountTypes: List<AccountType>,
    onAddAccountClick: () -> Unit,
    onExchangeClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.background,
        shape = MaterialTheme.shapes.medium,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedCard(
                        onClick = onAddAccountClick,
                        shape = MaterialTheme.shapes.small,
                        elevation = CardDefaults.cardElevation(4.dp),

                        ) {
                        Text(
                            text = "Add Account",
                            modifier = Modifier.padding(8.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    Card(
                        onClick = onExchangeClick,
                        shape = MaterialTheme.shapes.small,
                        elevation = CardDefaults.cardElevation(4.dp),
                    ) {
                        Text(
                            "Exchange Amount",
                            modifier = Modifier.padding(8.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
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
fun AmountAccountScreenLazyListItem(
    accountType: AccountType,
    onUpdate: () -> Unit = {},
    onDelete: (accountType: AccountType) -> Unit = {},
    dismissState: SwipeToDismissBoxState,
) {
    val color = remember(accountType) { accountType.colorFormKey() }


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
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                            style = MaterialTheme.typography.titleMedium
                        )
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
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxHeight(),
                    shape = MaterialTheme.shapes.medium,
                    color = color.copy(0.5f).compositeOver(MaterialTheme.colorScheme.background)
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
            }
        }
    }
}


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
