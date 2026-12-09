package com.example.vital

import java.time.LocalDate

/**
 * Deterministic local command handling for health-record writes.
 * A record is written only after an explicit save verb, or after the user
 * confirms the follow-up question for a clearly parsed health fact.
 */
object HealthCommandInterpreter {
    data class Detection(val record: HealthRecord, val explicitSave: Boolean, val requiresAiExtraction: Boolean = false)

    private val saveVerb = Regex("(?iu)\\b(запиши|записать|сохрани|сохранить|добавь|добавить|внеси|внести|запомни)\\b")
    private val yes = setOf("да", "давай", "сохрани", "запиши", "подтверждаю", "ага", "конечно", "да сохрани", "да запиши")
    private val no = setOf("нет", "не надо", "не сохраняй", "не записывай", "просто обсудим", "не нужно")
    private val negativeSaveIntent = Regex("(?iu)\\b(не\\s+(сохраняй|сохрани|записывай|запиши|записывать|сохранять)|не надо\\s+(сохранять|записывать))\\b")
    // These requests refer to earlier conversation or ask for interpretation/structuring.
    // They must reach the AI with dialogue context, never be flattened into a raw local note.
    private val contextualSaveIntent = Regex("(?iu)\\b(это|этот|эту|такое|так|запомни|структурированн\\w*|по контексту|из переписки|из разговора)\\b")

    fun isYes(text: String): Boolean = normalize(text) in yes
    fun isNo(text: String): Boolean = normalize(text) in no

    fun detect(text: String, history: List<AiChatMessage> = emptyList()): Detection? {
        if (negativeSaveIntent.containsMatchIn(text)) return null
        val explicit = saveVerb.containsMatchIn(text)
        // Ordinary conversation is never a save request. Even clearly parsed
        // measurements or wellbeing statements stay in chat unless the user
        // explicitly asks VITAL to store them.
        if (!explicit) return null
        if (contextualSaveIntent.containsMatchIn(text) &&
            !Regex("(?iu)\\b(мой вес|мой рост|пульс|давление|температура)\\b").containsMatchIn(text)
        ) {
            // Intent detection must not depend on the local parser understanding
            // the referenced subject. The AI extraction step receives the dialogue
            // and can ask a clarifying question when the subject is still ambiguous.
            val contextual = contextualRecord(text, history) ?: HealthRecord(
                category = "Личная заметка",
                title = "Заметка из переписки",
                date = LocalDate.now().toString(),
                notes = history.takeLast(12)
                    .filter { it.role == "user" || it.role == "assistant" }
                    .joinToString("\n") { "${it.role}: ${it.content}" }
                    .takeLast(5000)
                    .ifBlank { "Контекст переписки не найден. Нужно уточнить содержание заметки." },
                source = "Черновик по явной команде пользователя",
                verified = false
            )
            // Contextual saves always become a reviewable draft first.
            return Detection(contextual, false, requiresAiExtraction = true)
        }
        val record = parseKnownMetric(text) ?: if (explicit) noteRecord(text) else null
        return record?.let { Detection(it, explicit) }
    }

    private fun contextualRecord(command: String, history: List<AiChatMessage>): HealthRecord? {
        val context = history.takeLast(8).filter { it.content.isNotBlank() }
        val previousText = context.joinToString("\n") { it.content }.trim()
        if (previousText.isBlank()) return null

        val combined = (previousText + "\n" + command).takeLast(6000)
        val lower = combined.lowercase()
        val frequency = Regex("(?iu)(кажд(?:ый|ую)\\s+день|ежедневно|[0-9]+\\s*раза?\\s+в\\s+(?:неделю|день|месяц)|раз\\s+в\\s+(?:неделю|день|месяц))")
            .find(command)?.value
            ?: Regex("(?iu)(кажд(?:ый|ую)\\s+день|ежедневно|[0-9]+\\s*раза?\\s+в\\s+(?:неделю|день|месяц)|раз\\s+в\\s+(?:неделю|день|месяц))")
                .find(previousText)?.value

        val category = when {
            listOf("лекарств", "препарат", "таблет", "витамин", "добавк", "сыворот", "крем", "средств").any { lower.contains(it) } -> "Препарат или средство"
            listOf("завтрак", "обед", "ужин", "питани", "калори", "съед").any { lower.contains(it) } -> "Питание"
            listOf("сон", "спать", "просып", "отбой").any { lower.contains(it) } -> "Сон и режим"
            listOf("трениров", "упражнен", "ходьб", "бег").any { lower.contains(it) } -> "Активность"
            else -> "Личная заметка"
        }
        val title = when (category) {
            "Препарат или средство" -> "Режим применения средства"
            "Питание" -> "План питания"
            "Сон и режим" -> "Режим сна"
            "Активность" -> "План активности"
            else -> "Заметка по контексту диалога"
        }
        val details = buildString {
            append("Сформировано из предыдущей переписки VITAL.\n")
            if (frequency != null) append("Частота/режим: ").append(frequency).append(".\n")
            append("Контекст для проверки: ").append(previousText.takeLast(3500))
            if (frequency == null) append("\nЧастота и расписание не указаны.")
        }
        return HealthRecord(
            category = category,
            title = title,
            date = LocalDate.now().toString(),
            notes = details,
            source = "Структурировано из контекста переписки по запросу пользователя",
            verified = false
        )
    }

