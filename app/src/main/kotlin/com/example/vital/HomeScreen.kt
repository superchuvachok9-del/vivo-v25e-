package com.example.vital
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable fun HomeScreen(modifier:Modifier,onOpenAi:()->Unit,onOpenData:()->Unit,onOpenProfile:()->Unit){
 LazyColumn(modifier.fillMaxSize().background(VitalColors.background).padding(horizontal=22.dp),verticalArrangement=Arrangement.spacedBy(24.dp),contentPadding=PaddingValues(top=18.dp,bottom=28.dp)){
  item{BrandHeader(onOpenProfile)}
  item{
   Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text("ТВОЁ ЛИЧНОЕ ПРОСТРАНСТВО",color=VitalColors.textMuted,style=MaterialTheme.typography.labelMedium,letterSpacing=1.2.sp)
    Text("Здоровье —\nв твоих руках.",color=VitalColors.textPrimary,style=MaterialTheme.typography.displayLarge)
    Text("Собирай важное. Замечай изменения. Понимай себя.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodyMedium)
   }
  }
  item{
   SurfaceCard{
    Column(verticalArrangement=Arrangement.spacedBy(13.dp)){
     Row(verticalAlignment=Alignment.CenterVertically){
      Text("ТВОЯ КАРТИНА ЗДОРОВЬЯ",color=VitalColors.mint,style=MaterialTheme.typography.labelMedium,letterSpacing=1.sp)
      Spacer(Modifier.weight(1f));Text("01",color=VitalColors.textMuted,style=MaterialTheme.typography.labelMedium)
     }
     Text("Начни с того, что важно тебе",color=VitalColors.textPrimary,style=MaterialTheme.typography.headlineMedium)
     Text("Добавь анализы, препараты или показатели. VITAL поможет собрать их в понятную историю — без необходимости заполнять всё сразу.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodyMedium)
     PrimaryAction("Добавить первые данные",onOpenData)
    }
   }
  }
  item{
   Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(VitalColors.surfaceSoft).clickable{onOpenAi()}.padding(18.dp),verticalAlignment=Alignment.CenterVertically){
    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(6.dp)){
     Text("VITAL AI",color=VitalColors.mint,style=MaterialTheme.typography.labelLarge,letterSpacing=1.sp)
     Text("Есть вопрос о здоровье?",color=VitalColors.textPrimary,style=MaterialTheme.typography.titleLarge)
     Text("Спроси о препаратах, анализах или самочувствии.",color=VitalColors.textSecondary,style=MaterialTheme.typography.bodySmall)
     Text("Открыть помощника  →",color=VitalColors.accent,style=MaterialTheme.typography.labelLarge)
    }
    Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(VitalColors.surfaceElevated),contentAlignment=Alignment.Center){Text("✳",color=VitalColors.mint,fontSize=25.sp)}
   }
  }
  item{SectionHeading("Твои разделы","Все данные",onOpenData)}
  item{
   Column(verticalArrangement=Arrangement.spacedBy(9.dp)){
    CategoryRow("Анализы и обследования","Результаты, документы и динамика",onOpenData)
    CategoryRow("Препараты и добавки","Состав, дозировки и история приёма",onOpenData)
    CategoryRow("Питание и нутриенты","Рацион и пищевые привычки",onOpenData)
    CategoryRow("Показатели и самочувствие","Измерения, симптомы и заметки",onOpenData)
   }
  }
  item{
   Column(verticalArrangement=Arrangement.spacedBy(11.dp)){
    SectionHeading("Последние события")
    EmptyState("Пока нет записей","Когда добавишь первые данные, здесь появится хронология последних изменений.")
   }
  }
  item{Text("Ты сам решаешь, какие данные хранить в VITAL.",color=VitalColors.textMuted,style=MaterialTheme.typography.bodySmall,modifier=Modifier.padding(top=2.dp))}
 }
}
