# AI 对话 App 项目规划文档

## 项目概述
这是一个 Android AI 对话应用，用户进入 App 后通过输入框与大模型进行交互，获取回答，并将对话记录存储在本地。

## 需求调研
### 用户使用场景
用户打开 App 后，进入主界面，看到输入框和可能的对话历史列表。用户在输入框中输入问题或内容，App 调用大模型 API 获取回答，并显示在界面上。同时，将对话记录保存到本地，以便用户随时回顾历史对话。适用于日常咨询、学习辅助等场景。

### 核心功能
1. **用户输入界面**：提供输入框和发送按钮，支持用户输入文本。
2. **调用大模型 API**：接收用户输入，发送到指定 API（如 OpenAI），获取回答。
3. **显示回答**：在界面上实时显示 AI 的回答，支持对话式展示。
4. **本地存储对话**：使用本地数据库存储所有对话记录，包括用户输入和 AI 回答。
5. **查看历史对话**（可选扩展）：提供界面查看和搜索历史记录。

### 技术/呈现形式
- **技术栈**：Android App，使用 Kotlin 语言开发。UI 采用 Jetpack Compose（现代 Android UI 框架，易于构建响应式界面）。数据存储使用 Room 数据库（Android 官方推荐的持久化库）。API 调用使用 Retrofit（HTTP 客户端库）。
- **理由**：Kotlin 是 Android 官方推荐语言；Compose 简化 UI 开发；Room 提供可靠的本地存储；Retrofit 便于 API 交互。

## 功能清单
基于需求扩展的完整功能模块，按优先级标注（高、中、低）：
- **高优先级**：
  - 用户输入和发送功能。
  - API 调用和回答显示。
  - 本地对话存储。
- **中优先级**：
  - 历史对话查看界面。
  - 基本错误处理（如网络失败）。
- **低优先级**：
  - 对话搜索功能。
  - UI 主题自定义。
  - 多语言支持。

## 结构设计
文件/模块划分逻辑：
- **app/src/main**：核心源代码。
  - **java/com/example/note**：Kotlin 代码。
    - MainActivity.kt：主活动，处理 UI 和逻辑。
    - ApiService.kt：API 接口定义。
    - Database.kt：Room 数据库配置。
    - ChatRepository.kt：数据仓库，处理 API 和数据库交互。
  - **res**：资源文件。
    - layout/：传统 XML 布局（如果需要）。
    - composables/：Compose UI 组件（推荐）。
- **其他**：build.gradle.kts（依赖管理）、AndroidManifest.xml（应用配置）。

## 技术方案
- **UI 框架**：Jetpack Compose – 理由：声明式 UI，易于构建动态界面，支持实时更新对话。
- **API 调用**：Retrofit + OkHttp – 理由：高效处理 HTTP 请求，支持异步操作。
- **本地存储**：Room – 理由：集成 SQLite，提供类型安全查询，支持 LiveData/Flow 观察变化。
- **依赖注入**：Hilt（可选） – 理由：简化组件依赖管理。
- **大模型 API**：假设使用 OpenAI API（需用户提供 API Key）；可扩展支持其他 API。
- **API 测试**：添加 ApiKeyTestScreen 到 MainActivity.kt，支持验证 DeepSeek API Key 有效性。
- **App 图标**：优化为 AI 主题，背景蓝色，前景聊天泡泡形状（修改 ic_launcher_background.xml 和 ic_launcher_foreground.xml）。

## 进度跟踪表
| 模块名称          | 状态     | 备注 |
|-------------------|----------|------|
| 用户输入界面      | 已完成   | 气泡更圆润，输入提示灰色 |
| API 调用          | 已完成   | 使用 Retrofit 整合 DeepSeek |
| 显示回答          | 已完成   | 在聊天界面显示真实回复 |
| 本地存储对话      | 已完成   | 使用 Room 存储消息，支持日志查看 |
| 历史对话查看      | 已完成   | 按会话分组，每个会话可展开，从新到旧排列 |

## 问题记录
- **问题**：Gradle 依赖解析失败 - Failed to resolve androidx.room 库。
- **原因**：依赖未指定版本或未使用版本目录。
- **解决方案**：在 libs.versions.toml 添加 Room 版本；在 build.gradle.kts 使用 alias(libs.room...) 和 ksp for compiler。
- **问题**：编译警告 - String.capitalize() 弃用 和 Icons.Filled.Send 弃用；发送消息后 App 闪退。
- **原因**：Kotlin 版本更新导致 API 弃用；闪退可能由于缺少互联网权限或 API 调用异常未处理。
- **解决方案**：更新 MainActivity.kt 使用 replaceFirstChar 和 AutoMirrored.Send；添加 Log.e 日志；在 AndroidManifest.xml 添加 <uses-permission android:name="android.permission.INTERNET" />。
- **问题**：API 调用超时 - failed to connect after 10000ms。
- **原因**：网络不稳定、地区限制或默认超时太短。
- **解决方案**：在 ApiService.kt 添加 OkHttpClient 配置，延长超时到 30s 并启用重试；建议使用 VPN。
- **问题**：聊天界面 API 调用返回 HTTP 400 (Bad Request)。
- **原因**：请求缺少 system message 或完整上下文，导致格式无效。
- **解决方案**：在 MainActivity.kt 的 ChatScreen 中添加默认 system 提示，并发送完整 messages 列表。
- **问题**：Script compilation error - Unresolved reference: ksp in build.gradle.kts。
- **原因**：KSP 插件未在 libs.versions.toml 中定义。
- **解决方案**：在 libs.versions.toml 添加 [plugins] ksp 定义，并指定版本。
- **问题**：重复出现 Unresolved reference: ksp。
- **原因**：libs.versions.toml 更新未生效或 Gradle 缓存问题。
- **解决方案**：重新定义 KSP 在 libs.versions.toml，并运行 ./gradlew clean 清除缓存，然后重新同步。
- **问题**：Plugin not found for KSP version '2.0.21-1.0.24'。
- **原因**：无效的 KSP 版本（未发布）。
- **解决方案**：在 libs.versions.toml 将 kotlin 设为 "2.0.0"，ksp 设为 "2.0.0-1.0.21"；重新同步 Gradle。
- **问题**：NotesScreen 编译错误 - type mismatch, destructuring, unresolved reference.
- **原因**：groupBy 键类型为 Long 而非 Int；destructuring 不匹配 Map.Entry；Date 构造函数歧义；composable 调用上下文错误。
- **解决方案**：明确键为 Long，使用 grouped.keys.toList() 和 grouped[day]；指定 Date(Long)；确保所有 Text 在 composable 块内。
- **问题**：Overload resolution ambiguity for Icon；Unresolved reference 'Check'；Argument type mismatch for align。
- **原因**：trailingIcon Icon 调用歧义；Check 图标未正确导入；align 用于错误上下文。
- **解决方案**：使用 Icons.Filled.Check 并添加导入；使用 Box 居中 ProgressIndicator。
