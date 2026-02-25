package com.example.myapplication.data.repository

import com.example.myapplication.data.local.dao.CategoryTotal
import com.example.myapplication.data.local.dao.ExpenseDao
import com.example.myapplication.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val expenseDao: ExpenseDao) {
    
    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()
    
    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<ExpenseEntity>> {
        return expenseDao.getExpensesByDateRange(startDate, endDate)
    }
    
    fun getCategoryTotalsByDateRange(startDate: Long, endDate: Long): Flow<List<CategoryTotal>> {
        return expenseDao.getCategoryTotalsByDateRange(startDate, endDate)
    }
    
    fun getTotalExpensesByDateRange(startDate: Long, endDate: Long): Flow<Double?> {
        return expenseDao.getTotalExpensesByDateRange(startDate, endDate)
    }
    
    suspend fun insert(expense: ExpenseEntity): Long {
        return expenseDao.insertExpense(expense)
    }
    
    suspend fun update(expense: ExpenseEntity) {
        expenseDao.updateExpense(expense)
    }
    
    suspend fun delete(expense: ExpenseEntity) {
        expenseDao.deleteExpense(expense)
    }
    
    suspend fun getExpenseById(id: Long): ExpenseEntity? {
        return expenseDao.getExpenseById(id)
    }
}
