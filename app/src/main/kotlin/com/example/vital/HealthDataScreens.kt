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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HealthScreen(modifier: Modifier,onOpenData:()->Unit) {
    LazyColumn(modifier.fillMaxSize().background(VitalColors.background).padding(horizontal=20.dp),verticalArrangement=Arrangement.spacedBy(18.dp),contentPadding=PaddingValues(top=22.dp,bottom=30.dp)) {
        item { PageHeader("VITAL / HEALTH","Моё здоровье","Твоя история, показатели и наблюдения — в одном месте.") }
        item {
            Column(Modifier.fillMaxWidth().background(VitalColors.mint,androidx.compose.foundation.shape.RoundedCornerShape(22.dp)).padding(19.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text("ЛИЧНАЯ ИСТОРИЯ",color=Color.White.copy(alpha=.72f),style=MaterialTheme.typography.labelMedium)
                Text("Здесь всё начинается.",color=Color.White,style=MaterialTheme.typography.headlineMedium)
                Text("Добавляй только те сведения, которые хочешь отслеживать. VITAL сохранит даты, источники и историю изменений.",color=Color.White.copy(alpha=.85f),style=MaterialTheme.typography.bodyMedium)
                Text("Добавить данные  ↗",color=VitalColors.lime,style=MaterialTheme.typography.labelLarge,modifier=Modifier.clickable{onOpenData()}.padding(vertical=5.dp))
            }
        }
        item { SectionHeading("Твои категории") }
        item { Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
            CategoryRow("Анализы и обследования","Результаты и динамика во времени",onOpenData)
            CategoryRow("Лекарства и добавки","Приём, состав и дозировки",onOpenData)
            CategoryRow("Симптомы и самочувствие","Личные наблюдения и хронология",onOpenData)
            CategoryRow("Питание и нутриенты","Рацион и пищевые привычки",onOpenData)
            CategoryRow("Сон и активность","Данные устройств и ежедневная активность",onOpenData)
        } }
        item {
            Column(Modifier.fillMaxWidth().padding(top=3.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
                Text("АНАЛИТИКА",color=VitalColors.turquoise,style=MaterialTheme.typography.labelMedium)
                Text("Твоя динамика — без догадок.",color=VitalColors.textPrimary,style=MaterialTheme.typography.titleLarge)
                Text("Когда появятся измерения, графики будут показывать реальные изменения, единицы и подходящие референсные диапазоны.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodySmall)
            }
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
