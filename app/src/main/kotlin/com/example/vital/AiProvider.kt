package com.example.vital

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class AiProviderSettings(
    val endpoint: String = "https://openrouter.ai/api/v1",
    val model: String = "",
    val apiKey: String = "",
    val providerId: String = "openrouter"
)

data class AiProviderOption(val id: String, val name: String, val endpoint: String)



data class AiChatMessage(val role: String, val content: String)

object AiProvider {
    private const val PREFS = "vital_ai_settings"
    private const val KEY_ALIAS = "vital_ai_master_key"
    private const val CONSENT_KEY = "external_ai_consent_v1"
    private val main = Handler(Looper.getMainLooper())

    val providers = listOf(
        AiProviderOption("openrouter", "OpenRouter", "https://openrouter.ai/api/v1"),
        AiProviderOption("opencode", "OpenCode Zen", "https://opencode.ai/zen/v1"),
        AiProviderOption("openai", "OpenAI", "https://api.openai.com/v1"),
        AiProviderOption("deepseek", "DeepSeek", "https://api.deepseek.com"),
        AiProviderOption("groq", "Groq", "https://api.groq.com/openai/v1"),
        AiProviderOption("together", "Together AI", "https://api.together.xyz/v1"),
        AiProviderOption("mistral", "Mistral AI", "https://api.mistral.ai/v1"),
        AiProviderOption("cerebras", "Cerebras", "https://api.cerebras.ai/v1"),
        AiProviderOption("fireworks", "Fireworks AI", "https://api.fireworks.ai/inference/v1")
    )

    fun endpointFor(providerId: String): String =
        providers.firstOrNull { it.id == providerId }?.endpoint ?: providers.first().endpoint

    fun load(context: Context): AiProviderSettings {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val oldEndpoint = p.getString("endpoint", null)
        val providerId = p.getString("provider_id", null)
            ?: providers.firstOrNull { it.endpoint == oldEndpoint }?.id
            ?: "openrouter"
        val endpoint = endpointFor(providerId)
        return AiProviderSettings(
            endpoint = endpoint,
            model = p.getString("model", "") ?: "",
            apiKey = decrypt(p.getString("secret", null)),
            providerId = providerId
        )
    }

