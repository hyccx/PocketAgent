# [项目名称] - 项目规划

## 🎯 项目概述
[项目背景和目标]

## 📁 功能清单
| 优先级 | 模块名称 | 状态 | 开始时间 | 完成时间 |
|--------|----------|------|----------|----------|
| P0 | [核心模块1] | 未开始 | - | - |
| P0 | [核心模块2] | 未开始 | - | - |

## 🏗️ 结构设计
项目根目录/
├── 用户模块/
├── 数据模块/
├── 界面模块/
└── 工具模块/

## 🔧 技术方案
- **前端**：[技术选型]
- **后端**：[技术选型] 
- **数据库**：[技术选型]

## 📊 进度跟踪
[动态更新的进度表格]

## ❓ 问题记录
[记录遇到的问题和解决方案]

# 更新后的README.md内容

## 项目概述
这是一个 Android AI 对话应用，用户进入 App 后通过输入框与大模型进行交互，获取回答，并将对话记录存储在本地。现在新增悬浮球功能模块，支持全局悬浮交互。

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
  - 悬浮球功能（新增）：通过AccessibilityService实现可拖动悬浮球，点击弹出输入框、发送按钮和OCR按钮；OCR使用MediaProjection捕获屏幕并识别文本。
- **中优先级**：
  - 历史对话查看界面。
  - 基本错误处理（如网络失败）。
- **浮动窗口 UI 子任务**（优化合并）：
  - 子任务1: 合并浮动窗口和悬浮球 UI，仅保留唤出和识别按钮。
  - 子任务2: 实现唤出按钮弹出底部输入框 + 发送按钮（更改样式）。
  - 子任务3: 添加输入后空白点击退出机制，同时关闭输入框。
  - 子任务4: 发送后在上方显示透明对话框（背景透明，气泡透明轮廓）。
  - 子任务5: 确保当前对话仅在浮动窗口内显示。
  - 子任务6: 添加唤出/关闭按钮关闭对话框功能。
  - 子任务7: 气泡完全放弃触摸事件接收，所有触摸直接穿透到底层 App，强化 WindowManager flags（彻底不接收触摸），布局禁用所有交互属性。
  - 子任务8: 悬浮窗口新增“新建对话”按钮，点击后清空屏幕上次对话并将记录归档存储。
  - 子任务9: 对话气泡显示期间的所有消息归入同一会话，仅在“关闭”或“新建对话”时开辟新会话。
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
    - FloatingBallService.kt（新增）：AccessibilityService for 悬浮球。
    - OcrHelper.kt（新增）：OCR识别逻辑，使用ML Kit或类似库。
  - **res**：资源文件。
    - layout/：传统 XML 布局（如果需要）。
    - composables/：Compose UI 组件（推荐）。
    - floating_window.xml（新增）：悬浮窗布局。
- **其他**：build.gradle.kts（依赖管理）、AndroidManifest.xml（应用配置，新增服务声明）。

## 技术方案
- **UI 框架**：Jetpack Compose – 理由：声明式 UI，易于构建动态界面，支持实时更新对话。
- **API 调用**：Retrofit + OkHttp – 理由：高效处理 HTTP 请求，支持异步操作。
- **本地存储**：Room – 理由：集成 SQLite，提供类型安全查询，支持 LiveData/Flow 观察变化。
- **依赖注入**：Hilt（可选） – 理由：简化组件依赖管理。
- **大模型 API**：假设使用 OpenAI API（需用户提供 API Key）；可扩展支持其他 API。
- **悬浮球**：AccessibilityService + WindowManager – 理由：实现全局悬浮窗，支持拖动。
- **OCR**：Google ML Kit Text Recognition – 理由：高效的屏幕文本识别，支持Android集成。
- **屏幕捕获**：MediaProjection – 理由：获取屏幕截图权限，用于OCR输入。
- **API 测试**：添加 ApiKeyTestScreen 到 MainActivity.kt，支持验证 DeepSeek API Key 有效性。
- **App 图标**：优化为 AI 主题，背景蓝色，前景聊天泡泡形状（修改 ic_launcher_background.xml 和 ic_launcher_foreground.xml）。
- **浮动窗口优化**：纵向矩形 UI（从上往下：输入框、发送、OCR），平滑棱角（radius=16dp），关闭功能集成到悬浮球（点击切换开/关），仅保留两个按钮。
- **浮动窗口进一步优化**：水平长方形（宽>高）、无文字红色/黄色按钮（发送/OCR）、可拖动、默认贴近左侧、宽度与悬浮球等宽（120dp）。

