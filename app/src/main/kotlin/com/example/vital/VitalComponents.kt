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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun VitalTabIcon(index: Int, selected: Boolean) {
    val c = if (selected) VitalColors.mint else VitalColors.textMuted
    Canvas(Modifier.size(22.dp).semantics { contentDescription = listOf("Главная", "Питание", "AI", "Здоровье", "Профиль").getOrElse(index) { "Раздел" } }) {
        val w = size.width; val h = size.height
        val st = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
        when (index) {
            0 -> { val p = Path().apply { moveTo(w*.12f,h*.48f); lineTo(w*.5f,h*.13f); lineTo(w*.88f,h*.48f); moveTo(w*.24f,h*.43f); lineTo(w*.24f,h*.88f); lineTo(w*.76f,h*.88f); lineTo(w*.76f,h*.43f) }; drawPath(p,c,style=st) }
            1 -> { drawLine(c,Offset(w*.34f,h*.18f),Offset(w*.34f,h*.88f),1.8.dp.toPx()); drawLine(c,Offset(w*.24f,h*.18f),Offset(w*.24f,h*.42f),1.5.dp.toPx()); drawLine(c,Offset(w*.44f,h*.18f),Offset(w*.44f,h*.42f),1.5.dp.toPx()); drawArc(c,0f,180f,false,Offset(w*.24f,h*.32f),Size(w*.2f,h*.2f),style=st); drawLine(c,Offset(w*.72f,h*.18f),Offset(w*.72f,h*.88f),1.8.dp.toPx()); drawArc(c,180f,180f,false,Offset(w*.58f,h*.18f),Size(w*.28f,h*.3f),style=st) }
            2 -> { drawCircle(c,w*.28f,Offset(w*.5f,h*.5f),style=st); drawCircle(c,w*.07f,Offset(w*.5f,h*.5f)); drawLine(c,Offset(w*.5f,h*.03f),Offset(w*.5f,h*.19f),1.6.dp.toPx()); drawLine(c,Offset(w*.5f,h*.81f),Offset(w*.5f,h*.97f),1.6.dp.toPx()); drawLine(c,Offset(w*.03f,h*.5f),Offset(w*.19f,h*.5f),1.6.dp.toPx()); drawLine(c,Offset(w*.81f,h*.5f),Offset(w*.97f,h*.5f),1.6.dp.toPx()) }
            3 -> { val p=Path().apply { moveTo(w*.5f,h*.88f); cubicTo(w*.35f,h*.72f,w*.08f,h*.53f,w*.08f,h*.31f); cubicTo(w*.08f,h*.07f,w*.39f,h*.02f,w*.5f,h*.25f); cubicTo(w*.61f,h*.02f,w*.92f,h*.07f,w*.92f,h*.31f); cubicTo(w*.92f,h*.53f,w*.65f,h*.72f,w*.5f,h*.88f) }; drawPath(p,c,style=st) }
            else -> { drawCircle(c,w*.27f,Offset(w*.5f,h*.34f),style=st); drawArc(c,200f,140f,false,Offset(w*.12f,h*.52f),Size(w*.76f,h*.55f),style=st) }
        }
    }
}

@Composable
fun PageHeader(eyebrow: String, title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(eyebrow, color = VitalColors.turquoise, style = MaterialTheme.typography.labelMedium)
        Text(title, color = VitalColors.textPrimary, style = MaterialTheme.typography.headlineLarge)
        if (subtitle != null) Text(subtitle, color = VitalColors.textSecondary, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun SectionHeading(title: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = VitalColors.textPrimary, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) Text(action, color = VitalColors.mint, style = MaterialTheme.typography.labelLarge, modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { onAction() }.padding(8.dp))
    }
}

@Composable
fun SurfaceCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = VitalColors.surface, border = androidx.compose.foundation.BorderStroke(1.dp, VitalColors.border)) {
        Column(Modifier.padding(18.dp), content = content)
    }
}

