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
            // The archive write is idempotent for this stable record ID. Draft
            // cleanup is best-effort: a cleanup failure must not report a
            // successfully stored record as a failed save.
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .remove(PENDING_KEY).commit()
            saved
        }
    }

    fun discardPending(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove(PENDING_KEY).commit()
    }

    /** Direct save invoked by an explicit user action in the library UI. */
    fun saveRecord(context: Context, record: HealthRecord): Result<HealthRecord> {
        if (record.title.isBlank()) return Result.failure(IllegalArgumentException("У записи должно быть название."))
        if (record.category.isBlank()) return Result.failure(IllegalArgumentException("У записи должна быть категория."))
        if (record.date.isNotBlank() && runCatching { LocalDate.parse(record.date) }.isFailure) {
            return Result.failure(IllegalArgumentException("Дата должна быть в формате ГГГГ-ММ-ДД."))
        }
        return HealthMemoryStore.save(context, record).map { record }
    }

    /**
     * Small provider-independent tool registry. Model/provider output is never
     * executed directly: every call is validated and routed through this catalog.
     */
    data class ToolSpec(
        val name: String,
        val description: String,
        val readOnly: Boolean,
        val requiresUserConfirmation: Boolean,
        val allowedArguments: Set<String>
    )

    val registry: List<ToolSpec> = listOf(
        ToolSpec(
            name = "search_records",
            description = "Найти записи в локальной библиотеке VITAL.",
            readOnly = true,
            requiresUserConfirmation = false,
            allowedArguments = setOf("query", "limit")
        ),
        ToolSpec(
            name = "create_record",
            description = "Подготовить черновик новой записи. Сохранение требует явного подтверждения пользователя.",
            readOnly = false,
            requiresUserConfirmation = true,
            allowedArguments = setOf("title", "category", "value", "unit", "date", "notes")
        ),
        ToolSpec(
            name = "update_record",
            description = "Предложить изменение существующей записи. Требуется просмотр и подтверждение.",
            readOnly = false,
            requiresUserConfirmation = true,
            allowedArguments = setOf("record_id", "title", "category", "value", "unit", "date", "notes")
        ),
        ToolSpec(
            name = "delete_record",
            description = "Предложить удаление существующей записи. Требуется отдельное подтверждение.",
            readOnly = false,
            requiresUserConfirmation = true,
            allowedArguments = setOf("record_id")
        )
    )

    /**
     * Only the read-only tool is executable through generic dispatch today.
     * Write tools deliberately return a policy error; their dedicated UI flows
     * must create a preview and obtain confirmation before calling mutations.
     */
    fun executeReadOnly(
        context: Context,
        name: String,
        arguments: Map<String, String>
    ): Result<List<HealthRecord>> {
        val spec = registry.firstOrNull { it.name == name }
            ?: return Result.failure(IllegalArgumentException("Неизвестный инструмент VITAL: $name"))
        if (!spec.readOnly) {
            return Result.failure(IllegalStateException("Инструмент $name изменяет данные и не может выполняться автоматически."))
        }
        if (arguments.keys.any { it !in spec.allowedArguments }) {
            return Result.failure(IllegalArgumentException("Инструмент $name получил неизвестные аргументы."))
        }
        val query = arguments["query"].orEmpty().trim()
        if (query.isBlank()) {
            return Result.failure(IllegalArgumentException("Для поиска нужен непустой запрос."))
        }
        if (query.length > 300) {
            return Result.failure(IllegalArgumentException("Поисковый запрос слишком длинный."))
        }
        val limit = arguments["limit"]?.toIntOrNull() ?: 20
        if (limit !in 1..100) {
            return Result.failure(IllegalArgumentException("Лимит поиска должен быть от 1 до 100."))
        }
        return searchRecords(context, query, limit)
    }

    /**
     * Model-initiated local search is available only when the user's latest
     * message explicitly asks VITAL to consult saved personal information.
     */
    fun allowsModelRecordSearch(text: String): Boolean {
        val normalized = text.trim().lowercase()
        if (normalized.isBlank()) return false
        return Regex(
            "(?iu)(мои\\s+(?:личные\\s+)?(?:записи|данные|заметки)|моих\\s+(?:записях|данных|заметках)|по\\s+моим\\s+данным|в\\s+моей\\s+библиотеке|что\\s+я\\s+(?:сохранял|сохраняла|записывал|записывала)|что\\s+у\\s+меня\\s+сохранено|учитывая\\s+мои\\s+(?:записи|данные)|на\\s+основе\\s+моих\\s+(?:записей|данных)|my\\s+(?:saved\\s+)?(?:records|notes|data)|based\\s+on\\s+my\\s+(?:records|data))"
        ).containsMatchIn(normalized)
    }

    /** Recognizes only explicit requests to search the user's own saved records. */
    fun detectSearchQuery(text: String): String? {
        val normalized = text.trim()
        val match = Regex(
            "(?iu)^(?:найди|покажи|отыщи|поиск(?:ай)?)\\s+(?:(?:мои|в моих|все мои)\\s+)?(?:записи|заметки|данные)(?:\\s+(?:о|об|про|по)\\s+(.+))?$"
        ).matchEntire(normalized) ?: return null
        return match.groupValues.getOrNull(1).orEmpty().trim().take(300)
    }

    /** Read-only search. Returns only matching local records. */
    fun searchRecords(context: Context, query: String, limit: Int = 20): Result<List<HealthRecord>> =
        HealthMemoryStore.loadResult(context).map { records ->
            val terms = query.trim().lowercase().split(Regex("\\s+")).filter { it.length >= 2 }
            if (terms.isEmpty()) records.take(limit.coerceIn(1, 100))
            else records.map { record ->
                val haystack = listOf(record.category, record.title, record.value, record.unit, record.date, record.notes)
                    .joinToString(" ").lowercase()
                record to terms.count { haystack.contains(it) }
            }.filter { it.second > 0 }
                .sortedWith(compareByDescending<Pair<HealthRecord, Int>> { it.second }.thenByDescending { it.first.date })
                .take(limit.coerceIn(1, 100)).map { it.first }
        }

    fun proposeUpdate(existing: HealthRecord, updated: HealthRecord): VitalToolProposal =
        VitalToolProposal(
            name = "update_record",
            arguments = mapOf(
                "record_id" to existing.id,
                "title" to updated.title,
                "category" to updated.category
            ),
            requiresConfirmation = true
        )

    fun proposeDelete(existing: HealthRecord): VitalToolProposal =
        VitalToolProposal(
            name = "delete_record",
            arguments = mapOf("record_id" to existing.id, "title" to existing.title),
            requiresConfirmation = true
        )

    /** Updates an existing record without changing its identity. */
    fun updateRecord(context: Context, id: String, updated: HealthRecord): Result<HealthRecord> {
        if (updated.title.isBlank()) {
            return Result.failure(IllegalArgumentException("У записи должно быть название."))
        }
        if (updated.category.isBlank()) {
            return Result.failure(IllegalArgumentException("У записи должна быть категория."))
        }
        val records = HealthMemoryStore.loadResult(context).getOrElse { return Result.failure(it) }
        val existing = records.firstOrNull { it.id == id }
            ?: return Result.failure(IllegalArgumentException("Запись не найдена."))
        val safe = updated.copy(
            id = existing.id,
            source = if (updated.source.isBlank()) existing.source else updated.source
        )
        if (safe.title.isBlank() || safe.category.isBlank()) {
            return Result.failure(IllegalArgumentException("У записи должны быть название и категория."))
        }
        if (safe.date.isNotBlank() && runCatching { LocalDate.parse(safe.date) }.isFailure) {
            return Result.failure(IllegalArgumentException("Дата должна быть в формате ГГГГ-ММ-ДД."))
        }
        return HealthMemoryStore.save(context, safe).map { safe }
    }

    /** Deletion is a separate explicit operation, never implicit. */
    fun deleteRecord(context: Context, id: String): Result<Unit> {
        val records = HealthMemoryStore.loadResult(context).getOrElse { return Result.failure(it) }
        if (records.none { it.id == id }) {
            return Result.failure(IllegalArgumentException("Запись не найдена или уже удалена."))
        }
        return HealthMemoryStore.delete(context, id)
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
