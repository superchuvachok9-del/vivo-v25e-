package com.example.vital

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF080D0B)
private val Deep = Color(0xFF0D1511)
private val Panel = Color(0xFF121D17)
private val Panel2 = Color(0xFF19271F)
private val Edge = Color(0xFF26382D)
private val Lime = Color(0xFFC5F477)
private val Sage = Color(0xFF8FD4AD)
private val White = Color(0xFFF3F5EF)
private val Soft = Color(0xFF9BA99F)
private val Dim = Color(0xFF65746A)

private val Tabs = listOf("Главная", "ИИ", "Здоровье", "Данные", "Профиль")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { VitalTheme { VitalRoot() } }
    }
}

@Composable
private fun VitalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Lime,
            onPrimary = Ink,
            secondary = Sage,
            background = Ink,
            surface = Panel,
            onBackground = White,
            onSurface = White
        ),
        content = content
    )
}

@Composable
private fun VitalRoot() {
    var tab by remember { mutableIntStateOf(0) }
    var question by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets.navigationBars,
        bottomBar = { BottomDock(tab) { tab = it } }
    ) { insets ->
        when (tab) {
            0 -> HomeScreen(
                modifier = Modifier.padding(insets),
                question = question,
                onQuestion = { question = it },
                onAi = { tab = 1 },
                onData = { tab = 3 }
            )
            1 -> AiScreen(Modifier.padding(insets), question, { question = it })
            2 -> HealthScreen(Modifier.padding(insets), onData = { tab = 3 })
            3 -> DataScreen(Modifier.padding(insets))
            else -> ProfileScreen(Modifier.padding(insets))
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier,
    question: String,
    onQuestion: (String) -> Unit,
    onAi: () -> Unit,
    onData: () -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().background(Ink).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(23.dp)
    ) {
        item {
            Spacer(Modifier.height(13.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("VITAL", color = Lime, fontSize = 25.sp, fontWeight = FontWeight.Black, letterSpacing = 3.4.sp)
                    Text("PERSONAL HEALTH INTELLIGENCE", color = Dim, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.65.sp)
                }
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier.size(43.dp).clip(CircleShape).background(Panel2).border(1.dp, Edge, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text("✳", color = Sage, fontSize = 18.sp) }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("Твоё здоровье.\nВся картина.", color = White, fontSize = 31.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
                    Text("Понимай больше. Заботься осознанно.", color = Soft, fontSize = 12.sp)
                }
                VitalOrb(112.dp)
            }
        }

        item {
            AiFeatureCard(question, onQuestion, onAi)
        }

        item {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ТВОИ ДАННЫЕ", color = Dim, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                    Text("Здоровье в деталях", color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                }
                Text("ВСЕ ДАННЫЕ  ↗", color = Sage, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp, modifier = Modifier.clickable { onData() }.padding(bottom = 4.dp))
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DataTile("01", "Анализы", "Результаты и динамика", "↗", Modifier.weight(1f), onData)
                    DataTile("02", "Препараты", "Лекарства и добавки", "✳", Modifier.weight(1f), onData)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DataTile("03", "Питание", "Рацион и нутриенты", "◒", Modifier.weight(1f), onData)
                    DataTile("04", "Показатели", "Измерения и привычки", "⌁", Modifier.weight(1f), onData)
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ТВОЙ РИТМ", color = Dim, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                    Text("На сегодня", color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                }
                Text("ПЛАН", color = Dim, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 11.dp).clip(RoundedCornerShape(19.dp))
                    .background(Panel).border(1.dp, Edge, RoundedCornerShape(19.dp)).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(39.dp).clip(RoundedCornerShape(13.dp)).background(Panel2), contentAlignment = Alignment.Center) {
                    Text("＋", color = Lime, fontSize = 21.sp)
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Здесь будет твой план", color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Добавляй только те напоминания, которые тебе нужны.", color = Soft, fontSize = 10.sp, lineHeight = 14.sp)
                }
                Text("›", color = Dim, fontSize = 24.sp)
            }
        }

        item {
            Text("VITAL  /  ТВОИ ДАННЫЕ ПОД ТВОИМ КОНТРОЛЕМ", color = Dim, fontSize = 8.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(bottom = 18.dp))
        }
    }
}

