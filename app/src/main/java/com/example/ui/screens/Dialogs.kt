package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.UserProfileEntity
import com.example.data.repository.FitPulseRepository
import com.example.ui.theme.CarbsGreen
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FatGold
import com.example.ui.theme.ProteinBlue

@Composable
fun AddMealDialog(
    initialMealType: String,
    onDismiss: () -> Unit,
    onConfirm: (mealType: String, foodTitle: String, portion: String, calories: Int, protein: Float, carbs: Float, fat: Float) -> Unit
) {
    var mealType by remember { mutableStateOf(initialMealType) }
    var foodTitle by remember { mutableStateOf("") }
    var portion by remember { mutableStateOf("1 serving") }
    var calories by remember { mutableStateOf("350") }
    var protein by remember { mutableStateOf("25") }
    var carbs by remember { mutableStateOf("30") }
    var fat by remember { mutableStateOf("10") }

    val mealTypes = listOf("Breakfast", "Lunch", "Dinner", "Snack")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Food Item", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Meal Type selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    mealTypes.forEach { type ->
                        FilterChip(
                            selected = mealType == type,
                            onClick = { mealType = type },
                            label = { Text(type) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = foodTitle,
                    onValueChange = { foodTitle = it },
                    label = { Text("Food / Recipe Name") },
                    placeholder = { Text("e.g. Grilled Chicken & Rice") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("food_name_input")
                )

                OutlinedTextField(
                    value = portion,
                    onValueChange = { portion = it },
                    label = { Text("Portion Size") },
                    placeholder = { Text("e.g. 1 bowl, 200g") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it },
                    label = { Text("Calories (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("calories_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it },
                        label = { Text("Carbs (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it },
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (foodTitle.isNotBlank()) {
                        onConfirm(
                            mealType,
                            foodTitle,
                            portion.ifBlank { "1 serving" },
                            calories.toIntOrNull() ?: 0,
                            protein.toFloatOrNull() ?: 0f,
                            carbs.toFloatOrNull() ?: 0f,
                            fat.toFloatOrNull() ?: 0f
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("confirm_add_food_btn")
            ) {
                Text("Add Food", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun LogWorkoutDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, category: String, durationMinutes: Int, caloriesBurned: Int, intensity: String, notes: String) -> Unit
) {
    var title by remember { mutableStateOf("Upper Body Strength") }
    var category by remember { mutableStateOf("Strength") }
    var durationMinutes by remember { mutableStateOf("45") }
    var caloriesBurned by remember { mutableStateOf("320") }
    var intensity by remember { mutableStateOf("High") }
    var notes by remember { mutableStateOf("") }

    val categories = listOf("Strength", "Cardio / Running", "HIIT", "Yoga / Mobility", "Swimming / Cycling", "Sports")
    val intensities = listOf("Light", "Moderate", "High", "Max Effort")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Workout & Exercise", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Workout Title") },
                    placeholder = { Text("e.g. Leg Day Squats & Lunges") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("workout_title_input")
                )

                Text("Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.take(3).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.split(" ").first(), style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = durationMinutes,
                        onValueChange = { durationMinutes = it },
                        label = { Text("Duration (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("duration_input")
                    )
                    OutlinedTextField(
                        value = caloriesBurned,
                        onValueChange = { caloriesBurned = it },
                        label = { Text("Burned (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("burned_cals_input")
                    )
                }

                Text("Intensity", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    intensities.forEach { intLevel ->
                        FilterChip(
                            selected = intensity == intLevel,
                            onClick = { intensity = intLevel },
                            label = { Text(intLevel, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoralSecondary,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Exercises / Notes (Sets, Reps, Weight)") },
                    placeholder = { Text("e.g. 4x10 Barbell Squats @ 80kg, 3x12 Leg Press") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(
                            title,
                            category,
                            durationMinutes.toIntOrNull() ?: 30,
                            caloriesBurned.toIntOrNull() ?: 200,
                            intensity,
                            notes
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("confirm_log_workout_btn")
            ) {
                Text("Log Workout", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun LogWeightDialog(
    currentWeight: Float,
    onDismiss: () -> Unit,
    onConfirm: (weightKg: Float, bodyFat: Float?, notes: String) -> Unit
) {
    var weightStr by remember { mutableStateOf(currentWeight.toString()) }
    var bodyFatStr by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Body Weight", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = weightStr,
                    onValueChange = { weightStr = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("weight_input")
                )

                OutlinedTextField(
                    value = bodyFatStr,
                    onValueChange = { bodyFatStr = it },
                    label = { Text("Body Fat % (Optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (e.g. Morning fasted)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val w = weightStr.toFloatOrNull()
                    if (w != null && w > 0) {
                        onConfirm(w, bodyFatStr.toFloatOrNull(), notes)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("confirm_weight_btn")
            ) {
                Text("Save Weight", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EditProfileGoalsDialog(
    profile: UserProfileEntity?,
    onDismiss: () -> Unit,
    onConfirm: (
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
    ) -> Unit
) {
    var name by remember { mutableStateOf(profile?.name ?: "Alex") }
    var age by remember { mutableStateOf((profile?.age ?: 28).toString()) }
    var gender by remember { mutableStateOf(profile?.gender ?: "Male") }
    var heightCm by remember { mutableStateOf((profile?.heightCm ?: 175f).toString()) }
    var currentWeightKg by remember { mutableStateOf((profile?.currentWeightKg ?: 75f).toString()) }
    var targetWeightKg by remember { mutableStateOf((profile?.targetWeightKg ?: 70f).toString()) }
    var fitnessGoal by remember { mutableStateOf(profile?.fitnessGoal ?: "Fat Loss & Tone") }
    var activityLevel by remember { mutableStateOf(profile?.activityLevel ?: "Moderately Active") }
    var weeklyWorkouts by remember { mutableStateOf((profile?.weeklyWorkoutsTarget ?: 5).toString()) }

    var autoCalculate by remember { mutableStateOf(true) }
    var customCalories by remember { mutableStateOf((profile?.dailyCalorieTarget ?: 2150).toString()) }
    var customProtein by remember { mutableStateOf((profile?.dailyProteinTargetGrams ?: 150).toString()) }
    var customCarbs by remember { mutableStateOf((profile?.dailyCarbsTargetGrams ?: 200).toString()) }
    var customFat by remember { mutableStateOf((profile?.dailyFatTargetGrams ?: 60).toString()) }
    var customWater by remember { mutableStateOf((profile?.dailyWaterTargetMl ?: 3000).toString()) }

    val goals = listOf("Fat Loss & Tone", "Muscle Building", "Endurance & Stamina", "Healthy Maintenance")
    val activityLevels = listOf("Sedentary", "Lightly Active", "Moderately Active", "Very Active")

    // Dynamic macro preview calculation
    val calculated = remember(gender, age, heightCm, currentWeightKg, activityLevel, fitnessGoal) {
        FitPulseRepository.calculateMacroTargets(
            gender = gender,
            age = age.toIntOrNull() ?: 28,
            heightCm = heightCm.toFloatOrNull() ?: 175f,
            weightKg = currentWeightKg.toFloatOrNull() ?: 75f,
            activityLevel = activityLevel,
            fitnessGoal = fitnessGoal
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Fitness Goals & Macro Setup", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = gender == "Male",
                        onClick = { gender = "Male" },
                        label = { Text("Male") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    FilterChip(
                        selected = gender == "Female",
                        onClick = { gender = "Female" },
                        label = { Text("Female") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("Age") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightCm,
                        onValueChange = { heightCm = it },
                        label = { Text("Height (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = currentWeightKg,
                        onValueChange = { currentWeightKg = it },
                        label = { Text("Current Wt (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = targetWeightKg,
                        onValueChange = { targetWeightKg = it },
                        label = { Text("Target Wt (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Primary Fitness Goal", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    goals.forEach { g ->
                        FilterChip(
                            selected = fitnessGoal == g,
                            onClick = { fitnessGoal = g },
                            label = { Text(g) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Text("Daily Activity Level", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    activityLevels.forEach { act ->
                        FilterChip(
                            selected = activityLevel == act,
                            onClick = { activityLevel = act },
                            label = { Text(act.split(" ").first(), style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoralSecondary,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Auto-Calculate Macros",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Switch(
                                checked = autoCalculate,
                                onCheckedChange = { autoCalculate = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = EmeraldPrimary)
                            )
                        }

                        if (autoCalculate) {
                            Text(
                                text = "BMR: ${calculated.bmr} kcal • TDEE: ${calculated.tdee} kcal",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Calculated Target: ${calculated.targetCalories} kcal",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CoralSecondary
                            )
                            Text(
                                text = "Protein: ${calculated.proteinGrams}g • Carbs: ${calculated.carbsGrams}g • Fat: ${calculated.fatGrams}g",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (!autoCalculate) {
                    OutlinedTextField(
                        value = customCalories,
                        onValueChange = { customCalories = it },
                        label = { Text("Daily Calorie Target (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = customProtein,
                            onValueChange = { customProtein = it },
                            label = { Text("Protein (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customCarbs,
                            onValueChange = { customCarbs = it },
                            label = { Text("Carbs (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = customFat,
                            onValueChange = { customFat = it },
                            label = { Text("Fat (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        name.ifBlank { "Alex" },
                        age.toIntOrNull() ?: 28,
                        gender,
                        heightCm.toFloatOrNull() ?: 175f,
                        currentWeightKg.toFloatOrNull() ?: 75f,
                        targetWeightKg.toFloatOrNull() ?: 70f,
                        fitnessGoal,
                        activityLevel,
                        autoCalculate,
                        customCalories.toIntOrNull() ?: 2100,
                        customProtein.toIntOrNull() ?: 140,
                        customCarbs.toIntOrNull() ?: 200,
                        customFat.toIntOrNull() ?: 60,
                        customWater.toIntOrNull() ?: 3000,
                        weeklyWorkouts.toIntOrNull() ?: 5
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("save_profile_btn")
            ) {
                Text("Save Goals", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddGroceryDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, category: String, quantity: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Produce") }
    var quantity by remember { mutableStateOf("1 item") }

    val categories = listOf("Produce", "Meat & Seafood", "Dairy & Eggs", "Grains & Pantry", "Snacks & Other")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Grocery Item", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    placeholder = { Text("e.g. Chia Seeds, Greek Yogurt") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("grocery_name_input")
                )

                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantity") },
                    placeholder = { Text("e.g. 500g, 1 bag, 2 pack") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, category, quantity)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("confirm_add_grocery_btn")
            ) {
                Text("Add Item", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CreateRecipeDialog(
    onDismiss: () -> Unit,
    onConfirm: (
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
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("High Protein") }
    var prepTime by remember { mutableStateOf("15") }
    var servings by remember { mutableStateOf("1") }
    var calories by remember { mutableStateOf("450") }
    var protein by remember { mutableStateOf("35") }
    var carbs by remember { mutableStateOf("40") }
    var fat by remember { mutableStateOf("15") }
    var ingredients by remember { mutableStateOf("150g Chicken breast\n1 cup Jasmine Rice\n1 cup Steamed Broccoli\n1 tbsp Soy sauce & ginger") }
    var instructions by remember { mutableStateOf("1. Grill chicken breast until golden.\n2. Cook jasmine rice.\n3. Steam broccoli and combine with soy ginger glaze.") }
    var tags by remember { mutableStateOf("High Protein, Meal Prep, Lunch") }

    val categories = listOf("High Protein", "Low Carb", "Balanced", "Plant-Based", "Quick 15-Min", "Pre/Post Workout")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Recipe", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Recipe Title") },
                    placeholder = { Text("e.g. Teriyaki Chicken & Broccoli") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("recipe_title_input")
                )

                Text("Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.take(3).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.split(" ").first(), style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldPrimary,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = prepTime,
                        onValueChange = { prepTime = it },
                        label = { Text("Prep Time (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it },
                        label = { Text("Calories (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it },
                        label = { Text("Carbs (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it },
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = ingredients,
                    onValueChange = { ingredients = it },
                    label = { Text("Ingredients (one per line)") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Cooking Steps / Instructions") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(
                            title,
                            category,
                            prepTime.toIntOrNull() ?: 15,
                            servings.toIntOrNull() ?: 1,
                            calories.toIntOrNull() ?: 400,
                            protein.toFloatOrNull() ?: 30f,
                            carbs.toFloatOrNull() ?: 35f,
                            fat.toFloatOrNull() ?: 12f,
                            ingredients,
                            instructions,
                            tags
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("confirm_create_recipe_btn")
            ) {
                Text("Save Recipe", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
