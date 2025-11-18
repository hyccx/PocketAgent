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
    }
}

@Composable
fun NotesScreen(modifier: Modifier = Modifier) {
    // 占位历史对话数据（后续替换为真实数据库）
    val historyMessages = remember { mutableStateListOf("历史对话1: 用户问答", "历史对话2: AI 回复", "历史对话3: 更多...") }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        Text("笔记 - 本地存储对话", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn {
            items(historyMessages) { message ->
                Card(modifier = Modifier.fillMaxWidth().padding(4.dp)) {
                    Text(message, modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

@Composable
fun ApiSettingsScreen(modifier: Modifier = Modifier) {
    var apiKey by remember { mutableStateOf("") }
    var savedMessage by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("大模型设置", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("输入 API Key") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            // 模拟保存（后续整合真实存储）
            savedMessage = "API Key 已保存: $apiKey"
        }) {
            Text("保存")
        }
        if (savedMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(savedMessage, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun ChatScreen(modifier: Modifier = Modifier) {
    var inputText by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<String>() }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Bottom
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            reverseLayout = true // 最新消息在底部
        ) {
            items(messages.reversed()) { message ->
                Text(text = message, modifier = Modifier.padding(4.dp))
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
                label = { Text("输入消息") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = {
                if (inputText.isNotEmpty()) {
                    messages.add("用户: $inputText")
                    // 临时模拟 AI 回复
                    messages.add("AI: 收到你的消息: $inputText")
                    inputText = ""
                }
            }) {
                Text("发送")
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