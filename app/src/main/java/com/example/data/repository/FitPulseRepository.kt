package com.example.data.repository

import com.example.data.db.FitnessDao
import com.example.data.model.GroceryItemEntity
import com.example.data.model.MealPlanItemEntity
import com.example.data.model.RecipeEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.WaterLogEntity
import com.example.data.model.WeightLogEntity
import com.example.data.model.WorkoutLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlin.math.roundToInt

class FitPulseRepository(private val dao: FitnessDao) {

    // User Profile
    val userProfile: Flow<UserProfileEntity?> = dao.getUserProfile()

    suspend fun saveUserProfile(profile: UserProfileEntity) {
        dao.insertOrUpdateProfile(profile)
    }

    // Workouts
    fun getWorkoutsForDate(date: String): Flow<List<WorkoutLogEntity>> =
        dao.getWorkoutsForDate(date)

    fun getAllWorkouts(): Flow<List<WorkoutLogEntity>> =
        dao.getAllWorkouts()

    fun getWorkoutsBetweenDates(startDate: String, endDate: String): Flow<List<WorkoutLogEntity>> =
        dao.getWorkoutsBetweenDates(startDate, endDate)

    suspend fun logWorkout(workout: WorkoutLogEntity): Long =
        dao.insertWorkout(workout)

    suspend fun deleteWorkout(workout: WorkoutLogEntity) =
        dao.deleteWorkout(workout)

    suspend fun deleteWorkoutById(id: Long) =
        dao.deleteWorkoutById(id)

    // Meal Plan Items
    fun getMealPlanForDate(date: String): Flow<List<MealPlanItemEntity>> =
        dao.getMealPlanForDate(date)

    fun getMealPlansBetweenDates(startDate: String, endDate: String): Flow<List<MealPlanItemEntity>> =
        dao.getMealPlansBetweenDates(startDate, endDate)

    suspend fun addMealPlanItem(item: MealPlanItemEntity): Long =
        dao.insertMealPlanItem(item)

    suspend fun updateMealPlanItem(item: MealPlanItemEntity) =
        dao.updateMealPlanItem(item)

    suspend fun setMealCompleted(id: Long, isCompleted: Boolean) =
        dao.updateMealCompletion(id, isCompleted)

    suspend fun deleteMealPlanItem(item: MealPlanItemEntity) =
        dao.deleteMealPlanItem(item)

    suspend fun deleteMealPlanItemById(id: Long) =
        dao.deleteMealPlanItemById(id)

    suspend fun clearMealPlanForDate(date: String) =
        dao.clearMealPlanForDate(date)

    // Recipes
    val allRecipes: Flow<List<RecipeEntity>> = dao.getAllRecipes()

    fun getRecipesByCategory(category: String): Flow<List<RecipeEntity>> =
        dao.getRecipesByCategory(category)

    suspend fun getRecipeById(id: Long): RecipeEntity? =
        dao.getRecipeById(id)

    suspend fun saveRecipe(recipe: RecipeEntity): Long =
        dao.insertRecipe(recipe)

    suspend fun updateRecipe(recipe: RecipeEntity) =
        dao.updateRecipe(recipe)

    suspend fun toggleRecipeFavorite(id: Long, isFavorite: Boolean) =
        dao.toggleRecipeFavorite(id, isFavorite)

    suspend fun deleteRecipe(recipe: RecipeEntity) =
        dao.deleteRecipe(recipe)

    // Weight Logs
    val allWeightLogs: Flow<List<WeightLogEntity>> = dao.getAllWeightLogs()

    suspend fun logWeight(weightLog: WeightLogEntity): Long {
        val id = dao.insertWeightLog(weightLog)
        // Also update profile current weight
        val currentProfile = dao.getUserProfileOnce()
        if (currentProfile != null) {
            dao.insertOrUpdateProfile(currentProfile.copy(currentWeightKg = weightLog.weightKg))
        }
        return id
    }

    suspend fun deleteWeightLog(weightLog: WeightLogEntity) =
        dao.deleteWeightLog(weightLog)

    // Water Logs
    fun getWaterLogsForDate(date: String): Flow<List<WaterLogEntity>> =
        dao.getWaterLogsForDate(date)

    suspend fun logWater(date: String, amountMl: Int): Long =
        dao.insertWaterLog(WaterLogEntity(date = date, amountMl = amountMl))

    suspend fun clearWaterForDate(date: String) =
        dao.clearWaterForDate(date)

