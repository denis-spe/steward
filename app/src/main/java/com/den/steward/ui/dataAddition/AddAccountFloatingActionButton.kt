// Glory be to name of LORD GOD of hosts
package com.den.steward.ui.dataAddition

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.den.steward.ui.screens.screenManager.AmountAccountRouter
import com.den.steward.ui.theme.ExtendedTheme

@Composable
fun AddAccountFloatingActionButton(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    backStack: NavBackStack<NavKey>,
) {
    FloatingActionButton(
        onClick = { backStack.add(AmountAccountRouter) },
        shape = shape,
        elevation = elevation,
        modifier = modifier,
        containerColor = ExtendedTheme.colors.tertiary,
        contentColor = MaterialTheme.colorScheme.onSecondary
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
            contentDescription = "Add Transaction"
        )
    }
}

