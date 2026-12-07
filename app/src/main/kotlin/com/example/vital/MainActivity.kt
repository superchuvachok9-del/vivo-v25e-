package com.example.vital

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF090E0C)
private val Panel = Color(0xFF111A15)
private val PanelRaised = Color(0xFF17231C)
private val Line = Color(0xFF26362C)
private val Accent = Color(0xFFB7F36B)
private val Mint = Color(0xFF8FE0B2)
private val PrimaryText = Color(0xFFF2F5EF)
private val SecondaryText = Color(0xFF9AA99F)
private val TertiaryText = Color(0xFF65766B)

private val AppTabs = listOf("Главная", "ИИ", "Здоровье", "Данные", "Профиль")
private val TabSymbols = listOf("⌂", "✧", "♡", "▤", "○")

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
            onPrimary = Background,
            secondary = Mint,
            background = Background,
            surface = Panel,
            onBackground = PrimaryText,
            onSurface = PrimaryText
        ),
        content = content
    )
}

@Composable
private fun VitalApp() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var question by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Background,
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = {
            VitalBottomBar(selectedTab = selectedTab, onSelect = { selectedTab = it })
        }
    ) { insets ->
        when (selectedTab) {
            0 -> HomeScreen(
                question = question,
                onQuestionChange = { question = it },
                onOpenAi = { selectedTab = 1 },
                modifier = Modifier.padding(insets)
            )
            else -> SectionScreen(
                title = AppTabs[selectedTab],
                subtitle = when (selectedTab) {
                    1 -> "Ваш персональный интеллектуальный помощник"
                    2 -> "История и профиль вашего здоровья"
                    3 -> "Все ваши медицинские и повседневные данные"
                    else -> "Настройки VITAL и управление приватностью"
                },
                symbol = TabSymbols[selectedTab],
                modifier = Modifier.padding(insets)
            )
        }
    }
}

@Composable
private fun HomeScreen(
    question: String,
    onQuestionChange: (String) -> Unit,
    onOpenAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        "VITAL",
                        color = Accent,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.sp
                    )
                    Text(
                        "YOUR HEALTH, UNDERSTOOD",
                        color = TertiaryText,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(PanelRaised)
                        .border(1.dp, Line, CircleShape)
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Text("•", color = Accent, fontSize = 24.sp)
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    "Здоровье начинается\nс понимания.",
                    color = PrimaryText,
                    fontSize = 29.sp,
                    lineHeight = 34.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Вся важная картина — в одном месте.",
                    color = SecondaryText,
                    fontSize = 13.sp
                )
            }
        }

        item {
            AiEntryCard(
                question = question,
                onQuestionChange = onQuestionChange,
                onOpenAi = onOpenAi
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Ваше здоровье", color = PrimaryText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Ваша личная картина здоровья", color = SecondaryText, fontSize = 11.sp)
                }
                Text("ОБЗОР", color = Mint, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HealthCard("Анализы", "Результаты и динамика", "↗", Modifier.weight(1f))
                    HealthCard("Препараты", "Приём и информация", "✳", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HealthCard("Питание", "Рацион и нутриенты", "◒", Modifier.weight(1f))
                    HealthCard("Показатели", "Измерения и история", "⌁", Modifier.weight(1f))
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("На сегодня", color = PrimaryText, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Напоминания и важные события", color = SecondaryText, fontSize = 11.sp)
                }
                Text("⋯", color = SecondaryText, fontSize = 22.sp)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 11.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Panel)
                    .border(1.dp, Line, RoundedCornerShape(18.dp))
                    .padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PanelRaised),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✓", color = Mint, fontSize = 17.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Здесь будет ваш план", color = PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Добавьте напоминания, когда они вам понадобятся.",
                        color = SecondaryText,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        item {
            Text(
                "ВАШИ ДАННЫЕ. ВАШ КОНТРОЛЬ.",
                color = TertiaryText,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
    }
}

@Composable
private fun AiEntryCard(
    question: String,
    onQuestionChange: (String) -> Unit,
    onOpenAi: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(25.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF1B3025), Color(0xFF111B16), Color(0xFF111A15))
                )
            )
            .border(1.dp, Color(0xFF365342), RoundedCornerShape(25.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color(0xFF2B4937)),
                contentAlignment = Alignment.Center
            ) {
                Text("✧", color = Accent, fontSize = 23.sp)
            }
            Spacer(Modifier.width(11.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("VITAL AI", color = PrimaryText, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp)
                Text("УМНЫЙ ПОМОЩНИК ПО ЗДОРОВЬЮ", color = Mint, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            }
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xFF294333))
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Text("AI", color = Accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }

        Text(
            "Спросите. Разберёмся вместе.",
            color = PrimaryText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 25.sp
        )
        Text(
            "Анализы, препараты, питание или любой вопрос о здоровье.",
            color = SecondaryText,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )

        OutlinedTextField(
            value = question,
            onValueChange = onQuestionChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    "Напишите свой вопрос…",
                    color = TertiaryText,
                    fontSize = 13.sp
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(15.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Mint,
                unfocusedBorderColor = Color(0xFF3A5143),
                focusedTextColor = PrimaryText,
                unfocusedTextColor = PrimaryText,
                cursorColor = Accent,
                focusedContainerColor = Color(0xFF0D1711),
                unfocusedContainerColor = Color(0xFF0D1711)
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickPrompt("Анализы")
            QuickPrompt("Лекарства")
            QuickPrompt("Питание")
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Accent)
                .clickable(onClick = onOpenAi)
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Открыть AI-чат", color = Background, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Text("↗", color = Background, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun QuickPrompt(label: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color(0xFF263B2D))
            .padding(horizontal = 11.dp, vertical = 8.dp)
    ) {
        Text(label, color = Color(0xFFC5D7C9), fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun HealthCard(
    title: String,
    subtitle: String,
    symbol: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(19.dp))
            .background(Panel)
            .border(1.dp, Line, RoundedCornerShape(19.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(symbol, color = Mint, fontSize = 19.sp, fontWeight = FontWeight.Medium)
            Text("↗", color = TertiaryText, fontSize = 13.sp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = PrimaryText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(
                subtitle,
                color = SecondaryText,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text("Добавить данные  +", color = Mint, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun VitalBottomBar(selectedTab: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0E1712))
            .border(width = 1.dp, color = Color(0xFF1D2A22))
            .padding(start = 7.dp, end = 7.dp, top = 9.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppTabs.forEachIndexed { index, title ->
            val selected = selectedTab == index
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(15.dp))
                    .clickable { onSelect(index) }
                    .padding(vertical = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (selected) Color(0xFF263B2D) else Color.Transparent)
                        .padding(horizontal = 15.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        TabSymbols[index],
                        color = if (selected) Accent else SecondaryText,
                        fontSize = 19.sp
                    )
                }
                Text(
                    title,
                    color = if (selected) PrimaryText else SecondaryText,
                    fontSize = 9.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SectionScreen(
    title: String,
    subtitle: String,
    symbol: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("VITAL", color = Accent, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
        Text(title, color = PrimaryText, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = SecondaryText, fontSize = 13.sp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Panel)
                .border(1.dp, Line, RoundedCornerShape(22.dp))
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(symbol, color = Mint, fontSize = 28.sp)
                Text("Раздел VITAL", color = PrimaryText, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Здесь появятся инструменты и данные этого раздела. Мы будем добавлять их поэтапно.",
                    color = SecondaryText,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
