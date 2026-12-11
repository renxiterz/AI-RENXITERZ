package com.renxit.infinity

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private val Bg = Color(0xFF0B0F18)
private val SurfaceDark = Color(0xFF151C2B)
private val Cyan = Color(0xFF36D9E8)
private val Violet = Color(0xFF9B7BFF)
private val TextMain = Color(0xFFEAF0FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { RenxterApp(applicationContext) }
    }
}

data class ChatMessage(val role: String, val text: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenxterApp(context: Context) {
    val prefs = remember { context.getSharedPreferences("renxter_settings", Context.MODE_PRIVATE) }
    var baseUrl by remember { mutableStateOf(prefs.getString("base_url", "https://api.openai.com/v1") ?: "") }
    var apiKey by remember { mutableStateOf(prefs.getString("api_key", "") ?: "") }
    var model by remember { mutableStateOf(prefs.getString("model", "gpt-4o-mini") ?: "gpt-4o-mini") }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Siap • atur API untuk mulai") }
    val messages = remember {
        mutableStateListOf(
            ChatMessage("assistant", "RENX!TER INFINITY online. Atur endpoint, model, dan API key melalui tombol pengaturan untuk mulai mengobrol.")
        )
    }
    val scope = rememberCoroutineScope()

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Cyan, secondary = Violet, background = Bg, surface = SurfaceDark,
        onPrimary = Bg, onBackground = TextMain, onSurface = TextMain
    )) {
        Scaffold(
            containerColor = Bg,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("RENX!TER ∞", color = TextMain, fontWeight = FontWeight.Black, fontSize = 20.sp)
                            Text("INFINITY INTELLIGENCE", color = Cyan, fontSize = 10.sp, letterSpacing = 2.sp)
                        }
                    },
                    actions = {
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "Pengaturan", tint = Violet)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Bg)
                )
            },
            bottomBar = {
                Row(
                    Modifier.fillMaxWidth().background(SurfaceDark).navigationBarsPadding().imePadding().padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = input, onValueChange = { input = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Tulis instruksi...") },
                        shape = RoundedCornerShape(18.dp),
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Cyan, unfocusedBorderColor = Color(0xFF35415A),
                            focusedTextColor = TextMain, unfocusedTextColor = TextMain
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    FilledIconButton(
                        onClick = {
                            val prompt = input.trim()
                            if (prompt.isNotEmpty() && !busy) {
                                messages.add(ChatMessage("user", prompt))
                                input = ""
                                busy = true
                                status = "Sedang memproses..."
                                scope.launch {
                                    val answer = withContext(Dispatchers.IO) {
                                        AiClient.chat(baseUrl, apiKey, model, messages.toList())
                                    }
                                    messages.add(ChatMessage("assistant", answer))
                                    status = if (answer.startsWith("Koneksi gagal:")) "Periksa konfigurasi" else "Selesai"
                                    busy = false
                                }
                            }
                        },
                        enabled = !busy && input.isNotBlank(),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Cyan)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Kirim", tint = Bg)
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 14.dp)) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(status, color = if (busy) Violet else Cyan, fontSize = 12.sp)
                    Text("MODEL: $model", color = Color.LightGray, fontSize = 10.sp)
                }
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { msg ->
                        val user = msg.role == "user"
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (user) Arrangement.End else Arrangement.Start) {
                            Surface(
                                color = if (user) Color(0xFF263A50) else SurfaceDark,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.widthIn(max = 320.dp)
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(
                                        if (user) "YOU" else "RENX!TER",
                                        color = if (user) Cyan else Violet,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(msg.text, color = TextMain, fontSize = 14.sp, lineHeight = 20.sp)
                                }
                            }
                        }
                    }
                    if (busy) item {
                        Text("RENX!TER sedang berpikir...", color = Violet, modifier = Modifier.padding(8.dp))
                    }
                }
            }
        }

        if (showSettings) {
            AlertDialog(
                onDismissRequest = { showSettings = false },
                containerColor = SurfaceDark,
                title = { Text("KONFIGURASI AI", color = TextMain) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Endpoint kompatibel OpenAI", color = Cyan, fontSize = 12.sp)
                        OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, label = { Text("Base URL") }, singleLine = true)
                        OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model") }, singleLine = true)
                        OutlinedTextField(
                            value = apiKey, onValueChange = { apiKey = it },
                            label = { Text("API Key") }, singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )
                        Text("Gunakan HTTPS. Untuk aplikasi publik, pindahkan API key ke backend; penyimpanan lokal ini hanya cocok untuk prototipe pribadi.", color = Color.LightGray, fontSize = 11.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        prefs.edit().putString("base_url", baseUrl.trim().trimEnd('/'))
                            .putString("model", model.trim())
                            .putString("api_key", apiKey.trim()).apply()
                        status = "Konfigurasi disimpan"
                        showSettings = false
                    }) { Text("SIMPAN", color = Cyan) }
                },
                dismissButton = {
                    TextButton(onClick = { showSettings = false }) { Text("BATAL", color = Violet) }
                }
            )
        }
    }
}

private object AiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .build()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    fun chat(baseUrl: String, apiKey: String, model: String, history: List<ChatMessage>): String {
        if (baseUrl.isBlank() || model.isBlank()) return "Koneksi gagal: Base URL dan model wajib diisi."
        if (apiKey.isBlank()) return "Koneksi gagal: Masukkan API key di pengaturan."
        return try {
            val msgs = JSONArray()
            msgs.put(JSONObject().put("role", "system").put(
                "content",
                "Kamu adalah RENX!TER INFINITY, asisten AI berbahasa Indonesia yang cerdas, analitis, kreatif, dan berorientasi pada penyelesaian tugas. Kerjakan permintaan secara langsung, jujur tentang hasil, dan patuhi hukum serta keselamatan."
            ))
            history.takeLast(30).forEach { item ->
                msgs.put(JSONObject().put("role", item.role).put("content", item.text))
            }
            val payload = JSONObject()
                .put("model", model)
                .put("messages", msgs)
                .put("temperature", 0.7)
            val request = Request.Builder()
                .url(baseUrl.trimEnd('/') + "/chat/completions")
                .header("Authorization", "Bearer $apiKey")
                .header("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(jsonType))
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    "Koneksi gagal: HTTP ${response.code}. ${body.take(500)}"
                } else {
                    JSONObject(body).getJSONArray("choices")
                        .getJSONObject(0).getJSONObject("message").getString("content")
                }
            }
        } catch (e: Exception) {
            "Koneksi gagal: ${e.message ?: "Kesalahan tidak diketahui"}"
        }
    }
}
