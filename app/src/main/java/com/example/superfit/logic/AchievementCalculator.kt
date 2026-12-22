package com.example.superfit.logic

import com.example.superfit.data.*
import java.time.LocalDate

object AchievementCalculator {
    // Серия — последовательные календарные дни с хотя бы одной записью о еде.
    // Берём максимальную серию за всю историю; пустой день разрывает цепочку.
    fun bestStreak(dates: List<LocalDate>): Int {
        var best = 0
        var current = 0
        var previous: LocalDate? = null
        for (date in dates.distinct().sorted()) {
            current = if (previous?.plusDays(1) == date) current + 1 else 1
            best = maxOf(best, current)
            previous = date
        }
        return best
    }

    // Сегодня ещё не закончилось, а пустые дни не считаются дефицитом.
    // Излишек энергии уменьшает общий накопленный дефицит.
    fun deficit(days: List<DaySummary>, today: LocalDate): Double = days
        .filter { it.date < today }.sumOf { it.expenditure - it.eaten }.coerceAtLeast(0.0)

    fun evaluate(days: List<DaySummary>, today: LocalDate, customCount: Int,
                 unlockedIds: Set<String>): List<Achievement> {
        val logged = days.filter { it.date <= today }
        val streak = bestStreak(logged.map { it.date }).toDouble()
        val accurate = logged.any { it.date < today && it.target > 0 &&
            kotlin.math.abs(it.eaten - it.target) <= it.target * .10 }
        val items = listOf(
            Achievement("first", "Первый шаг", "Добавить первый приём пищи", logged.size.toDouble(), 1.0),
            Achievement("streak3", "Стабильность · 3 дня", "Вести дневник 3 дня подряд", streak, 3.0),
            Achievement("streak7", "Стабильность · 7 дней", "Вести дневник 7 дней подряд", streak, 7.0),
            Achievement("streak14", "Стабильность · 14 дней", "Вести дневник 14 дней подряд", streak, 14.0),
            Achievement("deficit", "Первый килограмм", "Накопить расчётный дефицит 7 700 ккал за прошедшие дни", deficit(logged, today), 7700.0),
            Achievement("custom", "Свой рацион", "Создать собственный продукт", customCount.toDouble(), 1.0),
            Achievement("accuracy", "Точность", "Завершить день в пределах ±10% от цели", if (accurate) 1.0 else 0.0, 1.0)
        )
        return items.map { it.copy(unlocked = it.id in unlockedIds || it.current >= it.required) }
    }
}
