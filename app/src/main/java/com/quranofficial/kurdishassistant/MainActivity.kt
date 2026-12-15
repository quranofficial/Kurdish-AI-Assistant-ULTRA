package com.quranofficial.kurdishassistant

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF080D18)
private val Panel = Color(0xFF111B2D)
private val Cyan = Color(0xFF48D8E8)
private val Muted = Color(0xFF9AAAC0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { UltraTheme { AssistantApp() } }
    }
}

@Composable
private fun UltraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Cyan,
            secondary = Color(0xFF9C8CFF),
            background = Night,
            surface = Panel,
            onPrimary = Night,
            onBackground = Color.White,
            onSurface = Color.White
        ),
        content = content
    )
}

@Composable
private fun AssistantApp() {
    var selected by remember { mutableStateOf("سەرەکی") }
    var prompt by remember { mutableStateOf("") }
    val tabs = listOf("سەرەکی", "یاریدەدەر", "سیستەمەکان", "ڕێکخستن")
    Scaffold(
        containerColor = Night,
        bottomBar = {
            NavigationBar(containerColor = Panel, contentColor = Color.White) {
                val icons = listOf(Icons.Default.Home, Icons.Default.AutoAwesome, Icons.Default.GridView, Icons.Default.Settings)
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selected == label,
                        onClick = { selected = label },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Cyan, indicatorColor = Color(0xFF20344A))
                    )
                }
            }
        }
    ) { padding ->
        when (selected) {
            "یاریدەدەر" -> AssistantChat(prompt, { prompt = it }, Modifier.padding(padding))
            "سیستەمەکان" -> ModulesScreen(Modifier.padding(padding))
            "ڕێکخستن" -> SettingsScreen(Modifier.padding(padding))
            else -> HomeScreen(
                onVoice = { selected = "یاریدەدەر" },
                onModules = { selected = "سیستەمەکان" },
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun HomeScreen(onVoice: () -> Unit, onModules: () -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize().background(Night),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("KURDISH AI", color = Cyan, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("ULTRA MAX", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
                    Text("یاریدەدەری زیرەکی کوردی", color = Muted, fontSize = 14.sp)
                }
                Surface(shape = CircleShape, color = Color(0xFF183449), modifier = Modifier.size(54.dp)) {
                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.AutoAwesome, null, tint = Cyan, modifier = Modifier.size(28.dp)) }
                }
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("ئامادەم یارمەتیت بدەم", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("پرسیار بکە، قسە بکە یان کارێک دیاری بکە", color = Muted, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(20.dp))
                    Surface(shape = CircleShape, color = Color(0xFF173B4B), modifier = Modifier.size(112.dp)) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.Mic, null, tint = Cyan, modifier = Modifier.size(48.dp)) }
                    }
                    Spacer(Modifier.height(18.dp))
                    Button(onClick = onVoice, colors = ButtonDefaults.buttonColors(containerColor = Cyan), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.GraphicEq, null)
                        Spacer(Modifier.width(8.dp))
                        Text("دەستپێکردنی گفتوگۆ", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item { Text("تواناکانی سەرەکی", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickTile("بینینی AI", Icons.Default.Visibility, Modifier.weight(1f))
                QuickTile("گەڕانی وێب", Icons.Default.Language, Modifier.weight(1f))
                QuickTile("فایلەکان", Icons.Default.Folder, Modifier.weight(1f))
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF14263A)), shape = RoundedCornerShape(18.dp), onClick = onModules) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Apps, null, tint = Cyan, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("٤٨ سیستەم و تایبەتمەندی", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("بینین و بەڕێوەبردنی مۆدیولەکان", color = Muted, fontSize = 12.sp)
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = Cyan)
                }
            }
        }
        item { Text("تێبینی: هەندێک تایبەتمەندی پێویستی بە API و مۆڵەتی بەکارهێنەر هەیە.", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun QuickTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Cyan)
            Spacer(Modifier.height(8.dp))
            Text(title, color = Color.White, fontSize = 11.sp)
        }
    }
}

@Composable
private fun AssistantChat(prompt: String, onPrompt: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Text("یاریدەدەری زیرەک", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("گفتوگۆی کوردیی سۆرانی", color = Muted)
        Spacer(Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
            Text("سڵاو! من یاریدەدەری ULTRA MAX ـم. چیت پێویستە؟\n\nئەمە وەشانی بنەڕەتیی UI ـە؛ پەیوەندی AI لە قۆناغی داهاتوودا زیاد دەکرێت.", color = Color.White, modifier = Modifier.padding(16.dp))
        }
        Spacer(Modifier.weight(1f))
        OutlinedTextField(value = prompt, onValueChange = onPrompt, modifier = Modifier.fillMaxWidth(), placeholder = { Text("نامەکەت بنووسە...") }, shape = RoundedCornerShape(16.dp), trailingIcon = { Icon(Icons.Default.Mic, null, tint = Cyan) })
        Spacer(Modifier.height(8.dp))
        Button(onClick = { onPrompt("") }, modifier = Modifier.fillMaxWidth(), enabled = prompt.isNotBlank()) { Text("ناردن") }
    }
}

@Composable
private fun ModulesScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 18.dp), contentPadding = PaddingValues(vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item { Text("هەموو سیستەمەکان", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item { Text("مۆدیولەکان بە قۆناغ زیاد و چالاک دەکرێن.", color = Muted) }
        items(FeatureCatalog.items) { feature ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(feature.number.toString().padStart(2, '0'), color = Cyan, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(feature.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(feature.description, color = Muted, fontSize = 11.sp)
                    }
                    Text("پلاندانراو", color = Color(0xFFFFC66D), fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("ڕێکخستن", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("زمان: کوردیی سۆرانی", color = Color.White)
        Text("شێوازی ڕووکار: تاریکی ULTRA", color = Color.White)
        Text("پاراستن: نهێنییەکان لە APK دانانرێن.", color = Muted)
        Text("مۆڵەتەکان تەنها لە کاتی پێویست و بە ڕەزامەندی داوا دەکرێن.", color = Muted)
    }
}
