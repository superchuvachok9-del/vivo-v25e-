package com.example.vital

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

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

data class VitalPlanStep(
    val kind: String,
    val title: String,
    val detail: String = ""
)

data class VitalPendingAction(
    val id: String,
    val name: String,
    val recordId: String,
    val record: HealthRecord,
    val summary: String,
    val originalRecord: HealthRecord? = null,
    val planGoal: String = "",
    val planSteps: List<VitalPlanStep> = emptyList()
)

data class VitalActionResult(
    val name: String,
    val record: HealthRecord?,
    val summary: String
)

object AiToolEngine {
    private const val PREFS = "vital_ai_tool_state"
    private const val PENDING_KEY = "pending_record_v1"
    private const val PENDING_ACTION_KEY = "pending_action_v1"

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
        val existingAction = loadPendingAction(context).getOrElse { throw it }
        require(existingAction == null) { "Сначала подтверди или отмени ожидающее действие." }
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
        return HealthMemoryStore.save(context, pending).map {
            // HealthMemoryStore.save returns Result<Unit>, so return the
            // original record after the archive write succeeds.
            // Draft cleanup is best-effort and must not turn a successful
            // archive write into a reported save failure.
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .remove(PENDING_KEY).commit()
            pending
        }
    }

    fun discardPending(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove(PENDING_KEY).commit()
    }


    /**
     * Validates model-proposed actions and stores exactly one encrypted pending action.
     * This method never mutates the record archive.
     */
    fun stageModelAction(
        context: Context,
        name: String,
        arguments: Map<String, String>,
        planGoal: String = "",
        precedingSteps: List<VitalPlanStep> = emptyList()
    ): Result<VitalPendingAction> = runCatching {
        require(precedingSteps.size <= 4) { "План слишком длинный. Раздели задачу на более короткие шаги." }
        require(precedingSteps.all { it.kind == "read" && it.title.isNotBlank() &&
            it.title.length <= 120 && it.detail.length <= 240 }) {
            "План содержит недопустимый шаг."
        }
        val spec = registry.firstOrNull { it.name == name }
            ?: throw IllegalArgumentException("Неизвестное действие VITAL.")
        require(!spec.readOnly && spec.requiresUserConfirmation) {
            "Инструмент $name не является подтверждаемым действием."
        }
        require(arguments.keys.all { it in spec.allowedArguments }) {
            "Действие содержит неизвестные аргументы."
        }
        val existingPending = loadPendingAction(context).getOrElse { throw it }
        require(existingPending == null) {
            "Уже есть неподтверждённое действие. Сначала подтверди или отмени его."
        }
        val legacyPending = loadPending(context).getOrElse { throw it }
        require(legacyPending == null) {
            "Уже есть неподтверждённый черновик записи. Сначала подтверди или отмени его."
        }

        val records = HealthMemoryStore.loadResult(context).getOrElse { throw it }
        val actionRecord: HealthRecord
        val recordId: String
        val summary: String
        var originalRecord: HealthRecord? = null
        when (name) {
            "create_record" -> {
                val title = arguments["title"].orEmpty().trim()
                val category = arguments["category"].orEmpty().trim()
                val notes = arguments["notes"].orEmpty().trim()
                require(title.isNotBlank() && category.isNotBlank() && notes.isNotBlank()) {
                    "Для новой записи нужны название, категория и подробности."
                }
                require(title.length <= 160 && category.length <= 80 && notes.length <= 4000) {
                    "Содержание новой записи слишком велико."
                }
                val date = arguments["date"].orEmpty().trim()
                if (date.isNotBlank()) LocalDate.parse(date)
                actionRecord = HealthRecord(
                    id = UUID.randomUUID().toString(),
                    category = category,
                    title = title,
                    value = arguments["value"].orEmpty().take(120),
                    unit = arguments["unit"].orEmpty().take(40),
                    date = date,
                    notes = notes,
                    source = "Подготовлено AI по явной команде пользователя; требует проверки",
                    verified = false
                )
                recordId = actionRecord.id
                summary = "Создать запись «$title» в категории «$category»."
            }
            "update_record" -> {
                recordId = arguments["record_id"].orEmpty().trim()
                require(recordId.isNotBlank()) { "Для изменения нужно указать ID записи." }
                val current = records.firstOrNull { it.id == recordId }
                    ?: throw IllegalArgumentException("Запись для изменения не найдена.")
                originalRecord = current
                val date = arguments["date"]?.trim() ?: current.date
                if (date.isNotBlank()) LocalDate.parse(date)
                actionRecord = current.copy(
                    title = arguments["title"]?.trim()?.takeIf { it.isNotBlank() } ?: current.title,
                    category = arguments["category"]?.trim()?.takeIf { it.isNotBlank() } ?: current.category,
                    value = arguments["value"] ?: current.value,
                    unit = arguments["unit"] ?: current.unit,
                    date = date,
                    notes = arguments["notes"] ?: current.notes,
                    source = "Изменение предложено AI; требует подтверждения"
                )
                require(actionRecord.title.length <= 160 && actionRecord.category.length <= 80 &&
                    actionRecord.notes.length <= 4000 && actionRecord.unit.length <= 40) {
                    "Изменённая запись слишком велика."
                }
                summary = "Изменить запись «${current.title}»."
            }
            "delete_record" -> {
                recordId = arguments["record_id"].orEmpty().trim()
                require(recordId.isNotBlank()) { "Для удаления нужно указать ID записи." }
                actionRecord = records.firstOrNull { it.id == recordId }
                    ?: throw IllegalArgumentException("Запись для удаления не найдена.")
                originalRecord = actionRecord
                summary = "Удалить запись «${actionRecord.title}»."
            }
            else -> throw IllegalArgumentException("Действие $name пока не поддерживается.")
        }

        val boundedGoal = planGoal.trim().take(240)
        val planSteps = precedingSteps.toMutableList().apply {
            add(VitalPlanStep(
                kind = "write",
                title = when (name) {
                    "create_record" -> "Подготовить новую запись"
                    "update_record" -> "Подготовить изменение найденной записи"
                    "delete_record" -> "Подготовить удаление найденной записи"
                    else -> "Подготовить действие"
                },
                detail = summary
            ))
        }
        val pending = VitalPendingAction(
            id = UUID.randomUUID().toString(),
            name = name,
            recordId = recordId,
            record = actionRecord,
            summary = summary,
            originalRecord = originalRecord,
            planGoal = boundedGoal,
            planSteps = planSteps
        )
        val json = JSONObject()
            .put("id", pending.id)
            .put("name", pending.name)
            .put("record_id", pending.recordId)
            .put("summary", pending.summary)
            .put("record", recordToJson(pending.record))
            .put("plan_goal", pending.planGoal)
            .put("plan_steps", JSONArray().apply {
                pending.planSteps.forEach { step ->
                    put(JSONObject().put("kind", step.kind).put("title", step.title).put("detail", step.detail))
                }
            })
        if (pending.originalRecord != null) {
            json.put("original_record", recordToJson(pending.originalRecord))
        }
        val encrypted = AiProvider.encryptLocalResult(json.toString()).getOrElse {
            throw IllegalStateException("Не удалось зашифровать ожидающее действие.", it)
        }
        check(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(PENDING_ACTION_KEY, encrypted).commit()) {
            "Не удалось сохранить ожидающее действие на устройстве."
        }
        pending
    }

    fun loadPendingAction(context: Context): Result<VitalPendingAction?> = runCatching {
        val encrypted = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(PENDING_ACTION_KEY, null) ?: return@runCatching null
        val raw = AiProvider.decryptLocalResult(encrypted).getOrElse { throw it }
        val json = JSONObject(raw)
        VitalPendingAction(
            id = json.optString("id"),
            name = json.optString("name"),
            recordId = json.optString("record_id"),
            record = recordFromJson(json.getJSONObject("record")),
            summary = json.optString("summary"),
            originalRecord = json.optJSONObject("original_record")?.let(::recordFromJson),
            planGoal = json.optString("plan_goal").take(240),
            planSteps = if (!json.has("plan_steps")) {
                // Backward compatibility for pending actions created before planner metadata.
                listOf(VitalPlanStep("write", "Подготовить действие", json.optString("summary").take(240)))
            } else {
                val steps = json.optJSONArray("plan_steps")
                    ?: throw IllegalArgumentException("Список шагов плана повреждён.")
                require(steps.length() in 1..5) { "План ожидающего действия повреждён." }
                (0 until steps.length()).map { index ->
                    val step = steps.optJSONObject(index)
                        ?: throw IllegalArgumentException("Шаг плана имеет неверный формат.")
                    VitalPlanStep(
                        kind = step.optString("kind"),
                        title = step.optString("title").take(120),
                        detail = step.optString("detail").take(240)
                    )
                }
            }
        ).also {
            require(it.id.isNotBlank() && it.recordId.isNotBlank() &&
                it.name in setOf("create_record", "update_record", "delete_record") &&
                it.record.id == it.recordId &&
                (it.originalRecord == null || it.originalRecord.id == it.recordId) &&
                (it.name == "create_record" || it.originalRecord != null) &&
                it.planSteps.size <= 5 &&
                it.planSteps.all { step -> step.kind in setOf("read", "write") && step.title.isNotBlank() } &&
                it.planSteps.count { step -> step.kind == "write" } == 1 &&
                it.planSteps.lastOrNull()?.kind == "write") {
                "Ожидающее действие повреждено или имеет неизвестный формат."
            }
        }
    }

    /**
     * Applies one pending action after the UI has explicitly obtained confirmation.
     * Create/update are idempotent by stable record ID; repeating a completed delete
     * is treated as success when the target is already absent.
     */
    fun confirmPendingAction(context: Context): Result<VitalActionResult> {
        val pending = loadPendingAction(context).getOrElse { return Result.failure(it) }
            ?: return Result.failure(IllegalStateException("Нет ожидающего действия."))
        val records = HealthMemoryStore.loadResult(context).getOrElse {
            return Result.failure(it)
        }
        val current = records.firstOrNull { it.id == pending.recordId }

        val applied: Result<HealthRecord?> = when (pending.name) {
            "create_record" -> {
                // A retry after a successful archive write must not overwrite an
                // unrelated record that happens to share the staged ID.
                when {
                    current == pending.record -> Result.success(current)
                    current != null -> Result.failure(
                        IllegalStateException("ID новой записи уже занят другой записью. Черновик не применён.")
                    )
                    else -> HealthMemoryStore.save(context, pending.record).map { pending.record }
                }
            }
            "update_record" -> {
                val existing = current
                    ?: return Result.failure(IllegalStateException("Запись уже отсутствует. Подготовь действие заново."))
                when {
                    existing == pending.record -> Result.success(existing)
                    pending.originalRecord != null && existing != pending.originalRecord ->
                        Result.failure(IllegalStateException("Запись изменилась после подготовки. Отмени черновик и подготовь изменение заново."))
                    else -> updateRecord(context, pending.recordId, pending.record).map { it }
                }
            }
            "delete_record" -> {
                when {
                    current == null -> Result.success(null)
                    pending.originalRecord != null && current != pending.originalRecord ->
                        Result.failure(IllegalStateException("Запись изменилась после подготовки. Отмени черновик и проверь цель удаления заново."))
                    else -> deleteRecord(context, pending.recordId).map { null }
                }
            }
            else -> Result.failure(IllegalArgumentException("Неизвестное ожидающее действие."))
        }
        return applied.map { saved ->
            // Cleanup is best-effort. If persistence fails, the pending action remains
            // and the equality checks above safely recognize a completed retry.
            runCatching {
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().remove(PENDING_ACTION_KEY).commit()
            }
            VitalActionResult(pending.name, saved, pending.summary)
        }
    }

    fun discardPendingAction(context: Context): Result<Unit> = runCatching {
        check(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(PENDING_ACTION_KEY).commit()) {
            "Не удалось удалить черновик действия."
        }
    }

    private fun recordToJson(record: HealthRecord): JSONObject = JSONObject()
        .put("id", record.id)
        .put("category", record.category)
        .put("title", record.title)
        .put("value", record.value)
        .put("unit", record.unit)
        .put("date", record.date)
        .put("notes", record.notes)
        .put("source", record.source)
        .put("verified", record.verified)

    private fun recordFromJson(json: JSONObject): HealthRecord = HealthRecord(
        id = json.optString("id"),
        category = json.optString("category"),
        title = json.optString("title"),
        value = json.optString("value"),
        unit = json.optString("unit"),
        date = json.optString("date"),
        notes = json.optString("notes"),
        source = json.optString("source"),
        verified = json.optBoolean("verified", false)
    )

    fun requestedModelActions(text: String): Set<String> {
        val q = text.trim().lowercase()
        if (q.isBlank()) return emptySet()
        val actions = linkedSetOf<String>()
        val deniesSearch = Regex("(?iu)(?:не|don't|do not|never)(?:\\s+\\p{L}+){0,4}\\s+(?:ищ\\p{L}*|иск\\p{L}*|смотр\\p{L}*|чита\\p{L}*|использ\\p{L}*|обраща\\p{L}*|\\blook\\b|search|read|use)\\b").containsMatchIn(q)
        // Generic verbs like "покажи пример" must never expose private-record tools.
        // Search is enabled only when the latest message explicitly refers to the user's
        // own saved records/data/results.
        if (!deniesSearch && allowsModelRecordSearch(text)) {
            actions.add("search_records")
        }
        val deniesCreate = Regex("(?iu)(?:не|don't|do not|never)(?:\\s+\\p{L}+){0,4}\\s+(?:запис\\p{L}*|сохран\\p{L}*|добав\\p{L}*|созда\\p{L}*|save|create)\\b").containsMatchIn(q)
        if (!deniesCreate && Regex("(?iu)(запиши|сохрани|добавь\\s+(?:запись|заметку)|создай\\s+(?:запись|заметку)|добавить\\s+(?:запись|заметку)|save\\s+(?:this|a\\s+note)|create\\s+(?:a\\s+)?record)").containsMatchIn(q)) {
            actions.add("create_record")
        }
        val deniesUpdate = Regex("(?iu)(?:не|don't|do not|never)(?:\\s+\\p{L}+){0,4}\\s+(?:измен\\p{L}*|исправ\\p{L}*|обнов\\p{L}*|редактир\\p{L}*|поменя\\p{L}*|update|edit)\\b").containsMatchIn(q)
        if (!deniesSearch && !deniesUpdate && Regex("(?iu)(измени|изменить|исправь|обнови|отредактируй|поменяй|\\bupdate\\b|\\bedit\\b)").containsMatchIn(q)) {
            actions.add("search_records")
            actions.add("update_record")
        }
        val deniesDelete = Regex("(?iu)(?:не|don't|do not|never)(?:\\s+\\p{L}+){0,4}\\s+(?:удал\\p{L}*|убира\\p{L}*|delete|remove)\\b").containsMatchIn(q)
        if (!deniesSearch && !deniesDelete && Regex("(?iu)(удали|удалить|убери\\s+запись|\\bdelete\\b|\\bremove\\s+(?:this|the)\\s+record)").containsMatchIn(q)) {
            actions.add("search_records")
            actions.add("delete_record")
        }
        return actions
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
     * Generic dispatch remains read-only. Model write proposals use stageModelAction(),
     * which validates and encrypts a pending action without mutating the archive.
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
        if (Regex("(?iu)(?:не|don't|do not|never)\\s+(?:ищи|ищите|смотри|читай|используй|обращайся|search|read|use)\\b").containsMatchIn(normalized)) return false
        return Regex(
            "(?iu)(мои\\s+(?:личные\\s+)?(?:сохранённые\\s+)?(?:записи|данные|заметки|анализы|результаты|показатели)|моих\\s+(?:сохранённых\\s+)?(?:записях|данных|заметках|анализах|результатах|показателях)|по\\s+моим\\s+данным|в\\s+моей\\s+библиотеке|что\\s+я\\s+(?:сохранял|сохраняла|записывал|записывала)|что\\s+у\\s+меня\\s+сохранено|учитывая\\s+мои\\s+(?:сохранённые\\s+)?(?:записи|данные|результаты|анализы)|на\\s+основе\\s+моих\\s+(?:сохранённых\\s+)?(?:записей|данных|результатов|анализов)|my\\s+(?:saved\\s+)?(?:records|notes|data|results|tests)|based\\s+on\\s+my\\s+(?:records|data|results|tests))"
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
