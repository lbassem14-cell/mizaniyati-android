package dz.mizaniyati.app.util

import dz.mizaniyati.app.model.BudgetAlertLevel
import dz.mizaniyati.app.model.Expense
import dz.mizaniyati.app.model.ExpenseCategory
import dz.mizaniyati.app.model.MonthlySummary
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CurrencyFormatter {
    private val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = ' '
        decimalSeparator = '.'
    }

    private val wholeFormat = DecimalFormat("#,##0", symbols)
    private val decimalFormat = DecimalFormat("#,##0.##", symbols)

    fun formatDzd(amount: Double): String {
        val formatted = if (amount % 1.0 == 0.0) {
            wholeFormat.format(amount)
        } else {
            decimalFormat.format(amount)
        }
        return "$formatted د.ج"
    }
}

object DateHelper {
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val monthFormat = SimpleDateFormat("yyyy-MM", Locale.US)
    private val arabicDisplayFormat = SimpleDateFormat("EEEE d MMMM", Locale("ar", "DZ"))
    private val arabicMonthYearFormat = SimpleDateFormat("MMMM yyyy", Locale("ar", "DZ"))

    fun todayIso(date: Date = Date()): String = isoFormat.format(date)

    fun currentYearMonth(date: Date = Date()): String = monthFormat.format(date)

    fun formatArabicDay(isoDate: String): String {
        return try {
            val parsed = isoFormat.parse(isoDate) ?: return isoDate
            arabicDisplayFormat.format(parsed)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatCurrentArabicMonth(date: Date = Date()): String {
        return arabicMonthYearFormat.format(date)
    }
}

object BudgetCalculator {
    fun summarizeMonth(
        expenses: List<Expense>,
        monthlyBudgetDzd: Double,
        yearMonth: String,
        todayIso: String
    ): MonthlySummary {
        val monthExpenses = expenses.filter { it.dateIso.startsWith(yearMonth) }
        val totalMonth = monthExpenses.sumOf { it.amountDzd }
        val totalToday = monthExpenses
            .filter { it.dateIso == todayIso }
            .sumOf { it.amountDzd }
        val remaining = monthlyBudgetDzd - totalMonth
        val ratio = if (monthlyBudgetDzd > 0.0) {
            (totalMonth / monthlyBudgetDzd).toFloat()
        } else {
            0f
        }

        val alertLevel = when {
            monthlyBudgetDzd <= 0.0 -> BudgetAlertLevel.NORMAL
            ratio >= 1.0f -> BudgetAlertLevel.EXCEEDED
            ratio >= 0.90f -> BudgetAlertLevel.CRITICAL_90
            ratio >= 0.75f -> BudgetAlertLevel.WARNING_75
            else -> BudgetAlertLevel.NORMAL
        }

        val byCategory = mutableMapOf<ExpenseCategory, Double>()
        for (expense in monthExpenses) {
            byCategory[expense.category] = (byCategory[expense.category] ?: 0.0) + expense.amountDzd
        }

        return MonthlySummary(
            monthlyBudgetDzd = monthlyBudgetDzd,
            totalMonthSpentDzd = totalMonth,
            totalTodaySpentDzd = totalToday,
            remainingDzd = remaining,
            progressRatio = ratio.coerceIn(0f, 1f),
            alertLevel = alertLevel,
            categoryTotals = byCategory
        )
    }
}
