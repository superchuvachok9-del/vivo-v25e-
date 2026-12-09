package com.example.vital

import android.content.Context

/**
 * VITAL Brain is the orchestration boundary between the chat, local memory,
 * optional health context and explicit cloud-consent policy.
 *
 * It does not diagnose or silently write medical facts. User-approved saves
 * are stored as unverified notes until the user reviews them.
 */
data class VitalBrainRequestContext(
    val conversation: AiContextPack,
    val healthRecordsAvailable: Int,
    val healthContextIncluded: Boolean
)

object VitalBrain {
    fun prepare(context: Context, history: List<AiChatMessage>): Result<VitalBrainRequestContext> {
        if (!AiProvider.hasCloudConsent(context)) {
            return Result.failure(IllegalStateException("Сначала нужно разрешить отправку сообщения выбранному AI-провайдеру."))
        }
        return runCatching {
            val healthRecordsAvailable = if (HealthMemoryStore.allowAiContext(context)) {
                HealthMemoryStore.loadResult(context).getOrElse {
                    throw IllegalStateException(
                        "Не удалось безопасно прочитать личный архив. Контекст не подготовлен, чтобы не принять ошибку хранения за отсутствие записей.",
                        it
                    )
                }.size
            } else 0
            val pack = AiMemory.prepare(context, history)
            VitalBrainRequestContext(
                conversation = pack,
                healthRecordsAvailable = healthRecordsAvailable,
                healthContextIncluded = pack.healthContext.isNotBlank()
            )
        }
    }

    fun saveAssistantNote(context: Context, answer: String): Result<HealthRecord> {
        val record = HealthRecord(
            category = "Другое",
            title = "Заметка из диалога с VITAL",
            date = java.time.LocalDate.now().toString(),
            notes = answer.trim(),
            source = "Сохранено пользователем из ответа VITAL",
            verified = false
        )
        return HealthMemoryStore.save(context, record).map { record }
    }
}
