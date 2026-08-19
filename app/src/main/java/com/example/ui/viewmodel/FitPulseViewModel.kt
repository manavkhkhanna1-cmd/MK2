package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.GroceryItemEntity
import com.example.data.model.MealPlanItemEntity
import com.example.data.model.RecipeEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.WaterLogEntity
import com.example.data.model.WeightLogEntity
import com.example.data.model.WorkoutLogEntity
import com.example.data.repository.FitPulseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class FitPulseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FitPulseRepository
    private val authManager: com.example.data.auth.AuthManager = com.example.data.auth.AuthManager.getInstance(application)

    val authUser: StateFlow<com.example.data.auth.AuthUser?> = authManager.currentUser
    val isAuthLoading: StateFlow<Boolean> = authManager.isLoading
    val authError: StateFlow<String?> = authManager.authError

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayDateFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())

    private val _selectedDate = MutableStateFlow(dateFormat.format(Date()))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _selectedRecipe = MutableStateFlow<RecipeEntity?>(null)
    val selectedRecipe: StateFlow<RecipeEntity?> = _selectedRecipe.asStateFlow()

    private val _recipeSearchQuery = MutableStateFlow("")
    val recipeSearchQuery: StateFlow<String> = _recipeSearchQuery.asStateFlow()

    private val _selectedRecipeCategory = MutableStateFlow("All")
    val selectedRecipeCategory: StateFlow<String> = _selectedRecipeCategory.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application, viewModelScope)
        repository = FitPulseRepository(db.fitnessDao())
    }

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allRecipes: StateFlow<List<RecipeEntity>> = repository.allRecipes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWeightLogs: StateFlow<List<WeightLogEntity>> = repository.allWeightLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allGroceryItems: StateFlow<List<GroceryItemEntity>> = repository.allGroceryItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWorkouts: StateFlow<List<WorkoutLogEntity>> = repository.getAllWorkouts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentMealsForDate: StateFlow<List<MealPlanItemEntity>> = _selectedDate
        .flatMapLatest { date -> repository.getMealPlanForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentWorkoutsForDate: StateFlow<List<WorkoutLogEntity>> = _selectedDate
        .flatMapLatest { date -> repository.getWorkoutsForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentWaterLogsForDate: StateFlow<List<WaterLogEntity>> = _selectedDate
        .flatMapLatest { date -> repository.getWaterLogsForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Date navigation
    fun selectDate(dateStr: String) {
        _selectedDate.value = dateStr
    }

    fun jumpToToday() {
        _selectedDate.value = dateFormat.format(Date())
    }

    fun navigateDateByDays(offset: Int) {
        try {
            val cal = Calendar.getInstance()
            val parsed = dateFormat.parse(_selectedDate.value)
            if (parsed != null) {
                cal.time = parsed
            }
            cal.add(Calendar.DAY_OF_YEAR, offset)
            _selectedDate.value = dateFormat.format(cal.time)
        } catch (_: Exception) {
            _selectedDate.value = dateFormat.format(Date())
        }
    }

    fun getFormattedSelectedDate(): String {
        return try {
            val date = dateFormat.parse(_selectedDate.value) ?: Date()
            val todayStr = dateFormat.format(Date())
            if (_selectedDate.value == todayStr) {
                "Today, " + SimpleDateFormat("MMM d", Locale.getDefault()).format(date)
            } else {
                displayDateFormat.format(date)
            }
        } catch (_: Exception) {
            _selectedDate.value
        }
    }

    // Workout Actions
    fun logWorkout(
        title: String,
        category: String,
        durationMinutes: Int,
        caloriesBurned: Int,
        intensity: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.logWorkout(
                WorkoutLogEntity(
                    date = _selectedDate.value,
                    title = title,
                    category = category,
                    durationMinutes = durationMinutes,
                    caloriesBurned = caloriesBurned,
                    intensity = intensity,
                    notes = notes
                )
            )
        }
    }

    fun deleteWorkout(workout: WorkoutLogEntity) {
        viewModelScope.launch {
            repository.deleteWorkout(workout)
        }
    }

    // Meal Plan Actions
    fun addMealPlanItem(
        mealType: String,
        foodTitle: String,
        portion: String,
        calories: Int,
        protein: Float,
        carbs: Float,
        fat: Float,
        recipeId: Long? = null
    ) {
        viewModelScope.launch {
            repository.addMealPlanItem(
                MealPlanItemEntity(
                    date = _selectedDate.value,
                    mealType = mealType,
                    foodTitle = foodTitle,
                    portion = portion,
                    calories = calories,
                    proteinGrams = protein,
                    carbsGrams = carbs,
                    fatGrams = fat,
                    recipeId = recipeId
                )
            )
        }
    }

    fun toggleMealCompleted(id: Long, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.setMealCompleted(id, isCompleted)
        }
    }

    fun deleteMealPlanItem(item: MealPlanItemEntity) {
        viewModelScope.launch {
            repository.deleteMealPlanItem(item)
        }
    }

    fun addRecipeToMealPlan(recipe: RecipeEntity, mealType: String, targetDate: String = _selectedDate.value) {
        viewModelScope.launch {
            repository.addMealPlanItem(
                MealPlanItemEntity(
                    date = targetDate,
                    mealType = mealType,
                    foodTitle = recipe.title,
                    portion = "${recipe.servings} serving",
                    calories = recipe.calories,
                    proteinGrams = recipe.proteinGrams,
                    carbsGrams = recipe.carbsGrams,
                    fatGrams = recipe.fatGrams,
                    recipeId = recipe.id
                )
            )
        }
    }

    fun generateSmartMealPlanForDate(date: String = _selectedDate.value) {
        viewModelScope.launch {
            val targetCals = userProfile.value?.dailyCalorieTarget ?: 2000
            repository.generateSmartMealPlan(date, targetCals)
        }
    }

    fun generateGroceryListFromSelectedMeals() {
        viewModelScope.launch {
            val meals = currentMealsForDate.value
            if (meals.isNotEmpty()) {
                repository.generateGroceryListFromMealPlan(meals)
            }
        }
    }

    // Recipe Management
    fun setSelectedRecipe(recipe: RecipeEntity?) {
        _selectedRecipe.value = recipe
    }

    fun setRecipeSearchQuery(query: String) {
        _recipeSearchQuery.value = query
    }

    fun setRecipeCategory(category: String) {
        _selectedRecipeCategory.value = category
    }

    fun toggleRecipeFavorite(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.toggleRecipeFavorite(recipe.id, !recipe.isFavorite)
        }
    }

    fun createCustomRecipe(
        title: String,
        category: String,
        prepTimeMinutes: Int,
        servings: Int,
        calories: Int,
        protein: Float,
        carbs: Float,
        fat: Float,
        ingredients: String,
        instructions: String,
        tags: String
    ) {
        viewModelScope.launch {
            repository.saveRecipe(
                RecipeEntity(
                    title = title,
                    category = category,
                    prepTimeMinutes = prepTimeMinutes,
                    servings = servings,
                    calories = calories,
                    proteinGrams = protein,
                    carbsGrams = carbs,
                    fatGrams = fat,
                    ingredients = ingredients,
                    instructions = instructions,
                    tags = tags
                )
            )
        }
    }

    // Water Intake
    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            repository.logWater(_selectedDate.value, amountMl)
        }
    }

    fun clearTodayWater() {
        viewModelScope.launch {
            repository.clearWaterForDate(_selectedDate.value)
        }
    }

    // Weight Logging
    fun logWeight(weightKg: Float, bodyFat: Float?, notes: String, date: String = _selectedDate.value) {
        viewModelScope.launch {
            repository.logWeight(
                WeightLogEntity(
                    date = date,
                    weightKg = weightKg,
                    bodyFatPercentage = bodyFat,
                    notes = notes
                )
            )
        }
    }

    fun deleteWeightLog(log: WeightLogEntity) {
        viewModelScope.launch {
            repository.deleteWeightLog(log)
        }
    }

    // Groceries
    fun toggleGroceryItem(id: Long, isChecked: Boolean) {
        viewModelScope.launch {
            repository.updateGroceryChecked(id, isChecked)
        }
    }

    fun addCustomGroceryItem(name: String, category: String, quantity: String) {
        viewModelScope.launch {
            repository.addGroceryItem(
                GroceryItemEntity(
                    name = name,
                    category = category,
                    quantity = quantity,
                    isChecked = false
                )
            )
        }
    }

    fun deleteGroceryItem(item: GroceryItemEntity) {
        viewModelScope.launch {
            repository.deleteGroceryItem(item)
        }
    }

    fun clearCheckedGroceries() {
        viewModelScope.launch {
            repository.clearCheckedGroceries()
        }
    }

    // User Profile & Goal Configuration
    fun saveUserProfile(
        name: String,
        age: Int,
        gender: String,
        heightCm: Float,
        currentWeightKg: Float,
        targetWeightKg: Float,
        fitnessGoal: String,
        activityLevel: String,
        autoCalculateMacros: Boolean,
        customCalories: Int,
        customProtein: Int,
        customCarbs: Int,
        customFat: Int,
        customWater: Int,
        weeklyWorkouts: Int
    ) {
        viewModelScope.launch {
            val (cals, protein, carbs, fat, water) = if (autoCalculateMacros) {
                val res = FitPulseRepository.calculateMacroTargets(
                    gender = gender,
                    age = age,
                    heightCm = heightCm,
                    weightKg = currentWeightKg,
                    activityLevel = activityLevel,
                    fitnessGoal = fitnessGoal
                )
                listOf(res.targetCalories, res.proteinGrams, res.carbsGrams, res.fatGrams, res.waterTargetMl)
            } else {
                listOf(customCalories, customProtein, customCarbs, customFat, customWater)
            }

            val newProfile = UserProfileEntity(
                id = 1,
                name = name,
                age = age,
                gender = gender,
                heightCm = heightCm,
                currentWeightKg = currentWeightKg,
                targetWeightKg = targetWeightKg,
                fitnessGoal = fitnessGoal,
                activityLevel = activityLevel,
                dailyCalorieTarget = cals,
                dailyProteinTargetGrams = protein,
                dailyCarbsTargetGrams = carbs,
                dailyFatTargetGrams = fat,
                dailyWaterTargetMl = water,
                weeklyWorkoutsTarget = weeklyWorkouts
            )
            repository.saveUserProfile(newProfile)
        }
    }

    // Authentication Actions
    fun signInWithGoogle(context: android.content.Context, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            authManager.signInWithGoogle(context) { success, error ->
                if (success) {
                    val user = authManager.currentUser.value
                    if (user != null && user.displayName.isNotBlank()) {
                        val current = userProfile.value
                        if (current != null) {
                            saveUserProfile(
                                name = user.displayName,
                                age = current.age,
                                gender = current.gender,
                                heightCm = current.heightCm,
                                currentWeightKg = current.currentWeightKg,
                                targetWeightKg = current.targetWeightKg,
                                fitnessGoal = current.fitnessGoal,
                                activityLevel = current.activityLevel,
                                autoCalculateMacros = true,
                                customCalories = current.dailyCalorieTarget,
                                customProtein = current.dailyProteinTargetGrams,
                                customCarbs = current.dailyCarbsTargetGrams,
                                customFat = current.dailyFatTargetGrams,
                                customWater = current.dailyWaterTargetMl,
                                weeklyWorkouts = current.weeklyWorkoutsTarget
                            )
                        }
                    }
                }
                onResult(success, error)
            }
        }
    }

    fun signInWithEmail(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            authManager.signInWithEmail(email, password, onResult)
        }
    }

    fun signUpWithEmail(name: String, email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            authManager.signUpWithEmail(name, email, password) { success, error ->
                if (success && name.isNotBlank()) {
                    val current = userProfile.value
                    if (current != null) {
                        saveUserProfile(
                            name = name,
                            age = current.age,
                            gender = current.gender,
                            heightCm = current.heightCm,
                            currentWeightKg = current.currentWeightKg,
                            targetWeightKg = current.targetWeightKg,
                            fitnessGoal = current.fitnessGoal,
                            activityLevel = current.activityLevel,
                            autoCalculateMacros = true,
                            customCalories = current.dailyCalorieTarget,
                            customProtein = current.dailyProteinTargetGrams,
                            customCarbs = current.dailyCarbsTargetGrams,
                            customFat = current.dailyFatTargetGrams,
                            customWater = current.dailyWaterTargetMl,
                            weeklyWorkouts = current.weeklyWorkoutsTarget
                        )
                    }
                }
                onResult(success, error)
            }
        }
    }

    fun signInAsGuest(name: String = "Alex Morgan", email: String = "alex.fitness@example.com") {
        authManager.signInAsGuest(name, email)
    }

    fun signOut() {
        authManager.signOut()
    }
}