    fun pendingFromHistory(messages: List<AiChatMessage>): HealthRecord? {
        val last = messages.lastOrNull() ?: return null
        if (last.role != "assistant" || !last.content.contains("Хочешь, чтобы я сохранил", ignoreCase = true)) return null
        val previousUser = messages.dropLast(1).lastOrNull { it.role == "user" } ?: return null
        return detect(previousUser.content)?.takeIf { !it.explicitSave }?.record
    }

    private fun parseKnownMetric(text: String): HealthRecord? {
        val normalized = text.lowercase()
        if (Regex("(?iu)\\b(примерно|около|возможно|может быть|от|до|или|не уверен|не уверена)\\b").containsMatchIn(normalized)) return null
        val date = when {
            normalized.contains("позавчера") -> LocalDate.now().minusDays(2).toString()
            normalized.contains("вчера") -> LocalDate.now().minusDays(1).toString()
            else -> LocalDate.now().toString()
        }

        fun match(pattern: Regex): MatchResult? = pattern.find(normalized)
        fun record(title: String, value: String, unit: String, category: String = "Измерение") =
            HealthRecord(
                category = category,
                title = title,
                value = value.replace(',', '.'),
                unit = unit,
                date = date,
                notes = text.trim(),
                source = "Введено пользователем в чате VITAL",
                verified = false
            )

        val number = "([0-9]+(?:[.,][0-9]+)?)"
        val weight = match(Regex("(?:вес|вешу)\\D{0,24}$number\\s*(кг|килограмм(?:а|ов)?)"))
        if (weight != null) return record("Вес", weight.groupValues[1], "кг")

        val height = match(Regex("(?:рост)\\D{0,24}$number\\s*(см|сантиметр(?:а|ов)?)"))
        if (height != null) return record("Рост", height.groupValues[1], "см")

        val temperature = match(Regex("(?:температура|температура тела)\\D{0,24}$number\\s*(°?c|°?с|градус(?:а|ов)?)"))
        if (temperature != null) return record("Температура тела", temperature.groupValues[1], "°C")

        val pulse = match(Regex("(?:пульс)\\D{0,24}$number\\s*(уд/?мин|ударов(?: в минуту)?|bpm)?"))
        if (pulse != null) return record("Пульс", pulse.groupValues[1], "уд/мин")

        val pressure = match(Regex("(?:давление|артериальное давление)\\D{0,24}([0-9]{2,3})\\s*(?:/|-|на)\\s*([0-9]{2,3})"))
        if (pressure != null) return record("Артериальное давление", "${pressure.groupValues[1]}/${pressure.groupValues[2]}", "мм рт. ст.")

        val wellbeing = Regex("(?iu)(я\\s+(сегодня\\s+)?(плохо спал[а]?|не выспал(ся|ась)|устал[а]?|чувствую себя)|у меня\\s+(болит|тошнит|головокружение)|сегодня\\s+(болит|тошнит|чувствую себя))").containsMatchIn(normalized)
        if (wellbeing) {
            return HealthRecord(
                category = "Самочувствие",
                title = "Самочувствие",
                date = date,
                notes = text.trim(),
                source = "Введено пользователем в чате VITAL",
                verified = false
            )
        }

        return null
    }

    private fun noteRecord(text: String): HealthRecord {
        val content = text.replace(saveVerb, "").trim().trim(',', ':', '.', ' ')
        val lower = content.lowercase()
        val category = when {
            listOf("лекарств", "препарат", "таблет", "витамин", "добавк").any { lower.contains(it) } -> "Препарат или добавка"
            listOf("анализ", "глюкоз", "холестерин", "гемоглобин", "ферритин", "результат").any { lower.contains(it) } -> "Лабораторный результат"
            listOf("съел", "съела", "выпил", "выпила", "завтрак", "обед", "ужин", "питани", "калори").any { lower.contains(it) } -> "Питание"
            listOf("сон", "спал", "спала", "самочувств", "болит", "симптом").any { lower.contains(it) } -> "Самочувствие"
            Regex("(?iu)\\b(вес|рост|давление|пульс|температура)\\b").containsMatchIn(content) -> "Измерение"
            else -> "Другое"
        }
        val title = when (category) {
            "Препарат или добавка" -> "Запись о препарате"
            "Лабораторный результат" -> "Результат анализа"
            "Питание" -> "Запись о питании"
            "Самочувствие" -> "Запись о самочувствии"
            "Измерение" -> "Измерение здоровья"
            else -> "Заметка из чата VITAL"
        }
        return HealthRecord(
            category = category,
            title = title,
            date = LocalDate.now().toString(),
            notes = content.ifBlank { text.trim() },
            source = "Сохранено по явной команде пользователя",
            verified = false
        )
    }

    private fun normalize(text: String): String =
        text.lowercase().trim().replace(Regex("[.!?]+$"), "").replace(Regex("\\s+"), " ")
}
