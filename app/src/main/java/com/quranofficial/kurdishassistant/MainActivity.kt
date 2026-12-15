package com.quranofficial.kurdishassistant

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Cyan, secondary = Color(0xFF9C8CFF), background = Night,
        surface = Panel, onPrimary = Night, onBackground = Color.White, onSurface = Color.White
    ), content = content)
}

@Composable
private fun AssistantApp() {
    var selected by remember { mutableStateOf("سەرەکی") }
    val tabs = listOf("سەرەکی", "یاریدەدەر", "سیستەمەکان", "ڕێکخستن")
    Scaffold(containerColor = Night, bottomBar = {
        NavigationBar(containerColor = Panel, contentColor = Color.White) {
            val icons = listOf(Icons.Default.Home, Icons.Default.AutoAwesome, Icons.Default.GridView, Icons.Default.Settings)
            tabs.forEachIndexed { index, label ->
                NavigationBarItem(selected = selected == label, onClick = { selected = label },
                    icon = { Icon(icons[index], contentDescription = label) },
                    label = { Text(label, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Cyan, indicatorColor = Color(0xFF20344A)))
            }
        }
    }) { padding ->
        when (selected) {
            "یاریدەدەر" -> AssistantChat(Modifier.padding(padding))
            "سیستەمەکان" -> ModulesScreen(Modifier.padding(padding))
            "ڕێکخستن" -> SettingsScreen(Modifier.padding(padding))
            else -> HomeScreen({ selected = "یاریدەدەر" }, { selected = "سیستەمەکان" }, Modifier.padding(padding))
        }
    }
}

@Composable
private fun HomeScreen(onChat: () -> Unit, onModules: () -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().background(Night), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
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
                    Button(onClick = onChat, colors = ButtonDefaults.buttonColors(containerColor = Cyan), modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.GraphicEq, null); Spacer(Modifier.width(8.dp)); Text("دەستپێکردنی گفتوگۆ", fontWeight = FontWeight.Bold)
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
        item { Text("Gemini AI و TTS لە قۆناغی بنەڕەتیی کارپێکردندان؛ Backend دەبێت Deploy بکرێت.", color = Muted, fontSize = 11.sp) }
    }
}

@Composable
private fun QuickTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = Cyan); Spacer(Modifier.height(8.dp)); Text(title, color = Color.White, fontSize = 11.sp)
        }
    }
}

private data class ChatLine(val role: String, val text: String)

