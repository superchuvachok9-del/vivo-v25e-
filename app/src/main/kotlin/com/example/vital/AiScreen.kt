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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable fun AiScreen(modifier:Modifier,question:String,onQuestionChange:(String)->Unit){
 var sentText by remember{mutableStateOf("")}
 var showNotice by remember{mutableStateOf(false)}
 Column(modifier.fillMaxSize().background(VitalColors.background).padding(horizontal=20.dp)){
  Column(Modifier.padding(top=20.dp,bottom=14.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
   Text("VITAL / AI",color=VitalColors.mint,fontSize=12.sp,letterSpacing=1.5.sp)
   Text("Твой AI-помощник",color=VitalColors.textPrimary,fontSize=28.sp,lineHeight=34.sp)
   Text("Задавай вопросы. Разбирайся в сложном.",color=VitalColors.textSecondary,fontSize=14.sp)
  }
  LazyColumn(Modifier.weight(1f).fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(14.dp),contentPadding=PaddingValues(vertical=12.dp)){
   item{
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
     Box(Modifier.size(34.dp).clip(CircleShape).background(VitalColors.surfaceElevated),contentAlignment=Alignment.Center){Text("V",color=VitalColors.mint)}
     Text("VITAL",color=VitalColors.textPrimary,fontSize=14.sp)
    }
    Spacer(Modifier.height(12.dp))
    Text("Привет. С чего начнём?",color=VitalColors.textPrimary,fontSize=22.sp)
    Spacer(Modifier.height(7.dp))
    Text("Я помогу разобраться в медицинской информации, препаратах, анализах и питании. Когда будут добавлены твои записи, можно будет использовать их в ответах.",color=VitalColors.textSecondary,fontSize=14.sp,lineHeight=21.sp)
   }
   item{
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
     Text("ПОПРОБУЙ СПРОСИТЬ",color=VitalColors.textMuted,fontSize=11.sp,letterSpacing=1.1.sp)
     SmallTag("Какие показатели обычно смотрят в общем анализе крови?"){onQuestionChange("Какие показатели обычно смотрят в общем анализе крови?")}
     SmallTag("Как проверить взаимодействие двух препаратов?"){onQuestionChange("Как проверить взаимодействие двух препаратов?")}
     SmallTag("Как читать результаты лабораторного анализа?"){onQuestionChange("Как читать результаты лабораторного анализа?")}
    }
   }
   if(sentText.isNotBlank()){
    item{
     Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.End){
      Box(Modifier.clip(RoundedCornerShape(18.dp,18.dp,5.dp,18.dp)).background(VitalColors.surfaceSoft).padding(14.dp)){Text(sentText,color=VitalColors.textPrimary,fontSize=14.sp)}
      Spacer(Modifier.height(8.dp))
      Text("Сообщение осталось на устройстве. AI-провайдер ещё не подключён.",color=VitalColors.warning,fontSize=12.sp,lineHeight=17.sp)
     }
    }
   }
   if(showNotice){item{Text("Подключение AI ещё не настроено. Сейчас интерфейс готов, но ответы пока не генерируются.",color=VitalColors.warning,fontSize=12.sp,lineHeight=17.sp)}}
  }
  Row(Modifier.fillMaxWidth().padding(top=10.dp,bottom=14.dp).clip(RoundedCornerShape(18.dp)).background(VitalColors.surface).padding(start=15.dp,end=8.dp,top=8.dp,bottom=8.dp),verticalAlignment=Alignment.CenterVertically){
   BasicTextField(value=question,onValueChange={onQuestionChange(it);showNotice=false},modifier=Modifier.weight(1f).padding(vertical=9.dp),textStyle=TextStyle(color=VitalColors.textPrimary,fontSize=14.sp,lineHeight=20.sp),decorationBox={inner->Box{if(question.isEmpty())Text("Напиши сообщение…",color=VitalColors.textMuted,fontSize=14.sp);inner()}})
   Box(Modifier.size(42.dp).clip(CircleShape).background(VitalColors.accent).clickable{if(question.isNotBlank()){sentText=question;onQuestionChange("");showNotice=true}} ,contentAlignment=Alignment.Center){Text("↑",color=VitalColors.background,fontSize=22.sp)}
  }
 }
}
