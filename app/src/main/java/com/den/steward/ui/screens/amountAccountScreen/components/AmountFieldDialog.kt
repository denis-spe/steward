package com.den.steward.ui.screens.amountAccountScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.den.steward.helper.getCurrencySymbol
import com.den.steward.helper.setTextAndPlaceCursorAtEnd
import com.den.steward.ui.components.CustomAmountKeyBoard
import com.den.steward.ui.components.fields.AMOUNT_FONT_SIZE
import com.den.steward.ui.components.fields.CustomInputTransformation
import com.den.steward.ui.components.fields.CustomOutputTransformation

@Composable
fun AmountFieldDialog(
    visible: Boolean,
    state: TextFieldState = rememberTextFieldState(),
    placeholder: String = "0.0",
    onDismiss: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val symbol = getCurrencySymbol()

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
                        leadingIcon = {
                            Text(
                                symbol,
                                fontWeight = FontWeight.Bold,
                                fontSize = AMOUNT_FONT_SIZE
                            )
                        },
                        state = state,
                        lineLimits = TextFieldLineLimits.SingleLine,
                        placeholder = {
                            Text(
                                text = placeholder,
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