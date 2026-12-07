package com.example.vital
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable fun HealthScreen(modifier:Modifier,onOpenData:()->Unit){
 LazyColumn(modifier.fillMaxSize().background(VitalColors.background).padding(horizontal=22.dp),verticalArrangement=Arrangement.spacedBy(19.dp),contentPadding=PaddingValues(top=22.dp,bottom=28.dp)){
  item{PageHeader("VITAL / HEALTH","Моё здоровье","История, показатели и наблюдения — в одном месте.")}
  item{EmptyState("Твоя история здоровья начнётся здесь","Добавляй только те сведения, которые хочешь отслеживать. VITAL будет хранить их по датам и помогать замечать изменения.","Добавить данные",onOpenData)}
  item{SectionHeading("Что можно отслеживать")}
  item{Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
   CategoryRow("Анализы и обследования","Результаты и изменения во времени",onOpenData)
   CategoryRow("Лекарства и добавки","Приём, состав и дозировки",onOpenData)
   CategoryRow("Симптомы и самочувствие","Личные наблюдения и временная шкала",onOpenData)
   CategoryRow("Питание и нутриенты","Рацион и привычки",onOpenData)
   CategoryRow("Сон и активность","Данные устройств и ежедневная активность",onOpenData)
  }}
  item{Text("VITAL не придумывает показатели и не делает выводы без достаточных данных.",color=VitalColors.textMuted,style=androidx.compose.material3.MaterialTheme.typography.bodySmall)}
 }
}

@Composable fun DataScreen(modifier:Modifier){
 var showAdd by remember{mutableStateOf(false)}
 var chosen by remember{mutableStateOf("")}
 LazyColumn(modifier.fillMaxSize().background(VitalColors.background).padding(horizontal=22.dp),verticalArrangement=Arrangement.spacedBy(17.dp),contentPadding=PaddingValues(top=22.dp,bottom=28.dp)){
  item{PageHeader("VITAL / LIBRARY","Твои данные","Ты выбираешь, что добавлять и хранить.")}
  item{PrimaryAction(label = "＋   Добавить данные", onClick = { showAdd = true })}
  if(chosen.isNotBlank()) item{Text("Выбрано: $chosen · форма добавления будет подключена следующим этапом.",color=VitalColors.textMuted,style=androidx.compose.material3.MaterialTheme.typography.bodySmall)}
  item{SectionHeading("Библиотека")}
  item{EmptyState("Пока здесь пусто","Добавь документ, фотографию или запись вручную. Распознанные медицинские значения будут ждать твоего подтверждения.")}
  item{SectionHeading("Категории")}
  item{Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
   CategoryRow("Анализы и документы","PDF, фото или ручной ввод"){showAdd=true}
   CategoryRow("Препараты и добавки","Название, действующее вещество, дозировка"){showAdd=true}
   CategoryRow("Питание","Продукты, блюда и дневник"){showAdd=true}
   CategoryRow("Измерения","Давление, вес и другие показатели"){showAdd=true}
   CategoryRow("Симптомы и заметки","Наблюдения и личная хронология"){showAdd=true}
   CategoryRow("Устройства","Подключённые источники данных"){showAdd=true}
  }}
 }
 if(showAdd)AlertDialog(onDismissRequest={showAdd=false},containerColor=VitalColors.surface,title={Text("Что добавим?",color=VitalColors.textPrimary)},text={Column(verticalArrangement=Arrangement.spacedBy(5.dp)){
  listOf("Анализ или документ","Препарат или добавку","Показатель","Запись о самочувствии","Питание","Данные устройства").forEach{item->Text((if(chosen==item)"✓  " else "")+item,color=if(chosen==item)VitalColors.accent else VitalColors.textSecondary,modifier=Modifier.fillMaxWidth().clickable{chosen=item}.padding(vertical=10.dp))}
 }},confirmButton={TextButton(onClick={showAdd=false}){Text("Понятно",color=VitalColors.accent)}},dismissButton={TextButton(onClick={showAdd=false}){Text("Закрыть",color=VitalColors.textSecondary)}})
}

@Composable fun ProfileScreen(modifier:Modifier){
 LazyColumn(modifier.fillMaxSize().background(VitalColors.background).padding(horizontal=22.dp),verticalArrangement=Arrangement.spacedBy(18.dp),contentPadding=PaddingValues(top=22.dp,bottom=28.dp)){
  item{PageHeader("VITAL / PERSONAL","Профиль","Настройки приложения и контроль данных.")}
  item{SurfaceCard{Column(verticalArrangement=Arrangement.spacedBy(6.dp)){Text("ЛИЧНОЕ ПРОСТРАНСТВО",color=VitalColors.mint,style=androidx.compose.material3.MaterialTheme.typography.labelMedium,letterSpacing=1.sp);Text("Профиль пока не заполнен",color=VitalColors.textPrimary,style=androidx.compose.material3.MaterialTheme.typography.titleLarge);Text("Личные сведения необязательны. Добавляй их только тогда, когда они нужны для твоих задач.",color=VitalColors.textSecondary,style=androidx.compose.material3.MaterialTheme.typography.bodyMedium)}}}
  item{SectionHeading("Предпочтения")}
  item{Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
   CategoryRow("Язык приложения","Авто по языку устройства · English как запасной вариант")
   CategoryRow("Регион медицины","Россия — приоритет первого релиза")
   CategoryRow("Уведомления","Напоминания и важные события")
  }}
  item{SectionHeading("Приватность и данные")}
  item{Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
   CategoryRow("Доступ к данным","Контроль разрешений и передачи контекста")
   CategoryRow("Резервная копия","Синхронизация и восстановление")
   CategoryRow("Экспорт данных","Возможность получить копию записей")
   CategoryRow("Удаление данных","Управление сохранённой информацией")
  }}
  item{Text("Настройки будут подключаться по мере реализации соответствующих функций. Пока приложение не передаёт медицинские данные внешнему AI-сервису.",color=VitalColors.textMuted,style=androidx.compose.material3.MaterialTheme.typography.bodySmall)}
 }
}