## 进度跟踪表
| 模块名称                | 状态     | 备注 | 开始时间 | 完成时间 |
|-------------------------|----------|------|----------|----------|
| 用户输入界面            | 已完成   | 气泡更圆润，输入提示灰色 | - | - |
| API 调用                | 已完成   | 使用 Retrofit 整合 DeepSeek | - | - |
| 显示回答                | 已完成   | 在聊天界面显示真实回复 | - | - |
| 本地存储对话            | 已完成   | 使用 Room 存储消息，支持日志查看 | - | - |
| 历史对话查看            | 已完成   | 按会话分组，每个会话可展开，从新到旧排列 | - | - |
| 悬浮球服务实现          | 已完成   | 实现 AccessibilityService 和拖动悬浮球 | 2025-11-19 | 2025-11-19 |
| 浮动窗口 UI             | 已完成   | 长方形纵向（宽>高）、无文字红色/黄色按钮、可拖动、默认左侧、等宽悬浮球（已修复发送闪退） | 2025-11-20 | 2025-11-20 |
| 浮动窗口 UI - 子任务1   | 已完成   | 合并 UI，仅保留唤出和识别按钮 | - | 2025-11-20 |
| 浮动窗口 UI - 子任务2   | 已完成   | 弹出底部输入 + 发送 | - | 2025-11-20 |
| 浮动窗口 UI - 子任务3   | 已完成   | 发送后自动关闭输入框（移除空白点击） | - | 2025-11-20 |
| 浮动窗口 UI - 子任务4   | 已完成   | 显示透明对话框 | - | 2025-11-20 |
| 浮动窗口 UI - 子任务5   | 已完成   | 对话仅在窗口显示（接入大模型） | - | 2025-11-20 |
| 浮动窗口 UI - 子任务6   | 已完成   | 关闭对话框 | - | 2025-11-20 |
| 浮动窗口 UI - 子任务7   | 已完成   | 气泡触摸穿透，纯显示模式 | - | 2025-11-20 |
| 浮动窗口 UI - 子任务8   | 已完成   | “新建对话”按钮上线，支持清屏+归档 | 2025-11-20 | 2025-11-21 |
| 浮动窗口 UI - 子任务9   | 进行中   | 会话分组：气泡存在期间消息归同一会话 | 2025-11-20 | - |
| 浮动窗口 UI - 子任务9.1 | 已完成   | 对话框固定在屏幕上方 4/9 区域 | 2025-11-21 | 2025-11-21 |
| 浮动窗口 UI - 子任务9.2 | 已完成   | 滚动容器+滚动条，消息可逐条堆叠显示 | 2025-11-21 | 2025-11-21 |
| 浮动窗口 UI - 子任务9.3 | 已完成   | 会话ID持久化+关闭/新建自动归档 | 2025-11-21 | 2025-11-21 |
| 浮动窗口 UI - 子任务9.4 | 未开始   | NotesScreen 按 conversationId 分组展示 | - | - |
| 输入框体验优化 - 子任务1 | 未开始   | “唤出”时自动弹出输入法，输入框贴在输入法上方 | - | - |
| 输入框体验优化 - 子任务2 | 未开始   | 点击“发送”后自动收起输入法并关闭输入框 | - | - |
| 输入框体验优化 - 子任务3 | 未开始   | 点击“新建对话”清屏+归档并重新唤出输入框与输入法 | - | - |
| 悬浮球&滑动区 - 子任务1 | 已完成   | 悬浮球长按 500ms 后可拖动 | 2025-11-21 | 2025-11-21 |
| 悬浮球&滑动区 - 子任务2 | 已完成   | 右上固定滚动区域（100×500dp、距顶250dp） | 2025-11-21 | 2025-11-21 |
| 悬浮球&滑动区 - 子任务3 | 已完成   | 区域内滑动驱动对话滚动，去除原滚动条 | 2025-11-21 | 2025-11-21 |
| OCR 识别集成            | 未开始   | 使用 MediaProjection 和 ML Kit 捕获并识别屏幕文本 | - | - |
| API 和存储衔接          | 已完成   | 将输入/OCR 结果传递给现有 API 调用和 Room 存储 | - | - |
| 权限适配和测试          | 进行中   | 处理辅助功能、悬浮窗、屏幕捕获权限，并测试整体功能（已添加 INTERNET） | 2025-11-20 | - |
| 数据库存储维护          | 已完成   | Room 版本升级到 v3，触发安全重建，修复 schema 校验 | 2025-11-21 | 2025-11-21 |

