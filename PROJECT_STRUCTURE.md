# Personal Finance Companion - Project Structure

## 📁 Package Organization

### 🏗️ **Root Package Structure**
```
com.example.personalfinancecompanionmobileapp/
├── data/                          # Data layer
│   ├── api/                      # API layer (simulated)
│   ├── database/                  # Local database (Room)
│   ├── repository/                # Repository pattern
│   └── sync/                     # Data synchronization
├── di/                           # Dependency injection (Hilt)
├── ui/                           # UI layer
│   ├── components/                # Reusable UI components
│   │   ├── base/                # Base UI components
│   │   ├── charts/              # Chart components
│   │   ├── forms/               # Form components
│   │   ├── mobile/              # Mobile-specific components
│   │   └── Navigation.kt        # Navigation components
│   ├── screens/                  # Screen composables
│   │   ├── DashboardScreen.kt
│   │   ├── TransactionsScreen.kt
│   │   ├── BudgetsScreen.kt
│   │   ├── CategoriesScreen.kt
│   │   ├── ChallengesScreen.kt
│   │   ├── InsightsScreen.kt
│   │   └── AddTransactionScreen.kt
│   ├── state/                    # State management
│   │   └── UiState.kt
│   ├── theme/                    # Material 3 theme
│   │   ├── Color.kt
│   │   ├── Type.kt
│   │   └── Theme.kt
│   ├── navigation/                # Navigation setup
│   │   └── PersonalFinanceNavigation.kt
│   ├── challenge/                 # Challenge-specific UI
│   ├── dashboard/                # Dashboard-specific UI
│   ├── insights/                  # Insights-specific UI
│   ├── transaction/               # Transaction-specific UI
│   ├── budget/                   # Budget-specific UI
│   └── category/                 # Category-specific UI
├── PersonalFinanceApplication.kt     # Application class
└── MainActivity.kt                 # Main activity
```

## 🏛️ **Architecture Layers**

### **1. Data Layer** (`data/`)
**Purpose**: Data access and business logic
- **API Layer** (`api/`): Simulated network service
- **Database Layer** (`database/`): Local Room database
- **Repository Layer** (`repository/`): Data access abstraction
- **Sync Layer** (`sync/`): Data synchronization

### **2. Dependency Injection** (`di/`)
**Purpose**: Dependency management with Hilt
- **DatabaseModule**: Database dependencies
- **RepositoryModule**: Repository dependencies
- **DataLayerModule**: Unified data layer

### **3. UI Layer** (`ui/`)
**Purpose**: User interface and state management
- **Components**: Reusable UI elements
- **Screens**: Individual screen implementations
- **State**: State management utilities
- **Theme**: Material 3 theming
- **Navigation**: App navigation setup

## 🎯 **Component Organization**

### **Base Components** (`ui/components/base/`)
- **BaseScreen**: Consistent screen layout
- **BaseCard**: Reusable card component
- **BaseListItem**: Standard list item
- **BaseButton**: Styled button variants
- **ErrorScreen**: Error state display
- **LoadingIndicator**: Loading state display
- **EmptyState**: Empty state display

### **Mobile Components** (`ui/components/mobile/`)
- **MobileLoadingState**: Mobile-optimized loading
- **MobileErrorState**: Mobile-optimized errors
- **MobileEmptyState**: Mobile-optimized empty states
- **MobileFormCard**: Mobile-optimized forms
- **MobileFloatingActionMenu**: Multi-action FAB

### **Form Components** (`ui/components/forms/`)
- **MobileAmountInput**: Currency input with validation
- **MobileDescriptionInput**: Text input with character limits
- **MobileDateInput**: Date input with picker
- **MobileCategorySelector**: Category dropdown
- **MobileValidationSummary**: Form error display

## 🔄 **State Management Strategy**

### **UI State Pattern**
```kotlin
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
```

### **Form State Pattern**
```kotlin
data class FormState<T>(
    val value: T,
    val isValid: Boolean = true,
    val errorMessage: String? = null,
    val isDirty: Boolean = false
)
```

### **List State Pattern**
```kotlin
data class ListState<T>(
    val items: List<T> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null
)
```