@Composable
private fun VitalOrb(size: androidx.compose.ui.unit.Dp) {
    Canvas(Modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val r = this.size.minDimension * 0.39f
        drawCircle(Brush.radialGradient(listOf(Color(0xFF38553A), Color(0xFF192A20), Color.Transparent), c, r * 2.2f), r * 2.2f, c)
        drawCircle(Color(0xFF739B5C).copy(alpha = 0.35f), r * 1.48f, c, style = Stroke(width = 1.1.dp.toPx()))
        drawCircle(Color(0xFFBFEF7A).copy(alpha = 0.65f), r * 1.12f, c, style = Stroke(width = 1.5.dp.toPx()))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFD8FF9B), Color(0xFF7FAF69), Color(0xFF294333)), c, r), r * 0.77f, c)
        drawCircle(Color.White.copy(alpha = 0.28f), r * 0.13f, Offset(c.x - r * 0.28f, c.y - r * 0.3f))
        drawCircle(Lime, r * 0.055f, Offset(c.x + r * 1.38f, c.y - r * 0.65f))
        drawCircle(Sage.copy(alpha = 0.7f), r * 0.04f, Offset(c.x - r * 1.25f, c.y + r * 0.65f))
    }
}

@Composable
private fun AiFeatureCard(question: String, onQuestion: (String) -> Unit, onAi: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(27.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF20382A), Color(0xFF142219), Color(0xFF101A14))))
            .border(1.dp, Color(0xFF3B5A43), RoundedCornerShape(27.dp)).padding(19.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF38543A)), contentAlignment = Alignment.Center) {
                Text("✧", color = Lime, fontSize = 22.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("VITAL INTELLIGENCE", color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp)
                Text("ТВОЙ AI-ПОМОЩНИК", color = Sage, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            }
            Spacer(Modifier.weight(1f))
            Text("✳", color = Lime.copy(alpha = 0.8f), fontSize = 18.sp)
        }

        Text("Есть вопросы о\nсвоём здоровье?", color = White, fontSize = 23.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
        Text("Разберём анализы, лекарства, питание и научные данные — с учётом твоей истории.", color = Color(0xFFB6C5B9), fontSize = 11.sp, lineHeight = 16.sp)

        OutlinedTextField(
            value = question,
            onValueChange = onQuestion,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Спроси о чём угодно…", color = Dim, fontSize = 12.sp) },
            singleLine = true,
            shape = RoundedCornerShape(15.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Lime, unfocusedBorderColor = Color(0xFF405746),
                focusedTextColor = White, unfocusedTextColor = White, cursorColor = Lime,
                focusedContainerColor = Color(0xFF0C1510), unfocusedContainerColor = Color(0xFF0C1510)
            )
        )
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            PromptTag("Анализы")
            PromptTag("Препараты")
            PromptTag("Самочувствие")
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Lime)
                .clickable { onAi() }.padding(vertical = 13.dp),
            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Перейти к VITAL AI", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Text("↗", color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PromptTag(label: String) {
    Box(Modifier.clip(CircleShape).background(Color(0xFF2A4130)).padding(horizontal = 10.dp, vertical = 7.dp)) {
        Text(label, color = Color(0xFFD0DDCE), fontSize = 9.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun DataTile(number: String, title: String, subtitle: String, symbol: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(Panel).border(1.dp, Edge, RoundedCornerShape(20.dp))
            .clickable { onClick() }.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(number, color = Dim, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f))
            Text(symbol, color = Sage, fontSize = 18.sp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Soft, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Открыть раздел", color = Sage, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(5.dp))
            Text("→", color = Sage, fontSize = 11.sp)
        }
    }
}

@Composable
private fun AiScreen(modifier: Modifier, question: String, onQuestion: (String) -> Unit) {
    var sent by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().background(Ink).padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(18.dp))
        Eyebrow("VITAL / INTELLIGENCE")
        Text("AI-помощник", color = White, fontSize = 29.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
        Text("Объясняй. Исследуй. Понимай.", color = Soft, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
        Spacer(Modifier.height(24.dp))
        Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(25.dp)).background(Panel).border(1.dp, Edge, RoundedCornerShape(25.dp)).padding(20.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                VitalOrb(74.dp)
                Text("С чего начнём?", color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Задай вопрос о здоровье, попроси объяснить результаты анализов или разобраться в информации о препарате.", color = Soft, fontSize = 12.sp, lineHeight = 18.sp)
                if (sent) {
                    Text("Вопрос сохранён в поле ввода. Подключение AI-сервиса будет добавлено отдельным этапом.", color = Sage, fontSize = 11.sp, lineHeight = 16.sp)
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = question, onValueChange = { onQuestion(it); sent = false }, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Напиши сообщение…", color = Dim, fontSize = 12.sp) },
            shape = RoundedCornerShape(17.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Lime, unfocusedBorderColor = Edge, focusedTextColor = White, unfocusedTextColor = White, cursorColor = Lime, focusedContainerColor = Panel, unfocusedContainerColor = Panel)
        )
        Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 16.dp).clip(RoundedCornerShape(14.dp)).background(Lime).clickable { sent = question.isNotBlank() }.padding(14.dp), horizontalArrangement = Arrangement.Center) {
            Text("Отправить вопрос  ↗", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HealthScreen(modifier: Modifier, onData: () -> Unit) {
    LazyColumn(modifier.fillMaxSize().background(Ink).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
        item {
            Spacer(Modifier.height(18.dp))
            Eyebrow("VITAL / HEALTH")
            Text("Моё здоровье", color = White, fontSize = 29.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            Text("Целостная картина твоего здоровья.", color = Soft, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
        }
        item {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color(0xFF20382A), Panel))).border(1.dp, Edge, RoundedCornerShape(22.dp)).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("ТВОЯ HEALTH MEMORY", color = Sage, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("История начинается с тебя", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text("Добавляй только то, что хочешь отслеживать.", color = Soft, fontSize = 10.sp, lineHeight = 14.sp)
                }
                VitalOrb(82.dp)
            }
        }
        item { SectionLabel("Разделы здоровья", "Выбери, что хочешь добавить") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                HealthRow("Анализы и обследования", "Результаты, единицы измерения, динамика", "↗", onData)
                HealthRow("Лекарства и добавки", "Состав, дозировки и история приёма", "✳", onData)
                HealthRow("Питание и нутриенты", "Рацион, продукты и пищевые привычки", "◒", onData)
                HealthRow("Симптомы и самочувствие", "Наблюдения и временная шкала", "⌁", onData)
                HealthRow("Активность и сон", "Данные устройств и ежедневные привычки", "◷", onData)
            }
        }
    }
}

@Composable
private fun DataScreen(modifier: Modifier) {
    LazyColumn(modifier.fillMaxSize().background(Ink).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Spacer(Modifier.height(18.dp))
            Eyebrow("VITAL / YOUR DATA")
            Text("Твои данные", color = White, fontSize = 29.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            Text("Ты решаешь, что добавлять и хранить.", color = Soft, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
        }
        item {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(21.dp)).background(Panel2).border(1.dp, Edge, RoundedCornerShape(21.dp)).clickable { }.padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF304A35)), contentAlignment = Alignment.Center) { Text("+", color = Lime, fontSize = 25.sp) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Добавить данные", color = White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Файл, фото, запись или вручную", color = Soft, fontSize = 10.sp)
                }
                Text("→", color = Lime, fontSize = 20.sp)
            }
        }
        item { SectionLabel("МОЯ БИБЛИОТЕКА", "Категории можно использовать по необходимости") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                HealthRow("Лабораторные анализы", "PDF, фото или ручной ввод", "01") {}
                HealthRow("Препараты и добавки", "Названия, состав и дозировки", "02") {}
                HealthRow("Питание", "Продукты, блюда и дневник", "03") {}
                HealthRow("Измерения", "Давление, вес и другие показатели", "04") {}
                HealthRow("Симптомы и заметки", "Личная хронология наблюдений", "05") {}
                HealthRow("Устройства", "Подключённые источники данных", "06") {}
            }
        }
        item {
            Text("Данные остаются под твоим контролем. Медицинские значения, распознанные из документов, должны быть проверены перед сохранением.", color = Dim, fontSize = 10.sp, lineHeight = 15.sp, modifier = Modifier.padding(bottom = 20.dp))
        }
    }
}

