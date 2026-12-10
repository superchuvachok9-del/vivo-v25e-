package com.example.vital

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate

@Composable
fun HomeScreen(modifier: Modifier, onOpenAi: () -> Unit, onOpenNutrition: () -> Unit, onOpenData: (String?) -> Unit, onOpenProfile: () -> Unit) {
    val context = LocalContext.current
    val archiveRead = remember { HealthMemoryStore.loadResult(context) }
    val nutritionRead = remember { NutritionStore.loadResult(context) }
    val records = archiveRead.getOrDefault(emptyList())
    val today = LocalDate.now().toString()
    val nutrition = nutritionRead.getOrDefault(NutritionSnapshot())
    val entries = nutrition.entries.filter { it.date == today }
    val calories = entries.sumOf { it.calories }
    val protein = entries.sumOf { it.protein }
    val carbs = entries.sumOf { it.carbs }
    val fat = entries.sumOf { it.fat }
    val target = NutritionCalculator.targets(nutrition.profile)
    val measurements = records.count { it.category.contains("Измерение", true) }
    val latest = records.firstOrNull()
    val progress = if (target != null) (calories.toFloat() / target.calories.coerceAtLeast(1)).coerceIn(0f, 1f) else 0f
    val dateLabel = LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("EEEE, d MMMM", java.util.Locale("ru")))

    LazyColumn(modifier.fillMaxSize().background(VitalColors.background), verticalArrangement = Arrangement.spacedBy(21.dp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 17.dp, bottom = 34.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("vital", color = VitalColors.textPrimary, fontSize = 27.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.2).sp)
                    Text(dateLabel.replaceFirstChar { it.uppercase() }, color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Box(Modifier.size(42.dp).clip(CircleShape).background(VitalColors.surface).clickable { onOpenProfile() }, contentAlignment = Alignment.Center) { VitalTabIcon(4, false) }
            }
        }
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF173B32), Color(0xFF285A49), Color(0xFF46735B)))).padding(20.dp)) {
                Canvas(Modifier.matchParentSize()) {
                    drawCircle(Color(0xFFB7D58A).copy(alpha=.10f), size.minDimension*.47f, androidx.compose.ui.geometry.Offset(size.width*.94f,size.height*.08f))
                    drawCircle(Color(0xFFB7D58A).copy(alpha=.07f), size.minDimension*.32f, androidx.compose.ui.geometry.Offset(size.width*.98f,size.height*.12f), style=Stroke(1.dp.toPx()))
                }
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("ТВОЙ РИТМ СЕГОДНЯ", color=Color(0xFFBFD6B1), fontSize=10.sp, fontWeight=FontWeight.SemiBold, letterSpacing=1.5.sp)
                            Text("День складывается\nиз маленьких шагов.", color=Color.White, fontSize=22.sp, lineHeight=28.sp, fontWeight=FontWeight.SemiBold)
                        }
                        DailyCalorieDial(progress, target != null)
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha=.16f)))
                    Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(3.dp)) {
                            Text(if(target==null) "ПИТАНИЕ" else "ЭНЕРГИЯ", color=Color(0xFFBFD6B1), fontSize=9.sp, letterSpacing=1.1.sp)
                            Text(if(target==null) "Настрой ориентир" else "$calories из \${target.calories} ккал", color=Color.White, fontSize=16.sp, fontWeight=FontWeight.SemiBold)
                        }
                        Text("Открыть дневник ↗", Modifier.clip(RoundedCornerShape(13.dp)).background(Color.White.copy(alpha=.13f)).clickable{onOpenNutrition()}.padding(horizontal=13.dp,vertical=11.dp),
                            color=Color.White, style=MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(9.dp)) {
                MacroMini(Modifier.weight(1f),"БЕЛКИ",protein,target?.protein,Color(0xFF6D8FB7))
                MacroMini(Modifier.weight(1f),"ЖИРЫ",fat,target?.fat,Color(0xFFC9876B))
                MacroMini(Modifier.weight(1f),"УГЛЕВОДЫ",carbs,target?.carbs,Color(0xFF789B72))
            }
        }
        item {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement=Arrangement.spacedBy(3.dp)) {
                    Text("ТВОЯ ИСТОРИЯ",color=VitalColors.turquoise,fontSize=10.sp,fontWeight=FontWeight.SemiBold,letterSpacing=1.3.sp)
                    Text("Здоровье в фокусе",color=VitalColors.textPrimary,style=MaterialTheme.typography.headlineSmall)
                }
                Text("Вся история ↗",Modifier.clickable{onOpenData(null)}.padding(7.dp),color=VitalColors.mint,style=MaterialTheme.typography.labelMedium)
            }
        }
        item {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(VitalColors.surface).padding(17.dp),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text(if(latest==null) "Начни свою историю" else latest.title,color=VitalColors.textPrimary,style=MaterialTheme.typography.titleLarge)
                    Text(if(latest==null) "Показатели, анализы и заметки соберутся в единую хронологию." else listOf(latest.date,latest.value,latest.unit,latest.category).filter{it.isNotBlank()}.joinToString(" · "),
                        color=VitalColors.textSecondary,style=MaterialTheme.typography.bodySmall)
                    Text(if(latest==null) "Добавить показатель ＋" else "Открыть библиотеку ↗",Modifier.clickable{onOpenData(if(latest==null)"Измерение" else null)}.padding(top=7.dp),color=VitalColors.mint,style=MaterialTheme.typography.labelLarge)
                }
                Column(horizontalAlignment=Alignment.End,verticalArrangement=Arrangement.spacedBy(4.dp)) {
                    Text(records.size.toString(),color=VitalColors.textPrimary,fontSize=28.sp,fontWeight=FontWeight.SemiBold)
                    Text("ЗАПИСЕЙ",color=VitalColors.textMuted,fontSize=9.sp,letterSpacing=1.sp)
                    Text(measurements.toString(),color=VitalColors.turquoise,fontSize=18.sp,fontWeight=FontWeight.SemiBold)
                    Text("ИЗМЕРЕНИЙ",color=VitalColors.textMuted,fontSize=9.sp,letterSpacing=.7.sp)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                QuickAction(Modifier.weight(1f),"＋","Записать","показатель"){onOpenData("Измерение")}
                QuickAction(Modifier.weight(1f),"✳","Обсудить","с VITAL AI"){onOpenAi()}
            }
        }
        if(archiveRead.isFailure||nutritionRead.isFailure) item {
            Text("Часть личных данных сейчас недоступна. Архивы не считаются пустыми и не изменяются.",
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(VitalColors.surface).padding(14.dp),color=VitalColors.critical,style=MaterialTheme.typography.bodySmall)
        }
        item { Text("Данные остаются в локальном зашифрованном архиве. AI не получает их автоматически.",color=VitalColors.textMuted,style=MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun DailyCalorieDial(progress:Float,configured:Boolean) {
    Box(Modifier.size(102.dp),contentAlignment=Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke=7.dp.toPx()
            drawArc(Color.White.copy(alpha=.18f),-90f,360f,false,style=Stroke(stroke,cap=StrokeCap.Round))
            if(configured) drawArc(Color(0xFFD8E68B),-90f,360f*progress,false,style=Stroke(stroke,cap=StrokeCap.Round))
        }
        Column(horizontalAlignment=Alignment.CenterHorizontally) {
            Text(if(configured) "\${(progress*100).toInt()}%" else "—",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.SemiBold)
            Text("ЦЕЛЬ",color=Color.White.copy(alpha=.7f),fontSize=8.sp,letterSpacing=1.sp)
        }
    }
}
@Composable
private fun MacroMini(modifier:Modifier,label:String,value:Double,target:Int?,tint:Color) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(VitalColors.surface).padding(12.dp),verticalArrangement=Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(tint))
        Text(label,color=VitalColors.textMuted,fontSize=9.sp,letterSpacing=.7.sp)
        Text(if(value%1.0==0.0)value.toInt().toString() else "%.1f".format(java.util.Locale.US,value),color=VitalColors.textPrimary,fontSize=18.sp,fontWeight=FontWeight.SemiBold)
        Text(if(target==null)"г сегодня" else "из $target г",color=VitalColors.textSecondary,fontSize=10.sp)
    }
}
@Composable
private fun QuickAction(modifier:Modifier,symbol:String,title:String,subtitle:String,onClick:()->Unit) {
    Row(modifier.clip(RoundedCornerShape(18.dp)).background(VitalColors.surfaceSoft).clickable{onClick()}.padding(horizontal=13.dp,vertical=14.dp),
        verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
        Text(symbol,color=VitalColors.mint,fontSize=20.sp)
        Column(verticalArrangement=Arrangement.spacedBy(1.dp)) { Text(title,color=VitalColors.textPrimary,style=MaterialTheme.typography.labelLarge); Text(subtitle,color=VitalColors.textSecondary,fontSize=10.sp) }
    }
}
