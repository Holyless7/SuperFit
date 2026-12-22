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
