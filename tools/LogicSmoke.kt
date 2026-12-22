// Самостоятельная проверка чистого Kotlin, без Android SDK и JUnit.
import com.example.superfit.data.*
import com.example.superfit.logic.*
import java.time.LocalDate
import kotlin.math.abs

fun main() {
    val p = Profile(Sex.MALE, 25, 180.0, 80.0, Activity.MEDIUM, Goal.KEEP)
    fun near(a: Double, b: Double) = check(abs(a-b) < .001) { "$a != $b" }
    near(NutritionCalculator.basal(p), 1805.0)
    near(NutritionCalculator.basal(p.copy(sex = Sex.FEMALE)), 1639.0)
    near(NutritionCalculator.expenditure(p), 2797.75)
    val t = NutritionCalculator.target(p)
    near(t.kcal, t.protein*4 + t.fat*9 + t.carbs*4)
    check(NutritionCalculator.target(p.copy(goal = Goal.LOSE)).kcal < t.kcal)
    check(NutritionCalculator.target(p.copy(goal = Goal.GAIN)).kcal > t.kcal)
    val product = Product(name = "Тест", category = "Тест", nutrition = Nutrition(200.0, 10.0, 5.0, 20.0))
    val n = NutritionCalculator.portion(product, 150.0)
    check(n == Nutrition(300.0, 15.0, 7.5, 30.0))
    val today = LocalDate.of(2026, 12, 22)
    val meal = Meal(date = today, type = MealType.LUNCH, productName = product.name, grams = 150.0, nutrition = n)
    check(NutritionCalculator.total(listOf(meal, meal)) == Nutrition(600.0, 30.0, 15.0, 60.0))
    check(!NutritionCalculator.validGrams(Double.NaN) && !NutritionCalculator.validGrams(0.0))
    check(!NutritionCalculator.validProfile(p.copy(age = 10)))
    check(!NutritionCalculator.validProduct("", n))
    check(SeedProducts.all.size == 143 && SeedProducts.all.map { it.name }.toSet().size == 143)
    val invalid = SeedProducts.all.filterNot { NutritionCalculator.validProduct(it.name, it.nutrition) }
    check(invalid.isEmpty()) { "Invalid seed products: $invalid" }
    val days = listOf(DaySummary(today.minusDays(2), 1800.0, 2500.0, 1800.0),
        DaySummary(today.minusDays(1), 2700.0, 2500.0, 1800.0), DaySummary(today, 10.0, 2500.0, 1800.0))
    near(AchievementCalculator.deficit(days, today), 500.0)
    check(AchievementCalculator.bestStreak(listOf(today, today.minusDays(1), today.minusDays(2), today.minusDays(5), today)) == 3)
    val a = AchievementCalculator.evaluate(days, today, 1, setOf("streak14")).associateBy { it.id }
    for (id in listOf("first", "streak3", "streak14", "custom", "accuracy")) check(a.getValue(id).unlocked)
    check(!a.getValue("deficit").unlocked)
    val enough = List(11) { DaySummary(today.minusDays((it+1).toLong()), 1800.0, 2500.0, 1800.0) }
    check(AchievementCalculator.evaluate(enough, today, 0, emptySet()).first { it.id == "deficit" }.unlocked)
    check(!AchievementCalculator.evaluate(listOf(DaySummary(today, 1800.0, 2500.0, 1800.0)), today, 0, emptySet()).first { it.id == "accuracy" }.unlocked)
    println("OK: формулы, КБЖУ, порции, валидация, 143 продукта, серии, дефицит и достижения")
}
