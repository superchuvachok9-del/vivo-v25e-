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
    private const val SUMMARY_THROUGH_ID_KEY = "conversation_summary_through_id_v1"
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
        var summarizedCount = prefs.getInt("conversation_summarized_count_v1", 0)
        val summarizedThroughId = prefs.getString(SUMMARY_THROUGH_ID_KEY, null).orEmpty()

        // Stable message identity is authoritative for new summaries. If the anchor
        // was trimmed by the 300-message retention cap, the remaining transcript is
        // newer than the summary and can be sent in full. Legacy count-only summaries
        // continue to work until the next successful compaction.
        if (summarizedThroughId.isNotBlank()) {
            val anchorIndex = valid.indexOfFirst { it.id == summarizedThroughId }
            summarizedCount = if (anchorIndex >= 0) anchorIndex + 1 else 0
        }

        // If the transcript was cleared or replaced, never attach an unrelated old summary.
        if (summarizedCount > valid.size) {
            summary = ""
            summarizedCount = 0
            prefs.edit().remove(SUMMARY_KEY)
                .remove(SUMMARY_THROUGH_ID_KEY)
                .putInt("conversation_summarized_count_v1", 0).apply()
        }

        val pendingOldMessages = if (recentStart > summarizedCount) {
            valid.subList(summarizedCount, recentStart)
        } else emptyList()

        val pendingChars = pendingOldMessages.sumOf { it.content.length }
        val shouldCompact = pendingOldMessages.isNotEmpty() &&
            (valid.size >= COMPACT_AFTER_MESSAGES || pendingChars > 7000)

        if (shouldCompact) {
            summary = buildSummary(summary, pendingOldMessages)
            prefs.edit()
                .putString(SUMMARY_KEY, AiProvider.encryptLocal(summary))
                .putInt("conversation_summarized_count_v1", recentStart)
                .putString(SUMMARY_THROUGH_ID_KEY, valid[recentStart - 1].id)
                .apply()
            summarizedCount = recentStart
            compacted = true
        }

        val requestMessages = if (summary.isNotBlank()) {
            trimRecent(valid.drop(summarizedCount), MAX_RECENT_CHARS)
        } else {
            trimRecent(valid, MAX_RECENT_CHARS)
        }
        val estimated = (summary.length + requestMessages.sumOf { it.content.length } + 4) / 4
        return AiContextPack(summary, requestMessages, estimated, compacted, HealthMemoryStore.aiContext(context))
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove(SUMMARY_KEY)
            .remove("conversation_summarized_count_v1")
            .remove(SUMMARY_THROUGH_ID_KEY)
            .apply()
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
                result.add(AiChatMessage(message.role, message.content.takeLast(remaining), message.id, message.timestampMillis))
                used += remaining
            }
        }
        return result.asReversed()
    }
}
