package com.example.superfit.logic

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.superfit.data.*
import java.time.LocalDate

// Один ViewModel для трёх экранов. Он связывает SQLite и Compose.
// Для маленькой локальной базы используем простые синхронные запросы.
class SuperFitViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SuperFitDatabase(application)
    var profile by mutableStateOf<Profile?>(null)
        private set
    var products by mutableStateOf(emptyList<Product>())
        private set
    var meals by mutableStateOf(emptyList<Meal>())
        private set
    var achievements by mutableStateOf(emptyList<Achievement>())
        private set
    var today by mutableStateOf(LocalDate.now())
        private set
    var target by mutableStateOf(Nutrition())
        private set
    val total: Nutrition get() = NutritionCalculator.total(meals)

    init { refresh() }

    fun refresh() {
        today = LocalDate.now()
        profile = db.profile()
        products = db.products()
        meals = db.meals(today)
        target = db.dayTarget(today)?.target ?: profile?.let(NutritionCalculator::target) ?: Nutrition()
        val unlocked = db.unlocked()
        achievements = AchievementCalculator.evaluate(db.history(), today, products.count { it.custom }, unlocked)
        achievements.filter { it.unlocked && it.id !in unlocked }.forEach { db.unlock(it.id, today) }
    }
    fun refreshIfNewDay() { if (today != LocalDate.now()) refresh() }
    fun saveProfile(p: Profile) { if (NutritionCalculator.validProfile(p)) { db.saveProfile(p); refresh() } }
    fun search(query: String): List<Product> {
        val terms = query.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return products.filter { product -> terms.all { product.name.replace('ё','е').replace('Ё','Е')
            .contains(it.replace('ё','е').replace('Ё','Е'), ignoreCase = true) } }
            .sortedBy { it.name.lowercase() }
    }
    fun saveProduct(p: Product) {
        if (p.custom && NutritionCalculator.validProduct(p.name, p.nutrition)) { db.saveProduct(p); refresh() }
    }
    fun deleteProduct(id: Long) { db.deleteProduct(id); refresh() }
    fun addMeal(type: MealType, product: Product, grams: Double) {
        if (!NutritionCalculator.validGrams(grams)) return
        refreshIfNewDay()
        val p = profile ?: return
        val dayTarget = db.dayTarget(today) ?: DayTarget(today, NutritionCalculator.expenditure(p), NutritionCalculator.target(p))
        db.addMeal(Meal(date = today, type = type, productName = product.name, grams = grams,
            nutrition = NutritionCalculator.portion(product, grams)), dayTarget)
        refresh()
    }
    fun deleteMeal(id: Long) { refreshIfNewDay(); db.deleteMeal(id, today); refresh() }
    override fun onCleared() { db.close(); super.onCleared() }
}
