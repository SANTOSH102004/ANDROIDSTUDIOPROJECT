# SmartExpense AI

A complete Android expense tracking application built with Kotlin, MVVM architecture, and modern Android development practices.

## Features

### Expense Management
- Add new expenses with amount, category, note, and date
- Edit existing expenses
- Delete expenses (with swipe-to-delete support)
- View all expenses in a RecyclerView list

### Categories
Predefined categories for better organization:
- Food & Dining
- Transport
- Shopping
- Bills & Utilities
- Entertainment

### Analytics Dashboard
Monthly expense tracking with visual charts:
- Total monthly spending display
- Category-wise breakdown summary
- Interactive bar chart using MPAndroidChart library

### AI Insight Feature (Rule-Based)
Smart spending analysis:
- If Food > 40% -> "You are spending too much on food."
- If Shopping > 30% -> "Consider reducing shopping expenses."
- Otherwise -> "Your spending looks balanced."

## Architecture

```
com.example.myapplication/
├── data/
│   ├── local/
│   │   ├── dao/ExpenseDao.kt
│   │   ├── database/AppDatabase.kt
│   │   └── entity/ExpenseEntity.kt
│   └── repository/ExpenseRepository.kt
├── ui/
│   ├── MainActivity.kt
│   ├── add/
│   │   ├── AddExpenseFragment.kt
│   │   └── ExpenseApplication.kt
│   ├── analytics/AnalyticsFragment.kt
│   └── home/
│       ├── HomeFragment.kt
│       └── ExpenseAdapter.kt
├── utils/
│   ├── Category.kt
│   └── AIInsightHelper.kt
└── viewmodel/ExpenseViewModel.kt
```

## Tech Stack

- Kotlin
- Coroutines + Flow
- ViewBinding
- MVVM Architecture
- Repository Pattern
- Room Database
- Navigation Component
- Material Design 3
- MPAndroidChart

## Getting Started

1. Open the project in Android Studio
2. Build: Build -> Make Project (Ctrl+F9)
3. Run: Run -> Run 'app' (Shift+F10)

## APK Build Output

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

## Design

- Material 3 design
- Dark mode support
- Card-based layout
- Bottom navigation (Home, Analytics)
- Floating Action Button for adding expenses
