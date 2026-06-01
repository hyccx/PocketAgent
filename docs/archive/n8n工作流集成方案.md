# n8n 工作流集成方案 - 提升开发效率

## 📋 方案概述

**n8n** 是一个开源的工作流自动化工具，类似于 Zapier，可以通过可视化界面连接各种服务和 API。本方案将 n8n 集成到 Cobrain 项目中，实现自动化工作流，提升开发效率和用户体验。

---

## 🎯 应用场景

### 场景一：Android 应用与 n8n 集成（推荐）⭐

#### 1. **Webhook 触发自动化工作流**
- **场景**：Android 应用通过 Webhook 触发 n8n 工作流
- **应用**：
  - 用户发送消息 → 触发 n8n → 自动调用多个 API（天气、翻译、新闻等）→ 返回综合结果
  - OCR 识别文本 → 触发 n8n → 自动翻译/总结/保存到 Notion → 返回处理结果
  - 图片识别 → 触发 n8n → 自动调用图像识别 API → 生成描述 → 返回结果

#### 2. **n8n 作为中间层，连接多个服务**
- **优势**：
  - 无需在 Android 应用中集成多个第三方 API
  - 统一管理 API 密钥和配置
  - 灵活调整工作流逻辑，无需更新 App
  - 降低 Android 应用复杂度

#### 3. **自动化数据处理**
- **场景**：
  - 对话记录自动同步到云端（Google Sheets、Notion、数据库）
  - 笔记自动备份和同步
  - 用户行为数据自动分析和报告

### 场景二：开发流程自动化（推荐）⭐

#### 1. **CI/CD 自动化**
- **工作流**：
  - Git Push → n8n 触发 → 自动构建 APK → 自动测试 → 自动部署到测试环境
  - 代码提交 → n8n 触发 → 自动生成更新日志 → 发送到 Slack/飞书

#### 2. **自动化测试和报告**
- **工作流**：
  - 定时任务 → n8n 触发 → 运行自动化测试 → 生成测试报告 → 发送邮件/通知

#### 3. **数据备份和同步**
- **工作流**：
  - 定时任务 → n8n 触发 → 备份数据库 → 上传到云存储 → 发送备份确认

### 场景三：Cobrain 项目增强功能

#### 1. **多服务联动**
- **场景**：用户查询天气 → n8n 工作流 → 调用天气 API + 穿衣建议 API + 日程 API → 返回综合建议
- **优势**：一次请求，多个服务协同工作

#### 2. **智能通知和提醒**
- **场景**：
  - 检测到用户打开外卖 APP → n8n 触发 → 查询用户常点餐厅优惠 → 返回个性化提示
  - 检测到低电量 → n8n 触发 → 查询用户当前位置 → 查找附近充电桩 → 返回建议

#### 3. **数据分析和学习**
- **场景**：
  - 用户行为数据 → n8n 触发 → 数据分析 → 生成用户画像 → 优化自动唤醒策略

---

## 🏗️ 技术架构设计

### 架构图

```
┌─────────────────────────────────────────────────────────────┐
│  Android 应用层（Cobrain）                                  │
│  ├─ FloatingBallService（悬浮球服务）                        │
│  ├─ AI 对话模块                                             │
│  ├─ OCR 识别模块                                            │
│  └─ 场景感知模块                                             │
├─────────────────────────────────────────────────────────────┤
│  n8n 工作流层（中间层）                                      │
│  ├─ Webhook 接收节点（接收 Android 请求）                    │
│  ├─ HTTP Request 节点（调用第三方 API）                      │
│  ├─ 数据处理节点（数据转换、过滤、合并）                      │
│  ├─ 条件判断节点（智能路由）                                 │
│  └─ Webhook 响应节点（返回结果给 Android）                   │
├─────────────────────────────────────────────────────────────┤
│  第三方服务层                                                │
│  ├─ 大模型 API（DeepSeek、GPT-4o）                           │
│  ├─ 天气 API（OpenWeatherMap、和风天气）                     │
│  ├─ 翻译 API（Google Translate、百度翻译）                   │
│  ├─ 地图 API（高德地图、百度地图）                            │
│  ├─ 通知服务（Slack、飞书、邮件）                            │
│  └─ 数据存储（Notion、Google Sheets、数据库）                │
└─────────────────────────────────────────────────────────────┘
```

### 数据流示例

**场景：用户查询"今天天气怎么样"**