@Composable
private fun AssistantChat(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val speech = remember { SpeechOutput(context) }
    DisposableEffect(speech) { onDispose { speech.close() } }
    val messages = remember { mutableStateListOf(ChatLine("assistant", "سڵاو! من یاریدەدەری ULTRA MAX ـم. پرسیارەکەت بنووسە؛ بۆ وەڵامی Gemini پێویستە Backend لە ڕێکخستنەکان ڕێکخرابێت.")) }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) input = spoken
    }
    val documentLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val content = withContext(Dispatchers.IO) { DocumentReader.readText(context, uri) }
                    input = "تکایە ئەم دەقە شیکەرەوە و پوختەی بکە:\n\n$content"
                    error = ""
                } catch (e: Exception) {
                    error = e.message ?: "خوێندنەوەی فایل سەرکەوتوو نەبوو."
                }
            }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ckb-IQ")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "قسە بکە")
            }
            runCatching { voiceLauncher.launch(intent) }.onFailure { error = "سیستەمی ناسینەوەی دەنگ لەم ئامێرەدا بەردەست نییە." }
        } else error = "مۆڵەتی مایکڕۆفۆن پێویستە."
    }

    Column(modifier.fillMaxSize().padding(14.dp)) {
        Text("یاریدەدەری زیرەک", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("گفتوگۆی کوردیی سۆرانی بە Gemini", color = Muted)
        Spacer(Modifier.height(10.dp))
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(messages) { line ->
                val isAssistant = line.role == "assistant"
                Card(colors = CardDefaults.cardColors(containerColor = if (isAssistant) Panel else Color(0xFF173449)),
                    shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(if (isAssistant) "ULTRA MAX" else "تۆ", color = if (isAssistant) Cyan else Color(0xFFB9C9FF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(5.dp))
                            Text(line.text, color = Color.White, fontSize = 14.sp)
                        }
                        if (isAssistant) IconButton(onClick = { speech.speak(line.text) }) {
                            Icon(Icons.Default.VolumeUp, "خوێندنەوە", tint = Cyan)
                        }
                    }
                }
            }
            if (loading) item { Row(verticalAlignment = Alignment.CenterVertically) { CircularProgressIndicator(Modifier.size(18.dp), color = Cyan, strokeWidth = 2.dp); Spacer(Modifier.width(8.dp)); Text("AI وەڵام ئامادە دەکات...", color = Muted) } }
        }
        if (error.isNotBlank()) Text(error, color = Color(0xFFFF9B9B), fontSize = 12.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { documentLauncher.launch(arrayOf("text/*", "application/json")) }, enabled = !loading) {
                Icon(Icons.Default.AttachFile, "هاوپێچکردنی فایل", tint = Cyan)
            }
            IconButton(onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }, enabled = !loading) {
                Icon(Icons.Default.Mic, "دەنگ", tint = Cyan)
            }
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("نامەکەت بنووسە...") }, shape = RoundedCornerShape(16.dp), maxLines = 4)
            Spacer(Modifier.width(5.dp))
            IconButton(enabled = input.isNotBlank() && !loading, onClick = {
                val question = input.trim()
                input = ""; error = ""
                val history = messages.drop(1).map { it.role to it.text }.filter { it.second.isNotBlank() }
                messages.add(ChatLine("user", question)); loading = true
                scope.launch {
                    try {
                        val answer = withContext(Dispatchers.IO) { AiClient.send(context, question, history) }
                        messages.add(ChatLine("assistant", answer))
                    } catch (e: Exception) {
                        error = e.message ?: "پەیوەندی بە AI سەرکەوتوو نەبوو."
                    } finally { loading = false }
                }
            }) { Icon(Icons.Default.Send, "ناردن", tint = if (input.isNotBlank() && !loading) Cyan else Muted) }
        }
    }
}

@Composable
private fun ModulesScreen(modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 18.dp), contentPadding = PaddingValues(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)) {
        item { Text("هەموو سیستەمەکان", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        item { Text("مۆدیولەکان بە قۆناغ زیاد و چالاک دەکرێن؛ لیستەکە بە تەنها بە مانای تەواوبوونیان نییە.", color = Muted) }
        items(FeatureCatalog.items) { feature ->
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(feature.number.toString().padStart(2, '0'), color = Cyan, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(feature.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(feature.description, color = Muted, fontSize = 11.sp)
                    }
                    Text(if (feature.number == 2 || feature.number == 20 || feature.number == 30) "بنەما" else "پلاندانراو",
                        color = if (feature.number == 2 || feature.number == 20 || feature.number == 30) Cyan else Color(0xFFFFC66D), fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var endpoint by remember { mutableStateOf(AiClient.endpoint(context)) }
    var saved by remember { mutableStateOf(false) }
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("ڕێکخستن", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("پەیوەندی Gemini Backend", color = Cyan, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = endpoint, onValueChange = { endpoint = it; saved = false },
            modifier = Modifier.fillMaxWidth(), label = { Text("Backend URL") },
            placeholder = { Text("https://your-project.vercel.app/api/chat") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), singleLine = true)
        Button(onClick = { AiClient.saveEndpoint(context, endpoint); saved = true },
            enabled = endpoint.startsWith("https://") && endpoint.endsWith("/api/chat"),
            modifier = Modifier.fillMaxWidth()) { Text("پاشەکەوتکردنی بەستەر") }
        if (saved) Text("بەستەر پاشەکەوت کرا.", color = Cyan)
        Text("١. Repository ـەکە لە Vercel Deploy بکە. ٢. لە Environment Variables ـدا GEMINI_API_KEY دابنێ. ٣. بەستەری /api/chat لێرە دابنێ.",
            color = Muted, fontSize = 12.sp)
        Divider(color = Color(0xFF26364A))
        Text("زمان: کوردیی سۆرانی", color = Color.White)
        Text("TTS: موتورە دەنگییەکەی Android بەکاردەهێنرێت؛ بەردەستبوونی دەنگی سۆرانی بە موتور و داتای دامەزراوەوە پەیوەستە.", color = Muted)
        Text("نهێنی: Gemini API key تەنها لە Backend دەبێت، نەک لە APK.", color = Muted)
    }
}