@Composable
fun PrimaryAction(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().defaultMinSize(minHeight=50.dp).clip(RoundedCornerShape(15.dp)).background(VitalColors.mint).clickable { onClick() }.padding(horizontal=18.dp, vertical=15.dp), horizontalArrangement=Arrangement.Center, verticalAlignment=Alignment.CenterVertically) {
        Text(label, color=androidx.compose.ui.graphics.Color.White, style=MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun EmptyState(title: String, description: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(VitalColors.surface).border(1.dp,VitalColors.border,RoundedCornerShape(22.dp)).padding(20.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(VitalColors.surfaceSoft),contentAlignment=Alignment.Center) { VitalMiniIcon(3,VitalColors.mint) }
        Text(title,color=VitalColors.textPrimary,style=MaterialTheme.typography.titleMedium)
        Text(description,color=VitalColors.textSecondary,style=MaterialTheme.typography.bodyMedium)
        if(action!=null && onAction!=null) Text(action,color=VitalColors.mint,style=MaterialTheme.typography.labelLarge,modifier=Modifier.clickable{onAction()}.padding(vertical=8.dp))
    }
}

@Composable
private fun VitalMiniIcon(kind:Int,tint:androidx.compose.ui.graphics.Color) {
    Canvas(Modifier.size(22.dp)) {
        val s=Stroke(1.8.dp.toPx(),cap=StrokeCap.Round,join=androidx.compose.ui.graphics.StrokeJoin.Round); val w=size.width; val h=size.height
        when(kind){
            0->{drawCircle(tint,w*.31f,Offset(w*.5f,h*.5f),style=s);drawLine(tint,Offset(w*.5f,h*.08f),Offset(w*.5f,h*.92f),1.6.dp.toPx())}
            1->{drawLine(tint,Offset(w*.12f,h*.5f),Offset(w*.88f,h*.5f),1.8.dp.toPx());drawLine(tint,Offset(w*.5f,h*.12f),Offset(w*.5f,h*.88f),1.8.dp.toPx())}
            2->{val p=Path().apply{moveTo(w*.12f,h*.5f);cubicTo(w*.3f,h*.12f,w*.7f,h*.12f,w*.88f,h*.5f);cubicTo(w*.7f,h*.88f,w*.3f,h*.88f,w*.12f,h*.5f)};drawPath(p,tint,style=s)}
            else->{drawRoundRect(tint,Offset(w*.16f,h*.1f),Size(w*.68f,h*.8f),androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),style=s);for(i in 0..1)drawLine(tint,Offset(w*.31f,h*(.4f+i*.2f)),Offset(w*.69f,h*(.4f+i*.2f)),1.5.dp.toPx())}
        }
    }
}

@Composable
fun CategoryRow(title: String, description: String, onClick: (() -> Unit)? = null) {
    val tint = when { title.contains("анализ",true) -> VitalColors.blue; title.contains("препарат",true) || title.contains("лекар",true) -> VitalColors.terracotta; title.contains("питан",true) -> VitalColors.success; title.contains("сон",true) -> VitalColors.violet; else -> VitalColors.turquoise }
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(17.dp)).background(VitalColors.surface).then(if(onClick!=null) Modifier.clickable{onClick()} else Modifier).border(1.dp,VitalColors.border.copy(alpha=.8f),RoundedCornerShape(17.dp)).padding(horizontal=13.dp,vertical=13.dp),verticalAlignment=Alignment.CenterVertically) {
        Box(Modifier.size(39.dp).clip(RoundedCornerShape(13.dp)).background(tint.copy(alpha=.11f)),contentAlignment=Alignment.Center){ VitalMiniIcon(if(title.contains("анализ",true))3 else if(title.contains("сон",true))2 else 1,tint) }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){Text(title,color=VitalColors.textPrimary,style=MaterialTheme.typography.titleMedium);Text(description,color=VitalColors.textSecondary,style=MaterialTheme.typography.bodySmall)}
        Text("›",color=VitalColors.textMuted,fontSize=25.sp)
    }
}

@Composable
fun SmallTag(text: String, onClick: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(VitalColors.surface).then(if(onClick!=null)Modifier.clickable{onClick()}else Modifier).border(1.dp,VitalColors.border,RoundedCornerShape(13.dp)).padding(horizontal=14.dp,vertical=13.dp),verticalAlignment=Alignment.CenterVertically) {
        Text(text,color=VitalColors.textSecondary,style=MaterialTheme.typography.bodyMedium,modifier=Modifier.weight(1f))
        Text("↗",color=VitalColors.mint,fontSize=16.sp)
    }
}