@Composable
private fun ProfileScreen(modifier: Modifier) {
    LazyColumn(modifier.fillMaxSize().background(Ink).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
        item {
            Spacer(Modifier.height(18.dp))
            Eyebrow("VITAL / PERSONAL")
            Text("Профиль", color = White, fontSize = 29.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            Text("Настрой VITAL под себя.", color = Soft, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp))
        }
        item {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Panel).border(1.dp, Edge, RoundedCornerShape(22.dp)).padding(17.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(50.dp).clip(CircleShape).background(Panel2), contentAlignment = Alignment.Center) { Text("○", color = Sage, fontSize = 25.sp) }
                Spacer(Modifier.width(13.dp))
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Личный профиль", color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("Добавь информацию по желанию", color = Soft, fontSize = 10.sp)
                }
            }
        }
        item { SectionLabel("НАСТРОЙКИ", "Язык, регион и приватность") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                HealthRow("Язык приложения", "Автоматически или вручную", "文") {}
                HealthRow("Регион медицины", "Россия, ЕС и другие регионы", "⌖") {}
                HealthRow("Приватность и безопасность", "Контроль доступа к данным", "◇") {}
                HealthRow("Резервная копия", "Синхронизация и восстановление", "↻") {}
                HealthRow("Уведомления", "Напоминания и важные события", "◷") {}
            }
        }
    }
}

