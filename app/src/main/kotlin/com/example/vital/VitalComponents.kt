package com.example.vital
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable fun VitalTabIcon(index:Int,selected:Boolean){
 val c=if(selected)VitalColors.accent else VitalColors.textMuted
 Canvas(Modifier.size(22.dp).semantics{contentDescription=listOf("Главная","AI","Здоровье","Данные","Профиль").getOrElse(index){"Раздел"}}){
  val w=size.width;val h=size.height;val st=Stroke(1.8.dp.toPx(),cap=StrokeCap.Round)
  when(index){
   0->{val p=Path().apply{moveTo(w*.12f,h*.48f);lineTo(w*.5f,h*.13f);lineTo(w*.88f,h*.48f);moveTo(w*.24f,h*.43f);lineTo(w*.24f,h*.88f);lineTo(w*.76f,h*.88f);lineTo(w*.76f,h*.43f)};drawPath(p,c,style=st)}
   1->{drawCircle(c,w*.12f,Offset(w*.5f,h*.5f));drawLine(c,Offset(w*.5f,h*.05f),Offset(w*.5f,h*.28f),1.7.dp.toPx());drawLine(c,Offset(w*.5f,h*.72f),Offset(w*.5f,h*.95f),1.7.dp.toPx());drawLine(c,Offset(w*.05f,h*.5f),Offset(w*.28f,h*.5f),1.7.dp.toPx());drawLine(c,Offset(w*.72f,h*.5f),Offset(w*.95f,h*.5f),1.7.dp.toPx())}
   2->{val p=Path().apply{moveTo(w*.5f,h*.88f);cubicTo(w*.35f,h*.72f,w*.08f,h*.53f,w*.08f,h*.31f);cubicTo(w*.08f,h*.07f,w*.39f,h*.02f,w*.5f,h*.25f);cubicTo(w*.61f,h*.02f,w*.92f,h*.07f,w*.92f,h*.31f);cubicTo(w*.92f,h*.53f,w*.65f,h*.72f,w*.5f,h*.88f)};drawPath(p,c,style=st)}
   3->{drawRoundRect(c,Offset(w*.18f,h*.08f),Size(w*.64f,h*.84f),androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),style=st);for(i in 0..2)drawLine(c,Offset(w*.32f,h*(.32f+i*.19f)),Offset(w*.68f,h*(.32f+i*.19f)),1.5.dp.toPx())}
   else->{drawCircle(c,w*.31f,Offset(w*.5f,h*.34f),style=st);drawArc(c,200f,140f,false,Offset(w*.12f,h*.52f),Size(w*.76f,h*.55f),style=st)}
  }
 }
}
@Composable fun PageHeader(eyebrow:String,title:String,subtitle:String?=null){
 Column(verticalArrangement=Arrangement.spacedBy(7.dp)){Text(eyebrow.uppercase(),color=VitalColors.mint,style=MaterialTheme.typography.labelMedium,letterSpacing=1.5.sp);Text(title,color=VitalColors.textPrimary,style=MaterialTheme.typography.headlineLarge);if(subtitle!=null)Text(subtitle,color=VitalColors.textSecondary,style=MaterialTheme.typography.bodyMedium)}
}
@Composable fun SectionHeading(title:String,action:String?=null,onAction:(()->Unit)?=null){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text(title,color=VitalColors.textPrimary,style=MaterialTheme.typography.titleLarge,modifier=Modifier.weight(1f));if(action!=null&&onAction!=null)Text(action,color=VitalColors.mint,style=MaterialTheme.typography.labelLarge,modifier=Modifier.clip(RoundedCornerShape(8.dp)).clickable{onAction()}.padding(8.dp))}
}
@Composable fun SurfaceCard(modifier:Modifier=Modifier,content:@Composable ColumnScope.()->Unit){
 Surface(modifier=modifier.fillMaxWidth(),shape=RoundedCornerShape(20.dp),color=VitalColors.surface,border=androidx.compose.foundation.BorderStroke(1.dp,VitalColors.border)){Column(Modifier.padding(18.dp),content=content)}
}
@Composable fun PrimaryAction(label:String,onClick:()->Unit,modifier:Modifier=Modifier){
 Row(modifier.fillMaxWidth().defaultMinSize(minHeight=50.dp).clip(RoundedCornerShape(14.dp)).background(VitalColors.accent).clickable{onClick()}.padding(horizontal=18.dp,vertical=14.dp),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){Text(label,color=VitalColors.background,style=MaterialTheme.typography.labelLarge)}
}
@Composable fun EmptyState(title:String,description:String,action:String?=null,onAction:(()->Unit)?=null){
 Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(VitalColors.surface).border(1.dp,VitalColors.border,RoundedCornerShape(20.dp)).padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
  Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(VitalColors.surfaceElevated),contentAlignment=Alignment.Center){Text("+",color=VitalColors.mint,fontSize=24.sp)}
  Text(title,color=VitalColors.textPrimary,style=MaterialTheme.typography.titleMedium)
  Text(description,color=VitalColors.textSecondary,style=MaterialTheme.typography.bodyMedium)
  if(action!=null&&onAction!=null)Text(action,color=VitalColors.accent,style=MaterialTheme.typography.labelLarge,modifier=Modifier.clip(RoundedCornerShape(8.dp)).clickable{onAction()}.padding(vertical=8.dp))
 }
}
@Composable fun CategoryRow(title:String,description:String,onClick:(()->Unit)?=null){
 Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).background(VitalColors.surface).then(if(onClick!=null)Modifier.clickable{onClick()}else Modifier).padding(horizontal=15.dp,vertical=15.dp),verticalAlignment=Alignment.CenterVertically){
  Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){Text(title,color=VitalColors.textPrimary,style=MaterialTheme.typography.titleMedium);Text(description,color=VitalColors.textSecondary,style=MaterialTheme.typography.bodySmall)}
  Text("›",color=VitalColors.textMuted,fontSize=24.sp)
 }
}
@Composable fun SmallTag(text:String,onClick:(()->Unit)?=null){
 Box(Modifier.clip(CircleShape).background(VitalColors.surfaceElevated).then(if(onClick!=null)Modifier.clickable{onClick()}else Modifier).padding(horizontal=13.dp,vertical=9.dp)){Text(text,color=VitalColors.textSecondary,style=MaterialTheme.typography.labelMedium)}
}
@Composable fun BrandHeader(onProfile:()->Unit){
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
  Column(verticalArrangement=Arrangement.spacedBy(1.dp)){Text("VITAL",color=VitalColors.mint,fontSize=23.sp,fontWeight=FontWeight.Bold,letterSpacing=2.4.sp);Text("PERSONAL HEALTH",color=VitalColors.textMuted,fontSize=10.sp,fontWeight=FontWeight.SemiBold,letterSpacing=1.3.sp)}
  Spacer(Modifier.weight(1f));Box(Modifier.size(42.dp).clip(CircleShape).background(VitalColors.surfaceElevated).clickable{onProfile()},contentAlignment=Alignment.Center){Text("V",color=VitalColors.mint,fontWeight=FontWeight.Bold,fontSize=16.sp)}
 }
}