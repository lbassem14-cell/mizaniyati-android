package dz.mizaniyati.app.model

import androidx.compose.ui.graphics.Color

enum class ExpenseCategory(
    val arabicLabel: String,
    val colorHex: Long
) {
    FOOD("مواد غذائية", 0xFF2E7D32),
    VEGETABLES_FRUITS("خضار وفواكه", 0xFF558B2F),
    MEAT_DAIRY("لحوم وألبان", 0xFFC62828),
    BILLS("فواتير وخدمات", 0xFF1565C0),
    TRANSPORT("نقل ومواصلات", 0xFFEF6C00),
    HEALTH("صحة وأدوية", 0xFF00838F),
    HOME("مستلزمات المنزل", 0xFF6A1B9A),
    OTHER("مصاريف أخرى", 0xFF546E7A);

    val color: Color
        get() = Color(colorHex)

    companion object {
        fun fromName(name: String): ExpenseCategory =
            entries.firstOrNull { it.name == name } ?: OTHER
    }
}

data class Expense(
    val id: Long = 0L,
    val title: String,
    val amountDzd: Double,
    val category: ExpenseCategory,
    val dateIso: String, // YYYY-MM-DD
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class ShoppingItem(
    val id: Long = 0L,
    val name: String,
    val estimatedDzd: Double,
    val category: ExpenseCategory,
    val isBought: Boolean = false
)

data class QuickTemplate(
    val title: String,
    val defaultAmountDzd: Double,
    val category: ExpenseCategory
)

enum class BudgetAlertLevel {
    NORMAL,
    WARNING_75,
    CRITICAL_90,
    EXCEEDED
}

data class MonthlySummary(
    val monthlyBudgetDzd: Double,
    val totalMonthSpentDzd: Double,
    val totalTodaySpentDzd: Double,
    val remainingDzd: Double,
    val progressRatio: Float,
    val alertLevel: BudgetAlertLevel,
    val categoryTotals: Map<ExpenseCategory, Double>
)
