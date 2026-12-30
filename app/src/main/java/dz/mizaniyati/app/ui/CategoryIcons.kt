package dz.mizaniyati.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.ui.graphics.vector.ImageVector
import dz.mizaniyati.app.model.ExpenseCategory

fun ExpenseCategory.icon(): ImageVector = when (this) {
    ExpenseCategory.FOOD -> Icons.Rounded.ShoppingBasket
    ExpenseCategory.VEGETABLES_FRUITS -> Icons.Rounded.Eco
    ExpenseCategory.MEAT_DAIRY -> Icons.Rounded.Restaurant
    ExpenseCategory.BILLS -> Icons.Rounded.ReceiptLong
    ExpenseCategory.TRANSPORT -> Icons.Rounded.DirectionsCar
    ExpenseCategory.HEALTH -> Icons.Rounded.LocalHospital
    ExpenseCategory.HOME -> Icons.Rounded.Home
    ExpenseCategory.OTHER -> Icons.Rounded.Category
}
