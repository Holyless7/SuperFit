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
