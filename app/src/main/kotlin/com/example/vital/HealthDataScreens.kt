package com.example.vital

import android.Manifest
import android.content.Intent
import android.os.Build

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.platform.LocalContext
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
    val context = LocalContext.current
    val archiveRead = remember { HealthMemoryStore.loadResult(context) }
    val reminderRead = remember { ReminderStore.loadResult(context) }
    var reminders by remember { mutableStateOf(reminderRead.getOrDefault(emptyList())) }
    var reminderStorageError by remember { mutableStateOf(reminderRead.exceptionOrNull()?.message.orEmpty()) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var reminderTitle by remember { mutableStateOf("") }
    var reminderDate by remember { mutableStateOf(java.time.LocalDate.now().plusDays(1).toString()) }
    var reminderTime by remember { mutableStateOf("09:00") }
    var reminderDaily by remember { mutableStateOf(false) }
    var reminderError by remember { mutableStateOf("") }
    var pendingReminderToSchedule by remember { mutableStateOf<VitalReminder?>(null) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val pending = pendingReminderToSchedule
        if (granted && pending != null) {
            ReminderStore.save(context, pending)
                .onSuccess {
                    ReminderScheduler.schedule(context, pending)
                    reminders = ReminderStore.loadResult(context).getOrDefault(reminders)
                    reminderStorageError = ""
                    reminderError = ""
                    showReminderDialog = false
                    reminderTitle = ""
                }
                .onFailure { reminderError = it.message ?: "Не удалось сохранить напоминание." }
        } else if (!granted) {
            reminderError = "Разреши уведомления VITAL в настройках Android, чтобы получать напоминания."
        }
        pendingReminderToSchedule = null
    }
    val records = archiveRead.getOrDefault(emptyList())
    val measurements = records.filter { it.category.contains("Измерение", ignoreCase = true) }
    val numericGroups = measurements.mapNotNull { record ->
        val number = record.value.trim().replace(',', '.').toFloatOrNull()
        if (number == null) null else (record.title.trim() + " · " + record.unit.trim()) to (record to number)
    }.groupBy({ it.first }, { it.second })
    val trendGroups = numericGroups.filterValues { it.size >= 2 }
    var selectedTrendKey by remember { mutableStateOf("") }
    LaunchedEffect(trendGroups.keys.toList()) {
        if (selectedTrendKey !in trendGroups.keys) selectedTrendKey = trendGroups.keys.firstOrNull().orEmpty()
    }
    val trend = trendGroups.entries.firstOrNull { it.key == selectedTrendKey }
    val dates = trend?.value?.sortedWith(
        compareBy { point ->
            runCatching { java.time.LocalDate.parse(point.first.date) }.getOrNull() ?: java.time.LocalDate.MIN
        }
    ).orEmpty()
    val latest = measurements.firstOrNull()
    LazyColumn(
        modifier.fillMaxSize().background(VitalColors.background).padding(horizontal = 21.dp),
        verticalArrangement = Arrangement.spacedBy(21.dp),
        contentPadding = PaddingValues(top = 23.dp, bottom = 38.dp)
    ) {
        if (archiveRead.isFailure) item {
            Text("Не удалось прочитать архив. Данные не удалены и не считаются пустыми. Не очищай данные приложения; причина: ${archiveRead.exceptionOrNull()?.message ?: "ошибка чтения"}", Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(VitalColors.surface).border(1.dp, VitalColors.critical.copy(alpha = .35f), RoundedCornerShape(14.dp)).padding(13.dp), color = VitalColors.critical, style = MaterialTheme.typography.bodySmall)
        }
        item {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("VITAL / HEALTH", color = VitalColors.turquoise, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Text("Твоё здоровье", color = VitalColors.textPrimary, style = MaterialTheme.typography.displaySmall)
                    Text("Наблюдай. Сравнивай. Понимай.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                }
                AiOrb(orbSize = 48.dp)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ПОСЛЕДНЕЕ ИЗМЕРЕНИЕ", color = VitalColors.terracotta, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(latest?.value?.ifBlank { "—" } ?: "—", color = VitalColors.textPrimary, fontSize = 48.sp, lineHeight = 54.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(9.dp))
                    Column(Modifier.padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(latest?.unit?.ifBlank { latest.title } ?: "нет измерений", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                        Text(latest?.date ?: "Добавь первое измерение", color = VitalColors.textMuted, fontSize = 11.sp)
                    }
                }
                androidx.compose.material3.HorizontalDivider(color = VitalColors.border, thickness = 1.dp)
                Text("Здесь отображаются твои последние введённые значения. VITAL не рассчитывает общий медицинский балл.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(0.dp), modifier = Modifier.fillMaxWidth()) {
                HealthStat(Modifier.weight(1f), "ЗАПИСИ", records.size.toString(), "в архиве", VitalColors.turquoise)
                Box(Modifier.width(1.dp).height(83.dp).background(VitalColors.border))
                HealthStat(Modifier.weight(1f), "ИЗМЕРЕНИЯ", measurements.size.toString(), "записано", VitalColors.terracotta)
                Box(Modifier.width(1.dp).height(83.dp).background(VitalColors.border))
                HealthStat(Modifier.weight(1f), "ТРЕНДЫ", if (trendGroups.isNotEmpty()) trendGroups.size.toString() else "—", if (trendGroups.isNotEmpty()) "доступно" else "нужны 2 точки", VitalColors.violet)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("ИЗМЕНЕНИЯ СО ВРЕМЕНЕМ", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Твоя динамика", color = VitalColors.textPrimary, style = MaterialTheme.typography.headlineSmall)
                if (trendGroups.size > 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(trendGroups.keys.toList()) { metric ->
                            Box(
                                Modifier.clip(RoundedCornerShape(18.dp))
                                    .background(if (selectedTrendKey == metric) VitalColors.mint else VitalColors.surface)
                                    .clickable { selectedTrendKey = metric }
                                    .padding(horizontal = 11.dp, vertical = 8.dp)
                            ) {
                                Text(metric, color = if (selectedTrendKey == metric) Color.White else VitalColors.textSecondary, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                if (trend != null) {
                    Text(trend.key, color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    VitalSparkline(Modifier.fillMaxWidth().height(150.dp), dates.map { it.second }, VitalColors.turquoise)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(dates.first().first.date, color = VitalColors.textMuted, fontSize = 9.sp)
                        Text(dates.last().first.date, color = VitalColors.textMuted, fontSize = 9.sp)
                    }
                    val delta = dates.last().second - dates.first().second
                    val deltaText = if (delta > 0) "+${"%.2f".format(java.util.Locale.US, delta)}" else "%.2f".format(java.util.Locale.US, delta)
                    Text("Изменение между записями: $deltaText ${dates.last().first.unit}. Это описательная динамика, не медицинская оценка.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                } else {
                    EmptyState("Пока недостаточно точек", "Добавь минимум два измерения с одинаковым названием и единицей — VITAL построит график по реальным значениям.", "Добавить измерение", onOpenData)
                }
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(VitalColors.surface)
                    .border(1.dp, VitalColors.border, RoundedCornerShape(20.dp)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("НАПОМИНАНИЯ", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text("Не упускай важное", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                    }
                    Text("＋ Добавить", Modifier.clickable { showReminderDialog = true }.padding(8.dp), color = VitalColors.mint, style = MaterialTheme.typography.labelLarge)
                }
                if (reminderStorageError.isNotBlank()) {
                    Text("Архив напоминаний недоступен: $reminderStorageError", color = VitalColors.critical, style = MaterialTheme.typography.bodySmall)
                } else if (reminders.isEmpty()) {
                    Text("Пока нет активных напоминаний. Можно добавить личное напоминание на нужную дату и время.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                } else {
                    reminders.forEach { reminder ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(reminder.title, color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    java.text.SimpleDateFormat("dd.MM.yyyy · HH:mm", java.util.Locale.getDefault()).format(java.util.Date(reminder.triggerAtMillis)) +
                                        if (reminder.repeatDaily) " · каждый день" else "",
                                    color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text("Удалить", Modifier.clickable {
                                ReminderStore.delete(context, reminder.id)
                                    .onSuccess {
                                        ReminderScheduler.cancel(context, reminder.id)
                                        reminders = ReminderStore.loadResult(context).getOrDefault(reminders)
                                    }
                                    .onFailure { reminderStorageError = it.message ?: "Не удалось удалить напоминание." }
                            }.padding(8.dp), color = VitalColors.terracotta, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Text("Текст напоминания не показывается на экране блокировки. Android может доставить уведомление с задержкой из-за энергосбережения.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("ИСТОРИЯ", color = VitalColors.terracotta, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Последние события", color = VitalColors.textPrimary, style = MaterialTheme.typography.headlineSmall)
                if (records.isEmpty()) {
                    EmptyState("История пока пуста", "Добавь анализ, измерение, препарат или заметку — записи появятся здесь.", "Добавить первую запись", onOpenData)
                } else {
                    records.take(8).forEach { record ->
                        Row(verticalAlignment = Alignment.Top) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(Modifier.size(9.dp).clip(CircleShape).background(VitalColors.terracotta))
                                Box(Modifier.width(1.dp).height(42.dp).background(VitalColors.border))
                            }
                            Spacer(Modifier.width(13.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(record.title, color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                                Text(listOf(record.date, record.category, record.value, record.unit).filter { it.isNotBlank() }.joinToString(" · "), color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().clickable { onOpenData() }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Открыть все записи", Modifier.weight(1f), color = VitalColors.mint, style = MaterialTheme.typography.labelLarge)
                    Text("↗", color = VitalColors.mint, fontSize = 18.sp)
                }
            }
        }
    }
    if (showReminderDialog) {
        AlertDialog(
            onDismissRequest = { showReminderDialog = false; reminderError = "" },
            containerColor = VitalColors.surface,
            title = { Text("Новое напоминание", color = VitalColors.textPrimary) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    OutlinedTextField(value = reminderTitle, onValueChange = { reminderTitle = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("О чём напомнить") })
                    OutlinedTextField(value = reminderDate, onValueChange = { reminderDate = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Дата · ГГГГ-ММ-ДД") })
                    OutlinedTextField(value = reminderTime, onValueChange = { reminderTime = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Время · ЧЧ:ММ") })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.Checkbox(checked = reminderDaily, onCheckedChange = { reminderDaily = it })
                        Text("Повторять каждый день", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Уведомление будет нейтральным и не покажет название напоминания на экране блокировки.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                    if (reminderError.isNotBlank()) Text(reminderError, color = VitalColors.critical, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val scheduled = runCatching {
                        val date = java.time.LocalDate.parse(reminderDate.trim())
                        val time = java.time.LocalTime.parse(reminderTime.trim())
                        val millis = date.atTime(time).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                        require(millis > System.currentTimeMillis()) { "Выбери дату и время в будущем." }
                        VitalReminder(title = reminderTitle.trim(), triggerAtMillis = millis, repeatDaily = reminderDaily)
                    }.getOrElse {
                        reminderError = it.message ?: "Проверь название, дату и время."
                        return@TextButton
                    }
                    if (scheduled.title.isBlank()) {
                        reminderError = "Укажи, о чём нужно напомнить."
                        return@TextButton
                    }
                    if (reminderStorageError.isNotBlank()) {
                        reminderError = "Сначала восстанови доступ к архиву напоминаний."
                        return@TextButton
                    }
                    if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        pendingReminderToSchedule = scheduled
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        ReminderStore.save(context, scheduled)
                            .onSuccess {
                                ReminderScheduler.schedule(context, scheduled)
                                reminders = ReminderStore.loadResult(context).getOrDefault(reminders)
                                reminderError = ""
                                showReminderDialog = false
                                reminderTitle = ""
                            }
                            .onFailure { reminderError = it.message ?: "Не удалось сохранить напоминание." }
                    }
                }) { Text("Сохранить", color = VitalColors.mint) }
            },
            dismissButton = { TextButton(onClick = { showReminderDialog = false; reminderError = "" }) { Text("Отмена", color = VitalColors.textSecondary) } }
        )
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
fun DataScreen(modifier: Modifier, initialCategory: String? = null, onInitialCategoryConsumed: () -> Unit = {}) {
    val context = LocalContext.current
    val initialArchiveRead = remember { HealthMemoryStore.loadResult(context) }
    var records by remember { mutableStateOf(initialArchiveRead.getOrDefault(emptyList())) }
    var storageError by remember { mutableStateOf(initialArchiveRead.exceptionOrNull()?.message.orEmpty()) }
    var showAdd by remember { mutableStateOf(initialCategory != null) }
    var chosen by remember { mutableStateOf(initialCategory ?: "") }

    var recordTitle by remember { mutableStateOf("") }
    var recordValue by remember { mutableStateOf("") }
    var recordUnit by remember { mutableStateOf("") }
    var recordDate by remember { mutableStateOf(java.time.LocalDate.now().toString()) }
    var recordNotes by remember { mutableStateOf("") }
    var recordVerified by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<HealthRecord?>(null) }
    var recordPendingDelete by remember { mutableStateOf<HealthRecord?>(null) }
    var selectedCategoryFilter by remember { mutableStateOf("Все") }
    var searchQuery by remember { mutableStateOf("") }
    var newestFirst by remember { mutableStateOf(true) }
    fun resetEntryForm() {
        showAdd = false
        editingRecord = null
        chosen = ""
        recordTitle = ""
        recordValue = ""
        recordUnit = ""
        recordDate = java.time.LocalDate.now().toString()
        recordNotes = ""
        recordVerified = false
    }
    val availableCategories = remember(records) {
        (listOf("Лабораторный результат", "Препарат или добавка", "Измерение", "Самочувствие", "Другое") + records.map { it.category })
            .filter { it.isNotBlank() }.distinct().sorted()
    }
    val filteredRecords = records
        .filter { selectedCategoryFilter == "Все" || it.category == selectedCategoryFilter }
        .filter {
            val q = searchQuery.trim()
            q.isBlank() || listOf(it.title, it.value, it.unit, it.notes, it.category, it.source, it.date)
                .any { field -> field.contains(q, ignoreCase = true) }
        }
        .let { list -> if (newestFirst) list.sortedByDescending { it.date } else list.sortedBy { it.date } }
    LaunchedEffect(initialCategory) {
        if (initialCategory != null) {
            chosen = initialCategory
            showAdd = true
            onInitialCategoryConsumed()
        }
    }
    LazyColumn(
        modifier.fillMaxSize().background(VitalColors.background).padding(horizontal = 19.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(top = 22.dp, bottom = 34.dp)
    ) {
        if (storageError.isNotBlank()) item {
            Text("Архив недоступен. Существующие данные не изменены. Сохранение и удаление заблокированы до устранения ошибки. ${storageError}", Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(VitalColors.surface).border(1.dp, VitalColors.critical.copy(alpha = .35f), RoundedCornerShape(14.dp)).padding(13.dp), color = VitalColors.critical, style = MaterialTheme.typography.bodySmall)
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("VITAL / YOUR LIBRARY", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                Text("Данные", color = VitalColors.textPrimary, style = MaterialTheme.typography.displayLarge)
                Text("Твоя личная библиотека. Всё под твоим контролем.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(21.dp))
                    .background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(21.dp))
                    .clickable { resetEntryForm(); showAdd = true }
                    .padding(horizontal = 17.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(VitalColors.surfaceSoft), contentAlignment = Alignment.Center) {
                    Text("＋", color = VitalColors.mint, fontSize = 29.sp, fontWeight = FontWeight.Light)
                }
                Spacer(Modifier.width(13.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("Добавить запись", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                    Text("Анализ, препарат, измерение или заметка", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
                Text("›", color = VitalColors.mint, fontSize = 25.sp)
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("COLLECTION", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                    Text("Твои материалы", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                }
                Text("${records.size} ЗАПИСЕЙ", color = VitalColors.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .7.sp)
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                items(listOf("Все") + availableCategories) { category ->
                    Box(Modifier.clip(RoundedCornerShape(20.dp)).background(if (selectedCategoryFilter == category) VitalColors.mint else VitalColors.surface)
                        .clickable { selectedCategoryFilter = category }.padding(horizontal = 11.dp, vertical = 8.dp)) {
                        Text(category, color = if (selectedCategoryFilter == category) Color.White else VitalColors.textSecondary, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Поиск по личной библиотеке") },
                placeholder = { Text("Название, значение, заметка, дата…") },
                shape = RoundedCornerShape(15.dp)
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("${filteredRecords.size} из ${records.size} записей", Modifier.weight(1f), color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                Text(if (newestFirst) "Сначала новые ↓" else "Сначала старые ↑", Modifier.clickable { newestFirst = !newestFirst }.padding(8.dp), color = VitalColors.mint, style = MaterialTheme.typography.labelLarge)
            }
        }
        if (filteredRecords.isEmpty()) {
            item { EmptyState(if (records.isEmpty()) "Здесь пока чисто" else "Ничего не найдено", if (records.isEmpty()) "Добавь первую запись. Она сохранится локально и будет доступна для твоей личной истории." else "Измени поисковый запрос или выбери другую категорию.") }
        } else {
            items(filteredRecords, key = { it.id }) { record ->
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(VitalColors.surface)
                    .border(1.dp, VitalColors.border, RoundedCornerShape(17.dp)).padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(record.category.uppercase(), Modifier.weight(1f), color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Text(if (record.verified) "ПРОВЕРЕНО ТОБОЙ" else "НЕ ПРОВЕРЕНО", color = if (record.verified) VitalColors.success else VitalColors.warning, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(record.title, color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                    if (record.value.isNotBlank()) Text("${record.value} ${record.unit}", color = VitalColors.textPrimary, style = MaterialTheme.typography.bodyLarge)
                    Text(listOf(record.date, record.notes).filter { it.isNotBlank() }.joinToString(" · "), color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Text("Изменить", color = VitalColors.mint, fontSize = 11.sp, modifier = Modifier.clickable {
                            editingRecord = record
                            chosen = record.category
                            recordTitle = record.title
                            recordValue = record.value
                            recordUnit = record.unit
                            recordDate = record.date
                            recordNotes = record.notes
                            recordVerified = record.verified
                            showAdd = true
                        }.padding(5.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Удалить", color = VitalColors.terracotta, fontSize = 11.sp, modifier = Modifier.clickable {
                            recordPendingDelete = record
                        }.padding(5.dp))
                    }
                }
            }
        }
        item {
            Text("Файлы и записи хранятся отдельно от AI. Ты сам решаешь, какие из них разрешить использовать в ответах.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
    if (showAdd) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { resetEntryForm() },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            androidx.compose.material3.Surface(
                modifier = Modifier.fillMaxWidth(.96f).heightIn(max = 760.dp),
                shape = RoundedCornerShape(27.dp),
                color = VitalColors.surface,
                tonalElevation = 4.dp
            ) {
                Column(Modifier.fillMaxWidth().padding(19.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(if (editingRecord == null) "Новая запись" else "Изменить запись", color = VitalColors.textPrimary, style = MaterialTheme.typography.headlineSmall)
                            Text("Сохраняется только в твоём личном архиве", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("✕", Modifier.clickable { resetEntryForm() }.padding(8.dp), color = VitalColors.textMuted, fontSize = 19.sp)
                    }
                    Spacer(Modifier.height(15.dp))
                    Column(
                        Modifier.weight(1f, fill = false).fillMaxWidth().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("ЧТО ДОБАВЛЯЕМ?", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = .8.sp)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            items(listOf("Лабораторный результат", "Препарат или добавка", "Измерение", "Самочувствие", "Другое")) { type ->
                                val short = when (type) {
                                    "Лабораторный результат" -> "Анализ"
                                    "Препарат или добавка" -> "Препарат"
                                    else -> type
                                }
                                Box(
                                    Modifier.clip(RoundedCornerShape(18.dp))
                                        .background(if (chosen == type) VitalColors.mint else VitalColors.surfaceSoft)
                                        .clickable { chosen = type }.padding(horizontal = 12.dp, vertical = 9.dp)
                                ) {
                                    Text(short, color = if (chosen == type) Color.White else VitalColors.textSecondary, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        if (chosen.isBlank()) {
                            Text("Выбери тип — покажу только нужные поля.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                        } else {
                            val titleLabel = when (chosen) {
                                "Лабораторный результат" -> "Название анализа или показателя"
                                "Препарат или добавка" -> "Название препарата"
                                "Измерение" -> "Что измеряем"
                                "Самочувствие" -> "Что ты ощущаешь"
                                else -> "Название записи"
                            }
                            OutlinedTextField(
                                value = recordTitle, onValueChange = { recordTitle = it },
                                modifier = Modifier.fillMaxWidth(), singleLine = true,
                                label = { Text(titleLabel) }, shape = RoundedCornerShape(14.dp)
                            )
                            if (chosen in listOf("Лабораторный результат", "Препарат или добавка", "Измерение")) {
                                OutlinedTextField(
                                    value = recordValue, onValueChange = { recordValue = it },
                                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                                    label = { Text(when (chosen) {
                                        "Препарат или добавка" -> "Дозировка (например, 500 мг)"
                                        "Лабораторный результат" -> "Результат"
                                        "Измерение" -> "Значение"
                                        else -> "Количество"
                                    }) }, shape = RoundedCornerShape(14.dp)
                                )
                                OutlinedTextField(
                                    value = recordUnit, onValueChange = { recordUnit = it },
                                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                                    label = { Text(when (chosen) {
                                        "Препарат или добавка" -> "Форма / единица (таблетки, мл)"
                                        "Лабораторный результат", "Измерение" -> "Единица измерения"
                                        else -> "Единица / порция"
                                    }) }, shape = RoundedCornerShape(14.dp)
                                )
                            }
                            OutlinedTextField(
                                value = recordDate, onValueChange = { recordDate = it },
                                modifier = Modifier.fillMaxWidth(), singleLine = true,
                                label = { Text("Дата · ГГГГ-ММ-ДД") }, shape = RoundedCornerShape(14.dp)
                            )
                            val notesLabel = when (chosen) {
                                "Лабораторный результат" -> "Лаборатория, референсы, комментарий"
                                "Препарат или добавка" -> "Схема приёма, назначение, дата окончания"
                                "Измерение" -> "Условия измерения и комментарии"
                                "Самочувствие" -> "Описание, интенсивность, продолжительность"
                                else -> "Заметка и источник"
                            }
                            OutlinedTextField(
                                value = recordNotes, onValueChange = { recordNotes = it },
                                modifier = Modifier.fillMaxWidth(), label = { Text(notesLabel) },
                                minLines = 3, shape = RoundedCornerShape(14.dp)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.material3.Checkbox(checked = recordVerified, onCheckedChange = { recordVerified = it })
                                Text("Я проверил, что запись верна", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                            }
                            if (recordDate.isNotBlank() && runCatching { java.time.LocalDate.parse(recordDate.trim()) }.isFailure) {
                                Text("Проверь дату: нужен формат ГГГГ-ММ-ДД.", color = VitalColors.critical, style = MaterialTheme.typography.bodySmall)
                            }
                            Text("AI не получает эти данные автоматически. Ты отдельно управляешь доступом.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { resetEntryForm() }) { Text("Отмена", color = VitalColors.textSecondary) }
                        TextButton(
                            enabled = chosen.isNotBlank() && recordTitle.isNotBlank() &&
                                runCatching { java.time.LocalDate.parse(recordDate.trim()) }.isSuccess && storageError.isBlank(),
                            onClick = {
                                val validDate = runCatching { java.time.LocalDate.parse(recordDate.trim()) }.isSuccess
                                if (chosen.isNotBlank() && recordTitle.isNotBlank() && validDate) {
                                    val updatedRecord = editingRecord?.copy(
                                        category = chosen, title = recordTitle.trim(), value = recordValue.trim(),
                                        unit = recordUnit.trim(), date = recordDate.trim(), notes = recordNotes.trim(),
                                        verified = recordVerified
                                    ) ?: HealthRecord(
                                        category = chosen, title = recordTitle.trim(), value = recordValue.trim(),
                                        unit = recordUnit.trim(), date = recordDate.trim(), notes = recordNotes.trim(),
                                        verified = recordVerified
                                    )
                                    val saveResult = editingRecord?.let {
                                        AiToolEngine.updateRecord(context, it.id, updatedRecord).map { Unit }
                                    } ?: AiToolEngine.saveRecord(context, updatedRecord).map { Unit }
                                    saveResult.onSuccess {
                                        HealthMemoryStore.loadResult(context)
                                            .onSuccess {
                                                records = it; storageError = ""; editingRecord = null
                                                chosen = ""; recordTitle = ""; recordValue = ""; recordUnit = ""
                                                recordDate = java.time.LocalDate.now().toString(); recordNotes = ""; recordVerified = false
                                                showAdd = false
                                            }
                                            .onFailure { storageError = it.message ?: "Не удалось проверить сохранённый архив." }
                                    }.onFailure { storageError = it.message ?: "Не удалось сохранить запись." }
                                }
                            }
                        ) { Text("Сохранить", color = VitalColors.mint) }
                    }
                }
            }
        }
    }

    recordPendingDelete?.let { record ->
        AlertDialog(
            onDismissRequest = { recordPendingDelete = null },
            containerColor = VitalColors.surface,
            title = { Text("Удалить запись?", color = VitalColors.textPrimary) },
            text = { Text("Запись «${record.title}» будет удалена из локальной библиотеки.", color = VitalColors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    AiToolEngine.deleteRecord(context, record.id)
                        .onSuccess {
                            HealthMemoryStore.loadResult(context)
                                .onSuccess { records = it; storageError = ""; recordPendingDelete = null }
                                .onFailure { storageError = it.message ?: "Не удалось проверить архив после удаления." }
                        }
                        .onFailure { storageError = it.message ?: "Удаление отменено." }
                }, enabled = storageError.isBlank()) { Text("Удалить", color = VitalColors.critical) }
            },
            dismissButton = { TextButton(onClick = { recordPendingDelete = null }) { Text("Отмена", color = VitalColors.textSecondary) } }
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
    val context = LocalContext.current
    val saved = remember { AiProvider.load(context) }
    var selectedProviderId by remember { mutableStateOf(saved.providerId) }
    val endpoint = AiProvider.endpointFor(selectedProviderId)
    var providerMenu by remember { mutableStateOf(false) }
    var model by remember { mutableStateOf(saved.model) }
    var apiKey by remember { mutableStateOf(saved.apiKey) }
    var showAiSettings by remember { mutableStateOf(false) }
    var models by remember { mutableStateOf(emptyList<String>()) }
    var loadingModels by remember { mutableStateOf(false) }
    var providerMessage by remember { mutableStateOf("") }
    var showModels by remember { mutableStateOf(false) }
    var showDeleteRecords by remember { mutableStateOf(false) }
    var profileNotice by remember { mutableStateOf("") }
    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    var pendingNutritionExport by remember { mutableStateOf<String?>(null) }
    val exportNutritionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            val payload = pendingNutritionExport
            if (payload == null) profileNotice = "Экспорт питания отменён: данные не подготовлены."
            else runCatching {
                val stream = context.contentResolver.openOutputStream(uri) ?: throw IllegalStateException("Не удалось открыть файл для записи.")
                stream.bufferedWriter(Charsets.UTF_8).use { it.write(payload) }
            }.onSuccess { profileNotice = "Резервная копия дневника питания сохранена." }
                .onFailure { profileNotice = "Не удалось сохранить дневник питания: ${it.message ?: "ошибка записи"}" }
        } else profileNotice = "Экспорт питания отменён."
        pendingNutritionExport = null
    }
    val importNutritionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                val stream = context.contentResolver.openInputStream(uri) ?: throw IllegalStateException("Не удалось прочитать выбранный файл.")
                val json = stream.bufferedReader(Charsets.UTF_8).use { reader ->
                    val buffer = CharArray(8192)
                    val output = StringBuilder()
                    while (true) {
                        val count = reader.read(buffer)
                        if (count < 0) break
                        if (output.length + count > 5_000_000) throw IllegalArgumentException("Файл слишком большой (максимум 5 МБ).")
                        output.append(buffer, 0, count)
                    }
                    output.toString()
                }
                NutritionStore.importJsonResult(context, json).getOrThrow()
            }.onSuccess { added -> profileNotice = "Дневник питания восстановлен. Добавлено записей: $added." }
                .onFailure { profileNotice = "Импорт питания отменён: ${it.message ?: "файл не удалось проверить"}" }
        }
    }
    val exportBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            val payload = pendingExportJson
            if (payload == null) {
                profileNotice = "Экспорт отменён: данные для файла не подготовлены."
            } else {
                runCatching {
                    val stream = context.contentResolver.openOutputStream(uri)
                        ?: throw IllegalStateException("Не удалось открыть файл для записи.")
                    stream.bufferedWriter(Charsets.UTF_8).use { it.write(payload) }
                }.onSuccess { profileNotice = "Резервная копия VITAL сохранена в выбранное место." }
                    .onFailure { profileNotice = "Не удалось сохранить файл: ${it.message ?: "ошибка записи"}" }
            }
        } else profileNotice = "Экспорт отменён."
        pendingExportJson = null
    }
    val importBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                val stream = context.contentResolver.openInputStream(uri)
                    ?: throw IllegalStateException("Не удалось прочитать выбранный файл.")
                val json = stream.bufferedReader(Charsets.UTF_8).use { reader ->
                    val buffer = CharArray(8192)
                    val output = StringBuilder()
                    while (true) {
                        val count = reader.read(buffer)
                        if (count < 0) break
                        if (output.length + count > 5_000_000) {
                            throw IllegalArgumentException("Файл слишком большой для безопасного импорта (максимум 5 МБ).")
                        }
                        output.append(buffer, 0, count)
                    }
                    output.toString()
                }
                HealthMemoryStore.importJsonResult(context, json).getOrThrow()
            }.onSuccess { added ->
                profileNotice = "Импорт завершён. Добавлено записей: $added. Совпадающие ID не перезаписывались."
            }.onFailure { profileNotice = "Импорт отменён: ${it.message ?: "файл не удалось проверить"}" }
        }
    }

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
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(20.dp)).clickable { showAiSettings = true }.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("AI PROVIDER", Modifier.weight(1f), color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(if (AiProvider.isConfigured(context)) "ПОДКЛЮЧЕНО" else "НАСТРОИТЬ", color = if (AiProvider.isConfigured(context)) VitalColors.success else VitalColors.terracotta, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
                Text("Подключение нейросети", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                Text(if (AiProvider.isConfigured(context)) "Модель: ${AiProvider.load(context).model}" else "Выбери сервис, добавь ключ и модель. Ключ хранится зашифрованным на устройстве.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                Text("Открыть настройки  ↗", color = VitalColors.mint, style = MaterialTheme.typography.labelLarge)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(19.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("ВНЕШНИЙ ВИД", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Сейчас доступна светлая тема и русский интерфейс.", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                Text("Переключение светлой/тёмной темы, языков и региона пока не реализовано — не показываем эти пункты как работающие настройки.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(20.dp)).padding(horizontal = 15.dp, vertical = 5.dp)) {
                Text("ДАННЫЕ И ПРИВАТНОСТЬ", Modifier.padding(top = 11.dp, bottom = 5.dp), color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                ProfileActionRow("Резервная копия здоровья", "Анализы, измерения, препараты и заметки") {
                    HealthMemoryStore.exportJsonResult(context)
                        .onSuccess { json ->
                            pendingExportJson = json
                            exportBackupLauncher.launch("vital-backup-${java.time.LocalDate.now()}.json")
                        }
                        .onFailure { profileNotice = "Экспорт отменён: ${it.message ?: "не удалось прочитать архив"}" }
                }
                androidx.compose.material3.HorizontalDivider(color = VitalColors.border)
                ProfileActionRow("Восстановить из JSON", "Добавить записи из резервной копии без перезаписи текущих") {
                    importBackupLauncher.launch(arrayOf("application/json", "text/*"))
                }
                androidx.compose.material3.HorizontalDivider(color = VitalColors.border)
                ProfileActionRow("Экспорт дневника питания", "Отдельный JSON-файл с целями и приёмами пищи") {
                    NutritionStore.exportJsonResult(context)
                        .onSuccess { json ->
                            pendingNutritionExport = json
                            exportNutritionLauncher.launch("vital-nutrition-${java.time.LocalDate.now()}.json")
                        }
                        .onFailure { profileNotice = "Экспорт питания отменён: ${it.message ?: "не удалось прочитать дневник"}" }
                }
                androidx.compose.material3.HorizontalDivider(color = VitalColors.border)
                ProfileActionRow("Восстановить дневник питания", "Добавить приёмы пищи из отдельной копии") {
                    importNutritionLauncher.launch(arrayOf("application/json", "text/*"))
                }
                androidx.compose.material3.HorizontalDivider(color = VitalColors.border)
                ProfileActionRow("Удалить все записи здоровья", "Безвозвратно удалить локальную библиотеку") { showDeleteRecords = true }
                Text("Резервная копия JSON не зашифрована. Сохраняй файл в приватном месте и не отправляй его посторонним.", Modifier.padding(bottom = 10.dp), color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
            }
        }
        if (profileNotice.isNotBlank()) item { Text(profileNotice, color = VitalColors.success, style = MaterialTheme.typography.bodySmall) }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp)).background(VitalColors.surfaceSoft).padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ПРИВАТНОСТЬ AI", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Text("Контекст не передаётся автоматически", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                Text("Записи о здоровье и самочувствии не отправляются по умолчанию. Дневник питания хранится отдельно и тоже не передаётся автоматически. Передача разрешённых записей здоровья возможна только после отдельного включения доступа в настройках AI.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
            }
        }
        item { Text("VITAL  ·  PERSONAL HEALTH INTELLIGENCE", color = VitalColors.textMuted, fontSize = 9.sp, letterSpacing = 1.sp) }
    }

    if (showAiSettings) {
        AlertDialog(
            onDismissRequest = { showAiSettings = false },
            containerColor = VitalColors.surface,
            title = { Text("AI-провайдер", color = VitalColors.textPrimary) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("Выбери сервис, вставь ключ — адрес подключения VITAL настроит автоматически.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    Text("AI-ПРОВАЙДЕР", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
                    Box {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(VitalColors.surfaceSoft)
                                .clickable { providerMenu = true }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(AiProvider.providers.firstOrNull { it.id == selectedProviderId }?.name ?: "OpenRouter", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                                Text("Нажми, чтобы сменить сервис", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            Text("⌄", color = VitalColors.mint, fontSize = 20.sp)
                        }
                        androidx.compose.material3.DropdownMenu(expanded = providerMenu, onDismissRequest = { providerMenu = false }) {
                            AiProvider.providers.forEach { provider ->
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(provider.name) },
                                    onClick = {
                                        selectedProviderId = provider.id
                                        val savedConnection = AiProvider.loadConnections(context).firstOrNull { it.settings.providerId == provider.id }
                                        apiKey = savedConnection?.settings?.apiKey.orEmpty()
                                        model = savedConnection?.settings?.model.orEmpty()
                                        models = emptyList()
                                        showModels = false
                                        providerMessage = if (savedConnection == null) "Для этого сервиса ещё нет сохранённого подключения." else "Восстановлено сохранённое подключение."
                                        providerMenu = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(value = apiKey, onValueChange = { apiKey = it }, modifier = Modifier.fillMaxWidth(), label = { Text("API-ключ") }, singleLine = true, placeholder = { Text("Вставь свой ключ") }, visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation())
                    Text("МОДЕЛЬ", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (model.isBlank()) "Модель не выбрана" else model, Modifier.weight(1f), color = if (model.isBlank()) VitalColors.textMuted else VitalColors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = {
                            loadingModels = true
                            providerMessage = ""
                            AiProvider.fetchModels(context, AiProviderSettings(endpoint, model, apiKey, selectedProviderId)) { result ->
                                loadingModels = false
                                result.onSuccess { models = it; showModels = true; providerMessage = if (it.isEmpty()) "Сервис не вернул список моделей." else "Выбери модель из списка." }
                                    .onFailure { providerMessage = it.message ?: "Не удалось получить модели." }
                            }
                        }, enabled = !loadingModels && apiKey.isNotBlank()) { Text(if (loadingModels) "Загрузка…" else "Загрузить") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = {
                            if (model.isNotBlank() && apiKey.isNotBlank()) {
                                val settings = AiProviderSettings(endpoint, model, apiKey, selectedProviderId)
                                AiProvider.save(context, settings)
                                val existing = AiProvider.loadConnections(context).firstOrNull {
                                    it.settings.providerId == selectedProviderId && it.settings.model == model
                                }
                                val profile = AiConnectionProfile(
                                    existing?.id ?: java.util.UUID.randomUUID().toString(),
                                    "${AiProvider.providers.firstOrNull { it.id == selectedProviderId }?.name ?: "AI"} · $model",
                                    settings
                                )
                                AiProvider.saveConnection(context, profile)
                                providerMessage = "Подключение сохранено в список переключения."
                            } else providerMessage = "Вставь API-ключ и выбери модель."
                        }) { Text("Сохранить") }
                    }
                    if (showModels && models.isNotEmpty()) {
                        Text("ДОСТУПНЫЕ МОДЕЛИ", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        LazyColumn(
                            Modifier.fillMaxWidth().heightIn(max = 260.dp),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            items(models) { id ->
                                Row(
                                    Modifier.fillMaxWidth().clickable { model = id; showModels = false }
                                        .padding(horizontal = 4.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(id, Modifier.weight(1f), color = if (model == id) VitalColors.mint else VitalColors.textPrimary, style = MaterialTheme.typography.bodySmall)
                                    if (model == id) Text("✓", color = VitalColors.mint)
                                }
                                androidx.compose.material3.HorizontalDivider(color = VitalColors.border)
                            }
                        }
                    }
                    if (providerMessage.isNotBlank()) Text(providerMessage, color = if (providerMessage.contains("сохранено") || providerMessage.contains("удалены")) VitalColors.success else VitalColors.warning, style = MaterialTheme.typography.bodySmall)
                    Text("Ключ шифруется Android Keystore и хранится локально. Запросы отправляются напрямую выбранному сервису. Не вставляй ключи в публичные репозитории.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { showAiSettings = false }) { Text("Готово", color = VitalColors.mint) } },
            dismissButton = { TextButton(onClick = { AiProvider.deleteProviderConnections(context, selectedProviderId); val active = AiProvider.load(context); selectedProviderId = active.providerId; apiKey = active.apiKey; model = active.model; providerMessage = "Ключ и сохранённые подключения выбранного провайдера удалены."; }) { Text("Удалить ключ и подключения", color = VitalColors.warning) } }
        )
    }

    if (showDeleteRecords) {
        AlertDialog(
            onDismissRequest = { showDeleteRecords = false },
            containerColor = VitalColors.surface,
            title = { Text("Удалить все записи?", color = VitalColors.textPrimary) },
            text = { Text("Все записи здоровья на этом устройстве будут удалены без возможности восстановления. История AI-диалога и API-подключения останутся.", color = VitalColors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    HealthMemoryStore.clearRecords(context)
                        .onSuccess {
                            showDeleteRecords = false
                            profileNotice = "Локальные записи здоровья удалены."
                        }
                        .onFailure { profileNotice = "Не удалось удалить архив: ${it.message ?: "ошибка"}" }
                }) { Text("Удалить записи", color = VitalColors.critical) }
            },
            dismissButton = { TextButton(onClick = { showDeleteRecords = false }) { Text("Отмена", color = VitalColors.textSecondary) } }
        )
    }
}

@Composable
private fun ProfileActionRow(title: String, detail: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
            Text(detail, color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
        }
        Text("›", color = VitalColors.mint, fontSize = 23.sp)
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
