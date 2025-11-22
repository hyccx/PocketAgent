package com.example.note

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.note.ui.theme.NoteTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Settings
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.note.data.RetrofitInstance
import com.example.note.data.ChatRequest
import com.example.note.data.Message
import androidx.compose.material.icons.automirrored.filled.Send
import retrofit2.HttpException
import androidx.compose.material.icons.filled.Info
import com.example.note.data.AppDatabase
import com.example.note.data.StoredMessage
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.runtime.mutableStateOf
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.material.icons.filled.Check
import android.util.Log

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoteTheme {
                val navController = rememberNavController()
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = { BottomNavigationBar(navController) }
                ) { innerPadding ->
                    NavigationHost(navController = navController, modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun NavigationHost(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(navController = navController, startDestination = "chat") {
        composable("chat") { ChatScreen(modifier) }
        composable("notes") { NotesScreen(modifier) }
        composable("api") { ApiSettingsScreen(modifier) }
        composable("test") { ApiKeyTestScreen(modifier) }
    }
}

@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    NavigationBar {
        NavigationBarItem(
            selected = currentRoute == "chat",
            onClick = { navController.navigate("chat") },
            icon = { Icon(Icons.Default.ChatBubble, contentDescription = "对话") },
            label = { Text("对话") }
        )
        NavigationBarItem(
            selected = currentRoute == "notes",
            onClick = { navController.navigate("notes") },
            icon = { Icon(Icons.Default.Book, contentDescription = "笔记") },
            label = { Text("笔记") }
        )
        NavigationBarItem(
            selected = currentRoute == "api",
            onClick = { navController.navigate("api") },
            icon = { Icon(Icons.Default.Settings, contentDescription = "大模型") },
            label = { Text("大模型") }
        )
        NavigationBarItem(
            selected = currentRoute == "test",
            onClick = { navController.navigate("test") },
            icon = { Icon(Icons.Default.Info, contentDescription = "测试") },
            label = { Text("测试") }
        )
    }
}

// 自定义消息气泡（简化版，无 Card）
@Composable
fun MessageBubble(msg: Message, timestamp: Long? = null) {
    val isUser = msg.role == "user"
    val backgroundColor = if (isUser) Color(0xFF1976D2) else Color(0xFF616161)
    val textColor = Color.White
    val alignment = if (isUser) Arrangement.End else Arrangement.Start
    val textAlign = if (isUser) TextAlign.End else TextAlign.Start

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = alignment) {
        Box(
            modifier = Modifier
                .padding(8.dp)
                .background(backgroundColor, RoundedCornerShape(24.dp)) // 增加圆润度
                .animateContentSize()
                .padding(8.dp) // 减少内间距，使更简洁
        ) {
            Column {
                Text(
                    text = msg.content,
                    color = textColor,
                    fontSize = 16.sp,
                    textAlign = textAlign
                )
                timestamp?.let {
                    Text(
                        "时间: ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(it))}",
                        color = textColor.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

// NotesScreen 更新
@Composable
fun NotesScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    var messageList by remember { mutableStateOf(listOf<StoredMessage>()) }
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        db.messageDao().getAllMessages().collectLatest { messages ->
            messageList = messages.sortedByDescending { it.timestamp } // 从新到旧
        }
    }

    // 分组函数：按时间间隔分组（< 5min 为同一会话）
    val groupedConversations = messageList.fold(mutableListOf<MutableList<StoredMessage>>()) { groups, msg ->
        if (groups.isEmpty() || (groups.last().last().timestamp - msg.timestamp > 5 * 60 * 1000)) {
            groups.add(mutableListOf(msg))
        } else {
            groups.last().add(msg)
        }
        groups
    }.reversed() // 确保从新到旧

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("历史对话查看", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn {
            items(groupedConversations) { conversation ->
                var expanded by remember { mutableStateOf(false) }
                val firstTimestamp = conversation.firstOrNull()?.timestamp ?: 0L
                val title = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(firstTimestamp)) + " (${conversation.size} 条)"

                Card(modifier = Modifier.fillMaxWidth().padding(4.dp).animateContentSize().clickable { expanded = !expanded }) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(title, style = MaterialTheme.typography.titleMedium)
                        if (expanded) {
                            conversation.forEach { msg ->
                                MessageBubble(Message(msg.role, msg.content), msg.timestamp)
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            coroutineScope.launch {
                db.messageDao().deleteAll()
                messageList = emptyList()
            }
        }) {
            Text("清空历史")
        }
    }
}

@Composable
fun ApiSettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var apiKey by remember { mutableStateOf(getApiKey(context)) }
    var savedMessage by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("大模型设置", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("输入 DeepSeek API Key") },
            modifier = Modifier.fillMaxWidth(),
            isError = apiKey.isEmpty() && savedMessage.isEmpty(), // 错误提示
            trailingIcon = { if (apiKey.isNotEmpty()) Icon(Icons.Filled.Check, contentDescription = "有效") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            saveApiKey(context, apiKey)
            savedMessage = "API Key 已保存"
        }) {
            Text("保存")
        }
        if (savedMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(savedMessage, color = MaterialTheme.colorScheme.primary)
        }
    }
}

private fun saveApiKey(context: Context, key: String) {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    prefs.edit().putString("api_key", key).apply()
}

private fun getApiKey(context: Context): String {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    return prefs.getString("api_key", "") ?: ""
}

// 更新 ChatScreen
@Composable
fun ChatScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var inputText by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<Message>() }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Bottom
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            reverseLayout = true
        ) {
            items(messages.reversed()) { msg ->
                MessageBubble(msg)
            }
            if (isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                label = { Text("输入消息", color = Color.Gray) }
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = {
                if (inputText.isNotEmpty() && !isLoading) {
                    val userMsg = Message("user", inputText)
                    messages.add(userMsg)
                    inputText = ""
                    isLoading = true

                    coroutineScope.launch {
                        try {
                            val apiKey = getApiKey(context)
                            if (apiKey.isEmpty()) {
                                messages.add(Message("system", "错误: 请先设置 API Key"))
                                return@launch
                            }

                            val response = withContext(Dispatchers.IO) {
                                val requestMessages = messages.toMutableList()
                                if (requestMessages.isEmpty() || requestMessages.first().role != "system") {
                                    requestMessages.add(0, Message("system", "You are a helpful assistant."))
                                }
                                RetrofitInstance.api.getChatCompletion(
                                    "Bearer $apiKey",
                                    ChatRequest(model = "deepseek-chat", messages = requestMessages)
                                )
                            }
                            val aiReply = response.choices.firstOrNull()?.message?.content ?: "无回复"
                            messages.add(Message("assistant", aiReply))
                            val db = AppDatabase.getDatabase(context)
                            db.messageDao().insert(StoredMessage(role = userMsg.role, content = userMsg.content, timestamp = System.currentTimeMillis()))
                            db.messageDao().insert(StoredMessage(role = "assistant", content = aiReply, timestamp = System.currentTimeMillis()))
                        } catch (e: HttpException) {
                            Log.e("ChatScreen", "HTTP Error: ${e.code()} - ${e.message()}")
                            messages.add(Message("system", "HTTP 错误: ${e.message()}"))
                        } catch (e: Exception) {
                            Log.e("ChatScreen", "General Error: ${e.message}", e)
                            messages.add(Message("system", "错误: ${e.message}"))
                        } finally {
                            isLoading = false
                        }
                    }
                }
            }) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "发送")
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    NoteTheme {
        Greeting("Android")
    }
}

@Composable
fun ApiKeyTestScreen(modifier: Modifier = Modifier) {
    var apiKey by remember { mutableStateOf("") }
    var testResult by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = modifier.padding(16.dp)) {
        Text("测试 DeepSeek API Key")
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("输入 API Key") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            coroutineScope.launch {
                testResult = testApiKey(apiKey)
            }
        }) {
            Text("测试")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(testResult)
    }
}

suspend fun testApiKey(key: String): String {
    return try {
        val response = RetrofitInstance.api.getChatCompletion(
            "Bearer $key",
            ChatRequest(
                model = "deepseek-chat",
                messages = listOf(
                    Message("system", "You are a helpful assistant."),
                    Message("user", "Hello!")
                )
            )
        )
        if (response.choices.isNotEmpty()) {
            "API Key 有效！回复: ${response.choices[0].message.content}"
        } else {
            "API Key 有效，但无回复"
        }
    } catch (e: HttpException) {
        "错误: ${e.code()} - ${e.message()} (可能是 Key 无效或权限问题)"
    } catch (e: Exception) {
        "错误: ${e.message} (网络或连接问题)"
    }
}