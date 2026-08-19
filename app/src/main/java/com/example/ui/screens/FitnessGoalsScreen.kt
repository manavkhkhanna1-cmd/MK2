package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.WeightLogEntity
import com.example.data.model.WorkoutLogEntity
import com.example.ui.components.MacroPill
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BentoBlueBorder
import com.example.ui.theme.BentoBlueContainer
import com.example.ui.theme.BentoBlueText
import com.example.ui.theme.BentoDarkCard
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
import com.example.data.auth.AuthProvider
import com.example.ui.components.GoogleLogoIcon
import com.example.ui.theme.OutlineLight
import com.example.ui.theme.ProteinBlue
import com.example.ui.theme.WorkoutViolet
import com.example.ui.viewmodel.FitPulseViewModel
import kotlin.math.abs

@Composable
fun FitnessGoalsScreen(
    viewModel: FitPulseViewModel,
    onOpenEditProfile: () -> Unit,
    onOpenLogWeightDialog: () -> Unit,
    onOpenLogWorkoutDialog: () -> Unit,
    onOpenAccountDialog: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsStateWithLifecycle()
    val weightLogs by viewModel.allWeightLogs.collectAsStateWithLifecycle()
    val allWorkouts by viewModel.allWorkouts.collectAsStateWithLifecycle()
    val authUser by viewModel.authUser.collectAsStateWithLifecycle()

    val isGoogleUser = authUser?.provider == AuthProvider.GOOGLE && authUser?.isSignedIn == true
    val currentWeight = profile?.currentWeightKg ?: 70f
    val targetWeight = profile?.targetWeightKg ?: 65f
    val totalWeightToLoseOrGain = abs(currentWeight - targetWeight)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        // Google Account Status / Sync Bento Tile
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isGoogleUser) BentoMintContainer else BentoPurpleContainer,
                border = BorderStroke(1.dp, if (isGoogleUser) BentoMintAccent.copy(alpha = 0.4f) else BentoPurpleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAccountDialog() }
                    .testTag("goals_account_sync_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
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
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            GoogleLogoIcon(modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(
                                text = if (isGoogleUser) "Google Account Synced" else "Sign in with Google",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isGoogleUser) BentoMintAccent else BentoPurpleDark
                            )
                            Text(
                                text = if (isGoogleUser) (authUser?.email ?: "Cloud sync active") else "Backup workouts, meals & macro blueprint",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isGoogleUser) BentoMintAccent else BentoPurple
                    ) {
                        Text(
                            text = if (isGoogleUser) "Manage" else "Sign In",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Bento Hero Header Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().height(125.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_fitness),
                        contentDescription = "Fitness Motivation",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.85f),
                                        Color.Black.copy(alpha = 0.4f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "FITNESS TARGETS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp,
                            color = BentoPurpleBorder
                        )
                        Text(
                            text = profile?.fitnessGoal ?: "Fat Loss & Muscle Tone",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "${profile?.weeklyWorkoutsTarget ?: 5} workouts/week target • ${profile?.dailyCalorieTarget ?: 2100} kcal cap",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Bento Active Blueprint Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BentoPurpleContainer),
                border = BorderStroke(1.dp, BentoPurpleBorder),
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
                                text = "CURRENT BLUEPRINT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                color = BentoPurpleDark.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${profile?.gender ?: "Athlete"}, ${profile?.age ?: 28} yrs • ${profile?.heightCm?.toInt() ?: 175} cm",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = BentoPurpleDark
                            )
                        }

                        IconButton(
                            onClick = onOpenEditProfile,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.8f))
                                .testTag("edit_goals_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Goals",
                                tint = BentoPurpleDark,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Goal Metrics Row in Bento mini tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BentoGoalMetricTile(
                            label = "Current",
                            value = "${profile?.currentWeightKg ?: 70.0} kg",
                            textColor = BentoPurpleDark,
                            modifier = Modifier.weight(1f)
                        )
                        BentoGoalMetricTile(
                            label = "Goal Weight",
                            value = "${profile?.targetWeightKg ?: 65.0} kg",
                            textColor = BentoPurple,
                            modifier = Modifier.weight(1f)
                        )
                        BentoGoalMetricTile(
                            label = "Calorie Cap",
                            value = "${profile?.dailyCalorieTarget ?: 2100} kcal",
                            textColor = BentoRoseAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Macro Targets Summary
                    Text(
                        text = "INTEGRATED MEAL MACROS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp,
                        color = BentoPurpleDark.copy(alpha = 0.7f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MacroPill("Protein", (profile?.dailyProteinTargetGrams ?: 140).toFloat(), ProteinBlue)
                        MacroPill("Carbs", (profile?.dailyCarbsTargetGrams ?: 200).toFloat(), CarbsGreen)
                        MacroPill("Fat", (profile?.dailyFatTargetGrams ?: 60).toFloat(), FatGold)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = onOpenEditProfile,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BentoPurple),
                        modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                        Icon(Icons.Default.Calculate, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Recalculate TDEE & Target Macros", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Weight Progress & Chart Bento Card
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
                                text = "BODY WEIGHT TREND",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Target: ${profile?.targetWeightKg ?: 65.0} kg",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Button(
                            onClick = onOpenLogWeightDialog,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BentoPurple),
                            modifier = Modifier.height(34.dp).testTag("log_weight_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Log Weight", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Custom Weight Line Chart
                    if (weightLogs.size >= 2) {
                        WeightLineChart(
                            weightLogs = weightLogs,
                            targetWeight = targetWeight,
                            modifier = Modifier.fillMaxWidth().height(160.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Log 2 or more weight check-ins to generate chart",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Weight logs history
                    Text(
                        text = "Recent Check-ins",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (log in weightLogs.takeLast(4).reversed()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${log.weightKg} kg",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (log.notes.isNotBlank()) {
                                        Text(
                                            text = log.notes,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = log.date,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    IconButton(
                                        onClick = { viewModel.deleteWeightLog(log) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Workout Logging Presets
        item {
            SectionHeader(
                title = "Quick Log Workout",
                subtitle = "Select preset or enter custom workout",
                actionText = "+ Custom Workout",
                onActionClick = onOpenLogWorkoutDialog
            )
        }

        item {
            val presets = listOf(
                Triple("Strength Hypertrophy", "Strength", 45 to 350),
                Triple("5K Outdoor Jog", "Cardio / Running", 30 to 320),
                Triple("HIIT Tabata Burn", "HIIT", 25 to 280),
                Triple("Vinyasa Core Flow", "Yoga / Mobility", 40 to 180),
                Triple("Pool Swim Laps", "Swimming / Cycling", 35 to 300)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp)
            ) {
                items(presets) { (title, category, durationCal) ->
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, OutlineLight),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .width(185.dp)
                            .clickable {
                                viewModel.logWorkout(
                                    title = title,
                                    category = category,
                                    durationMinutes = durationCal.first,
                                    caloriesBurned = durationCal.second,
                                    intensity = "High",
                                    notes = "Logged via Quick Preset"
                                )
                            }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = BentoPeachContainer,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        tint = BentoPeachAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "${durationCal.first} min • ${durationCal.second} kcal",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoRoseAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "+ TAP TO LOG",
                                style = MaterialTheme.typography.labelSmall,
                                color = BentoPurple,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }
        }

        // All Workouts Activity Feed
        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(
                title = "Workout History",
                subtitle = "${allWorkouts.size} total completed sessions"
            )
        }

        if (allWorkouts.isEmpty()) {
            item {
                Text(
                    text = "No workouts recorded yet. Start your first session above!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        } else {
            items(allWorkouts.take(10), key = { it.id }) { workout ->
                WorkoutCardItem(
                    workout = workout,
                    onDelete = { viewModel.deleteWorkout(workout) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(30.dp)) }
    }
}

@Composable
fun BentoGoalMetricTile(
    label: String,
    value: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.7f),
        border = BorderStroke(0.5.dp, BentoPurpleBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp,
                fontWeight = FontWeight.Bold,
                color = BentoPurpleDark.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            )
        }
    }
}

@Composable
fun WeightLineChart(
    weightLogs: List<WeightLogEntity>,
    targetWeight: Float,
    modifier: Modifier = Modifier
) {
    val weights = weightLogs.map { it.weightKg }
    val minWeight = (weights.minOrNull() ?: targetWeight).coerceAtMost(targetWeight) - 1.5f
    val maxWeight = (weights.maxOrNull() ?: targetWeight).coerceAtLeast(targetWeight) + 1.5f
    val weightRange = if (maxWeight > minWeight) maxWeight - minWeight else 1f

    Canvas(modifier = modifier.padding(vertical = 12.dp, horizontal = 8.dp)) {
        val width = size.width
        val height = size.height
        val pointSpacing = width / (weights.size - 1).coerceAtLeast(1)

        // Draw Target Line (Dashed)
        val targetY = height - ((targetWeight - minWeight) / weightRange * height)
        drawLine(
            color = Color.Gray.copy(alpha = 0.4f),
            start = Offset(0f, targetY),
            end = Offset(width, targetY),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        )

        // Draw Weight Trend Path
        val path = Path()
        val points = mutableListOf<Offset>()

        weights.forEachIndexed { index, weight ->
            val x = index * pointSpacing
            val y = height - ((weight - minWeight) / weightRange * height)
            points.add(Offset(x, y))
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = BentoPurple,
            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw Data Points & Target Points
        points.forEach { point ->
            drawCircle(
                color = BentoPurple,
                radius = 5.dp.toPx(),
                center = point
            )
            drawCircle(
                color = Color.White,
                radius = 2.5.dp.toPx(),
                center = point
            )
        }
    }
}
