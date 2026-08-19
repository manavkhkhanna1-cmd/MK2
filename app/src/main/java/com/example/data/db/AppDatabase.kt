package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.GroceryItemEntity
import com.example.data.model.MealPlanItemEntity
import com.example.data.model.RecipeEntity
import com.example.data.model.UserProfileEntity
import com.example.data.model.WaterLogEntity
import com.example.data.model.WeightLogEntity
import com.example.data.model.WorkoutLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Database(
    entities = [
        UserProfileEntity::class,
        WorkoutLogEntity::class,
        MealPlanItemEntity::class,
        RecipeEntity::class,
        WeightLogEntity::class,
        WaterLogEntity::class,
        GroceryItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun fitnessDao(): FitnessDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fitpulse_database"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.fitnessDao())
                    }
                }
            }
        }

        suspend fun populateInitialData(dao: FitnessDao) {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val calendar = Calendar.getInstance()
            val todayStr = dateFormat.format(calendar.time)

            // Default User Profile
            dao.insertOrUpdateProfile(
                UserProfileEntity(
                    id = 1,
                    name = "Alex Morgan",
                    age = 28,
                    gender = "Female",
                    heightCm = 172f,
                    currentWeightKg = 68.5f,
                    targetWeightKg = 64.0f,
                    fitnessGoal = "Fat Loss & Tone",
                    activityLevel = "Moderately Active",
                    dailyCalorieTarget = 2050,
                    dailyProteinTargetGrams = 140,
                    dailyCarbsTargetGrams = 190,
                    dailyFatTargetGrams = 55,
                    dailyWaterTargetMl = 3000,
                    dailyStepsTarget = 10000,
                    weeklyWorkoutsTarget = 5
                )
            )

            // Pre-populated Recipes
            val initialRecipes = listOf(
                RecipeEntity(
                    title = "Avocado & Egg Sourdough Toast",
                    category = "High Protein",
                    prepTimeMinutes = 10,
                    servings = 1,
                    calories = 420,
                    proteinGrams = 22f,
                    carbsGrams = 36f,
                    fatGrams = 20f,
                    ingredients = "2 slices Artisanal Sourdough Bread\n2 large Cage-free Eggs (Poached or Sunny-side)\n1/2 ripe Hass Avocado (mashed)\n1 tsp Extra Virgin Olive Oil\n1 pinch Red Chili Flakes & Microgreens\nSea salt & black pepper to taste",
                    instructions = "1. Toast sourdough slices until golden and crisp.\n2. In a small bowl, mash the avocado with lemon juice, salt, and black pepper.\n3. Heat olive oil in a non-stick skillet and cook eggs to desired doneness.\n4. Spread creamy avocado evenly over toasted bread.\n5. Top with warm eggs, red chili flakes, and microgreens. Serve immediately.",
                    isFavorite = true,
                    tags = "Breakfast, Quick, Vegetarian, High Protein"
                ),
                RecipeEntity(
                    title = "Grilled Lemon Herb Salmon & Quinoa Bowl",
                    category = "High Protein",
                    prepTimeMinutes = 25,
                    servings = 1,
                    calories = 580,
                    proteinGrams = 44f,
                    carbsGrams = 48f,
                    fatGrams = 22f,
                    ingredients = "180g Wild Salmon Fillet\n3/4 cup Cooked Tri-color Quinoa\n1 cup Steamed Broccoli florets & Asparagus\n1 tbsp Extra Virgin Olive Oil\n1/2 Lemon (juiced & zested)\n1 clove Garlic (minced)\nFresh dill and parsley",
                    instructions = "1. Rub salmon fillet with garlic, olive oil, lemon juice, dill, salt, and black pepper.\n2. Heat a grill pan over medium-high heat and sear salmon for 4-5 minutes per side until flaky.\n3. Warm the cooked quinoa and season with lemon zest.\n4. Steam broccoli and asparagus spears until vibrant green and tender-crisp.\n5. Assemble salmon over warm quinoa and greens with fresh herb garnish.",
                    isFavorite = true,
                    tags = "Lunch, Dinner, Omega-3, Clean Eating"
                ),
                RecipeEntity(
                    title = "Greek Yogurt Protein Parfait",
                    category = "Quick 15-Min",
                    prepTimeMinutes = 5,
                    servings = 1,
                    calories = 340,
                    proteinGrams = 32f,
                    carbsGrams = 38f,
                    fatGrams = 6f,
                    ingredients = "1 cup 0% Plain Greek Yogurt\n1 scoop Vanilla Whey or Plant Protein Powder\n1/2 cup Fresh Mixed Berries (Blueberries & Raspberries)\n2 tbsp Roasted Pumpkin Seeds & Chia Seeds\n1 tbsp Pure Honey or Maple Syrup",
                    instructions = "1. Whisk protein powder into Greek yogurt until silky smooth.\n2. Layer half of the yogurt in a glass or bowl.\n3. Add fresh berries and chia seeds.\n4. Top with remaining yogurt, roasted seeds, and a light drizzle of pure honey.",
                    isFavorite = false,
                    tags = "Breakfast, Snack, Post-Workout, High Protein"
                ),
                RecipeEntity(
                    title = "Lean Turkey & Sweet Potato Skillet",
                    category = "Balanced",
                    prepTimeMinutes = 20,
                    servings = 1,
                    calories = 510,
                    proteinGrams = 42f,
                    carbsGrams = 45f,
                    fatGrams = 14f,
                    ingredients = "170g 93% Lean Ground Turkey\n1 medium Sweet Potato (diced into 1/2 inch cubes)\n1 cup Baby Spinach\n1/2 Red Bell Pepper (diced)\n1/2 Yellow Onion (chopped)\n1 tsp Smoked Paprika & Ground Cumin\n1 tsp Olive oil",
                    instructions = "1. Microwave sweet potato cubes for 3 minutes to soften slightly.\n2. Heat olive oil in a skillet and saute onions and bell pepper until fragrant.\n3. Add ground turkey, breaking up with a spatula; season with smoked paprika, cumin, salt, and pepper.\n4. Fold in sweet potatoes and cook until browned (5-7 minutes).\n5. Stir in baby spinach until wilted and serve hot.",
                    isFavorite = true,
                    tags = "Dinner, Meal Prep, High Protein, Gluten-Free"
                ),
                RecipeEntity(
                    title = "Berry Green Detox Energy Smoothie",
                    category = "Plant-Based",
                    prepTimeMinutes = 5,
                    servings = 1,
                    calories = 290,
                    proteinGrams = 24f,
                    carbsGrams = 38f,
                    fatGrams = 4f,
                    ingredients = "1 scoop Plant-based Protein (Unflavored or Vanilla)\n1 cup Baby Spinach & Kale mix\n1/2 cup Frozen Blueberries\n1/2 Frozen Banana\n1 cup Unsweetened Almond Milk\n1 tbsp Ground Flaxseed",
                    instructions = "1. Add almond milk and leafy greens to a high-speed blender first.\n2. Add frozen berries, banana, flaxseed, and protein powder.\n3. Blend on high for 60 seconds until creamy and smooth. Enjoy cold!",
                    isFavorite = false,
                    tags = "Pre-Workout, Breakfast, Vegan, Antioxidants"
                ),
                RecipeEntity(
                    title = "Chimichurri Flank Steak & Roasted Veggies",
                    category = "Low Carb",
                    prepTimeMinutes = 30,
                    servings = 1,
                    calories = 540,
                    proteinGrams = 48f,
                    carbsGrams = 16f,
                    fatGrams = 28f,
                    ingredients = "180g Grass-fed Flank Steak\n1.5 cups Zucchini & Bell Pepper slices\n2 tbsp Fresh Chimichurri Sauce (Parsley, Garlic, Olive oil, Red wine vinegar)\n1 tsp Sea salt & cracked black pepper",
                    instructions = "1. Season flank steak generously with sea salt and black pepper.\n2. Grill or pan-sear steak in cast iron for 4 minutes per side for medium-rare.\n3. Rest steak for 5 minutes before slicing against the grain.\n4. Roast sliced vegetables with olive oil at 200C (400F) for 15 minutes.\n5. Plate sliced steak and veggies, generously spooning chimichurri over top.",
                    isFavorite = false,
                    tags = "Dinner, Keto, High Protein, Low Carb"
                ),
                RecipeEntity(
                    title = "Mediterranean Quinoa & Chickpea Crunch Salad",
                    category = "Plant-Based",
                    prepTimeMinutes = 15,
                    servings = 1,
                    calories = 440,
                    proteinGrams = 18f,
                    carbsGrams = 62f,
                    fatGrams = 14f,
                    ingredients = "1 cup Cooked Quinoa\n1/2 cup Roasted Chickpeas\n1/2 English Cucumber (diced)\n1/2 cup Cherry Tomatoes (halved)\n2 tbsp Kalamata Olives & Crumbled Feta\n1 tbsp Extra Virgin Olive Oil & Lemon dressing",
                    instructions = "1. In a large serving bowl, combine cooked quinoa, cucumber, cherry tomatoes, and chickpeas.\n2. Add olives and crumbled feta cheese.\n3. Drizzle with olive oil, fresh lemon juice, oregano, salt, and pepper. Toss well.",
                    isFavorite = false,
                    tags = "Lunch, Meal Prep, High Fiber, Vegetarian"
                ),
                RecipeEntity(
                    title = "Double Chocolate Peanut Butter Protein Oats",
                    category = "Pre/Post Workout",
                    prepTimeMinutes = 10,
                    servings = 1,
                    calories = 490,
                    proteinGrams = 35f,
                    carbsGrams = 54f,
                    fatGrams = 16f,
                    ingredients = "1/2 cup Rolled Oats\n1 scoop Chocolate Whey Protein Powder\n1 tbsp Natural Creamy Peanut Butter\n1 tbsp Unsweetened Dark Cacao Powder\n1 cup Unsweetened Soy or Oat Milk\n1/2 Sliced Banana & Cacao Nibs",
                    instructions = "1. Cook rolled oats with milk in a small saucepan over medium heat for 4-5 minutes.\n2. Remove from heat and let cool for 1 minute before whisking in cacao and protein powder.\n3. Top with creamy peanut butter swirl, sliced banana, and crunchy cacao nibs.",
                    isFavorite = true,
                    tags = "Breakfast, Bulking, High Protein, Pre-Workout"
                )
            )
            dao.insertRecipes(initialRecipes)

            // Pre-populate today's meal plan
            val todayMeals = listOf(
                MealPlanItemEntity(
                    date = todayStr,
                    mealType = "Breakfast",
                    foodTitle = "Avocado & Egg Sourdough Toast",
                    portion = "1 serving (2 toasts)",
                    calories = 420,
                    proteinGrams = 22f,
                    carbsGrams = 36f,
                    fatGrams = 20f,
                    isCompleted = true,
                    recipeId = 1L
                ),
                MealPlanItemEntity(
                    date = todayStr,
                    mealType = "Lunch",
                    foodTitle = "Grilled Lemon Herb Salmon & Quinoa Bowl",
                    portion = "1 bowl (400g)",
                    calories = 580,
                    proteinGrams = 44f,
                    carbsGrams = 48f,
                    fatGrams = 22f,
                    isCompleted = true,
                    recipeId = 2L
                ),
                MealPlanItemEntity(
                    date = todayStr,
                    mealType = "Snack",
                    foodTitle = "Greek Yogurt Protein Parfait",
                    portion = "1 glass (250g)",
                    calories = 340,
                    proteinGrams = 32f,
                    carbsGrams = 38f,
                    fatGrams = 6f,
                    isCompleted = false,
                    recipeId = 3L
                ),
                MealPlanItemEntity(
                    date = todayStr,
                    mealType = "Dinner",
                    foodTitle = "Lean Turkey & Sweet Potato Skillet",
                    portion = "1 plate (350g)",
                    calories = 510,
                    proteinGrams = 42f,
                    carbsGrams = 45f,
                    fatGrams = 14f,
                    isCompleted = false,
                    recipeId = 4L
                )
            )
            dao.insertMealPlanItems(todayMeals)

            // Pre-populate today's workout
            dao.insertWorkout(
                WorkoutLogEntity(
                    date = todayStr,
                    title = "Full Body Strength & Core Conditioning",
                    category = "Strength",
                    durationMinutes = 48,
                    caloriesBurned = 380,
                    intensity = "High",
                    notes = "Squats 4x8 @ 65kg, Dumbbell Bench Press 4x10 @ 20kg each, Romanian Deadlifts 3x10, Planks 3x60s. Felt energetic!"
                )
            )

            // Pre-populate water intake
            dao.insertWaterLog(WaterLogEntity(date = todayStr, amountMl = 750))
            dao.insertWaterLog(WaterLogEntity(date = todayStr, amountMl = 500))
            dao.insertWaterLog(WaterLogEntity(date = todayStr, amountMl = 750))

            // Pre-populate weight logs history
            val weightDays = listOf(
                Triple(-28, 71.0f, "Starting baseline"),
                Triple(-21, 70.2f, "Week 1 check-in"),
                Triple(-14, 69.6f, "Consistently hitting deficit"),
                Triple(-7, 69.1f, "Strength increasing"),
                Triple(0, 68.5f, "Feeling great and energetic!")
            )
            for ((dayOffset, weight, note) in weightDays) {
                val pastCal = Calendar.getInstance()
                pastCal.add(Calendar.DAY_OF_YEAR, dayOffset)
                val pastDateStr = dateFormat.format(pastCal.time)
                dao.insertWeightLog(
                    WeightLogEntity(
                        date = pastDateStr,
                        weightKg = weight,
                        bodyFatPercentage = 22.5f - (dayOffset * -0.05f),
                        notes = note
                    )
                )
            }

            // Pre-populate grocery items
            val groceries = listOf(
                GroceryItemEntity(name = "Wild Salmon Fillets", category = "Meat & Seafood", quantity = "2 pack (360g)", isChecked = true),
                GroceryItemEntity(name = "93% Lean Ground Turkey", category = "Meat & Seafood", quantity = "500g", isChecked = false),
                GroceryItemEntity(name = "Hass Avocados", category = "Produce", quantity = "3 count", isChecked = true),
                GroceryItemEntity(name = "Baby Spinach & Kale", category = "Produce", quantity = "1 large box (300g)", isChecked = false),
                GroceryItemEntity(name = "Sweet Potatoes", category = "Produce", quantity = "1 kg", isChecked = false),
                GroceryItemEntity(name = "Fresh Blueberries & Raspberries", category = "Produce", quantity = "2 pints", isChecked = false),
                GroceryItemEntity(name = "0% Plain Greek Yogurt", category = "Dairy & Eggs", quantity = "1 kg tub", isChecked = true),
                GroceryItemEntity(name = "Cage-free Organic Eggs", category = "Dairy & Eggs", quantity = "1 dozen", isChecked = true),
                GroceryItemEntity(name = "Tri-color Quinoa", category = "Grains & Pantry", quantity = "500g bag", isChecked = false),
                GroceryItemEntity(name = "Artisanal Sourdough Loaf", category = "Grains & Pantry", quantity = "1 loaf", isChecked = true)
            )
            dao.insertGroceryItems(groceries)
        }
    }
}
