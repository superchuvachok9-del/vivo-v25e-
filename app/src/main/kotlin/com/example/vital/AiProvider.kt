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
                messages.put(JSONObject().put("role", "system").put(
                    "content",
                    "Ты — VITAL, внимательный AI-помощник по вопросам здоровья. Отвечай ясно, спокойно и без категоричных диагнозов. Разделяй подтверждённые факты и предположения. Если данных недостаточно, прямо скажи об этом. При тревожных симптомах рекомендуй срочную медицинскую помощь. Не выдумывай анализы, лекарства или персональные данные."
                ))
                history.takeLast(24).forEach {
                    messages.put(JSONObject().put("role", it.role).put("content", it.content))
                }
                val payload = JSONObject()
                    .put("model", settings.model)
                    .put("messages", messages)
                    .put("stream", false)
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
