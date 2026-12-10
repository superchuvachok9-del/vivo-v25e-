package com.example.vital

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class NutritionProfile(
    val sex: String = "",
    val age: Int = 0,
    val heightCm: Double = 0.0,
    val weightKg: Double = 0.0,
    val activityFactor: Double = 1.2,
    val goal: String = "Поддержание",
    val calorieTarget: Int = 0,
    val proteinTarget: Int = 0,
    val carbsTarget: Int = 0,
    val fatTarget: Int = 0
)

data class NutritionEntry(
    val id: String = UUID.randomUUID().toString(),
    val date: String,
    val meal: String,
    val name: String,
    val portion: String = "",
    val calories: Int,
    val protein: Double,
    val carbs: Double,
    val fat: Double
)

data class NutritionSnapshot(
    val profile: NutritionProfile = NutritionProfile(),
    val entries: List<NutritionEntry> = emptyList()
)

data class NutritionTargets(
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val estimated: Boolean
)

object NutritionCalculator {
    fun targets(profile: NutritionProfile): NutritionTargets? {
        val validProfile = profile.sex in listOf("Мужской", "Женский") &&
            profile.age in 14..100 && profile.heightCm in 100.0..230.0 &&
            profile.weightKg in 30.0..300.0 && profile.activityFactor in 1.2..1.9
        val estimatedCalories = if (validProfile) {
            val bmr = if (profile.sex == "Мужской") {
                10.0 * profile.weightKg + 6.25 * profile.heightCm - 5.0 * profile.age + 5.0
            } else {
                10.0 * profile.weightKg + 6.25 * profile.heightCm - 5.0 * profile.age - 161.0
            }
            val maintenance = bmr * profile.activityFactor
            when (profile.goal) {
                "Снижение" -> (maintenance * 0.90).roundToInt()
                "Набор" -> (maintenance * 1.10).roundToInt()
                else -> maintenance.roundToInt()
            }
        } else 0
        val calories = profile.calorieTarget.takeIf { it > 0 } ?: estimatedCalories
        if (calories <= 0) return null
        val protein = profile.proteinTarget.takeIf { it > 0 }
            ?: if (profile.weightKg > 0) (profile.weightKg * 1.6).roundToInt() else 0
        val fat = profile.fatTarget.takeIf { it > 0 }
            ?: if (profile.weightKg > 0) (profile.weightKg * 0.8).roundToInt() else 0
        val carbs = profile.carbsTarget.takeIf { it > 0 }
            ?: if (protein > 0 && fat > 0) max(0, ((calories - protein * 4 - fat * 9) / 4.0).roundToInt()) else 0
        return NutritionTargets(
            calories = calories,
            protein = protein,
            carbs = carbs,
            fat = fat,
            estimated = profile.calorieTarget <= 0 && estimatedCalories > 0
        )
    }

    fun caloriesFromMacros(protein: Double, carbs: Double, fat: Double): Int =
        (protein.coerceAtLeast(0.0) * 4.0 + carbs.coerceAtLeast(0.0) * 4.0 + fat.coerceAtLeast(0.0) * 9.0).roundToInt()
}

object NutritionStore {
    private const val PREFS = "vital_nutrition"
    private const val KEY = "nutrition_v1"

