package com.example.vital

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HealthScreen(modifier: Modifier,onOpenData:()->Unit) {
    LazyColumn(
        modifier.fillMaxSize().background(VitalColors.background).padding(horizontal=18.dp),
        verticalArrangement=Arrangement.spacedBy(17.dp),
        contentPadding=PaddingValues(top=20.dp,bottom=32.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(5.dp)) {
                    Text("VITAL / HEALTH",color=VitalColors.turquoise,style=MaterialTheme.typography.labelMedium,letterSpacing=1.sp)
                    Text("Моё здоровье",color=VitalColors.textPrimary,style=MaterialTheme.typography.headlineLarge)
                    Text("Твоя история в одном месте.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodyMedium)
                }
                AiOrb(orbSize=52.dp)
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(27.dp))
                    .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF173F35),VitalColors.mint,Color(0xFF547C70))))
                    .padding(20.dp),
                verticalArrangement=Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Text("ТВОЯ КАРТА ЗДОРОВЬЯ",color=Color.White.copy(alpha=.72f),style=MaterialTheme.typography.labelMedium,letterSpacing=1.sp)
                    Spacer(Modifier.weight(1f))
                    Text("01 / OVERVIEW",color=Color.White.copy(alpha=.55f),fontSize=9.sp,fontWeight=androidx.compose.ui.text.font.FontWeight.SemiBold)
                }
                Text("Целостная картина. Без догадок.",color=Color.White,style=MaterialTheme.typography.headlineMedium)
                Text("Собирай важные сведения постепенно. VITAL поможет связать записи во времени и увидеть изменения, когда для этого появятся данные.",color=Color.White.copy(alpha=.82f),style=MaterialTheme.typography.bodyMedium)
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(7.dp).clip(androidx.compose.foundation.shape.CircleShape).background(VitalColors.lime))
                    Text("ЛИЧНАЯ ИСТОРИЯ ЕЩЁ НЕ ЗАПОЛНЕНА",color=VitalColors.lime,fontSize=9.sp,fontWeight=androidx.compose.ui.text.font.FontWeight.SemiBold,letterSpacing=.45.sp)
                }
                Box(
                    Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(15.dp))
                        .background(Color.White.copy(alpha=.12f)).clickable{onOpenData()}.padding(horizontal=15.dp,vertical=13.dp)
                ) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text("Добавить первую запись",color=Color.White,style=MaterialTheme.typography.labelLarge,modifier=Modifier.weight(1f))
                        Text("↗",color=VitalColors.lime,fontSize=20.sp)
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f).clip(androidx.compose.foundation.shape.RoundedCornerShape(19.dp)).background(VitalColors.surface).padding(14.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    Text("ЗАПИСИ",color=VitalColors.turquoise,style=MaterialTheme.typography.labelMedium)
                    Text("—",color=VitalColors.textPrimary,fontSize=27.sp,fontWeight=androidx.compose.ui.text.font.FontWeight.SemiBold)
                    Text("пока нет данных",color=VitalColors.textMuted,style=MaterialTheme.typography.bodySmall)
                }
                Column(Modifier.weight(1f).clip(androidx.compose.foundation.shape.RoundedCornerShape(19.dp)).background(VitalColors.surface).padding(14.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                    Text("ПОКАЗАТЕЛИ",color=VitalColors.terracotta,style=MaterialTheme.typography.labelMedium)
                    Text("—",color=VitalColors.textPrimary,fontSize=27.sp,fontWeight=androidx.compose.ui.text.font.FontWeight.SemiBold)
                    Text("появятся после добавления",color=VitalColors.textMuted,style=MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Column(verticalArrangement=Arrangement.spacedBy(5.dp)) {
                Text("ТВОЯ ИСТОРИЯ",color=VitalColors.turquoise,style=MaterialTheme.typography.labelMedium,letterSpacing=1.sp)
                Text("Из чего складывается здоровье",color=VitalColors.textPrimary,style=MaterialTheme.typography.titleLarge)
                Text("Выбирай только те категории, которые действительно нужны.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
                CategoryRow("Анализы и обследования","Результаты, документы и динамика",onOpenData)
                CategoryRow("Лекарства и добавки","Приём, состав и дозировки",onOpenData)
                CategoryRow("Самочувствие и симптомы","Наблюдения и личная хронология",onOpenData)
                CategoryRow("Питание и нутриенты","Рацион и пищевые привычки",onOpenData)
                CategoryRow("Сон и активность","Ежедневные показатели и устройства",onOpenData)
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(23.dp))
                    .background(VitalColors.surfaceSoft).padding(18.dp),
                verticalArrangement=Arrangement.spacedBy(9.dp)
            ) {
                Text("АНАЛИТИКА VITAL",color=VitalColors.turquoise,style=MaterialTheme.typography.labelMedium,letterSpacing=1.sp)
                Text("Тренды, которые основаны на фактах.",color=VitalColors.textPrimary,style=MaterialTheme.typography.titleLarge)
                androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().height(78.dp)) {
                    val y1=size.height*.68f
                    val y2=size.height*.34f
                    for(i in 0..2) drawLine(VitalColors.textMuted.copy(alpha=.18f),androidx.compose.ui.geometry.Offset(0f,size.height*(.2f+i*.3f)),androidx.compose.ui.geometry.Offset(size.width,size.height*(.2f+i*.3f)),1.dp.toPx())
                    drawLine(VitalColors.turquoise.copy(alpha=.45f),androidx.compose.ui.geometry.Offset(0f,y1),androidx.compose.ui.geometry.Offset(size.width,y1),2.dp.toPx())
                    drawCircle(VitalColors.turquoise.copy(alpha=.5f),4.dp.toPx(),androidx.compose.ui.geometry.Offset(size.width*.96f,y2))
                }
                Text("Графики появятся после добавления измерений. Они будут учитывать даты, единицы и референсные диапазоны.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Text("Ты контролируешь, какие сведения сохранять и какие из них разрешать использовать AI.",color=VitalColors.textMuted,style=MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun DataScreen(modifier: Modifier) {
    var showAdd by remember{mutableStateOf(false)}
    var chosen by remember{mutableStateOf("")}
    LazyColumn(modifier.fillMaxSize().background(VitalColors.background).padding(horizontal=20.dp),verticalArrangement=Arrangement.spacedBy(17.dp),contentPadding=PaddingValues(top=22.dp,bottom=30.dp)) {
        item { PageHeader("VITAL / LIBRARY","Твои данные","Личная библиотека медицинской информации.") }
        item {
            Column(Modifier.fillMaxWidth().background(VitalColors.mint,androidx.compose.foundation.shape.RoundedCornerShape(22.dp)).padding(19.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text("ЛИЧНАЯ БИБЛИОТЕКА",color=Color.White.copy(alpha=.72f),style=MaterialTheme.typography.labelMedium)
                Text("Всё важное — в одном месте.",color=Color.White,style=MaterialTheme.typography.headlineMedium)
                Text("Документы, анализы, препараты и заметки. Ты решаешь, что сохранять.",color=Color.White.copy(alpha=.85f),style=MaterialTheme.typography.bodySmall)
                Text("＋  Добавить данные",color=VitalColors.lime,style=MaterialTheme.typography.labelLarge,modifier=Modifier.clickable{showAdd=true}.padding(vertical=5.dp))
            }
        }
        if(chosen.isNotBlank()) item { Text("Выбрано: $chosen. Форма добавления будет подключена следующим этапом.",color=VitalColors.textMuted,style=MaterialTheme.typography.bodySmall) }
        item { SectionHeading("Библиотека") }
        item { EmptyState("Пока здесь пусто","Добавь документ, фотографию или запись вручную. Распознанные медицинские значения будут ждать твоего подтверждения.") }
        item { SectionHeading("Категории") }
        item { Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            CategoryRow("Анализы и документы","PDF, фото или ручной ввод"){showAdd=true}
            CategoryRow("Препараты и добавки","Название, вещество и дозировка"){showAdd=true}
            CategoryRow("Питание","Продукты, блюда и дневник"){showAdd=true}
            CategoryRow("Измерения","Давление, вес и другие показатели"){showAdd=true}
            CategoryRow("Симптомы и заметки","Наблюдения и личная хронология"){showAdd=true}
            CategoryRow("Устройства","Подключённые источники данных"){showAdd=true}
        } }
    }
    if(showAdd) AlertDialog(onDismissRequest={showAdd=false},containerColor=VitalColors.surface,title={Text("Что добавим?",color=VitalColors.textPrimary)},text={Column(verticalArrangement=Arrangement.spacedBy(5.dp)){listOf("Анализ или документ","Препарат или добавку","Показатель","Запись о самочувствии","Питание","Данные устройства").forEach{item->Text((if(chosen==item)"✓  " else "")+item,color=if(chosen==item)VitalColors.mint else VitalColors.textSecondary,modifier=Modifier.fillMaxWidth().clickable{chosen=item}.padding(vertical=10.dp))}}},confirmButton={TextButton(onClick={showAdd=false}){Text("Понятно",color=VitalColors.mint)}},dismissButton={TextButton(onClick={showAdd=false}){Text("Закрыть",color=VitalColors.textSecondary)}})
}

@Composable
fun ProfileScreen(modifier: Modifier) {
    LazyColumn(modifier.fillMaxSize().background(VitalColors.background).padding(horizontal=20.dp),verticalArrangement=Arrangement.spacedBy(18.dp),contentPadding=PaddingValues(top=22.dp,bottom=30.dp)) {
        item { PageHeader("VITAL / PERSONAL","Профиль","Настрой VITAL под себя и управляй своими данными.") }
        item { SurfaceCard { Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(52.dp).background(VitalColors.mint,androidx.compose.foundation.shape.RoundedCornerShape(16.dp)),contentAlignment=Alignment.Center){Text("v",color=Color.White,fontSize=25.sp)}
            Column(verticalArrangement=Arrangement.spacedBy(4.dp)){Text("Твоё пространство",color=VitalColors.textPrimary,style=MaterialTheme.typography.titleLarge);Text("Профиль необязателен. Заполняй только нужное.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodySmall)}
        } } }
        item { SectionHeading("Предпочтения") }
        item { Column(verticalArrangement=Arrangement.spacedBy(8.dp)){CategoryRow("Язык приложения","Автоматически по языку устройства · English fallback");CategoryRow("Регион медицины","Россия — приоритет первого релиза");CategoryRow("Уведомления","Напоминания и важные события")} }
        item { SectionHeading("AI и интеллектуальные функции") }
        item { Column(verticalArrangement=Arrangement.spacedBy(8.dp)){CategoryRow("AI-провайдеры","Подключение и выбор модели");CategoryRow("Персональный контекст","Какие сведения разрешено использовать");CategoryRow("Источники и достоверность","Проверка медицинских утверждений")} }
        item { SectionHeading("Приватность и данные") }
        item { Column(verticalArrangement=Arrangement.spacedBy(8.dp)){CategoryRow("Доступ к данным","Контроль разрешений и передачи контекста");CategoryRow("Резервная копия","Синхронизация и восстановление");CategoryRow("Экспорт данных","Получить копию своих записей");CategoryRow("Удаление данных","Управление сохранённой информацией")} }
        item { Text("Настройки будут подключаться по мере реализации соответствующих функций. Пока приложение не передаёт медицинские данные внешнему AI-сервису.",color=VitalColors.textMuted,style=MaterialTheme.typography.bodySmall) }
    }
}
