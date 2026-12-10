package com.example.vital

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@Composable
fun HomeScreen(
    modifier: Modifier,
    onOpenAi: () -> Unit,
    onOpenNutrition: () -> Unit,
    onOpenData: (String?) -> Unit,
    onOpenProfile: () -> Unit
) {
    val context = LocalContext.current
    val archiveRead = remember { HealthMemoryStore.loadResult(context) }
    val nutritionRead = remember { NutritionStore.loadResult(context) }
    val records = archiveRead.getOrDefault(emptyList())
    val today = LocalDate.now().toString()
    val todayNutrition = nutritionRead.getOrDefault(NutritionSnapshot())
    val todayEntries = todayNutrition.entries.filter { it.date == today }
    val calories = todayEntries.sumOf { it.calories }
    val protein = todayEntries.sumOf { it.protein }
    val carbs = todayEntries.sumOf { it.carbs }
    val fat = todayEntries.sumOf { it.fat }
    val target = NutritionCalculator.targets(todayNutrition.profile)
    val measurements = records.count { it.category.contains("Измерение", true) }
    val latest = records.firstOrNull()

    LazyColumn(
        modifier.fillMaxSize().background(VitalColors.background).padding(horizontal = 19.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 32.dp)
    ) {
        item { BrandHeader(onOpenProfile) }
        item {
            PageHeader(
                "ТВОЙ ДЕНЬ · ${LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("d MMMM", java.util.Locale("ru")))}",
                "Главная",
                "Коротко о том, что происходит сегодня."
            )
        }
        if (archiveRead.isFailure || nutritionRead.isFailure) item {
            Text(
                "Часть личных данных сейчас недоступна. Архивы не считаются пустыми и не изменяются. Проверь разделы «Здоровье» и «Питание».",
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(VitalColors.surface)
                    .border(1.dp, VitalColors.critical.copy(alpha = .35f), RoundedCornerShape(14.dp)).padding(13.dp),
                color = VitalColors.critical, style = MaterialTheme.typography.bodySmall
            )
        }
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(VitalColors.surface)
                    .border(1.dp, VitalColors.border, RoundedCornerShape(22.dp)).padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("ПИТАНИЕ СЕГОДНЯ", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = .8.sp)
                        Text(if (target == null) "Дневник питания" else "$calories / ${target.calories} ккал",
                            color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                    }
                    Text("Открыть  →", Modifier.clickable { onOpenNutrition() }.padding(5.dp), color = VitalColors.mint, style = MaterialTheme.typography.labelLarge)
                }
                val progress = if (target != null) (calories.toFloat() / target.calories.coerceAtLeast(1)).coerceIn(0f, 1f) else 0f
                Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(20.dp)).background(VitalColors.surfaceSoft)) {
                    Box(Modifier.fillMaxWidth(progress).fillMaxHeight().clip(RoundedCornerShape(20.dp)).background(VitalColors.mint))
                }
                if (target == null) {
                    Text("Задай цели КБЖУ и добавляй продукты в течение дня.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        HomeMacro("БЕЛКИ", protein, target.protein, VitalColors.blue)
                        HomeMacro("ЖИРЫ", fat, target.fat, VitalColors.terracotta)
                        HomeMacro("УГЛЕВОДЫ", carbs, target.carbs, VitalColors.success)
                    }
                }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(VitalColors.surfaceSoft)
                    .clickable { onOpenAi() }
                    .padding(horizontal = 15.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("НУЖНА ПОМОЩЬ?", color = VitalColors.turquoise, style = MaterialTheme.typography.labelSmall, letterSpacing = .8.sp)
                    Text("Спросить VITAL AI", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                    Text("Откроется личный диалог", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Text("→", color = VitalColors.mint, fontSize = 23.sp)
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(VitalColors.surface)
                    .border(1.dp, VitalColors.border, RoundedCornerShape(22.dp)).padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("ЗДОРОВЬЕ И ЗАПИСИ", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = .8.sp)
                        Text("Твоя личная история", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                    }
                    Text("Открыть  →", Modifier.clickable { onOpenData(null) }.padding(5.dp), color = VitalColors.mint, style = MaterialTheme.typography.labelLarge)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HomeCount(Modifier.weight(1f), records.size.toString(), "записей")
                    HomeCount(Modifier.weight(1f), measurements.toString(), "измерений")
                }
                if (latest != null) {
                    androidx.compose.material3.HorizontalDivider(color = VitalColors.border)
                    Text("ПОСЛЕДНЯЯ ЗАПИСЬ", color = VitalColors.textMuted, style = MaterialTheme.typography.labelMedium)
                    Text(latest.title, color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                    Text(listOf(latest.date, latest.value, latest.unit, latest.category).filter { it.isNotBlank() }.joinToString(" · "),
                        color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                } else {
                    Text("Добавь анализ, измерение, препарат или личную заметку — всё будет собрано в одной библиотеке.",
                        color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    Text("Добавить измерение  →", Modifier.clickable { onOpenData("Измерение") }.padding(vertical = 3.dp),
                        color = VitalColors.mint, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        item {
            Text("Твои записи остаются в зашифрованном локальном архиве. AI не получает их автоматически.",
                color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun HomeMacro(label: String, value: Double, target: Int, tint: Color) {
    Column(Modifier.widthIn(min = 70.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = tint, style = MaterialTheme.typography.labelMedium)
        Text("${if (value % 1.0 == 0.0) value.toInt() else "%.1f".format(java.util.Locale.US, value)} / $target г",
            color = VitalColors.textPrimary, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun HomeCount(modifier: Modifier, value: String, label: String) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(VitalColors.background).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(value, color = VitalColors.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        Text(label, color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
    }
}