## 🧩 **Reusable Components Strategy**

### **Component Categories**
1. **Base Components**: Core UI building blocks
2. **Business Components**: Domain-specific components
3. **Layout Components**: Arrangement and structure
4. **Input Components**: Form and user input
5. **Display Components**: Data presentation

### **Component Design Principles**
- **Single Responsibility**: Each component has one purpose
- **Composable**: Components can be combined
- **Configurable**: Props for customization
- **Accessible**: Proper content descriptions
- **Testable**: Isolated and mockable

## 📱 **Screen Organization**

### **Screen Structure Pattern**
```kotlin
@Composable
fun ScreenName(
    navController: NavController,
    viewModel: ScreenViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    BaseScreen(
        uiState = uiState,
        onRefresh = { viewModel.refresh() },
        content = { paddingValues ->
            // Screen content
        }
    )
}
```

### **Screen Responsibilities**
- **State Management**: Handle screen-specific state
- **User Input**: Process user interactions
- **Navigation**: Handle screen transitions
- **Error Handling**: Display and recover from errors
- **Loading States**: Show appropriate loading indicators

## 🎨 **Theme Organization**

### **Material 3 Implementation**
- **Color System**: Light/dark theme support
- **Typography**: Consistent text styles
- **Shapes**: Rounded corners and elevation
- **Motion**: Smooth transitions and animations

### **Theme Structure**
```kotlin
// Color.kt - Color definitions
// Type.kt - Typography definitions
// Theme.kt - Theme composition
```

## 🧭 **Navigation Architecture**

### **Navigation Setup**
- **Single Activity**: One activity with Compose navigation
- **Bottom Navigation**: Primary navigation pattern
- **Screen Routes**: Type-safe navigation
- **Nested Navigation**: Complex navigation flows

### **Navigation Components**
- **PersonalFinanceNavigation**: Main navigation setup
- **PersonalFinanceBottomNavigation**: Bottom navigation
- **FloatingActionButtonWithMenu**: Quick actions

## 💾 **Data Flow Architecture**

### **Repository Pattern**
```kotlin
class UnifiedDataRepository {
    // API-first with local fallback
    fun getData(): Flow<ApiResult<List<Data>>>
    suspend fun createData(data: Data): ApiResult<Data>
}
```

### **Database Layer**
- **Room Database**: Local persistence
- **DAOs**: Data access objects
- **Entities**: Database models
- **Type Converters**: Custom type handling

### **API Layer**
- **Simulated Service**: Realistic network behavior
- **Error Handling**: Network error simulation
- **Mock Data**: Rich test data generation

## 🔧 **Dependency Injection**

### **Hilt Modules**
- **DatabaseModule**: Database dependencies
- **RepositoryModule**: Repository dependencies
- **DataLayerModule**: Unified data dependencies

### **Injection Strategy**
- **Singleton**: Shared dependencies
- **Constructor Injection**: Explicit dependencies
- **Scoped**: Screen-specific dependencies

## 📋 **Code Quality Standards**

### **Naming Conventions**
- **Packages**: `lowercase.with.dots`
- **Classes**: `PascalCase`
- **Functions**: `camelCase`
- **Variables**: `camelCase`
- **Constants**: `UPPER_SNAKE_CASE`

### **File Organization**
- **Single Responsibility**: One class per file
- **Logical Grouping**: Related functionality together
- **Clear Imports**: Organized import statements
- **Documentation**: KDoc for public APIs

### **Code Style**
- **Kotlin Conventions**: Follow official style guide
- **Compose Best Practices**: Proper composable structure
- **Error Handling**: Consistent error management
- **Testing**: Testable architecture

## 🎯 **Separation of Concerns**

### **UI vs Business Logic**
- **UI Layer**: Only presentation logic
- **Repository Layer**: Data access logic
- **ViewModel Layer**: UI state management
- **API Layer**: Network communication

### **Component Isolation**
- **Stateless Components**: Pure UI components
- **Stateful Components**: State container components
- **Business Components**: Domain-specific logic
- **Utility Components**: Helper functions

This structure ensures maintainability, testability, and scalability while following Android development best practices.
