package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.FitPulseRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("FitPulse", appName)
  }

  @Test
  fun `test macro target calculation logic`() {
    val targets = FitPulseRepository.calculateMacroTargets(
      gender = "Male",
      age = 28,
      heightCm = 178f,
      weightKg = 75f,
      activityLevel = "Moderately Active",
      fitnessGoal = "Fat Loss & Tone"
    )

    assertTrue(targets.bmr > 1500)
    assertTrue(targets.tdee > targets.bmr)
    assertTrue(targets.targetCalories > 1500)
    assertTrue(targets.proteinGrams > 100)
    assertTrue(targets.carbsGrams > 50)
    assertTrue(targets.fatGrams > 30)
  }
}