当前项目完成度：约 82%

## 开发方案 - 浮动窗口 UI 子任务9
- **核心逻辑**：保持 `currentConversationId` 在对话浮窗开启时固定，仅在点击“新建对话”或“关闭”后重置；所有在浮窗打开期间的消息统一归档到同一会话。
- **展示区域**：对话框始终占据屏幕上方约 4/9 的高度，内部使用可滚动容器（ScrollView/RecyclerView）展示消息，默认滚动到底部。
- **滚动体验**：启用垂直滚动条，提示可继续向上查看历史；当消息超出区域时可通过滚动条拖动，保持最新消息可见。
- **数据联动**：`showDialogWithBubbles`/`updateDialog` 根据当前会话追加气泡，同步对应 `conversationId` 写入 Room；`NotesScreen` 在后续版本按 `conversationId` 分组展示。
- **状态切换**：点击“新建对话”或“关闭”即清空浮窗、归档旧消息并生成新 `conversationId`，提醒用户进入新会话。

## 开发方案 - 输入框体验优化
- **子任务1：唤出时同步弹出输入法**  
  - 目标：用户点击悬浮球的“唤出”按钮后，自动调用 `WindowManager` + `InputMethodManager` 显示输入框，并将输入框固定在输入法上方（与主 App 输入体验一致）。  
  - 关键点：确保输入框持有焦点、窗口类型允许键盘顶起，必要时使用 `TYPE_APPLICATION_OVERLAY` + `FLAG_ALT_FOCUSABLE_IM`。
- **子任务2：发送后自动收起**  
  - 目标：点击“发送”按钮成功调用 API 后，立即关闭输入框并隐藏输入法，避免遮挡对话显示。  
  - 关键点：发送成功或失败后均调用 `InputMethodManager.hideSoftInputFromWindow()`；同时复位 `isInputOpen` 状态。
- **子任务3：新建对话重新唤出**  
  - 目标：点击“新建对话”不仅清屏+归档，还应自动重新弹出输入框和输入法，方便继续输入下一段对话。  
  - 关键点：在 `startNewConversation()` 中调用 `showInputBottomSheet()` 并确保权限/窗口已就绪，避免因窗口被关闭而无法立即输入。

## 开发方案 - 悬浮球 & 滑动区域优化
- **子任务1：悬浮球拖动体验**  
  - 目标：允许悬浮球在屏幕任意位置拖动，拖拽过程平滑，松手后停留在释放位置，不影响唤出/关闭动作。  
  - 关键点：优化触摸监听，区分点击与拖动，保持 WindowManager.LayoutParams 实时更新，必要时增加边缘吸附逻辑。
- **子任务2：右上固定滚动区**  
  - 目标：在屏幕右上位置（宽约 100dp、高约 500dp、距顶部约 250dp）新增矩形区域，淡灰圆角且透明度与对话气泡一致，用于手势控制。  
  - 关键点：该区域独立于对话窗，使用单独 WindowManager 参数，确保点击穿透关闭、但可接管滑动事件。
- **子任务3：滑动驱动对话滚动**  
  - 目标：当用户在该区域垂直滑动时，映射触控位移到对话 ScrollView 的滚动；同时隐藏原滚动条，保证体验统一。  
  - 关键点：实现自定义 OnTouchListener，计算滑动距离并调用 `scrollBy`，控制滚动速度和边界。

