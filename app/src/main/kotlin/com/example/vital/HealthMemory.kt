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

    fun load(context: Context): List<HealthRecord> {
        val encrypted = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(RECORDS_KEY, null)
        val raw = AiProvider.decryptLocal(encrypted)
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { i ->
                val o = array.optJSONObject(i) ?: return@mapNotNull null
                val title = o.optString("title")
                if (title.isBlank()) return@mapNotNull null
                HealthRecord(
                    id = o.optString("id"),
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
        }.getOrDefault(emptyList())
    }

    fun save(context: Context, record: HealthRecord) {
        val records = load(context).filterNot { it.id == record.id }.toMutableList()
        records.add(record)
        persist(context, records)
    }

    fun delete(context: Context, id: String) {
        persist(context, load(context).filterNot { it.id == id })
    }

    fun clearRecords(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(RECORDS_KEY).apply()
    }

    fun exportJson(context: Context): String {
        val records = JSONArray()
        load(context).forEach { record ->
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
        return JSONObject()
            .put("app", "VITAL")
            .put("exported_at", java.time.Instant.now().toString())
            .put("records", records)
            .toString(2)
    }
    fun allowAiContext(context: Context, providerId: String = AiProvider.load(context).providerId): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("allow_ai_context_v2_$providerId", false)

    fun setAllowAiContext(context: Context, allowed: Boolean, providerId: String = AiProvider.load(context).providerId) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean("allow_ai_context_v2_$providerId", allowed).apply()
    }

    fun aiContext(context: Context, maxChars: Int = 3500, providerId: String = AiProvider.load(context).providerId): String {
        if (!allowAiContext(context, providerId)) return ""
        val verified = load(context).filter { it.verified }
        if (verified.isEmpty()) return ""
        val out = StringBuilder("ПОДТВЕРЖДЁННЫЕ ПОЛЬЗОВАТЕЛЕМ ЗАПИСИ ИЗ ЛОКАЛЬНОЙ HEALTH MEMORY. Это введённые пользователем сведения, не независимая медицинская проверка. Учитывай дату, единицы и источник; не делай выводов о причинности:")
        verified.forEach { r ->
            val line = "\n• ${r.date.ifBlank { "Дата не указана" }} | ${r.category} | ${r.title}: ${r.value} ${r.unit}. ${r.notes} Источник: ${r.source}. Подтверждено пользователем."
            if (out.length + line.length > maxChars) return@forEach
            out.append(line)
        }
        return out.toString()
    }

    private fun persist(context: Context, records: List<HealthRecord>) {
        val array = JSONArray()
        records.sortedByDescending { it.date }.take(300).forEach { r ->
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
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(RECORDS_KEY, AiProvider.encryptLocal(array.toString())).apply()
    }
}
