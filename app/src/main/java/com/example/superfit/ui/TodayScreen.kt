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