```
1. Android 应用
   └─> 发送 Webhook 请求到 n8n
       POST /webhook/weather-query
       {
         "user_id": "xxx",
         "query": "今天天气怎么样",
         "location": "北京市"
       }

2. n8n 工作流
   ├─> Webhook 接收节点（接收请求）
   ├─> HTTP Request 节点（调用天气 API）
   │   └─> GET https://api.openweathermap.org/data/2.5/weather?q=北京
   ├─> HTTP Request 节点（调用大模型 API，生成个性化建议）
   │   └─> POST https://api.deepseek.com/v1/chat/completions
   ├─> 数据处理节点（合并结果）
   └─> Webhook 响应节点（返回结果）
       {
         "weather": "晴天，25°C",
         "suggestion": "今天天气不错，适合出门，记得防晒哦～"
       }

3. Android 应用
   └─> 接收结果，显示在悬浮窗中
```

---

## 💻 实施计划

### 阶段一：基础集成（1-2周）

#### 1. **n8n 部署**
- **选项 A**：本地部署（Docker）
  ```bash
  docker run -it --rm \
    --name n8n \
    -p 5678:5678 \
    -v ~/.n8n:/home/node/.n8n \
    n8nio/n8n
  ```
- **选项 B**：云服务部署（n8n.cloud、VPS）
- **选项 C**：使用 n8n 官方云服务（付费）

#### 2. **Android 应用集成 Webhook**
- **创建 WebhookService.kt**
  ```kotlin
  class WebhookService {
      private val retrofit = Retrofit.Builder()
          .baseUrl("https://your-n8n-instance.com/")
          .addConverterFactory(GsonConverterFactory.create())
          .build()
      
      suspend fun triggerWorkflow(
          workflowId: String,
          data: Map<String, Any>
      ): WebhookResponse {
          // 发送 Webhook 请求到 n8n
      }
  }
  ```

#### 3. **创建第一个 n8n 工作流**
- **工作流名称**：天气查询增强
- **触发方式**：Webhook
- **功能**：接收 Android 请求 → 调用天气 API → 调用大模型生成建议 → 返回结果

### 阶段二：核心功能扩展（2-3周）

#### 1. **多场景工作流**
- ✅ **OCR 文本处理工作流**
  - 接收 OCR 识别文本
  - 自动翻译（如果检测到英文）
  - 自动总结（如果文本较长）
  - 保存到 Notion/Google Sheets
  - 返回处理结果

- ✅ **图片识别增强工作流**
  - 接收图片 Base64
  - 调用图像识别 API
  - 生成详细描述
  - 调用大模型生成建议
  - 返回结果

- ✅ **对话记录同步工作流**
  - 定时任务（每小时）
  - 从 Android 应用获取对话记录
  - 同步到云端数据库/Notion
  - 发送同步确认

#### 2. **自动化通知工作流**
- ✅ **低电量智能提醒**
  - 接收低电量事件
  - 查询用户位置
  - 查找附近充电桩
  - 生成个性化建议
  - 返回结果

- ✅ **APP 打开智能提示**
  - 接收 APP 打开事件
  - 查询相关优惠/信息
  - 生成个性化提示
  - 返回结果

### 阶段三：高级功能（2-3周）

#### 1. **数据分析和学习**
- ✅ **用户行为分析工作流**
  - 定时任务（每天）
  - 分析用户操作数据
  - 生成用户画像
  - 优化自动唤醒策略
  - 更新用户配置

#### 2. **多服务联动**
- ✅ **综合查询工作流**
  - 接收用户查询
  - 并行调用多个 API（天气、新闻、日程）
  - 合并结果
  - 调用大模型生成综合建议
  - 返回结果

#### 3. **开发流程自动化**
- ✅ **CI/CD 工作流**
  - Git Webhook 触发
  - 自动构建 APK
  - 自动测试
  - 自动部署
  - 发送通知

---

## 🔧 技术实现细节

### 1. Android 应用集成

#### 创建 WebhookService.kt

```kotlin
package com.example.note.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface N8nWebhookService {
    @POST("webhook/{workflowId}")
    suspend fun triggerWorkflow(
        @Path("workflowId") workflowId: String,
        @Body data: WebhookRequest
    ): WebhookResponse
}

data class WebhookRequest(
    val userId: String? = null,
    val query: String? = null,
    val location: String? = null,
    val imageBase64: String? = null,
    val ocrText: String? = null,
    val appPackage: String? = null,
    val eventType: String, // "weather_query", "ocr_process", "image_recognize", etc.
    val metadata: Map<String, Any>? = null
)

data class WebhookResponse(
    val success: Boolean,
    val data: Map<String, Any>? = null,
    val message: String? = null,
    val error: String? = null
)

object N8nWebhookInstance {
    private const val BASE_URL = "https://your-n8n-instance.com/" // 替换为你的 n8n 地址
    
    val service: N8nWebhookService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(N8nWebhookService::class.java)
    }
}
```

