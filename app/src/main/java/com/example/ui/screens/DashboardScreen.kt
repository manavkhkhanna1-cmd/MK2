package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.MealPlanItemEntity
import com.example.data.model.WorkoutLogEntity
import com.example.data.auth.AuthProvider
import com.example.ui.components.GoogleLogoIcon
import com.example.ui.components.BentoHeroActivityCard
import com.example.ui.components.BentoMiniMetricTile
import com.example.ui.components.BentoNextMealTile
import com.example.ui.components.BentoNutritionTile
import com.example.ui.components.BentoWorkoutActionCard
import com.example.ui.components.DateCalendarStrip
import com.example.ui.components.MacroPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.WaterTrackerCard
import com.example.ui.theme.BentoMintAccent
import com.example.ui.theme.BentoMintContainer
import com.example.ui.theme.BentoPeachAccent
import com.example.ui.theme.BentoPeachContainer
import com.example.ui.theme.BentoPurple
import com.example.ui.theme.BentoPurpleBorder
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurpleDark
import com.example.ui.theme.BentoRoseAccent
import com.example.ui.theme.BentoRoseContainer
import com.example.ui.theme.BentoRoseText
import com.example.ui.theme.CarbsGreen
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FatGold
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.ProteinBlue
import com.example.ui.theme.WorkoutViolet
import com.example.ui.viewmodel.FitPulseViewModel

