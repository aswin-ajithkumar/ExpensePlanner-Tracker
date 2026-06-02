package com.example.expenseplanner_tracker.data

import android.content.Context
import android.content.SharedPreferences
import com.example.expenseplanner_tracker.model.Transaction
import com.example.expenseplanner_tracker.model.TransactionType
import com.example.expenseplanner_tracker.model.ExpenseCategory

data class BudgetSettings(
    val savingsPercentage: Double,
    val livingPercentage: Double,
    val entertainmentPercentage: Double
)

class ExpenseRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("expense_planner_prefs", Context.MODE_PRIVATE)

    fun getTransactions(): List<Transaction> {
        val set = prefs.getStringSet("transactions", emptySet()) ?: emptySet()
        return set.mapNotNull { deserializeTransaction(it) }.sortedByDescending { it.date }
    }

    fun saveTransactions(transactions: List<Transaction>) {
        val set = transactions.map { serializeTransaction(it) }.toSet()
        prefs.edit().putStringSet("transactions", set).apply()
    }

    fun getBudgetSettings(): BudgetSettings {
        val savings = prefs.getFloat("target_savings", 20f).toDouble()
        val living = prefs.getFloat("target_living", 50f).toDouble()
        val entertainment = prefs.getFloat("target_entertainment", 30f).toDouble()
        return BudgetSettings(savings, living, entertainment)
    }

    fun saveBudgetSettings(settings: BudgetSettings) {
        prefs.edit()
            .putFloat("target_savings", settings.savingsPercentage.toFloat())
            .putFloat("target_living", settings.livingPercentage.toFloat())
            .putFloat("target_entertainment", settings.entertainmentPercentage.toFloat())
            .apply()
    }

    fun getThemeMode(): String {
        return prefs.getString("theme_mode", "SYSTEM") ?: "SYSTEM"
    }

    fun saveThemeMode(mode: String) {
        prefs.edit().putString("theme_mode", mode).apply()
    }

    fun getLanguageCode(): String {
        return prefs.getString("language_code", "SYSTEM") ?: "SYSTEM"
    }

    fun saveLanguageCode(code: String) {
        prefs.edit().putString("language_code", code).apply()
    }

    private fun serializeTransaction(t: Transaction): String {
        val categoryStr = t.category?.name ?: "null"
        val sourceOrGoalStr = t.sourceOrGoal ?: "null"
        val titleEncoded = java.net.URLEncoder.encode(t.title, "UTF-8")
        val sourceOrGoalEncoded = java.net.URLEncoder.encode(sourceOrGoalStr, "UTF-8")
        val descriptionStr = t.description ?: "null"
        val descriptionEncoded = java.net.URLEncoder.encode(descriptionStr, "UTF-8")
        return "${t.id},${titleEncoded},${t.amount},${t.date},${t.type.name},${categoryStr},${sourceOrGoalEncoded},${descriptionEncoded}"
    }

    private fun deserializeTransaction(s: String): Transaction? {
        return try {
            val parts = s.split(",")
            if (parts.size < 7) return null
            val id = parts[0]
            val title = java.net.URLDecoder.decode(parts[1], "UTF-8")
            val amount = parts[2].toDouble()
            val date = parts[3].toLong()
            val type = TransactionType.valueOf(parts[4])
            val category = if (parts[5] == "null") null else ExpenseCategory.valueOf(parts[5])
            val sourceOrGoalStr = java.net.URLDecoder.decode(parts[6], "UTF-8")
            val sourceOrGoal = if (sourceOrGoalStr == "null") null else sourceOrGoalStr
            val description = if (parts.size >= 8) {
                val descStr = java.net.URLDecoder.decode(parts[7], "UTF-8")
                if (descStr == "null") null else descStr
            } else {
                null
            }
            Transaction(id, title, amount, date, type, category, sourceOrGoal, description)
        } catch (e: Exception) {
            null
        }
    }
}
