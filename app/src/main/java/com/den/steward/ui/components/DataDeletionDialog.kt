// Grace and truth came through JESUS
package com.den.steward.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.den.steward.R
import com.den.steward.backend.entitles.AccountType
import com.den.steward.backend.entitles.Transaction

@Composable
fun DataDeletionDialog(
    transaction: Transaction? = null,
    size: Int = 0,
    onDialogShow: Boolean,
    onDelete: () -> Unit = {},
    onDismissRequest: () -> Unit,
) {
    if (!onDialogShow) return

    Dialog(
        onDismissRequest = onDismissRequest,
    ) {
        if (transaction != null) {

            DataDeletionContent(
                transaction = transaction,
                onDelete = onDelete,
                onDismissRequest = onDismissRequest,
            )
        } else {
            DataDeletionContent(
                size = size,
                onDelete = onDelete,
                onDismissRequest = onDismissRequest,
            )
        }
    }
}

@Composable
fun AccountDeletionDialog(
    accountType: AccountType? = null,
    size: Int = 0,
    onDialogShow: Boolean,
    onDelete: () -> Unit = {},
    onDismissRequest: () -> Unit,
) {
    if (!onDialogShow) return

    Dialog(
        onDismissRequest = onDismissRequest,
    ) {
        if (accountType != null) {

            DataDeletionContent(
                accountType = accountType,
                onDelete = onDelete,
                onDismissRequest = onDismissRequest,
            )
        } else {
            DataDeletionContent(
                size = size,
                onDelete = onDelete,
                onDismissRequest = onDismissRequest,
            )
        }
    }
}

@Composable
fun DataDeletionContent(
    transaction: Transaction,
    onDelete: () -> Unit = {},
    onDismissRequest: () -> Unit,
) {

    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.remove),
                contentDescription = "remove",
                modifier = Modifier.size(40.dp)
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Text(
                buildAnnotatedString {
                    append("Delete ")
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    ) {
                        append(transaction.getLabel)
                    }
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = MaterialTheme.typography.titleLarge.fontWeight,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Column (
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "This action cannot be undone.",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = MaterialTheme.typography.titleSmall.fontWeight
                )
                Text(
                    "Are you sure you want to delete this transaction?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        onDismissRequest()
                    }
                ) {
                    Text("Cancel")
                }

                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors().copy(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun DataDeletionContent(
    accountType: AccountType,
    onDelete: () -> Unit = {},
    onDismissRequest: () -> Unit,
) {

    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.remove),
                contentDescription = "remove",
                modifier = Modifier.size(40.dp)
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Text(
                buildAnnotatedString {
                    append("Delete ")
                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    ) {
                        append(accountType.accountName)
                    }
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = MaterialTheme.typography.titleLarge.fontWeight,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "This action cannot be undone.",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = MaterialTheme.typography.titleSmall.fontWeight
                )
                Text(
                    "Are you sure you want to delete this account?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        onDismissRequest()
                    }
                ) {
                    Text("Cancel")
                }

                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors().copy(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun DataDeletionContent(
    size: Int,
    onDelete: () -> Unit = {},
    onDismissRequest: () -> Unit,
) {

    Card {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = "Warning Icon",
                tint = MaterialTheme.colorScheme.error
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Text(
                "Delete $size transactions?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = MaterialTheme.typography.titleLarge.fontWeight
            )

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "This action cannot be undone.",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = MaterialTheme.typography.titleSmall.fontWeight
                )
                Text(
                    "Are you sure you want to delete these transactions?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(
                modifier = Modifier.height(5.dp)
            )

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        onDismissRequest()
                    }
                ) {
                    Text("Cancel")
                }

                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors().copy(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

