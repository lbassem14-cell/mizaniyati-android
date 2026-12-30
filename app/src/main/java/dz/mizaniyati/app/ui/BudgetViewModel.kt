package dz.mizaniyati.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dz.mizaniyati.app.data.BudgetRepository
import dz.mizaniyati.app.model.Expense
import dz.mizaniyati.app.model.ExpenseCategory
import dz.mizaniyati.app.model.MonthlySummary
import dz.mizaniyati.app.model.QuickTemplate
import dz.mizaniyati.app.model.ShoppingItem
import dz.mizaniyati.app.util.BudgetCalculator
import dz.mizaniyati.app.util.DateHelper
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class BudgetViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BudgetRepository(application)

    val expenses: StateFlow<List<Expense>> = repository.expenses
    val shoppingItems: StateFlow<List<ShoppingItem>> = repository.shoppingItems
    val monthlyBudgetDzd: StateFlow<Double> = repository.monthlyBudgetDzd
    val quickTemplates: List<QuickTemplate> = repository.quickTemplates

    val currentSummary: StateFlow<MonthlySummary> = combine(
        expenses,
        monthlyBudgetDzd
    ) { list, budget ->
        BudgetCalculator.summarizeMonth(
            expenses = list,
            monthlyBudgetDzd = budget,
            yearMonth = DateHelper.currentYearMonth(),
            todayIso = DateHelper.todayIso()
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BudgetCalculator.summarizeMonth(
            expenses = emptyList(),
            monthlyBudgetDzd = monthlyBudgetDzd.value,
            yearMonth = DateHelper.currentYearMonth(),
            todayIso = DateHelper.todayIso()
        )
    )

    fun addExpense(
        title: String,
        amountDzd: Double,
        category: ExpenseCategory,
        dateIso: String = DateHelper.todayIso(),
        note: String = ""
    ) {
        repository.addExpense(
            title = title,
            amountDzd = amountDzd,
            category = category,
            dateIso = dateIso,
            note = note
        )
    }

    fun updateExpense(expense: Expense) {
        repository.updateExpense(expense)
    }

    fun deleteExpense(id: Long) {
        repository.deleteExpense(id)
    }

    fun addShoppingItem(name: String, estimatedDzd: Double, category: ExpenseCategory) {
        repository.addShoppingItem(name, estimatedDzd, category)
    }

    fun markShoppingItemBought(item: ShoppingItem, actualAmountDzd: Double) {
        repository.markShoppingItemBought(item, actualAmountDzd)
    }

    fun deleteShoppingItem(id: Long) {
        repository.deleteShoppingItem(id)
    }

    fun setMonthlyBudget(amountDzd: Double) {
        repository.setMonthlyBudget(amountDzd)
    }

    fun buildCurrentMonthCsv(): String =
        repository.buildMonthlyCsv(DateHelper.currentYearMonth())
}
