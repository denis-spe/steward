// Glory be to the name of LORD GOD
package com.den.steward.ui.screens.amountAccountScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.den.steward.helper.formatToAmount


@Composable
fun AmountFieldButton(
    initialText: String,
    text: String,
    placeholder: String = "0.0",
    textState: TextFieldState
) {
    val showAmountDialog = remember { mutableStateOf(false) }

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
            if (textState.text.isEmpty() || showAmountDialog.value) {
                Text(
                    initialText,
                    style = MaterialTheme.typography.labelMedium
                )
            } else {
                Text(
                    text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    textState.text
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

    AmountFieldDialog(
        visible = showAmountDialog.value,
        state = textState,
        placeholder = placeholder,
        onDismiss = { showAmountDialog.value = false }
    )
}