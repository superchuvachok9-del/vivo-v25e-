package com.example.vital

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AiScreen(modifier: Modifier, question: String, onQuestionChange: (String) -> Unit) {
    var sentText by remember { mutableStateOf("") }
    var showNotice by remember { mutableStateOf(false) }

    Column(modifier.fillMaxSize().background(VitalColors.background).padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("VITAL / INTELLIGENCE", color = VitalColors.violet, fontSize = 11.sp, letterSpacing = 1.4.sp)
                Text("AI-помощник", color = VitalColors.textPrimary, fontSize = 27.sp, lineHeight = 33.sp)
                Text("Знания о здоровье. В контексте твоих данных.", color = VitalColors.textSecondary, fontSize = 12.sp)
            }
            AiOrb(orbSize = 66.dp)
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 18.dp)
        ) {
            item {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(Brush.linearGradient(listOf(androidx.compose.ui.graphics.Color(0xFF25233B), androidx.compose.ui.graphics.Color(0xFF1C2C34), VitalColors.surface)))
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(28.dp).clip(CircleShape).background(VitalColors.violet.copy(alpha = .16f)), contentAlignment = Alignment.Center) {
                            Text("✦", color = VitalColors.violet, fontSize = 15.sp)
                        }
                        Spacer(Modifier.width(9.dp))
                        Text("VITAL", color = VitalColors.textPrimary, style = androidx.compose.material3.MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.weight(1f))
                        Text("ПРЕДВАРИТЕЛЬНЫЙ РЕЖИМ", color = VitalColors.warning, fontSize = 9.sp, letterSpacing = .6.sp)
                    }
                    Text("Привет. Давай разберёмся.", color = VitalColors.textPrimary, fontSize = 22.sp, lineHeight = 28.sp)
                    Text("Я помогу понять медицинские термины, разобраться в анализах и препаратах. Когда ты добавишь личные записи, ответы смогут учитывать их — с уважением к приватности и ограничениям медицинской информации.", color = VitalColors.textSecondary, fontSize = 13.sp, lineHeight = 20.sp)
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("МОЖНО НАЧАТЬ С ЭТОГО", color = VitalColors.textMuted, fontSize = 10.sp, letterSpacing = 1.2.sp)
                    SmallTag("Как читать общий анализ крови?") { onQuestionChange("Как читать общий анализ крови?") }
                    SmallTag("Как проверить совместимость препаратов?") { onQuestionChange("Как проверить совместимость препаратов?") }
                    SmallTag("Какие данные полезно отслеживать?") { onQuestionChange("Какие данные полезно отслеживать?") }
                    SmallTag("Объясни медицинский термин простыми словами") { onQuestionChange("Объясни медицинский термин простыми словами") }
                }
            }
            if (sentText.isNotBlank()) {
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Box(Modifier.clip(RoundedCornerShape(20.dp, 20.dp, 5.dp, 20.dp)).background(VitalColors.surfaceElevated).padding(14.dp)) {
                            Text(sentText, color = VitalColors.textPrimary, fontSize = 14.sp)
                        }
                        Text("Сообщение сохранено только в текущем экране. AI-провайдер ещё не подключён.", color = VitalColors.warning, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }
            }
            if (showNotice) {
                item {
                    Text("Пока нельзя получить AI-ответ: подключение провайдера ещё не настроено. Текст не отправлялся во внешнюю службу.", color = VitalColors.warning, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp).clip(RoundedCornerShape(21.dp))
                .background(VitalColors.surface).padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = question,
                onValueChange = { onQuestionChange(it); showNotice = false },
                modifier = Modifier.weight(1f).padding(vertical = 10.dp),
                textStyle = TextStyle(color = VitalColors.textPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                decorationBox = { inner ->
                    Box {
                        if (question.isEmpty()) Text("Спроси о своём здоровье…", color = VitalColors.textMuted, fontSize = 13.sp)
                        inner()
                    }
                }
            )
            Box(
                Modifier.size(43.dp).clip(CircleShape)
                    .background(Brush.linearGradient(listOf(VitalColors.violet, VitalColors.turquoise)))
                    .clickable {
                        if (question.isNotBlank()) {
                            sentText = question
                            onQuestionChange("")
                            showNotice = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("↑", color = VitalColors.background, fontSize = 22.sp)
            }
        }
    }
}