#### 在 FloatingBallService.kt 中集成

```kotlin
// 在 FloatingBallService.kt 中添加
import com.example.note.data.N8nWebhookInstance
import com.example.note.data.WebhookRequest

class FloatingBallService : AccessibilityService() {
    // ... 现有代码 ...
    
    // 触发 n8n 工作流的示例方法
    private suspend fun triggerN8nWorkflow(
        workflowId: String,
        eventType: String,
        data: Map<String, Any> = emptyMap()
    ): WebhookResponse? {
        return try {
            val request = WebhookRequest(
                userId = getUserId(), // 获取用户ID
                eventType = eventType,
                metadata = data
            )
            N8nWebhookInstance.service.triggerWorkflow(workflowId, request)
        } catch (e: Exception) {
            Log.e("FloatingBall", "触发 n8n 工作流失败: ${e.message}", e)
            null
        }
    }
    
    // 示例：天气查询增强
    private fun queryWeatherEnhanced(location: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val response = triggerN8nWorkflow(
                workflowId = "weather-query-enhanced",
                eventType = "weather_query",
                data = mapOf("location" to location)
            )
            
            withContext(Dispatchers.Main) {
                if (response?.success == true) {
                    val suggestion = response.data?.get("suggestion") as? String
                    showDialogWithBubbles(suggestion ?: "查询失败")
                }
            }
        }
    }
    
    // 示例：OCR 文本处理增强
    private fun processOcrTextEnhanced(text: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val response = triggerN8nWorkflow(
                workflowId = "ocr-process-enhanced",
                eventType = "ocr_process",
                data = mapOf("text" to text)
            )
            
            withContext(Dispatchers.Main) {
                if (response?.success == true) {
                    val translated = response.data?.get("translated") as? String
                    val summary = response.data?.get("summary") as? String
                    // 显示处理结果
                }
            }
        }
    }
}
```

### 2. n8n 工作流配置示例

#### 工作流 1：天气查询增强

**节点配置**：

1. **Webhook 节点**（接收 Android 请求）
   - Method: POST
   - Path: `/webhook/weather-query-enhanced`
   - Response Mode: Respond to Webhook

2. **HTTP Request 节点**（调用天气 API）
   - Method: GET
   - URL: `https://api.openweathermap.org/data/2.5/weather`
   - Query Parameters:
     - `q`: `{{ $json.location }}`
     - `appid`: `YOUR_API_KEY`
     - `units`: `metric`
     - `lang`: `zh_cn`

3. **Code 节点**（数据处理）
   ```javascript
   const weather = $input.item.json;
   return {
     temperature: weather.main.temp,
     description: weather.weather[0].description,
     humidity: weather.main.humidity,
     windSpeed: weather.wind.speed
   };
   ```

4. **HTTP Request 节点**（调用大模型生成建议）
   - Method: POST
   - URL: `https://api.deepseek.com/v1/chat/completions`
   - Headers:
     - `Authorization`: `Bearer YOUR_API_KEY`
     - `Content-Type`: `application/json`
   - Body:
     ```json
     {
       "model": "deepseek-chat",
       "messages": [
         {
           "role": "system",
           "content": "你是一个贴心的天气助手，用聊天的方式给出天气建议。"
         },
         {
           "role": "user",
           "content": "今天天气：{{ $json.description }}，温度：{{ $json.temperature }}°C，湿度：{{ $json.humidity }}%，风速：{{ $json.windSpeed }}m/s。请用聊天的方式给出建议。"
         }
       ]
     }
     ```

5. **Code 节点**（格式化响应）
   ```javascript
   const weather = $('HTTP Request').item.json;
   const aiResponse = $('HTTP Request 2').item.json;
   
   return {
     success: true,
     data: {
       weather: `${weather.description}，${weather.temperature}°C`,
       suggestion: aiResponse.choices[0].message.content
     }
   };
   ```

6. **Respond to Webhook 节点**（返回结果）
   - Response Code: 200
   - Response Body: `{{ $json }}`

#### 工作流 2：OCR 文本处理增强

**节点配置**：

1. **Webhook 节点**（接收 OCR 文本）
   - Path: `/webhook/ocr-process-enhanced`

2. **IF 节点**（判断是否为英文）
   - Condition: `{{ $json.ocrText }}` contains English characters
   - 使用正则表达式：`/^[a-zA-Z\s]+$/`

