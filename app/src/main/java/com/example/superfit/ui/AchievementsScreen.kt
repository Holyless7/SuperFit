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
