package com.example.superfit.logic

import com.example.superfit.data.*

// Обычный Kotlin: этот файл не зависит от Android и легко тестируется.
object NutritionCalculator {
    fun validProfile(p: Profile): Boolean = p.age in 18..100 &&
        p.height.isFinite() && p.height in 100.0..250.0 &&
        p.weight.isFinite() && p.weight in 30.0..350.0

    // Миффлин — Сан-Жеор: основной обмен (BMR), затем суточный расход (TDEE).
    fun basal(p: Profile): Double = 10 * p.weight + 6.25 * p.height - 5 * p.age +
        if (p.sex == Sex.MALE) 5 else -161

    fun expenditure(p: Profile): Double = basal(p) * p.activity.factor

    // Условное распределение энергии для MVP: 25% белки, 30% жиры, 45% углеводы.
    // 1 г белка/углеводов = 4 ккал, 1 г жира = 9 ккал.
    fun target(p: Profile): Nutrition {
        val tdee = expenditure(p)
        val kcal = when (p.goal) {
            Goal.LOSE -> maxOf(tdee * 0.85, minOf(tdee, maxOf(1500.0, basal(p))))
            Goal.KEEP -> tdee
            Goal.GAIN -> tdee * 1.10
        }
        return Nutrition(kcal, kcal * .25 / 4, kcal * .30 / 9, kcal * .45 / 4)
    }

    fun portion(product: Product, grams: Double): Nutrition = product.nutrition * (grams / 100.0)

    fun total(meals: List<Meal>): Nutrition = meals.fold(Nutrition()) { sum, meal -> sum + meal.nutrition }

    fun validProduct(name: String, n: Nutrition): Boolean = name.isNotBlank() && name.length <= 100 &&
        n.kcal.isFinite() && n.kcal in 0.0..900.0 &&
        listOf(n.protein, n.fat, n.carbs).all { it.isFinite() && it in 0.0..100.0 } &&
        n.protein + n.fat + n.carbs <= 100.1

    fun validGrams(grams: Double): Boolean = grams.isFinite() && grams in 1.0..5000.0
}
