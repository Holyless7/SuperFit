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