@Composable
private fun HealthRow(title: String, subtitle: String, symbol: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(Panel).border(1.dp, Edge, RoundedCornerShape(17.dp))
            .clickable { onClick() }.padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(37.dp).clip(RoundedCornerShape(12.dp)).background(Panel2), contentAlignment = Alignment.Center) {
            Text(symbol, color = Sage, fontSize = 17.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Soft, fontSize = 9.sp, lineHeight = 12.sp)
        }
        Text("›", color = Dim, fontSize = 22.sp)
    }
}

@Composable
private fun BottomDock(selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Deep).border(1.dp, Color(0xFF1E2A22))
            .padding(start = 5.dp, end = 5.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Tabs.forEachIndexed { index, label ->
            val active = selected == index
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(15.dp)).clickable { onSelect(index) }.padding(vertical = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    Modifier.height(31.dp).width(49.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (active) Color(0xFF2A4030) else Color.Transparent),
                    contentAlignment = Alignment.Center
                ) { NavGlyph(index, active) }
                Text(label, color = if (active) Lime else Soft, fontSize = 9.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun NavGlyph(index: Int, active: Boolean) {
    val color = if (active) Lime else Soft
    Canvas(Modifier.size(19.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
        when (index) {
            0 -> {
                val p = Path().apply { moveTo(w * .12f, h * .48f); lineTo(w * .5f, h * .12f); lineTo(w * .88f, h * .48f); moveTo(w * .23f, h * .43f); lineTo(w * .23f, h * .88f); lineTo(w * .77f, h * .88f); lineTo(w * .77f, h * .43f) }
                drawPath(p, color, style = stroke)
            }
            1 -> {
                val p = Path().apply { moveTo(w*.5f,h*.05f); lineTo(w*.62f,h*.38f); lineTo(w*.95f,h*.5f); lineTo(w*.62f,h*.62f); lineTo(w*.5f,h*.95f); lineTo(w*.38f,h*.62f); lineTo(w*.05f,h*.5f); lineTo(w*.38f,h*.38f); close() }
                drawPath(p, color, style = stroke)
            }
            2 -> {
                val p = Path().apply { moveTo(w*.5f,h*.88f); cubicTo(w*.34f,h*.72f,w*.08f,h*.54f,w*.08f,h*.31f); cubicTo(w*.08f,h*.05f,w*.4f,h*.02f,w*.5f,h*.25f); cubicTo(w*.6f,h*.02f,w*.92f,h*.05f,w*.92f,h*.31f); cubicTo(w*.92f,h*.54f,w*.66f,h*.72f,w*.5f,h*.88f) }
                drawPath(p, color, style = stroke)
            }
            3 -> {
                drawRoundRect(color, Offset(w*.17f,h*.08f), Size(w*.66f,h*.84f), androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()), style = stroke)
                for (i in 0..2) drawLine(color, Offset(w*.3f,h*(.31f+i*.2f)), Offset(w*.7f,h*(.31f+i*.2f)), 1.4.dp.toPx(), cap = StrokeCap.Round)
            }
            else -> drawCircle(color, radius = w*.34f, center = Offset(w*.5f,h*.5f), style = stroke)
        }
    }
}

@Composable
private fun Eyebrow(text: String) {
    Text(text, color = Sage, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
}

@Composable
private fun SectionLabel(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = Dim, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
        Text(subtitle, color = Soft, fontSize = 11.sp)
    }
}
