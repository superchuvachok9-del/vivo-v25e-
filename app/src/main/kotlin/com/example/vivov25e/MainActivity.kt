package com.example.vivov25e

import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Ink = Color(0xFF080B10)
private val White = Color(0xFFF5F7F8)
private val Secondary = Color(0xFF9BA7AE)
private val Mint = Color(0xFFB7E6D2)
private val Glass = Color(0x12FFFFFF)
private val Line = Color(0x24FFFFFF)

data class LauncherApp(
    val label: String,
    val packageName: String,
    val icon: Bitmap
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                LauncherScreen(
                    context = this,
                    onLaunch = { packageName ->
                        packageManager.getLaunchIntentForPackage(packageName)?.let { startActivity(it) }
                    }
                )
            }
        }
    }
}

@Composable
private fun LauncherScreen(context: Context, onLaunch: (String) -> Unit) {
    var apps by remember { mutableStateOf(emptyList<LauncherApp>()) }
    var drawerOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    var wallpaper by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(Unit) {
        wallpaper = try { WallpaperManager.getInstance(context).drawable?.let { wallpaperToBitmap(it) } } catch (_: Exception) { null }
        apps = loadLauncherApps(context)
        while (true) {
            now = LocalDateTime.now()
            delay(30_000)
        }
    }

    val time = now.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()))
    val date = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.forLanguageTag("ru")))
        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.forLanguageTag("ru")) else it.toString() }

    val dockApps = remember(apps) {
        val preferred = listOf("телефон", "камера", "сообщ", "брауз", "chrome", "галере")
        preferred.mapNotNull { word -> apps.firstOrNull { it.label.lowercase().contains(word) } }
            .distinctBy { it.packageName }.take(4)
            .let { chosen -> if (chosen.size >= 3) chosen else apps.filterNot { a -> chosen.any { it.packageName == a.packageName } }.take(4) }
            .take(4)
    }
    val homeApps = remember(apps, dockApps) {
        apps.filterNot { app -> dockApps.any { it.packageName == app.packageName } }.take(8)
    }
    val filteredApps = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter { it.label.contains(query, ignoreCase = true) }
    }

    Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF183039), Ink, Color(0xFF070A10))))) {
        if (wallpaper != null) {
            Image(bitmap = wallpaper!!.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color(0x66060B10),
                    0.42f to Color(0x55060B10),
                    1f to Color(0xD9080B11)
                )
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 34.dp, start = 5.dp)) {
                Text(date, color = Color.White.copy(alpha = 0.78f), fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.3.sp)
                Text(time, color = White, fontSize = 88.sp, lineHeight = 94.sp, fontWeight = FontWeight.Light, letterSpacing = (-5).sp)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(Mint))
                    Spacer(Modifier.size(8.dp))
                    Text("vivo V25e", color = Color.White.copy(alpha = 0.64f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 27.dp, bottom = 15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ПРИЛОЖЕНИЯ", color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                Spacer(Modifier.weight(1f))
                Text("ГЛАВНЫЙ ЭКРАН", color = Secondary, fontSize = 9.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp)
            }

            if (apps.isEmpty()) {
                Text("Загружаем приложения…", color = Secondary, fontSize = 13.sp)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    items(homeApps, key = { it.packageName }) { app ->
                        AppIcon(app = app, onClick = { onLaunch(app.packageName) }, showLabel = false)
                    }
                }
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(25.dp))
                        .background(Brush.verticalGradient(listOf(Color(0x2AFFFFFF), Color(0x12FFFFFF))))
                        .border(1.dp, Color(0x30FFFFFF), RoundedCornerShape(25.dp))
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockApps.forEach { app ->
                        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                            Image(
                                bitmap = app.icon.asImageBitmap(),
                                contentDescription = app.label,
                                modifier = Modifier.size(50.dp).clip(RoundedCornerShape(16.dp)).clickable { onLaunch(app.packageName) }
                            )
                        }
                    }
                    Box(
                        Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(17.dp))
                            .clickable { drawerOpen = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("⌘", color = White, fontSize = 25.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "ВСЕ ПРИЛОЖЕНИЯ  ·  ОТКРЫТЬ",
                    color = Secondary.copy(alpha = 0.75f),
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 2.dp, bottom = 10.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF20A0E14))
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Все приложения", color = White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                    Text("Готово", color = Mint, fontSize = 14.sp, modifier = Modifier.clickable { drawerOpen = false }.padding(8.dp))
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = White, fontSize = 15.sp),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Glass).padding(horizontal = 16.dp, vertical = 15.dp),
                    decorationBox = { inner ->
                        Box {
                            if (query.isEmpty()) Text("Поиск приложений", color = Secondary, fontSize = 15.sp)
                            inner()
                        }
                    }
                )
                Spacer(Modifier.height(20.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        AppIcon(app = app, onClick = {
                            drawerOpen = false
                            onLaunch(app.packageName)
                        })
                    }
                }
            }
        }
    }
}

@Composable
private fun AppIcon(app: LauncherApp, onClick: () -> Unit, showLabel: Boolean = true) {
    Column(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            bitmap = app.icon.asImageBitmap(),
            contentDescription = app.label,
            modifier = Modifier.size(if (showLabel) 54.dp else 62.dp).clip(RoundedCornerShape(if (showLabel) 16.dp else 20.dp))
        )
        if (showLabel) {
            Spacer(Modifier.height(7.dp))
            Text(text = app.label, color = White.copy(alpha = 0.94f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

private fun loadLauncherApps(context: Context): List<LauncherApp> {
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return context.packageManager.queryIntentActivities(intent, 0)
        .mapNotNull { info ->
            val activity = info.activityInfo ?: return@mapNotNull null
            val packageName = activity.packageName
            if (packageName == context.packageName) return@mapNotNull null
            val label = info.loadLabel(context.packageManager)?.toString() ?: return@mapNotNull null
            LauncherApp(label, packageName, drawableToBitmap(info.loadIcon(context.packageManager)))
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase(Locale.getDefault()) }
}

private fun wallpaperToBitmap(drawable: Drawable): Bitmap {
    val sourceWidth = drawable.intrinsicWidth.takeIf { it > 0 } ?: 1080
    val sourceHeight = drawable.intrinsicHeight.takeIf { it > 0 } ?: 2400
    val scale = minOf(1440f / sourceWidth, 3200f / sourceHeight, 1f)
    val width = (sourceWidth * scale).toInt().coerceAtLeast(1)
    val height = (sourceHeight * scale).toInt().coerceAtLeast(1)
    return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also { bitmap ->
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, width, height)
        drawable.draw(canvas)
    }
}

private fun drawableToBitmap(drawable: Drawable): Bitmap {
    val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth.coerceAtMost(192) else 144
    val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight.coerceAtMost(192) else 144
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, width, height)
    drawable.draw(canvas)
    return bitmap
}
