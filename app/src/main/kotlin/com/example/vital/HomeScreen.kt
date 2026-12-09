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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(modifier: Modifier, onOpenAi: () -> Unit, onOpenData: () -> Unit, onOpenProfile: () -> Unit) {
    LazyColumn(
        modifier.fillMaxSize().background(VitalColors.background).padding(horizontal=20.dp),
        verticalArrangement=Arrangement.spacedBy(21.dp),
        contentPadding=PaddingValues(top=17.dp,bottom=30.dp)
    ) {
        item { BrandHeader(onOpenProfile) }
        item {
            Column(verticalArrangement=Arrangement.spacedBy(7.dp)) {
                Text("СРЕДА, 9 ДЕКАБРЯ",color=VitalColors.textMuted,style=MaterialTheme.typography.labelMedium)
                Text("Здоровье — это история.",color=VitalColors.textPrimary,style=MaterialTheme.typography.displayLarge)
                Text("Собирай её постепенно. VITAL поможет увидеть связи и изменения.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp)).background(VitalColors.mint).clickable{onOpenAi()}.padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Text("VITAL INTELLIGENCE",color=Color.White.copy(alpha=.78f),style=MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.weight(1f))
                    AiOrb(orbSize=58.dp)
                }
                Text("Понимай больше о своём здоровье.",color=Color.White,style=MaterialTheme.typography.headlineMedium)
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                    Text("Задать вопрос",color=Color.White,style=MaterialTheme.typography.labelLarge)
                    Text("↗",color=VitalColors.lime,fontSize=18.sp)
                }
            }
        }
        item {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                    SectionHeading("Твоя картина здоровья")
                    Text("Пока без записей — начни с важного.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(21.dp)).background(VitalColors.surface).padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Text("01",color=VitalColors.mint,fontSize=13.sp,fontWeight=androidx.compose.ui.text.font.FontWeight.SemiBold)
                    Spacer(Modifier.width(9.dp))
                    Text("ТВОЯ ИСТОРИЯ НАЧИНАЕТСЯ ЗДЕСЬ",color=VitalColors.textMuted,style=MaterialTheme.typography.labelMedium)
                }
                Text("Добавь первую запись",color=VitalColors.textPrimary,style=MaterialTheme.typography.titleLarge)
                Text("Анализ, препарат, измерение или заметку о самочувствии. Только то, чем ты хочешь поделиться.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodyMedium)
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(VitalColors.surfaceSoft).clickable{onOpenData()}.padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text("Добавить данные",color=VitalColors.mint,style=MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.weight(1f))
                    Text("＋",color=VitalColors.mint,fontSize=20.sp)
                }
            }
        }
        item { SectionHeading("Твоё пространство","Все данные",onOpenData) }
        item {
            Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                CategoryRow("Анализы и обследования","Результаты, документы и динамика",onOpenData)
                CategoryRow("Препараты и добавки","Состав, дозировки и история приёма",onOpenData)
                CategoryRow("Питание и нутриенты","Рацион и пищевые привычки",onOpenData)
                CategoryRow("Показатели и самочувствие","Измерения, симптомы и заметки",onOpenData)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().padding(top=2.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                Text("СО ВРЕМЕНЕМ",color=VitalColors.turquoise,style=MaterialTheme.typography.labelMedium)
                Text("Здесь появится твоя динамика.",color=VitalColors.textPrimary,style=MaterialTheme.typography.titleLarge)
                Text("Графики и наблюдения будут строиться на твоих записях. Никаких придуманных значений или диагнозов.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodySmall)
            }
        }
        item { Text("Ты контролируешь свои данные и решаешь, что хранить.",color=VitalColors.textMuted,style=MaterialTheme.typography.bodySmall) }
    }
}
