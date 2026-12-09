package com.example.vital

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class HealthRecord(
    val id: String = UUID.randomUUID().toString(),
    val category: String,
    val title: String,
    val value: String = "",
    val unit: String = "",
    val date: String = "",
    val notes: String = "",
    val source: String = "Введено пользователем",
    val verified: Boolean = false
)

object HealthMemoryStore {
    private const val PREFS = "vital_health_memory"
    private const val RECORDS_KEY = "records_v1"

    /**
     * Strict read: missing storage is a valid empty archive; unreadable or
     * malformed storage is an error and must never be treated as empty.
     */
    fun loadResult(context: Context): Result<List<HealthRecord>> = runCatching {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.contains(RECORDS_KEY)) return@runCatching emptyList()
        val encrypted = prefs.getString(RECORDS_KEY, null)
            ?: throw IllegalStateException("Хранилище записей повреждено: отсутствует зашифрованное содержимое.")
        val raw = AiProvider.decryptLocalResult(encrypted).getOrElse {
            throw IllegalStateException("Не удалось расшифровать записи. Данные не изменены. Не удаляй приложение и не очищай его данные.", it)
        }
        val array = try {
            JSONArray(raw)
        } catch (e: Exception) {
            throw IllegalStateException("Формат архива записей повреждён. Данные сохранены без изменений.", e)
        }
        (0 until array.length()).map { i ->
            val o = array.optJSONObject(i)
                ?: throw IllegalStateException("Запись №${i + 1} имеет неверный формат. Архив оставлен без изменений.")
            val title = o.optString("title")
            if (title.isBlank()) {
                throw IllegalStateException("В записи №${i + 1} отсутствует название. Архив оставлен без изменений.")
            }
            HealthRecord(
                id = o.optString("id").ifBlank { UUID.randomUUID().toString() },
                category = o.optString("category", "Заметка"),
                title = title,
                value = o.optString("value"),
                unit = o.optString("unit"),
                date = o.optString("date"),
                notes = o.optString("notes"),
                source = o.optString("source", "Введено пользователем"),
                verified = o.optBoolean("verified", false)
            )
        }.sortedByDescending { it.date }
    }

    // Compatibility accessor for read-only legacy callers. Mutations below
    // always use loadResult() and refuse to proceed when the archive is unreadable.
    fun load(context: Context): List<HealthRecord> = loadResult(context).getOrDefault(emptyList())

    fun save(context: Context, record: HealthRecord): Result<Unit> = runCatching {
        require(record.title.isNotBlank()) { "У записи должно быть название." }
        val records = loadResult(context).getOrElse {
            throw IllegalStateException("Не удалось безопасно прочитать архив. Сохранение отменено, существующие данные не изменены.", it)
        }.filterNot { it.id == record.id }.toMutableList()
        records.add(record)
        persist(context, records).getOrThrow()
    }

    fun delete(context: Context, id: String): Result<Unit> = runCatching {
        val records = loadResult(context).getOrElse {
            throw IllegalStateException("Не удалось безопасно прочитать архив. Удаление отменено, существующие данные не изменены.", it)
        }
        persist(context, records.filterNot { it.id == id }).getOrThrow()
    }

    /** Explicit destructive action; does not need to decrypt the archive. */
    fun clearRecords(context: Context): Result<Unit> = runCatching {
        val ok = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(RECORDS_KEY).commit()
        check(ok) { "Android не подтвердил удаление архива." }
    }

    fun exportJsonResult(context: Context): Result<String> = loadResult(context).mapCatching { loaded ->
        val records = JSONArray()
        loaded.forEach { record ->
            records.put(JSONObject()
                .put("id", record.id)
                .put("category", record.category)
                .put("title", record.title)
                .put("value", record.value)
                .put("unit", record.unit)
                .put("date", record.date)
                .put("notes", record.notes)
                .put("source", record.source)
                .put("verified", record.verified))
        }
        JSONObject()
            .put("app", "VITAL")
            .put("schema_version", 1)
            .put("exported_at", java.time.Instant.now().toString())
            .put("records", records)
            .toString(2)
    }

    // Import a VITAL JSON backup by merging new record IDs. Existing records are never overwritten.
    fun importJsonResult(context: Context, json: String): Result<Int> = runCatching {
        require(json.length <= 5_000_000) { "Файл слишком большой для безопасного импорта (максимум 5 МБ)." }
        val root = JSONObject(json)
        require(root.optString("app") == "VITAL") { "Это не файл резервной копии VITAL." }
        require(root.optInt("schema_version", 1) == 1) { "Версия резервной копии не поддерживается." }
        val array = root.optJSONArray("records")
            ?: throw IllegalArgumentException("В файле отсутствует список записей.")
        require(array.length() <= 10000) { "В архиве слишком много записей." }
        val imported = (0 until array.length()).map { index ->
            val item = array.optJSONObject(index)
                ?: throw IllegalArgumentException("Запись №${index + 1} имеет неверный формат.")
            val title = item.optString("title").trim()
            val category = item.optString("category").trim()
            require(title.isNotBlank() && category.isNotBlank()) {
                "У записи №${index + 1} отсутствует название или категория."
            }
            HealthRecord(
                id = item.optString("id").ifBlank { UUID.randomUUID().toString() },
                category = category,
                title = title,
                value = item.optString("value"),
                unit = item.optString("unit"),
                date = item.optString("date"),
                notes = item.optString("notes"),
                source = item.optString("source", "Импортировано из резервной копии"),
                verified = item.optBoolean("verified", false)
            )
        }
        val current = loadResult(context).getOrElse {
            throw IllegalStateException("Не удалось безопасно прочитать текущий архив. Импорт отменён, существующие данные не изменены.", it)
        }
        val existingIds = current.map { it.id }.toHashSet()
        val additions = imported.filter { existingIds.add(it.id) }
        persist(context, current + additions).getOrThrow()
        additions.size
    }

    // Legacy export must not silently produce an empty archive on read failure.
    fun exportJson(context: Context): String = exportJsonResult(context).getOrElse {
        throw IllegalStateException("Экспорт отменён: не удалось безопасно прочитать записи.", it)
    }

    fun allowAiContext(context: Context, providerId: String = AiProvider.load(context).providerId): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean("allow_ai_context_v2_$providerId", false)

    fun setAllowAiContext(context: Context, allowed: Boolean, providerId: String = AiProvider.load(context).providerId) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("allow_ai_context_v2_$providerId", allowed).apply()
    }

    fun aiContext(context: Context, maxChars: Int = 3500, providerId: String = AiProvider.load(context).providerId): String {
        if (!allowAiContext(context, providerId)) return ""
        val verified = loadResult(context).getOrElse { return "" }.filter { it.verified }
        if (verified.isEmpty()) return ""
        val out = StringBuilder("ПОДТВЕРЖДЁННЫЕ ПОЛЬЗОВАТЕЛЕМ ЗАПИСИ ИЗ ЛОКАЛЬНОЙ HEALTH MEMORY. Это введённые пользователем сведения, не независимая медицинская проверка. Учитывай дату, единицы и источник; не делай выводов о причинности:")
        verified.forEach { r ->
            val line = "\n• ${r.date.ifBlank { "Дата не указана" }} | ${r.category} | ${r.title}: ${r.value} ${r.unit}. ${r.notes} Источник: ${r.source}. Подтверждено пользователем."
            if (out.length + line.length > maxChars) return@forEach
            out.append(line)
        }
        return out.toString()
    }

    private fun persist(context: Context, records: List<HealthRecord>): Result<Unit> = runCatching {
        val array = JSONArray()
        records.sortedByDescending { it.date }.forEach { r ->
            array.put(JSONObject()
                .put("id", r.id)
                .put("category", r.category)
                .put("title", r.title)
                .put("value", r.value)
                .put("unit", r.unit)
                .put("date", r.date)
                .put("notes", r.notes)
                .put("source", r.source)
                .put("verified", r.verified))
        }
        val encrypted = AiProvider.encryptLocalResult(array.toString()).getOrElse {
            throw IllegalStateException("Не удалось зашифровать архив. Старые данные не изменены.", it)
        }
        val ok = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(RECORDS_KEY, encrypted).commit()
        check(ok) { "Android не подтвердил запись архива. Проверь свободное место и повтори попытку." }
    }
}
