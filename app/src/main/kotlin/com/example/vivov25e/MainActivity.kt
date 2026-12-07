package com.example.vivov25e

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Night = Color(0xFF080B12)
private val Panel = Color(0xFF171D29)
private val Muted = Color(0xFF929BAE)
private val Accent = Color(0xFFB7F0D0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        setContent {
            MaterialTheme {
                V25eHome()
            }
        }
    }
}

@Composable
private fun V25eHome() {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var selectedTab by remember { mutableStateOf("Главная") }
    var wifiOn by remember { mutableStateOf(true) }
    var bluetoothOn by remember { mutableStateOf(false) }
    var silentOn by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(15_000)
        }
    }

    val time = now.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
    val date = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ru")))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF172331), Night, Color(0xFF10151F))
                )
            )
    ) {
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.TopEnd)
                .padding(top = 55.dp, end = 5.dp)
                .blur(70.dp)
                .background(Color(0xFF315C60).copy(alpha = 0.30f), CircleShape)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(top = 12.dp, bottom = 28.dp)
        ) {
            TopLine()
            Spacer(Modifier.height(34.dp))
            Text(
                text = time,
                color = Color.White,
                fontSize = 66.sp,
                lineHeight = 70.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = (-3).sp
            )
            Text(
                text = date.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString() },
                color = Muted,
                fontSize = 14.sp,
                letterSpacing = 0.2.sp
            )
            Spacer(Modifier.height(26.dp))
            WeatherCard()
            Spacer(Modifier.height(22.dp))
            SectionHeading("Быстрые настройки", "Избранное")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("◉", "Wi-Fi", if (wifiOn) "Подключено" else "Выключено", wifiOn, Modifier.weight(1f)) { wifiOn = !wifiOn }
                QuickTile("ᛒ", "Bluetooth", if (bluetoothOn) "Включён" else "Выключен", bluetoothOn, Modifier.weight(1f)) { bluetoothOn = !bluetoothOn }
                QuickTile("◌", "Не беспокоить", if (silentOn) "Включено" else "Выключено", silentOn, Modifier.weight(1f)) { silentOn = !silentOn }
            }
            Spacer(Modifier.height(28.dp))
            SectionHeading("Приложения", "Все")
            AppGrid()
            Spacer(Modifier.height(26.dp))
            BottomDock()
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                listOf("Главная", "Виджеты", "Настройки").forEach { tab ->
                    val active = selectedTab == tab
                    val tint by animateColorAsState(if (active) Color.White else Muted, label = "tabColor")
                    Text(
                        text = tab,
                        color = tint,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { selectedTab = tab }
                            .padding(horizontal = 15.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TopLine() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFB8F0D2), Color(0xFF5F9D91)))),
                contentAlignment = Alignment.Center
            ) {
                Text("v", color = Color(0xFF10221F), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.size(10.dp))
            Column {
                Text("V25e", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("EXPERIENCE", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
            }
        }
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.07f))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("◈", color = Accent, fontSize = 12.sp)
            Spacer(Modifier.size(7.dp))
            Text("V25e", color = Color.White, fontSize = 11.sp)
        }
    }
}

@Composable
private fun WeatherCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(25.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF283B4B).copy(alpha = 0.95f), Color(0xFF192632).copy(alpha = 0.92f))
                )
            )
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("ТВОЙ ДЕНЬ", color = Accent, fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text("Всё под контролем", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Text("Лаконично. Быстро. Удобно.", color = Muted, fontSize = 11.sp)
        }
        Text("✦", color = Color(0xFFD8E9DB), fontSize = 38.sp)
    }
}

@Composable
private fun SectionHeading(title: String, action: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(action, color = Accent, fontSize = 11.sp)
    }
}

@Composable
private fun QuickTile(
    symbol: String,
    title: String,
    subtitle: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val background by animateColorAsState(
        if (active) Color(0xFF29463F) else Panel,
        label = "tileBackground"
    )
    Column(
        modifier = modifier
            .height(105.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(symbol, color = if (active) Accent else Muted, fontSize = 20.sp)
        Column {
            Text(title, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = if (active) Accent else Muted, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AppGrid() {
    val apps = listOf(
        AppItem("✉", "Почта", Color(0xFF6D9EEB)),
        AppItem("◎", "Камера", Color(0xFFB6A1E8)),
        AppItem("♫", "Музыка", Color(0xFFE58B9B)),
        AppItem("▣", "Галерея", Color(0xFFE6B879)),
        AppItem("⌕", "Браузер", Color(0xFF79C6B1)),
        AppItem("◷", "Часы", Color(0xFF83A9D9)),
        AppItem("☷", "Заметки", Color(0xFFD6C47D)),
        AppItem("⚙", "Настройки", Color(0xFF9BA8B8))
    )
    Column(verticalArrangement = Arrangement.spacedBy(17.dp)) {
        apps.chunked(4).forEach { rowApps ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                rowApps.forEach { app ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(app.color.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(app.symbol, color = app.color, fontSize = 25.sp)
                        }
                        Spacer(Modifier.height(7.dp))
                        Text(app.name, color = Color(0xFFE5E9F0), fontSize = 10.sp)
                    }
                }
                repeat(4 - rowApps.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private data class AppItem(val symbol: String, val name: String, val color: Color)

@Composable
private fun BottomDock() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(25.dp))
            .background(Color.White.copy(alpha = 0.075f))
            .padding(horizontal = 15.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf("⌂" to "Домой", "◉" to "Телефон", "✉" to "Сообщения", "▦" to "Меню").forEach { item ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(item.first, color = Color.White, fontSize = 22.sp)
                Text(item.second, color = Muted, fontSize = 9.sp)
            }
        }
    }
}
