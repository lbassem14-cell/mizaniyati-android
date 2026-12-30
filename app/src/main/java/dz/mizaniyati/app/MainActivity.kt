package dz.mizaniyati.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import dz.mizaniyati.app.model.Expense
import dz.mizaniyati.app.ui.AnalyticsScreen
import dz.mizaniyati.app.ui.BudgetViewModel
import dz.mizaniyati.app.ui.DashboardScreen
import dz.mizaniyati.app.ui.EditBudgetDialog
import dz.mizaniyati.app.ui.ExpenseFormDialog
import dz.mizaniyati.app.ui.HistoryScreen
import dz.mizaniyati.app.ui.ShoppingListScreen
import dz.mizaniyati.app.ui.theme.MizaniyatiTheme

enum class AppTab(val label: String, val icon: ImageVector) {
    DASHBOARD("الرئيسية", Icons.Rounded.Dashboard),
    HISTORY("السجل", Icons.Rounded.History),
    ANALYTICS("التقارير", Icons.Rounded.BarChart),
    SHOPPING("المشتريات", Icons.Rounded.Checklist)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MizaniyatiTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MizaniyatiApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MizaniyatiApp(viewModel: BudgetViewModel = viewModel()) {
    val context = LocalContext.current
    val summary by viewModel.currentSummary.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val shoppingItems by viewModel.shoppingItems.collectAsState()
    val monthlyBudget by viewModel.monthlyBudgetDzd.collectAsState()

    var currentTab by remember { mutableStateOf(AppTab.DASHBOARD) }
    var showAddExpense by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<Expense?>(null) }
    var showEditBudget by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "ميزانيتي • ${currentTab.label}",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            if (currentTab == AppTab.DASHBOARD || currentTab == AppTab.HISTORY) {
                FloatingActionButton(
                    onClick = { showAddExpense = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "إضافة مصروف")
                }
            }
        },
        bottomBar = {
            NavigationBar {
                AppTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (currentTab) {
            AppTab.DASHBOARD -> DashboardScreen(
                summary = summary,
                recentExpenses = expenses,
                quickTemplates = viewModel.quickTemplates,
                onEditBudgetClick = { showEditBudget = true },
                onQuickAddTemplate = { template ->
                    viewModel.addExpense(
                        title = template.title,
                        amountDzd = template.defaultAmountDzd,
                        category = template.category,
                        note = "إضافة سريعة"
                    )
                },
                onEditExpense = { editingExpense = it },
                onDeleteExpense = { viewModel.deleteExpense(it) },
                modifier = Modifier.padding(innerPadding)
            )

            AppTab.HISTORY -> HistoryScreen(
                expenses = expenses,
                onEditExpense = { editingExpense = it },
                onDeleteExpense = { viewModel.deleteExpense(it) },
                modifier = Modifier.padding(innerPadding)
            )

            AppTab.ANALYTICS -> AnalyticsScreen(
                summary = summary,
                onExportCsvClick = {
                    val csv = viewModel.buildCurrentMonthCsv()
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_SUBJECT, "تقرير ميزانيتي الشهري")
                        putExtra(Intent.EXTRA_TEXT, csv)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "مشاركة التقرير"))
                },
                modifier = Modifier.padding(innerPadding)
            )

            AppTab.SHOPPING -> ShoppingListScreen(
                itemsList = shoppingItems,
                onAddItem = { name, est, cat -> viewModel.addShoppingItem(name, est, cat) },
                onMarkBought = { item, actual -> viewModel.markShoppingItemBought(item, actual) },
                onDeleteItem = { viewModel.deleteShoppingItem(it) },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (showAddExpense) {
        ExpenseFormDialog(
            onDismiss = { showAddExpense = false },
            onSave = { title, amount, category, dateIso, note ->
                viewModel.addExpense(title, amount, category, dateIso, note)
            }
        )
    }

    editingExpense?.let { expenseToEdit ->
        ExpenseFormDialog(
            initialExpense = expenseToEdit,
            onDismiss = { editingExpense = null },
            onSave = { title, amount, category, dateIso, note ->
                viewModel.updateExpense(
                    expenseToEdit.copy(
                        title = title,
                        amountDzd = amount,
                        category = category,
                        dateIso = dateIso,
                        note = note
                    )
                )
            }
        )
    }

    if (showEditBudget) {
        EditBudgetDialog(
            currentBudgetDzd = monthlyBudget,
            onDismiss = { showEditBudget = false },
            onSave = { newBudget -> viewModel.setMonthlyBudget(newBudget) }
        )
    }
}