    fun loadResult(context: Context): Result<NutritionSnapshot> = runCatching {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.contains(KEY)) return@runCatching NutritionSnapshot()
        val encrypted = prefs.getString(KEY, null)
            ?: throw IllegalStateException("Локальный архив питания повреждён: зашифрованные данные отсутствуют.")
        val raw = AiProvider.decryptLocalResult(encrypted).getOrElse {
            throw IllegalStateException("Не удалось расшифровать архив питания. Данные не изменены; не очищай данные приложения.", it)
        }
        val root = JSONObject(raw)
        val p = root.optJSONObject("profile") ?: JSONObject()
        val profile = NutritionProfile(
            sex = p.optString("sex"),
            age = p.optInt("age"),
            heightCm = p.optDouble("height_cm"),
            weightKg = p.optDouble("weight_kg"),
            activityFactor = p.optDouble("activity_factor", 1.2),
            goal = p.optString("goal", "Поддержание"),
            calorieTarget = p.optInt("calorie_target"),
            proteinTarget = p.optInt("protein_target"),
            carbsTarget = p.optInt("carbs_target"),
            fatTarget = p.optInt("fat_target")
        )
        val array = root.optJSONArray("entries") ?: JSONArray()
        val entries = (0 until array.length()).map { index ->
            val item = array.optJSONObject(index)
                ?: throw IllegalStateException("Запись питания №${index + 1} имеет неверный формат.")
            val name = item.optString("name").trim()
            require(name.isNotBlank()) { "В записи питания №${index + 1} отсутствует название." }
            NutritionEntry(
                id = item.optString("id").ifBlank { UUID.randomUUID().toString() },
                date = item.optString("date"),
                meal = item.optString("meal", "Перекус"),
                name = name,
                portion = item.optString("portion"),
                calories = item.optInt("calories"),
                protein = item.optDouble("protein"),
                carbs = item.optDouble("carbs"),
                fat = item.optDouble("fat")
            )
        }
        NutritionSnapshot(profile, entries.sortedByDescending { it.date })
    }

    fun save(context: Context, snapshot: NutritionSnapshot): Result<Unit> = runCatching {
        // Never replace an unreadable encrypted archive with a new snapshot.
        loadResult(context).getOrElse {
            throw IllegalStateException("Не удалось безопасно прочитать текущий дневник. Изменения отменены; существующие данные сохранены.", it)
        }
        require(snapshot.entries.size <= 20000) { "В дневнике слишком много записей." }
        val profile = snapshot.profile
        require(profile.sex.isBlank() || profile.sex in listOf("Мужской", "Женский")) { "В профиле указан неизвестный вариант пола." }
        require(profile.age in 0..100) { "Возраст в профиле вне допустимого диапазона." }
        require(profile.heightCm == 0.0 || profile.heightCm in 100.0..230.0) { "Рост в профиле вне допустимого диапазона." }
        require(profile.weightKg == 0.0 || profile.weightKg in 30.0..300.0) { "Вес в профиле вне допустимого диапазона." }
        require(profile.activityFactor in listOf(1.2, 1.375, 1.55, 1.725, 1.9)) { "Неизвестный уровень активности." }
        require(profile.goal in listOf("Снижение", "Поддержание", "Набор")) { "Неизвестная цель питания." }
        require(listOf(profile.calorieTarget, profile.proteinTarget, profile.carbsTarget, profile.fatTarget).all { it >= 0 }) { "Цели КБЖУ не могут быть отрицательными." }
        snapshot.entries.forEach { entry ->
            require(entry.name.isNotBlank()) { "В дневнике есть запись без названия." }
            require(runCatching { LocalDate.parse(entry.date) }.isSuccess) { "В дневнике есть запись с неверной датой." }
            require(entry.meal in nutritionMeals) { "В дневнике есть неизвестный приём пищи." }
            require(entry.calories >= 0 && listOf(entry.protein, entry.carbs, entry.fat).all { it.isFinite() && it >= 0 }) { "В дневнике есть некорректные значения КБЖУ." }
        }
        val p = JSONObject()
            .put("sex", profile.sex).put("age", profile.age)
            .put("height_cm", profile.heightCm).put("weight_kg", profile.weightKg)
            .put("activity_factor", profile.activityFactor).put("goal", profile.goal)
            .put("calorie_target", profile.calorieTarget).put("protein_target", profile.proteinTarget)
            .put("carbs_target", profile.carbsTarget).put("fat_target", profile.fatTarget)
        val entries = JSONArray()
        snapshot.entries.forEach { entry ->
            entries.put(JSONObject()
                .put("id", entry.id).put("date", entry.date).put("meal", entry.meal)
                .put("name", entry.name).put("portion", entry.portion)
                .put("calories", entry.calories).put("protein", entry.protein)
                .put("carbs", entry.carbs).put("fat", entry.fat))
        }
        val encrypted = AiProvider.encryptLocalResult(JSONObject()
            .put("schema_version", 1).put("profile", p).put("entries", entries).toString())
            .getOrThrow()
        val ok = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, encrypted).commit()
        check(ok) { "Android не подтвердил сохранение дневника питания." }
    }

    fun exportJsonResult(context: Context): Result<String> = loadResult(context).mapCatching { snapshot ->
        val profile = snapshot.profile
        val profileJson = JSONObject()
            .put("sex", profile.sex).put("age", profile.age)
            .put("height_cm", profile.heightCm).put("weight_kg", profile.weightKg)
            .put("activity_factor", profile.activityFactor).put("goal", profile.goal)
            .put("calorie_target", profile.calorieTarget).put("protein_target", profile.proteinTarget)
            .put("carbs_target", profile.carbsTarget).put("fat_target", profile.fatTarget)
        val entries = JSONArray()
        snapshot.entries.forEach { entry ->
            entries.put(JSONObject().put("id", entry.id).put("date", entry.date).put("meal", entry.meal)
                .put("name", entry.name).put("portion", entry.portion).put("calories", entry.calories)
                .put("protein", entry.protein).put("carbs", entry.carbs).put("fat", entry.fat))
        }
        JSONObject().put("app", "VITAL_NUTRITION").put("schema_version", 1)
            .put("exported_at", java.time.Instant.now().toString()).put("profile", profileJson)
            .put("entries", entries).toString(2)
    }

    fun importJsonResult(context: Context, json: String): Result<Int> = runCatching {
        require(json.length <= 5_000_000) { "Файл слишком большой для безопасного импорта (максимум 5 МБ)." }
        val root = JSONObject(json)
        require(root.optString("app") == "VITAL_NUTRITION") { "Это не резервная копия дневника питания VITAL." }
        require(root.optInt("schema_version") == 1) { "Версия резервной копии питания не поддерживается." }
        val p = root.optJSONObject("profile") ?: JSONObject()
        val importedProfile = NutritionProfile(p.optString("sex"), p.optInt("age"), p.optDouble("height_cm"),
            p.optDouble("weight_kg"), p.optDouble("activity_factor", 1.2), p.optString("goal", "Поддержание"),
            p.optInt("calorie_target"), p.optInt("protein_target"), p.optInt("carbs_target"), p.optInt("fat_target"))
        val array = root.optJSONArray("entries") ?: throw IllegalArgumentException("В файле отсутствует дневник питания.")
        require(array.length() <= 20000) { "В резервной копии слишком много записей." }
        val imported = (0 until array.length()).map { index ->
            val item = array.optJSONObject(index) ?: throw IllegalArgumentException("Запись №${index + 1} имеет неверный формат.")
            val name = item.optString("name").trim()
            val date = item.optString("date")
            val meal = item.optString("meal", "Перекус")
            val calories = item.optInt("calories", -1)
            val protein = item.optDouble("protein", -1.0)
            val carbs = item.optDouble("carbs", -1.0)
            val fat = item.optDouble("fat", -1.0)
            require(name.isNotBlank() && meal in nutritionMeals) { "Проверь название или приём пищи в записи №${index + 1}." }
            require(runCatching { LocalDate.parse(date) }.isSuccess) { "В записи №${index + 1} неверная дата." }
            require(calories >= 0 && listOf(protein, carbs, fat).all { it.isFinite() && it >= 0 }) { "В записи №${index + 1} неверные значения КБЖУ." }
            NutritionEntry(item.optString("id").ifBlank { UUID.randomUUID().toString() }, date, meal, name,
                item.optString("portion"), calories, protein, carbs, fat)
        }
        val current = loadResult(context).getOrElse { throw IllegalStateException("Не удалось безопасно прочитать текущий дневник. Импорт отменён.", it) }
        val ids = current.entries.map { it.id }.toHashSet()
        val additions = imported.filter { ids.add(it.id) }
        val profile = if (current.profile == NutritionProfile()) importedProfile else current.profile
        save(context, current.copy(profile = profile, entries = current.entries + additions)).getOrThrow()
        additions.size
    }
    fun deleteEntry(context: Context, snapshot: NutritionSnapshot, id: String): Result<NutritionSnapshot> {
        val updated = snapshot.copy(entries = snapshot.entries.filterNot { it.id == id })
        return save(context, updated).map { updated }
    }
}

