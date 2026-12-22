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
