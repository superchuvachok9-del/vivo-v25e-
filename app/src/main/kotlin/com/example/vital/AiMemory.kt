package com.example.vital

import android.content.Context

data class AiContextPack(
    val summary: String,
    val recentMessages: List<AiChatMessage>,
    val estimatedTokens: Int,
    val compacted: Boolean,
    val healthContext: String
)

/**
 * Local conversation memory.
 *
 * The original transcript remains encrypted and intact (up to the chat retention
 * limit). This class creates a compact, extractive summary for model context so
 * old turns do not have to be sent on every request.
 */
object AiMemory {
    private const val PREFS = "vital_ai_settings"
    private const val SUMMARY_KEY = "conversation_summary_v1"
    private const val COMPACT_AFTER_MESSAGES = 18
    private const val KEEP_RECENT_MESSAGES = 8
    private const val MAX_SUMMARY_CHARS = 2800
    private const val MAX_RECENT_CHARS = 9000

    fun loadSummary(context: Context): String {
        val encrypted = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(SUMMARY_KEY, null)
        return AiProvider.decryptLocal(encrypted)
    }

    fun prepare(context: Context, history: List<AiChatMessage>): AiContextPack {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        var summary = loadSummary(context)
        val valid = history.filter { it.role == "user" || it.role == "assistant" }
        var compacted = false

        val recentStart = (valid.size - KEEP_RECENT_MESSAGES).coerceAtLeast(0)
        val oldMessages = valid.take(recentStart)
        val recentMessages = valid.drop(recentStart)
        val shouldCompact = oldMessages.isNotEmpty() &&
            (valid.size >= COMPACT_AFTER_MESSAGES || oldMessages.sumOf { it.content.length } > 7000)

        if (shouldCompact) {
            summary = buildSummary(summary, oldMessages)
            prefs.edit().putString(SUMMARY_KEY, AiProvider.encryptLocal(summary)).apply()
            compacted = true
        }

        val requestMessages = if (summary.isNotBlank()) {
            trimRecent(recentMessages, MAX_RECENT_CHARS)
        } else {
            trimRecent(valid, MAX_RECENT_CHARS)
        }
        val estimated = (summary.length + requestMessages.sumOf { it.content.length } + 4) / 4
        return AiContextPack(summary, requestMessages, estimated, compacted, HealthMemoryStore.aiContext(context))
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove(SUMMARY_KEY).apply()
    }

    private fun buildSummary(previous: String, messages: List<AiChatMessage>): String {
        val facts = LinkedHashSet<String>()
        messages.asReversed().forEach { message ->
            val clean = message.content.replace(Regex("\\s+"), " ").trim()
            if (clean.isBlank()) return@forEach
            val sentences = clean.split(Regex("(?<=[.!?])\\s+"))
            val selected = if (message.role == "user") {
                sentences.take(2)
            } else {
                sentences.take(1)
            }
            selected.filter { it.length >= 18 }.forEach { sentence ->
                val label = if (message.role == "user") "Пользователь" else "VITAL"
                facts.add("• $label: ${sentence.take(450)}")
            }
        }

        if (previous.isNotBlank()) {
            previous.split("\n")
                .map { it.trim() }
                .filter { it.startsWith("• ") }
                .forEach { facts.add(it) }
        }

        val header = "Краткая память предыдущей переписки. Это выдержки из диалога, а не проверенные медицинские факты:"
        val result = StringBuilder(header)
        facts.forEach { line ->
            if (result.length + line.length + 1 <= MAX_SUMMARY_CHARS) result.append("\n").append(line)
        }
        return result.toString()
    }

    private fun trimRecent(messages: List<AiChatMessage>, maxChars: Int): List<AiChatMessage> {
        val result = ArrayList<AiChatMessage>()
        var used = 0
        for (message in messages.asReversed()) {
            val remaining = maxChars - used
            if (remaining <= 0) break
            if (message.content.length <= remaining) {
                result.add(message)
                used += message.content.length
            } else if (result.isEmpty()) {
                result.add(AiChatMessage(message.role, message.content.takeLast(remaining)))
                used += remaining
            }
        }
        return result.asReversed()
    }
}
