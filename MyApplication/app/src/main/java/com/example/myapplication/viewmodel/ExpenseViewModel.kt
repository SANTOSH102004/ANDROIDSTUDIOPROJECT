package com.example.myapplication.viewmodel

import androidx.lifecycle.*
import com.example.myapplication.data.local.dao.CategoryTotal
import com.example.myapplication.data.local.entity.ExpenseEntity
import com.example.myapplication.data.repository.ExpenseRepository
import com.example.myapplication.utils.AIInsightHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

class ExpenseViewModel(private val repository: ExpenseRepository) : ViewModel() {
    
    val allExpenses: LiveData<List<ExpenseEntity>> = repository.allExpenses.asLiveData()
    
    private val _monthlyExpenses = MutableStateFlow<List<ExpenseEntity>>(emptyList())
    val monthlyExpenses: StateFlow<List<ExpenseEntity>> = _monthlyExpenses.asStateFlow()
    
    private val _categoryTotals = MutableStateFlow<List<CategoryTotal>>(emptyList())
    val categoryTotals: StateFlow<List<CategoryTotal>> = _categoryTotals.asStateFlow()
    
    private val _monthlyTotal = MutableStateFlow(0.0)
    val monthlyTotal: StateFlow<Double> = _monthlyTotal.asStateFlow()
    
    private val _aiInsight = MutableStateFlow("")
    val aiInsight: StateFlow<String> = _aiInsight.asStateFlow()
    
    private val _selectedExpense = MutableLiveData<ExpenseEntity?>()
    val selectedExpense: LiveData<ExpenseEntity?> = _selectedExpense
    
    init {
        loadCurrentMonthData()
    }
    
    fun loadCurrentMonthData() {
        viewModelScope.launch {
            val (startOfMonth, endOfMonth) = getCurrentMonthRange()
            
            repository.getExpensesByDateRange(startOfMonth, endOfMonth)
                .collect { expenses ->
                    _monthlyExpenses.value = expenses
                }
        }
        
        viewModelScope.launch {
            val (startOfMonth, endOfMonth) = getCurrentMonthRange()
            
            repository.getCategoryTotalsByDateRange(startOfMonth, endOfMonth)
                .collect { totals ->
                    _categoryTotals.value = totals
                    // Generate AI insight
                    _aiInsight.value = AIInsightHelper.analyzeExpenses(totals)
                }
        }
        
        viewModelScope.launch {
            val (startOfMonth, endOfMonth) = getCurrentMonthRange()
            
            repository.getTotalExpensesByDateRange(startOfMonth, endOfMonth)
                .collect { total ->
                    _monthlyTotal.value = total ?: 0.0
                }
        }
    }
    
    fun insert(expense: ExpenseEntity) = viewModelScope.launch {
        repository.insert(expense)
    }
    
    fun update(expense: ExpenseEntity) = viewModelScope.launch {
        repository.update(expense)
    }
    
    fun delete(expense: ExpenseEntity) = viewModelScope.launch {
        repository.delete(expense)
    }
    
    fun getExpenseById(id: Long) = viewModelScope.launch {
        _selectedExpense.value = repository.getExpenseById(id)
    }
    
    fun clearSelectedExpense() {
        _selectedExpense.value = null
    }
    
    private fun getCurrentMonthRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        
        // Start of month
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfMonth = calendar.timeInMillis
        
        // End of month
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfMonth = calendar.timeInMillis
        
        return Pair(startOfMonth, endOfMonth)
    }
}

class ExpenseViewModelFactory(private val repository: ExpenseRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ExpenseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
