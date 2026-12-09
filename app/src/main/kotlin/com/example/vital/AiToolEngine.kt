package com.example.vital

import android.content.Context
import org.json.JSONObject
import java.time.LocalDate

/**
 * Deterministic action boundary for VITAL.
 * The model may propose an action, but only this local layer can execute it.
 * Destructive actions are intentionally not exposed without an explicit UI flow.
 */
data class VitalToolProposal(
    val name: String,
    val arguments: Map<String, String> = emptyMap(),
    val requiresConfirmation: Boolean = true
)

object AiToolEngine {
    private const val PREFS = "vital_ai_tool_state"
    private const val PENDING_KEY = "pending_record_v1"

    fun proposeSave(record: HealthRecord): VitalToolProposal = VitalToolProposal(
        name = "create_record",
        arguments = mapOf(
            "record_id" to record.id,
            "category" to record.category,
            "title" to record.title
        ),
        requiresConfirmation = true
    )

    fun stageRecord(context: Context, record: HealthRecord): Result<Unit> = runCatching {
        require(record.title.isNotBlank()) { "У записи должно быть название." }
        require(record.category.isNotBlank()) { "У записи должна быть категория." }
        val json = JSONObject()
            .put("id", record.id)
            .put("category", record.category)
            .put("title", record.title)
            .put("value", record.value)
            .put("unit", record.unit)
            .put("date", record.date)
            .put("notes", record.notes)
            .put("source", record.source)
            .put("verified", record.verified)
        val encrypted = AiProvider.encryptLocalResult(json.toString()).getOrElse {
            throw IllegalStateException("Не удалось защитить черновик заметки.", it)
        }
        check(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(PENDING_KEY, encrypted).commit()) {
            "Не удалось сохранить черновик на устройстве."
        }
    }

    fun loadPending(context: Context): Result<HealthRecord?> = runCatching {
        val encrypted = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(PENDING_KEY, null) ?: return@runCatching null
        val raw = AiProvider.decryptLocalResult(encrypted).getOrElse {
            throw IllegalStateException("Не удалось восстановить ожидающий черновик.", it)
        }
        val o = JSONObject(raw)
        HealthRecord(
            id = o.optString("id"),
            category = o.optString("category"),
            title = o.optString("title"),
            value = o.optString("value"),
            unit = o.optString("unit"),
            date = o.optString("date"),
            notes = o.optString("notes"),
            source = o.optString("source", "Черновик VITAL"),
            verified = o.optBoolean("verified", false)
        )
    }

    /** Executes create_record only after the user explicitly confirms it. */
    fun confirmPending(context: Context): Result<HealthRecord> {
        val pending = loadPending(context).getOrElse {
            return Result.failure(it)
        } ?: return Result.failure(IllegalStateException("Нет ожидающей подтверждения записи."))
        return HealthMemoryStore.save(context, pending).map { saved ->
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .remove(PENDING_KEY).commit()
            saved
        }
    }

    fun discardPending(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove(PENDING_KEY).commit()
    }

    fun createLocalNote(text: String): HealthRecord {
        val clean = text.trim()
        require(clean.isNotBlank()) { "Текст заметки пуст." }
        return HealthRecord(
            category = "Личная заметка",
            title = clean.take(72).let { if (it.length < clean.length) "$it…" else it },
            date = LocalDate.now().toString(),
            notes = clean,
            source = "Создано по явной команде пользователя",
            verified = false
        )
    }
}