@Composable
fun BrandHeader(onProfile: () -> Unit) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(37.dp).clip(RoundedCornerShape(12.dp)).background(VitalColors.mint),contentAlignment=Alignment.Center){Text("v",color=androidx.compose.ui.graphics.Color.White,fontWeight=FontWeight.Bold,fontSize=23.sp)}
            Column(verticalArrangement=Arrangement.spacedBy(0.dp)){Text("vital",color=VitalColors.textPrimary,fontSize=23.sp,fontWeight=FontWeight.SemiBold,letterSpacing=(-.8).sp);Text("PERSONAL HEALTH",color=VitalColors.textMuted,fontSize=8.sp,fontWeight=FontWeight.Medium,letterSpacing=1.2.sp)}
        }
        Spacer(Modifier.weight(1f))
        Box(Modifier.size(39.dp).clip(CircleShape).background(VitalColors.surface).border(1.dp,VitalColors.border,CircleShape).clickable{onProfile()},contentAlignment=Alignment.Center){VitalTabIcon(4,false)}
    }
}

@Composable
fun AiOrb(modifier: Modifier = Modifier, orbSize: androidx.compose.ui.unit.Dp = 104.dp) {
    Canvas(modifier.size(orbSize)) {
        val c=Offset(size.width/2f,size.height/2f); val r=size.minDimension
        drawCircle(Brush.radialGradient(listOf(VitalColors.lime.copy(alpha=.7f),VitalColors.mint.copy(alpha=.32f),VitalColors.turquoise.copy(alpha=.05f),androidx.compose.ui.graphics.Color.Transparent),c,r*.5f),r*.5f,c)
        drawCircle(VitalColors.mint.copy(alpha=.13f),r*.34f,c,style=Stroke(r*.012f))
        val p=Path().apply{moveTo(c.x-r*.22f,c.y+r*.04f);cubicTo(c.x-r*.18f,c.y-r*.22f,c.x+r*.15f,c.y-r*.25f,c.x+r*.22f,c.y);cubicTo(c.x+r*.29f,c.y+r*.22f,c.x-r*.12f,c.y+r*.28f,c.x-r*.22f,c.y+r*.04f)}
        drawPath(p,Brush.linearGradient(listOf(VitalColors.mint,VitalColors.turquoise)),style=Stroke(r*.055f,cap=StrokeCap.Round))
        drawCircle(VitalColors.textPrimary.copy(alpha=.8f),r*.025f,Offset(c.x+r*.29f,c.y-r*.2f))
    }
}

@Composable
fun MetricTile(title:String,value:String,detail:String,tint:androidx.compose.ui.graphics.Color,icon:String) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(VitalColors.surface).border(1.dp,VitalColors.border,RoundedCornerShape(18.dp)).padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text(title,color=VitalColors.textSecondary,style=MaterialTheme.typography.labelMedium)
        Text(value,color=VitalColors.textPrimary,fontSize=24.sp,fontWeight=FontWeight.SemiBold)
        Text(detail,color=tint,style=MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun VitalSparkline(modifier:Modifier=Modifier, values:List<Float>, tint:androidx.compose.ui.graphics.Color=VitalColors.mint, showArea:Boolean=true) {
    Canvas(modifier) {
        if(values.size<2)return@Canvas
        val min=values.minOrNull()?:0f; val max=values.maxOrNull()?:1f; val range=(max-min).coerceAtLeast(.01f)
        val pts=values.mapIndexed{index,v->Offset(size.width*index/(values.size-1),size.height-(v-min)/range*size.height*.78f-size.height*.1f)}
        val line=Path().apply{moveTo(pts.first().x,pts.first().y);for(i in 1 until pts.size){val a=pts[i-1];val b=pts[i];val mid=(a.x+b.x)/2; cubicTo(mid,a.y,mid,b.y,b.x,b.y)}}
        if(showArea){val area=Path().apply{addPath(line);lineTo(size.width,size.height);lineTo(0f,size.height);close()};drawPath(area,Brush.verticalGradient(listOf(tint.copy(alpha=.2f),tint.copy(alpha=0f))))}
        drawPath(line,tint,style=Stroke(2.4.dp.toPx(),cap=StrokeCap.Round))
        drawCircle(tint,4.dp.toPx(),pts.last());drawCircle(VitalColors.surface,2.dp.toPx(),pts.last())
    }
}
