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
import androidx.compose.ui.unit.dp
import com.example.note.ui.theme.NoteTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ChatBubble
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
import com.example.note.data.Message
import retrofit2.HttpException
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.rememberScrollState
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.rememberCoroutineScope
import android.util.Log
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import android.content.ComponentName
import android.content.Context.ACCESSIBILITY_SERVICE
import android.provider.Settings
import android.content.Intent
import android.view.accessibility.AccessibilityManager
import android.accessibilityservice.AccessibilityServiceInfo
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        setContent {
            NoteTheme {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
                val navController = rememberNavController()
    var showMenu by remember { mutableStateOf(false) }
    var menuButtonOffset by remember { mutableStateOf(IntOffset(0, 0)) }
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route ?: "conversation"
    
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        when (currentRoute) {
                            "conversation" -> "对话历史"
                            "api" -> "设置"
                            else -> "对话历史"
                        },
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = { showMenu = !showMenu },
                        modifier = Modifier.onGloballyPositioned { coordinates ->
                            menuButtonOffset = IntOffset(
                                coordinates.positionInRoot().x.toInt(),
                                coordinates.positionInRoot().y.toInt()
                            )
                        }
                    ) {
                        Icon(
                            Icons.Default.Menu, 
                            contentDescription = "打开菜单",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
                ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            NavigationHost(
                navController = navController,
                modifier = Modifier.padding(innerPadding)
            )
            
            // 弹出菜单
            if (showMenu) {
                Popup(
                    offset = menuButtonOffset,
                    onDismissRequest = { showMenu = false },
                    properties = PopupProperties(
                        focusable = true,
                        dismissOnBackPress = true,
                        dismissOnClickOutside = true
                    )
                ) {
                    MenuContent(
                        currentScreen = currentRoute,
                        onScreenSelected = { screen ->
                            navController.navigate(screen) {
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                            showMenu = false
                        },
                        onDismiss = { showMenu = false }
                    )
                }
            }
        }
    }
}

@Composable
fun MenuContent(
    currentScreen: String,
    onScreenSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    val screenHeight = configuration.screenHeightDp.dp
    val menuWidth = screenWidth * 0.375f // 屏幕宽度的3/8（从1/4扩大50%）
    val menuHeight = screenHeight * 0.375f // 屏幕高度的3/8（从1/4扩大50%）
    val cornerRadius = 16.dp
    
    Card(
        modifier = Modifier
            .width(menuWidth)
            .height(menuHeight),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clickable { onDismiss() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "菜单",
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(bottom = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )
            
            // 对话历史入口
            NavigationDrawerItem(
                icon = { 
                    Icon(
                        Icons.Default.ChatBubble, 
                        contentDescription = null,
                        tint = if (currentScreen == "conversation") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    ) 
                },
                label = { 
                    Text(
                        "对话历史",
                        color = if (currentScreen == "conversation") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    ) 
                },
                selected = currentScreen == "conversation",
                onClick = { onScreenSelected("conversation") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // 设置入口
            NavigationDrawerItem(
                icon = { 
                    Icon(
                        Icons.Default.Settings, 
                        contentDescription = null,
                        tint = if (currentScreen == "api") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    ) 
                },
                label = { 
                    Text(
                        "设置",
                        color = if (currentScreen == "api") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    ) 
                },
                selected = currentScreen == "api",
                onClick = { onScreenSelected("api") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@Composable
fun NavigationHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = "conversation",
        modifier = modifier
    ) {
        composable("conversation") { 
            ConversationHistoryScreen(modifier)
        }
        composable("api") { 
            ApiSettingsScreen(modifier)
        }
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

// 对话历史界面
@Composable
fun ConversationHistoryScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }
    var messageList by remember { mutableStateOf(listOf<StoredMessage>()) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    
    // 根据是否搜索来决定加载数据
    LaunchedEffect(searchQuery) {
        if (searchQuery.isBlank()) {
            isSearching = false
        db.messageDao().getAllMessages().collectLatest { messages ->
                messageList = messages.sortedByDescending { it.timestamp }
            }
        } else {
            isSearching = true
            db.messageDao().searchMessages(searchQuery).collectLatest { messages ->
                messageList = messages.sortedByDescending { it.timestamp }
            }
        }
    }

    // 分组函数：按 conversationId 分组
    val groupedConversations = messageList
        .groupBy { it.conversationId }
        .values
        .map { it.sortedBy { msg -> msg.timestamp } } // 每个会话内按时间排序
        .sortedByDescending { it.firstOrNull()?.timestamp ?: 0L } // 按会话最新消息时间排序，从新到旧

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            "对话历史", 
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        // 搜索框
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("搜索对话内容") },
            leadingIcon = { 
                Icon(
                    Icons.Default.Search, 
                    contentDescription = "搜索",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                ) 
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            Icons.Default.Clear, 
                            contentDescription = "清除",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        if (isSearching && searchQuery.isNotEmpty()) {
            Text(
                "搜索结果: ${messageList.size} 条",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(groupedConversations) { conversation ->
                var expanded by remember { mutableStateOf(false) }
                val firstTimestamp = conversation.firstOrNull()?.timestamp ?: 0L
                val conversationId = conversation.firstOrNull()?.conversationId ?: 0L
                val title = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(firstTimestamp)) + " (${conversation.size} 条)"

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                title,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { expanded = !expanded }
                            )
                            // 删除按钮
                            IconButton(
                                onClick = {
                                    coroutineScope.launch {
                                        if (conversationId != 0L) {
                                            // 按会话ID删除
                                            db.messageDao().deleteByConversationId(conversationId)
                                        } else {
                                            // 如果没有conversationId，删除该会话中的所有消息
                                            conversation.forEach { msg ->
                                                db.messageDao().deleteMessage(msg.id)
                                            }
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "删除会话",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        if (expanded) {
                            Spacer(modifier = Modifier.height(8.dp))
                            conversation.forEach { msg ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                MessageBubble(Message(msg.role, msg.content), msg.timestamp)
                                    // 删除单条消息按钮
                                    IconButton(
                                        onClick = {
                                            coroutineScope.launch {
                                                db.messageDao().deleteMessage(msg.id)
                                            }
                                        },
                                        modifier = Modifier.padding(start = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "删除消息",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = {
            coroutineScope.launch {
                db.messageDao().deleteAll()
                messageList = emptyList()
                    searchQuery = ""
            }
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = Color.White
            )
        ) {
            Text("清空历史")
        }
    }
}

@Composable
fun ApiSettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var apiKey by remember { mutableStateOf(getApiKey(context)) }
    var savedMessage by remember { mutableStateOf("") }
    var balanceInfo by remember { mutableStateOf("") }
    var isLoadingBalance by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    
    // 权限状态（初始化为false，在LaunchedEffect中更新）
    var isAccessibilityEnabled by remember { mutableStateOf(false) }
    var isOverlayGranted by remember { mutableStateOf(false) }
    
    // 当页面显示时，检查权限状态
    LaunchedEffect(Unit) {
        withContext(Dispatchers.Main) {
            isAccessibilityEnabled = isAccessibilityServiceEnabled(context)
            isOverlayGranted = isOverlayPermissionGranted(context)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            "设置", 
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        // 权限设置区域
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "权限设置",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                // 无障碍服务开关
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            openAccessibilitySettings(context)
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "无障碍服务",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (isAccessibilityEnabled) "已启用" else "未启用",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isAccessibilityEnabled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    Switch(
                        checked = isAccessibilityEnabled,
                        onCheckedChange = {
                            openAccessibilitySettings(context)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
                
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    thickness = 0.5.dp
                )
                
                // 悬浮窗权限开关
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            openOverlayPermissionSettings(context)
                        },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "悬浮窗权限",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            if (isOverlayGranted) "已授予" else "未授予",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isOverlayGranted) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    Switch(
                        checked = isOverlayGranted,
                        onCheckedChange = {
                            openOverlayPermissionSettings(context)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // 大模型设置区域
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "大模型设置",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("输入 DeepSeek API Key") },
            modifier = Modifier.fillMaxWidth(),
            isError = apiKey.isEmpty() && savedMessage.isEmpty(),
            trailingIcon = { 
                if (apiKey.isNotEmpty()) {
                    Icon(
                        Icons.Filled.Check, 
                        contentDescription = "有效",
                        tint = MaterialTheme.colorScheme.primary
                    ) 
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
            saveApiKey(context, apiKey)
            savedMessage = "API Key 已保存"
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                )
            ) {
            Text("保存")
            }
            Button(
                onClick = {
                    if (apiKey.isEmpty()) {
                        balanceInfo = "请先输入并保存 API Key"
                        return@Button
                    }
                    isLoadingBalance = true
                    balanceInfo = ""
                    coroutineScope.launch {
                        try {
                            val response = withContext(Dispatchers.IO) {
                                RetrofitInstance.api.getBalance("Bearer $apiKey")
                            }
                            val balance = response.balance ?: response.available_balance
                            val currency = response.currency ?: "USD"
                            if (balance != null) {
                                balanceInfo = "余额: $balance $currency"
                            } else {
                                balanceInfo = "余额信息: ${response.total_usage?.let { "已使用: $it $currency" } ?: "无法获取余额信息"}"
                            }
                        } catch (e: HttpException) {
                            when (e.code()) {
                                401 -> balanceInfo = "错误: API Key 无效或已过期"
                                404 -> balanceInfo = "错误: 余额查询接口不存在，可能该API不支持余额查询"
                                else -> balanceInfo = "错误: ${e.code()} - ${e.message()}"
                            }
                        } catch (e: Exception) {
                            balanceInfo = "错误: ${e.message ?: "网络连接失败"}"
                        } finally {
                            isLoadingBalance = false
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = !isLoadingBalance,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color.White,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                if (isLoadingBalance) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White
                    )
                } else {
                    Text("查看余额")
                }
            }
        }
        if (savedMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(savedMessage, color = MaterialTheme.colorScheme.primary)
        }
        if (balanceInfo.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (balanceInfo.startsWith("错误")) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Text(
                    balanceInfo,
                    modifier = Modifier.padding(16.dp),
                    color = if (balanceInfo.startsWith("错误")) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
        }
    }
}

// 检查无障碍服务是否启用
fun isAccessibilityServiceEnabled(context: Context): Boolean {
    val accessibilityManager = context.getSystemService(ACCESSIBILITY_SERVICE) as AccessibilityManager
    val enabledServices = accessibilityManager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
    val serviceName = ComponentName(context, "com.example.note.FloatingBallService")
    return enabledServices.any { it.resolveInfo.serviceInfo.name == serviceName.className }
}

// 跳转到无障碍设置页面
fun openAccessibilitySettings(context: Context) {
    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

// 检查悬浮窗权限是否授予
fun isOverlayPermissionGranted(context: Context): Boolean {
    return Settings.canDrawOverlays(context)
}

// 跳转到悬浮窗权限设置页面
fun openOverlayPermissionSettings(context: Context) {
    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
    intent.data = Uri.parse("package:${context.packageName}")
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}

private fun saveApiKey(context: Context, key: String) {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    prefs.edit().putString("api_key", key).apply()
}

private fun getApiKey(context: Context): String {
    val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    return prefs.getString("api_key", "") ?: ""
}
