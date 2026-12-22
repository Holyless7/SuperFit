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
