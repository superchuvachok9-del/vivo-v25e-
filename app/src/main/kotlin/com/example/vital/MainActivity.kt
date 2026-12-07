package com.example.vital

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF0B100E)
private val Surface = Color(0xFF151D19)
private val SurfaceAlt = Color(0xFF1C2822)
private val Accent = Color(0xFF9BE5B2)
private val MainText = Color(0xFFF1F5F2)
private val Muted = Color(0xFFA2B0A8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { VitalTheme { VitalApp() } }
    }
}

@Composable
private fun VitalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            onPrimary = Color(0xFF102017),
            secondary = Color(0xFFB5D9C1),
            background = Bg,
            surface = Surface,
            onBackground = MainText,
            onSurface = MainText
        ),
        content = content
    )
}

@Composable
private fun VitalApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var question by remember { mutableStateOf("") }
    val titles = listOf("Главная", "ИИ", "Здоровье", "Данные", "Профиль")
    val symbols = listOf("⌂", "✧", "♡", "▤", "○")

    Scaffold(
        containerColor = Bg,
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            NavigationBar(containerColor = Surface, contentColor = MainText) {
                titles.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Text(
                                symbols[index],
                                color = if (selectedTab == index) Accent else Muted,
                                fontSize = 20.sp
                            )
                        },
                        label = { Text(title, fontSize = 10.sp, maxLines = 1) }
                    )
                }
            }
        }
    ) { padding ->
        if (selectedTab == 0) {
            HomeScreen(question, { question = it }, Modifier.padding(padding))
        } else {
            PlaceholderScreen(titles[selectedTab], Modifier.padding(padding))
        }
    }
}

@Composable
private fun HomeScreen(
    question: String,
    onQuestionChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Bg)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("VITAL", color = Accent, fontSize = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("PERSONAL HEALTH", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
                }
                Box(
                    modifier = Modifier.size(42.dp).background(SurfaceAlt, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text("•", color = Accent, fontSize = 28.sp) }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Добро пожаловать", color = MainText, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
                Text("Ваше здоровье — в одном месте.", color = Muted, fontSize = 14.sp)
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Surface),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(34.dp).background(Color(0xFF243D30), RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center
                        ) { Text("✧", color = Accent, fontSize = 21.sp) }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("VITAL AI", color = MainText, fontWeight = FontWeight.SemiBold)
                            Text("Ваш интеллектуальный помощник", color = Muted, fontSize = 11.sp)
                        }
                    }
                    Text("Чем могу помочь сегодня?", color = MainText, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    OutlinedTextField(
                        value = question,
                        onValueChange = onQuestionChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Спросите о здоровье, анализах или препаратах…", color = Muted, fontSize = 13.sp) },
                        minLines = 2,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Accent,
                            unfocusedBorderColor = Color(0xFF35443B),
                            focusedTextColor = MainText,
                            unfocusedTextColor = MainText,
                            cursorColor = Accent
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SuggestionChip("Анализы")
                        SuggestionChip("Препараты")
                        SuggestionChip("Питание")
                    }
                    Button(
                        onClick = { },
                        enabled = question.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Accent,
                            contentColor = Color(0xFF102017),
                            disabledContainerColor = Color(0xFF344139),
                            disabledContentColor = Muted
                        )
                    ) { Text("Задать вопрос", fontWeight = FontWeight.SemiBold) }
                    Text(
                        "Информация ИИ не заменяет консультацию медицинского специалиста.",
                        color = Muted,
                        fontSize = 10.sp
                    )
                }
            }
        }
        item { SectionHeader("Ваше здоровье", "Данные добавляются по вашему желанию") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HealthTile("Анализы", "Пока нет данных", Modifier.weight(1f))
                    HealthTile("Препараты", "Пока нет данных", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HealthTile("Питание", "Пока нет данных", Modifier.weight(1f))
                    HealthTile("Показатели", "Пока нет данных", Modifier.weight(1f))
                }
            }
        }
        item {
            SectionHeader("На сегодня", "Ваши планы и напоминания")
            Card(
                colors = CardDefaults.cardColors(containerColor = Surface),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).background(SurfaceAlt, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                        Text("✓", color = Accent, fontSize = 19.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Пока всё спокойно", color = MainText, fontWeight = FontWeight.Medium)
                        Text("Здесь появятся ваши напоминания.", color = Muted, fontSize = 12.sp)
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            Text("VITAL • Ваша история здоровья под вашим контролем", color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SuggestionChip(label: String) {
    Box(Modifier.background(SurfaceAlt, RoundedCornerShape(50)).padding(horizontal = 11.dp, vertical = 8.dp)) {
        Text(label, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = MainText, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun HealthTile(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Surface), shape = RoundedCornerShape(18.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = MainText, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text("+", color = Accent, fontSize = 19.sp)
            }
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun PlaceholderScreen(title: String, modifier: Modifier = Modifier) {
    Box(
        modifier.fillMaxSize().background(Bg).padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = MainText, fontSize = 26.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text("Этот раздел будет реализован следующим этапом.", color = Muted, fontSize = 13.sp)
        }
    }
}
