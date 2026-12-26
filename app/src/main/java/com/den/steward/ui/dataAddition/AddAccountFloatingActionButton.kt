// Glory be to name of LORD GOD of hosts
package com.den.steward.ui.dataAddition

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.FloatingActionButtonElevation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.den.steward.ui.screens.screenManager.AmountAccountRouter

@Composable
fun AddAccountFloatingActionButton(
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    elevation: FloatingActionButtonElevation = FloatingActionButtonDefaults.elevation(),
    backStack: NavBackStack<NavKey>,
) {
    val isDark = isSystemInDarkTheme()

    val color = remember(isDark) {
        if (isDark) {
            Color(0xFFFF5722)
        } else {
            Color(0xFF1AA8AD)
        }
    }
    FloatingActionButton(
        onClick = { backStack.add(AmountAccountRouter) },
        shape = shape,
        elevation = elevation,
        modifier = modifier.size(44.dp),
        containerColor = color,
        contentColor = MaterialTheme.colorScheme.onSecondary
    ) {
        Icon(
            imageVector = Icons.Default.AccountBalance,
            contentDescription = "Add Transaction",
            tint = Color.White,
        )
    }
}

