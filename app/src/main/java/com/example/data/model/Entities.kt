package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Alex",
    val age: Int = 27,
    val gender: String = "Male",
    val heightCm: Float = 178f,
    val currentWeightKg: Float = 75.0f,
    val targetWeightKg: Float = 72.0f,
    val fitnessGoal: String = "Fat Loss & Tone", // "Fat Loss & Tone", "Muscle Building", "Endurance & Stamina", "Healthy Maintenance"
    val activityLevel: String = "Moderately Active", // "Sedentary", "Lightly Active", "Moderately Active", "Very Active"
    val dailyCalorieTarget: Int = 2150,
    val dailyProteinTargetGrams: Int = 150,
    val dailyCarbsTargetGrams: Int = 210,
    val dailyFatTargetGrams: Int = 60,
    val dailyWaterTargetMl: Int = 3000,
    val dailyStepsTarget: Int = 10000,
    val weeklyWorkoutsTarget: Int = 5
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // Format: YYYY-MM-DD
    val title: String,
    val category: String, // "Strength", "Cardio / Running", "HIIT", "Yoga / Mobility", "Swimming / Cycling", "Sports"
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val intensity: String, // "Light", "Moderate", "High", "Max Effort"
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "meal_plan_items")
data class MealPlanItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // Format: YYYY-MM-DD
    val mealType: String, // "Breakfast", "Lunch", "Dinner", "Snack"
    val foodTitle: String,
    val portion: String = "1 serving",
    val calories: Int,
    val proteinGrams: Float,
    val carbsGrams: Float,
    val fatGrams: Float,
    val isCompleted: Boolean = false,
    val recipeId: Long? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String, // "High Protein", "Low Carb", "Plant-Based", "Quick 15-Min", "Pre/Post Workout", "Balanced"
    val prepTimeMinutes: Int,
    val servings: Int = 1,
    val calories: Int,
    val proteinGrams: Float,
    val carbsGrams: Float,
    val fatGrams: Float,
    val ingredients: String, // Pipe-separated or newline-separated
    val instructions: String, // Pipe-separated or newline-separated
    val isFavorite: Boolean = false,
    val tags: String = "" // comma separated
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val weightKg: Float,
    val bodyFatPercentage: Float? = null,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val amountMl: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "grocery_items")
data class GroceryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // "Produce", "Meat & Seafood", "Dairy & Eggs", "Grains & Pantry", "Snacks & Other"
    val quantity: String,
    val isChecked: Boolean = false,
    val mealSource: String? = null
)
