package com.example.expenseplanner_tracker.model

import com.example.expenseplanner_tracker.R

enum class TransactionType {
    INCOME,
    EXPENSE,
    SAVING
}

enum class ExpenseCategory(val displayName: String) {
    SAVINGS("Savings"),
    LIVING_EXPENSES("Living Expenses"),
    ENTERTAINMENT("Entertainment"),
    HOUSEHOLD_EXPENSES("Household Expenses"),
    OTHERS("Others")
}

val ExpenseCategory.displayNameRes: Int
    get() = when (this) {
        ExpenseCategory.SAVINGS -> R.string.cat_savings
        ExpenseCategory.LIVING_EXPENSES -> R.string.cat_living
        ExpenseCategory.ENTERTAINMENT -> R.string.cat_entertainment
        ExpenseCategory.HOUSEHOLD_EXPENSES -> R.string.cat_household
        ExpenseCategory.OTHERS -> R.string.cat_others
    }

val TransactionType.displayNameRes: Int
    get() = when (this) {
        TransactionType.INCOME -> R.string.type_income
        TransactionType.EXPENSE -> R.string.type_expense
        TransactionType.SAVING -> R.string.type_saving
    }

data class Transaction(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val amount: Double,
    val date: Long,
    val type: TransactionType,
    val category: ExpenseCategory? = null,
    val sourceOrGoal: String? = null,
    val description: String? = null
)
