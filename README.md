# Personal Finance Companion Mobile App

A comprehensive personal finance management application built with modern Android development practices.

## 📱 Features

### Core Functionality
- **Transaction Management**: Add, edit, and delete income/expense transactions; search by description/notes; filter by income or expense
- **Budget Tracking**: Create and monitor budgets with visual progress indicators
- **Category Management**: Organize transactions with customizable categories
- **Dashboard Overview**: Get a quick snapshot of your financial health
- **Real-time Calculations**: Automatic balance and spending calculations

### Technical Features
- **Modern Architecture**: MVVM pattern with clean separation of concerns
- **Local Database**: Room database for offline data persistence
- **Dependency Injection**: Hilt for scalable dependency management
- **Reactive UI**: Jetpack Compose with StateFlow for reactive updates
- **Navigation**: Single-activity architecture with Compose Navigation

## 🏗️ Architecture

### Data Layer
- **Entities**: `Transaction`, `Category`, `Budget`, `SavingsChallenge`
- **DAOs**: `TransactionDao`, `CategoryDao`, `BudgetDao`, `SavingsChallengeDao`
- **Database**: `AppDatabase` with Room
- **Repositories**: Clean abstraction for data operations

### UI Layer
- **ViewModels**: `TransactionViewModel`, `CategoryViewModel`, `BudgetViewModel`
- **Screens**: Dashboard, Transactions, Budgets, Categories, Add forms
- **Components**: Reusable UI components for cards, navigation, forms
- **Navigation**: Bottom navigation with screen routing

### Dependency Injection
- **Database Module**: Provides Room database and DAOs
- **Repository Module**: Provides repository instances
- **Application Class**: Initializes database with default data

## 🛠️ Technology Stack

- **Framework**: Android Native with Kotlin
- **UI**: Jetpack Compose with Material 3
- **Architecture**: MVVM with Repository Pattern
- **Database**: Room with SQLite
- **DI**: Hilt
- **Async**: Coroutines with Flow
- **Navigation**: Compose Navigation
- **Build**: Gradle with Kotlin DSL

## 📦 Key Dependencies

```kotlin
// Core
androidx.core.ktx
androidx.appcompat
material

// Compose
androidx.compose.bom
androidx.compose.ui
androidx.compose.material3
androidx.activity.compose

// Architecture
androidx.navigation.compose
androidx.lifecycle.viewmodel.compose
androidx.room.runtime
androidx.room.ktx

// DI
com.google.dagger.hilt.android

// Charts: custom Compose visuals on Dashboard / Insights (Vico optional; not enabled in Gradle)
```

## 🎨 UI/UX Design

### Design Principles
- **Clean Interface**: Minimalist design with clear visual hierarchy
- **Intuitive Navigation**: Bottom navigation for easy access to main features
- **Visual Feedback**: Progress indicators, loading states, and animations
- **Accessibility**: Proper content descriptions and semantic markup

### Screen Flow
1. **Dashboard**: Financial overview, charts-style summaries, savings goal, active challenges (settings icon opens **Settings**)
2. **Transactions**: List with **search** and **type filters**; add, **edit** (same form as add), delete
3. **Budgets**: Create and track spending budgets
4. **Categories**: Manage transaction categories
5. **Challenges**: Savings / goal-style challenges
6. **Insights**: Period-based spending patterns and comparisons
7. **Settings**: Theme and app preferences
8. **Add / edit transaction**: Shared form; edit via route `edit_transaction/{id}`

## 💾 Data Model

### Transaction
- Amount (BigDecimal)
- Description (String)
- Category ID (Long)
- Date (Date)
- Type (INCOME/EXPENSE)
- Note (Optional)

### Category
- Name (String)
- Icon (String)
- Color (String)
- Type (INCOME/EXPENSE)
- Is Default (Boolean)

### Budget
- Name (String)
- Category ID (Long)
- Amount (BigDecimal)
- Period (WEEKLY/MONTHLY/YEARLY)
- Date Range (Start/End)
- Spent Amount (Calculated)

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog | 2023.1.1 or later
- JDK 11 or higher
- Android SDK API 24+ (Android 7.0)

### Installation
1. Clone the repository
2. Open in Android Studio
3. Sync Gradle dependencies
4. Run on emulator or device

### Default Data
The app automatically initializes with:
- 5 default income categories (Salary, Freelance, Investment, Gift, Other)
- 9 default expense categories (Food, Transport, Shopping, Entertainment, etc.)

## 🎯 Key Features Demonstrated

### Mobile Development Skills
- **Modern Android Development**: Compose, Coroutines, Flow, Hilt
- **Architecture**: Clean MVVM with proper separation of concerns
- **Database Design**: Room entities with relationships and type converters
- **UI/UX**: Material 3 design with responsive layouts
- **State Management**: Reactive programming with StateFlow

### Product Thinking
- **User-Centered Design**: Intuitive navigation and clear information hierarchy
- **Feature Prioritization**: Core features implemented with room for expansion
- **Data Organization**: Logical categorization and budgeting system
- **Error Handling**: Graceful handling of edge cases and user input validation

## 🔮 Future Enhancements

### Planned Features
- **Richer charts**: Optional Vico or similar library for time-series charts
- **Export Functionality**: CSV/PDF reports
- **Recurring Transactions**: Automated recurring income/expenses
- **Cloud Sync**: Multi-device synchronization
- **Notifications**: Budget alerts and reminders

### Technical Improvements
- **Unit Tests**: Comprehensive test coverage
- **UI Tests**: Espresso and Compose testing
- **CI/CD**: Automated build and deployment
- **Performance**: Database optimization and memory management
- **Security**: Data encryption and secure storage

## 📄 License

This project is for demonstration purposes as part of a mobile development skills evaluation.

---

## 🏆 Project Highlights

This Personal Finance Companion Mobile App demonstrates:

1. **Technical Excellence**: Modern Android development practices with clean architecture
2. **User Experience**: Thoughtful UI design with intuitive navigation
3. **Feature Completeness**: Core financial management functionality
4. **Code Quality**: Well-structured, maintainable, and scalable codebase
5. **Product Thinking**: Balanced feature set focused on user needs

The app provides a solid foundation that can be extended with additional features while maintaining high code quality and user experience standards.
