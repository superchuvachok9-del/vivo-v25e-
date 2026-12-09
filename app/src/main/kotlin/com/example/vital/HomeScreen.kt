package com.example.vital

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

@Composable
fun HomeScreen(modifier: Modifier, onOpenAi: () -> Unit, onOpenData: (String?) -> Unit, onOpenProfile: () -> Unit) {
    val context = LocalContext.current
    val archiveRead = remember { HealthMemoryStore.loadResult(context) }
    val healthRecords = archiveRead.getOrDefault(emptyList())
    val measurementCount = healthRecords.count { it.category.contains("Измерение", ignoreCase = true) }
    LazyColumn(
        modifier.fillMaxSize().background(VitalColors.background).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(23.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 34.dp)
    ) {
        item { BrandHeader(onOpenProfile) }

        if (archiveRead.isFailure) item {
            Text("Архив здоровья временно недоступен. Существующие записи не считаются пустыми и не изменены. Открой раздел «Данные» для подробностей.", Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(VitalColors.surface).border(1.dp, VitalColors.critical.copy(alpha = .3f), RoundedCornerShape(14.dp)).padding(13.dp), color = VitalColors.critical, style = MaterialTheme.typography.bodySmall)
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(VitalColors.terracotta))
                    Text("ТВОЁ ЛИЧНОЕ ПРОСТРАНСТВО", color = VitalColors.textMuted, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.1.sp)
                }
                Text("Здоровье — это целая история.", color = VitalColors.textPrimary, style = MaterialTheme.typography.displayLarge)
                Text("Собирай её постепенно. Я помогу увидеть важное.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyLarge)
            }
        }

        item {
            Box(
                Modifier.fillMaxWidth().height(254.dp).clip(RoundedCornerShape(29.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF173B32), Color(0xFF315F4D), Color(0xFF527C6C))))
                    .clickable { onOpenAi() }
            ) {
                HeroSignalArtwork(Modifier.size(220.dp).align(Alignment.TopEnd).offset(x = 24.dp, y = 8.dp))
                Column(
                    Modifier.fillMaxSize().padding(21.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            Modifier.clip(RoundedCornerShape(30.dp)).background(Color.White.copy(alpha = .12f)).padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(VitalColors.lime))
                            Text("VITAL INTELLIGENCE", color = Color.White.copy(alpha = .9f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        Text("01 /  AI", color = Color.White.copy(alpha = .52f), fontSize = 10.sp, letterSpacing = 1.sp)
                    }
                    Column(Modifier.fillMaxWidth(.78f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Не просто данные. Понимание себя.", color = Color.White, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-.7).sp)
                        Text("Задай вопрос о здоровье — VITAL поможет разобраться.", color = Color.White.copy(alpha = .76f), style = MaterialTheme.typography.bodySmall)
                        Row(
                            Modifier.clip(RoundedCornerShape(13.dp)).background(VitalColors.lime).clickable { onOpenAi() }.padding(horizontal = 15.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Открыть AI", color = Color(0xFF203A30), style = MaterialTheme.typography.labelLarge)
                            Text("↗", color = Color(0xFF203A30), fontSize = 17.sp)
                        }
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ТВОЯ КАРТИНА", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.2.sp)
                        Text("Всё начинается с тебя", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                    }
                    Text(if (healthRecords.isEmpty()) "Начни с первой записи" else "Данные обновлены", color = VitalColors.textMuted, style = MaterialTheme.typography.labelMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                    HomeMetric(Modifier.weight(1f), "ЗАПИСИ", healthRecords.size.toString(), if (healthRecords.isEmpty()) "добавь первую" else "в личной истории", VitalColors.turquoise)
                    HomeMetric(Modifier.weight(1f), "ИЗМЕРЕНИЯ", measurementCount.toString(), "в личной истории", VitalColors.terracotta)
                }
            }
        }

        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp))
                    .background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(25.dp))
                    .clickable { onOpenData(null) }.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text("ПОСЛЕДНЯЯ ЗАПИСЬ", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.15.sp)
                val latest = healthRecords.firstOrNull()
                Text(latest?.title ?: "Твоя динамика появится здесь", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                Text(
                    if (latest == null) "Добавь измерения или результаты — VITAL покажет изменения на основе реальных данных."
                    else listOf(latest.date, latest.value, latest.unit, latest.category).filter { it.isNotBlank() }.joinToString(" · "),
                    color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall
                )
                Text("Открыть историю  ↗", color = VitalColors.mint, style = MaterialTheme.typography.labelLarge)
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("ТВОИ ДАННЫЕ", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.2.sp)
                    Text("С чего начнём?", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                }
                Text("Все данные  ↗", color = VitalColors.mint, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable { onOpenData(null) }.padding(5.dp))
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeCategory(Modifier.weight(1f), "Анализы", "Результаты и показатели", Color(0xFF5579A8), "A") { onOpenData("Лабораторный результат") }
                    HomeCategory(Modifier.weight(1f), "Препараты", "Названия и дозировки", VitalColors.terracotta, "+") { onOpenData("Препарат или добавка") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeCategory(Modifier.weight(1f), "Питание", "Рацион и привычки", VitalColors.success, "N") { onOpenData("Питание") }
                    HomeCategory(Modifier.weight(1f), "Самочувствие", "Симптомы и заметки", VitalColors.violet, "心") { onOpenData("Самочувствие") }
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(VitalColors.surface)
                    .border(1.dp, VitalColors.border, RoundedCornerShape(20.dp)).clickable { onOpenData(null) }.padding(17.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(43.dp).clip(RoundedCornerShape(14.dp)).background(VitalColors.surfaceSoft), contentAlignment = Alignment.Center) {
                    Text("+", color = VitalColors.mint, fontSize = 25.sp, fontWeight = FontWeight.Light)
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Добавить первую запись", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                    Text("Только то, чем ты хочешь поделиться", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Text("→", color = VitalColors.mint, fontSize = 20.sp)
            }
        }

        item {
            Text(
                "Твои данные принадлежат тебе. VITAL не придумывает показатели и не делает выводы без оснований.",
                color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun HomeMetric(modifier: Modifier, label: String, value: String, detail: String, tint: Color) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(VitalColors.surface)
            .border(1.dp, VitalColors.border, RoundedCornerShape(20.dp)).padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(label, color = tint, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(value, color = VitalColors.textPrimary, fontSize = 29.sp, lineHeight = 31.sp, fontWeight = FontWeight.SemiBold)
        Text(detail, color = VitalColors.textMuted, fontSize = 10.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun HomeCategory(modifier: Modifier, title: String, detail: String, tint: Color, mark: String, onClick: () -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp)).background(VitalColors.surface)
            .border(1.dp, VitalColors.border.copy(alpha = .8f), RoundedCornerShape(20.dp))
            .clickable { onClick() }.padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(35.dp).clip(RoundedCornerShape(12.dp)).background(tint.copy(alpha = .12f)), contentAlignment = Alignment.Center) {
                Text(mark, color = tint, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.weight(1f))
            Text("↗", color = VitalColors.textMuted, fontSize = 16.sp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
            Text(detail, color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall, minLines = 1)
        }
    }
}

@Composable
private fun HeroSignalArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val c = androidx.compose.ui.geometry.Offset(size.width * .55f, size.height * .43f)
        val r = size.minDimension
        drawCircle(Brush.radialGradient(listOf(Color(0xFFD8E68B).copy(alpha = .42f), Color(0xFF9FC3A5).copy(alpha = .17f), Color.Transparent), c, r * .52f), r * .52f, c)
        for (i in 0..3) {
            drawCircle(Color.White.copy(alpha = .12f - i * .018f), r * (.22f + i * .105f), c, style = Stroke(width = 1.dp.toPx()))
        }
        val wave = Path().apply {
            moveTo(size.width * .05f, size.height * .55f)
            cubicTo(size.width * .22f, size.height * .18f, size.width * .33f, size.height * .82f, size.width * .49f, size.height * .48f)
            cubicTo(size.width * .63f, size.height * .18f, size.width * .76f, size.height * .72f, size.width * .98f, size.height * .35f)
        }
        drawPath(wave, Brush.linearGradient(listOf(Color(0xFFD8E68B), Color.White.copy(alpha = .45f))), style = Stroke(width = 2.dp.toPx()))
        drawCircle(Color(0xFFD8E68B), 3.dp.toPx(), androidx.compose.ui.geometry.Offset(size.width * .49f, size.height * .48f))
        drawCircle(Color.White.copy(alpha = .75f), 2.dp.toPx(), androidx.compose.ui.geometry.Offset(size.width * .77f, size.height * .24f))
    }
}

@Composable
private fun PreviewSignalGraph(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        for (i in 1..3) {
            val y = size.height * i / 4f
            drawLine(Color(0xFFB8C5B8).copy(alpha = .55f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1.dp.toPx())
        }
        val points = listOf(.68f, .61f, .7f, .43f, .52f, .34f, .48f, .26f, .39f, .2f, .3f)
        val path = Path().apply {
            points.forEachIndexed { index, value ->
                val x = size.width * index / (points.size - 1)
                val y = size.height * value
                if (index == 0) moveTo(x, y) else {
                    val previousX = size.width * (index - 1) / (points.size - 1)
                    val previousY = size.height * points[index - 1]
                    val middle = (previousX + x) / 2f
                    cubicTo(middle, previousY, middle, y, x, y)
                }
            }
        }
        drawPath(path, Color(0xFF477764), style = Stroke(width = 2.5.dp.toPx()))
        val lastX = size.width
        val lastY = size.height * points.last()
        drawCircle(Color(0xFF477764).copy(alpha = .14f), 9.dp.toPx(), androidx.compose.ui.geometry.Offset(lastX, lastY))
        drawCircle(Color(0xFF477764), 4.dp.toPx(), androidx.compose.ui.geometry.Offset(lastX, lastY))
    }
}
