package com.example.vital

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import java.util.UUID

@Composable
fun AiScreen(modifier: Modifier, question: String, onQuestionChange: (String) -> Unit) {
    val context = LocalContext.current
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val messages = remember { mutableStateListOf<AiChatMessage>().apply { addAll(AiProvider.loadConversation(context)) } }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var lastFailedPrompt by remember { mutableStateOf<String?>(null) }
    var showNewChatConfirm by remember { mutableStateOf(false) }
    val chatListState = rememberLazyListState()
    val pendingLoadResult = remember { AiToolEngine.loadPending(context) }
    val pendingActionLoadResult = remember { AiToolEngine.loadPendingAction(context) }
    var notice by remember {
        mutableStateOf(
            pendingLoadResult.exceptionOrNull()?.let {
                "Не удалось восстановить черновик сохранения: ${it.message ?: "ошибка хранилища"}"
            } ?: pendingActionLoadResult.exceptionOrNull()?.let {
                "Не удалось восстановить черновик действия: ${it.message ?: "ошибка хранилища"}"
            } ?: ""
        )
    }
    // Never let a new draft overwrite an older draft that could not be decrypted.
    var pendingDraftBlocked by remember { mutableStateOf(pendingLoadResult.isFailure) }
    var pendingActionBlocked by remember { mutableStateOf(pendingActionLoadResult.isFailure) }
    var pendingAction by remember { mutableStateOf(pendingActionLoadResult.getOrNull()) }
    var configured by remember { mutableStateOf(AiProvider.isConfigured(context)) }
    var cloudConsent by remember { mutableStateOf(AiProvider.hasCloudConsent(context)) }
    var activeProviderId by remember { mutableStateOf(AiProvider.load(context).providerId) }
    var pendingConsentProviderId by remember { mutableStateOf(AiProvider.load(context).providerId) }
    var showConsent by remember { mutableStateOf(false) }
    var pendingConsentText by remember { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }

    var selectedProviderId by remember { mutableStateOf(AiProvider.load(context).providerId) }
    var apiKey by remember { mutableStateOf(AiProvider.load(context).apiKey) }
    var model by remember { mutableStateOf(AiProvider.load(context).model) }
    var models by remember { mutableStateOf(emptyList<String>()) }
    var modelSearch by remember { mutableStateOf("") }
    var manualModel by remember { mutableStateOf(model) }
    var loadingModels by remember { mutableStateOf(false) }
    var showProviderMenu by remember { mutableStateOf(false) }
    var showModelList by remember { mutableStateOf(false) }
    var showApiKey by remember { mutableStateOf(false) }
    var settingsMessage by remember { mutableStateOf("") }
    var usageStats by remember { mutableStateOf(AiProvider.loadUsage(context)) }
    var allowHealthContext by remember { mutableStateOf(HealthMemoryStore.allowAiContext(context, AiProvider.load(context).providerId)) }
    var savedConnections by remember {
        mutableStateOf(AiProvider.loadConnections(context).ifEmpty {
            val current = AiProvider.load(context)
            if (current.apiKey.isNotBlank() && current.model.isNotBlank()) {
                val legacy = AiConnectionProfile(
                    UUID.randomUUID().toString(),
                    "${AiProvider.providers.firstOrNull { it.id == current.providerId }?.name ?: "AI"} · ${current.model}",
                    current
                )
                AiProvider.saveConnection(context, legacy)
                listOf(legacy)
            } else emptyList()
        })
    }
    var showSavedConnections by remember { mutableStateOf(false) }
    var pendingHealthSave by remember {
        mutableStateOf(pendingLoadResult.getOrNull() ?: if (pendingLoadResult.isSuccess) HealthCommandInterpreter.pendingFromHistory(messages.toList()) else null)
    }

    val provider = AiProvider.providers.firstOrNull { it.id == selectedProviderId } ?: AiProvider.providers.first()
    val suggestions = listOf(
        "Помоги понять результат анализа",
        "Что важно знать о витамине D?",
        "Как проверить совместимость препаратов?",
        "Какие вопросы задать врачу?"
    )

    fun saveSettings() {
        val chosenModel = manualModel.trim().ifBlank { model.trim() }
        if (apiKey.isBlank() || chosenModel.isBlank()) {
            settingsMessage = "Добавь API-ключ и укажи модель."
            return
        }
        val settings = AiProviderSettings(provider.endpoint, chosenModel, apiKey.trim(), provider.id)
        val existing = savedConnections.firstOrNull {
            it.settings.providerId == settings.providerId && it.settings.model == settings.model
        }
        val profile = AiConnectionProfile(
            id = existing?.id ?: UUID.randomUUID().toString(),
            label = "${provider.name} · $chosenModel",
            settings = settings
        )
        AiProvider.save(context, settings)
        AiProvider.saveConnection(context, profile)
        activeProviderId = settings.providerId
        cloudConsent = AiProvider.hasCloudConsent(context, settings.providerId)
        savedConnections = AiProvider.loadConnections(context)
        model = chosenModel
        manualModel = chosenModel
        configured = AiProvider.isConfigured(context)
        settingsMessage = "Подключение сохранено. Его можно выбрать в списке выше."
    }

    fun actionPreview(action: VitalPendingAction): String = buildString {
        if (action.planGoal.isNotBlank()) {
            append("Цель: ").append(action.planGoal.take(240)).append("\n\n")
        }
        if (action.planSteps.isNotEmpty()) {
            append("План VITAL (").append(action.planSteps.size).append(" шагов):\n")
            action.planSteps.forEachIndexed { index, step ->
                append(index + 1).append(". ")
                    .append(if (step.kind == "read") "Проверка · " else "Действие · ")
                    .append(step.title)
                if (step.detail.isNotBlank()) append("\n   ").append(step.detail)
                append("\n")
            }
            append("\n")
        }
        append(action.summary).append("\n\n")
        val record = action.record
        if (action.name == "delete_record") {
            append("Будет удалена запись:\n")
            append(record.title).append(" · ").append(record.category)
            if (record.value.isNotBlank()) append("\nЗначение: ").append(record.value).append(" ").append(record.unit)
            if (record.date.isNotBlank()) append("\nДата: ").append(record.date)
            if (record.notes.isNotBlank()) append("\nЗаметка: ").append(record.notes.take(500))
        } else {
            if (action.name == "update_record" && action.originalRecord != null) {
                val before = action.originalRecord
                append("Сейчас:\n").append(before.title).append(" · ").append(before.category)
                if (before.value.isNotBlank()) append(" · ").append(before.value).append(" ").append(before.unit)
                if (before.date.isNotBlank()) append(" · ").append(before.date)
                if (before.notes.isNotBlank()) append("\nЗаметка: ").append(before.notes.take(500))
                append("\n\nСтанет:\n")
            } else {
                append("Новая запись:\n")
            }
            append(record.title).append("\nКатегория: ").append(record.category)
            if (record.value.isNotBlank()) append("\nЗначение: ").append(record.value).append(" ").append(record.unit)
            if (record.date.isNotBlank()) append("\nДата: ").append(record.date)
            if (record.notes.isNotBlank()) append("\n\n").append(record.notes.take(1000))
        }
        append("\n\nАрхив пока не изменён. Подтвердить действие? Ответь «да» или «нет».")
    }

    fun sendMessage(raw: String, retry: Boolean = false) {
        val text = raw.trim()
        if (text.isEmpty() || busy) return

        // Model-proposed create/update/delete actions are always confirmed locally.
        val actionToConfirm = pendingAction
        if (actionToConfirm != null && HealthCommandInterpreter.isYes(text)) {
            messages.add(AiChatMessage("user", text))
            AiToolEngine.confirmPendingAction(context).onSuccess { result ->
                val completed = when (result.name) {
                    "create_record" -> "Создал запись «${result.record?.title.orEmpty()}» в разделе «Данные»."
                    "update_record" -> "Обновил запись «${result.record?.title.orEmpty()}»."
                    "delete_record" -> "Удалил выбранную запись из локальной библиотеки."
                    else -> "Действие выполнено."
                }
                messages.add(AiChatMessage("assistant", completed + "\n\nЕсли в исходной задаче остались следующие изменения, скажи «продолжай» — подготовлю следующий шаг отдельно."))
                pendingAction = null
                notice = "Подтверждённое действие выполнено локально."
            }.onFailure {
                messages.add(AiChatMessage("assistant", "Не удалось выполнить действие: ${it.message ?: "ошибка локального архива"}. Данные не изменены; черновик оставлен для повторной попытки."))
                notice = "Действие не выполнено."
            }
            AiProvider.saveConversation(context, messages)
            onQuestionChange("")
            return
        }
        if (actionToConfirm != null && HealthCommandInterpreter.isNo(text)) {
            messages.add(AiChatMessage("user", text))
            AiToolEngine.discardPendingAction(context).onSuccess {
                messages.add(AiChatMessage("assistant", "Действие отменено. Локальные записи не изменены."))
                pendingAction = null
                notice = "Черновик действия отменён."
            }.onFailure {
                messages.add(AiChatMessage("assistant", "Не удалось отменить черновик: ${it.message ?: "ошибка хранилища"}."))
            }
            AiProvider.saveConversation(context, messages)
            onQuestionChange("")
            return
        }
        if (actionToConfirm != null) {
            messages.add(AiChatMessage("user", text))
            messages.add(AiChatMessage("assistant",
                "Есть неподтверждённое действие: ${actionToConfirm.summary} Сначала ответь «да» для выполнения или «нет» для отмены."))
            AiProvider.saveConversation(context, messages)
            onQuestionChange("")
            return
        }
        if (pendingActionBlocked && AiToolEngine.requestedModelActions(text).any { it != "search_records" }) {
            messages.add(AiChatMessage("user", text))
            messages.add(AiChatMessage("assistant", "Не могу подготовить новое действие: предыдущий черновик не удалось восстановить. Я не буду рисковать потерей данных."))
            AiProvider.saveConversation(context, messages)
            onQuestionChange("")
            return
        }

        // Pending confirmation is handled locally; no cloud request is needed.
        val pending = pendingHealthSave
        if (pending != null && HealthCommandInterpreter.isYes(text)) {
            messages.add(AiChatMessage("user", text))
            AiToolEngine.stageRecord(context, pending).fold(
                onSuccess = { AiToolEngine.confirmPending(context) },
                onFailure = { Result.failure(it) }
            ).onSuccess { saved ->
                    messages.add(AiChatMessage("assistant", "Готово. Добавил запись «${saved.title}» в раздел «Данные» как непроверенную запись. Ты можешь открыть её, проверить и при необходимости изменить или удалить."))
                    pendingHealthSave = null
                    notice = "Запись добавлена в твою локальную библиотеку."
                }
                .onFailure {
                    messages.add(AiChatMessage("assistant", "Не удалось выполнить действие create_record: ${it.message ?: "ошибка локального архива"}. Черновик сохранён, существующие данные не изменены. Исправь проблему и повтори «да»."))
                    notice = "Запись не сохранена. Черновик оставлен."
                }
            AiProvider.saveConversation(context, messages)
            onQuestionChange("")
            return
        }
        if (pending != null && HealthCommandInterpreter.isNo(text)) {
            messages.add(AiChatMessage("user", text))
            messages.add(AiChatMessage("assistant", "Хорошо, не сохраняю. Продолжим просто обсуждать это в чате."))
            pendingHealthSave = null
            AiToolEngine.discardPending(context)
            AiProvider.saveConversation(context, messages)
            onQuestionChange("")
            return
        }
        if (pending != null) {
            messages.add(AiChatMessage("user", text))
            messages.add(AiChatMessage("assistant",
                "У нас есть неподтверждённый черновик «${pending.title}». Сначала ответь «да», чтобы сохранить его, или «нет», чтобы отменить. Я не удаляю черновик из-за нового сообщения."))
            AiProvider.saveConversation(context, messages)
            onQuestionChange("")
            return
        }

        val searchQuery = AiToolEngine.detectSearchQuery(text)
        if (searchQuery != null) {
            messages.add(AiChatMessage("user", text))
            AiToolEngine.executeReadOnly(
                context,
                "search_records",
                mapOf("query" to searchQuery, "limit" to "20")
            ).onSuccess { found ->
                val response = if (found.isEmpty()) {
                    "В локальных записях ничего не найдено."
                } else buildString {
                    append("Нашёл в твоих локальных записях: ").append(found.size).append("\n\n")
                    found.forEachIndexed { index, record ->
                        append(index + 1).append(". **").append(record.title).append("**\n")
                        append(record.category)
                        if (record.value.isNotBlank()) append(" · ").append(record.value).append(" ").append(record.unit)
                        if (record.date.isNotBlank()) append(" · ").append(record.date)
                        if (record.notes.isNotBlank()) append("\n").append(record.notes.take(260))
                        append("\n\n")
                    }
                }
                messages.add(AiChatMessage("assistant", response.trim()))
            }.onFailure {
                messages.add(AiChatMessage("assistant", "Не удалось выполнить инструмент search_records: ${it.message ?: "ошибка локального архива"}. Данные не изменены."))
            }
            AiProvider.saveConversation(context, messages)
            onQuestionChange("")
            return
        }

        val detected = HealthCommandInterpreter.detect(text, messages.toList())
        if (detected != null && pendingDraftBlocked) {
            messages.add(AiChatMessage("user", text))
            messages.add(AiChatMessage("assistant",
                "Не могу создать новый черновик: предыдущий черновик не удалось восстановить. Я не буду перезаписывать его или рисковать потерей данных. Сначала нужно восстановить доступ к локальному хранилищу."))
            AiProvider.saveConversation(context, messages)
            onQuestionChange("")
            return
        }
        if (detected?.requiresAiExtraction == true) {
            messages.add(AiChatMessage("user", text))
            onQuestionChange("")
            error = ""
            val settings = AiProvider.load(context)
            val canUseCloudAi = cloudConsent && settings.apiKey.isNotBlank() && settings.model.isNotBlank()

            fun showDraft(record: HealthRecord, sourceLabel: String) {
                val staged = AiToolEngine.stageRecord(context, record)
                if (staged.isFailure) {
                    messages.add(AiChatMessage("assistant", "Не удалось подготовить черновик: ${staged.exceptionOrNull()?.message ?: "ошибка локального хранилища"}. Ничего не сохранено."))
                    AiProvider.saveConversation(context, messages)
                    return
                }
                pendingHealthSave = record
                val proposal = AiToolEngine.proposeSave(record)
                val draft = buildString {
                    append("Действие: ").append(proposal.name).append("\n")
                    append("Подготовил черновик заметки").append(sourceLabel).append(". Проверь его перед сохранением.\n\n")
                    append("**").append(record.title).append("**\n")
                    append("Категория: ").append(record.category).append("\n")
                    if (record.value.isNotBlank()) append("Значение: ").append(record.value).append(" ").append(record.unit).append("\n")
                    if (record.date.isNotBlank()) append("Дата: ").append(record.date).append("\n")
                    append("\n").append(record.notes)
                    append("\n\nСохранить в разделе «Данные»? Ответь «да» или «нет».")
                }
                messages.add(AiChatMessage("assistant", draft))
                notice = "Черновик готов. Данные ещё не сохранены."
                AiProvider.saveConversation(context, messages)
            }

            if (canUseCloudAi) {
                busy = true
                notice = "VITAL анализирует контекст и готовит черновик записи…"
                val extractionHistory = messages.toList().dropLast(1)
                AiProvider.extractStructuredRecordDraft(settings, extractionHistory, text) { result ->
                    busy = false
                    result.onSuccess { record ->
                        showDraft(record, " по анализу переписки")
                    }.onFailure { failure ->
                        // A transcript dump is not a valid structured note. Ask for
                        // clarification instead of staging unrelated chat content.
                        messages.add(AiChatMessage("assistant",
                            "Не удалось надёжно разобрать переписку: ${failure.message ?: "модель вернула неподходящий формат"}. Я ничего не сохранил. Уточни, пожалуйста, что именно нужно записать и какие детали важны."))
                        AiProvider.saveConversation(context, messages)
                    }
                }
            } else {
                // Do not turn an entire conversation into a misleading record.
                // Local-only operation remains private; ask the user to state the item.
                messages.add(AiChatMessage("assistant",
                    "Я понял, что ты хочешь сохранить информацию из переписки, но сейчас не могу безопасно определить её содержание без AI-разбора. Ничего не отправлял и не сохранял. Напиши, что именно записать, одним сообщением, либо включи облачный анализ в настройках AI."))
                AiProvider.saveConversation(context, messages)
            }
            return
        }
        if (detected != null && !detected.requiresAiExtraction) {
            messages.add(AiChatMessage("user", text))
            onQuestionChange("")
            if (detected.explicitSave) {
                AiToolEngine.stageRecord(context, detected.record)
                    .fold(
                        onSuccess = { AiToolEngine.confirmPending(context) },
                        onFailure = { Result.failure(it) }
                    )
                    .onSuccess { saved ->
                        messages.add(AiChatMessage("assistant", "Записал в раздел «Данные»: ${saved.title}${if (saved.value.isNotBlank()) " — ${saved.value} ${saved.unit}" else ""}. Запись сохранена как непроверенная; её можно открыть, исправить или удалить."))
                        notice = "Информация сохранена локально по твоей команде."
                    }
                    .onFailure {
                        messages.add(AiChatMessage("assistant", "Не удалось сохранить запись: ${it.message ?: "ошибка локального архива"}. Существующие данные не изменены."))
                        notice = "Запись не сохранена. Проверь сообщение об ошибке."
                    }
            } else {
                AiToolEngine.stageRecord(context, detected.record).onFailure {
                    messages.add(AiChatMessage("assistant", "Не удалось подготовить черновик: ${it.message}. Ничего не сохранено."))
                    AiProvider.saveConversation(context, messages)
                    return
                }
                pendingHealthSave = detected.record
                val draft = buildString {
                    append("Подготовил структурированную запись для проверки.\n\n")
                    append("**").append(detected.record.title).append("**\n")
                    append("Категория: ").append(detected.record.category).append("\n")
                    if (detected.record.value.isNotBlank()) append("Значение: ").append(detected.record.value).append(" ").append(detected.record.unit).append("\n")
                    append("Дата: ").append(detected.record.date).append("\n\n")
                    append(detected.record.notes)
                    append("\n\nСохранить эту запись в разделе «Данные»? Ответь «да» или «нет».")
                }
                messages.add(AiChatMessage("assistant", draft))
            }
            AiProvider.saveConversation(context, messages)
            return
        }

        if (pendingDraftBlocked && AiToolEngine.requestedModelActions(text).any { it != "search_records" }) {
            messages.add(AiChatMessage("user", text))
            messages.add(AiChatMessage("assistant", "Не могу создать новый черновик: предыдущий черновик не удалось восстановить. Сначала нужно восстановить доступ к локальному хранилищу."))
            AiProvider.saveConversation(context, messages)
            onQuestionChange("")
            return
        }
        val settings = AiProvider.load(context)
        activeProviderId = settings.providerId
        cloudConsent = AiProvider.hasCloudConsent(context, settings.providerId)
        if (!cloudConsent) {
            pendingConsentText = text
            pendingConsentProviderId = settings.providerId
            showConsent = true
            return
        }
        if (settings.apiKey.isBlank() || settings.model.isBlank()) {
            showSettings = true
            settingsMessage = "Сначала подключи провайдера и выбери модель."
            return
        }
        if (!retry) messages.add(AiChatMessage("user", text))
        AiProvider.saveConversation(context, messages)
        onQuestionChange("")
        error = ""
        notice = ""
        busy = true
        val brainResult = VitalBrain.prepare(context, messages.toList())
        if (brainResult.isFailure) {
            error = brainResult.exceptionOrNull()?.message ?: "Не удалось подготовить контекст VITAL."
            busy = false
            return
        }
        val brainContext = brainResult.getOrThrow()
        AiProvider.saveConversation(context, messages)
        AiProvider.send(
            context,
            settings,
            brainContext.conversation.recentMessages,
            brainContext.conversation.summary,
            brainContext.conversation.healthContext
        ) { result ->
            result.onSuccess { reply ->
                var responseText = reply.text
                reply.pendingAction?.let { staged ->
                    pendingAction = staged
                    responseText = responseText.trimEnd() + "\n\n" + actionPreview(staged)
                    notice = "Черновик действия подготовлен. Данные ещё не изменены."
                }
                messages.add(AiChatMessage("assistant", responseText))
                AiProvider.saveConversation(context, messages)
                usageStats = AiProvider.loadUsage(context)
                lastFailedPrompt = null
            }.onFailure {
                error = it.message ?: "Не удалось получить ответ."
                lastFailedPrompt = text
            }
            busy = false
        }
    }

    LaunchedEffect(pendingAction?.id, messages.size) {
        val restored = pendingAction ?: return@LaunchedEffect
        if (messages.none { it.role == "assistant" && it.content.contains(restored.summary) }) {
            messages.add(AiChatMessage(
                "assistant",
                "Восстановил ожидающее действие после перезапуска. Архив ещё не изменён.\n\n" +
                    actionPreview(restored)
            ))
            AiProvider.saveConversation(context, messages)
        }
    }

    Column(modifier.fillMaxSize().background(VitalColors.background)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("VITAL INTELLIGENCE", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                Text("Твой AI-помощник", color = VitalColors.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Text(if (configured) "Подключён · ${AiProvider.providers.firstOrNull { it.id == activeProviderId }?.name ?: "AI"}" else "Подключи модель, чтобы начать", color = VitalColors.textMuted, fontSize = 10.sp)
            }
            if (messages.isNotEmpty()) {
                Box(
                    Modifier.size(40.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(VitalColors.surface)
                        .border(1.dp, VitalColors.border, RoundedCornerShape(13.dp))
                        .clickable {
                            val transcript = messages.joinToString("\n\n") { message ->
                                (if (message.role == "user") "Ты" else "VITAL") + ":\n" + message.content
                            }
                            clipboard.setText(AnnotatedString(transcript))
                            notice = "Вся переписка скопирована."
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("⧉", color = VitalColors.mint, fontSize = 20.sp)
                }
                Spacer(Modifier.width(8.dp))
            }
            Box(
                Modifier.size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(VitalColors.surface)
                    .border(1.dp, VitalColors.border, RoundedCornerShape(13.dp))
                    .clickable { showSettings = true },
                contentAlignment = Alignment.Center
            ) {
                Text("⚙", color = VitalColors.mint, fontSize = 19.sp)
            }
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(VitalColors.surface)
                    .border(1.dp, VitalColors.border, RoundedCornerShape(13.dp))
                    .clickable { showNewChatConfirm = true },
                contentAlignment = Alignment.Center
            ) {
                Text("＋", color = VitalColors.mint, fontSize = 23.sp)
            }
        }

        LaunchedEffect(messages.size, busy, error, notice) {
            kotlinx.coroutines.yield()
            val lastItem = chatListState.layoutInfo.totalItemsCount - 1
            if (lastItem >= 0) chatListState.animateScrollToItem(lastItem)
        }

        LazyColumn(
            state = chatListState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Column(Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp)).background(Brush.linearGradient(listOf(Color(0xFF173B32), Color(0xFF315F4D), Color(0xFF527A67)))).padding(20.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AiOrb(orbSize = 40.dp)
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("VITAL", color = VitalColors.lime, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                                        Text("PERSONAL HEALTH INTELLIGENCE", color = Color.White.copy(alpha = .7f), fontSize = 8.sp, letterSpacing = .8.sp)
                                    }
                                }
                                Text("Давай разберёмся\nв твоём здоровье.", color = Color.White, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-.6).sp)
                                Text("Задай вопрос — я помогу понять информацию, увидеть важное и подготовиться к разговору со специалистом.", color = Color.White.copy(alpha = .78f), style = MaterialTheme.typography.bodyMedium)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(Modifier.size(6.dp).clip(CircleShape).background(VitalColors.lime))
                                    Text(if (configured) "AI подключён · ${provider.name}" else "Подключи свою AI-модель", color = Color.White.copy(alpha = .88f), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(VitalColors.surfaceSoft).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        AiOrb(orbSize = 27.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Начни с вопроса или задачи", color = VitalColors.textPrimary, style = MaterialTheme.typography.labelLarge)
                            Text("Личные записи остаются закрытыми, пока ты сам не разрешишь доступ.", color = VitalColors.textMuted, fontSize = 10.sp)
                        }
                    }
                }
                item {
                    Text("МОЖНО НАЧАТЬ С ЭТОГО", color = VitalColors.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
                items(suggestions) { prompt ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(16.dp)).clickable { onQuestionChange(prompt) }.padding(horizontal = 15.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(prompt, Modifier.weight(1f), color = VitalColors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                        Text("↗", color = VitalColors.mint, fontSize = 18.sp)
                    }
                }
                item {
                    Text("Личные записи не прикрепляются к запросам автоматически. Проверяй медицинские решения со специалистом.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                }
            } else {
                items(messages) { message ->
                    if (message.role == "user") {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Column(Modifier.fillMaxWidth(.88f), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("ТЫ", color = VitalColors.textMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
                                Box(Modifier.clip(RoundedCornerShape(20.dp, 20.dp, 5.dp, 20.dp)).background(VitalColors.surfaceSoft).padding(horizontal = 16.dp, vertical = 13.dp)) {
                                    Text(message.content, color = VitalColors.textPrimary, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.Top) {
                            AiOrb(Modifier.padding(top = 2.dp), orbSize = 29.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text("VITAL", modifier = Modifier.weight(1f), color = VitalColors.mint, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                                    Text(
                                        "Копировать",
                                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable {
                                            clipboard.setText(AnnotatedString(message.content))
                                            notice = "Ответ VITAL скопирован."
                                        }.padding(horizontal = 8.dp, vertical = 5.dp),
                                        color = VitalColors.mint,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Text(message.content, color = VitalColors.textPrimary, style = MaterialTheme.typography.bodyLarge, lineHeight = 25.sp)
                            }
                        }
                    }
                }
                if (busy) item {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(VitalColors.surface).padding(13.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AiOrb(orbSize = 27.dp)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("VITAL думает", color = VitalColors.textPrimary, style = MaterialTheme.typography.labelLarge)
                            Text("Подготавливаю ответ…", color = VitalColors.textMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
            if (notice.isNotBlank()) item {
                Text(notice, Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(VitalColors.surfaceSoft).padding(12.dp), color = VitalColors.success, style = MaterialTheme.typography.bodySmall)
            }
            if (error.isNotBlank()) item {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(VitalColors.surface).border(1.dp, VitalColors.critical.copy(alpha = .3f), RoundedCornerShape(15.dp)).padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Не удалось получить ответ", color = VitalColors.critical, style = MaterialTheme.typography.labelLarge)
                    Text(error, color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                    if (lastFailedPrompt != null) {
                        TextButton(onClick = { lastFailedPrompt?.let { sendMessage(it, true) } }, enabled = !busy) {
                            Text("Повторить запрос", color = VitalColors.mint)
                        }
                    }
                }
            }
        }

        Column(Modifier.fillMaxWidth().background(VitalColors.navigation).padding(horizontal = 13.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(23.dp)).padding(start = 15.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = question,
                    onValueChange = onQuestionChange,
                    modifier = Modifier.weight(1f).padding(vertical = 11.dp),
                    textStyle = TextStyle(color = VitalColors.textPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                    decorationBox = { inner ->
                        Box {
                            if (question.isEmpty()) Text("Напиши сообщение…", color = VitalColors.textMuted, fontSize = 13.sp)
                            inner()
                        }
                    }
                )
                Box(
                    Modifier.size(43.dp).clip(CircleShape).background(if (question.isBlank() || busy) VitalColors.surfaceSoft else VitalColors.mint)
                        .clickable(enabled = question.isNotBlank() && !busy) { sendMessage(question) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("↑", color = if (question.isBlank() || busy) VitalColors.textMuted else Color.White, fontSize = 22.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }

    if (showNewChatConfirm) {
        AlertDialog(
            onDismissRequest = { showNewChatConfirm = false },
            containerColor = VitalColors.surface,
            title = { Text("Начать новый диалог?", color = VitalColors.textPrimary) },
            text = { Text("Текущая переписка будет удалена с устройства вместе с краткой памятью этого диалога. Сохранённые записи библиотеки не затрагиваются.", color = VitalColors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    messages.clear()
                    pendingHealthSave = null
                    lastFailedPrompt = null
                    AiProvider.clearConversation(context)
                    AiMemory.clear(context)
                    error = ""
                    notice = ""
                    showNewChatConfirm = false
                }) { Text("Начать заново", color = VitalColors.critical) }
            },
            dismissButton = { TextButton(onClick = { showNewChatConfirm = false }) { Text("Отмена", color = VitalColors.textSecondary) } }
        )
    }

    if (showSettings) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showSettings = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            androidx.compose.material3.Surface(
                modifier = Modifier.fillMaxWidth(.98f).fillMaxHeight(.96f),
                shape = RoundedCornerShape(25.dp),
                color = VitalColors.surface
            ) {
                Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Подключение AI", color = VitalColors.textPrimary, style = MaterialTheme.typography.headlineSmall)
                            Text("Провайдер, модель и приватность", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("✕", Modifier.clickable { showSettings = false }.padding(8.dp),
                            color = VitalColors.textMuted, fontSize = 19.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                                        Column(Modifier.weight(1f, fill = true).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("СОХРАНЁННЫЕ ПОДКЛЮЧЕНИЯ", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
                                        Box {
                                            Row(
                                                Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(VitalColors.surfaceSoft)
                                                    .clickable { showSavedConnections = true }.padding(13.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Text(if (savedConnections.isEmpty()) "Пока нет сохранённых подключений" else "Выбрать подключение", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleSmall)
                                                    Text(if (savedConnections.isEmpty()) "Сохрани API и модель — они появятся здесь" else "${savedConnections.size} сохранено · ключи хранятся зашифрованно", color = VitalColors.textMuted, fontSize = 10.sp)
                                                }
                                                Text("⌄", color = VitalColors.mint, fontSize = 20.sp)
                                            }
                                            DropdownMenu(expanded = showSavedConnections, onDismissRequest = { showSavedConnections = false }) {
                                                savedConnections.forEach { saved ->
                                                    DropdownMenuItem(
                                                        text = {
                                                            Column {
                                                                Text(saved.label, color = VitalColors.textPrimary)
                                                                Text(saved.settings.providerId + " · " + saved.settings.model, color = VitalColors.textMuted, fontSize = 10.sp)
                                                            }
                                                        },
                                                        onClick = {
                                                            AiProvider.setActiveConnection(context, saved)
                                                            selectedProviderId = saved.settings.providerId
                                                            activeProviderId = saved.settings.providerId
                                                            cloudConsent = AiProvider.hasCloudConsent(context, saved.settings.providerId)
                                                            allowHealthContext = HealthMemoryStore.allowAiContext(context, saved.settings.providerId)
                                                            apiKey = saved.settings.apiKey
                                                            model = saved.settings.model
                                                            manualModel = saved.settings.model
                                                            models = emptyList()
                                                            configured = AiProvider.isConfigured(context)
                                                            settingsMessage = "Подключение переключено. История диалога сохранена."
                                                            showSavedConnections = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                        Text("ПЕРЕКЛЮЧЕНИЕ МОДЕЛЕЙ", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
                                        Text("Модели продолжают одну переписку: следующей модели передаются недавние сообщения и краткая локальная сводка. Очень длинная история ограничивается по объёму.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                                        Text("ПРОВАЙДЕР", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
                                        Box {
                                            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(VitalColors.surfaceSoft).clickable { showProviderMenu = true }.padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f)) {
                                                    Text(provider.name, color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                                                    Text(provider.endpoint, color = VitalColors.textMuted, fontSize = 9.sp)
                                                }
                                                Text("⌄", color = VitalColors.mint, fontSize = 20.sp)
                                            }
                                            DropdownMenu(expanded = showProviderMenu, onDismissRequest = { showProviderMenu = false }) {
                                                AiProvider.providers.forEach { option ->
                                                    DropdownMenuItem(text = { Text(option.name) }, onClick = {
                                                        selectedProviderId = option.id
                                                        allowHealthContext = HealthMemoryStore.allowAiContext(context, option.id)
                                                        val saved = savedConnections.firstOrNull { it.settings.providerId == option.id }
                                                        apiKey = saved?.settings?.apiKey.orEmpty()
                                                        model = saved?.settings?.model.orEmpty()
                                                        manualModel = model
                                                        models = emptyList()
                                                        settingsMessage = if (saved != null) "Найдено сохранённое подключение этого провайдера." else "Введи API-ключ и выбери модель."
                                                        showProviderMenu = false
                                                    })
                                                }
                                            }
                                        }
                                        OutlinedTextField(
                                            value = apiKey,
                                            onValueChange = { apiKey = it },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            label = { Text("API-ключ") },
                                            placeholder = { Text("Вставь ключ провайдера") },
                                            visualTransformation = if (showApiKey) androidx.compose.ui.text.input.VisualTransformation.None else androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                            trailingIcon = {
                                                Text(if (showApiKey) "Скрыть" else "Показать", modifier = Modifier.clickable { showApiKey = !showApiKey }.padding(5.dp), color = VitalColors.mint, fontSize = 10.sp)
                                            },
                                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = VitalColors.mint,
                                                unfocusedBorderColor = VitalColors.border,
                                                focusedLabelColor = VitalColors.mint
                                            )
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("МОДЕЛЬ", Modifier.weight(1f), color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
                                            TextButton(
                                                onClick = {
                                                    loadingModels = true
                                                    settingsMessage = ""
                                                    AiProvider.fetchModels(context, AiProviderSettings(provider.endpoint, model, apiKey, provider.id)) { result ->
                                                        loadingModels = false
                                                        result.onSuccess {
                                                            models = it
                                                            showModelList = true
                                                            settingsMessage = if (it.isEmpty()) "Сервис не вернул каталог. Укажи ID модели вручную." else "Выбери модель или введи её ID."
                                                        }.onFailure { settingsMessage = it.message ?: "Не удалось загрузить каталог." }
                                                    }
                                                },
                                                enabled = !loadingModels && apiKey.isNotBlank()
                                            ) { Text(if (loadingModels) "Загрузка…" else "Загрузить каталог", color = VitalColors.mint) }
                                        }
                                        OutlinedTextField(
                                            value = manualModel,
                                            onValueChange = { manualModel = it; modelSearch = it },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            label = { Text("ID модели") },
                                            placeholder = { Text("Например: provider/model-name") },
                                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = VitalColors.mint,
                                                unfocusedBorderColor = VitalColors.border,
                                                focusedLabelColor = VitalColors.mint
                                            )
                                        )
                                        val capabilityModel = manualModel.trim().ifBlank { model.trim() }
                                        val capabilityState = if (capabilityModel.isBlank()) "unknown" else
                                            AiProvider.toolCallingStatus(
                                                context,
                                                AiProviderSettings(provider.endpoint, capabilityModel, apiKey, provider.id)
                                            )
                                        Text(
                                            when {
                                                provider.id == "opencode" -> "Вызовы инструментов отключены для этого провайдера до проверки совместимости."
                                                capabilityState == "supported" -> "Инструменты модели: поддержка подтверждена."
                                                capabilityState == "unsupported" -> "Инструменты модели: не поддерживаются; обычный чат продолжит работать."
                                                else -> "Инструменты модели: совместимость будет проверена при первом подходящем запросе."
                                            },
                                            color = VitalColors.textMuted,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        if (showModelList && models.isNotEmpty()) {
                                            OutlinedTextField(
                                                value = modelSearch,
                                                onValueChange = { modelSearch = it },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                label = { Text("Поиск модели") }
                                            )
                                            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 150.dp), verticalArrangement = Arrangement.spacedBy(0.dp)) {
                                                items(models.filter { it.contains(modelSearch, ignoreCase = true) }.take(100)) { item ->
                                                    Row(Modifier.fillMaxWidth().clickable { model = item; manualModel = item; showModelList = false }.padding(vertical = 9.dp, horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Text(item, Modifier.weight(1f), color = if (manualModel == item) VitalColors.mint else VitalColors.textPrimary, style = MaterialTheme.typography.bodySmall)
                                                        if (manualModel == item) Text("✓", color = VitalColors.mint)
                                                    }
                                                }
                                            }
                                        }
                                        Row(Modifier.fillMaxWidth().clickable {
                                            allowHealthContext = !allowHealthContext
                                            HealthMemoryStore.setAllowAiContext(context, allowHealthContext, selectedProviderId)
                                        }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                            androidx.compose.material3.Checkbox(
                                                checked = allowHealthContext,
                                                onCheckedChange = {
                                                    allowHealthContext = it
                                                    HealthMemoryStore.setAllowAiContext(context, it, selectedProviderId)
                                                }
                                            )
                                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text("Разрешить использовать проверенные записи здоровья", color = VitalColors.textPrimary, style = MaterialTheme.typography.bodySmall)
                                                Text("Только записи, отмеченные тобой как проверенные, могут отправляться этому провайдеру. Разрешение хранится отдельно для каждого провайдера и по умолчанию выключено.", color = VitalColors.textMuted, fontSize = 10.sp)
                                            }
                                        }
                                        if (settingsMessage.isNotBlank()) {
                                            Text(settingsMessage, color = if (settingsMessage.contains("сохранено")) VitalColors.success else VitalColors.warning, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Text("Ключи подключений хранятся локально в зашифрованном виде. Переключение модели не очищает переписку: новая модель получает доступный контекст этого диалога. Используй только сервисы, которым доверяешь.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                                    }
                    
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { showSettings = false }) {
                            Text("Закрыть", color = VitalColors.textSecondary)
                        }
                        TextButton(onClick = {
                            saveSettings()
                            if (settingsMessage.startsWith("Подключение сохранено")) showSettings = false
                        }) {
                            Text("Сохранить", color = VitalColors.mint)
                        }
                    }
                }
            }
        }
    }

    if (showConsent) {
        AlertDialog(
            onDismissRequest = { showConsent = false },
            containerColor = VitalColors.surface,
            title = { Text("Отправить сообщение в ${AiProvider.providers.firstOrNull { it.id == pendingConsentProviderId }?.name ?: "AI"}?", color = VitalColors.textPrimary) },
            text = {
                Text(
                    "Текст сообщения и ограниченная часть недавней переписки будут отправлены выбранному AI-провайдеру. Он обрабатывает их по собственной политике конфиденциальности. Медицинские записи не прикрепляются автоматически. Если ты отдельно включил разрешение в настройках AI, выбранному провайдеру также отправятся отмеченные тобой как проверенные записи здоровья. Не отправляй данные, передачу которых не принимаешь. Согласие можно отозвать в любой момент.",
                    color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    AiProvider.setCloudConsent(context, true, pendingConsentProviderId)
                    cloudConsent = pendingConsentProviderId == activeProviderId
                    showConsent = false
                    val pending = pendingConsentText
                    pendingConsentText = ""
                    sendMessage(pending)
                }) { Text("Разрешить и отправить", color = VitalColors.mint) }
            },
            dismissButton = {
                TextButton(onClick = { showConsent = false; pendingConsentText = "" }) { Text("Не отправлять", color = VitalColors.textSecondary) }
            }
        )
    }
}
