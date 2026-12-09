package com.example.vital

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(modifier: Modifier, onOpenAi: () -> Unit, onOpenData: () -> Unit, onOpenProfile: () -> Unit) {
    LazyColumn(
        modifier.fillMaxSize().background(VitalColors.background).padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 30.dp)
    ) {
        item { BrandHeader(onOpenProfile) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("ТВОЁ ЛИЧНОЕ ПРОСТРАНСТВО", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.35.sp)
                Text("Здоровье.\nПонятнее.", color = VitalColors.textPrimary, style = MaterialTheme.typography.displayLarge)
                Text("Твои данные, история и AI-помощник — в одной системе.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(androidx.compose.ui.graphics.Color(0xFF20283A), androidx.compose.ui.graphics.Color(0xFF192D32), androidx.compose.ui.graphics.Color(0xFF172720))))
                    .clickable { onOpenAi() }.padding(19.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("VITAL INTELLIGENCE", color = VitalColors.violet, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.25.sp)
                    Spacer(Modifier.weight(1f))
                    Text("✦", color = VitalColors.violet, fontSize = 19.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Твой личный\nAI-помощник", color = VitalColors.textPrimary, style = MaterialTheme.typography.headlineMedium)
                        Text("Разбирай анализы, препараты и медицинскую информацию.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    AiOrb(orbSize = 82.dp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("Открыть VITAL AI", color = VitalColors.violet, style = MaterialTheme.typography.labelLarge)
                    Text("↗", color = VitalColors.violet)
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SectionHeading("Твоя картина здоровья")
                    Text("Начни с тех данных, которые важны тебе.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Text("01", color = VitalColors.textMuted, style = MaterialTheme.typography.labelMedium)
            }
        }
        item {
            SurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("ТВОЯ ИСТОРИЯ ПОКА ПУСТА", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                        Spacer(Modifier.weight(1f))
                        Text("＋", color = VitalColors.turquoise, fontSize = 20.sp)
                    }
                    Text("Собери свою историю здоровья", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                    Text("Добавь анализы, препараты или показатели. VITAL поможет хранить их по датам и разбираться в изменениях.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                    PrimaryAction("Добавить первые данные", onOpenData)
                }
            }
        }
        item { SectionHeading("Пространство здоровья", "Все данные", onOpenData) }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                CategoryRow("Анализы и обследования", "Результаты, документы и динамика", onOpenData)
                CategoryRow("Препараты и добавки", "Состав, дозировки и история приёма", onOpenData)
                CategoryRow("Питание и нутриенты", "Рацион и пищевые привычки", onOpenData)
                CategoryRow("Показатели и самочувствие", "Измерения, симптомы и заметки", onOpenData)
            }
        }
        item {
            SurfaceCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("✧", color = VitalColors.violet, fontSize = 20.sp)
                        Spacer(Modifier.width(8.dp))
                        Text("УМНЫЕ НАБЛЮДЕНИЯ", color = VitalColors.violet, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                    }
                    Text("Здесь появятся важные изменения", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                    Text("Когда накопятся записи, VITAL сможет показывать динамику и возможные закономерности — с указанием того, что известно, а что пока только предполагается.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Text("Ты сам решаешь, какие данные хранить в VITAL.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
        }
    }
}