    // Grocery Items
    val allGroceryItems: Flow<List<GroceryItemEntity>> = dao.getAllGroceryItems()

    suspend fun addGroceryItem(item: GroceryItemEntity): Long =
        dao.insertGroceryItem(item)

    suspend fun updateGroceryChecked(id: Long, isChecked: Boolean) =
        dao.updateGroceryChecked(id, isChecked)

    suspend fun deleteGroceryItem(item: GroceryItemEntity) =
        dao.deleteGroceryItem(item)

    suspend fun clearCheckedGroceries() =
        dao.deleteCheckedGroceryItems()

    suspend fun clearAllGroceries() =
        dao.clearAllGroceryItems()

    // Smart Features: Auto Generate Meal Plan for a Date
    suspend fun generateSmartMealPlan(date: String, targetCalories: Int) {
        val recipes = dao.getAllRecipes().firstOrNull() ?: emptyList()
        if (recipes.isEmpty()) return

        // Clear existing for that date
        dao.clearMealPlanForDate(date)

        val breakfasts = recipes.filter { it.tags.contains("Breakfast", ignoreCase = true) || it.category == "Quick 15-Min" }
        val lunches = recipes.filter { it.tags.contains("Lunch", ignoreCase = true) || it.category == "High Protein" || it.category == "Plant-Based" }
        val dinners = recipes.filter { it.tags.contains("Dinner", ignoreCase = true) || it.category == "Balanced" || it.category == "Low Carb" }
        val snacks = recipes.filter { it.tags.contains("Snack", ignoreCase = true) || it.category == "Pre/Post Workout" }

        val bRecipe = breakfasts.randomOrNull() ?: recipes.first()
        val lRecipe = (lunches.filter { it.id != bRecipe.id }).randomOrNull() ?: recipes.getOrElse(1) { recipes.first() }
        val dRecipe = (dinners.filter { it.id != bRecipe.id && it.id != lRecipe.id }).randomOrNull() ?: recipes.getOrElse(2) { recipes.first() }
        val sRecipe = (snacks.filter { it.id != bRecipe.id && it.id != lRecipe.id && it.id != dRecipe.id }).randomOrNull() ?: recipes.getOrElse(3) { recipes.first() }

        val items = listOf(
            MealPlanItemEntity(
                date = date,
                mealType = "Breakfast",
                foodTitle = bRecipe.title,
                portion = "1 serving",
                calories = bRecipe.calories,
                proteinGrams = bRecipe.proteinGrams,
                carbsGrams = bRecipe.carbsGrams,
                fatGrams = bRecipe.fatGrams,
                isCompleted = false,
                recipeId = bRecipe.id
            ),
            MealPlanItemEntity(
                date = date,
                mealType = "Lunch",
                foodTitle = lRecipe.title,
                portion = "1 serving",
                calories = lRecipe.calories,
                proteinGrams = lRecipe.proteinGrams,
                carbsGrams = lRecipe.carbsGrams,
                fatGrams = lRecipe.fatGrams,
                isCompleted = false,
                recipeId = lRecipe.id
            ),
            MealPlanItemEntity(
                date = date,
                mealType = "Dinner",
                foodTitle = dRecipe.title,
                portion = "1 serving",
                calories = dRecipe.calories,
                proteinGrams = dRecipe.proteinGrams,
                carbsGrams = dRecipe.carbsGrams,
                fatGrams = dRecipe.fatGrams,
                isCompleted = false,
                recipeId = dRecipe.id
            ),
            MealPlanItemEntity(
                date = date,
                mealType = "Snack",
                foodTitle = sRecipe.title,
                portion = "1 serving",
                calories = sRecipe.calories,
                proteinGrams = sRecipe.proteinGrams,
                carbsGrams = sRecipe.carbsGrams,
                fatGrams = sRecipe.fatGrams,
                isCompleted = false,
                recipeId = sRecipe.id
            )
        )
        dao.insertMealPlanItems(items)
    }

