package com.example.vital

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { VitalTheme { VitalApp() } }
    }
}

@Composable
private fun VitalApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var question by remember { mutableStateOf("") }
    var requestedCategory by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = VitalColors.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            NavigationBar(containerColor = VitalColors.navigation, tonalElevation = 0.dp) {
                VitalTabs.items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { VitalTabIcon(index, selectedTab == index) },
                        label = { Text(item, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = VitalColors.accent,
                            selectedTextColor = VitalColors.accent,
                            unselectedIconColor = VitalColors.textMuted,
                            unselectedTextColor = VitalColors.textMuted,
                            indicatorColor = VitalColors.surfaceElevated
                        )
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> HomeScreen(Modifier.padding(padding), { selectedTab = 2 }, { selectedTab = 1 }, { category -> requestedCategory = category; selectedTab = 3 }, { selectedTab = 4 })
            1 -> NutritionScreen(Modifier.padding(padding))
            2 -> AiScreen(Modifier.padding(padding), question, { question = it })
            3 -> HealthHubScreen(Modifier.padding(padding), requestedCategory) { requestedCategory = null }
            else -> ProfileScreen(Modifier.padding(padding)) { selectedTab = 2 }
        }
    }
}

private object VitalTabs {
    val items = listOf("Главная", "Питание", "AI", "Здоровье", "Профиль")
}
