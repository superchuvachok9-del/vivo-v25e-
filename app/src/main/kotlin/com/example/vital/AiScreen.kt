package com.example.vital

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AiScreen(modifier: Modifier, question: String, onQuestionChange: (String) -> Unit) {
    var sentText by remember { mutableStateOf("") }
    var showNotice by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().background(VitalColors.background).padding(horizontal=18.dp)) {
        Row(Modifier.fillMaxWidth().padding(top=18.dp,bottom=14.dp),verticalAlignment=Alignment.CenterVertically) {
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                Text("VITAL / AI",color=VitalColors.turquoise,style=MaterialTheme.typography.labelMedium)
                Text("Давай разберёмся.",color=VitalColors.textPrimary,style=MaterialTheme.typography.headlineLarge)
                Text("Медицина понятным языком и в контексте.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodySmall)
            }
            AiOrb(orbSize=65.dp)
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(15.dp),contentPadding=PaddingValues(top=5.dp,bottom=16.dp)) {
            item {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(VitalColors.surface).padding(18.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
                    Text("ЛИЧНЫЙ ИНТЕЛЛЕКТУАЛЬНЫЙ ПОМОЩНИК",color=VitalColors.turquoise,style=MaterialTheme.typography.labelMedium)
                    Text("Привет. Что хочешь понять?",color=VitalColors.textPrimary,style=MaterialTheme.typography.titleLarge)
                    Text("Я помогу разобраться в медицинских терминах, анализах и препаратах. Когда появятся твои записи, их можно будет учитывать в ответах — с твоего разрешения.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodyMedium)
                    Text("Пока AI-провайдер не подключён. Сообщения не отправляются во внешние сервисы.",color=VitalColors.warning,style=MaterialTheme.typography.bodySmall)
                }
            }
            item {
                Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                    Text("С ЧЕГО МОЖНО НАЧАТЬ",color=VitalColors.textMuted,style=MaterialTheme.typography.labelMedium)
                    SmallTag("Как читать общий анализ крови?"){onQuestionChange("Как читать общий анализ крови?")}
                    SmallTag("Как проверить совместимость препаратов?"){onQuestionChange("Как проверить совместимость препаратов?")}
                    SmallTag("Какие показатели полезно отслеживать?"){onQuestionChange("Какие показатели полезно отслеживать?")}
                }
            }
            if(sentText.isNotBlank()) item {
                Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.End,verticalArrangement=Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.clip(RoundedCornerShape(18.dp,18.dp,5.dp,18.dp)).background(VitalColors.surfaceSoft).padding(14.dp)){Text(sentText,color=VitalColors.textPrimary,style=MaterialTheme.typography.bodyMedium)}
                    Text("Сохранено только на этом экране.",color=VitalColors.textMuted,style=MaterialTheme.typography.bodySmall)
                }
            }
            if(showNotice) item { Text("Ответ пока недоступен: подключение AI ещё не настроено. Текст не покидал устройство.",color=VitalColors.warning,style=MaterialTheme.typography.bodySmall) }
        }
        Row(Modifier.fillMaxWidth().padding(top=8.dp,bottom=12.dp).clip(RoundedCornerShape(18.dp)).background(VitalColors.surface).padding(start=15.dp,end=8.dp,top=8.dp,bottom=8.dp),verticalAlignment=Alignment.CenterVertically) {
            BasicTextField(value=question,onValueChange={onQuestionChange(it);showNotice=false},modifier=Modifier.weight(1f).padding(vertical=10.dp),textStyle=TextStyle(color=VitalColors.textPrimary,fontSize=14.sp),decorationBox={inner->Box{if(question.isEmpty())Text("Спроси о своём здоровье…",color=VitalColors.textMuted,fontSize=13.sp);inner()}})
            Box(Modifier.size(42.dp).clip(CircleShape).background(VitalColors.mint).clickable{if(question.isNotBlank()){sentText=question;onQuestionChange("");showNotice=true}},contentAlignment=Alignment.Center){Text("↑",color=Color.White,fontSize=22.sp)}
        }
    }
}