private val nutritionMeals = listOf("Завтрак", "Обед", "Ужин", "Перекус")

@Composable
fun NutritionScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val initial = remember { NutritionStore.loadResult(context) }
    var snapshot by remember { mutableStateOf(initial.getOrDefault(NutritionSnapshot())) }
    var storageError by remember { mutableStateOf(initial.exceptionOrNull()?.message.orEmpty()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showGoals by remember { mutableStateOf(false) }
    var showFood by remember { mutableStateOf(false) }
    var editingFood by remember { mutableStateOf<NutritionEntry?>(null) }
    var activeMeal by remember { mutableStateOf("Завтрак") }
    val dayEntries = snapshot.entries.filter { it.date == selectedDate.toString() }
    val totalCalories = dayEntries.sumOf { it.calories }
    val totalProtein = dayEntries.sumOf { it.protein }
    val totalCarbs = dayEntries.sumOf { it.carbs }
    val totalFat = dayEntries.sumOf { it.fat }
    val targets = NutritionCalculator.targets(snapshot.profile)

    fun persist(updated: NutritionSnapshot): Boolean {
        if (storageError.isNotBlank()) return false
        var saved = false
        NutritionStore.save(context, updated)
            .onSuccess { snapshot = updated; storageError = ""; saved = true }
            .onFailure { storageError = it.message ?: "Не удалось сохранить дневник питания." }
        return saved
    }

    LazyColumn(
        modifier.fillMaxSize().background(VitalColors.background).padding(horizontal = 19.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp),
        contentPadding = PaddingValues(top = 22.dp, bottom = 34.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("VITAL / NOURISH", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.4.sp)
                    Text("Питай свой\nритм.", color = VitalColors.textPrimary, fontSize = 32.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold)
                    Text("Без запретов. С вниманием к себе.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                }
                Column(Modifier.clip(RoundedCornerShape(16.dp)).background(VitalColors.surfaceSoft)
                    .clickable { showGoals = true }.padding(horizontal = 13.dp, vertical = 11.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("◎", color = VitalColors.mint, fontSize = 20.sp)
                    Text("МОИ ЦЕЛИ", color = VitalColors.mint, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = .7.sp)
                }
            }
        }
        if (storageError.isNotBlank()) item {
            Text("Архив питания недоступен. Данные не считаются пустыми; сохранение заблокировано до устранения ошибки. $storageError",
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(VitalColors.surface).border(1.dp, VitalColors.critical.copy(alpha = .35f), RoundedCornerShape(14.dp)).padding(13.dp),
                color = VitalColors.critical, style = MaterialTheme.typography.bodySmall)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(-1L to "Вчера", 0L to "Сегодня").forEach { (offset, label) ->
                    val date = LocalDate.now().plusDays(offset)
                    val selected = selectedDate == date
                    Box(Modifier.weight(1f).clip(RoundedCornerShape(13.dp))
                        .background(if (selected) VitalColors.mint.copy(alpha = .14f) else VitalColors.surface)
                        .border(1.dp, if (selected) VitalColors.mint.copy(alpha = .45f) else VitalColors.border, RoundedCornerShape(13.dp))
                        .clickable { selectedDate = date }.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                        Text(label, color = if (selected) VitalColors.mint else VitalColors.textSecondary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("‹", Modifier.clickable { selectedDate = selectedDate.minusDays(1) }.padding(horizontal = 8.dp), color = VitalColors.mint, fontSize = 25.sp)
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(if (selectedDate == LocalDate.now()) "СЕГОДНЯ" else selectedDate.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale("ru")).replaceFirstChar { it.uppercase() },
                        color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium)
                    Text(selectedDate.format(java.time.format.DateTimeFormatter.ofPattern("d MMMM yyyy", java.util.Locale("ru"))), color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                }
                Text("›", Modifier.clickable { if (selectedDate < LocalDate.now()) selectedDate = selectedDate.plusDays(1) }.padding(horizontal = 8.dp), color = if (selectedDate < LocalDate.now()) VitalColors.mint else VitalColors.textMuted, fontSize = 25.sp)
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(27.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF1D3D34), Color(0xFF315D4A), Color(0xFF54745B))))
                .padding(19.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("ЭНЕРГИЯ ЗА ДЕНЬ", color = Color(0xFFC6D9B6), style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(totalCalories.toString(), color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.SemiBold, lineHeight = 46.sp)
                            Text(" ккал", Modifier.padding(bottom = 6.dp), color = Color.White.copy(alpha=.72f), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        val difference = (targets?.calories ?: 0) - totalCalories
                        Text(if (targets == null) "ОРИЕНТИР" else if (difference >= 0) "ОСТАЛОСЬ" else "СВЕРХ ЦЕЛИ", color = Color.White.copy(alpha=.65f), style = MaterialTheme.typography.labelMedium)
                        Text(if (targets == null) "—" else "${kotlin.math.abs(difference)} ккал", color = Color(0xFFD8E68B), style = MaterialTheme.typography.titleLarge)
                    }
                }
                NutritionBar(totalCalories.toDouble(), targets?.calories?.toDouble() ?: 0.0, Color(0xFFD8E68B))
                if (targets == null) {
                    Text("Настрой ориентир под себя — вручную или с помощью калькулятора.", color = Color.White.copy(alpha=.78f), style = MaterialTheme.typography.bodySmall)
                    Text("Настроить КБЖУ  →", Modifier.clickable { showGoals = true }.padding(vertical = 3.dp), color = Color(0xFFD8E68B), style = MaterialTheme.typography.labelLarge)
                } else {
                    Text("Цель: ${targets.calories} ккал" + if (targets.estimated) " · расчётный ориентир" else " · твоя настройка",
                        color = Color.White.copy(alpha=.65f), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(20.dp)).padding(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeading("КБЖУ")
                MacroLine("Белки", totalProtein, targets?.protein, "г", VitalColors.blue)
                MacroLine("Жиры", totalFat, targets?.fat, "г", VitalColors.terracotta)
                MacroLine("Углеводы", totalCarbs, targets?.carbs, "г", VitalColors.success)
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("ДНЕВНИК", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                    Text("Приёмы пищи", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                }
                Text("${dayEntries.size} поз.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
            }
        }
        items(nutritionMeals, key = { it }) { meal ->
            val mealEntries = dayEntries.filter { it.meal == meal }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(19.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(19.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val mealMark = when (meal) { "Завтрак" -> "☀"; "Обед" -> "◒"; "Ужин" -> "☾"; else -> "✦" }
                    Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(VitalColors.surfaceSoft), contentAlignment = Alignment.Center) {
                        Text(mealMark, color = VitalColors.mint, fontSize = 17.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(meal, color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                        Text(if (mealEntries.isEmpty()) "Пока нет записей" else "${mealEntries.size} поз.", color = VitalColors.textMuted, fontSize = 10.sp)
                    }
                    Text("${mealEntries.sumOf { it.calories }} ккал", color = VitalColors.textSecondary, style = MaterialTheme.typography.labelMedium)
                    Text("＋", Modifier.clip(CircleShape).clickable { activeMeal = meal; showFood = true }.padding(start = 11.dp, end = 5.dp), color = VitalColors.mint, fontSize = 22.sp)
                }
                if (mealEntries.isEmpty()) {
                    Text("Добавь продукты или блюдо", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                } else {
                    mealEntries.forEach { entry ->
                        Row(Modifier.fillMaxWidth().clickable {
                            editingFood = entry
                            activeMeal = entry.meal
                            showFood = true
                        }, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(entry.name, color = VitalColors.textPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(listOf(entry.portion, "Б ${fmtMacro(entry.protein)} · Ж ${fmtMacro(entry.fat)} · У ${fmtMacro(entry.carbs)}").filter { it.isNotBlank() }.joinToString(" · "),
                                    color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            Text("${entry.calories}", color = VitalColors.textSecondary, style = MaterialTheme.typography.labelLarge)
                            Text("Изменить", Modifier.padding(start = 8.dp), color = VitalColors.mint, style = MaterialTheme.typography.labelSmall)
                            Text("×", Modifier.clickable {
                                NutritionStore.deleteEntry(context, snapshot, entry.id)
                                    .onSuccess { snapshot = it; storageError = "" }
                                    .onFailure { storageError = it.message ?: "Не удалось удалить продукт." }
                            }.padding(start = 10.dp), color = VitalColors.textMuted, fontSize = 18.sp)
                        }
                    }
                }
            }
        }
        item {
            Text("Пищевая ценность вводится тобой вручную. VITAL не подставляет вымышленные значения и не отправляет дневник в AI автоматически.",
                color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
        }
    }

    if (showGoals) {
        NutritionGoalsDialog(snapshot.profile, onDismiss = { showGoals = false }) { profile ->
            val saved = persist(snapshot.copy(profile = profile))
            if (saved) showGoals = false
            saved
        }
    }
    if (showFood) {
        NutritionFoodDialog(activeMeal, selectedDate.toString(), initial = editingFood, onDismiss = {
            showFood = false
            editingFood = null
        }) { entry ->
            val previous = editingFood
            val updatedEntries = if (previous == null) listOf(entry) + snapshot.entries
                else snapshot.entries.map { if (it.id == previous.id) entry.copy(id = previous.id) else it }
            val saved = persist(snapshot.copy(entries = updatedEntries))
            if (saved) {
                showFood = false
                editingFood = null
            }
            saved
        }
    }
}

@Composable
private fun NutritionBar(value: Double, target: Double, tint: Color) {
    val fraction = if (target > 0) (value / target).coerceIn(0.0, 1.0).toFloat() else 0f
    Box(Modifier.fillMaxWidth().height(9.dp).clip(CircleShape).background(VitalColors.surfaceSoft)) {
        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(CircleShape).background(tint))
    }
}

@Composable
private fun MacroLine(label: String, value: Double, target: Int?, unit: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(tint))
                Spacer(Modifier.width(8.dp))
                Text(label, color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.weight(1f))
                Text("${fmtMacro(value)} / ${target?.toString() ?: "—"} $unit", color = VitalColors.textPrimary, style = MaterialTheme.typography.labelLarge)
            }
            NutritionBar(value, target?.toDouble() ?: 0.0, tint)
        }
    }
}

private fun fmtMacro(value: Double): String =
    if (value % 1.0 == 0.0) value.roundToInt().toString() else "%.1f".format(java.util.Locale.US, value)

@Composable
private fun NutritionFoodDialog(
    meal: String,
    date: String,
    initial: NutritionEntry? = null,
    onDismiss: () -> Unit,
    onSave: (NutritionEntry) -> Boolean
) {
    var name by remember(initial?.id) { mutableStateOf(initial?.name.orEmpty()) }
    var portion by remember(initial?.id) { mutableStateOf(initial?.portion.orEmpty()) }
    var calories by remember(initial?.id) { mutableStateOf(initial?.calories?.toString().orEmpty()) }
    var protein by remember(initial?.id) { mutableStateOf(initial?.protein?.let { fmtMacro(it) }.orEmpty()) }
    var carbs by remember(initial?.id) { mutableStateOf(initial?.carbs?.let { fmtMacro(it) }.orEmpty()) }
    var fat by remember(initial?.id) { mutableStateOf(initial?.fat?.let { fmtMacro(it) }.orEmpty()) }
    var error by remember { mutableStateOf("") }
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxWidth(.98f).fillMaxHeight(.94f),
            shape = RoundedCornerShape(25.dp),
            color = VitalColors.surface
        ) {
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(if (initial == null) "Добавить продукт" else "Изменить продукт",
                            color = VitalColors.textPrimary, style = MaterialTheme.typography.headlineSmall)
                        Text("Приём пищи · $meal", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("✕", Modifier.clickable { onDismiss() }.padding(8.dp), color = VitalColors.textMuted, fontSize = 19.sp)
                }
                Spacer(Modifier.height(12.dp))
                Column(
                    Modifier.weight(1f, fill = true).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Продукт или блюдо") }, singleLine = true)
                    OutlinedTextField(portion, { portion = it }, Modifier.fillMaxWidth(), label = { Text("Порция, например 150 г") }, singleLine = true)
                    OutlinedTextField(calories, { calories = it }, Modifier.fillMaxWidth(), label = { Text("Калории, ккал · можно пусто") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    Text("МАКРОНУТРИЕНТЫ", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(protein, { protein = it }, Modifier.weight(1f), label = { Text("Белки, г") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                        OutlinedTextField(fat, { fat = it }, Modifier.weight(1f), label = { Text("Жиры, г") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    }
                    OutlinedTextField(carbs, { carbs = it }, Modifier.fillMaxWidth(), label = { Text("Углеводы, г") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    Text("Если калории не указать, VITAL рассчитает их по формуле 4/4/9 из введённых БЖУ.",
                        color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                    if (error.isNotBlank()) Text(error, color = VitalColors.critical, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) { Text("Отмена", color = VitalColors.textSecondary) }
                    TextButton(onClick = {
                        val p = if (protein.isBlank()) 0.0 else protein.trim().replace(',', '.').toDoubleOrNull()
                        val c = if (carbs.isBlank()) 0.0 else carbs.trim().replace(',', '.').toDoubleOrNull()
                        val f = if (fat.isBlank()) 0.0 else fat.trim().replace(',', '.').toDoubleOrNull()
                        val explicitCalories = if (calories.isBlank()) null else calories.trim().toIntOrNull()
                        if (name.isBlank()) error = "Укажи название продукта или блюда."
                        else if (p == null || c == null || f == null || (calories.isNotBlank() && explicitCalories == null)) error = "Проверь числовые значения КБЖУ."
                        else {
                            val kcal = explicitCalories ?: NutritionCalculator.caloriesFromMacros(p, c, f)
                            if (listOf(p, c, f).any { !it.isFinite() || it < 0 } || kcal < 0) error = "КБЖУ должны быть неотрицательными числами."
                            else if (explicitCalories == null && p == 0.0 && c == 0.0 && f == 0.0) error = "Укажи калории или хотя бы один макронутриент."
                            else if (!onSave(NutritionEntry(
                                id = initial?.id ?: java.util.UUID.randomUUID().toString(),
                                date = date, meal = meal, name = name.trim(), portion = portion.trim(),
                                calories = kcal, protein = p, carbs = c, fat = f
                            ))) error = "Не удалось сохранить. Архив питания недоступен; проверь сообщение на основном экране."
                        }
                    }) { Text(if (initial == null) "Добавить в дневник" else "Сохранить изменения", color = VitalColors.mint) }
                }
            }
        }
    }
}

@Composable
private fun NutritionGoalsDialog(profile: NutritionProfile, onDismiss: () -> Unit, onSave: (NutritionProfile) -> Boolean) {
    var sex by remember { mutableStateOf(profile.sex) }
    var age by remember { mutableStateOf(if (profile.age > 0) profile.age.toString() else "") }
    var height by remember { mutableStateOf(if (profile.heightCm > 0) fmtMacro(profile.heightCm) else "") }
    var weight by remember { mutableStateOf(if (profile.weightKg > 0) fmtMacro(profile.weightKg) else "") }
    var activity by remember { mutableStateOf(profile.activityFactor) }
    var goal by remember { mutableStateOf(profile.goal) }
    var calories by remember { mutableStateOf(if (profile.calorieTarget > 0) profile.calorieTarget.toString() else "") }
    var protein by remember { mutableStateOf(if (profile.proteinTarget > 0) profile.proteinTarget.toString() else "") }
    var fat by remember { mutableStateOf(if (profile.fatTarget > 0) profile.fatTarget.toString() else "") }
    var carbs by remember { mutableStateOf(if (profile.carbsTarget > 0) profile.carbsTarget.toString() else "") }
    var error by remember { mutableStateOf("") }
    val activityOptions = listOf(1.2 to "Минимальная", 1.375 to "Низкая", 1.55 to "Средняя", 1.725 to "Высокая", 1.9 to "Очень высокая")
    val estimateProfile = NutritionProfile(sex, age.toIntOrNull() ?: 0, height.trim().replace(',', '.').toDoubleOrNull() ?: 0.0, weight.trim().replace(',', '.').toDoubleOrNull() ?: 0.0, activity, goal)
    val estimate = NutritionCalculator.targets(estimateProfile)
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxWidth(.98f).fillMaxHeight(.94f),
            shape = RoundedCornerShape(25.dp),
            color = VitalColors.surface
        ) {
            Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Калькулятор целей КБЖУ", color = VitalColors.textPrimary, style = MaterialTheme.typography.headlineSmall)
                        Text("Ориентир можно изменить вручную", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("✕", Modifier.clickable { onDismiss() }.padding(8.dp), color = VitalColors.textMuted, fontSize = 19.sp)
                }
                Spacer(Modifier.height(12.dp))
                Column(
                    Modifier.weight(1f, fill = true).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("ПАРАМЕТРЫ ДЛЯ РАСЧЁТА", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium)
                    Text("Пол", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Мужской", "Женский").forEach { option ->
                            Text(option, Modifier.clip(RoundedCornerShape(12.dp))
                                .background(if (sex == option) VitalColors.mint else VitalColors.surfaceSoft)
                                .clickable { sex = option }.padding(horizontal = 12.dp, vertical = 10.dp),
                                color = if (sex == option) Color.White else VitalColors.textSecondary,
                                style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(age, { age = it }, Modifier.weight(1f), label = { Text("Возраст") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                        OutlinedTextField(height, { height = it }, Modifier.weight(1f), label = { Text("Рост, см") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    }
                    OutlinedTextField(weight, { weight = it }, Modifier.fillMaxWidth(), label = { Text("Вес, кг") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    Text("Уровень активности", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        activityOptions.forEach { (factor, label) ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(11.dp))
                                    .background(if (activity == factor) VitalColors.surfaceSoft else Color.Transparent)
                                    .clickable { activity = factor }.padding(horizontal = 11.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(label, Modifier.weight(1f), color = VitalColors.textPrimary, style = MaterialTheme.typography.bodySmall)
                                if (activity == factor) Text("✓", color = VitalColors.mint, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    Text("Цель", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Снижение", "Поддержание", "Набор").forEach { option ->
                            Text(option, Modifier.clip(RoundedCornerShape(11.dp))
                                .background(if (goal == option) VitalColors.mint else VitalColors.surfaceSoft)
                                .clickable { goal = option }.padding(horizontal = 10.dp, vertical = 10.dp),
                                color = if (goal == option) Color.White else VitalColors.textSecondary,
                                style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    if (estimate != null) {
                        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp))
                            .background(VitalColors.surfaceSoft).padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (estimate.estimated) "РАСЧЁТНЫЙ ОРИЕНТИР" else "ТВОЯ ЦЕЛЬ", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium)
                            Text("${estimate.calories} ккал в день", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                            Text("Б ${estimate.protein} г · Ж ${estimate.fat} г · У ${estimate.carbs} г",
                                color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                            Text("Это расчётная оценка, а не медицинское назначение.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    } else {
                        Text("Заполни пол, возраст, рост и вес, чтобы получить ориентировочную оценку. Цели можно задать вручную.",
                            color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    Text("СВОИ ЦЕЛИ · НЕОБЯЗАТЕЛЬНО", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(calories, { calories = it }, Modifier.fillMaxWidth(), label = { Text("Калории в день · пусто = авто") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(protein, { protein = it }, Modifier.weight(1f), label = { Text("Белки, г") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                        OutlinedTextField(fat, { fat = it }, Modifier.weight(1f), label = { Text("Жиры, г") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    }
                    OutlinedTextField(carbs, { carbs = it }, Modifier.fillMaxWidth(), label = { Text("Углеводы, г") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    Text("Если не задать БЖУ вручную, белки и жиры рассчитываются как ориентиры от веса (1,6 и 0,8 г/кг), углеводы — из оставшейся калорийности. Это не медицинское назначение.",
                        color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                    if (error.isNotBlank()) Text(error, color = VitalColors.critical, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) { Text("Отмена", color = VitalColors.textSecondary) }
                    TextButton(onClick = {
                        val ageValue = age.toIntOrNull() ?: 0
                        val heightValue = height.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
                        val weightValue = weight.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
                        val calorieValue = if (calories.isBlank()) 0 else calories.toIntOrNull()
                        val p = if (protein.isBlank()) 0 else protein.toIntOrNull()
                        val c = if (carbs.isBlank()) 0 else carbs.toIntOrNull()
                        val f = if (fat.isBlank()) 0 else fat.toIntOrNull()
                        if (calorieValue == null || p == null || c == null || f == null) error = "Введи целые числовые значения целей или оставь поле пустым."
                        else if (listOf(calorieValue, p, c, f).any { it < 0 }) error = "Цели не могут быть отрицательными."
                        else if (age.isNotBlank() && ageValue !in 14..100) error = "Проверь возраст (14–100)."
                        else if (height.isNotBlank() && heightValue !in 100.0..230.0) error = "Проверь рост (100–230 см)."
                        else if (weight.isNotBlank() && weightValue !in 30.0..300.0) error = "Проверь вес (30–300 кг)."
                        else if (sex.isBlank() && (age.isNotBlank() || height.isNotBlank() || weight.isNotBlank())) error = "Выбери пол для расчёта или очисти параметры."
                        else if (!onSave(NutritionProfile(sex, ageValue, heightValue, weightValue, activity, goal, calorieValue, p, c, f))) error = "Не удалось сохранить цели. Архив питания недоступен; проверь сообщение на основном экране."
                    }) { Text("Сохранить цели", color = VitalColors.mint) }
                }
            }
        }
    }
}
