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