3. **HTTP Request 节点**（翻译 API - 如果是英文）
   - Method: POST
   - URL: `https://api.translate.com/v1/translate`
   - Body: `{ "text": "{{ $json.ocrText }}", "target": "zh" }`

4. **HTTP Request 节点**（调用大模型总结 - 如果文本较长）
   - Condition: `{{ $json.ocrText.length }} > 200`
   - 调用 DeepSeek API 生成总结

5. **HTTP Request 节点**（保存到 Notion）
   - Method: POST
   - URL: `https://api.notion.com/v1/pages`
   - Headers:
     - `Authorization`: `Bearer YOUR_NOTION_TOKEN`
     - `Notion-Version`: `2022-06-28`
   - Body: 创建页面，保存 OCR 文本和处理结果

6. **Respond to Webhook 节点**（返回结果）

### 3. 配置管理

#### 在 Android 应用中添加 n8n 配置

```kotlin
// 在 SharedPreferences 中存储 n8n 配置
object N8nConfig {
    private const val PREFS_NAME = "n8n_config"
    private const val KEY_BASE_URL = "n8n_base_url"
    private const val KEY_ENABLED = "n8n_enabled"
    
    fun getBaseUrl(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_BASE_URL, "") ?: ""
    }
    
    fun setBaseUrl(context: Context, url: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_BASE_URL, url).apply()
    }
    
    fun isEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ENABLED, false)
    }
    
    fun setEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }
}
```

---

## 📊 优势分析

### 1. **开发效率提升**
- ✅ **无需在 Android 应用中集成多个 API**：统一通过 n8n 管理
- ✅ **灵活调整逻辑**：修改 n8n 工作流即可，无需更新 App
- ✅ **可视化配置**：非技术人员也能调整工作流
- ✅ **降低代码复杂度**：Android 应用只需调用 Webhook

### 2. **功能增强**
- ✅ **多服务联动**：一次请求，多个服务协同工作
- ✅ **智能路由**：根据条件自动选择不同的处理流程
- ✅ **数据持久化**：自动保存到多个数据源
- ✅ **自动化处理**：定时任务、事件触发等

### 3. **维护成本降低**
- ✅ **集中管理**：API 密钥和配置集中在 n8n
- ✅ **版本控制**：n8n 工作流可以导出/导入，支持版本管理
- ✅ **监控和日志**：n8n 提供完整的工作流执行日志
- ✅ **错误处理**：n8n 提供错误处理和重试机制

---

## ⚠️ 注意事项

### 1. **安全性**
- ✅ **使用 HTTPS**：确保 Webhook 通信加密
- ✅ **API 密钥管理**：在 n8n 中安全存储 API 密钥
- ✅ **访问控制**：限制 n8n 实例的访问权限
- ✅ **数据加密**：敏感数据加密传输和存储

### 2. **性能**
- ✅ **异步处理**：Android 应用使用协程异步调用
- ✅ **超时设置**：设置合理的请求超时时间
- ✅ **错误处理**：完善的错误处理和降级方案
- ✅ **缓存机制**：对频繁请求的结果进行缓存

### 3. **成本**
- ✅ **n8n 部署成本**：本地部署免费，云服务需要费用
- ✅ **API 调用成本**：第三方 API 可能有调用限制和费用
- ✅ **服务器资源**：n8n 需要一定的服务器资源

---

## 🎯 实施建议

### 推荐方案：**分阶段实施**

#### 第一阶段：基础集成（1-2周）
1. ✅ 部署 n8n（本地或云服务）
2. ✅ 创建第一个工作流（天气查询增强）
3. ✅ Android 应用集成 Webhook 调用
4. ✅ 测试和优化

#### 第二阶段：功能扩展（2-3周）
1. ✅ 创建多个工作流（OCR 处理、图片识别等）
2. ✅ 实现自动化通知
3. ✅ 数据同步工作流
4. ✅ 优化和测试

#### 第三阶段：高级功能（2-3周）
1. ✅ 多服务联动
2. ✅ 数据分析和学习
3. ✅ 开发流程自动化
4. ✅ 性能优化

---

## 📝 总结

**n8n 工作流集成方案**可以显著提升开发效率和用户体验：

1. ✅ **降低 Android 应用复杂度**：通过 n8n 统一管理多个服务
2. ✅ **灵活调整功能**：修改工作流即可，无需更新 App
3. ✅ **增强功能能力**：多服务联动、自动化处理等
4. ✅ **提升开发效率**：可视化配置、集中管理、版本控制

**建议**：先从简单的天气查询增强工作流开始，逐步扩展到更多场景。

---

**文档生成时间**：2025年1月  
**方案版本**：v1.0

