package com.example.expenseplanner_tracker.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import com.example.expenseplanner_tracker.data.BudgetSettings
import com.example.expenseplanner_tracker.data.ExpenseRepository
import com.example.expenseplanner_tracker.model.ExpenseCategory
import com.example.expenseplanner_tracker.model.Transaction
import com.example.expenseplanner_tracker.model.TransactionType
import java.util.Calendar

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ExpenseRepository(application)

    val transactions = mutableStateListOf<Transaction>()
    val budgetSettings = mutableStateOf(BudgetSettings(20.0, 50.0, 30.0))
    val themeMode = mutableStateOf("SYSTEM")
    val languageCode = mutableStateOf("SYSTEM")

    // Active Month/Year Selection (Defaults to Current Month/Year)
    val selectedMonth = mutableStateOf(Calendar.getInstance().get(Calendar.MONTH))
    val selectedYear = mutableStateOf(Calendar.getInstance().get(Calendar.YEAR))

    init {
        loadData()
    }

    private fun loadData() {
        transactions.clear()
        transactions.addAll(repository.getTransactions())
        budgetSettings.value = repository.getBudgetSettings()
        themeMode.value = repository.getThemeMode()
        languageCode.value = repository.getLanguageCode()
    }

    fun updateThemeMode(mode: String) {
        themeMode.value = mode
        repository.saveThemeMode(mode)
    }

    fun updateLanguageCode(code: String) {
        languageCode.value = code
        repository.saveLanguageCode(code)
    }

    fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        category: ExpenseCategory? = null,
        sourceOrGoal: String? = null,
        date: Long = System.currentTimeMillis(),
        description: String? = null
    ) {
        val newTx = Transaction(
            id = java.util.UUID.randomUUID().toString(),
            title = title,
            amount = amount,
            date = date,
            type = type,
            category = category,
            sourceOrGoal = sourceOrGoal,
            description = description
        )
        transactions.add(0, newTx)
        // Sort transactions by date descending to keep them ordered
        val sortedList = transactions.sortedByDescending { it.date }
        transactions.clear()
        transactions.addAll(sortedList)
        repository.saveTransactions(transactions)
    }

    fun deleteTransaction(transaction: Transaction) {
        transactions.remove(transaction)
        repository.saveTransactions(transactions)
    }

    fun updateBudgetSettings(savings: Double, living: Double, entertainment: Double) {
        val newSettings = BudgetSettings(savings, living, entertainment)
        budgetSettings.value = newSettings
        repository.saveBudgetSettings(newSettings)
    }

    // Month Navigation Functions
    fun nextMonth() {
        if (selectedMonth.value == Calendar.DECEMBER) {
            selectedMonth.value = Calendar.JANUARY
            selectedYear.value += 1
        } else {
            selectedMonth.value += 1
        }
    }

    fun previousMonth() {
        if (selectedMonth.value == Calendar.JANUARY) {
            selectedMonth.value = Calendar.DECEMBER
            selectedYear.value -= 1
        } else {
            selectedMonth.value -= 1
        }
    }

    // Date Range Calculations
    fun getSelectedMonthStart(): Long {
        val cal = Calendar.getInstance()
        cal.set(selectedYear.value, selectedMonth.value, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun getSelectedMonthEnd(): Long {
        val cal = Calendar.getInstance()
        cal.set(selectedYear.value, selectedMonth.value, 1, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.MONTH, 1)
        return cal.timeInMillis - 1
    }

    // Rollover Math (Carry-over from all months prior to the selected one)
    val carryOverBalance: Double
        get() {
            val limit = getSelectedMonthStart()
            val priorTransactions = transactions.filter { it.date < limit }
            val priorIncome = priorTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val priorExpenses = priorTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            val priorSavings = priorTransactions.filter { it.type == TransactionType.SAVING }.sumOf { it.amount }
            return priorIncome - priorExpenses - priorSavings
        }

    // Monthly-Filtered Transactions List
    val filteredTransactions: List<Transaction>
        get() {
            val start = getSelectedMonthStart()
            val end = getSelectedMonthEnd()
            return transactions.filter { it.date in start..end }
        }

    // Monthly-Filtered Calculations
    val totalIncome: Double
        get() = filteredTransactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }

    val totalExpenses: Double
        get() = filteredTransactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }

    val totalManualSavings: Double
        get() = filteredTransactions.filter { it.type == TransactionType.SAVING }.sumOf { it.amount }

    val expenseSavings: Double
        get() = filteredTransactions.filter { it.type == TransactionType.EXPENSE && it.category == ExpenseCategory.SAVINGS }.sumOf { it.amount }

    val totalSavings: Double
        get() = totalManualSavings + expenseSavings

    val totalSpending: Double
        get() = filteredTransactions.filter {
            it.type == TransactionType.EXPENSE && it.category != ExpenseCategory.SAVINGS
        }.sumOf { it.amount }

    val livingExpenses: Double
        get() = filteredTransactions.filter { it.type == TransactionType.EXPENSE && it.category == ExpenseCategory.LIVING_EXPENSES }.sumOf { it.amount }

    val entertainmentExpenses: Double
        get() = filteredTransactions.filter { it.type == TransactionType.EXPENSE && it.category == ExpenseCategory.ENTERTAINMENT }.sumOf { it.amount }

    val householdExpenses: Double
        get() = filteredTransactions.filter { it.type == TransactionType.EXPENSE && it.category == ExpenseCategory.HOUSEHOLD_EXPENSES }.sumOf { it.amount }

    val otherExpenses: Double
        get() = filteredTransactions.filter { it.type == TransactionType.EXPENSE && it.category == ExpenseCategory.OTHERS }.sumOf { it.amount }

    // Budget Calculations (Calculated on monthly income)
    val recommendedSavingsAmount: Double
        get() = totalIncome * (budgetSettings.value.savingsPercentage / 100.0)

    val recommendedLivingAmount: Double
        get() = totalIncome * (budgetSettings.value.livingPercentage / 100.0)

    val recommendedEntertainmentAmount: Double
        get() = totalIncome * (budgetSettings.value.entertainmentPercentage / 100.0)

    val recommendedSpendAmount: Double
        get() = recommendedLivingAmount + recommendedEntertainmentAmount

    val remainingToSpend: Double
        get() = recommendedSpendAmount - totalSpending
}
