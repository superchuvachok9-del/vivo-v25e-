package com.example.vital

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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

@Composable
fun AiScreen(modifier: Modifier, question: String, onQuestionChange: (String) -> Unit) {
    var sentText by remember { mutableStateOf("") }
    var showNotice by remember { mutableStateOf(false) }
    val suggestions = listOf(
        "Разобрать результат анализа",
        "Проверить сочетание препаратов",
        "Объяснить показатель",
        "Подготовить вопрос врачу"
    )

    Column(modifier.fillMaxSize().background(VitalColors.background)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 21.dp, vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("VITAL / INTELLIGENCE", color = VitalColors.turquoise, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                Text("Спроси VITAL", color = VitalColors.textPrimary, style = MaterialTheme.typography.displaySmall)
                Text("Разговор о твоём здоровье", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
            }
            AiOrb(orbSize = 49.dp)
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 21.dp, end = 21.dp, top = 7.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(19.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Box(Modifier.width(27.dp).height(2.dp).background(VitalColors.mint))
                    Text("НОВЫЙ ДИАЛОГ", color = VitalColors.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
                    Spacer(Modifier.weight(1f))
                    Text("ЛОКАЛЬНЫЙ РЕЖИМ", color = VitalColors.warning, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
                }
            }
            item {
                Column(
                    Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Box(Modifier.size(94.dp), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(88.dp).clip(CircleShape).background(VitalColors.surfaceSoft))
                        Box(Modifier.size(66.dp).clip(CircleShape).border(1.dp, VitalColors.border, CircleShape), contentAlignment = Alignment.Center) {
                            AiOrb(orbSize = 54.dp)
                        }
                    }
                    Text("Давай разберёмся.", color = VitalColors.textPrimary, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Задай вопрос обычными словами. Когда подключишь AI-провайдера, здесь появится полноценный диалог.",
                        color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.fillMaxWidth(.88f)
                    )
                }
            }
            item {
                Text("МОЖНО НАЧАТЬ ТАК", color = VitalColors.turquoise, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            items(suggestions.size) { index ->
                val prompt = suggestions[index]
                Row(
                    Modifier.fillMaxWidth().clickable { onQuestionChange(prompt); showNotice = false }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("0${index + 1}", color = VitalColors.terracotta, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.width(15.dp))
                    Text(prompt, Modifier.weight(1f), color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                    Text("↗", color = VitalColors.mint, fontSize = 19.sp)
                }
                if (index != suggestions.lastIndex) {
                    androidx.compose.material3.HorizontalDivider(color = VitalColors.border)
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth().padding(top = 5.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(Modifier.padding(top = 2.dp).size(7.dp).clip(CircleShape).background(VitalColors.turquoise))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Личный контекст выключен", color = VitalColors.textPrimary, style = MaterialTheme.typography.labelLarge)
                        Text("Медицинские записи не будут передаваться без твоего отдельного разрешения.", color = VitalColors.textMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            if (sentText.isNotBlank()) {
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("ТВОЁ СООБЩЕНИЕ", color = VitalColors.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .8.sp)
                        Box(Modifier.fillMaxWidth(.9f).clip(RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)).background(VitalColors.surfaceSoft).padding(15.dp)) {
                            Text(sentText, color = VitalColors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (showNotice) Text("Провайдер не подключён — сообщение не отправлялось.", color = VitalColors.warning, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Column(
            Modifier.fillMaxWidth().background(VitalColors.navigation)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                    .background(VitalColors.surface).border(1.dp, VitalColors.border, RoundedCornerShape(24.dp))
                    .padding(start = 17.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = question,
                    onValueChange = { onQuestionChange(it); showNotice = false },
                    modifier = Modifier.weight(1f).padding(vertical = 12.dp),
                    textStyle = TextStyle(color = VitalColors.textPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                    decorationBox = { inner ->
                        Box {
                            if (question.isEmpty()) Text("Напиши сообщение…", color = VitalColors.textMuted, fontSize = 13.sp)
                            inner()
                        }
                    }
                )
                Box(
                    Modifier.size(43.dp).clip(CircleShape)
                        .background(if (question.isBlank()) VitalColors.surfaceSoft else VitalColors.mint)
                        .clickable {
                            if (question.isNotBlank()) {
                                sentText = question
                                onQuestionChange("")
                                showNotice = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("↑", color = if (question.isBlank()) VitalColors.textMuted else Color.White, fontSize = 22.sp)
                }
            }
            Text("AI ещё не подключён · сообщения остаются на устройстве", color = VitalColors.textMuted, fontSize = 9.sp)
        }
    }
}