    fun save(context: Context, settings: AiProviderSettings) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        p.edit()
            .putString("provider_id", settings.providerId)
            .putString("endpoint", settings.endpoint.trim().trimEnd('/'))
            .putString("model", settings.model.trim())
            .putString("secret", encrypt(settings.apiKey.trim()))
            .apply()
    }

    fun clearKey(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove("secret").apply()
    }

    fun loadConversation(context: Context): List<AiChatMessage> {
        val encrypted = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("conversation_v1", null) ?: return emptyList()
        val raw = decrypt(encrypted)
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val role = item.optString("role")
                val content = item.optString("content")
                if ((role == "user" || role == "assistant") && content.isNotBlank()) AiChatMessage(role, content) else null
            }.takeLast(80)
        }.getOrDefault(emptyList())
    }

    fun saveConversation(context: Context, messages: List<AiChatMessage>) {
        val array = JSONArray()
        messages.takeLast(80).forEach { message ->
            if (message.role == "user" || message.role == "assistant") {
                array.put(JSONObject().put("role", message.role).put("content", message.content))
            }
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("conversation_v1", encrypt(array.toString())).apply()
    }

    fun clearConversation(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove("conversation_v1").apply()
    }

    fun hasCloudConsent(context: Context): Boolean = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(CONSENT_KEY, false)

    fun setCloudConsent(context: Context, allowed: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(CONSENT_KEY, allowed).apply()
    }

    fun isConfigured(context: Context): Boolean {
        val s = load(context)
        return s.endpoint.startsWith("https://") && s.model.isNotBlank() && s.apiKey.isNotBlank()
    }

    fun fetchModels(context: Context, settings: AiProviderSettings, callback: (Result<List<String>>) -> Unit) {
        Thread {
            val result = runCatching {
                require(settings.endpoint.startsWith("https://")) { "Для безопасности используй HTTPS endpoint." }
                require(settings.apiKey.isNotBlank()) { "Введи API-ключ." }
                val conn = open(settings.endpoint.trimEnd('/') + "/models", settings.apiKey)
                try {
                    val body = readBody(conn)
                    val json = JSONObject(body)
                    val data = json.optJSONArray("data") ?: JSONArray()
                    val models = ArrayList<String>()
                    for (i in 0 until data.length()) {
                        val id = data.optJSONObject(i)?.optString("id").orEmpty()
                        if (id.isNotBlank()) models.add(id)
                    }
                    models.distinct().sorted()
                } finally { conn.disconnect() }
            }
            main.post { callback(result) }
        }.start()
    }

    fun send(
        settings: AiProviderSettings,
        history: List<AiChatMessage>,
        callback: (Result<String>) -> Unit
    ) {
        Thread {
            val result = runCatching {
                require(settings.endpoint.startsWith("https://")) { "Для безопасности используй HTTPS endpoint." }
                require(settings.apiKey.isNotBlank()) { "Добавь API-ключ в Профиле → AI-провайдер." }
                require(settings.model.isNotBlank()) { "Выбери модель в настройках AI-провайдера." }
                val messages = JSONArray()
                messages.put(JSONObject().put("role", "system").put("content",
                    """Ты — VITAL, персональный AI-помощник по здоровью.
ТВОЯ РОЛЬ: помогать понимать здоровье и медицинскую информацию, а не заменять врача.
ТОЧНОСТЬ: никогда не выдумывай анализы, диагнозы, лекарства, дозировки, даты, источники или доступ к данным приложения. Если личные записи не переданы в сообщении, прямо скажи, что не видишь их. Не делай вид, что помнишь данные из других чатов.
БЕЗОПАСНОСТЬ: не ставь диагноз и не назначай/отменяй лечение. Разделяй подтверждённые факты, вероятные объяснения и неизвестное. Учитывай единицы и референсы только если они предоставлены. При потенциально неотложных симптомах советуй немедленно обратиться в местную экстренную службу.
ОТВЕТЫ: отвечай на языке пользователя, спокойно и конкретно. Сначала прямой вывод, затем краткое объяснение и следующие шаги. Для простого вопроса отвечай кратко; для сложного структурируй ответ.
ИСТОЧНИКИ: не заявляй, что провёл поиск или проверил актуальные рекомендации, если этого не было. Не придумывай ссылки.
ПРИВАТНОСТЬ: используй только сведения из текущей переписки. Не проси лишние персональные данные."""
                ))
                val boundedHistory = trimHistory(history, 10000, 12)
                boundedHistory.forEach {
                    if (it.role == "user" || it.role == "assistant") messages.put(JSONObject().put("role", it.role).put("content", it.content))
                }
                val latestQuestion = history.lastOrNull { it.role == "user" }?.content.orEmpty()
                val maxTokens = if (needsCarefulAnswer(latestQuestion)) 1400 else 850
                val payload = JSONObject().put("model", settings.model).put("messages", messages)
                    .put("max_tokens", maxTokens).put("temperature", 0.35).put("stream", false)
                val conn = open(settings.endpoint.trimEnd('/') + "/chat/completions", settings.apiKey)
                try {
                    conn.requestMethod = "POST"
                    conn.doOutput = true
                    conn.setRequestProperty("Content-Type", "application/json")
                    conn.outputStream.use { it.write(payload.toString().toByteArray(StandardCharsets.UTF_8)) }
                    val body = readBody(conn)
                    val root = JSONObject(body)
                    val choices = root.optJSONArray("choices")
                    val message = choices?.optJSONObject(0)?.optJSONObject("message")
                    val answer = message?.optString("content").orEmpty()
                    require(answer.isNotBlank()) { "Провайдер вернул пустой ответ." }
                    answer
                } finally { conn.disconnect() }
            }
            main.post { callback(result) }
        }.start()
    }

    // Cap transcript size so long chats do not resend an ever-growing history.
    private fun trimHistory(history: List<AiChatMessage>, maxChars: Int, maxMessages: Int): List<AiChatMessage> {
        val valid = history.filter { it.role == "user" || it.role == "assistant" }.takeLast(maxMessages)
        val result = ArrayList<AiChatMessage>()
        var used = 0
        for (message in valid.asReversed()) {
            val remaining = maxChars - used
            if (remaining <= 0) break
            val content = if (message.content.length > remaining) message.content.take(remaining) else message.content
            result.add(AiChatMessage(message.role, content))
            used += content.length
        }
        return result.asReversed()
    }

    private fun needsCarefulAnswer(question: String): Boolean {
        val q = question.lowercase()
        val terms = listOf("симптом", "боль", "кров", "беремен", "ребён", "ребен", "побоч", "передоз", "совместим", "взаимодейств", "дозиров", "лекарств", "препарат", "анализ", "диагноз", "срочно", "urgent", "symptom", "interaction", "dosage", "medication", "blood", "pregnan", "side effect")
        return terms.any { q.contains(it) } || q.length > 700
    }

    private fun open(url: String, apiKey: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 20000
        conn.readTimeout = 60000
        conn.setRequestProperty("Authorization", "Bearer $apiKey")
        conn.setRequestProperty("Accept", "application/json")
        return conn
    }

    private fun readBody(conn: HttpURLConnection): String {
        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (code !in 200..299) {
            val detail = runCatching { JSONObject(body).optJSONObject("error")?.optString("message") }.getOrNull()
            throw IllegalStateException(detail?.takeIf { it.isNotBlank() } ?: "HTTP $code: ${body.take(300)}")
        }
        return body
    }

    private fun secretKey(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    private fun encrypt(value: String): String? {
        if (value.isBlank()) return null
        return runCatching {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey())
            val encrypted = cipher.doFinal(value.toByteArray(StandardCharsets.UTF_8))
            Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)
        }.getOrNull()
    }

    private fun decrypt(value: String?): String {
        if (value.isNullOrBlank()) return ""
        return runCatching {
            val bytes = Base64.decode(value, Base64.NO_WRAP)
            val iv = bytes.copyOfRange(0, 12)
            val encrypted = bytes.copyOfRange(12, bytes.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(encrypted), StandardCharsets.UTF_8)
        }.getOrDefault("")
    }
}
