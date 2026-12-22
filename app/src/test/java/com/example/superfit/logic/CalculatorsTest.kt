package com.example.superfit.logic

import com.example.superfit.data.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class CalculatorsTest {
    private val today = LocalDate.of(2026, 12, 22)
    private val p = Profile(Sex.MALE, 25, 180.0, 80.0, Activity.MEDIUM, Goal.KEEP)

    @Test fun mifflinAndMacros() {
        assertEquals(1805.0, NutritionCalculator.basal(p), 0.0001)
        assertEquals(2797.75, NutritionCalculator.expenditure(p), 0.0001)
        val n = NutritionCalculator.target(p)
        assertEquals(n.kcal, 4*n.protein + 9*n.fat + 4*n.carbs, 0.001)
        assertEquals(1639.0, NutritionCalculator.basal(p.copy(sex = Sex.FEMALE)), 0.001)
        assertTrue(NutritionCalculator.target(p.copy(goal = Goal.LOSE)).kcal < n.kcal)
        assertTrue(NutritionCalculator.target(p.copy(goal = Goal.GAIN)).kcal > n.kcal)
    }
    @Test fun portionAndTotal() {
        val product = Product(name = "Тест", category = "Тест", nutrition = Nutrition(200.0, 10.0, 5.0, 20.0))
        val n = NutritionCalculator.portion(product, 150.0)
        assertEquals(Nutrition(300.0, 15.0, 7.5, 30.0), n)
        val meal = Meal(date = today, type = MealType.LUNCH, productName = product.name, grams = 150.0, nutrition = n)
        assertEquals(Nutrition(600.0, 30.0, 15.0, 60.0), NutritionCalculator.total(listOf(meal, meal)))
        assertFalse(NutritionCalculator.validGrams(Double.NaN))
        assertFalse(NutritionCalculator.validGrams(0.0))
        assertFalse(NutritionCalculator.validProfile(p.copy(age = 10)))
        assertFalse(NutritionCalculator.validProduct("", n))
    }
    @Test fun streakAndDeficit() {
        assertEquals(3, AchievementCalculator.bestStreak(listOf(today, today.minusDays(1), today.minusDays(2), today.minusDays(5), today)))
        val days = listOf(DaySummary(today.minusDays(2), 1800.0, 2500.0, 1800.0),
            DaySummary(today.minusDays(1), 2700.0, 2500.0, 1800.0), DaySummary(today, 10.0, 2500.0, 1800.0))
        assertEquals(500.0, AchievementCalculator.deficit(days, today), 0.001)
        val achievements = AchievementCalculator.evaluate(days, today, 1, setOf("streak14")).associateBy { it.id }
        assertTrue(achievements.getValue("first").unlocked)
        assertTrue(achievements.getValue("streak3").unlocked)
        assertTrue(achievements.getValue("streak14").unlocked)
        assertTrue(achievements.getValue("custom").unlocked)
        assertTrue(achievements.getValue("accuracy").unlocked)
        assertFalse(achievements.getValue("deficit").unlocked)
    }
    @Test fun seedCatalog() {
        assertEquals(143, SeedProducts.all.size)
        assertEquals(143, SeedProducts.all.map { it.name }.toSet().size)
        assertTrue(SeedProducts.all.all { !it.custom && NutritionCalculator.validProduct(it.name, it.nutrition) })
    }
}