@Composable
fun DashboardScreen(
    viewModel: FitPulseViewModel,
    onNavigateToMealPlanner: () -> Unit,
    onNavigateToWorkouts: () -> Unit,
    onOpenAddMealDialog: (String) -> Unit,
    onOpenLogWorkoutDialog: () -> Unit,
    onOpenLogWeightDialog: () -> Unit,
    onOpenAccountDialog: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val meals by viewModel.currentMealsForDate.collectAsStateWithLifecycle()
    val workouts by viewModel.currentWorkoutsForDate.collectAsStateWithLifecycle()
    val waterLogs by viewModel.currentWaterLogsForDate.collectAsStateWithLifecycle()
    val authUser by viewModel.authUser.collectAsStateWithLifecycle()

    val totalConsumedCalories = meals.sumOf { it.calories }
    val totalBurnedCalories = workouts.sumOf { it.caloriesBurned }
    val totalProtein = meals.sumOf { it.proteinGrams.toDouble() }.toFloat()
    val totalCarbs = meals.sumOf { it.carbsGrams.toDouble() }.toFloat()
    val totalFat = meals.sumOf { it.fatGrams.toDouble() }.toFloat()
    val totalWater = waterLogs.sumOf { it.amountMl }

    val calorieTarget = profile?.dailyCalorieTarget ?: 2100
    val proteinTarget = profile?.dailyProteinTargetGrams ?: 140
    val carbsTarget = profile?.dailyCarbsTargetGrams ?: 200
    val fatTarget = profile?.dailyFatTargetGrams ?: 60
    val waterTarget = profile?.dailyWaterTargetMl ?: 3000

    val userName = authUser?.displayName ?: profile?.name ?: "Jordan"
    val initials = userName.split(" ")
        .mapNotNull { it.firstOrNull()?.toString() }
        .take(2)
        .joinToString("")
        .ifEmpty { "JD" }

    val isGoogleUser = authUser?.provider == AuthProvider.GOOGLE && authUser?.isSignedIn == true
    val nextUncompletedMeal = meals.firstOrNull { !it.isCompleted }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Bento Grid Header
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = viewModel.getFormattedSelectedDate().uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Hi, $userName",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Avatar / Sign In Options Trigger
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isGoogleUser) BentoPurpleContainer else BentoPeachContainer)
                        .border(2.dp, Color.White, CircleShape)
                        .clickable { onOpenAccountDialog() }
                        .testTag("dashboard_profile_avatar"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = if (isGoogleUser) BentoPurpleDark else BentoPeachAccent
                    )

                    if (isGoogleUser) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            GoogleLogoIcon(modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }

        // Google Sign-In Quick Bento Banner if not logged in with Google
        if (!isGoogleUser) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = BentoPurpleContainer,
                    border = BorderStroke(1.dp, BentoPurpleBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenAccountDialog() }
                        .testTag("google_sync_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                GoogleLogoIcon(modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text(
                                    text = "Google Sign-In Available",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = BentoPurpleDark
                                )
                                Text(
                                    text = "Tap to sync meals & fitness blueprints",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    color = BentoPurpleDark.copy(alpha = 0.75f)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = BentoPurple
                        ) {
                            Text(
                                text = "Sign In",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Calendar Date Navigator
        item {
            DateCalendarStrip(
                selectedDate = selectedDate,
                onSelectDate = { viewModel.selectDate(it) },
                onPreviousDay = { viewModel.navigateDateByDays(-1) },
                onNextDay = { viewModel.navigateDateByDays(1) },
                onToday = { viewModel.jumpToToday() }
            )
        }

        // Bento Hero 1: Daily Activity & Energy Balance Card (Col-Span 2)
        item {
            BentoHeroActivityCard(
                targetCalories = calorieTarget,
                consumedCalories = totalConsumedCalories,
                burnedCalories = totalBurnedCalories
            )
        }

        // Bento Grid Row 2 (2 Columns: Nutrition Card + Next Meal Card)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoNutritionTile(
                    proteinGrams = totalProtein,
                    targetProtein = proteinTarget,
                    carbsGrams = totalCarbs,
                    targetCarbs = carbsTarget,
                    fatGrams = totalFat,
                    targetFat = fatTarget,
                    modifier = Modifier.weight(1f)
                )

                BentoNextMealTile(
                    mealTitle = nextUncompletedMeal?.foodTitle ?: "Grilled Salmon & Quinoa",
                    calories = nextUncompletedMeal?.calories ?: 450,
                    tag = nextUncompletedMeal?.portion ?: "High Protein",
                    timeText = if (nextUncompletedMeal != null) nextUncompletedMeal.mealType else "12:30 PM",
                    onLogMeal = {
                        if (nextUncompletedMeal != null) {
                            viewModel.toggleMealCompleted(nextUncompletedMeal.id, true)
                        } else {
                            onOpenAddMealDialog("Lunch")
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Bento Grid Row 3 (2 Columns: Water Metric + Weight/Activity Metric)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoMiniMetricTile(
                    emoji = "💧",
                    emojiBgColor = BentoMintContainer,
                    label = "WATER",
                    value = "${String.format("%.1f", totalWater / 1000f)} / ${String.format("%.0f", waterTarget / 1000f)}L",
                    onClick = { viewModel.addWater(250) },
                    modifier = Modifier.weight(1f)
                )

                BentoMiniMetricTile(
                    emoji = "⚖️",
                    emojiBgColor = BentoPeachContainer,
                    label = "WEIGHT",
                    value = "${profile?.currentWeightKg ?: 70.0} kg",
                    onClick = onOpenLogWeightDialog,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Bento Grid Row 4 (Dark Accent Featured Workout Card)
        item {
            BentoWorkoutActionCard(
                workoutTitle = if (workouts.isNotEmpty()) workouts.first().title else "Leg Day & Core Focus",
                workoutSubtitle = if (workouts.isNotEmpty()) "${workouts.first().durationMinutes} min • ${workouts.first().intensity}" else "45 min • Intermediate",
                onStartWorkout = onOpenLogWorkoutDialog
            )
        }

        // Hydration Detailed Section
        item {
            WaterTrackerCard(
                currentWaterMl = totalWater,
                targetWaterMl = waterTarget,
                onAddWater = { viewModel.addWater(it) },
                onResetWater = { viewModel.clearTodayWater() }
            )
        }

        // Meals Detail Bento Group
        item {
            SectionHeader(
                title = "Today's Meal Plan",
                subtitle = "${meals.count { it.isCompleted }} of ${meals.size} meals completed",
                actionText = "Smart Plan",
                onActionClick = { viewModel.generateSmartMealPlanForDate(selectedDate) }
            )
        }

        if (meals.isEmpty()) {
            item {
                EmptyMealCard(
                    onAutoGenerate = { viewModel.generateSmartMealPlanForDate(selectedDate) },
                    onAddCustom = { onOpenAddMealDialog("Breakfast") }
                )
            }
        } else {
            val mealCategories = listOf("Breakfast", "Lunch", "Dinner", "Snack")
            for (category in mealCategories) {
                val categoryMeals = meals.filter { it.mealType.equals(category, ignoreCase = true) }
                item {
                    MealCategoryGroup(
                        categoryName = category,
                        meals = categoryMeals,
                        onToggleCompleted = { id, done -> viewModel.toggleMealCompleted(id, done) },
                        onDeleteMeal = { viewModel.deleteMealPlanItem(it) },
                        onAddMeal = { onOpenAddMealDialog(category) }
                    )
                }
            }
        }

        // Workouts Section
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(
                title = "Fitness & Workouts",
                subtitle = "${workouts.size} activities logged (${totalBurnedCalories} kcal burned)",
                actionText = "+ Log Workout",
                onActionClick = onOpenLogWorkoutDialog
            )
        }

        if (workouts.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, OutlineLight),
                    modifier = Modifier.fillMaxWidth().clickable { onOpenLogWorkoutDialog() }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = BentoPurpleContainer,
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.FitnessCenter,
                                    contentDescription = "Workout",
                                    tint = BentoPurpleDark
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No workouts logged today",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap here to log strength, cardio, HIIT or sports",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            items(workouts, key = { it.id }) { workout ->
                WorkoutCardItem(
                    workout = workout,
                    onDelete = { viewModel.deleteWorkout(workout) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
fun EmptyMealCard(
    onAutoGenerate: () -> Unit,
    onAddCustom: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, OutlineLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(BentoRoseContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = "Meal Plan",
                    tint = BentoRoseAccent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "No meals planned for this date",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Generate a customized balanced meal plan or add custom foods",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onAutoGenerate,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPurple)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Auto-Plan Day", color = Color.White, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onAddCustom,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BentoPurpleBorder)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = BentoPurple)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Food", color = BentoPurple, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MealCategoryGroup(
    categoryName: String,
    meals: List<MealPlanItemEntity>,
    onToggleCompleted: (Long, Boolean) -> Unit,
    onDeleteMeal: (MealPlanItemEntity) -> Unit,
    onAddMeal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, OutlineLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = when (categoryName) {
                            "Breakfast" -> BentoRoseContainer
                            "Lunch" -> BentoPurpleContainer
                            "Dinner" -> BentoMintContainer
                            else -> BentoPeachContainer
                        }
                    ) {
                        Text(
                            text = categoryName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp,
                            color = when (categoryName) {
                                "Breakfast" -> BentoRoseText
                                "Lunch" -> BentoPurpleDark
                                "Dinner" -> BentoMintAccent
                                else -> BentoPeachAccent
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    val totalCals = meals.sumOf { it.calories }
                    if (totalCals > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$totalCals kcal",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onAddMeal,
                    modifier = Modifier.size(32.dp).testTag("add_${categoryName.lowercase()}_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add $categoryName",
                        tint = BentoPurple,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (meals.isEmpty()) {
                Text(
                    text = "No items planned",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (meal in meals) {
                        MealItemRow(
                            meal = meal,
                            onToggle = { onToggleCompleted(meal.id, !meal.isCompleted) },
                            onDelete = { onDeleteMeal(meal) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MealItemRow(
    meal: MealPlanItemEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (meal.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(0.5.dp, OutlineLight),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggle,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = if (meal.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = "Toggle Complete",
                    tint = if (meal.isCompleted) BentoPurple else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = meal.foodTitle,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (meal.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (meal.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${meal.portion} • ${meal.calories} kcal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MacroPill("P", meal.proteinGrams, ProteinBlue)
                    MacroPill("C", meal.carbsGrams, CarbsGreen)
                    MacroPill("F", meal.fatGrams, FatGold)
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete item",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun WorkoutCardItem(
    workout: WorkoutLogEntity,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, OutlineLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BentoPurpleContainer,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = "Workout",
                        tint = BentoPurpleDark
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = workout.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BentoPurpleContainer
                    ) {
                        Text(
                            text = workout.intensity,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = BentoPurpleDark,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "Duration",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${workout.durationMinutes} min",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Burned",
                            tint = BentoRoseAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${workout.caloriesBurned} kcal",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = BentoRoseAccent
                        )
                    }
                }

                if (workout.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = workout.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2
                    )
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete workout",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
