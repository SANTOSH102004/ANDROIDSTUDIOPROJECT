package com.example.myapplication.utils

import com.example.myapplication.data.local.dao.CategoryTotal

object AIInsightHelper {
    
    /**
     * Analyzes monthly expenses and provides AI-like insights based on spending patterns.
     * 
     * Rules:
     * - If Food > 40% → "You are spending too much on food."
     * - If Shopping > 30% → "Consider reducing shopping expenses."
     * - Otherwise → "Your spending looks balanced."
     */
    fun analyzeExpenses(categoryTotals: List<CategoryTotal>): String {
        if (categoryTotals.isEmpty()) {
            return "No expenses to analyze. Start adding expenses to get insights!"
        }
        
        val totalExpenses = categoryTotals.sumOf { it.total }
        if (totalExpenses == 0.0) {
            return "No expenses to analyze. Start adding expenses to get insights!"
        }
        
        val categoryPercentages = categoryTotals.map { categoryTotal ->
            val percentage = (categoryTotal.total / totalExpenses) * 100
            Pair(categoryTotal.category, percentage)
        }.toMap()
        
        // Check Food spending
        val foodPercentage = categoryPercentages[Category.FOOD.displayName] ?: 0.0
        if (foodPercentage > 40) {
            return "You are spending too much on food. Your food expenses are ${String.format("%.1f", foodPercentage)}% of total spending. Consider cooking at home more often."
        }
        
        // Check Shopping spending
        val shoppingPercentage = categoryPercentages[Category.SHOPPING.displayName] ?: 0.0
        if (shoppingPercentage > 30) {
            return "Consider reducing shopping expenses. Your shopping expenses are ${String.format("%.1f", shoppingPercentage)}% of total spending. Try implementing a shopping freeze day."
        }
        
        // Check Bills spending
        val billsPercentage = categoryPercentages[Category.BILLS.displayName] ?: 0.0
        if (billsPercentage > 50) {
            return "Your bills are quite high at ${String.format("%.1f", billsPercentage)}% of total spending. Look for ways to reduce utility costs."
        }
        
        // Check Transport spending
        val transportPercentage = categoryPercentages[Category.TRANSPORT.displayName] ?: 0.0
        if (transportPercentage > 30) {
            return "Transport costs are ${String.format("%.1f", transportPercentage)}% of total spending. Consider using public transportation or carpooling."
        }
        
        // Default - balanced spending
        return "Your spending looks balanced! Great job managing your expenses across different categories."
    }
    
    /**
     * Provides monthly summary statistics
     */
    fun getMonthlySummary(
        categoryTotals: List<CategoryTotal>,
        totalExpenses: Double,
        expenseCount: Int
    ): String {
        if (expenseCount == 0) {
            return "No expenses recorded this month."
        }
        
        val avgExpense = totalExpenses / expenseCount
        val highestCategory = categoryTotals.maxByOrNull { it.total }
        
        return buildString {
            append("Monthly Total: $${String.format("%.2f", totalExpenses)}\n")
            append("Average Expense: $${String.format("%.2f", avgExpense)}\n")
            append("Total Transactions: $expenseCount\n")
            if (highestCategory != null) {
                append("Highest Spending: ${highestCategory.category} ($${String.format("%.2f", highestCategory.total)})")
            }
        }
    }
}