## 问题记录
- **问题**：点击发送后运行结束（闪退）。
- **原因**：未捕获异常导致崩溃。
- **解决方案**：编辑 FloatingBallService.kt 增强 sendMessage 错误处理和日志。

## 问题记录
- **问题**：悬浮窗输入框覆盖输入法。
- **原因**：窗口类型和标志设置不当，导致层级覆盖 IME。
- **解决方案**：编辑 FloatingBallService.kt 调整 inputParams 类型/标志，添加焦点请求和权限检查。

## 问题记录
- **问题**：发送后对话框未弹出。
- **原因**：发送逻辑未初始化 dialogView。
- **解决方案**：编辑 FloatingBallService.kt 在发送后检查并调用 showDialogWithBubbles。

## 问题记录
- **问题**：对话框未接入大模型。
- **原因**：发送逻辑使用模拟响应，未调用真实 API。
- **解决方案**：编辑 FloatingBallService.kt 链接 sendMessage 到 sendButton，确保更新对话框。

## 问题记录
- **问题**：需求调整 - 只将原本 App 里的对话模块的功能接口移植到悬浮球里。
- **原因**：集中功能到悬浮球，简化 App 结构。
- **解决方案**：编辑 FloatingBallService.kt 添加 API 调用、存储等接口；移除 App 中相关代码（假设已处理）。
- **问题**：移除输入框空白点击关闭逻辑，仅发送后自动关闭。
- **原因**：简化交互，避免误触关闭。
- **解决方案**：编辑 FloatingBallService.kt 移除 onTouchListener，保留 sendButton 后的 closeInput()。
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
- **问题**：编译错误 - Overload resolution ambiguity for inflate, Unresolved reference for layout/id, BroadcastReceiver issues.
- **原因**：LayoutInflater.inflate 重载歧义，未导入 R 类；BroadcastReceiver 未导入，onReceive 未正确实现；messages 作用域问题；StoredMessage 缺少 timestamp。
- **解决方案**：添加 import com.example.note.R 和 kotlin.math.abs；明确 inflate 参数；正确实现 BroadcastReceiver；封装 API 调用方法；添加 timestamp 到 insert。
- **问题**：JAVA_HOME 无效目录。
- **原因**：路径指向 jdk-21.0.4 而非实际的 jdk-21.0.6。
- **解决方案**：更正 JAVA_HOME 为 "D:\jdk-21_windows-x64_bin\jdk-21.0.6" 并重新构建。
- **问题**：无障碍服务未在设置中出现。
- **原因**：config.xml 缺失或不完整，Manifest exported 属性错误，缺少字符串资源。
- **解决方案**：创建 config.xml，添加 exported="true" 到 Manifest，定义 strings.xml 描述；在 MainActivity 添加 Intent 跳转设置页。
- **问题**：FloatingBallService 创建失败 (BadTokenException)。
- **原因**：服务初始化时窗口 token 无效（onCreate 太早添加视图）。
- **解决方案**：移动初始化到 onServiceConnected，并添加 500ms 延迟；添加 try-catch 和日志；在 MainActivity 添加检查/提示启用服务的方法。
- **优化记录**：悬浮球 UI 优化为简约圆形，使用 FrameLayout、round_shape drawable 和 clipToOutline。
- **问题**：KSP 编译失败 - Expecting ')' in FloatingBallService.kt。
- **原因**：语法错误，使用 | 而非 or 组合 flags。
- **解决方案**：编辑 FloatingBallService.kt 替换为 or。
- **问题**：代码冗余优化及浮动窗口与悬浮球透明度分离设置。
- **原因**：drawable 文件重复，透明度硬编码未分离。
- **解决方案**：合并 drawable，引入 ballAlpha 和 popupAlpha 变量在代码中设置；删除冗余文件，更新布局。
- **问题**：提高悬浮球的透明度。
- **原因**：当前值 0.8f 可能不够透明，影响用户体验。
- **解决方案**：将 ballAlpha 调整为 0.5f；在 FloatingBallService.kt 中编辑变量。
- **问题**：优化浮动窗口 UI 设计及关闭功能集成。
- **原因**：当前横向布局不理想，关闭按钮冗余。
- **解决方案**：调整为纵向矩形，移除关闭按钮，集成切换到悬浮球点击；在 floating_popup.xml 和 FloatingBallService.kt 中编辑。
- **问题**：进一步优化浮动窗口 UI（长方形、无文字按钮、可拖动、默认左侧）。
- **原因**：当前布局不符水平长方形需求，按钮有文字，缺少拖动，默认位置不理想。
- **解决方案**：编辑 floating_popup.xml 移除输入/文字，创建 red/yellow shape drawable，添加拖动监听和位置参数到 FloatingBallService.kt。
- **问题**：编译错误 - Unresolved reference 'input_text' in FloatingBallService.kt。
- **原因**：布局移除 EditText 后，代码遗留引用未清理。
- **解决方案**：移除 input_text 相关代码，调整 sendButton 为发送空消息；在 FloatingBallService.kt 中编辑。
- **问题**：构建错误 - XML ParseError in input_bottom_sheet.xml and dialog_bubble.xml。
- **原因**：标签未正确闭合（缺少 ">" 或 "/>"）。
- **解决方案**：编辑 XML 文件确保标签闭合；在 input_bottom_sheet.xml 和 dialog_bubble.xml 中修复。
- **问题**：完善唤出/关闭逻辑及新增关闭按钮。
- **原因**：需调整唤出按钮处理发送后状态，添加一键关闭所有。
- **解决方案**：编辑 FloatingBallService.kt 添加状态变量和监听，新增关闭按钮到 floating_ball.xml。
- **问题**：编译错误 - Cannot access private getApiKey。
- **原因**：移植时函数访问修饰符为 private。
- **解决方案**：在 FloatingBallService.kt 中实现 local getApiKey 或调整为 public。
- **问题**：编译错误 - Unresolved reference 'applicationContext'。
- **原因**：Service 中 applicationContext 未正确引用或缺少 import。
- **解决方案**：编辑 FloatingBallService.kt 使用 this.applicationContext，并添加 import android.content.Context。
- **问题**：警告 - LocalBroadcastManager 被弃用。
- **原因**：AndroidX 中标记为 @Deprecated，推荐迁移。
- **解决方案**：移除 import，修改为 applicationContext.sendBroadcast；在 FloatingBallService.kt 中编辑。
- **问题**：发送后闪退（缺少 INTERNET 权限）。
- **原因**：网络请求无权限导致 SecurityException。
- **解决方案**：在 AndroidManifest.xml 添加 INTERNET 权限；在 FloatingBallService.kt 添加 SecurityException catch。
- **问题**：气泡视图需穿透触摸事件（纯显示模式）。
- **原因**：默认接收触摸，拦截底层 App。
- **解决方案**：编辑 FloatingBallService.kt 添加 FLAG_NOT_TOUCHABLE；编辑 dialog_bubble.xml 禁用 clickable/focusable。
- **问题**：新增“新建对话”按钮与会话归档需求。
- **原因**：需要清空屏幕对话并按会话分组存储。
- **解决方案**：更新 FloatingBallService.kt 增加新建按钮逻辑、会话 ID 管理，并在 README 中拆分子任务8、9。
- **问题**：悬浮窗多轮对话缺少上下文。
- **原因**：每次调用大模型仅发送当前问题，未携带会话历史。
- **解决方案**：在 FloatingBallService.kt 中维护 `conversationMessages`，结合 SharedPreferences 持久化会话 ID，并在关闭/新建时自动归档重置，确保 API 请求附带完整上下文。
- **问题**：Room 数据库启动时报 “cannot verify the data integrity”。
- **原因**：已修改 messages 表结构但未同步提升数据库 version，导致 schema identity hash 不匹配。
- **解决方案**：在 `AppDatabase` 中将 version 从 2 调整到 3，并继续使用 `fallbackToDestructiveMigration()` 自动重建数据库。
-------------------------------------------------------------------------------------
以上是之前项目的redme


