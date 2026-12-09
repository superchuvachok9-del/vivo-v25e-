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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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

@Composable
fun AiScreen(modifier: Modifier, question: String, onQuestionChange: (String) -> Unit) {
    var sentText by remember { mutableStateOf("") }
    var showNotice by remember { mutableStateOf(false) }
    val suggestions = listOf(
        "Как разобраться в результатах анализа?",
        "Что важно знать о витамине D?",
        "Как проверить совместимость препаратов?",
        "Какие показатели стоит отслеживать?"
    )

    Column(
        modifier.fillMaxSize().background(VitalColors.background)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 17.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(VitalColors.terracotta))
                    Text("VITAL INTELLIGENCE", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.1.sp)
                }
                Text("Твой AI-помощник", color = VitalColors.textPrimary, style = MaterialTheme.typography.headlineLarge)
                Text("Здоровье. Данные. Понимание.", color = VitalColors.textSecondary, style = MaterialTheme.typography.bodySmall)
            }
            AiOrb(orbSize = 58.dp)
        }

        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 5.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(17.dp)
        ) {
            item {
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFF173F35), Color(0xFF315F4D), Color(0xFF547C70))))
                        .padding(20.dp)
                ) {
                    AiSignalArtwork(Modifier.matchParentSize())
                    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(27.dp).clip(CircleShape).background(Color.White.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
                                Text("✳", color = VitalColors.lime, fontSize = 15.sp)
                            }
                            Text("ЛИЧНОЕ ПРОСТРАНСТВО", color = Color.White.copy(alpha = .76f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.15.sp)
                            Spacer(Modifier.weight(1f))
                            Text("01  /  AI", color = Color.White.copy(alpha = .52f), fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        }
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                            Text("Понимать своё", color = Color.White, fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-.8).sp)
                            Text("здоровье — проще.", color = Color.White, fontSize = 29.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-.8).sp)
                        }
                        Text(
                            "Задавай вопросы, разбирайся в сложном и постепенно собирай целостную картину своего здоровья.",
                            color = Color.White.copy(alpha = .78f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(
                            Modifier.clip(RoundedCornerShape(50.dp)).background(VitalColors.lime.copy(alpha = .16f)).padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(VitalColors.lime))
                            Text("ПЕРСОНАЛЬНЫЙ КОНТЕКСТ — В РАЗРАБОТКЕ", color = VitalColors.lime, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = .45.sp)
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("НАЧНИ С ВОПРОСА", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = 1.sp)
                        Text("Что тебя интересует?", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge)
                    }
                    Text("4 ИДЕИ", color = VitalColors.textMuted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = .8.sp)
                }
            }

            items(suggestions) { suggestion ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp))
                        .background(VitalColors.surface)
                        .border(1.dp, VitalColors.border, RoundedCornerShape(17.dp))
                        .clickable { onQuestionChange(suggestion); showNotice = false }
                        .padding(horizontal = 15.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(VitalColors.surfaceSoft), contentAlignment = Alignment.Center) {
                        Text("↗", color = VitalColors.mint, fontSize = 17.sp, fontWeight = FontWeight.Medium)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(suggestion, Modifier.weight(1f), color = VitalColors.textPrimary, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text("›", color = VitalColors.textMuted, fontSize = 23.sp)
                }
            }

            item {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                        .background(VitalColors.surfaceSoft.copy(alpha = .72f))
                        .padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("◈", color = VitalColors.mint, fontSize = 17.sp)
                        Text("ТВОИ ДАННЫЕ", color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium, letterSpacing = .8.sp)
                    }
                    Text("Пока без личного контекста", color = VitalColors.textPrimary, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Когда ты добавишь анализы, препараты и другие записи, VITAL сможет учитывать их в ответах — только с твоего разрешения.",
                        color = VitalColors.textSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (sentText.isNotBlank()) {
                item {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("ТВОЙ ВОПРОС", color = VitalColors.textMuted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = .8.sp)
                        Box(Modifier.fillMaxWidth(.88f).clip(RoundedCornerShape(19.dp, 19.dp, 5.dp, 19.dp)).background(VitalColors.surface).padding(15.dp)) {
                            Text(sentText, color = VitalColors.textPrimary, style = MaterialTheme.typography.bodyMedium)
                        }
                        if (showNotice) {
                            Text("AI пока не подключён. Вопрос остался на этом экране и не отправлялся.", color = VitalColors.warning, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        Column(
            Modifier.fillMaxWidth().background(VitalColors.background)
                .padding(start = 18.dp, end = 18.dp, top = 9.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(VitalColors.surface)
                    .border(1.dp, VitalColors.border, RoundedCornerShape(20.dp))
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = question,
                    onValueChange = { onQuestionChange(it); showNotice = false },
                    modifier = Modifier.weight(1f).padding(vertical = 11.dp),
                    textStyle = TextStyle(color = VitalColors.textPrimary, fontSize = 14.sp, lineHeight = 20.sp),
                    decorationBox = { inner ->
                        Box {
                            if (question.isEmpty()) Text("Спроси о своём здоровье…", color = VitalColors.textMuted, fontSize = 13.sp)
                            inner()
                        }
                    }
                )
                Box(
                    Modifier.size(43.dp).clip(RoundedCornerShape(14.dp))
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
                    Text("↑", color = if (question.isBlank()) VitalColors.textMuted else Color.White, fontSize = 23.sp, fontWeight = FontWeight.Medium)
                }
            }
            Text("AI-подключение ещё не настроено · сообщения не покидают устройство", Modifier.fillMaxWidth(), color = VitalColors.textMuted, fontSize = 9.sp, lineHeight = 13.sp)
        }
    }
}

@Composable
private fun AiSignalArtwork(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val centerX = size.width * .78f
        val centerY = size.height * .38f
        val radius = size.minDimension * .34f
        for (i in 1..4) {
            drawCircle(Color.White.copy(alpha = .055f - i * .006f), radius * i / 2.2f, androidx.compose.ui.geometry.Offset(centerX, centerY), style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
        }
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * .46f, size.height * .60f)
            cubicTo(size.width * .58f, size.height * .27f, size.width * .67f, size.height * .78f, size.width * .79f, size.height * .48f)
            cubicTo(size.width * .88f, size.height * .27f, size.width * .91f, size.height * .35f, size.width * 1.04f, size.height * .22f)
        }
        drawPath(path, VitalColors.lime.copy(alpha = .45f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
        drawCircle(VitalColors.lime.copy(alpha = .8f), 3.dp.toPx(), androidx.compose.ui.geometry.Offset(size.width * .79f, size.height * .48f))
    }
}
