package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.GroceryItemEntity
import com.example.data.model.MealPlanItemEntity
import com.example.data.model.RecipeEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.WaterLogEntity
import com.example.data.model.WeightLogEntity
import com.example.data.model.WorkoutLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessDao {

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(profile: UserProfileEntity)

    // Workouts
    @Query("SELECT * FROM workout_logs WHERE date = :date ORDER BY timestamp DESC")
    fun getWorkoutsForDate(date: String): Flow<List<WorkoutLogEntity>>

    @Query("SELECT * FROM workout_logs ORDER BY date DESC, timestamp DESC")
    fun getAllWorkouts(): Flow<List<WorkoutLogEntity>>

    @Query("SELECT * FROM workout_logs WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC")
    fun getWorkoutsBetweenDates(startDate: String, endDate: String): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutLogEntity): Long

    @Delete
    suspend fun deleteWorkout(workout: WorkoutLogEntity)

    @Query("DELETE FROM workout_logs WHERE id = :id")
    suspend fun deleteWorkoutById(id: Long)

    // Meal Plan Items
    @Query("SELECT * FROM meal_plan_items WHERE date = :date ORDER BY timestamp ASC")
    fun getMealPlanForDate(date: String): Flow<List<MealPlanItemEntity>>

    @Query("SELECT * FROM meal_plan_items WHERE date >= :startDate AND date <= :endDate ORDER BY date ASC, timestamp ASC")
    fun getMealPlansBetweenDates(startDate: String, endDate: String): Flow<List<MealPlanItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlanItem(item: MealPlanItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealPlanItems(items: List<MealPlanItemEntity>)

    @Update
    suspend fun updateMealPlanItem(item: MealPlanItemEntity)

    @Query("UPDATE meal_plan_items SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateMealCompletion(id: Long, isCompleted: Boolean)

    @Delete
    suspend fun deleteMealPlanItem(item: MealPlanItemEntity)

    @Query("DELETE FROM meal_plan_items WHERE id = :id")
    suspend fun deleteMealPlanItemById(id: Long)

    @Query("DELETE FROM meal_plan_items WHERE date = :date")
    suspend fun clearMealPlanForDate(date: String)

    // Recipes
    @Query("SELECT * FROM recipes ORDER BY isFavorite DESC, title ASC")
    fun getAllRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE category = :category ORDER BY title ASC")
    fun getRecipesByCategory(category: String): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM recipes WHERE id = :id LIMIT 1")
    suspend fun getRecipeById(id: Long): RecipeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipes(recipes: List<RecipeEntity>)

    @Update
    suspend fun updateRecipe(recipe: RecipeEntity)

    @Query("UPDATE recipes SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun toggleRecipeFavorite(id: Long, isFavorite: Boolean)

    @Delete
    suspend fun deleteRecipe(recipe: RecipeEntity)

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun getRecipeCount(): Int

    // Weight Logs
    @Query("SELECT * FROM weight_logs ORDER BY date ASC, timestamp ASC")
    fun getAllWeightLogs(): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(weightLog: WeightLogEntity): Long

    @Delete
    suspend fun deleteWeightLog(weightLog: WeightLogEntity)

    // Water Logs
    @Query("SELECT * FROM water_logs WHERE date = :date ORDER BY timestamp DESC")
    fun getWaterLogsForDate(date: String): Flow<List<WaterLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(waterLog: WaterLogEntity): Long

    @Query("DELETE FROM water_logs WHERE date = :date")
    suspend fun clearWaterForDate(date: String)

    // Grocery Items
    @Query("SELECT * FROM grocery_items ORDER BY isChecked ASC, category ASC, name ASC")
    fun getAllGroceryItems(): Flow<List<GroceryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroceryItem(item: GroceryItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroceryItems(items: List<GroceryItemEntity>)

    @Update
    suspend fun updateGroceryItem(item: GroceryItemEntity)

    @Query("UPDATE grocery_items SET isChecked = :isChecked WHERE id = :id")
    suspend fun updateGroceryChecked(id: Long, isChecked: Boolean)

    @Delete
    suspend fun deleteGroceryItem(item: GroceryItemEntity)

    @Query("DELETE FROM grocery_items WHERE isChecked = 1")
    suspend fun deleteCheckedGroceryItems()

    @Query("DELETE FROM grocery_items")
    suspend fun clearAllGroceryItems()
}
