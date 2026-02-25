package com.example.myapplication.utils

enum class Category(val displayName: String, val icon: String) {
    FOOD("Food", "ic_food"),
    TRANSPORT("Transport", "ic_transport"),
    SHOPPING("Shopping", "ic_shopping"),
    BILLS("Bills", "ic_bills"),
    ENTERTAINMENT("Entertainment", "ic_entertainment");
    
    companion object {
        fun fromString(value: String): Category {
            return entries.find { it.displayName.equals(value, ignoreCase = true) } ?: FOOD
        }
        
        fun getAllCategories(): List<Category> {
            return entries.toList()
        }
    }
}
