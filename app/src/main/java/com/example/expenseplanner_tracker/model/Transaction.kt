package com.example.expenseplanner_tracker.model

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
