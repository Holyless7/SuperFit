package com.example.superfit.data

import java.time.LocalDate

// Все значения КБЖУ храним как Double, чтобы не терять дробные граммы.
data class Nutrition(val kcal: Double = 0.0, val protein: Double = 0.0,
                     val fat: Double = 0.0, val carbs: Double = 0.0) {
    operator fun plus(other: Nutrition) = Nutrition(kcal + other.kcal,
        protein + other.protein, fat + other.fat, carbs + other.carbs)
    operator fun times(factor: Double) = Nutrition(kcal * factor, protein * factor,
        fat * factor, carbs * factor)
}

data class Product(val id: Long = 0, val name: String, val category: String,
                   val nutrition: Nutrition, val custom: Boolean = false)

enum class Sex(val label: String) { FEMALE("Женский"), MALE("Мужской") }
enum class Activity(val label: String, val factor: Double) {
    LOW("Мало движения", 1.2), LIGHT("Лёгкая (1–3 раза в неделю)", 1.375),
    MEDIUM("Средняя (3–5 раз в неделю)", 1.55), HIGH("Высокая (6–7 раз в неделю)", 1.725),
    VERY_HIGH("Очень высокая", 1.9)
}
enum class Goal(val label: String) { LOSE("Похудение"), KEEP("Поддержание"), GAIN("Набор") }
enum class MealType(val label: String) {
    BREAKFAST("Завтрак"), LUNCH("Обед"), DINNER("Ужин"), SNACK("Перекус")
}
data class Profile(val sex: Sex, val age: Int, val height: Double, val weight: Double,
                   val activity: Activity, val goal: Goal)

// Запись содержит копию названия и КБЖУ порции: изменение продукта не меняет историю.
data class Meal(val id: Long = 0, val date: LocalDate, val type: MealType,
                val productName: String, val grams: Double, val nutrition: Nutrition)

data class DayTarget(val date: LocalDate, val expenditure: Double, val target: Nutrition)
data class DaySummary(val date: LocalDate, val eaten: Double, val expenditure: Double,
                      val target: Double)
data class Achievement(val id: String, val name: String, val description: String,
                       val current: Double, val required: Double, val unlocked: Boolean = false) {
    val progress: Float get() = if (unlocked) 1f else (current / required).coerceIn(0.0, 1.0).toFloat()
}
