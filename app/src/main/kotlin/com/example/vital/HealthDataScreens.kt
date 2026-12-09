package com.example.vital

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HealthScreen(modifier: Modifier, onOpenData: () -> Unit) {
    LazyColumn(
        modifier.fillMaxSize().background(VitalColors.background).padding(horizontal = 19.dp),
        verticalArrangement = Arrangement.spacedBy(19.dp),
        contentPadding = PaddingValues(top = 21.dp, bottom = 34.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("VITAL / HEALTH OVERVIEW", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                    Text("Здоровье", color = VitalColors.textPrimary, style = MaterialTheme.typography.displayLarge)
                    Text("Спокойный взгляд на важное.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                }
                AiOrb(orbSize = 58.dp)
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(27.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF173B32), Color(0xFF315F4D), Color(0xFF527C6C))))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("HEALTH STATUS", color = Color.White.copy(alpha = .7f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
                    Spacer(Modifier.weight(1f))
                    Text("ЛИЧНАЯ СВОДКА", color = VitalColors.lime, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("Твоя история ещё начинается.", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                Text("Здесь со временем появятся подтверждённые показатели, важные изменения и связи между записями.", color = Color.White.copy(alpha = .8f), style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(VitalColors.lime))
                    Text("ДАННЫХ ПОКА НЕДОСТАТОЧНО ДЛЯ ОЦЕНКИ", color = VitalColors.lime, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = .4.sp)
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(Color.White.copy(alpha = .13f))
                        .clickable { onOpenData() }.padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Добавить медицинскую запись", Modifier.weight(1f), color = Color.White, style = MaterialTheme.typography.labelLarge)
                    Text("↗", color = VitalColors.lime, fontSize = 20.sp)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HealthStat(Modifier.weight(1f), "ЗАПИСИ", "—", "нет записей", VitalColors.turquoise)
                HealthStat(Modifier.weight(1f), "ИЗМЕРЕНИЯ", "—", "нет измерений", VitalColors.terracotta)
                HealthStat(Modifier.weight(1f), "ТРЕНДЫ", "—", "пока рано", VitalColors.violet)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("LONGITUDINAL VIEW", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                Text("Динамика во времени", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                Text("Графики будут строиться только по твоим фактическим измерениям.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp)).background(VitalColors.surface)
                    .border(1.dp, VitalColors.border, RoundedCornerShape(23.dp)).padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("ОБЗОР ПОКАЗАТЕЛЕЙ", Modifier.weight(1f), color = VitalColors.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .9.sp)
                    Text("НЕТ ДАННЫХ", color = VitalColors.warning, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
                Canvas(Modifier.fillMaxWidth().height(116.dp)) {
                    for (i in 0..3) {
                        val y = size.height * i / 3f
                        drawLine(VitalColors.border, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                    }
                    drawLine(VitalColors.turquoise.copy(alpha = .45f), Offset(0f, size.height * .5f), Offset(size.width, size.height * .5f), 1.5.dp.toPx(), pathEffect = null)
                }
                Text("Добавь измерения, чтобы увидеть персональные графики с датами, единицами и референсными диапазонами.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("CHRONOLOGY", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                        Text("Лента здоровья", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                    }
                    Text("Все записи  ↗", color = VitalColors.mint, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clickable { onOpenData() }.padding(5.dp))
                }
                EmptyState("История пока пуста", "Добавленные анализы, измерения, препараты и заметки появятся здесь в хронологическом порядке.", "Перейти к данным", onOpenData)
            }
        }
        item {
            Text("VITAL не выставляет диагнозы по отсутствующим данным и отделяет подтверждённые факты от предположений.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun HealthStat(modifier: Modifier, title: String, value: String, detail: String, tint: Color) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(18.dp)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, color = tint, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
        Text(value, color = VitalColors.textPrimary, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
        Text(detail, color = VitalColors.textMuted, fontSize = 9.sp, lineHeight = 12.sp)
    }
}

@Composable
fun DataScreen(modifier: Modifier) {
    var showAdd by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf("") }
    LazyColumn(
        modifier.fillMaxSize().background(VitalColors.background).padding(horizontal = 19.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(top = 22.dp, bottom = 34.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("VITAL / YOUR LIBRARY", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                Text("Данные", color = VitalColors.textPrimary, style = MaterialTheme.typography.displayLarge)
                Text("Твоя личная библиотека. Всё под твоим контролем.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(VitalColors.surface)
                    .border(1.dp, VitalColors.border, RoundedCornerShape(24.dp)).padding(17.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ЛИЧНЫЙ АРХИВ", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("Сохраняй важное", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                    Text("Документы, результаты, назначения и заметки.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Box(Modifier.size(55.dp).clip(RoundedCornerShape(18.dp)).background(VitalColors.surfaceSoft), contentAlignment = Alignment.Center) {
                    VitalTabIcon(3, true)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LibraryTile(Modifier.weight(1f), "＋", "Добавить вручную", "Запись или показатель", VitalColors.mint) { showAdd = true }
                LibraryTile(Modifier.weight(1f), "▧", "Импортировать", "Фото или документ", VitalColors.blue) { showAdd = true }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("COLLECTION", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                    Text("Твои материалы", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                }
                Text("0 ITEMS", color = VitalColors.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
            }
        }
        item { EmptyState("Здесь пока чисто", "Добавь первый файл или запись. Перед сохранением распознанные значения должны быть проверены и подтверждены тобой.") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("БЫСТРЫЕ ТИПЫ ЗАПИСЕЙ", color = VitalColors.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .9.sp)
                LibraryTypeRow("Лабораторный результат", "Значение, единица, дата и референс", VitalColors.blue) { chosen = "Лабораторный результат"; showAdd = true }
                LibraryTypeRow("Препарат или добавка", "Название, дозировка и схема приёма", VitalColors.terracotta) { chosen = "Препарат или добавка"; showAdd = true }
                LibraryTypeRow("Измерение", "Например, вес или давление", VitalColors.turquoise) { chosen = "Измерение"; showAdd = true }
                LibraryTypeRow("Заметка о самочувствии", "Симптомы и личные наблюдения", VitalColors.violet) { chosen = "Заметка о самочувствии"; showAdd = true }
            }
        }
        item {
            Text("Файлы и записи хранятся отдельно от AI. Ты сам решаешь, какие из них разрешить использовать в ответах.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            containerColor = VitalColors.surface,
            title = { Text(if (chosen.isBlank()) "Что добавим?" else chosen, color = VitalColors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("Анализ или документ", "Препарат или добавку", "Показатель", "Запись о самочувствии", "Питание", "Данные устройства").forEach { item ->
                        Text((if (chosen == item) "✓  " else "") + item, color = if (chosen == item) VitalColors.mint else VitalColors.textSecondary, modifier = Modifier.fillMaxWidth().clickable { chosen = item }.padding(vertical = 10.dp))
                    }
                    Text("Форма сохранения будет следующим этапом. Сейчас запись ещё не сохраняется.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { showAdd = false }) { Text("Понятно", color = VitalColors.mint) } },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Закрыть", color = VitalColors.textSecondary) } }
        )
    }
}

@Composable
private fun LibraryTile(modifier: Modifier, symbol: String, title: String, detail: String, tint: Color, onClick: () -> Unit) {
    Column(modifier.clip(RoundedCornerShape(19.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(19.dp)).clickable { onClick() }.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(symbol, color = tint, fontSize = 24.sp, fontWeight = FontWeight.Medium)
        Text(title, color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
        Text(detail, color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun LibraryTypeRow(title: String, detail: String, tint: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(16.dp)).clickable { onClick() }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(tint))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
            Text(detail, color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Text("＋", color = tint, fontSize = 20.sp)
    }
}

@Composable
fun ProfileScreen(modifier: Modifier) {
    LazyColumn(
        modifier.fillMaxSize().background(VitalColors.background).padding(horizontal = 19.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp),
        contentPadding = PaddingValues(top = 22.dp, bottom = 34.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("VITAL / CONTROL CENTER", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                Text("Профиль", color = VitalColors.textPrimary, style = MaterialTheme.typography.displayLarge)
                Text("Настрой приложение под себя.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp)).background(Brush.linearGradient(listOf(Color(0xFF173B32), Color(0xFF315F4D)))).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(54.dp).clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
                    Text("V", color = VitalColors.lime, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Твоё пространство", color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Text("Локальный профиль · без обязательных полей", color = Color.White.copy(alpha = .72f), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item { ProfileGroup("AI И ПОДКЛЮЧЕНИЕ", listOf("AI-провайдер" to "API endpoint, модель и ключ доступа", "Персональный контекст" to "Разрешения на использование медицинских данных", "Источники ответов" to "Проверка фактов и качество источников")) }
        item { ProfileGroup("ВНЕШНИЙ ВИД", listOf("Тема оформления" to "Светлая, тёмная или системная", "Язык" to "Автоматически или вручную", "Регион медицины" to "Локальные рекомендации и единицы измерения")) }
        item { ProfileGroup("ПРИВАТНОСТЬ", listOf("Хранение данных" to "Контроль локальных записей", "Экспорт" to "Получить копию информации", "Удаление" to "Удалить записи и настройки")) }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp)).background(VitalColors.surfaceSoft).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ВАЖНО", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("API-подключение ещё не настроено", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                Text("Поле для ключа появится в разделе «AI-провайдер». Ключ нельзя вшивать в исходный код или публиковать в репозитории.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
            }
        }
        item { Text("VITAL  ·  PERSONAL HEALTH INTELLIGENCE", color = VitalColors.textMuted, fontSize = 9.sp, letterSpacing = 1.sp) }
    }
}

@Composable
private fun ProfileGroup(title: String, rows: List<Pair<String, String>>) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(title, color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(20.dp)).padding(horizontal = 15.dp)) {
            rows.forEachIndexed { index, pair ->
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(pair.first, color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                        Text(pair.second, color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("›", color = VitalColors.textMuted, fontSize = 23.sp)
                }
                if (index != rows.lastIndex) androidx.compose.material3.HorizontalDivider(color = VitalColors.border)
            }
        }
    }
}
