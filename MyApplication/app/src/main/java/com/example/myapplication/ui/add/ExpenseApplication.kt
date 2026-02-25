package com.example.myapplication.ui.add

import android.app.Application
import com.example.myapplication.data.local.database.AppDatabase
import com.example.myapplication.data.repository.ExpenseRepository

class ExpenseApplication : Application() {
    
    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    
    val repository: ExpenseRepository by lazy {
        ExpenseRepository(database.expenseDao())
    }
}
