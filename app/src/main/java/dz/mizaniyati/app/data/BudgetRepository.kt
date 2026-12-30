package dz.mizaniyati.app.data

import android.content.Context
import dz.mizaniyati.app.model.Expense
import dz.mizaniyati.app.model.ExpenseCategory
import dz.mizaniyati.app.model.QuickTemplate
import dz.mizaniyati.app.model.ShoppingItem
import dz.mizaniyati.app.util.DateHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BudgetRepository(context: Context) {
    private val db = BudgetDatabaseHelper(context.applicationContext)
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _expenses = MutableStateFlow(db.getAllExpenses())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    private val _shoppingItems = MutableStateFlow(db.getAllShoppingItems())
    val shoppingItems: StateFlow<List<ShoppingItem>> = _shoppingItems.asStateFlow()

    private val _monthlyBudgetDzd = MutableStateFlow(
        prefs.getFloat(KEY_MONTHLY_BUDGET, DEFAULT_MONTHLY_BUDGET_DZD).toDouble()
    )
    val monthlyBudgetDzd: StateFlow<Double> = _monthlyBudgetDzd.asStateFlow()

    val quickTemplates: List<QuickTemplate> = listOf(
        QuickTemplate("خبز", 30.0, ExpenseCategory.FOOD),
        QuickTemplate("حليب", 50.0, ExpenseCategory.MEAT_DAIRY),
        QuickTemplate("خضار وفواكه", 600.0, ExpenseCategory.VEGETABLES_FRUITS),
        QuickTemplate("قهوة / شاي", 150.0, ExpenseCategory.FOOD),
        QuickTemplate("نقل / بنزين", 500.0, ExpenseCategory.TRANSPORT),
        QuickTemplate("لحم / دجاج", 1200.0, ExpenseCategory.MEAT_DAIRY)
    )

    fun addExpense(
        title: String,
        amountDzd: Double,
        category: ExpenseCategory,
        dateIso: String = DateHelper.todayIso(),
        note: String = ""
    ) {
        if (amountDzd <= 0.0 || title.isBlank()) return
        db.insertExpense(
            Expense(
                title = title.trim(),
                amountDzd = amountDzd,
                category = category,
                dateIso = dateIso,
                note = note.trim()
            )
        )
        _expenses.value = db.getAllExpenses()
    }

    fun deleteExpense(id: Long) {
        db.deleteExpense(id)
        _expenses.value = db.getAllExpenses()
    }

    fun updateExpense(expense: Expense) {
        if (expense.amountDzd <= 0.0 || expense.title.isBlank()) return
        db.updateExpense(
            expense.copy(
                title = expense.title.trim(),
                note = expense.note.trim()
            )
        )
        _expenses.value = db.getAllExpenses()
    }

    fun addShoppingItem(name: String, estimatedDzd: Double, category: ExpenseCategory) {
        if (name.isBlank()) return
        db.insertShoppingItem(
            ShoppingItem(
                name = name.trim(),
                estimatedDzd = estimatedDzd.coerceAtLeast(0.0),
                category = category
            )
        )
        _shoppingItems.value = db.getAllShoppingItems()
    }

    fun markShoppingItemBought(item: ShoppingItem, actualAmountDzd: Double) {
        val amount = if (actualAmountDzd > 0.0) actualAmountDzd else item.estimatedDzd
        if (amount > 0.0) {
            addExpense(
                title = item.name,
                amountDzd = amount,
                category = item.category,
                dateIso = DateHelper.todayIso(),
                note = "من قائمة المشتريات"
            )
        }
        db.deleteShoppingItem(item.id)
        _shoppingItems.value = db.getAllShoppingItems()
    }

    fun deleteShoppingItem(id: Long) {
        db.deleteShoppingItem(id)
        _shoppingItems.value = db.getAllShoppingItems()
    }

    fun setMonthlyBudget(amountDzd: Double) {
        if (amountDzd <= 0.0) return
        prefs.edit().putFloat(KEY_MONTHLY_BUDGET, amountDzd.toFloat()).apply()
        _monthlyBudgetDzd.value = amountDzd
    }

    fun buildMonthlyCsv(yearMonth: String): String {
        val header = "التاريخ,البند,الفئة,المبلغ (د.ج),ملاحظات"
        val rows = _expenses.value
            .filter { it.dateIso.startsWith(yearMonth) }
            .map { e ->
                val safeTitle = e.title.replace(",", " ")
                val safeNote = e.note.replace(",", " ")
                "${e.dateIso},$safeTitle,${e.category.arabicLabel},${e.amountDzd},$safeNote"
            }
        return (listOf(header) + rows).joinToString("\n")
    }

    companion object {
        private const val PREFS_NAME = "mizaniyati_prefs"
        private const val KEY_MONTHLY_BUDGET = "monthly_budget_dzd"
        private const val DEFAULT_MONTHLY_BUDGET_DZD = 60000f
    }
}
