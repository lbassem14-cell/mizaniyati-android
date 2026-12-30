package dz.mizaniyati.app

import dz.mizaniyati.app.model.BudgetAlertLevel
import dz.mizaniyati.app.model.Expense
import dz.mizaniyati.app.model.ExpenseCategory
import dz.mizaniyati.app.util.BudgetCalculator
import dz.mizaniyati.app.util.CurrencyFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class BudgetCalculatorTest {

    @Test
    fun formatDzd_formatsWholeAndDecimalAmounts() {
        assertEquals("\u20661,500\u2069 د.ج", CurrencyFormatter.formatDzd(1500.0))
        assertEquals("\u206615,000\u2069 د.ج", CurrencyFormatter.formatDzd(15000.0))
        assertEquals("\u2066250.5\u2069 د.ج", CurrencyFormatter.formatDzd(250.5))
    }

    @Test
    fun summarizeMonth_calculatesDailyMonthlyAndAlerts() {
        val expenses = listOf(
            Expense(1, "خبز وحليب", 100.0, ExpenseCategory.FOOD, "2026-12-30"),
            Expense(2, "خضار", 1400.0, ExpenseCategory.VEGETABLES_FRUITS, "2026-12-30"),
            Expense(3, "فاتورة الكهرباء", 4500.0, ExpenseCategory.BILLS, "2026-12-10"),
            Expense(4, "مصاريف شهر سابق", 2000.0, ExpenseCategory.OTHER, "2026-11-28")
        )

        val summary = BudgetCalculator.summarizeMonth(
            expenses = expenses,
            monthlyBudgetDzd = 10000.0,
            yearMonth = "2026-12",
            todayIso = "2026-12-30"
        )

        assertEquals(6000.0, summary.totalMonthSpentDzd, 0.01)
        assertEquals(1500.0, summary.totalTodaySpentDzd, 0.01)
        assertEquals(4000.0, summary.remainingDzd, 0.01)
        assertEquals(BudgetAlertLevel.NORMAL, summary.alertLevel)
        assertEquals(4500.0, summary.categoryTotals[ExpenseCategory.BILLS] ?: 0.0, 0.01)
    }

    @Test
    fun summarizeMonth_triggersWarningAndExceededLevels() {
        val warnSummary = BudgetCalculator.summarizeMonth(
            expenses = listOf(Expense(1, "لحم", 8000.0, ExpenseCategory.MEAT_DAIRY, "2026-12-30")),
            monthlyBudgetDzd = 10000.0,
            yearMonth = "2026-12",
            todayIso = "2026-12-30"
        )
        assertEquals(BudgetAlertLevel.WARNING_75, warnSummary.alertLevel)

        val exceededSummary = BudgetCalculator.summarizeMonth(
            expenses = listOf(Expense(1, "مشتريات", 12000.0, ExpenseCategory.HOME, "2026-12-30")),
            monthlyBudgetDzd = 10000.0,
            yearMonth = "2026-12",
            todayIso = "2026-12-30"
        )
        assertEquals(BudgetAlertLevel.EXCEEDED, exceededSummary.alertLevel)
        assertEquals(-2000.0, exceededSummary.remainingDzd, 0.01)
    }
}
