package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.MacroPill
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BentoBlueBorder
import com.example.ui.theme.BentoBlueContainer
import com.example.ui.theme.BentoBlueText
import com.example.ui.theme.BentoMintAccent
import com.example.ui.theme.BentoMintContainer
import com.example.ui.theme.BentoPeachAccent
import com.example.ui.theme.BentoPeachContainer
import com.example.ui.theme.BentoPurple
import com.example.ui.theme.BentoPurpleBorder
import com.example.ui.theme.BentoPurpleContainer
import com.example.ui.theme.BentoPurpleDark
import com.example.ui.theme.BentoRoseAccent
import com.example.ui.theme.BentoRoseBorder
import com.example.ui.theme.BentoRoseContainer
import com.example.ui.theme.BentoRoseText
import com.example.ui.theme.CarbsGreen
import com.example.ui.theme.CoralSecondary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FatGold
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.ProteinBlue
import com.example.ui.theme.WaterCyan
import com.example.ui.theme.WorkoutViolet
import com.example.ui.viewmodel.FitPulseViewModel

@Composable
fun AnalyticsScreen(
    viewModel: FitPulseViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val allWorkouts by viewModel.allWorkouts.collectAsStateWithLifecycle()
    val allMeals by viewModel.currentMealsForDate.collectAsStateWithLifecycle()
    val weightLogs by viewModel.allWeightLogs.collectAsStateWithLifecycle()

    val totalWorkoutsCount = allWorkouts.size
    val totalCaloriesBurned = allWorkouts.sumOf { it.caloriesBurned }
    val totalWorkoutMinutes = allWorkouts.sumOf { it.durationMinutes }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        item {
            Column {
                Text(
                    text = "PERFORMANCE & METRICS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Analytics & Trends",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tracking your fitness milestones and nutrition consistency",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 3 Key Lifetime Stat Bento Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BentoAnalyticsStatCard(
                    title = "Workouts",
                    value = "$totalWorkoutsCount",
                    subtext = "completed",
                    containerColor = BentoPurpleContainer,
                    borderColor = BentoPurpleBorder,
                    textColor = BentoPurpleDark,
                    icon = Icons.Default.FitnessCenter,
                    modifier = Modifier.weight(1f)
                )
                BentoAnalyticsStatCard(
                    title = "Burned",
                    value = "$totalCaloriesBurned",
                    subtext = "kcal",
                    containerColor = BentoRoseContainer,
                    borderColor = BentoRoseBorder,
                    textColor = BentoRoseText,
                    icon = Icons.Default.LocalFireDepartment,
                    modifier = Modifier.weight(1f)
                )
                BentoAnalyticsStatCard(
                    title = "Time",
                    value = "${totalWorkoutMinutes / 60}h ${totalWorkoutMinutes % 60}m",
                    subtext = "training",
                    containerColor = BentoBlueContainer,
                    borderColor = BentoBlueBorder,
                    textColor = BentoBlueText,
                    icon = Icons.Default.AutoAwesome,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Calorie & Adherence Bar Chart Bento Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, OutlineLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "CALORIE ADHERENCE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Weekly Intake vs Target",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Daily intake vs ${profile?.dailyCalorieTarget ?: 2100} kcal cap",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = BentoMintContainer
                        ) {
                            Text(
                                text = "ON TRACK",
                                style = MaterialTheme.typography.labelSmall,
                                color = BentoMintAccent,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    WeeklyCalorieBarChart(
                        targetCalories = profile?.dailyCalorieTarget ?: 2100,
                        modifier = Modifier.fillMaxWidth().height(160.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(BentoPurple))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Balanced (<= Goal)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(16.dp))
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(BentoRoseAccent))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("High Intake / Surplus", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Consistency Streaks Bento Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, OutlineLight),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "HABIT STREAKS & MILESTONES",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Consistency Engine",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Habit streaks that compound your results over time",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    BentoStreakRowItem(
                        title = "Meal Plan Logging Streak",
                        description = "Logged all 4 meals on target",
                        currentStreak = "6 Days",
                        containerColor = BentoRoseContainer,
                        accentColor = BentoRoseAccent,
                        icon = Icons.Default.Restaurant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    BentoStreakRowItem(
                        title = "Workout Frequency Goal",
                        description = "Hitting ${profile?.weeklyWorkoutsTarget ?: 5} workouts weekly",
                        currentStreak = "4 Weeks",
                        containerColor = BentoPurpleContainer,
                        accentColor = BentoPurpleDark,
                        icon = Icons.Default.FitnessCenter
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    BentoStreakRowItem(
                        title = "Hydration Target",
                        description = "Reached ${profile?.dailyWaterTargetMl ?: 3000} ml daily",
                        currentStreak = "12 Days",
                        containerColor = BentoBlueContainer,
                        accentColor = BentoBlueText,
                        icon = Icons.Default.WaterDrop
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

@Composable
fun BentoAnalyticsStatCard(
    title: String,
    value: String,
    subtext: String,
    containerColor: Color,
    borderColor: Color,
    textColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = textColor
            )
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp,
                fontWeight = FontWeight.Bold,
                color = textColor.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
fun BentoStreakRowItem(
    title: String,
    description: String,
    currentStreak: String,
    containerColor: Color,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = containerColor,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = containerColor
        ) {
            Text(
                text = currentStreak,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }
    }
}

@Composable
fun WeeklyCalorieBarChart(
    targetCalories: Int,
    modifier: Modifier = Modifier
) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val calorieValues = listOf(1980, 2050, 2120, 1950, 2200, 2080, 1920)
    val maxCal = (calorieValues.maxOrNull() ?: targetCalories).coerceAtLeast(targetCalories) + 300

    Canvas(modifier = modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
        val width = size.width
        val height = size.height
        val barWidth = width / (days.size * 2.2f)
        val step = width / days.size

        // Target Line
        val targetY = height - (targetCalories.toFloat() / maxCal.toFloat() * height)
        drawLine(
            color = Color.LightGray.copy(alpha = 0.6f),
            start = Offset(0f, targetY),
            end = Offset(width, targetY),
            strokeWidth = 1.5.dp.toPx()
        )

        calorieValues.forEachIndexed { index, cals ->
            val barHeight = (cals.toFloat() / maxCal.toFloat()) * height
            val x = index * step + (step - barWidth) / 2
            val y = height - barHeight
            val barColor = if (cals <= targetCalories) BentoPurple else BentoRoseAccent

            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
        }
    }
}
