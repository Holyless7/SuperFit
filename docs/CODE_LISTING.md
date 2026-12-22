# SuperFit 1.1 — полный листинг кода

Учебный проект Android: Kotlin, Jetpack Compose, SQLite. В листинге 38 файлов. Содержимое исходников приведено полностью, без сокращений. Пути указаны относительно корня репозитория. Бинарные файлы и локальные настройки не включены.

## Содержание

- [1. База данных (участник №1)](#section-1)
- [2. Логика (участник №2)](#section-2)
- [3. Интерфейс (участник №3)](#section-3)
- [4. Манифест и Android-ресурсы](#section-4)
- [5. Конфигурация и скрипты сборки](#section-5)
- [6. Тесты](#section-6)

<a id="section-1"></a>
## 1. База данных (участник №1)

### `app/src/main/java/com/example/superfit/data/Models.kt`

```kotlin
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
```

### `app/src/main/java/com/example/superfit/data/SeedProducts.kt`

```kotlin
package com.example.superfit.data

// Учебные усреднённые значения на 100 г, не данные конкретной марки.
// Формат каждой строки: название|ккал|белки|жиры|углеводы.
object SeedProducts {
    private fun group(category: String, rows: String): List<Product> = rows.trim().lines().map { line ->
        val v = line.split('|')
        Product(name = v[0], category = category,
            nutrition = Nutrition(v[1].toDouble(), v[2].toDouble(), v[3].toDouble(), v[4].toDouble()))
    }

    val all = group("Яйца и молочные", """
Яйцо куриное|143|12.6|9.5|0.7
Яичный белок|52|10.9|0.2|0.7
Яичный желток|322|15.9|26.5|3.6
Молоко 1.5%|44|3|1.5|4.7
Молоко 2.5%|52|3|2.5|4.7
Молоко 3.2%|59|3|3.2|4.7
Творог 0%|80|16|0.5|3
Творог 2%|103|18|2|3
Творог 5%|121|17|5|3
Творог 9%|159|16|9|3
Кефир 1%|40|3|1|4
Кефир 2.5%|53|3|2.5|4
Ряженка 4%|67|2.8|4|4.2
Сметана 15%|160|2.6|15|3
Сметана 20%|206|2.5|20|3.4
Йогурт греческий 2%|73|9|2|4
Йогурт натуральный|63|4|3|5
Сыр гауда|356|25|27|2.2
Сыр моцарелла|280|28|17|3
Сыр фета|265|14|21|4
Сыр пармезан|431|38|29|4
Сливки 10%|118|3|10|4
""") + group("Мясо и птица", """
Куриная грудка сырая|120|23|2.6|0
Куриная грудка варёная|165|31|3.6|0
Куриное бедро без кожи сырое|145|19|8|0
Куриная голень сырая|161|18|9|0
Куриное филе запечённое|165|31|3.6|0
Индейка грудка сырая|114|24|1.5|0
Индейка бедро сырое|144|19|7|0
Говядина постная сырая|137|21|5|0
Говядина тушёная|220|27|12|0
Свинина вырезка сырая|120|21|3.5|0
Свинина шея сырая|263|16|22|0
Фарш говяжий 15% сырой|215|19|15|0
Фарш куриный сырой|143|17|8|0
Фарш индейки сырой|150|19|8|0
Печень куриная сырая|119|17|5|0.7
Ветчина|145|20|7|1
Кролик сырой|136|20|5.6|0
""") + group("Рыба и морепродукты", """
Лосось сырой|208|20|13|0
Лосось запечённый|206|22|12|0
Тунец сырой|109|24|0.5|0
Тунец в собственном соку|116|26|1|0
Треска сырая|82|18|0.7|0
Креветки варёные|99|24|0.3|0.2
Скумбрия сырая|205|19|14|0
Минтай сырой|72|16|0.9|0
Хек сырой|86|17|2.2|0
Форель сырая|148|21|6.6|0
Сельдь сырая|158|18|9|0
Кальмар сырой|92|16|1.4|3.1
Мидии варёные|172|24|4.5|7
Сардины в масле|208|25|11|0
""") + group("Крупы, хлеб и бобовые", """
Гречка сухая|343|13.3|3.4|71.5
Гречка варёная|92|3.4|0.6|20
Рис белый сухой|365|7|0.7|80
Рис белый варёный|130|2.7|0.3|28
Рис бурый сухой|370|7.5|2.7|77
Рис бурый варёный|123|2.7|1|26
Овсяные хлопья сухие|379|13|6.5|68
Овсянка на воде|71|2.5|1.5|12
Макароны сухие|350|12|1.5|72
Макароны варёные|157|5.8|0.9|31
Булгур сухой|342|12|1.3|76
Булгур варёный|83|3|0.2|19
Перловка сухая|352|9.9|1.2|78
Пшено сухое|378|11|4.2|73
Киноа сухая|368|14|6|64
Хлеб белый|266|9|3.3|49
Хлеб цельнозерновой|247|13|3.4|41
Хлеб ржаной|259|8.5|3.3|48
Лаваш тонкий|275|9|1.2|56
Хлебцы рисовые|387|8|3|81
Чечевица варёная|116|9|0.4|20
Нут варёный|164|9|2.6|27
Фасоль варёная|127|8.7|0.5|23
""") + group("Овощи и зелень", """
Картофель сырой|77|2|0.1|17
Картофель варёный|87|1.9|0.1|20
Морковь|41|0.9|0.2|9.6
Огурец|15|0.7|0.1|3.6
Помидор|18|0.9|0.2|3.9
Брокколи|34|2.8|0.4|6.6
Капуста белокочанная|25|1.3|0.1|5.8
Капуста цветная|25|1.9|0.3|5
Лук репчатый|40|1.1|0.1|9.3
Перец болгарский|31|1|0.3|6
Кабачок|17|1.2|0.3|3.1
Баклажан|25|1|0.2|6
Свёкла|43|1.6|0.2|10
Тыква|26|1|0.1|6.5
Шпинат|23|2.9|0.4|3.6
Салат листовой|15|1.4|0.2|2.9
Петрушка|36|3|0.8|6.3
Укроп|43|3.5|1.1|7
Чеснок|149|6.4|0.5|33
Шампиньоны|22|3.1|0.3|3.3
Горошек зелёный|81|5.4|0.4|14
Кукуруза варёная|96|3.4|1.5|21
""") + group("Фрукты и ягоды", """
Яблоко|52|0.3|0.2|14
Банан|89|1.1|0.3|23
Апельсин|47|0.9|0.1|12
Мандарин|53|0.8|0.3|13
Груша|57|0.4|0.1|15
Киви|61|1.1|0.5|15
Клубника|32|0.7|0.3|7.7
Малина|52|1.2|0.7|12
Черника|57|0.7|0.3|14
Виноград|69|0.7|0.2|18
Авокадо|160|2|14.7|8.5
Персик|39|0.9|0.3|9.5
Слива|46|0.7|0.3|11
Ананас|50|0.5|0.1|13
Манго|60|0.8|0.4|15
Арбуз|30|0.6|0.2|7.6
Дыня|34|0.8|0.2|8
""") + group("Орехи, масла и сладости", """
Грецкий орех|654|15|65|14
Миндаль|579|21|50|22
Арахис|567|26|49|16
Фундук|628|15|61|17
Кешью|553|18|44|30
Арахисовая паста|588|25|50|20
Семена тыквенные|559|30|49|11
Масло оливковое|884|0|100|0
Масло подсолнечное|884|0|100|0
Масло сливочное 82.5%|748|0.5|82.5|0.8
Мёд|304|0.3|0|82
Шоколад тёмный|598|7.8|43|46
Шоколад молочный|535|7.7|30|59
Протеиновый батончик (пример)|360|30|12|35
Сахар|400|0|0|100
Изюм|299|3.1|0.5|79
""") + group("Готовые блюда", """
Пельмени варёные|240|11|13|20
Вареники с картофелем|180|5|4|31
Борщ|55|3|2.5|5
Омлет|154|10|12|2
Сырники|230|13|11|20
Куриный суп|45|4|2|3
Винегрет|100|2|6|10
Салат овощной без масла|28|1|0.3|5
Картофельное пюре|110|2|4|17
Котлета куриная|190|18|10|7
Блины|220|6|10|27
Плов с курицей|175|9|7|19
""")
}
```

### `app/src/main/java/com/example/superfit/data/SuperFitDatabase.kt`

```kotlin
package com.example.superfit.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate

// SQLiteOpenHelper создаёт локальный файл superfit.db при первом обращении.
// Для маленького MVP запросы собраны в одном классе (аналог DAO).
class SuperFitDatabase(context: Context) : SQLiteOpenHelper(context, "superfit.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE products (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, category TEXT NOT NULL, kcal REAL NOT NULL, protein REAL NOT NULL, fat REAL NOT NULL, carbs REAL NOT NULL, custom INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE profile (id INTEGER PRIMARY KEY CHECK(id=1), sex TEXT NOT NULL, age INTEGER NOT NULL, height REAL NOT NULL, weight REAL NOT NULL, activity TEXT NOT NULL, goal TEXT NOT NULL)")
        db.execSQL("CREATE TABLE meals (id INTEGER PRIMARY KEY AUTOINCREMENT, day TEXT NOT NULL, type TEXT NOT NULL, name TEXT NOT NULL, grams REAL NOT NULL, kcal REAL NOT NULL, protein REAL NOT NULL, fat REAL NOT NULL, carbs REAL NOT NULL)")
        db.execSQL("CREATE INDEX meals_day ON meals(day)")
        db.execSQL("CREATE TABLE day_targets (day TEXT PRIMARY KEY, expenditure REAL NOT NULL, kcal REAL NOT NULL, protein REAL NOT NULL, fat REAL NOT NULL, carbs REAL NOT NULL)")
        db.execSQL("CREATE TABLE achievements (id TEXT PRIMARY KEY, unlocked_on TEXT NOT NULL)")
        // onCreate вызывается только один раз; встроенные продукты не дублируются.
        SeedProducts.all.forEach { db.insertOrThrow("products", null, productValues(it)) }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // В версии 1 миграций нет. При изменении схемы добавить ALTER TABLE.
        error("Не предусмотрена миграция $oldVersion → $newVersion")
    }

    private fun ContentValues.putNutrition(n: Nutrition) {
        put("kcal", n.kcal); put("protein", n.protein); put("fat", n.fat); put("carbs", n.carbs)
    }
    private fun Cursor.str(key: String) = getString(getColumnIndexOrThrow(key))
    private fun Cursor.num(key: String) = getDouble(getColumnIndexOrThrow(key))
    private fun Cursor.long(key: String) = getLong(getColumnIndexOrThrow(key))
    private fun Cursor.nutrition() = Nutrition(num("kcal"), num("protein"), num("fat"), num("carbs"))

    // use автоматически закрывает курсор после чтения результата запроса.
    private fun <T> query(sql: String, args: Array<String> = emptyArray(), read: Cursor.() -> T): List<T> =
        readableDatabase.rawQuery(sql, args).use { c ->
            buildList { while (c.moveToNext()) add(c.read()) }
        }

    private fun productValues(p: Product) = ContentValues().apply {
        put("name", p.name); put("category", p.category); putNutrition(p.nutrition)
        put("custom", if (p.custom) 1 else 0)
    }
    fun products(): List<Product> = query("SELECT * FROM products ORDER BY name") {
        Product(long("id"), str("name"), str("category"), nutrition(), long("custom") == 1L)
    }
    fun saveProduct(p: Product) {
        require(p.custom)
        if (p.id == 0L) writableDatabase.insertOrThrow("products", null, productValues(p))
        else writableDatabase.update("products", productValues(p), "id=? AND custom=1", arrayOf(p.id.toString()))
    }
    fun deleteProduct(id: Long) {
        writableDatabase.delete("products", "id=? AND custom=1", arrayOf(id.toString()))
    }
    fun profile(): Profile? = query("SELECT * FROM profile WHERE id=1") {
        Profile(Sex.valueOf(str("sex")), long("age").toInt(), num("height"), num("weight"),
            Activity.valueOf(str("activity")), Goal.valueOf(str("goal")))
    }.firstOrNull()
    fun saveProfile(p: Profile) {
        writableDatabase.insertWithOnConflict("profile", null, ContentValues().apply {
            put("id", 1); put("sex", p.sex.name); put("age", p.age); put("height", p.height)
            put("weight", p.weight); put("activity", p.activity.name); put("goal", p.goal.name)
        }, SQLiteDatabase.CONFLICT_REPLACE)
    }
    fun meals(day: LocalDate): List<Meal> = query("SELECT * FROM meals WHERE day=? ORDER BY id", arrayOf(day.toString())) {
        Meal(long("id"), LocalDate.parse(str("day")), MealType.valueOf(str("type")), str("name"), num("grams"), nutrition())
    }
    fun dayTarget(day: LocalDate): DayTarget? = query("SELECT * FROM day_targets WHERE day=?", arrayOf(day.toString())) {
        DayTarget(LocalDate.parse(str("day")), num("expenditure"), nutrition())
    }.firstOrNull()

    // Цель фиксируем при первой записи дня, чтобы изменение профиля не переписало историю.
    // Транзакция гарантирует, что запись еды и цель сохранятся вместе.
    fun addMeal(meal: Meal, target: DayTarget) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.insertWithOnConflict("day_targets", null, ContentValues().apply {
                put("day", target.date.toString()); put("expenditure", target.expenditure); putNutrition(target.target)
            }, SQLiteDatabase.CONFLICT_IGNORE)
            db.insertOrThrow("meals", null, ContentValues().apply {
                put("day", meal.date.toString()); put("type", meal.type.name); put("name", meal.productName)
                put("grams", meal.grams); putNutrition(meal.nutrition)
            })
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }
    fun deleteMeal(id: Long, day: LocalDate) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("meals", "id=? AND day=?", arrayOf(id.toString(), day.toString()))
            db.execSQL("DELETE FROM day_targets WHERE day=? AND NOT EXISTS (SELECT 1 FROM meals WHERE day=?)", arrayOf(day.toString(), day.toString()))
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
    }
    // INNER JOIN исключает дни без записей: они не дают фиктивный дефицит.
    fun history(): List<DaySummary> = query("""
        SELECT m.day, SUM(m.kcal) AS eaten, d.expenditure, d.kcal AS target
        FROM meals m JOIN day_targets d ON m.day=d.day
        GROUP BY m.day, d.expenditure, d.kcal ORDER BY m.day
    """.trimIndent()) { DaySummary(LocalDate.parse(str("day")), num("eaten"), num("expenditure"), num("target")) }
    fun unlocked(): Set<String> = query("SELECT id FROM achievements") { str("id") }.toSet()
    fun unlock(id: String, day: LocalDate) {
        writableDatabase.insertWithOnConflict("achievements", null, ContentValues().apply {
            put("id", id); put("unlocked_on", day.toString())
        }, SQLiteDatabase.CONFLICT_IGNORE)
    }
}
```

<a id="section-2"></a>
## 2. Логика (участник №2)

### `app/src/main/java/com/example/superfit/logic/AchievementCalculator.kt`

```kotlin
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
```

### `app/src/main/java/com/example/superfit/logic/NutritionCalculator.kt`

```kotlin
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
```

### `app/src/main/java/com/example/superfit/logic/SuperFitViewModel.kt`

```kotlin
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
```

<a id="section-3"></a>
## 3. Интерфейс (участник №3)

### `app/src/main/java/com/example/superfit/MainActivity.kt`

```kotlin
package com.example.superfit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.superfit.logic.SuperFitViewModel
import com.example.superfit.ui.SuperFitApp
import com.example.superfit.ui.SuperFitTheme

// Единственная Activity: переключение экранов выполняет Compose.
class MainActivity : ComponentActivity() {
    private lateinit var model: SuperFitViewModel
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        model = ViewModelProvider(this)[SuperFitViewModel::class.java]
        setContent { SuperFitTheme { SuperFitApp(model) } }
    }
    override fun onResume() {
        super.onResume()
        if (::model.isInitialized) model.refreshIfNewDay()
    }
}
```

### `app/src/main/java/com/example/superfit/ui/AchievementsScreen.kt`

```kotlin
package com.example.superfit.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.example.superfit.R
import androidx.compose.ui.unit.dp
import com.example.superfit.data.Achievement
import com.example.superfit.logic.SuperFitViewModel

@Composable
fun AchievementsScreen(model: SuperFitViewModel) {
    val all = model.achievements
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle("Достижения", "Маленькие шаги к большой цели.") }
        item {
            FitCard {
                Text("${all.count { it.unlocked }} / ${all.size}", color = Mint,
                    style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                Text("Наград открыто", color = Muted)
            }
        }
        items(all, key = { it.id }) { achievement -> AchievementCard(achievement) }
        item { Text("Дефицит — приблизительная энергетическая оценка, а не измерение потери веса. " +
            "Для дефицита и точности учитываются только завершённые дни с записями. Не пропускай приёмы пищи ради наград.",
            color = Muted, style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun AchievementCard(a: Achievement) {
    val progress by animateFloatAsState(a.progress, label = "achievement")
    val color = if (a.unlocked) Mint else Muted
    // Иконка зависит от типа достижения, а не от его позиции в списке.
    val symbol = when (a.id) {
        "first" -> R.drawable.ic_flag
        "streak3", "streak7", "streak14" -> R.drawable.ic_flame
        "deficit" -> R.drawable.ic_bolt
        "custom" -> R.drawable.ic_apple
        "accuracy" -> R.drawable.ic_target
        else -> R.drawable.ic_trophy
    }
    FitCard(if (a.unlocked) Modifier.border(1.dp, Mint.copy(alpha = .5f), RoundedCornerShape(22.dp)) else Modifier) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(44.dp).background(color.copy(alpha = .13f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(symbol), contentDescription = null, tint = color, modifier = Modifier.size(26.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(a.name, modifier = Modifier.weight(1f, fill = false), fontWeight = FontWeight.Bold, color = color)
                    if (a.unlocked) Icon(Icons.Default.Check, "Выполнено", tint = Mint, modifier = Modifier.size(16.dp))
                }
                Text(a.description, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
        }
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = color, trackColor = Track)
        Text(if (a.unlocked) "Выполнено" else "${whole(a.current.coerceAtMost(a.required))} / ${whole(a.required)}" +
            if (a.id == "deficit") " ккал" else "", color = color, style = MaterialTheme.typography.labelMedium)
    }
}
```

### `app/src/main/java/com/example/superfit/ui/Components.kt`

```kotlin
package com.example.superfit.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.superfit.data.Nutrition
import java.util.Locale
import kotlin.math.roundToInt

fun whole(value: Double) = value.roundToInt().toString()
fun decimal(value: Double) = String.format(Locale.US, "%.1f", value).removeSuffix(".0")
fun parseNumber(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()
    ?.takeIf { it.isFinite() }

@Composable
fun SectionTitle(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = TextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun FitCard(modifier: Modifier = Modifier, compact: Boolean = false,
            content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Panel.copy(alpha = .94f), contentColor = TextPrimary)) {
        // На главном экране компактная карточка оставляет больше места дневнику.
        Column(Modifier.padding(if (compact) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp), content = content)
    }
}

@Composable
fun NumberField(value: String, onChange: (String) -> Unit, label: String, modifier: Modifier = Modifier,
                integer: Boolean = false) {
    OutlinedTextField(value, onChange, modifier = modifier, label = { Text(label) },
        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = if (integer) KeyboardType.Number else KeyboardType.Decimal),
        shape = RoundedCornerShape(14.dp))
}

@Composable
fun <T> ChoiceField(label: String, options: List<T>, selected: T, title: (T) -> String,
                    onSelect: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = Muted, style = MaterialTheme.typography.labelLarge)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)) {
                Text(title(selected), Modifier.weight(1f), textAlign = TextAlign.Start)
                Text("⌄")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option -> DropdownMenuItem(text = { Text(title(option)) }, onClick = {
                    onSelect(option); expanded = false
                }) }
            }
        }
    }
}

@Composable
fun NutritionLine(n: Nutrition) {
    Text("${whole(n.kcal)} ккал  ·  Б ${decimal(n.protein)}  ·  Ж ${decimal(n.fat)}  ·  У ${decimal(n.carbs)}",
        style = MaterialTheme.typography.bodySmall, color = Muted)
}

// Canvas рисует серое кольцо и цветную дугу; animateFloatAsState плавно меняет длину.
@Composable
fun ProgressRing(current: Double, goal: Double, label: String, unit: String, color: Color,
                 modifier: Modifier = Modifier, large: Boolean = false) {
    val fraction = if (goal > 0) (current / goal).coerceIn(0.0, 1.0).toFloat() else 0f
    val progress by animateFloatAsState(fraction, animationSpec = tween(650), label = "ring")
    Box(modifier.aspectRatio(1f).semantics {
        contentDescription = "$label: ${whole(current)} из ${whole(goal)} $unit"
    }, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = (if (large) 10.dp else 6.dp).toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val start = Offset(inset, inset)
            drawArc(Track, -90f, 360f, false, start, arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            if (progress > 0f) drawArc(color, -90f, progress * 360f, false, start, arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = Muted, style = if (large) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.labelSmall)
            Text(whole(current), color = if (large) TextPrimary else color, fontWeight = FontWeight.Bold,
                style = if (large) MaterialTheme.typography.displaySmall else MaterialTheme.typography.titleMedium)
            Text("из ${whole(goal)} $unit", color = Muted,
                style = if (large) MaterialTheme.typography.bodySmall else MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun ConfirmDelete(title: String, message: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, containerColor = Panel,
        titleContentColor = TextPrimary, textContentColor = Muted,
        title = { Text(title) }, text = { Text(message) },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Удалить", color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } })
}
```

### `app/src/main/java/com/example/superfit/ui/MealSheet.kt`

```kotlin
package com.example.superfit.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.superfit.data.*
import com.example.superfit.logic.*

// Одна шторка: категория → поиск → выбор продукта → масса и предпросмотр порции.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MealSheet(model: SuperFitViewModel, onDismiss: () -> Unit) {
    var type by remember { mutableStateOf(MealType.BREAKFAST) }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Product?>(null) }
    var grams by remember { mutableStateOf("100") }
    val amount = parseNumber(grams)
    val valid = amount != null && NutritionCalculator.validGrams(amount)
    val results = model.search(query)
    ModalBottomSheet(onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Sheet, contentColor = TextPrimary, tonalElevation = 0.dp) {
        // LazyColumn позволяет прокручивать всю форму при появлении клавиатуры.
        LazyColumn(Modifier.fillMaxWidth().imePadding(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { SectionTitle("Добавить еду", "Выбери продукт и вес порции.") }
            item { ChoiceField("Приём пищи", MealType.entries, type, { it.label }) { type = it } }
            item {
                OutlinedTextField(query, { query = it; selected = null }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("Поиск продукта") }, leadingIcon = { Icon(Icons.Default.Search, null, tint = Muted) },
                    shape = RoundedCornerShape(14.dp), singleLine = true)
            }
            if (selected == null) {
                item { Text("Найдено: ${results.size}", color = Muted, style = MaterialTheme.typography.labelMedium) }
                if (results.isEmpty()) item { Text("Ничего не найдено. Создай продукт в разделе «Мои продукты».", color = Muted) }
                items(results, key = { it.id }) { p ->
                    FitCard(Modifier.clickable { selected = p; grams = "100" }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(p.name, fontWeight = FontWeight.SemiBold)
                                NutritionLine(p.nutrition)
                                Text(if (p.custom) "Мой продукт · на 100 г" else "${p.category} · на 100 г",
                                    color = Muted, style = MaterialTheme.typography.labelSmall)
                            }
                            Text("+", color = Mint, style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                }
            }
            item {
                AnimatedVisibility(visible = selected != null) {
                    selected?.let { p ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            FitCard {
                                Text(p.name, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { selected = null }) { Text("Выбрать другой продукт") }
                                NumberField(grams, { grams = it }, "Вес порции, г", Modifier.fillMaxWidth())
                                if (amount != null && NutritionCalculator.validGrams(amount)) {
                                    val portion = NutritionCalculator.portion(p, amount)
                                    Text("В этой порции", color = Mint, fontWeight = FontWeight.SemiBold)
                                    NutritionLine(portion)
                                } else Text("Введите вес от 1 до 5000 г.", color = Muted)
                            }
                            Button(onClick = { if (amount != null) { model.addMeal(type, p, amount); onDismiss() } },
                                enabled = valid, modifier = Modifier.fillMaxWidth().height(54.dp)) { Text("Добавить в дневник") }
                        }
                    }
                }
            }
        }
    }
}
```

### `app/src/main/java/com/example/superfit/ui/ProductsScreen.kt`

```kotlin
package com.example.superfit.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.superfit.data.*
import com.example.superfit.logic.*

@Composable
fun ProductsScreen(model: SuperFitViewModel) {
    var editing by remember { mutableStateOf<Product?>(null) }
    var deleting by remember { mutableStateOf<Product?>(null) }
    val products = model.products.filter { it.custom }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { SectionTitle("Мои продукты", "Личный каталог · ${products.size} шт.") }
        item {
            Button(onClick = { editing = Product(name = "", category = "Мои продукты", nutrition = Nutrition(), custom = true) },
                modifier = Modifier.fillMaxWidth().height(54.dp)) {
                Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Добавить продукт")
            }
        }
        if (products.isEmpty()) item {
            FitCard {
                Text("Здесь пока пусто", fontWeight = FontWeight.SemiBold)
                Text("Создай продукт по этикетке. Он сразу появится в общем поиске дневника.", color = Muted)
            }
        }
        items(products, key = { it.id }) { p ->
            FitCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(p.name, fontWeight = FontWeight.SemiBold)
                        NutritionLine(p.nutrition)
                        Text("на 100 г", color = Muted, style = MaterialTheme.typography.labelSmall)
                    }
                    IconButton(onClick = { editing = p }) { Icon(Icons.Default.Edit, "Редактировать", tint = Mint) }
                    IconButton(onClick = { deleting = p }) { Icon(Icons.Default.Delete, "Удалить", tint = Muted) }
                }
            }
        }
    }
    editing?.let { p -> ProductSheet(p, onDismiss = { editing = null }, onSave = { model.saveProduct(it); editing = null }) }
    deleting?.let { p -> ConfirmDelete("Удалить продукт?", "${p.name}. Старые записи дневника останутся.",
        { deleting = null }, { model.deleteProduct(p.id); deleting = null }) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductSheet(product: Product, onDismiss: () -> Unit, onSave: (Product) -> Unit) {
    var name by remember { mutableStateOf(product.name) }
    var kcal by remember { mutableStateOf(if (product.id == 0L) "" else product.nutrition.kcal.toString()) }
    var protein by remember { mutableStateOf(if (product.id == 0L) "" else product.nutrition.protein.toString()) }
    var fat by remember { mutableStateOf(if (product.id == 0L) "" else product.nutrition.fat.toString()) }
    var carbs by remember { mutableStateOf(if (product.id == 0L) "" else product.nutrition.carbs.toString()) }
    val n = Nutrition(parseNumber(kcal) ?: -1.0, parseNumber(protein) ?: -1.0,
        parseNumber(fat) ?: -1.0, parseNumber(carbs) ?: -1.0)
    val valid = NutritionCalculator.validProduct(name.trim(), n)
    ModalBottomSheet(onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Sheet, contentColor = TextPrimary, tonalElevation = 0.dp) {
        Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(if (product.id == 0L) "Новый продукт" else "Редактирование", "Укажи значения на 100 граммов.")
            OutlinedTextField(name, { name = it }, label = { Text("Название") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp))
            NumberField(kcal, { kcal = it }, "Калории, ккал", Modifier.fillMaxWidth())
            NumberField(protein, { protein = it }, "Белки, г", Modifier.fillMaxWidth())
            NumberField(fat, { fat = it }, "Жиры, г", Modifier.fillMaxWidth())
            NumberField(carbs, { carbs = it }, "Углеводы, г", Modifier.fillMaxWidth())
            if (!valid) Text("Заполни все поля. Ккал: 0–900, БЖУ: 0–100 г, сумма БЖУ не более 100 г.", color = Muted,
                style = MaterialTheme.typography.bodySmall)
            Button(onClick = { onSave(product.copy(name = name.trim(), nutrition = n)) }, enabled = valid,
                modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Сохранить продукт") }
        }
    }
}
```

### `app/src/main/java/com/example/superfit/ui/ProfileScreen.kt`

```kotlin
package com.example.superfit.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.superfit.data.*
import com.example.superfit.logic.NutritionCalculator

@Composable
fun ProfileScreen(profile: Profile?, onSave: (Profile) -> Unit, onCancel: (() -> Unit)?) {
    var sex by rememberSaveable { mutableStateOf(profile?.sex ?: Sex.FEMALE) }
    var age by rememberSaveable { mutableStateOf(profile?.age?.toString() ?: "") }
    var height by rememberSaveable { mutableStateOf(profile?.height?.let(::decimal) ?: "") }
    var weight by rememberSaveable { mutableStateOf(profile?.weight?.let(::decimal) ?: "") }
    var activity by rememberSaveable { mutableStateOf(profile?.activity ?: Activity.LOW) }
    var goal by rememberSaveable { mutableStateOf(profile?.goal ?: Goal.KEEP) }
    val candidate = Profile(sex, age.toIntOrNull() ?: 0, parseNumber(height) ?: 0.0,
        parseNumber(weight) ?: 0.0, activity, goal)
    val valid = NutritionCalculator.validProfile(candidate)
    Column(Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("SuperFit", color = Mint, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        SectionTitle(if (profile == null) "Начнём с тебя" else "Твой профиль",
            "Заполни параметры, чтобы рассчитать дневную норму КБЖУ.")
        FitCard {
            ChoiceField("Пол для расчёта нормы", Sex.entries, sex, { it.label }) { sex = it }
            NumberField(age, { age = it }, "Возраст, лет (18–100)", Modifier.fillMaxWidth(), integer = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField(height, { height = it }, "Рост, см", Modifier.weight(1f))
                NumberField(weight, { weight = it }, "Вес, кг", Modifier.weight(1f))
            }
            ChoiceField("Активность", Activity.entries, activity, { it.label }) { activity = it }
            ChoiceField("Цель", Goal.entries, goal, { it.label }) { goal = it }
        }
        if (valid) {
            FitCard {
                Text("Твоя расчётная норма", color = Mint, fontWeight = FontWeight.SemiBold)
                NutritionLine(NutritionCalculator.target(candidate))
            }
        } else Text("Допустимые значения: 18–100 лет, 100–250 см, 30–350 кг.", color = Muted,
            style = MaterialTheme.typography.bodySmall)
        Text("Оценка для взрослых, не медицинская рекомендация. Нормы индивидуальны.", color = Muted,
            style = MaterialTheme.typography.bodySmall)
        if (profile != null) Text("Если за сегодня уже есть записи, новая цель действует со следующего дня.",
            color = Muted, style = MaterialTheme.typography.bodySmall)
        Button(onClick = { onSave(candidate) }, enabled = valid, modifier = Modifier.fillMaxWidth().height(54.dp)) {
            Text(if (profile == null) "Начать" else "Сохранить")
        }
        if (onCancel != null) TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Отмена") }
    }
}
```

### `app/src/main/java/com/example/superfit/ui/SuperFitApp.kt`

```kotlin
package com.example.superfit.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import com.example.superfit.R
import androidx.compose.ui.unit.dp
import com.example.superfit.logic.SuperFitViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SuperFitApp(model: SuperFitViewModel) {
    var editingProfile by rememberSaveable { mutableStateOf(false) }
    // Если приложение открыто в полночь, обновляем дату и дневник автоматически.
    LaunchedEffect(model) {
        while (true) { model.refreshIfNewDay(); delay(15_000) }
    }
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Dark, Black)))) {
        AnimatedContent(targetState = model.profile == null || editingProfile,
            transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "profile") { showProfile ->
            if (showProfile) ProfileScreen(model.profile, onSave = {
                model.saveProfile(it); editingProfile = false
            }, onCancel = if (model.profile != null) ({ editingProfile = false }) else null)
            else MainScreen(model, onProfile = { editingProfile = true })
        }
    }
}

@Composable
private fun MainScreen(model: SuperFitViewModel, onProfile: () -> Unit) {
    // Pager стартует с индекса 1, то есть с центрального раздела «Сегодня».
    val pager = rememberPagerState(initialPage = 1, pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val titles = listOf("Мои продукты", "Сегодня", "Достижения")
    Scaffold(containerColor = Color.Transparent, contentColor = TextPrimary,
        topBar = {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(start = 20.dp, end = 12.dp, top = 0.dp, bottom = 0.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Super", color = TextPrimary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text("Fit", style = MaterialTheme.typography.headlineSmall, color = Mint, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onProfile) { Icon(Icons.Default.Settings, "Настройки профиля", tint = Muted) }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = Black, tonalElevation = 0.dp) {
                titles.forEachIndexed { index, title ->
                    NavigationBarItem(selected = pager.currentPage == index,
                        onClick = { scope.launch { pager.animateScrollToPage(index) } },
                        icon = {
                            when (index) {
                                0 -> Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)
                                1 -> Icon(Icons.Default.Home, contentDescription = null)
                                else -> Icon(painterResource(R.drawable.ic_trophy), contentDescription = null,
                                    modifier = Modifier.size(24.dp))
                            }
                        },
                        label = { Text(title, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Mint, selectedTextColor = Mint,
                            indicatorColor = Panel, unselectedIconColor = Muted, unselectedTextColor = Muted))
                }
            }
        }) { padding ->
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize().padding(padding),
            verticalAlignment = androidx.compose.ui.Alignment.Top) { page ->
            when (page) {
                0 -> ProductsScreen(model)
                1 -> TodayScreen(model)
                2 -> AchievementsScreen(model)
            }
        }
    }
}
```

### `app/src/main/java/com/example/superfit/ui/Theme.kt`

```kotlin
package com.example.superfit.ui

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

val Mint = Color(0xFF86EFAC)
val Green = Color(0xFF4ADE80)
val TextPrimary = Color(0xFFF2F6F3)
val Muted = Color(0xFFA3ADA6)
val Track = Color(0xFF303A34)
val Panel = Color(0xFF1B211D)
val Sheet = Color(0xFF141815)
val Dark = Color(0xFF121212)
val Black = Color(0xFF0A0A0A)
val ProteinColor = Mint
val FatColor = Color(0xFFF2C879)
val CarbColor = Color(0xFF91C5F5)

@Composable
fun SuperFitTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Mint, onPrimary = Color(0xFF092C16), secondary = Green,
        onSecondary = Color(0xFF092C16),
        background = Dark, surface = Panel, surfaceVariant = Track,
        onBackground = TextPrimary, onSurface = TextPrimary,
        onSurfaceVariant = Muted, outline = Color(0xFF65736A),
        surfaceContainerLowest = Black, surfaceContainerLow = Sheet,
        surfaceContainer = Panel, surfaceContainerHigh = Color(0xFF232B25),
        surfaceContainerHighest = Track,
        surfaceTint = Mint, error = Color(0xFFFFB4AB)
    )) {
        // Box с градиентом сам не задаёт цвет текста. Явно передаём светлый
        // цвет всем обычным Text и Icon, чтобы они не стали чёрными на тёмном фоне.
        CompositionLocalProvider(LocalContentColor provides TextPrimary) {
            content()
        }
    }
}
```

### `app/src/main/java/com/example/superfit/ui/TodayScreen.kt`

```kotlin
package com.example.superfit.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.superfit.data.*
import com.example.superfit.logic.SuperFitViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun TodayScreen(model: SuperFitViewModel) {
    var adding by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Meal?>(null) }
    val total = model.total
    val target = model.target
    val difference = target.kcal - total.kcal
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionTitle("Сегодня", model.today.format(DateTimeFormatter.ofPattern("d MMMM, EEEE", Locale("ru"))))
        }
        item {
            FitCard(compact = true) {
                Text("Дневная энергия", color = TextPrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    ProgressRing(total.kcal, target.kcal, "Съедено", "ккал", Mint, Modifier.width(148.dp), large = true)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (difference >= 0) "Осталось" else "Сверх цели", color = Muted)
                        Text("${whole(kotlin.math.abs(difference))} ккал", color = if (difference >= 0) Mint else FatColor,
                            fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Цель", color = Muted); Text("${whole(target.kcal)} ккал", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
                HorizontalDivider(color = Track)
                // Ограничиваем ширину ряда: кольца БЖУ не разрастаются на широком экране.
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Row(Modifier.widthIn(max = 280.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProgressRing(total.protein, target.protein, "Белки", "г", ProteinColor, Modifier.weight(1f))
                        ProgressRing(total.fat, target.fat, "Жиры", "г", FatColor, Modifier.weight(1f))
                        ProgressRing(total.carbs, target.carbs, "Углеводы", "г", CarbColor, Modifier.weight(1f))
                    }
                }
            }
        }
        item {
            Button(onClick = { adding = true }, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Добавить приём пищи")
            }
        }
        item { Text("Дневник питания", color = TextPrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        // Порядок задаётся enum, поэтому группы не скачут при добавлении записи.
        MealType.entries.forEach { type ->
            val group = model.meals.filter { it.type == type }
            item(key = type.name) {
                FitCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(type.label, fontWeight = FontWeight.SemiBold)
                        Text("${whole(group.sumOf { it.nutrition.kcal })} ккал", color = Mint)
                    }
                    if (group.isEmpty()) Text("Пока нет записей", color = Muted, style = MaterialTheme.typography.bodySmall)
                    group.forEach { meal ->
                        HorizontalDivider(color = Track)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${meal.productName} · ${decimal(meal.grams)} г")
                                NutritionLine(meal.nutrition)
                            }
                            IconButton(onClick = { deleting = meal }) { Icon(Icons.Default.Delete, "Удалить запись", tint = Muted) }
                        }
                    }
                }
            }
        }
    }
    if (adding) MealSheet(model, onDismiss = { adding = false })
    deleting?.let { meal -> ConfirmDelete("Удалить запись?", meal.productName, { deleting = null },
        { model.deleteMeal(meal.id); deleting = null }) }
}
```

<a id="section-4"></a>
## 4. Манифест и Android-ресурсы

### `app/src/main/AndroidManifest.xml`

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:allowBackup="false" android:label="SuperFit" android:icon="@drawable/ic_superfit" android:theme="@style/Theme.SuperFit" android:supportsRtl="true">
        <activity android:name=".MainActivity" android:exported="true" android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

### `app/src/main/res/drawable/ic_apple.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#00000000" android:strokeColor="#FFFFFFFF"
        android:strokeWidth="1.7" android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M12,7 C8,4 3,7 3,12 C3,17 6,21 9,21 C10,21 11,20 12,20 C13,20 14,21 15,21 C18,21 21,17 21,12 C21,7 16,4 12,7 Z M12,7 C11,4 13,2 16,2" />
</vector>
```

### `app/src/main/res/drawable/ic_bolt.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#00000000" android:strokeColor="#FFFFFFFF"
        android:strokeWidth="1.7" android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M13,2 L4,14 H11 L10,22 L20,9 H13 Z" />
</vector>
```

### `app/src/main/res/drawable/ic_flag.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#00000000" android:strokeColor="#FFFFFFFF"
        android:strokeWidth="1.7" android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M5,21 V4 M5,5 C9,1 14,9 19,5 V15 C14,19 9,11 5,15" />
</vector>
```

### `app/src/main/res/drawable/ic_flame.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#00000000" android:strokeColor="#FFFFFFFF"
        android:strokeWidth="1.7" android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M12,2 C14,6 18,8 18,12 C20,11 21,14 21,16 C21,20 17,22 12,22 C7,22 3,19 3,15 C3,10 7,7 8,6 C8,10 10,11 10,11 C12,8 13,5 12,2 Z M12,14 C9,17 9,20 12,21 C15,20 15,17 12,14 Z" />
</vector>
```

### `app/src/main/res/drawable/ic_superfit.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#121212" android:pathData="M0,0h108v108h-108z"/>
    <path android:strokeColor="#86EFAC" android:strokeWidth="8" android:strokeLineCap="round" android:fillColor="#00000000" android:pathData="M54,18 A36,36 0,1 1,18 54"/>
    <path android:strokeColor="#86EFAC" android:strokeWidth="7" android:strokeLineCap="round" android:strokeLineJoin="round" android:fillColor="#00000000" android:pathData="M32,56 L47,70 L76,39"/>
</vector>
```

### `app/src/main/res/drawable/ic_target.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#00000000" android:strokeColor="#FFFFFFFF"
        android:strokeWidth="1.7" android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M12,2 A10,10 0,1 0,12,22 A10,10 0,1 0,12,2 Z M12,6 A6,6 0,1 0,12,18 A6,6 0,1 0,12,6 Z M12,10 A2,2 0,1 0,12,14 A2,2 0,1 0,12,10 Z" />
</vector>
```

### `app/src/main/res/drawable/ic_trophy.xml`

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
    <path android:fillColor="#00000000" android:strokeColor="#FFFFFFFF"
        android:strokeWidth="1.7" android:strokeLineCap="round" android:strokeLineJoin="round"
        android:pathData="M8,3 H16 V8 C16,11 14,13 12,13 C10,13 8,11 8,8 Z M8,5 H4 V7 C4,9 6,10 8,10 M16,5 H20 V7 C20,9 18,10 16,10 M12,13 V18 M8,21 H16 M9,18 H15 V21" />
</vector>
```

### `app/src/main/res/values/styles.xml`

```xml
<resources>
    <style name="Theme.SuperFit" parent="android:style/Theme.Material.NoActionBar">
        <item name="android:fontFamily">sans</item>
        <item name="android:windowBackground">#121212</item>
        <item name="android:statusBarColor">#121212</item>
        <item name="android:navigationBarColor">#0A0A0A</item>
        <item name="android:windowLightStatusBar">false</item>
    </style>
</resources>
```

<a id="section-5"></a>
## 5. Конфигурация и скрипты сборки

### `settings.gradle.kts`

```kotlin
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories { google(); mavenCentral() }
}
rootProject.name = "SuperFit"
include(":app")
```

### `build.gradle.kts`

```kotlin
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
}
```

### `app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "com.example.superfit"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.superfit"
        minSdk = 26
        targetSdk = 35
        versionCode = 2
        versionName = "1.1"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    debugImplementation("androidx.compose.ui:ui-tooling")
    testImplementation("junit:junit:4.13.2")
}
```

### `gradle.properties`

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
```

### `gradle/wrapper/gradle-wrapper.properties`

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.9-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

### `gradlew`

```bash
#!/bin/sh
# Учебный скрипт: при первом запуске скачивает официальный Gradle Wrapper.
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
JAR="$ROOT/gradle/wrapper/gradle-wrapper.jar"
if [ ! -f "$JAR" ]; then
  curl -fL 'https://raw.githubusercontent.com/gradle/gradle/v8.9.0/gradle/wrapper/gradle-wrapper.jar' -o "$JAR.tmp"
  mv "$JAR.tmp" "$JAR"
fi
JAVA=java
if [ -n "${JAVA_HOME:-}" ]; then JAVA="$JAVA_HOME/bin/java"; fi
cd "$ROOT"
exec "$JAVA" -classpath "$JAR" org.gradle.wrapper.GradleWrapperMain "$@"
```

### `gradlew.bat`

```bat
@echo off
setlocal
cd /d "%~dp0"
set "JAR=%~dp0gradle\wrapper\gradle-wrapper.jar"
if not exist "%JAR%" (
  powershell -NoProfile -Command "$ErrorActionPreference='Stop'; Invoke-WebRequest -UseBasicParsing 'https://raw.githubusercontent.com/gradle/gradle/v8.9.0/gradle/wrapper/gradle-wrapper.jar' -OutFile '%JAR%.tmp'; Move-Item -Force '%JAR%.tmp' '%JAR%'"
  if errorlevel 1 exit /b 1
)
set "JAVA=java"
if defined JAVA_HOME set "JAVA=%JAVA_HOME%\bin\java.exe"
"%JAVA%" -classpath "%JAR%" org.gradle.wrapper.GradleWrapperMain %*
exit /b %ERRORLEVEL%
```

### `.gitignore`

```text
.gradle/
.idea/
**/build/
local.properties
*.iml

# Локальные ключи и результаты сборки
*.jks
*.keystore
*.apk
*.aab
.android/
.DS_Store
Thumbs.db
```

### `.gitattributes`

```text
* text=auto
gradlew text eol=lf
*.sh text eol=lf
*.bat text eol=crlf
```

### `.github/workflows/build-apk.yml`

```yaml
name: Build SuperFit APK
on:
  workflow_dispatch:
permissions:
  contents: read
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
      - name: Install Android SDK
        run: sdkmanager 'platforms;android-35' 'build-tools;34.0.0' 'build-tools;35.0.0'
      - name: Build and test
        run: sh ./gradlew --no-daemon testDebugUnitTest assembleDebug
      - name: Upload APK
        uses: actions/upload-artifact@v4
        with:
          name: SuperFit-debug-APK
          path: app/build/outputs/apk/debug/app-debug.apk
          if-no-files-found: error
```

<a id="section-6"></a>
## 6. Тесты

### `app/src/test/java/com/example/superfit/logic/CalculatorsTest.kt`

```kotlin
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
```

### `tools/LogicSmoke.kt`

```kotlin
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
```

### `tools/test-logic.sh`

```bash
#!/bin/sh
set -eu
cd "$(dirname "$0")/.."
BASE=app/src/main/java/com/example/superfit
TEMP=$(mktemp -d)
trap 'rm -rf "$TEMP"' EXIT
kotlinc "$BASE/data/Models.kt" "$BASE/data/SeedProducts.kt" "$BASE/logic/NutritionCalculator.kt" "$BASE/logic/AchievementCalculator.kt" tools/LogicSmoke.kt -include-runtime -d "$TEMP/logic.jar"
java -jar "$TEMP/logic.jar"
```

### `tools/test-sql.py`

```python
"""Мини-проверка SQL из исходного Android-класса на обычном SQLite (Python 3)."""
import re
import sqlite3
from pathlib import Path

base = Path(__file__).resolve().parents[1] / 'app/src/main/java/com/example/superfit'
source = (base / 'data/SuperFitDatabase.kt').read_text(encoding='utf-8')
con = sqlite3.connect(':memory:')
for sql in re.findall(r'db.execSQL\("(CREATE [^"]+)"\)', source):
    con.execute(sql)
seed = (base / 'data/SeedProducts.kt').read_text(encoding='utf-8')
for category, rows in re.findall(r'group\("([^"]+)", """\n(.*?)\n"""\)', seed, re.S):
    for row in rows.splitlines():
        n, k, b, f, c = row.split('|')
        con.execute('INSERT INTO products(name,category,kcal,protein,fat,carbs,custom) VALUES(?,?,?,?,?,?,0)',
                    (n, category, float(k), float(b), float(f), float(c)))
assert con.execute('SELECT COUNT(*) FROM products').fetchone()[0] == 143
assert con.execute('SELECT COUNT(DISTINCT category) FROM products').fetchone()[0] == 8
con.execute("INSERT INTO day_targets VALUES ('2026-12-21',2500,1800,100,60,200)")
con.execute("INSERT INTO meals(day,type,name,grams,kcal,protein,fat,carbs) VALUES ('2026-12-21','LUNCH','Тест',100,200,10,5,20)")
con.execute("INSERT INTO meals(day,type,name,grams,kcal,protein,fat,carbs) VALUES ('2026-12-21','LUNCH','Тест',200,400,20,10,40)")
q = re.search(r'fun history\(\).*?query\("""(.*?)"""', source, re.S).group(1)
assert con.execute(q).fetchone() == ('2026-12-21', 600.0, 2500.0, 1800.0)
con.execute("DELETE FROM meals WHERE day='2026-12-21'")
q = re.search(r'db.execSQL\("(DELETE FROM day_targets[^"]+)"', source).group(1)
con.execute(q, ('2026-12-21', '2026-12-21'))
assert con.execute('SELECT COUNT(*) FROM day_targets').fetchone()[0] == 0
print('SQLite OK: 5 tables, 143 products, 8 categories, day summary and deletion')
```

