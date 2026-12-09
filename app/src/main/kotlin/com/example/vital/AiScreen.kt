package com.example.vital

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext

@Composable
fun AiScreen(modifier: Modifier, question: String, onQuestionChange: (String) -> Unit) {
    val context = LocalContext.current
    val messages = remember { mutableStateListOf<AiChatMessage>() }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var configured by remember { mutableStateOf(AiProvider.isConfigured(context)) }
    var cloudConsent by remember { mutableStateOf(AiProvider.hasCloudConsent(context)) }
    var showConsent by remember { mutableStateOf(false) }
    var pendingConsentText by remember { mutableStateOf("") }
    val suggestions = listOf("Помоги понять результат анализа", "Что важно знать о витамине D?", "Как проверить совместимость препаратов?", "Какие вопросы задать врачу?")

    fun sendMessage(raw: String) {
        val text = raw.trim()
        if (text.isEmpty() || busy) return
        if (!cloudConsent) {
            pendingConsentText = text
            showConsent = true
            return
        }
        val settings = AiProvider.load(context)
        if (settings.apiKey.isBlank() || settings.model.isBlank()) {
            error = "Сначала настрой AI-провайдера: Профиль → AI-провайдер."
            return
        }
        messages.add(AiChatMessage("user", text))
        onQuestionChange("")
        error = ""
        busy = true
        AiProvider.send(settings, messages.toList()) { result ->
            result.onSuccess { answer -> messages.add(AiChatMessage("assistant", answer)) }
                .onFailure { error = it.message ?: "Не удалось получить ответ." }
            busy = false
        }
    }

    Column(modifier.fillMaxSize().background(VitalColors.background)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("VITAL / INTELLIGENCE", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Диалог", color = VitalColors.textPrimary, style = MaterialTheme.typography.headlineMedium)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (configured) "ПРОВАЙДЕР ГОТОВ" else "НЕ ПОДКЛЮЧЕНО", color = if (configured) VitalColors.success else VitalColors.textMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
                Text("Новый чат", color = VitalColors.mint, fontSize = 11.sp, modifier = Modifier.clickable { messages.clear(); error = "" }.padding(3.dp))
            }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(horizontal = 21.dp, vertical = 13.dp), verticalArrangement = Arrangement.spacedBy(19.dp)) {
            if (messages.isEmpty()) {
                item {
                    Column(Modifier.fillMaxWidth().padding(top = 35.dp, bottom = 22.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AiOrb(orbSize = 34.dp)
                            Text("VITAL", color = VitalColors.mint, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                            Text("·", color = VitalColors.textMuted)
                            Text("твой AI-помощник", color = VitalColors.textMuted, fontSize = 11.sp)
                        }
                        Text("С чего начнём?", color = VitalColors.textPrimary, fontSize = 31.sp, lineHeight = 37.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-.8).sp)
                        Text("Можно спросить о показателях, препаратах или просто разобраться в сложной теме. Я буду объяснять спокойно и по делу.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                item { Text("ПОДСКАЗКИ ДЛЯ НАЧАЛА", color = VitalColors.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp) }
                items(suggestions) { prompt ->
                    Row(Modifier.fillMaxWidth().clickable { onQuestionChange(prompt) }.padding(vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(prompt, Modifier.weight(1f), color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                        Text("↗", color = VitalColors.mint, fontSize = 18.sp)
                    }
                    androidx.compose.material3.HorizontalDivider(color = VitalColors.border)
                }
                item { Text("Личные медицинские данные не добавляются в запрос автоматически. Сначала настрой отдельное разрешение в профиле.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall) }
            } else {
                items(messages) { message ->
                    if (message.role == "user") {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Box(Modifier.fillMaxWidth(.88f).clip(RoundedCornerShape(19.dp, 19.dp, 5.dp, 19.dp)).background(VitalColors.surfaceSoft).padding(15.dp)) {
                                Text(message.content, color = VitalColors.textPrimary, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    } else {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                AiOrb(orbSize = 23.dp)
                                Text("VITAL", color = VitalColors.mint, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            }
                            Text(message.content, color = VitalColors.textPrimary, style = MaterialTheme.typography.bodyLarge, lineHeight = 25.sp)
                        }
                    }
                }
                if (busy) item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        AiOrb(orbSize = 25.dp)
                        Text("VITAL формирует ответ…", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (error.isNotBlank()) item {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(VitalColors.surfaceSoft).padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Не удалось отправить", color = VitalColors.warning, style = MaterialTheme.typography.labelLarge)
                    Text(error, color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Column(Modifier.fillMaxWidth().background(VitalColors.navigation).padding(horizontal = 14.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(25.dp)).background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(25.dp)).padding(start = 17.dp, end = 7.dp, top = 7.dp, bottom = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(value = question, onValueChange = onQuestionChange, modifier = Modifier.weight(1f).padding(vertical = 11.dp), textStyle = TextStyle(color = VitalColors.textPrimary, fontSize = 14.sp, lineHeight = 20.sp), decorationBox = { inner ->
                    Box {
                        if (question.isEmpty()) Text("Спроси о своём здоровье…", color = VitalColors.textMuted, fontSize = 13.sp)
                        inner()
                    }
                })
                Box(Modifier.size(43.dp).clip(CircleShape).background(if (question.isBlank() || busy) VitalColors.surfaceSoft else VitalColors.mint).clickable { sendMessage(question) }, contentAlignment = Alignment.Center) {
                    Text(if (busy) "·" else "↑", color = if (question.isBlank() || busy) VitalColors.textMuted else Color.White, fontSize = 22.sp)
                }
            }
            Text(if (configured) "Сообщения отправляются выбранному AI-провайдеру · проверяй медицинские решения со специалистом" else "Подключи модель в Профиле → AI-провайдер", color = VitalColors.textMuted, fontSize = 8.sp)
            if (cloudConsent) Text("Отозвать согласие на отправку", color = VitalColors.warning, fontSize = 9.sp, modifier = Modifier.clickable { AiProvider.setCloudConsent(context, false); cloudConsent = false }.padding(vertical = 3.dp))
        }
    }
    if (showConsent) {
        AlertDialog(
            onDismissRequest = { showConsent = false },
            containerColor = VitalColors.surface,
            title = { Text("Отправить сообщение внешнему AI?", color = VitalColors.textPrimary) },
            text = {
                Text(
                    "Текст сообщения и ограниченная часть недавней переписки будут отправлены выбранному AI-провайдеру. Он обрабатывает их по собственной политике конфиденциальности. Медицинские записи VITAL автоматически не прикрепляются. Не отправляй данные, передачу которых не принимаешь. Согласие можно отозвать в любой момент.",
                    color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    AiProvider.setCloudConsent(context, true)
                    cloudConsent = true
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