    // Smart Feature: Generate Grocery List from Meal Plan
    suspend fun generateGroceryListFromMealPlan(items: List<MealPlanItemEntity>) {
        val newGroceries = mutableListOf<GroceryItemEntity>()
        for (item in items) {
            val recipeId = item.recipeId
            if (recipeId != null) {
                val recipe = dao.getRecipeById(recipeId)
                if (recipe != null) {
                    val lines = recipe.ingredients.split("\n", "|")
                    for (line in lines) {
                        val trimmed = line.trim()
                        if (trimmed.isNotBlank()) {
                            val cat = when {
                                trimmed.contains("salmon", ignoreCase = true) ||
                                trimmed.contains("chicken", ignoreCase = true) ||
                                trimmed.contains("turkey", ignoreCase = true) ||
                                trimmed.contains("steak", ignoreCase = true) ||
                                trimmed.contains("beef", ignoreCase = true) -> "Meat & Seafood"

                                trimmed.contains("egg", ignoreCase = true) ||
                                trimmed.contains("yogurt", ignoreCase = true) ||
                                trimmed.contains("milk", ignoreCase = true) ||
                                trimmed.contains("cheese", ignoreCase = true) ||
                                trimmed.contains("feta", ignoreCase = true) -> "Dairy & Eggs"

                                trimmed.contains("quinoa", ignoreCase = true) ||
                                trimmed.contains("oat", ignoreCase = true) ||
                                trimmed.contains("bread", ignoreCase = true) ||
                                trimmed.contains("oil", ignoreCase = true) ||
                                trimmed.contains("powder", ignoreCase = true) ||
                                trimmed.contains("honey", ignoreCase = true) ||
                                trimmed.contains("chia", ignoreCase = true) -> "Grains & Pantry"

                                else -> "Produce"
                            }
                            newGroceries.add(
                                GroceryItemEntity(
                                    name = trimmed,
                                    category = cat,
                                    quantity = "1 item",
                                    isChecked = false,
                                    mealSource = recipe.title
                                )
                            )
                        }
                    }
                }
            } else {
                newGroceries.add(
                    GroceryItemEntity(
                        name = item.foodTitle,
                        category = "Grains & Pantry",
                        quantity = item.portion,
                        isChecked = false,
                        mealSource = item.mealType
                    )
                )
            }
        }
        if (newGroceries.isNotEmpty()) {
            dao.insertGroceryItems(newGroceries)
        }
    }

    // Macro & Calorie Calculator based on scientifically validated formulas
    companion object {
        fun calculateMacroTargets(
            gender: String,
            age: Int,
            heightCm: Float,
            weightKg: Float,
            activityLevel: String,
            fitnessGoal: String
        ): MacroPlanResult {
            // Mifflin-St Jeor equation
            val bmr = if (gender.equals("Male", ignoreCase = true)) {
                (10 * weightKg) + (6.25f * heightCm) - (5 * age) + 5
            } else {
                (10 * weightKg) + (6.25f * heightCm) - (5 * age) - 161
            }

            val activityMultiplier = when (activityLevel) {
                "Sedentary" -> 1.2f
                "Lightly Active" -> 1.375f
                "Moderately Active" -> 1.55f
                "Very Active" -> 1.725f
                else -> 1.55f
            }

            val tdee = bmr * activityMultiplier

            val targetCalories = when (fitnessGoal) {
                "Fat Loss & Tone" -> (tdee - 450).roundToInt().coerceAtLeast(1300)
                "Muscle Building" -> (tdee + 350).roundToInt()
                "Endurance & Stamina" -> (tdee + 150).roundToInt()
                else -> tdee.roundToInt() // Healthy Maintenance
            }

            // Protein: 2.0g per kg for fat loss/muscle, 1.6g for endurance/maintenance
            val proteinMultiplier = when (fitnessGoal) {
                "Fat Loss & Tone", "Muscle Building" -> 2.0f
                else -> 1.7f
            }
            val targetProteinGrams = (weightKg * proteinMultiplier).roundToInt().coerceIn(80, 260)
            val proteinCalories = targetProteinGrams * 4

            // Fat: ~25% of total calories
            val fatCalories = targetCalories * 0.25f
            val targetFatGrams = (fatCalories / 9f).roundToInt().coerceIn(35, 120)

            // Carbs: Remaining calories
            val remainingCalories = targetCalories - proteinCalories - (targetFatGrams * 9)
            val targetCarbsGrams = (remainingCalories / 4f).roundToInt().coerceAtLeast(50)

            val waterTargetMl = (weightKg * 38).roundToInt().coerceIn(2000, 4500)

            return MacroPlanResult(
                bmr = bmr.roundToInt(),
                tdee = tdee.roundToInt(),
                targetCalories = targetCalories,
                proteinGrams = targetProteinGrams,
                carbsGrams = targetCarbsGrams,
                fatGrams = targetFatGrams,
                waterTargetMl = waterTargetMl
            )
        }
    }
}

data class MacroPlanResult(
    val bmr: Int,
    val tdee: Int,
    val targetCalories: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val waterTargetMl: Int
)
