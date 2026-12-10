package com.example.vital

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background\nimport androidx.compose.foundation.clickable\nimport androidx.compose.foundation.layout.*\nimport androidx.compose.foundation.shape.CircleShape\nimport androidx.compose.foundation.shape.RoundedCornerShape\nimport androidx.compose.ui.Alignment\nimport androidx.compose.ui.draw.clip\nimport androidx.compose.ui.graphics.Color\nimport androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.ui.unit.dp\nimport androidx.compose.ui.unit.sp\nimport androidx.compose.ui.text.font.FontWeight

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
            VitalBottomBar(selectedTab = selectedTab, onSelect = { selectedTab = it })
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

@Composable
private fun VitalBottomBar(selectedTab: Int, onSelect: (Int) -> Unit) {
    androidx.compose.material3.Surface(
        color = VitalColors.navigation,
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(0, 1).forEach { index ->
                VitalNavItem(index, selectedTab == index, onSelect)
            }
            Box(
                Modifier.size(49.dp).clip(CircleShape)
                    .background(if (selectedTab == 2) Color(0xFF315F4D) else Color(0xFF203D34))
                    .clickable { onSelect(2) },
                contentAlignment = Alignment.Center
            ) {
                Text("✳", color = Color(0xFFD8E68B), fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
            }
            listOf(3, 4).forEach { index ->
                VitalNavItem(index, selectedTab == index, onSelect)
            }
        }
    }
}

@Composable
private fun VitalNavItem(index: Int, selected: Boolean, onSelect: (Int) -> Unit) {
    val label = VitalTabs.items[index]
    Column(
        Modifier.widthIn(min = 53.dp).clip(RoundedCornerShape(15.dp))
            .clickable { onSelect(index) }.padding(horizontal = 7.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        VitalTabIcon(index, selected)
        Text(
            label,
            color = if (selected) VitalColors.mint else VitalColors.textMuted,
            fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1
        )
        Box(Modifier.width(12.dp).height(2.dp).clip(CircleShape)
            .background(if (selected) VitalColors.mint else Color.Transparent))
    }
}
