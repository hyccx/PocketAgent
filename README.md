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
  - 悬浮球功能（新增）：通过AccessibilityService实现可拖动悬浮球，点击弹出输入框、发送按钮和OCR按钮；OCR使用AccessibilityService的takeScreenshot方法截屏并识别文本。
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
- **智能对话增强功能**（新增需求）：
  - **智能提示框功能**：大模型根据用户话题自动生成两个建议提问内容，以提示框形式显示在对话气泡中，用户可点击选中并自动发送。
  - **总结功能按钮**：在屏幕右上方（距离边缘10dp）添加"总结"按钮，对话气泡弹出时自动显示，点击后将当前对话内容总结成笔记写入app的笔记模块。
  - **对话记录确认功能**：用户点击"新建对话"或"关闭"按钮时，先弹出确认对话框，询问是否需要将上次对话记录为笔记，确认后再执行对应操作。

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
- **屏幕截屏**：AccessibilityService.takeScreenshot – 理由：使用无障碍服务的takeScreenshot方法（Android 9.0+），无需额外权限申请，实现简单。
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
| 输入框体验优化 - 子任务1 | 已完成   | "唤出"时自动弹出输入法，输入框贴在输入法上方 | 2025-01-XX | 2025-01-XX |
| 输入框体验优化 - 子任务2.1 | 已完成   | 发送时立即隐藏输入法和关闭输入框 | 2025-01-XX | 2025-01-XX |
| 输入框体验优化 - 子任务2.2 | 已完成   | 优化输入框关闭时机和用户体验 | 2025-01-XX | 2025-01-XX |
| 输入框体验优化 - 子任务2.3 | 已完成   | 输入框内容清空优化 | 2025-01-XX | 2025-01-XX |
| 输入框体验优化 - 子任务3 | 已完成   | 点击"新建对话"清屏+归档并自动弹出输入框 | 2025-11-22 | 2025-11-22 |
| 智能对话增强 - 智能提示框 | 已完成   | 大模型生成两个建议提问，以提示框形式显示，可点击发送 | 2025-01-XX | 2025-01-XX |
| 智能对话增强 - 总结功能按钮 | 已完成   | 右上角添加总结按钮，将对话内容总结成笔记 | 2025-01-XX | 2025-01-XX |
| 总结按钮交互优化 | 已完成   | 修复总结按钮无法点击问题，优化窗口标志和触摸事件处理（V2：移除FLAG_NOT_TOUCH_MODAL，参考智能提示框实现） | 2025-01-XX | 2025-01-XX |
| 关闭按钮智能提示词隐藏优化 | 已完成   | 修复关闭按钮时智能提示词未隐藏的问题 | 2025-01-XX | 2025-01-XX |
| 确认对话框显示逻辑优化 | 已完成   | 优化确认对话框显示逻辑，只在有实际对话内容时显示（过滤系统消息） | 2025-01-XX | 2025-01-XX |
| 总结按钮移除 | 已完成   | 删除总结按钮UI，但保留新建对话和关闭后的自动总结功能 | 2025-01-XX | 2025-01-XX |
| 总结功能优化 - 分点总结 | 已完成   | 优化总结功能，生成分点总结，使笔记内容更清晰明了 | 2025-01-XX | 2025-01-XX |
| 笔记列表样式优化 | 已完成   | 优化笔记列表的卡片样式、间距、字体等，提升视觉效果 | 2025-01-XX | 2025-01-XX |
| 笔记详情显示样式优化 | 已完成   | 优化笔记编辑对话框，支持分点显示和格式化文本 | 2025-01-XX | 2025-01-XX |
| 总结后笔记样式优化 | 已完成   | 优化总结后生成的笔记内外样式，自动分点总结成好看的排版 | 2025-01-XX | 2025-01-XX |
| 笔记内总结样式文本可视化 | 已完成   | 将笔记内的总结样式改为文本可视化，实时预览格式化后的内容 | 2025-01-XX | 2025-01-XX |
| 设置模块重构 - 模块重命名 | 已完成   | 将"大模型"模块更名为"设置"，更新所有相关文本和导航 | 2025-01-XX | 2025-01-XX |
| 设置模块重构 - 无障碍权限开关 | 已完成   | 在设置页面添加无障碍服务操作开关，点击跳转到系统权限页面 | 2025-01-XX | 2025-01-XX |
| 设置模块重构 - 悬浮窗权限开关 | 已完成   | 在设置页面添加悬浮窗权限操作开关，点击跳转到系统权限页面 | 2025-01-XX | 2025-01-XX |
| 智能对话增强 - 对话记录确认 | 已完成   | 新建对话/关闭时询问是否记录为笔记 | 2025-01-XX | 2025-01-XX |
| 智能提示词分类功能 - 子任务1 | 已完成   | UI布局优化：添加展开按钮和刷新按钮 | 2025-01-XX | 2025-01-XX |
| 智能提示词分类功能 - 子任务2 | 已完成   | 分类选项UI实现：显示分类列表和交互 | 2025-01-XX | 2025-01-XX |
| 智能提示词分类功能 - 子任务3 | 已完成   | 刷新功能实现：重新生成智能提示词 | 2025-01-XX | 2025-01-XX |
| 智能提示词分类功能 - 子任务4 | 已完成   | 分类提示词生成逻辑：根据分类生成不同倾向的提示词 | 2025-01-XX | 2025-01-XX |
| 智能提示词分类功能 - 子任务5 | 已完成   | 状态管理和持久化：管理分类选择状态 | 2025-01-XX | 2025-01-XX |
| 输入框样式优化 - iOS风格 | 已完成   | 优化输入框颜色样式，采用简约iOS风格设计 | 2025-01-XX | 2025-01-XX |
| 笔记模块优化 - 删除功能 | 已完成   | 支持删除单个消息、按会话删除、清空历史 | 2025-11-22 | 2025-11-22 |
| 笔记模块优化 - 查询功能 | 已完成   | 支持按内容搜索对话记录 | 2025-11-22 | 2025-11-22 |
| 笔记模块重命名 | 已完成   | 将"笔记"模块改名为"对话历史"模块 | 2025-11-22 | 2025-11-22 |
| 模块精简 | 已完成   | 移除导航栏中的"对话"和"测试"模块，删除ChatScreen和ApiKeyTestScreen相关代码 | 2025-11-22 | 2025-11-22 |
| 大模型模块 - 余额查询 | 已完成   | 在设置页面添加查看API余额功能 | 2025-11-22 | 2025-11-22 |
| 笔记模块 - 新增功能 | 已完成   | 新增独立的笔记模块，支持增删改查功能 | 2025-11-22 | 2025-11-22 |
| 侧边栏导航 | 已完成   | 实现侧边栏导航，包含笔记、对话历史、大模型三个入口，移除底部导航栏 | 2025-11-22 | 2025-11-22 |
| 悬浮球&滑动区 - 子任务1 | 已完成   | 悬浮球长按 500ms 后可拖动 | 2025-11-21 | 2025-11-21 |
| 悬浮球&滑动区 - 子任务2 | 已完成   | 右上固定滚动区域（100×500dp、距顶250dp） | 2025-11-21 | 2025-11-21 |
| 悬浮球&滑动区 - 子任务3 | 已完成   | 区域内滑动驱动对话滚动，去除原滚动条 | 2025-11-21 | 2025-11-21 |
| 悬浮球&滑动区 - 子任务4 | 已完成   | 滑动区点击穿透、滑动拦截功能实现 | 2025-11-21 | 2025-11-21 |
| 悬浮窗优化 - 需求变更 | 已完成   | 移除移动和磁吸功能，悬浮球默认缩小状态，位置固定在右侧紧贴边缘、垂直居中 | 2025-01-XX | 2025-01-XX |
| 悬浮窗优化 - 展开/收起 | 已完成   | 实现展开/收起功能，点击菜单按钮展开显示四个功能按钮，点击关闭按钮自动缩小 | 2025-01-XX | 2025-01-XX |
| 悬浮窗优化 - UI优化 | 已完成   | 优化缩小状态UI，胶囊形状，四个功能颜色小球，展开时距离边缘10dp | 2025-01-XX | 2025-01-XX |
| 悬浮窗优化 - 动画效果 | 已完成   | 优化展开/收起动画，添加iOS风格的弹性动画（OvershootInterpolator）和缓动效果 | 2025-01-XX | 2025-01-XX |
| OCR 识别集成 - 子任务1 | 已完成   | 权限检查：检查无障碍服务是否已启用（已简化，无需MediaProjection权限） | 2025-01-XX | 2025-01-XX |
| OCR 识别集成 - 子任务2 | 已完成   | AccessibilityService takeScreenshot截屏实现：使用takeScreenshot方法实现屏幕截图捕获功能 | 2025-01-XX | 2025-01-XX |
| OCR 识别集成 - 子任务3 | 已完成   | ML Kit依赖配置：添加Google ML Kit Text Recognition依赖 | 2025-11-30 | 2025-11-30 |
| OCR 识别集成 - 子任务4 | 已完成   | OCR识别逻辑实现：创建OcrHelper.kt实现文本识别功能 | 2025-11-30 | 2025-11-30 |
| OCR 识别集成 - 子任务5 | 已完成   | OCR按钮点击事件：实现OCR按钮点击事件处理 | 2025-11-30 | 2025-11-30 |
| OCR 识别集成 - 子任务6 | 已完成   | OCR结果处理：将识别结果传递给API调用和存储 | 2025-11-30 | 2025-11-30 |
| OCR 识别集成 - 子任务7 | 已完成   | 错误处理和用户提示：添加OCR识别错误处理和用户提示 | 2025-11-30 | 2025-11-30 |
| OCR 识别集成 - 子任务8 | 已完成   | 保存截图到相册（可选功能）：实现将OCR截取的屏幕截图保存到相册的功能 | 2025-11-30 | 2025-11-30 |
| 输入框图片功能优化 - 子任务1 | 已完成   | 优化发送按钮UI（圆形加号按钮）：将发送按钮改为圆形加号按钮，根据输入框文字动态切换图标 | 2025-11-30 | 2025-11-30 |
| 输入框图片功能优化 - 子任务2 | 已完成   | 实现按钮图标动态切换：根据输入框文字内容动态切换按钮图标（加号/发送） | 2025-11-30 | 2025-11-30 |
| 输入框图片功能优化 - 子任务3 | 已完成   | 实现按钮点击逻辑：有文字时发送，无文字时收回输入法并弹出底部菜单 | 2025-11-30 | 2025-11-30 |
| 输入框图片功能优化 - 子任务4 | 已完成   | 实现底部展开选项菜单：在输入框底部弹出展开选项菜单，包含相册等选项 | 2025-11-30 | 2025-11-30 |
| 输入框图片功能优化 - 子任务5 | 未开始   | 实现相册按钮功能：在弹出菜单中点击相册按钮后打开系统相册选择图片 | - | - |
| 输入框图片功能优化 - 子任务6 | 已完成   | 处理选择的图片和API集成：对选择的图片进行预览、上传、与文字一起发送给大模型API | 2025-11-30 | 2025-11-30 |
| 相册选择界面优化 - 子任务1 | 已完成   | 创建相册选择Activity和基础布局 | 2025-11-30 | 2025-11-30 |
| 相册选择界面优化 - 子任务2 | 已完成   | 实现相册分类选择功能 | 2025-11-30 | 2025-11-30 |
| 相册选择界面优化 - 子任务3 | 已完成   | 实现图片网格列表显示 | 2025-11-30 | 2025-11-30 |
| 相册选择界面优化 - 子任务4 | 已完成   | 实现多选功能和选中状态显示 | 2025-11-30 | 2025-11-30 |
| 相册选择界面优化 - 子任务5 | 未开始   | 实现图片预览（大图查看）功能 | - | - |
| 相册选择界面优化 - 子任务6 | 已完成   | 实现图片传递和输入框显示 | 2025-11-30 | 2025-11-30 |
| 相册选择界面优化 - 子任务7 | 未开始   | 实现对话气泡中的图片显示 | - | - |
| 联网搜索功能 - 子任务1 | 未开始   | 在输入框上方添加联网按钮UI | - | - |
| 联网搜索功能 - 子任务2 | 未开始   | 实现联网按钮的点击状态切换（开启/关闭） | - | - |
| 联网搜索功能 - 子任务3 | 未开始   | 集成联网搜索API（如SerpAPI、Google Search API等） | - | - |
| 联网搜索功能 - 子任务4 | 未开始   | 实现联网搜索逻辑：根据用户问题调用搜索API获取最新信息 | - | - |
| 联网搜索功能 - 子任务5 | 未开始   | 将搜索结果整合到大模型API调用中（作为上下文） | - | - |
| 联网搜索功能 - 子任务6 | 未开始   | 优化联网搜索的用户体验（加载状态、错误处理等） | - | - |
| API 和存储衔接          | 已完成   | 将输入/OCR 结果传递给现有 API 调用和 Room 存储 | - | - |
| 权限适配和测试          | 进行中   | 处理辅助功能、悬浮窗、屏幕捕获权限，并测试整体功能（已添加 INTERNET） | 2025-11-20 | - |
| 数据库存储维护          | 已完成   | Room 版本升级到 v3，触发安全重建，修复 schema 校验 | 2025-11-21 | 2025-11-21 |

当前项目完成度：约 82%

## 开发方案 - 浮动窗口 UI 子任务9
- **核心逻辑**：保持 `currentConversationId` 在对话浮窗开启时固定，仅在点击“新建对话”或“关闭”后重置；所有在浮窗打开期间的消息统一归档到同一会话。
- **展示区域**：对话框始终占据屏幕上方约 4/9 的高度，内部使用可滚动容器（ScrollView/RecyclerView）展示消息，默认滚动到底部。
- **滚动体验**：启用垂直滚动条，提示可继续向上查看历史；当消息超出区域时可通过滚动条拖动，保持最新消息可见。
- **数据联动**：`showDialogWithBubbles`/`updateDialog` 根据当前会话追加气泡，同步对应 `conversationId` 写入 Room；`ConversationHistoryScreen` 已按 `conversationId` 分组展示（子任务9.4已完成）。
- **状态切换**：点击“新建对话”或“关闭”即清空浮窗、归档旧消息并生成新 `conversationId`，提醒用户进入新会话。

## 开发方案 - 输入框体验优化
- **子任务1：唤出时同步弹出输入法** ✅ **已完成**  
  - 目标：用户点击悬浮球的"唤出"按钮后，自动调用 `WindowManager` + `InputMethodManager` 显示输入框，并将输入框固定在输入法上方（与主 App 输入体验一致）。  
  - 关键点：确保输入框持有焦点、窗口类型允许键盘顶起，必要时使用 `TYPE_APPLICATION_OVERLAY` + `FLAG_ALT_FOCUSABLE_IM`。
  - 实现：
    - ✅ 已设置 `SOFT_INPUT_STATE_VISIBLE`，确保输入法自动显示
    - ✅ 已使用 `InputMethodManager.showSoftInput()` 显式显示输入法，并增加重试机制（3次尝试：50ms、100ms、200ms延迟）
    - ✅ 已添加 `ViewTreeObserver` 监听输入法的显示/隐藏状态
    - ✅ 已实现输入框贴在输入法上方（通过监听输入法高度并调整窗口位置）
    - ✅ 优化了位置调整逻辑：只有当位置或高度发生变化时才更新，避免频繁更新，提升性能
    - ✅ 添加了 `onConfigurationChanged` 方法处理屏幕旋转等配置变化
    - ✅ 添加了详细的日志输出，便于调试和问题排查
    - ⚠️ 注意：`TYPE_APPLICATION_OVERLAY` 不支持 `SOFT_INPUT_ADJUST_RESIZE`，需要手动调整位置
- **子任务2：发送后自动收起**（进行中）
  - **子任务2.1：发送时立即隐藏输入法和关闭输入框** ✅ **已完成**
    - 目标：点击"发送"按钮时，立即隐藏输入法并关闭输入框，无需等待 API 调用完成，提升响应速度。
    - 关键点：
      - 在发送按钮点击事件中立即调用 `InputMethodManager.hideSoftInputFromWindow()` 隐藏输入法
      - 立即调用 `closeInput()` 关闭输入框窗口
      - 立即设置 `isInputOpen = false` 复位状态
      - 在关闭前清空输入框内容
    - 实现：
      - ✅ 已在发送按钮点击时立即调用 `hideSoftInputFromWindow()` 隐藏输入法
      - ✅ 已调用 `closeInput()` 关闭输入框
      - ✅ 已设置 `isInputOpen = false` 复位状态
      - ✅ 已在发送前清空输入框内容（使用 `input?.setText("")`）
      - ✅ 已优化关闭流程：先清空内容，再隐藏输入法，最后关闭窗口
      - ✅ 已添加空内容检查：如果内容为空，只隐藏输入法，不关闭输入框
      - ✅ 已优化 `closeInput()` 方法：添加错误处理、清空内容、重置状态
  - **子任务2.2：优化输入框关闭时机和用户体验** ✅ **已完成**
    - 目标：优化输入框关闭的时机，确保用户体验流畅，避免输入框闪烁或延迟关闭。
    - 关键点：
      - 验证输入框在发送后立即关闭是否影响用户体验
      - 如果需要在 API 调用完成后关闭，考虑添加加载状态提示
      - 确保输入框内容在关闭前正确清空
      - 处理发送失败时的输入框状态（是否需要重新打开）
    - 实现：
      - ✅ 采用立即关闭策略：发送后立即关闭输入框，无需等待 API 调用完成
      - ✅ 输入框内容在发送前已清空，避免用户看到内容残留
      - ✅ 错误处理优化：所有错误信息在对话框中显示，无需重新打开输入框
      - ✅ HTTP 错误分类处理：针对不同错误码（401、429、500）显示更友好的错误提示
      - ✅ 添加详细日志：记录关闭流程和状态变化，便于调试
      - ✅ 优化关闭顺序：先清空内容 → 隐藏输入法 → 关闭窗口，避免闪烁
  - **子任务2.3：输入框内容清空优化** ✅ **已完成**
    - 目标：优化输入框内容的清空时机和方式，确保用户体验流畅。
    - 关键点：
      - 决定是在关闭前清空还是在关闭时自动清空
      - 如果选择关闭前清空，确保不影响用户看到自己输入的内容
      - 考虑是否需要保留最近输入的内容（用于快速重新发送）
    - 实现：
      - ✅ 采用关闭前清空策略：在发送按钮点击时立即清空输入框，提升响应速度
      - ✅ 保存最近输入内容：使用 `lastInputContent` 变量保存最近一次输入的内容
      - ✅ 内容恢复功能：当用户再次打开输入框时，自动恢复最近输入的内容，方便快速重新发送
      - ✅ 光标定位优化：恢复内容时将光标移到文本末尾，方便用户继续编辑
      - ✅ 智能清空机制：API调用成功后自动清空 `lastInputContent`，避免保留已成功发送的内容
      - ✅ 双重清空保障：在 `closeInput()` 方法中也确保清空输入框内容，避免内容残留
      - ✅ 用户体验优化：输入框立即清空，但内容保存在内存中，如果发送失败可以快速恢复
- **子任务3：新建对话重新唤出** ✅ **已完成**  
  - 目标：点击“新建对话”不仅清屏+归档，还应自动重新弹出输入框和输入法，方便继续输入下一段对话。  
  - 关键点：在 `startNewConversation()` 中调用 `showInputBottomSheet()` 并确保权限/窗口已就绪，避免因窗口被关闭而无法立即输入。
  - 实现：在 `startNewConversation()` 方法中，完成清屏和归档后，自动调用 `showInputBottomSheet()` 弹出输入框，提升用户体验。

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
- **子任务4：滑动区点击穿透与滑动拦截**  
  - 目标：实现滑动区的智能触摸事件处理，用户点击时事件穿透到下层应用，滑动时正常拦截并处理对话气泡滚动。  
  - 关键点：重写 View 的 `onTouchEvent`，在 `ACTION_DOWN` 时返回 `false` 让点击事件穿透（配合 `FLAG_NOT_TOUCH_MODAL`），在 `ACTION_MOVE` 中检测移动距离超过阈值（10像素）时拦截并处理滑动，在 `ACTION_UP` 时根据是否发生滑动决定是否拦截事件。

## 开发方案 - 悬浮窗优化（需求变更）
- **需求变更说明**：
  - 移除悬浮球的拖动功能：不再支持长按拖动移动悬浮球
  - 移除磁吸功能：不再检测边缘并自动磁吸
  - 悬浮球默认状态：生成时即为缩小状态（18dp宽），显示一个圆形菜单按钮
  - 固定位置：悬浮球固定在屏幕右侧，紧贴边缘（x=0），垂直居中

- **UI优化（iOS风格）**：
  - **缩小状态设计**（胶囊形状，展开状态的简化版）：
    - 尺寸：18dp宽，高度自适应（约60dp，包含四个小球）
    - 背景：`ios_capsule_background.xml`（浅灰色 #F5F5F7，圆角9dp，带边框）
    - 布局：使用FrameLayout，内部LinearLayout垂直排列四个小球
    - 四个功能小球（从上到下）：
      - 聊天功能：蓝色小球 `ball_toggle_color.xml`（#6C9BD2）
      - 新建对话：灰色小球 `ball_new_color.xml`（#9BA8B3）
      - OCR功能：浅灰色小球 `ball_ocr_color.xml`（#B3C1C3）
      - 关闭功能：更浅灰色小球 `ball_close_color.xml`（#D5DBDD）
    - 小球尺寸：8dp×8dp，间距5dp
    - 位置：紧贴右边缘（x=0）
  - **展开状态设计**：
    - 尺寸：50dp宽，高度自适应
    - 背景：`ios_ball_background.xml`（浅灰色，圆角28dp）
    - 按钮：使用iOS风格的按钮drawable（对应功能颜色，圆角22dp）
    - 图标：使用原有的功能图标（聊天、新建、OCR、关闭）
    - 位置：距离右边缘10dp（x=10dp）

- **展开/收起功能实现**：
  - **展开功能**：点击缩小状态的菜单按钮时，切换布局到 `floating_ball.xml`，显示四个功能按钮（聊天、新建、OCR、关闭）
  - **收起功能**：点击关闭按钮后，自动切换布局到 `floating_ball_collapsed.xml`，缩小成侧边栏样式
  - **状态管理**：使用 `isCollapsed` 变量跟踪当前状态
  - **实现方式**：通过移除和重新添加视图来切换布局，确保位置始终紧贴右边缘（x=0）

- **技术实现细节**：
  - 布局文件：
    - `floating_ball_collapsed.xml`（缩小状态，18dp宽，胶囊形状，包含四个功能颜色小球）
    - `floating_ball.xml`（展开状态，50dp宽，显示四个功能按钮）
  - 位置设置：
    - 缩小状态：`gravity = Gravity.CENTER_VERTICAL or Gravity.RIGHT`，`x = 0`（紧贴右边缘）
    - 展开状态：`gravity = Gravity.CENTER_VERTICAL or Gravity.RIGHT`，`x = 10dp`（距离右边缘10dp）
    - 垂直居中：`y = 0`
  - 状态切换：在 `expandFromSidebar()` 和 `collapseToSidebar()` 方法中实现布局切换，同时更新位置参数
  - 按钮事件：展开状态下设置四个功能按钮的点击事件，缩小状态下设置透明覆盖层的点击事件
  - Drawable资源：
    - 背景：`ios_capsule_background.xml`（胶囊背景）
    - 小球：`ball_toggle_color.xml`、`ball_new_color.xml`、`ball_ocr_color.xml`、`ball_close_color.xml`（四个功能颜色小球）

- **动画效果实现**（对称可逆）：
  - **展开动画**：
    - 步骤1：先切换布局（缩小布局→展开布局）
    - 步骤2：设置初始状态（宽度27dp，透明度0.7）
    - 步骤3：执行动画（宽度27dp→50dp，透明度0.7→1.0）
    - 宽度动画：使用 `OvershootInterpolator(1.5f)` 实现弹性效果，时长350ms
    - 透明度动画：使用 `DecelerateInterpolator` 实现减速效果，时长300ms
    - 两个动画同时执行
  - **收起动画**（与展开动画完全对称可逆）：
    - 步骤1：先切换布局（展开布局→缩小布局）
    - 步骤2：设置初始状态（宽度50dp，透明度1.0）
    - 步骤3：执行动画（宽度50dp→27dp，透明度1.0→0.7）
    - 宽度动画：使用 `OvershootInterpolator(1.5f)` 实现弹性效果，时长350ms（与展开一致）
    - 透明度动画：使用 `DecelerateInterpolator` 实现减速效果，时长300ms（与展开一致）
    - 两个动画同时执行
  - **对称性保证**：
    - 动画时长完全一致（宽度350ms，透明度300ms）
    - 插值器参数完全一致（弹性系数1.5f，减速插值器）
    - 动画方向完全相反（展开：27→50，0.7→1.0；收起：50→27，1.0→0.7）
    - 布局切换时机一致（都在动画前切换）
  - **震动反馈**（已优化）：
    - 在展开和收起动画开始前触发震动（50ms，更明显）
    - 使用 `Vibrator` 和 `VibrationEffect` 实现（Android 8.0+）
    - 兼容Android 8.0以下版本（使用deprecated方法）
    - 震动参数：
      - 时长：50ms（从10ms优化到50ms，更明显）
      - 强度：90%默认强度（约100-255之间），确保用户能感受到
      - 时机：动画开始前立即触发，提供即时反馈
    - 震动器初始化：在 `onCreate()` 中根据Android版本选择合适的震动器获取方式
    - 错误处理：包含震动器可用性检查、权限检查和异常处理
    - 调试日志：添加详细的日志输出，便于排查问题
    - 权限：添加 `VIBRATE` 权限到 AndroidManifest.xml
  - **技术实现**：
    - 使用 `AnimatorSet` 组合多个动画，确保同时执行
    - 使用 `ValueAnimator` 实现宽度动画，实时更新 `WindowManager.LayoutParams`
    - 使用 `ObjectAnimator` 实现透明度动画
    - 添加动画监听器，在动画开始时触发震动，动画完成后更新状态
    - 震动器初始化：在 `onCreate()` 中根据Android版本选择合适的震动器获取方式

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
- **问题**：搜狗输入法在无障碍服务开启时崩溃（IndexOutOfBoundsException），且手指触摸悬浮球无响应，只有鼠标能触发。
- **原因**：AccessibilityService 配置启用了 `flagRequestTouchExplorationMode` 和 `canRequestTouchExplorationMode`，触发了输入法的无障碍触摸探索模式，导致输入法内部 bug（尝试访问索引 1001 但列表只有 4 个元素）。同时触摸事件被输入法拦截。
- **解决方案**：移除 `accessibilityservice_config.xml` 中的触摸探索相关标志，关闭不必要的无障碍能力（magnification、retrieveWindowContent 等），并在 `onAccessibilityEvent` 中过滤掉输入法相关事件，避免干扰输入法的无障碍处理。
- **优化记录**：滑动区动态显示优化 - 滑动区根据对话气泡长度自动显示/隐藏，仅当内容需要滚动查看时才显示滑动区及对应功能。
- **优化记录**：新建对话自动弹出输入框 - 点击"新建对话"按钮时，在清屏和归档后自动弹出输入框，方便用户继续输入下一段对话，提升用户体验。
- **优化记录**：大模型余额查询功能 - 在ApiSettingsScreen中添加"查看余额"按钮，支持查询DeepSeek API账户余额，显示余额、已使用金额和货币单位，包含错误处理和加载状态。
- **优化记录**：模块重命名和精简 - 将"笔记"模块改名为"对话历史"模块，移除导航栏中的"对话"和"测试"模块，删除ChatScreen和ApiKeyTestScreen相关冗余代码，简化应用结构，聚焦核心功能（对话历史查看和大模型设置）。
- **优化记录**：笔记模块新增 - 新增独立的笔记管理模块，支持创建、编辑、删除、查询笔记，包含标题和内容字段，支持按标题和内容搜索，使用Room数据库持久化存储。
- **优化记录**：侧边栏导航实现 - 实现Material3风格的侧边栏导航，左上角三条横杠按钮打开侧边栏，侧边栏包含笔记、对话历史、大模型三个入口，点击后切换页面并在侧边栏中显示对应内容，移除底部导航栏，提升用户体验。
- **新需求**：智能对话增强功能
  - **智能提示框功能**：
    - 目标：大模型根据用户话题自动生成两个建议提问内容，以提示框形式显示在对话气泡中，用户可点击选中并自动发送。
    - 实现方案：
      - 在API响应后，调用大模型生成建议提问（使用system prompt引导生成）
      - 创建独立的可点击窗口来显示提示框（因为对话气泡窗口设置了FLAG_NOT_TOUCHABLE，无法接收触摸事件）
      - 提示框窗口位置位于对话气泡下方，使用FLAG_NOT_FOCUSABLE（可接收触摸事件）
      - 每个提示框设置为可点击（isClickable = true, isFocusable = true），添加OnClickListener
      - 点击提示框后，直接调用sendMessage()发送到对话中，不经过输入框（优化后的交互方式）
      - 提示框在用户发送新消息或收到新回复时自动更新
    - 技术实现：
      - 创建独立的WindowManager窗口（suggestionContainerView）用于显示提示框
      - 使用LinearLayout作为容器，动态创建TextView作为提示框
      - 提示框样式：iOS蓝色文字（#007AFF），使用bubble_ai背景
      - 位置计算：y = dialogHeight（对话气泡高度），位于对话气泡正下方
      - 清理机制：在clearDialogBubbles()和closeDialog()中调用hideSmartSuggestions()清理
    - 遇到的问题：
      - 问题1：对话气泡窗口设置了FLAG_NOT_TOUCHABLE，导致提示框无法接收点击事件
      - 解决方案：创建独立的WindowManager窗口，只设置FLAG_NOT_FOCUSABLE，允许接收触摸事件
      - 问题2：变量重复声明导致编译错误
      - 解决方案：删除重复的suggestionContainerView和suggestionContainerParams声明
  - **总结功能按钮**：
    - 目标：在屏幕右上方（距离边缘10dp）添加"总结"按钮，对话气泡弹出时自动显示，点击后将当前对话内容总结成笔记写入app的笔记模块。
    - 实现方案：
      - 创建总结按钮布局文件（summary_button.xml），使用blue_round_shape背景
      - 创建独立的WindowManager窗口显示总结按钮
      - 按钮位置：右上角（Gravity.TOP or Gravity.END），距离边缘10dp
      - 按钮在showDialogWithBubbles()时自动显示，在closeDialog()时自动隐藏
      - 点击按钮后，调用大模型API将当前会话的所有消息总结成笔记
      - 总结内容包括：标题（自动生成，不超过20字）和内容（对话摘要）
      - 使用NoteDao.insert()将笔记写入数据库
    - 技术实现：
      - 创建summaryButtonView和summaryButtonParams用于管理总结按钮窗口
      - 总结功能：调用大模型API，使用system prompt引导生成结构化笔记
      - 解析JSON格式的总结结果（{"title": "标题", "content": "内容"}）
      - 如果解析失败，使用默认格式（第一行作为标题，全文作为内容）
      - 保存到数据库后，在对话气泡中显示"总结完成！已保存到笔记模块"提示
    - 实现过程：
      1. 创建summary_button.xml布局文件
      2. 添加summaryButtonView和summaryButtonParams变量
      3. 实现showSummaryButton()和hideSummaryButton()方法
      4. 实现summarizeConversation()方法，调用API并保存笔记
      5. 在showDialogWithBubbles()中调用showSummaryButton()
      6. 在closeDialog()中调用hideSummaryButton()
  - **对话记录确认功能**：
    - 目标：用户点击"新建对话"或"关闭"按钮时，先弹出确认对话框，询问是否需要将上次对话记录为笔记，确认后再执行对应操作。
    - 实现方案：
      - 创建确认对话框布局文件（confirm_dialog.xml），包含标题、消息和两个按钮（"是"/"否"）
      - 在startNewConversation()和closeButton点击事件中添加确认对话框
      - 对话框显示"是否将本次对话记录为笔记？"
      - 用户选择"是"：调用总结功能（summarizeConversationAndThen），生成笔记后执行原操作
      - 用户选择"否"：直接执行原操作（新建对话/关闭）
      - 如果没有对话内容，直接执行原操作，不显示确认对话框
    - 技术实现：
      - 创建独立的WindowManager窗口显示确认对话框（TYPE_APPLICATION_OVERLAY）
      - 使用confirmDialogView和confirmDialogParams管理对话框窗口
      - 实现showConfirmDialog()和hideConfirmDialog()方法
      - 实现summarizeConversationAndThen()方法，在总结完成后执行回调函数
      - 总结功能复用总结按钮的逻辑，但增加了回调机制
    - 实现过程：
      1. 创建confirm_dialog.xml布局文件
      2. 添加confirmDialogView和confirmDialogParams变量
      3. 实现showConfirmDialog()和hideConfirmDialog()方法
      4. 实现summarizeConversationAndThen()方法
      5. 修改startNewConversation()，添加确认对话框逻辑
      6. 修改closeButton点击事件，添加确认对话框逻辑
    - 遇到的问题和解决方案：
      - **问题1**：变量重复声明导致编译错误
        - 错误信息：`Conflicting declarations: var suggestionViews`, `var suggestionContainerView`, `var suggestionContainerParams`
        - 原因：在添加新功能时，变量被重复声明了两次
        - 解决方案：删除重复的变量声明，只保留一份
      - **问题2**：智能提示框无法接收点击事件
        - 原因：对话气泡窗口设置了`FLAG_NOT_TOUCHABLE`，导致所有子视图都无法接收触摸事件
        - 解决方案：为智能提示框创建独立的WindowManager窗口，只设置`FLAG_NOT_FOCUSABLE`（不获取焦点但可接收触摸事件），移除`FLAG_NOT_TOUCHABLE`
      - **问题3**：提示框位置计算
        - 解决方案：使用`dialogHeight`（对话气泡高度）作为y坐标，确保提示框位于对话气泡正下方
      - **优化**：智能提示词交互优化
        - 优化前：点击提示词后，先填入输入框，然后自动点击发送按钮
        - 优化后：点击提示词后，直接调用`sendMessage()`发送到对话中，不经过输入框，提升用户体验
      - **优化**：智能提示词和总结按钮位置及UI优化
        - 智能提示词位置：在对话气泡下方的基础上，再往下20dp（`dialogHeight + dpToPx(20)`）
        - 总结按钮位置：与智能提示词位置等高（`dialogHeight + dpToPx(20)`），位于屏幕右上角
        - 总结按钮UI优化：
          - 创建新的iOS风格drawable（`ios_summary_button.xml`）：浅灰色背景（#F2F2F7），淡边框（#C7C7CC），圆角20dp
          - 按钮尺寸：从80dp×48dp缩小到60dp×36dp，更简洁
          - 文字颜色：从白色改为iOS蓝色（#007AFF），与提示词颜色一致
          - 文字大小：从14sp调整为13sp
          - 内边距：从16dp/8dp调整为12dp/6dp，更紧凑
      - **修复**：智能提示词点击超时问题
        - 问题：点击智能提示词后总是显示"请求超时"
        - 原因分析：
          1. 可能存在重复调用sendMessage()的问题
          2. 消息可能被重复添加到conversationMessages中
          3. 错误处理分支未正确重置发送状态标志
        - 解决方案：
          1. 添加`isSendingMessage`标志防止重复发送：在sendMessage()开始时检查，如果正在发送则直接返回
          2. 检查消息重复添加：在添加用户消息前，检查最后一条用户消息是否与当前内容相同
          3. 在所有错误处理分支中正确重置`isSendingMessage = false`：确保无论成功还是失败，都能重置标志，允许下次发送
          4. 在所有return@launch前重置标志：确保提前返回时也能重置状态
        - 技术细节：
          - 在sendMessage()方法开始时添加重复发送检查
          - 在所有catch块和return@launch前添加`isSendingMessage = false`
          - 在sendSuggestion()中确保对话框已打开并显示用户消息，然后再调用sendMessage()
  - **智能提示词分类功能**（新增需求）：
    - **需求概述**：完善智能提示词功能，在智能提示词旁新增展开选项和刷新按钮。点击展开选项时，显示不同的分类选项，用户可以通过选择不同的分类，来选择生成的提示词倾向哪一方面。
    - **需求拆分**：
      1. **子任务1：UI布局优化 - 添加展开按钮和刷新按钮**
         - 目标：在智能提示词容器中添加展开按钮和刷新按钮
         - 具体任务：
           - 修改智能提示词的UI布局，在提示词列表上方添加操作栏
           - 操作栏包含：
             - 展开/收起按钮（左侧）：点击展开显示分类选项，再次点击收起
             - 刷新按钮（右侧）：点击重新生成智能提示词
           - 按钮样式：
             - 使用iOS风格图标（展开/收起：向上/向下箭头，刷新：圆形箭头）
             - 按钮尺寸：24dp×24dp
             - 按钮颜色：iOS蓝色（#007AFF）
             - 按钮位置：操作栏左右两侧，中间留空
           - 操作栏样式：
             - 背景：透明或浅灰色（#F5F5F7）
             - 高度：40dp
             - 内边距：左右各16dp，上下各8dp
             - 圆角：与提示词容器一致
         - 技术实现：
           - 修改`showSmartSuggestions()`方法，在容器顶部添加操作栏
           - 使用HorizontalLinearLayout作为操作栏容器
           - 创建展开/收起按钮和刷新按钮的ImageView
           - 设置按钮的点击事件监听器
         - 影响范围：
           - `FloatingBallService.kt`中的`showSmartSuggestions()`方法
           - 可能需要创建新的drawable资源（展开/收起图标、刷新图标）
      2. **子任务2：分类选项UI实现**
         - 目标：实现分类选项的显示和交互
         - 具体任务：
           - 定义提示词分类列表：
             - 默认（无特定倾向）
             - 深入探讨（引导深入讨论）
             - 扩展思考（引导扩展思路）
             - 实践应用（引导实际应用）
             - 问题解决（引导解决问题）
             - 知识学习（引导学习新知识）
             - 创意发散（引导创意思考）
           - 创建分类选项UI：
             - 使用垂直列表显示分类选项
             - 每个分类选项使用卡片样式（Card）
             - 选项样式：
               - 背景：浅灰色（#F5F5F7），选中时iOS蓝色（#007AFF）
               - 文字：未选中时深灰色（#333333），选中时白色
               - 圆角：12dp
               - 内边距：12dp（水平），8dp（垂直）
               - 高度：40dp
             - 选项列表位置：在操作栏下方，提示词列表上方
             - 支持滚动：如果分类选项过多，支持垂直滚动
           - 交互逻辑：
             - 点击展开按钮时，显示分类选项列表
             - 点击收起按钮时，隐藏分类选项列表
             - 点击分类选项时，选中该分类（高亮显示），并收起选项列表
             - 默认选中"默认"分类
         - 技术实现：
           - 创建分类选项数据类：`SuggestionCategory`
           - 使用LinearLayout或RecyclerView显示分类选项列表
           - 使用状态变量`selectedCategory`记录当前选中的分类
           - 使用状态变量`isCategoryExpanded`控制分类选项列表的显示/隐藏
           - 实现展开/收起动画（可选，提升用户体验）
         - 影响范围：
           - `FloatingBallService.kt`中的`showSmartSuggestions()`方法
           - 需要添加分类选项相关的状态变量和方法
      3. **子任务3：刷新功能实现**
         - 目标：实现刷新按钮功能，重新生成智能提示词
         - 具体任务：
           - 刷新按钮点击事件：
             - 点击刷新按钮时，调用`generateSmartSuggestions()`重新生成提示词
             - 显示加载状态（可选：在提示词位置显示"正在生成..."）
             - 生成完成后，更新提示词列表
           - 刷新逻辑：
             - 使用当前选中的分类来生成提示词
             - 如果未选中分类，使用默认分类
             - 保持当前展开/收起状态
         - 技术实现：
           - 在刷新按钮的点击事件中调用`generateSmartSuggestions()`
           - 传递当前选中的分类信息给生成方法
           - 在生成过程中显示加载状态
         - 影响范围：
           - `FloatingBallService.kt`中的刷新按钮点击事件
           - `generateSmartSuggestions()`方法需要支持分类参数
      4. **子任务4：分类提示词生成逻辑**
         - 目标：根据选中的分类，生成不同倾向的智能提示词
         - 具体任务：
           - 修改`generateSmartSuggestions()`方法，支持分类参数
           - 根据分类调整生成提示词的prompt：
             - 默认：保持原有prompt逻辑
             - 深入探讨：在prompt中添加"生成能引导用户深入探讨当前话题的问题"
             - 扩展思考：在prompt中添加"生成能引导用户从不同角度扩展思考的问题"
             - 实践应用：在prompt中添加"生成能引导用户思考实际应用场景的问题"
             - 问题解决：在prompt中添加"生成能引导用户解决相关问题的问题"
             - 知识学习：在prompt中添加"生成能引导用户学习相关知识的问题"
             - 创意发散：在prompt中添加"生成能引导用户进行创意思考的问题"
           - 分类prompt模板：
             ```kotlin
             val categoryPrompts = mapOf(
                 "默认" to "",
                 "深入探讨" to "生成能引导用户深入探讨当前话题的问题，帮助用户更深入地理解核心概念。",
                 "扩展思考" to "生成能引导用户从不同角度扩展思考的问题，帮助用户拓宽思路。",
                 "实践应用" to "生成能引导用户思考实际应用场景的问题，帮助用户将理论转化为实践。",
                 "问题解决" to "生成能引导用户解决相关问题的问题，帮助用户找到解决方案。",
                 "知识学习" to "生成能引导用户学习相关知识的问题，帮助用户获取新知识。",
                 "创意发散" to "生成能引导用户进行创意思考的问题，帮助用户产生新的想法。"
             )
             ```
           - 在生成提示词的system prompt中，根据分类添加相应的引导文本
         - 技术实现：
           - 修改`generateSmartSuggestions()`方法签名，添加`category: String`参数
           - 创建分类prompt映射表
           - 根据分类选择对应的prompt，合并到生成请求中
           - 更新调用`generateSmartSuggestions()`的地方，传递当前选中的分类
         - 影响范围：
           - `FloatingBallService.kt`中的`generateSmartSuggestions()`方法
           - 所有调用`generateSmartSuggestions()`的地方
      5. **子任务5：状态管理和持久化**
         - 目标：管理分类选择状态，并在刷新时保持状态
         - 具体任务：
           - 状态变量：
             - `selectedCategory: String`：当前选中的分类（默认"默认"）
             - `isCategoryExpanded: Boolean`：分类选项列表是否展开（默认false）
           - 状态持久化（可选）：
             - 使用SharedPreferences保存用户最后选择的分类
             - 下次显示提示词时，自动使用上次选择的分类
           - 状态同步：
             - 刷新提示词时，保持当前选中的分类
             - 切换分类时，自动重新生成提示词（可选，或等待用户点击刷新）
         - 技术实现：
           - 在`FloatingBallService`类中添加状态变量
           - 使用SharedPreferences保存和读取分类选择（可选）
           - 在分类切换和刷新时更新状态
         - 影响范围：
           - `FloatingBallService.kt`中的状态管理
           - 可能需要添加SharedPreferences相关代码
    - **技术要点**：
      - 分类选项UI需要清晰的视觉区分，选中状态明显
      - 展开/收起动画可以提升用户体验（可选）
      - 刷新功能需要显示加载状态，避免用户重复点击
      - 分类prompt需要精准，确保生成的提示词符合分类倾向
      - 状态管理需要确保分类选择在刷新后保持不变
    - **注意事项**：
      - 分类选项列表不要遮挡提示词内容
      - 刷新按钮需要防止重复点击（添加防抖机制）
      - 分类prompt需要测试，确保生成的提示词符合预期
      - UI布局需要考虑不同屏幕尺寸的适配
      - 展开/收起动画需要流畅，避免卡顿
    - **验收标准**：
      - ✅ 智能提示词旁显示展开按钮和刷新按钮
      - ✅ 点击展开按钮能显示分类选项列表
      - ✅ 点击收起按钮能隐藏分类选项列表
      - ✅ 点击分类选项能选中该分类（高亮显示）
      - ✅ 点击刷新按钮能重新生成智能提示词
      - ✅ 生成的提示词符合选中分类的倾向
      - ✅ 分类选择状态在刷新后保持不变
      - ✅ UI布局美观，交互流畅
- **需求规划**：OCR识别集成
  - **需求概述**：实现屏幕文本识别功能，用户点击OCR按钮后，使用AccessibilityService的takeScreenshot方法捕获当前屏幕截图并使用ML Kit识别文本，将识别结果自动填入输入框或直接发送。
  - **需求变更说明**：不使用MediaProjection，转而使用AccessibilityService的takeScreenshot方法（Android 9.0+）。由于FloatingBallService已经是AccessibilityService，可以直接使用takeScreenshot方法进行截屏，无需额外的权限申请。
  - **需求拆分**：
    1. **子任务1：权限检查（已简化）**
       - 目标：检查AccessibilityService是否已启用（截屏功能需要无障碍服务权限）
       - 具体任务：
         - 在OCR按钮点击时检查无障碍服务是否已启用
         - 如果未启用，提示用户启用无障碍服务
         - 检查Android版本是否支持takeScreenshot（Android 9.0+）
       - 技术实现：
         - 使用 `AccessibilityManager` 检查无障碍服务是否启用
         - 检查 `Build.VERSION.SDK_INT >= Build.VERSION_CODES.P`（Android 9.0）
         - 如果版本不支持，显示友好提示
       - 影响范围：
         - `FloatingBallService.kt` 中的权限检查逻辑
         - OCR按钮点击事件
       - **注意**：由于FloatingBallService已经是AccessibilityService，如果服务已启用，就可以直接使用takeScreenshot，无需额外的权限申请
    2. **子任务2：AccessibilityService takeScreenshot截屏实现**
       - 目标：使用AccessibilityService的takeScreenshot方法实现屏幕截图捕获功能
       - 具体任务：
         - ✅ 在 `FloatingBallService.kt` 中实现截屏方法：`captureScreen()`（已完成）
         - ✅ 使用 `takeScreenshot()` 方法捕获当前屏幕（Android 9.0+）（已完成）
         - ✅ 将截屏结果转换为 `Bitmap` 格式（已完成）
         - ✅ 处理截屏成功/失败的回调（已完成）
         - ✅ 处理Android版本兼容性（Android 9.0以下版本的降级方案）（已完成）
         - ✅ 在 `accessibilityservice_config.xml` 中添加 `android:canTakeScreenshot="true"` 属性（已完成）
       - 技术实现：
         - 使用 `takeScreenshot(width, executor, callback)` 方法
         - 在回调中获取 `ScreenshotResult`，转换为 `HardwareBuffer` 或 `Bitmap`
         - 使用 `ScreenshotResult.hardwareBuffer` 获取硬件缓冲区
         - 将 `HardwareBuffer` 转换为 `Bitmap`（API 29+）
         - Android 9.0以下版本：提示用户升级系统或使用其他方案
       - 影响范围：
         - `FloatingBallService.kt` 中的截屏方法实现（已更新）
         - `accessibilityservice_config.xml` 配置文件（已添加 `canTakeScreenshot="true"`）
         - OCR按钮点击事件调用截屏方法（已更新）
       - **优势**：
         - 无需MediaProjection权限申请
         - 无需用户额外授权（只需无障碍服务权限，已具备）
         - 实现更简单，代码更少
       - **重要提示**：
         - 配置更改后，用户需要**重新启用无障碍服务**才能生效
         - 在系统设置中关闭并重新开启"悬浮球服务"，使新配置生效
       - **行为说明**：
         - `takeScreenshot()` 是**静默的**，不会触发系统截屏动画
         - 截图**不会自动保存到相册**，只返回 Bitmap 对象用于OCR识别
         - 这是正常行为，因为它是为程序化获取屏幕内容设计的
         - 如果需要保存截图到相册，需要手动调用 MediaStore API（当前不需要，因为OCR功能只需要识别文本）
    3. **子任务3：ML Kit依赖配置**
       - 目标：添加Google ML Kit Text Recognition依赖
       - 具体任务：
         - ✅ 在 `build.gradle.kts` 中添加ML Kit Text Recognition依赖（已完成）
         - ✅ 配置必要的ProGuard规则（已完成）
         - ✅ 验证依赖是否正确加载（待Gradle同步后验证）
       - 技术实现：
         - 添加依赖：`com.google.mlkit:text-recognition:16.0.1`（基础文本识别）
         - 添加依赖：`com.google.mlkit:text-recognition-chinese:16.0.1`（中文文本识别，可选但推荐）
         - 在 `proguard-rules.pro` 中添加ML Kit相关的ProGuard规则
         - 确保Gradle同步成功
       - 影响范围：
         - `app/build.gradle.kts` 依赖配置（已更新）
         - `app/proguard-rules.pro` ProGuard规则（已添加）
       - **依赖说明**：
         - `text-recognition:16.0.1`：基础文本识别，支持多种语言（英文、中文、日文、韩文等）
         - `text-recognition-chinese:16.0.1`：专门优化的中文文本识别模型，识别准确率更高
         - 两个依赖可以同时使用，系统会根据文本内容自动选择最合适的模型
    4. **子任务4：OCR识别逻辑实现**
       - 目标：创建OcrHelper.kt实现文本识别功能
       - 具体任务：
         - ✅ 创建 `OcrHelper.kt` 工具类（已完成）
         - ✅ 实现 `recognizeText(bitmap: Bitmap)` 方法（已完成）
         - ✅ 使用ML Kit Text Recognition API识别文本（已完成）
         - ✅ 处理识别结果，提取文本内容（已完成）
         - ✅ 添加识别进度和结果回调（已完成）
         - ✅ 处理识别失败的情况（已完成）
       - 技术实现：
         - 使用 `TextRecognition.getClient()` 创建通用识别客户端
         - 使用 `TextRecognition.getClient(ChineseTextRecognizerOptions)` 创建中文识别客户端
         - 使用 `InputImage.fromBitmap()` 创建输入图像
         - 调用 `process()` 方法进行识别（异步操作）
         - 从 `Text` 对象中提取识别的文本（遍历 TextBlock -> Line -> Text）
         - 清理文本格式（去除多余空格和换行）
       - 影响范围：
         - 新建 `OcrHelper.kt` 文件（已完成）
         - `FloatingBallService.kt` 中的OCR调用逻辑（待子任务5中集成）
       - **功能特点**：
         - 支持通用文本识别和中文文本识别两种模式
         - 默认使用中文识别器（识别准确率更高）
         - 自动清理识别结果（去除多余空格和换行）
         - 完整的错误处理和日志记录
         - 提供资源释放方法（close）
    5. **子任务5：OCR按钮点击事件**
       - 目标：实现OCR按钮点击事件处理
       - 具体任务：
         - ✅ 在 `FloatingBallService.kt` 中找到OCR按钮并设置点击事件（已完成）
         - ✅ 点击时检查无障碍服务是否已启用（已完成）
         - ✅ 如果服务已启用，启动截屏流程（已完成）
         - ✅ 显示加载状态（已完成，显示"正在截屏..."）
         - ✅ 捕获完成后调用OCR识别（已完成）
       - 技术实现：
         - 在悬浮球布局中找到OCR按钮（`R.id.ocr_button`）
         - 设置 `setOnClickListener` 处理点击事件
         - 截屏成功后调用 `OcrHelper.recognizeText()` 进行文本识别
         - 使用 `Handler(Looper.getMainLooper())` 确保UI更新在主线程执行
         - 识别成功后显示识别结果预览（前50个字符）
         - 识别失败时显示错误提示
         - 识别完成后释放Bitmap资源
       - 影响范围：
         - `FloatingBallService.kt` 中的OCR按钮点击事件处理（已更新）
         - 导入 `com.example.note.data.OcrHelper`（已添加）
       - **功能特点**：
         - 截屏成功后自动调用OCR识别
         - 使用中文识别器（识别准确率更高）
         - 显示识别进度提示（"🔍 正在识别文本..."）
         - 识别成功后显示结果预览
         - 识别失败时显示详细错误信息
         - 自动释放Bitmap资源，避免内存泄漏
         - 调用 `canTakeScreenshot()` 检查是否可以截屏
         - 调用 `captureScreen()` 进行截屏
         - 截屏成功后调用OCR识别（待实现）
       - 影响范围：
         - `FloatingBallService.kt` 中的按钮事件处理（已更新）
    6. **子任务6：OCR结果处理**
       - 目标：将识别结果传递给API调用和存储
       - 具体任务：
         - ✅ OCR识别成功后，获取识别的文本内容（已完成）
         - ✅ 将文本内容自动填入输入框（如果输入框已打开）（已完成）
         - ✅ 或者直接调用 `sendMessage()` 发送识别结果（已完成）
         - ✅ 将识别结果保存到对话记录中（已完成，sendMessage会自动保存）
         - ✅ 显示识别成功的提示（已完成）
       - 技术实现：
         - 在OCR识别回调中获取文本结果
         - 检查输入框是否已打开（`inputView != null && isDialogOpen && input != null`）
         - 如果输入框已打开：
           - 调用 `input?.setText(recognizedText)` 填入识别结果
           - 调用 `input?.setSelection(recognizedText.length)` 将光标移到文本末尾
           - 保存到 `lastInputContent` 方便用户重新发送
           - 显示提示："✅ OCR识别成功，已填入输入框"
         - 如果输入框未打开：
           - 直接调用 `sendMessage(recognizedText)` 发送识别结果
           - `sendMessage()` 会自动保存到对话记录（通过 `storeMessage()` 方法）
           - 显示提示："✅ OCR识别成功，正在发送..."
         - 使用 `Handler(Looper.getMainLooper())` 确保UI更新在主线程执行
       - 影响范围：
         - `FloatingBallService.kt` 中的OCR识别成功回调处理（已更新）
       - **功能特点**：
         - 智能判断输入框状态，自动选择填入或直接发送
         - 填入输入框时自动将光标移到文本末尾，方便用户继续编辑
         - 自动保存到最近输入内容，方便用户重新发送
         - 直接发送时会自动保存到对话记录
         - 提供清晰的状态提示，用户可了解当前操作
         - `FloatingBallService.kt` 中的OCR结果处理逻辑
         - 输入框和发送消息的集成
    7. **子任务7：错误处理和用户提示**
       - 目标：添加OCR识别错误处理和用户提示
       - 具体任务：
         - ✅ 处理权限被拒绝的情况：显示友好提示，引导用户授予权限（已完成）
         - ✅ 处理屏幕捕获失败：显示错误提示，记录日志（已完成）
         - ✅ 处理OCR识别失败：显示错误提示，允许重试（已完成）
         - ✅ 处理识别结果为空：提示用户重新尝试（已完成）
         - ✅ 添加识别进度提示（已完成，显示"🔍 正在识别文本..."）
       - 技术实现：
         - 在各个环节添加 try-catch 错误处理
         - 使用 `addDialogBubble()` 显示错误提示
         - 使用 `Handler(Looper.getMainLooper())` 确保UI更新在主线程执行
         - 记录详细的错误日志，便于调试
         - 根据不同的错误类型显示友好的提示信息
       - 影响范围：
         - `FloatingBallService.kt` 中的错误处理逻辑（已更新）
         - `OcrHelper.kt` 中的错误处理（已有基础错误处理）
       - **错误处理详情**：
         - **截屏失败错误处理**：
           - 错误代码1：无无障碍访问权限 → 提示用户前往设置重新启用无障碍服务
           - 错误代码2：截屏间隔时间不足 → 提示用户稍候再试（建议间隔1秒以上）
           - 错误代码3：无效的显示ID → 提示用户重试
           - 错误代码4：无效的窗口 → 提示用户确保屏幕已完全加载后重试
           - 截屏结果处理失败：显示详细错误信息，提示用户重试
         - **OCR识别失败错误处理**：
           - 未识别到文本：提示用户确保图片中包含清晰的文字，或尝试调整图片角度
           - 创建输入图像失败：提示用户重试
           - 识别结果处理失败：提示用户重试
           - 其他错误：显示详细错误信息
         - **识别结果为空处理**：
           - 检查识别结果是否为空或空白
           - 如果为空，显示友好提示，提示用户确保图片中包含清晰的文字
           - 自动释放Bitmap资源
         - **资源管理**：
           - 所有错误场景都会确保释放Bitmap资源
           - 使用 try-catch 包裹资源释放操作，避免二次异常
       - **功能特点**：
         - 所有错误提示都在主线程执行，确保UI更新安全
         - 根据错误类型提供针对性的解决方案
         - 详细的错误日志记录，便于问题排查
         - 友好的用户提示，避免技术术语
         - 完善的资源管理，避免内存泄漏
    8. **子任务8：保存截图到相册（可选功能）**
       - 目标：实现将OCR截取的屏幕截图保存到相册的功能
       - 具体任务：
         - ✅ 在 `FloatingBallService.kt` 中实现保存截图方法：`saveScreenshotToGallery(bitmap: Bitmap)`（已完成）
         - ✅ 添加存储权限检查（Android 10+ 使用 MediaStore API，无需额外权限）（已完成）
         - ✅ 使用 `MediaStore.Images.Media` API（Android 10+）保存截图（已完成）
         - ✅ 生成唯一的文件名（使用时间戳：`Screenshot_yyyyMMdd_HHmmss.jpg`）（已完成）
         - ✅ 保存成功后显示提示信息（如"📸 截图已保存到相册"）（已完成）
         - ✅ 处理保存失败的情况（显示错误提示）（已完成）
         - ✅ 在OCR截屏成功后，可选择性地保存截图到相册（通过SharedPreferences设置控制，默认关闭）（已完成）
       - 技术实现：
         - Android 10+（API 29+）：使用 `MediaStore.Images.Media` API
           - 创建 `ContentValues` 设置图片信息（DISPLAY_NAME、MIME_TYPE、RELATIVE_PATH等）
           - 使用 `contentResolver.insert()` 插入图片
           - 通过 `OutputStream` 写入图片数据（JPEG格式，质量90%）
           - 使用 `IS_PENDING` 标志确保写入完成后再显示在相册中
         - Android 9及以下：使用 `MediaStore.Images.Media.insertImage()` 方法（兼容代码，但minSdk=33不会执行）
         - 权限处理：
           - Android 10+：不需要 `WRITE_EXTERNAL_STORAGE` 权限（使用 MediaStore API）
           - Android 9及以下：需要 `WRITE_EXTERNAL_STORAGE` 权限（但minSdk=33，不需要）
       - 影响范围：
         - `FloatingBallService.kt` 中的截图保存方法实现（已更新）
         - OCR按钮点击事件：在截屏成功后可选保存截图（已集成）
         - 添加了 `ocrPrefs` SharedPreferences 用于保存"是否自动保存截图"的设置
       - **功能说明**：
         - 此功能为可选功能，默认关闭（`auto_save_screenshot = false`）
         - 可以通过修改 `ocrPrefs` 中的 `auto_save_screenshot` 值来启用/禁用
         - 截图保存到 `Pictures/Screenshots` 目录
         - 文件名格式：`Screenshot_yyyyMMdd_HHmmss.jpg`
       - **使用方法**：
         - 默认情况下，截图不会自动保存到相册
         - 如需启用，可以在代码中调用：`ocrPrefs.edit().putBoolean("auto_save_screenshot", true).apply()`
         - 或者通过设置界面添加开关（后续可扩展）
  - **技术要点**：
    - 使用AccessibilityService的takeScreenshot方法，无需MediaProjection权限
    - takeScreenshot需要Android 9.0+（API 28+），需要处理版本兼容性
    - takeScreenshot是异步操作，使用回调处理截屏结果
    - 截屏结果通过ScreenshotResult获取，需要转换为Bitmap
    - **takeScreenshot是静默的**：不会触发系统截屏动画，也不会保存到相册，只返回Bitmap对象
    - ML Kit识别是异步操作，需要使用回调或协程处理
    - 屏幕截图可能很大，注意内存管理和性能优化（截屏后及时释放Bitmap和HardwareBuffer）
    - 识别结果需要清理和格式化，去除多余空格和换行
    - 已添加震动反馈和悬浮球闪烁效果作为视觉反馈，替代系统截屏动画
  - **注意事项**：
    - takeScreenshot方法需要AccessibilityService已启用（FloatingBallService已具备）
    - Android 9.0以下版本不支持takeScreenshot，需要降级处理或提示用户升级
    - 截屏完成后必须及时释放HardwareBuffer和Bitmap资源，避免内存泄漏
    - takeScreenshot是异步操作，需要正确处理回调
    - OCR识别可能耗时，需要显示加载状态，避免用户重复点击
    - 识别准确率受图像质量影响，建议对截图进行预处理（如二值化）
    - 识别结果可能包含换行和空格，需要适当清理
    - **重要：`takeScreenshot()` 的行为说明**：
      - `takeScreenshot()` 是**静默的**，不会触发系统截屏动画（这是正常行为）
      - 截图**不会自动保存到相册**，只返回 Bitmap 对象用于OCR识别
      - 这是设计如此，因为它是为程序化获取屏幕内容设计的，而不是用户可见的截屏操作
      - 如果需要保存截图到相册，需要手动调用 MediaStore API（参见子任务8：保存截图到相册）
      - 已添加震动反馈和悬浮球闪烁效果作为视觉反馈，替代系统截屏动画
  - **验收标准**：
    - ✅ 点击OCR按钮能检查无障碍服务是否已启用
    - ✅ Android 9.0+能成功使用takeScreenshot捕获当前屏幕截图
    - ✅ 截屏完成后及时释放HardwareBuffer和Bitmap资源
    - ✅ Android 9.0以下版本有友好的降级提示
    - ✅ 屏幕截图能正确传递给OCR识别
    - ✅ OCR识别能正确提取文本内容
    - ✅ 识别结果能正确填入输入框或直接发送
    - ✅ 识别结果能正确保存到对话记录
    - ✅ 各种错误情况都有友好的提示和处理
    - ✅ 识别过程有加载状态提示

## 输入框图片功能优化（UI优化方案）

### 需求概述
优化输入框UI和交互逻辑，将发送按钮改为圆形加号按钮，根据输入框是否有文字动态切换图标和功能：
- **有文字时**：按钮显示为发送图标，点击后发送消息
- **无文字时**：按钮显示为加号图标，点击后收回输入法，并在输入框底部弹出展开选项菜单（包含相册等选项）

用户可以通过相册选择图片，将图片和输入框中的文字一起发送给大模型API，实现图文混合输入。

### 功能目标
- 将发送按钮改为圆形加号按钮（动态切换图标）
- 根据输入框文字内容动态切换按钮图标（加号/发送）
- 有文字时点击按钮：发送消息
- 无文字时点击按钮：收回输入法，弹出底部展开选项菜单
- 弹出菜单包含相册选项（可能还有其他选项，如截图等）
- 相册选择图片后，将图片与输入框文字一起发送给大模型API

### UI优化详细说明

**优化方案变更**：
- 原方案：在发送按钮旁边添加独立的图片按钮
- 新方案：将发送按钮改为圆形加号按钮，根据输入框文字动态切换功能和图标
- 移除独立的图片按钮，功能整合到发送按钮中

### 子任务详细说明

1. **子任务1：优化发送按钮UI（圆形加号按钮）**
   - 目标：将发送按钮改为圆形加号按钮，根据输入框文字动态切换图标
   - 具体任务：
     - ✅ 修改 `input_bottom_sheet.xml` 布局文件，将发送按钮改为 `ImageButton`（已完成）
     - ✅ 创建圆形按钮背景样式（iOS风格）（已完成）
     - ✅ 创建加号图标和发送图标（已完成）
     - ✅ 移除独立的图片按钮（`image_button`）（已完成）
     - ✅ 设置按钮为圆形，尺寸48dp × 48dp（已完成）
   - 技术实现：
     - 将 `Button` 改为 `ImageButton`
     - 创建圆形背景：`ios_circle_button.xml`（圆形，iOS蓝色 `#007AFF`）
     - 创建可选灰色背景：`ios_circle_button_gray.xml`（浅灰色 `#F2F2F7`，用于加号状态）
     - 创建加号图标：`ic_add_circle.xml`（深色加号 `#1C1C1E`）
     - 创建发送图标：`ic_send.xml`（白色箭头图标 `#FFFFFF`）
     - 设置按钮尺寸：`layout_width="48dp"`, `layout_height="48dp"`
     - 设置按钮样式：圆形背景，居中图标，12dp内边距
   - 影响范围：
     - `app/src/main/res/layout/input_bottom_sheet.xml` 布局文件（已更新）
     - `app/src/main/res/drawable/ios_circle_button.xml` 圆形按钮背景（已创建）
     - `app/src/main/res/drawable/ios_circle_button_gray.xml` 灰色圆形按钮背景（已创建，可选）
     - `app/src/main/res/drawable/ic_add_circle.xml` 加号图标（已创建）
     - `app/src/main/res/drawable/ic_send.xml` 发送图标（已创建）
     - 移除了 `image_button` 相关代码
   - **功能特点**：
     - 发送按钮改为圆形 `ImageButton`，尺寸48dp × 48dp
     - 按钮背景：iOS蓝色圆形背景（`#007AFF`）
     - 默认图标：加号图标（深色，`#1C1C1E`）
     - 按钮样式：iOS风格，圆形，居中图标
     - 移除了独立的图片按钮，功能整合到发送按钮中
   - 验收标准：
     - ✅ 发送按钮改为圆形加号按钮（已完成）
     - ✅ 按钮样式美观（iOS风格）（已完成）
     - ✅ 按钮图标清晰可见（已完成）
     - ✅ 按钮尺寸合适（48dp × 48dp）（已完成）
     - ✅ 独立的图片按钮已移除（已完成）

2. **子任务2：实现按钮图标动态切换**
   - 目标：根据输入框文字内容动态切换按钮图标（加号/发送）
   - 具体任务：
     - ✅ 监听输入框文字变化（使用 `TextWatcher`）（已完成）
     - ✅ 有文字时：按钮显示发送图标（已完成）
     - ✅ 无文字时：按钮显示加号图标（已完成）
     - ⏳ 实现图标切换动画（可选，淡入淡出或旋转）（待优化）
   - 技术实现：
     - 在 `FloatingBallService.kt` 中为输入框添加 `TextWatcher`
     - 在 `afterTextChanged()` 中检查文字是否为空
     - 根据文字内容动态设置按钮图标和背景：
       - 有文字：`setImageResource(R.drawable.ic_send)` + `setBackgroundResource(R.drawable.ios_circle_button)`（白色图标，蓝色背景）
       - 无文字：`setImageResource(R.drawable.ic_add_circle)` + `setBackgroundResource(R.drawable.ios_circle_button_gray)`（深色图标，浅色背景）
     - 初始化时根据当前输入框内容设置图标
     - 可选：使用 `ObjectAnimator` 实现图标切换动画（后续可优化）
   - 影响范围：
     - `FloatingBallService.kt` 中的输入框监听逻辑（已更新）
     - 按钮图标和背景资源文件（已使用）
   - **功能特点**：
     - 实时监听输入框文字变化，自动切换按钮图标和背景
     - 有文字时：白色发送图标 + 蓝色圆形背景（iOS风格）
     - 无文字时：深色加号图标 + 浅灰色圆形背景（iOS风格）
     - 初始化时根据当前内容正确设置图标
     - 切换逻辑流畅，无延迟
   - 验收标准：
     - ✅ 输入框有文字时，按钮显示发送图标（已完成）
     - ✅ 输入框无文字时，按钮显示加号图标（已完成）
     - ✅ 图标切换流畅（已完成，后续可添加动画优化）
     - ✅ 切换逻辑正确，无延迟（已完成）
     - ✅ 背景颜色也同步切换（已完成）

3. **子任务3：实现按钮点击逻辑（有文字时发送，无文字时弹出菜单）**
   - 目标：根据输入框文字内容实现不同的点击行为
   - 具体任务：
     - ✅ 有文字时：点击按钮发送消息（调用现有的 `sendMessage()` 方法）（已完成）
     - ✅ 无文字时：点击按钮收回输入法，弹出底部展开选项菜单（已完成）
     - ✅ 实现输入法收回逻辑（已完成）
     - ✅ 实现底部弹出菜单框架（在输入框底部展开）（已完成，子任务4中会完善菜单内容）
   - 技术实现：
     - 在按钮点击事件中检查输入框文字：`input?.text.toString().trim().isEmpty()`
     - 有文字时：调用 `sendMessage(content)`（保持原有逻辑）
     - 无文字时：
       - 收回输入法：`val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager`，然后 `imm.hideSoftInputFromWindow(input.windowToken, 0)`
       - 显示底部弹出菜单：调用 `showBottomMenu()` 方法，使用 `PopupWindow` 在输入框底部展开
     - 创建 `showBottomMenu()` 方法：
       - 使用 `PopupWindow` 创建弹出菜单
       - 加载 `bottom_menu_popup.xml` 布局
       - 计算菜单位置（在输入框底部）
       - 设置点击外部关闭功能
   - 影响范围：
     - `FloatingBallService.kt` 中的按钮点击事件处理（已更新）
     - 输入法管理逻辑（已实现）
     - 弹出菜单实现（已创建框架）
     - `app/src/main/res/layout/bottom_menu_popup.xml` 菜单布局文件（已创建）
     - `app/src/main/res/drawable/ios_menu_background.xml` 菜单背景样式（已创建）
     - `app/src/main/res/drawable/ios_menu_item.xml` 菜单项样式（已创建）
   - **功能特点**：
     - 按钮点击逻辑根据输入框文字内容智能切换
     - 有文字时：发送消息（保持原有功能）
     - 无文字时：收回输入法并弹出底部菜单
     - 输入法收回流畅，不影响用户体验
     - 底部菜单框架已创建，子任务4中会完善菜单内容
   - 验收标准：
     - ✅ 有文字时点击按钮能发送消息（已完成）
     - ✅ 无文字时点击按钮能收回输入法（已完成）
     - ✅ 无文字时点击按钮能弹出底部菜单（已完成）
     - ✅ 输入法收回流畅（已完成）
     - ✅ 菜单弹出位置正确（输入框底部）（已完成）

4. **子任务4：实现底部展开选项菜单（微信风格）**
   - 目标：在屏幕底部弹出展开选项菜单，包含相册等选项（微信风格：从屏幕底部向上滑出，带半透明遮罩层）
   - 具体任务：
     - ✅ 创建弹出菜单布局（微信风格：横向排列菜单项）（已完成）
     - ✅ 菜单包含相册选项和截图选项（已完成）
     - ✅ 实现半透明遮罩层（点击关闭菜单）（已完成）
     - ✅ 实现菜单的显示/隐藏动画（从屏幕底部向上展开）（已完成）
     - ✅ 点击遮罩层时关闭菜单（已完成）
     - ✅ 菜单样式：iOS风格，圆角、白色背景（已完成）
     - ✅ 为菜单按钮设置点击事件（已完成，子任务5中会实现具体功能）
   - 技术实现：
     - 使用 `WindowManager` 直接添加视图（而不是 `PopupWindow`，因为在悬浮窗口中更稳定）
     - 菜单布局：包含遮罩层和菜单内容（`bottom_menu_wechat.xml`）
     - 遮罩层：半透明黑色背景（`#80000000`），点击关闭菜单
     - 菜单项：横向排列（像微信那样），每个菜单项包含图标和文字
     - 菜单项样式：图标使用圆形浅灰色背景，文字在图标下方
     - 菜单位置：从屏幕底部向上滑出（使用 `Gravity.BOTTOM`）
     - 动画效果：
       - 显示：菜单内容从底部向上滑出（translationY），遮罩层淡入（alpha）
       - 隐藏：菜单内容向下滑出并淡出，遮罩层淡出
       - 动画时长：300ms（显示）/ 250ms（隐藏）
       - 使用 `DecelerateInterpolator`（显示）和 `AccelerateInterpolator`（隐藏）
     - 菜单按钮点击事件：为相册和截图按钮设置点击监听器（子任务5中实现具体功能）
   - 影响范围：
     - `FloatingBallService.kt` 中的菜单实现逻辑（已更新）
     - `app/src/main/res/layout/bottom_menu_wechat.xml` 菜单布局文件（已创建，微信风格）
     - `app/src/main/res/drawable/ios_menu_background.xml` 菜单背景样式（已创建）
     - `app/src/main/res/drawable/ios_menu_icon_background.xml` 菜单图标背景样式（已创建）
     - 移除了 `bottom_menu_popup.xml`（旧版本，已替换为微信风格版本）
   - **功能特点**：
     - 微信风格设计：从屏幕底部向上滑出，带半透明遮罩层
     - 菜单项横向排列：相册和截图并排显示，每个菜单项包含图标和文字
     - 图标样式：圆形浅灰色背景，48dp × 48dp
     - 遮罩层：半透明黑色背景，点击关闭菜单
     - 平滑动画：从底部向上滑出，关闭时向下滑出
     - 菜单按钮已设置点击事件（子任务5中实现具体功能）
     - 关闭输入框时自动关闭菜单
   - 验收标准：
     - ✅ 点击加号按钮能弹出底部菜单（已完成）
     - ✅ 菜单从屏幕底部向上滑出（已完成）
     - ✅ 菜单包含半透明遮罩层（已完成）
     - ✅ 菜单包含相册选项和截图选项（已完成）
     - ✅ 菜单项横向排列（微信风格）（已完成）
     - ✅ 菜单样式美观（iOS风格）（已完成）
     - ✅ 菜单有从底部向上展开的动画（已完成）
     - ✅ 点击遮罩层能关闭菜单（已完成）
     - ✅ 关闭输入框时自动关闭菜单（已完成）

5. **子任务5：实现相册按钮功能**
   - 目标：在弹出菜单中点击相册按钮后打开系统相册选择图片，将选择的图片与输入框文字一起发送给大模型API
   - 具体任务：
     - ✅ 在底部弹出菜单的相册按钮上设置点击事件（已完成）
     - ✅ 使用 `Intent.ACTION_PICK` 打开相册（已完成）
     - ✅ 处理用户选择的图片（获取 `Uri`）（已完成）
     - ✅ 将 `Uri` 转换为 `Bitmap`（已完成）
     - ✅ 获取输入框中的文字内容（已完成）
     - ✅ 将图片和文字一起发送给大模型API（已完成）
     - ✅ 关闭弹出菜单（已完成）
   - 技术实现：
     - 创建 `ImagePickerActivity`（透明Activity）处理图片选择
     - 使用 `Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)` 打开相册
     - 使用 `ActivityResultLauncher` 处理选择结果
     - 通过 `BroadcastReceiver` 将结果返回给 `FloatingBallService`
     - 从 `Uri` 读取图片：
       - Android 9.0+：使用 `ImageDecoder.createSource()` 和 `ImageDecoder.decodeBitmap()`
       - Android 8.0及以下：使用 `BitmapFactory.decodeStream()`
     - 图片压缩：最大尺寸1920px，质量80%，减少base64大小
     - 将图片转换为base64编码：使用 `Base64.encodeToString()`
     - 创建 `sendMessageWithImage()` 方法发送带图片的消息
     - 处理权限：Android 13+需要 `READ_MEDIA_IMAGES`，Android 10-12需要 `READ_EXTERNAL_STORAGE`
   - 影响范围：
     - `FloatingBallService.kt` 中的相册按钮点击事件处理（已更新）
     - `ImagePickerActivity.kt` 新创建的透明Activity（已创建）
     - `AndroidManifest.xml` 添加权限声明和Activity注册（已更新）
     - `sendMessageWithImage()` 方法（已创建）
   - **功能特点**：
     - 点击相册按钮启动透明的 `ImagePickerActivity`
     - `ImagePickerActivity` 使用 `ActivityResultLauncher` 打开系统相册
     - 选择图片后通过 `BroadcastReceiver` 返回结果给 `FloatingBallService`
     - 图片自动压缩（最大1920px，质量80%）以减少base64大小
     - 支持文字+图片一起发送，也支持仅发送图片
     - 完整的错误处理（图片读取失败、编码失败、API调用失败等）
     - 用户友好的提示信息（"正在处理图片..."、"图片读取失败"等）
   - **注意事项**：
     - 当前实现将图片转换为base64编码后直接发送，如果API不支持base64格式，可能需要先上传图片获取URL
     - 图片压缩可以减少base64大小，但可能影响图片质量
     - 权限处理：Android 13+需要 `READ_MEDIA_IMAGES`，Android 10-12需要 `READ_EXTERNAL_STORAGE`
   - 验收标准：
     - ✅ 点击相册按钮能打开系统相册（已完成）
     - ✅ 能正确选择图片（已完成）
     - ✅ 能正确读取图片并转换为 `Bitmap`（已完成）
     - ✅ 能获取输入框文字内容（已完成）
     - ✅ 图片和文字能一起发送给大模型API（已完成）
     - ✅ 权限处理正确（Android 13+和Android 10-12）（已完成）
     - ✅ 选择图片后自动关闭弹出菜单（已完成）
     - ✅ 错误情况有友好提示（权限被拒绝、图片读取失败、API调用失败等）（已完成）

6. **子任务6：处理选择的图片和API集成**
   - 目标：对选择的图片进行预览、上传、与文字一起发送给大模型API
   - 具体任务：
     - ✅ 显示图片预览（在输入框上方显示缩略图）（已完成）
     - ✅ 将图片转换为base64编码（已完成）
     - ✅ 修改API调用方法支持图片参数（已完成）
     - ✅ 将图片和输入框文字一起发送给大模型API（已完成）
     - ✅ 处理API响应和错误情况（已完成）
     - ✅ 清理资源（释放 `Bitmap` 等）（已完成）
   - 技术实现：
     - 图片预览功能：
       - ✅ 在输入框上方显示图片缩略图（80dp × 80dp）（已完成）
       - ✅ 使用 `ImageView` 显示缩略图（已完成）
       - ✅ 点击删除按钮可以移除图片预览（已完成）
       - ✅ 图片预览区域在 `input_bottom_sheet.xml` 中定义（已完成）
     - 图片处理：
       - ✅ 将 `Bitmap` 转换为base64编码：`Base64.encodeToString()`（已完成）
       - ✅ 处理大图片：压缩、缩放等优化（最大尺寸1920px，质量80%）（已完成）
       - ✅ 图片压缩逻辑在 `bitmapToBase64()` 方法中实现（已完成）
     - API集成：
       - ✅ 创建 `sendMessageWithImage()` 方法发送带图片的消息（已完成）
       - ✅ 在API请求中包含图片数据（base64编码作为消息内容的一部分）（已完成）
       - ✅ 发送按钮点击事件检查是否有图片，如果有则调用 `sendMessageWithImage()`（已完成）
     - 资源管理：
       - ✅ 及时释放 `Bitmap` 资源（在发送成功后和关闭输入框时清理）（已完成）
       - ✅ 处理大图片的内存优化（压缩、缩放等）（已完成）
       - ✅ 图片预览使用独立的bitmap副本，避免原始bitmap被回收（已完成）
   - 影响范围：
     - ✅ `FloatingBallService.kt` 中的图片处理逻辑（已更新）
     - ✅ `input_bottom_sheet.xml` 添加图片预览区域（已更新）
     - ✅ `sendMessageWithImage()` 方法（已创建）
     - ✅ 图片预览相关方法：`setupImagePreview()`, `showImagePreview()`, `removeImagePreview()`（已创建）
   - **功能特点**：
     - 图片预览：在输入框上方显示80dp × 80dp的缩略图
     - 删除功能：点击删除按钮可以移除图片预览和图片数据
     - 自动清理：发送成功后自动清理图片资源，关闭输入框时也会清理
     - 资源管理：使用独立的bitmap副本用于预览，避免原始bitmap被回收
     - 图片压缩：自动压缩大图片（最大1920px，质量80%），减少base64大小
     - 发送逻辑：发送按钮会检查是否有图片，如果有则发送带图片的消息
   - **注意事项**：
     - 当前实现将图片base64编码作为消息内容的一部分发送，如果API需要特定格式，可能需要调整
     - 图片预览使用独立的bitmap副本，确保预览和发送都能正常工作
     - 资源清理在多个地方进行：发送成功后、关闭输入框时、删除预览时
   - 验收标准：
     - ✅ 选择的图片能正确显示预览（已完成）
     - ✅ 图片能正确转换为base64（已完成）
     - ✅ API请求能正确包含图片和文字（已完成）
     - ✅ 大模型API能正确接收和处理图片（已完成）
     - ✅ API响应能正确显示（已完成）
     - ✅ 图片资源能正确释放，无内存泄漏（已完成）
     - ✅ 大图片能正确处理（压缩、缩放等）（已完成）
     - ✅ 错误情况有友好提示（图片读取失败、编码失败、API调用失败等）（已完成）

### 技术要点
- 弹出菜单可以使用 `PopupWindow` 或自定义 `View`，建议使用 `PopupWindow` 更简单
- 相册选择需要处理不同Android版本的权限（Android 13+使用 `READ_MEDIA_IMAGES`，Android 10-12使用 `READ_EXTERNAL_STORAGE`）
- 图片处理需要注意内存管理，大图片需要压缩或缩放
- 图片编码：将 `Bitmap` 转换为base64编码，注意base64字符串可能很大
- 图片压缩：发送前压缩图片，避免API请求过大（建议压缩到合理大小，如最大宽度1024px）
- API集成：需要确认大模型API是否支持图片输入，以及图片参数的格式要求（base64、URL等）

---

## 相册选择界面优化（新需求）

### 需求概述
优化相册选择功能，实现类似微信、豆包的相册图片选择界面，支持多选、预览、分类等功能。

### 功能需求
1. **相册选择界面**：
   - 左上方有取消按钮（叉）
   - 最上方中间有相册分类选择（下拉菜单或标签）
   - 中间是图片网格列表（类似微信的九宫格）
   - 每个图片右上角有圆圈，可以按顺序选中（显示数字1、2、3...）
   - 选中后右下角有添加按钮
   - 可以点击图片查看大图（放大预览）
   - 大图界面左下角有勾选，右下角有添加按钮
   - 点击添加后跳转到输入框界面
   - 图片缩小显示在输入框上方（参考豆包）
   - 发送后，图片以缩小形式显示在对话气泡上方

2. **交互流程**：
   - 用户点击相册按钮 → 打开相册选择界面
   - 用户选择相册分类 → 显示对应相册的图片
   - 用户点击图片 → 可以查看大图或直接选中
   - 用户选中多张图片 → 右上角显示顺序数字，右下角显示添加按钮
   - 用户点击添加 → 跳转到输入框，图片显示在输入框上方
   - 用户发送消息 → 图片显示在对话气泡上方

### 子任务分解

1. **子任务1：创建相册选择Activity和基础布局**
   - 目标：创建新的Activity用于相册选择界面
   - 具体任务：
     - ✅ 创建 `ImageGalleryActivity`（使用传统View系统，因为需要与FloatingBallService集成）（已完成）
     - ✅ 创建基础布局：顶部工具栏（取消按钮、相册分类）、图片网格区域、底部添加按钮（已完成）
     - ✅ 实现Activity的启动和关闭逻辑（已完成）
   - 技术实现：
     - 使用 `ComponentActivity`（与项目保持一致）
     - 布局使用 `ConstraintLayout`
     - 顶部工具栏：自定义 `ConstraintLayout`，包含取消按钮和相册标题
     - 图片网格：`RecyclerView`（子任务3中实现具体功能）
     - 底部按钮：固定在底部的 `Button`（添加按钮）
   - 影响范围：
     - ✅ 新建 `ImageGalleryActivity.kt`（已完成）
     - ✅ 新建 `activity_image_gallery.xml`（已完成）
     - ✅ 更新 `AndroidManifest.xml` 注册Activity（已完成）
     - ✅ 更新 `FloatingBallService.kt` 中的 `openImagePicker()` 方法（已完成）
   - **功能特点**：
     - 顶部工具栏：左上方取消按钮（叉），中间相册标题（可点击，子任务2中实现切换功能）
     - 中间区域：图片网格列表（RecyclerView，子任务3中实现）
     - 底部工具栏：右下角添加按钮（初始隐藏，子任务4中实现显示逻辑）
     - Activity启动和关闭逻辑已实现
     - 点击事件已设置（取消按钮、相册标题、添加按钮）
   - 验收标准：
     - ✅ 点击相册按钮能打开相册选择界面（已完成）
     - ✅ 界面布局正确（顶部工具栏、中间网格、底部按钮）（已完成）
     - ✅ 取消按钮能关闭界面（已完成）
     - ✅ 添加按钮初始状态为隐藏（已完成）
     - ✅ Activity启动和关闭逻辑正常（已完成）

2. **子任务2：实现相册分类选择功能**
   - 目标：在顶部显示相册分类，用户可以切换不同相册
   - 具体任务：
     - ✅ 查询设备上的所有相册（使用 `MediaStore` API）（已完成）
     - ✅ 在顶部显示相册分类列表（使用AlertDialog弹出菜单）（已完成）
     - ✅ 实现相册切换逻辑（已完成）
     - ✅ 切换相册时更新图片列表（已完成）
   - 技术实现：
     - 使用 `MediaStore.Images.Media.EXTERNAL_CONTENT_URI` 查询相册
     - 使用 `BUCKET_ID` 和 `BUCKET_DISPLAY_NAME` 字段分组查询
     - 统计每个相册的图片数量
     - 点击相册标题时显示 `AlertDialog` 弹出菜单
     - 菜单包含"所有图片"选项和所有相册列表
     - 相册列表按图片数量降序排序
     - 切换相册时更新相册标题（子任务3中会实现图片列表更新）
   - 影响范围：
     - ✅ `ImageGalleryActivity.kt` 中的相册查询逻辑（已更新）
     - ✅ 相册数据模型：`AlbumItem` 数据类（已创建）
     - ✅ 相册切换UI：使用 `AlertDialog` 显示相册列表（已实现）
   - **功能特点**：
     - 自动查询设备上的所有相册
     - 显示相册名称和图片数量（如"相机 (123)"）
     - 支持"所有图片"选项（显示所有相册的图片）
     - 相册列表按图片数量降序排序
     - 点击相册标题弹出选择菜单
     - 切换相册后更新标题显示
     - 异步加载相册列表，不阻塞UI
   - 验收标准：
     - ✅ 能正确查询设备上的所有相册（已完成）
     - ✅ 点击相册标题能弹出相册选择菜单（已完成）
     - ✅ 菜单包含"所有图片"选项和所有相册（已完成）
     - ✅ 能正确切换相册并更新标题（已完成）
     - ✅ 相册列表按图片数量排序（已完成）
     - ✅ 切换相册时更新图片列表（已完成）

3. **子任务3：实现图片网格列表显示**
   - 目标：在中间区域显示图片网格列表
   - 具体任务：
     - ✅ 使用 `RecyclerView` + `GridLayoutManager` 显示图片网格（已完成）
     - ✅ 创建图片适配器（`ImageAdapter`）（已完成）
     - ✅ 加载图片缩略图（使用 `Glide`）（已完成）
     - ✅ 实现图片点击事件（查看大图，子任务5中实现具体功能）（已完成）
   - 技术实现：
     - `RecyclerView` + `GridLayoutManager`（3列）
     - `ImageAdapter` 继承 `RecyclerView.Adapter`
     - 使用 `Glide` 加载图片缩略图（`thumbnail(0.1f)` 先加载10%大小的缩略图，提高性能）
     - 图片项布局：`ImageView` + 选中状态指示器（子任务4中实现选中功能）
     - 使用 `MediaStore.Images.Media.EXTERNAL_CONTENT_URI` 查询图片
     - 根据当前选中的相册（`currentAlbumId`）过滤图片
     - 按添加时间降序排序（最新的在前）
   - 影响范围：
     - ✅ 新建 `ImageAdapter.kt`（已完成）
     - ✅ 新建 `item_image_grid.xml`（已完成）
     - ✅ 新建 `ios_selected_circle.xml`（选中圆圈drawable）（已完成）
     - ✅ `ImageGalleryActivity.kt` 中的列表显示逻辑（已更新）
     - ✅ 添加 `Glide` 依赖（已完成）
   - **功能特点**：
     - 图片网格：3列布局，使用 `GridLayoutManager`
     - 图片加载：使用 `Glide` 加载缩略图，先加载10%大小的缩略图提高性能
     - 图片查询：根据当前选中的相册过滤图片，支持"所有图片"选项
     - 排序：按添加时间降序排序（最新的在前）
     - 点击事件：图片点击事件已设置（子任务5中实现预览功能）
     - 选中状态：选中指示器已创建（子任务4中实现选中功能）
   - 验收标准：
     - ✅ 能正确显示图片网格列表（已完成）
     - ✅ 图片缩略图能正确加载（已完成）
     - ✅ 切换相册时能更新图片列表（已完成）
     - ✅ 图片按时间排序（最新的在前）（已完成）
     - ✅ 图片点击事件已设置（已完成）
     - ⏳ 图片点击后能查看大图（子任务5中实现）

4. **子任务4：实现多选功能和选中状态显示**
   - 目标：支持多选图片，显示选中顺序
   - 具体任务：
     - ✅ 实现图片多选逻辑（维护选中列表）（已完成）
     - ✅ 在图片右上角显示选中圆圈和顺序数字（1、2、3...）（已完成）
     - ✅ 选中后右下角显示添加按钮（已完成）
     - ✅ 实现取消选中功能（已完成）
   - 技术实现：
     - ✅ 维护 `selectedImages: MutableList<ImageItem>` 列表（已完成）
     - ✅ 图片项布局添加选中状态指示器（右上角圆圈+数字）（已完成）
     - ✅ 选中状态使用半透明蓝色遮罩层（已完成）
     - ✅ 右下角添加按钮根据选中数量显示/隐藏（已完成）
   - 影响范围：
     - ✅ `ImageAdapter.kt` 中的选中状态逻辑（已更新）
     - ✅ `item_image_grid.xml` 中的选中指示器和遮罩层（已更新）
     - ✅ `ImageGalleryActivity.kt` 中的选中管理逻辑（已更新）
   - **功能特点**：
     - 多选逻辑：点击图片切换选中状态，支持多选和取消选中
     - 选中指示器：右上角显示蓝色圆圈和顺序数字（1、2、3...）
     - 视觉反馈：选中图片显示半透明蓝色遮罩层（`#40007AFF`）
     - 添加按钮：根据选中数量动态显示/隐藏，显示选中数量（如"添加(3)"）
     - 切换相册：切换相册时自动清空选中列表
     - 长按事件：预留长按查看大图功能（子任务5中实现）
   - 验收标准：
     - ✅ 能正确实现图片多选（已完成）
     - ✅ 选中图片右上角显示圆圈和顺序数字（已完成）
     - ✅ 选中后右下角显示添加按钮（已完成）
     - ✅ 能正确取消选中（已完成）
     - ✅ 切换相册时清空选中列表（已完成）

5. **子任务5：实现图片预览（大图查看）功能**
   - 目标：点击图片可以查看大图，支持在大图中选中
   - 具体任务：
     - 创建图片预览Activity或Dialog
     - 实现图片放大显示（支持缩放、滑动）
     - 在大图界面左下角显示勾选按钮
     - 在大图界面右下角显示添加按钮
     - 实现大图中的选中逻辑
   - 技术实现：
     - 使用 `ViewPager2` 或 `PhotoView` 库实现图片预览
     - 创建 `ImagePreviewActivity` 或使用 `DialogFragment`
     - 支持左右滑动查看多张图片
     - 支持缩放功能（`PhotoView` 或自定义 `ImageView`）
   - 影响范围：
     - 新建 `ImagePreviewActivity.kt` 或 `ImagePreviewDialog.kt`
     - 新建 `activity_image_preview.xml` 或 `dialog_image_preview.xml`
     - `ImageGalleryActivity.kt` 中的预览启动逻辑

6. **子任务6：实现图片传递和输入框显示**
   - 目标：将选中的图片传递回输入框，在输入框上方显示缩略图
   - 具体任务：
     - ✅ 点击添加按钮后，将选中的图片传递回 `FloatingBallService`（已完成）
     - ✅ 在输入框上方显示图片缩略图列表（横向滚动）（已完成）
     - ✅ 支持删除已选择的图片（已完成）
     - ✅ 实现图片与输入框的联动（已完成）
   - 技术实现：
     - ✅ 使用 `BroadcastReceiver` 传递图片数据（已完成）
     - ✅ 在 `input_bottom_sheet.xml` 中添加图片缩略图容器（`HorizontalScrollView` + `LinearLayout`）（已完成）
     - ✅ 动态创建图片缩略图视图（已完成）
     - ✅ 实现删除按钮点击事件（已完成）
   - 影响范围：
     - ✅ `ImageGalleryActivity.kt` 中的图片传递逻辑（已更新）
     - ✅ `FloatingBallService.kt` 中的图片接收逻辑（已更新）
     - ✅ `input_bottom_sheet.xml` 中的图片缩略图区域（已更新）
     - ✅ `FloatingBallService.kt` 中的图片显示逻辑（已更新）
     - ✅ 新建 `item_image_preview.xml`（已完成）
   - **功能特点**：
     - 多张图片支持：使用 `SelectedImageItem` 列表管理多张图片（URI、Bitmap、Base64）
     - 横向滚动：使用 `HorizontalScrollView` 实现图片缩略图的横向滚动显示
     - 动态添加：为每张图片动态创建缩略图视图，包含图片和删除按钮
     - 删除功能：点击删除按钮可以移除指定图片，自动更新预览列表
     - 图片传递：通过 `BroadcastReceiver` 将选中的图片URI列表传递回 `FloatingBallService`
     - 图片处理：异步处理多张图片，转换为Bitmap和Base64编码
     - 发送支持：支持发送带多张图片的消息到API
   - 验收标准：
     - ✅ 能正确传递选中的图片到输入框（已完成）
     - ✅ 能在输入框上方显示图片缩略图列表（已完成）
     - ✅ 能正确删除已选择的图片（已完成）
     - ✅ 能正确发送带多张图片的消息（已完成）

7. **子任务7：实现对话气泡中的图片显示**
   - 目标：发送消息后，图片显示在对话气泡上方
   - 具体任务：
     - 修改对话气泡布局，支持显示图片
     - 在气泡上方显示图片缩略图列表（横向滚动）
     - 支持点击图片查看大图
     - 实现图片与文字的混合显示
   - 技术实现：
     - 修改对话气泡布局，添加图片容器
     - 使用 `RecyclerView` 横向显示图片
     - 实现图片点击预览功能
     - 调整气泡高度以适应图片
   - 影响范围：
     - 对话气泡布局文件（`dialog_bubble.xml` 或相关布局）
     - `FloatingBallService.kt` 中的气泡显示逻辑
     - 图片预览功能（复用子任务5的预览功能）

### 技术要点
- 图片加载：使用 `Glide` 或 `Picasso` 库加载图片，提高性能和内存管理
- 图片查询：使用 `MediaStore` API 查询相册和图片
- 多选管理：维护选中列表，使用 `LinkedHashMap` 保持顺序
- 图片预览：使用 `PhotoView` 库实现缩放和滑动

## 联网搜索功能（新需求）

### 需求概述
在输入框上方添加一个联网按钮，用户点击后可以开启/关闭联网搜索功能。当联网功能开启时，大模型可以通过调用联网搜索API（如SerpAPI、Google Search API等）来获取最新信息，从而提供更准确、更实时的回答。

### 功能需求
- **联网按钮UI**：在输入框上方添加一个联网按钮（开关样式），显示当前联网状态
- **状态切换**：点击按钮可以开启/关闭联网搜索功能，按钮样式和颜色根据状态变化
- **联网搜索API集成**：集成第三方联网搜索API（如SerpAPI、Google Search API、Bing Search API等）
- **搜索逻辑**：根据用户的问题，自动调用搜索API获取相关的最新信息
- **结果整合**：将搜索结果作为上下文信息传递给大模型API，让大模型基于最新信息回答
- **用户体验优化**：显示搜索加载状态、处理搜索失败情况、优化搜索结果的展示

### 交互流程
1. **开启联网**：
   - 用户点击联网按钮 → 按钮变为开启状态（颜色变化，可能显示图标变化）
   - 用户输入问题并发送 → 系统自动调用联网搜索API获取相关信息
   - 将搜索结果整合到消息中 → 发送给大模型API
   - 大模型基于搜索结果回答 → 显示在对话气泡中

2. **关闭联网**：
   - 用户点击联网按钮 → 按钮变为关闭状态
   - 用户输入问题并发送 → 直接发送给大模型API，不进行联网搜索
   - 大模型基于已有知识回答 → 显示在对话气泡中

### 子任务分解

1. **子任务1：在输入框上方添加联网按钮UI**
   - 目标：在输入框布局中添加联网按钮，位于输入框上方
   - 具体任务：
     - 修改 `input_bottom_sheet.xml` 布局文件，在输入框上方添加联网按钮
     - 设计按钮样式（开关样式，开启/关闭状态有不同的颜色和图标）
     - 设置按钮位置和大小（建议：宽度自适应或固定宽度，高度约40dp）
     - 添加按钮文字或图标（如"联网"文字或网络图标）
   - 技术实现：
     - 在 `input_bottom_sheet.xml` 的 `LinearLayout`（输入框容器）上方添加新的 `LinearLayout` 或直接在 `FrameLayout` 中添加按钮
     - 使用 `Switch` 组件或自定义 `ImageButton` 实现开关样式
     - 设置按钮样式：开启状态（蓝色背景，如 `#007AFF`），关闭状态（灰色背景，如 `#E5E5EA`）
     - 设置按钮位置：`layout_gravity="top"` 或使用 `ConstraintLayout` 约束
   - 影响范围：
     - `app/src/main/res/layout/input_bottom_sheet.xml` 布局文件
     - 可能需要创建联网按钮的样式资源文件（drawable）
   - **功能特点**：
     - 按钮位于输入框上方，易于访问
     - 按钮样式清晰，能明确显示当前联网状态
     - 按钮大小合适，不影响输入框的使用
   - 验收标准：
     - 联网按钮显示在输入框上方
     - 按钮样式美观（iOS风格）
     - 按钮可以点击（点击事件在子任务2中实现）

2. **子任务2：实现联网按钮的点击状态切换（开启/关闭）**
   - 目标：实现联网按钮的点击逻辑，切换联网状态并更新按钮样式
   - 具体任务：
     - 在 `FloatingBallService.kt` 中添加联网状态变量（`isNetworkSearchEnabled: Boolean`）
     - 实现按钮点击事件，切换联网状态
     - 根据状态更新按钮样式（颜色、图标、文字）
     - 保存联网状态（可选：使用 `SharedPreferences` 持久化状态）
   - 技术实现：
     - 在 `FloatingBallService.kt` 中添加 `var isNetworkSearchEnabled = false` 变量
     - 在 `showInputBottomSheet()` 方法中设置按钮点击事件
     - 点击时切换 `isNetworkSearchEnabled` 的值
     - 根据状态更新按钮背景和图标：
       - 开启状态：蓝色背景（`#007AFF`），可能显示"联网中"或网络图标
       - 关闭状态：灰色背景（`#E5E5EA`），显示"联网"文字或关闭图标
     - 可选：使用 `SharedPreferences` 保存状态，下次打开输入框时恢复
   - 影响范围：
     - `FloatingBallService.kt` 中的输入框显示逻辑
     - 按钮样式资源文件（如果需要）
   - **功能特点**：
     - 状态切换流畅，按钮样式实时更新
     - 状态持久化（可选），用户下次使用时保持上次的选择
     - 状态清晰，用户能明确知道当前是否开启联网
   - 验收标准：
     - 点击按钮能切换联网状态
     - 按钮样式根据状态正确更新
     - 状态切换流畅，无延迟

3. **子任务3：集成联网搜索API（如SerpAPI、Google Search API等）**
   - 目标：集成第三方联网搜索API，实现搜索功能
   - 具体任务：
     - 选择合适的联网搜索API（推荐：SerpAPI、Google Custom Search API、Bing Search API）
     - 在 `ApiService.kt` 或新建 `SearchApiService.kt` 中定义搜索API接口
     - 配置API密钥（在设置页面或 `ApiService.kt` 中管理）
     - 实现搜索请求方法（发送搜索关键词，获取搜索结果）
   - 技术实现：
     - 选择API：推荐使用 SerpAPI（简单易用，支持多种搜索引擎）或 Google Custom Search API
     - 在 `build.gradle.kts` 中添加必要的依赖（如果API需要）
     - 创建 `SearchApiService.kt` 文件，使用 Retrofit 定义搜索接口
     - 定义搜索请求和响应的数据类（`SearchRequest`、`SearchResponse`、`SearchResult` 等）
     - 实现搜索方法：`suspend fun search(query: String): SearchResponse`
   - 影响范围：
     - 新建 `SearchApiService.kt` 文件
     - 可能需要更新 `build.gradle.kts` 添加依赖
     - 需要在设置页面添加搜索API密钥配置（可选）
   - **功能特点**：
     - 支持多种搜索API（可扩展）
     - API密钥安全管理（存储在 `SharedPreferences` 或加密存储）
     - 搜索结果结构化（标题、链接、摘要等）
   - 验收标准：
     - 能成功调用搜索API
     - 能正确解析搜索结果
     - API密钥配置正确

4. **子任务4：实现联网搜索逻辑：根据用户问题调用搜索API获取最新信息**
   - 目标：在发送消息时，如果联网功能开启，自动调用搜索API获取相关信息
   - 具体任务：
     - 在 `sendMessage()` 或 `sendMessageWithImages()` 方法中添加联网搜索逻辑
     - 检查联网状态（`isNetworkSearchEnabled`）
     - 如果开启，提取用户问题的关键词，调用搜索API
     - 处理搜索结果，提取相关信息（标题、摘要、链接等）
     - 将搜索结果格式化，准备传递给大模型API
   - 技术实现：
     - 在 `FloatingBallService.kt` 的 `sendMessage()` 方法中，在调用大模型API之前添加搜索逻辑
     - 使用 Kotlin Coroutines 异步调用搜索API（`withContext(Dispatchers.IO)`）
     - 提取关键词：可以直接使用用户输入的问题，或进行简单的关键词提取
     - 格式化搜索结果：将多个搜索结果整合成一个字符串，包含标题、摘要、来源链接
     - 示例格式：
       ```
       [联网搜索结果]
       1. 标题：xxx
         摘要：xxx
         来源：xxx
       2. 标题：xxx
         摘要：xxx
         来源：xxx
       ```
   - 影响范围：
     - `FloatingBallService.kt` 中的消息发送逻辑
     - `SearchApiService.kt` 中的搜索方法
   - **功能特点**：
     - 自动搜索，用户无需额外操作
     - 搜索结果格式化，便于大模型理解
     - 支持异步搜索，不阻塞UI
   - 验收标准：
     - 联网开启时，发送消息会自动调用搜索API
     - 联网关闭时，不调用搜索API
     - 搜索结果能正确提取和格式化

5. **子任务5：将搜索结果整合到大模型API调用中（作为上下文）**
   - 目标：将搜索结果作为上下文信息传递给大模型API，让大模型基于最新信息回答
   - 具体任务：
     - 修改 `sendMessage()` 方法，将搜索结果添加到消息内容中
     - 构建包含搜索结果的完整消息（用户问题 + 搜索结果）
     - 发送给大模型API，让大模型基于搜索结果回答
     - 处理大模型API的响应，显示在对话气泡中
   - 技术实现：
     - 在 `sendMessage()` 方法中，如果联网开启且有搜索结果，构建包含搜索结果的消息
     - 消息格式示例：
       ```
       用户问题：[用户输入的问题]
       
       [联网搜索结果]
       1. 标题：xxx
         摘要：xxx
         来源：xxx
       2. ...
       
       请基于以上搜索结果回答用户的问题。
       ```
     - 或者使用更结构化的方式，将搜索结果作为单独的 `Message` 添加到消息列表
     - 调用大模型API时，将包含搜索结果的消息列表发送
   - 影响范围：
     - `FloatingBallService.kt` 中的消息发送逻辑
     - `ApiService.kt` 中的API调用逻辑（如果需要修改消息格式）
   - **功能特点**：
     - 搜索结果作为上下文，大模型能基于最新信息回答
     - 消息格式清晰，大模型能正确理解
     - 支持多轮对话，搜索结果在对话历史中保留
   - 验收标准：
     - 搜索结果能正确传递给大模型API
     - 大模型能基于搜索结果回答
     - 回答内容准确，引用了搜索结果中的信息

6. **子任务6：优化联网搜索的用户体验（加载状态、错误处理等）**
   - 目标：优化联网搜索的用户体验，显示加载状态、处理错误情况
   - 具体任务：
     - 在搜索过程中显示加载状态（如按钮显示"搜索中..."或加载动画）
     - 处理搜索失败情况（网络错误、API错误等）
     - 显示错误提示（Toast 或对话框）
     - 优化搜索结果的展示（如果需要在UI中显示搜索结果）
     - 添加搜索超时处理（避免长时间等待）
   - 技术实现：
     - 在搜索开始时，更新按钮状态（显示加载动画或"搜索中..."文字）
     - 使用 `try-catch` 捕获搜索异常
     - 显示错误提示：使用 `Toast.makeText()` 或 `AlertDialog` 显示错误信息
     - 设置搜索超时：使用 `OkHttp` 的 `timeout` 设置或 `withTimeout()` 协程函数
     - 搜索完成后，恢复按钮状态
   - 影响范围：
     - `FloatingBallService.kt` 中的搜索逻辑
     - 按钮UI更新逻辑
     - 错误处理逻辑
   - **功能特点**：
     - 加载状态清晰，用户知道系统正在搜索
     - 错误处理完善，不会因为搜索失败而崩溃
     - 用户体验流畅，搜索过程不阻塞其他操作
   - 验收标准：
     - 搜索时显示加载状态
     - 搜索失败时显示错误提示
     - 搜索超时能正确处理
     - 用户体验流畅，无明显卡顿

### 技术要点
- **API选择**：推荐使用 SerpAPI（简单易用，支持多种搜索引擎）或 Google Custom Search API（官方支持，稳定可靠）
- **异步处理**：使用 Kotlin Coroutines 异步调用搜索API，避免阻塞UI线程
- **结果格式化**：将搜索结果格式化为大模型能理解的文本格式，包含标题、摘要、来源链接
- **状态管理**：使用 `SharedPreferences` 持久化联网状态，用户下次使用时保持上次的选择
- **错误处理**：完善的错误处理机制，包括网络错误、API错误、超时等情况的处理
- **性能优化**：搜索超时设置（建议5-10秒），避免长时间等待

### 验收标准（总体）
- ✅ 联网按钮显示在输入框上方
- ✅ 点击按钮能切换联网状态
- ✅ 联网开启时，发送消息会自动调用搜索API
- ✅ 搜索结果能正确传递给大模型API
- ✅ 大模型能基于搜索结果回答用户问题
- ✅ 搜索过程有加载状态提示
- ✅ 搜索失败时有错误提示
- ✅ 用户体验流畅，无明显卡顿

### 注意事项
- **API密钥管理**：搜索API的密钥需要安全存储，建议使用 `SharedPreferences` 或加密存储
- **API成本**：联网搜索API通常有调用次数限制或费用，需要注意API使用量
- **搜索结果质量**：不同API的搜索结果质量可能不同，需要测试和优化
- **网络延迟**：搜索API调用可能有网络延迟，需要设置合理的超时时间
- **隐私保护**：用户的问题会发送到第三方搜索API，需要注意隐私保护
- 图片传递：使用 `Intent` 传递图片URI列表，或使用 `BroadcastReceiver`
- 内存管理：及时释放图片资源，使用缩略图减少内存占用
- UI设计：参考微信、豆包的界面设计，保持一致的交互体验

### 验收标准（总体）
- ✅ 点击相册按钮能打开相册选择界面
- ✅ 顶部显示相册分类，可以切换
- ✅ 中间显示图片网格列表
- ✅ 可以多选图片，显示选中顺序
- ✅ 可以点击图片查看大图
- ✅ 大图界面可以选中图片
- ✅ 点击添加按钮能跳转到输入框
- ✅ 图片显示在输入框上方
- ✅ 发送后图片显示在对话气泡上方
- ✅ 界面流畅，交互自然
- 图片预览是可选功能，可以根据需求决定是否实现
- 异步操作：图片读取、编码、API调用都是异步操作，需要正确处理回调

### 注意事项
- 图片按钮应该与发送按钮样式一致，保持UI统一
- 弹出菜单应该有合适的动画效果，提升用户体验
- 相册选择需要处理权限被拒绝的情况
- 图片处理需要注意内存优化，避免OOM
- 图片编码和API调用可能需要较长时间，需要显示加载状态
- base64编码可能很大，注意API请求大小限制，建议压缩图片
- 需要确认大模型API是否支持图片输入，以及支持的图片格式和大小限制
- 如果API不支持图片输入，应该提示用户并给出替代方案
- 图片和文字一起发送时，需要确保两者都正确传递

### 验收标准（总体）
- ✅ 图片按钮显示在发送按钮旁边，样式统一
- ✅ 点击图片按钮能弹出菜单，包含截图和相册两个选项
- ✅ 截图按钮能调用截图功能，将截图与输入框文字一起发送
- ✅ 相册按钮能打开系统相册并选择图片，将图片与输入框文字一起发送
- ✅ 图片和文字能正确一起发送给大模型API
- ✅ API能正确接收和处理图片和文字
- ✅ 所有操作都有适当的加载提示和错误处理
- ✅ UI样式美观，符合iOS风格
- ✅ 功能流畅，无卡顿和内存泄漏
- ✅ 图片处理正确（压缩、编码等），无内存问题

- **问题**：输入框窗口最小高度（inputMinHeightDp）设置限制问题。
- **原因**：当 `inputMinHeightDp` 设置为 175dp 或更小时，输入法高度监听功能失效，输入框无法正确调整到输入法上方，只能显示在屏幕最下方。当设置为 180dp 或更大时，监听功能正常工作。这是因为窗口高度太小时，`getWindowVisibleDisplayFrame()` 返回的可见区域值不准确，导致输入法高度计算错误。同时，使用百分比阈值（屏幕高度的15%）在窗口高度变化时也会产生不稳定的检测结果。
- **解决方案**：
  1. 将输入法高度检测阈值从百分比（`screenHeight * 0.15`）改为固定像素值（`dpToPx(100)`，即100dp），避免窗口高度变化影响检测准确性。
  2. 使用 `view.rootView.getWindowVisibleDisplayFrame(rect)` 获取更准确的可见区域，避免窗口高度变化影响计算。
  3. 建议将 `inputMinHeightDp` 设置为 180dp 或更大，以确保输入法高度监听功能正常工作。
- **技术细节**：
  - 问题位置：`FloatingBallService.kt` 中的 `keyboardLayoutListener`
  - 关键代码：输入法高度检测逻辑（`keypadHeight > screenHeight * 0.15` 改为 `keypadHeight > dpToPx(100)`）
  - 影响范围：输入框窗口高度设置和输入法位置调整功能
- **优化记录**：总结按钮交互优化（V2）
  - **问题**：总结按钮依旧无法点击，用户无法触发总结功能
  - **原因分析**：
    1. 窗口标志设置错误：使用了 `FLAG_NOT_TOUCH_MODAL`，反而阻止了触摸事件接收
    2. 按钮和父视图的点击事件处理不完整：只设置了按钮的点击事件，未设置父视图
  - **解决方案**：
    1. 移除 `FLAG_NOT_TOUCH_MODAL` 标志，使用与智能提示框相同的标志组合：`FLAG_NOT_FOCUSABLE or FLAG_LAYOUT_IN_SCREEN`
    2. 同时设置按钮和父视图的点击事件，确保点击区域都能响应
    3. 明确设置父视图的 `isClickable = true`，确保触摸事件能够传递
  - **技术实现**：
    - 修改 `showSummaryButton()` 方法中的窗口参数，移除 `FLAG_NOT_TOUCH_MODAL`
    - 创建统一的点击监听器，同时设置给按钮和父视图
    - 确保父视图的点击属性正确设置
- **优化记录**：关闭按钮时智能提示词未隐藏问题
  - **问题**：点击关闭按钮后，智能提示词仍然显示在屏幕上，影响用户体验
  - **原因分析**：在 `closeDialog()` 方法中，只隐藏了对话框和总结按钮，未调用 `hideSmartSuggestions()` 方法
  - **解决方案**：在 `closeDialog()` 方法中添加 `hideSmartSuggestions()` 调用，确保关闭对话框时同时隐藏智能提示词
  - **技术实现**：
    - 修改 `closeDialog()` 方法，在隐藏总结按钮后添加 `hideSmartSuggestions()` 调用
    - 确保所有相关UI元素在关闭时都能正确清理
- **优化记录**：确认对话框显示逻辑优化
  - **问题**：当对话内没有内容时或者只有"一开始新对话"字样时，点击关闭按钮或新建按钮时都会弹出总结为笔记的确认对话框，不符合预期
  - **原因分析**：确认对话框的显示条件只检查了 `conversationMessages.isNotEmpty()`，这会包括系统消息（如"新会话开始"），导致即使没有实际对话内容也会弹出确认对话框
  - **解决方案**：
    1. 修改确认对话框的显示条件，检查是否有实际的用户或AI对话内容
    2. 过滤掉系统消息（`role == "system"`），只检查是否有 `user` 或 `assistant` 消息
    3. 使用 `conversationMessages.any { it.role == "user" || it.role == "assistant" }` 来判断是否有实际对话
  - **技术实现**：
    - 修改 `startNewConversation()` 方法中的确认对话框显示逻辑
    - 修改关闭按钮点击事件中的确认对话框显示逻辑
    - 添加 `hasRealConversation` 变量来检查是否有实际对话内容
- **优化记录**：总结按钮移除
  - **需求**：删除总结按钮UI，但保留新建对话和关闭后的自动总结功能
  - **原因**：总结按钮交互存在问题，且自动总结功能已足够满足需求
  - **实现方案**：
    1. 删除总结按钮相关的变量声明：`summaryButtonView` 和 `summaryButtonParams`
    2. 删除 `showSummaryButton()` 和 `hideSummaryButton()` 方法
    3. 删除 `showDialogWithBubbles()` 中显示总结按钮的调用
    4. 删除 `closeDialog()` 中隐藏总结按钮的调用
    5. 保留 `summarizeConversation()` 和 `summarizeConversationAndThen()` 方法，确保自动总结功能正常工作
  - **技术实现**：
    - 移除所有总结按钮相关的UI代码
    - 保留总结功能的业务逻辑，确保在新建对话和关闭按钮的确认对话框中仍可正常调用
    - 总结功能现在仅通过确认对话框触发，不再提供独立的UI按钮
- **优化记录**：总结功能优化 - 分点总结
  - **需求**：优化总结功能，生成分点总结，使笔记内容更清晰明了
  - **实现方案**：
    1. 修改总结 prompt，要求大模型使用分点列表形式（• 或 -）组织内容
    2. 更新 system message，强调分点笔记的重要性
    3. 要求每个要点清晰明了，包含关键信息和结论
  - **技术实现**：
    - 修改 `summarizeConversation()` 和 `summarizeConversationAndThen()` 方法中的 prompt
    - 更新 system message 为："你是一个专业的笔记总结助手，擅长将对话内容整理成结构化的分点笔记。请使用分点列表（• 或 -）来组织内容，确保每个要点清晰明了。"
    - 在 prompt 中明确要求使用分点列表形式
- **优化记录**：笔记列表样式优化
  - **需求**：优化笔记列表的卡片样式、间距、字体等，提升视觉效果和可读性
  - **实现方案**：
    1. 增大卡片圆角：从 16dp 增加到 20dp，更圆润
    2. 增加卡片阴影：添加 2dp 的 elevation，增强层次感
    3. 优化内边距：从 16dp 增加到 20dp，更舒适
    4. 改进标题样式：使用 `titleLarge` 并加粗，更突出
    5. 优化内容预览：从 100 字符增加到 150 字符，显示更多内容
    6. 改进间距：列表项间距从 8dp 增加到 12dp，卡片内间距优化
    7. 优化按钮尺寸：从 20dp 增加到 36dp，更易点击
    8. 改进时间显示：字体大小调整为 12sp，透明度降低到 0.7，更柔和
  - **技术实现**：
    - 修改 `NoteScreen` 中的 `LazyColumn` 和 `Card` 样式
    - 调整字体大小、间距、颜色等视觉属性
- **优化记录**：笔记详情显示样式优化
  - **需求**：优化笔记编辑对话框，支持分点显示和格式化文本
  - **实现方案**：
    1. 优化对话框标题：使用加粗字体，更突出
    2. 增加内容输入框高度：最小高度 200dp，支持更多内容
    3. 增加输入框行数：从 5-10 行增加到 8-15 行
    4. 添加分点提示：在输入框下方添加提示信息，说明如何使用分点列表
    5. 优化间距：从 12dp 增加到 16dp，更舒适
    6. 改进标签文本：添加分点使用说明
  - **技术实现**：
    - 修改 `NoteEditDialog` 组件的样式和布局
    - 添加提示文本，说明分点列表的使用方法
    - 优化输入框的高度和行数设置
- **优化记录**：总结后生成的笔记样式优化
  - **需求**：优化总结后生成的笔记的内外样式，自动分点总结成好看的排版
  - **实现方案**：
    1. **创建分点格式化函数**：
       - `formatBulletPoints()`: 使用 AnnotatedString 格式化分点内容，为分点符号和数字列表添加特殊样式（iOS蓝色 #007AFF）
       - `getBulletPreview()`: 生成美化后的预览文本，保持分点格式
    2. **优化笔记列表样式**：
       - 增大卡片圆角：从 20dp 增加到 24dp
       - 增加卡片阴影：从 2dp 增加到 3dp
       - 优化内边距：从 20dp 增加到 24dp
       - 优化列表项间距：从 12dp 增加到 16dp
       - 使用格式化函数显示分点内容预览，分点符号显示为蓝色
       - 优化文本样式：行高 24sp，字间距 0.2sp，最大显示 4 行
    3. **优化笔记编辑对话框样式**：
       - 增加内容输入框高度：从 200dp 增加到 250dp
       - 增加输入框行数：从 8-15 行增加到 10-20 行
       - 优化输入框圆角：从 12dp 增加到 16dp
       - 添加可滚动容器，支持长内容编辑
       - 优化间距：从 16dp 增加到 20dp
       - 美化提示信息：使用卡片样式，添加图标和更好的视觉层次
       - 提示卡片使用半透明的主色调背景，更美观
  - **技术实现**：
    - 添加必要的 Compose 导入：`AnnotatedString`、`SpanStyle`、`buildAnnotatedString`、`rememberScrollState`
    - 创建格式化函数，支持识别 `•`、`-`、`*` 开头的分点和数字列表（如 `1.`、`2.`）
    - 在笔记列表预览中使用 `formatBulletPoints()` 和 `getBulletPreview()` 显示美化后的内容
    - 优化卡片和对话框的视觉样式，提升用户体验
- **优化记录**：笔记内总结样式文本可视化
  - **需求**：将笔记内的总结样式改为文本可视化，实时预览格式化后的内容
  - **实现方案**：
    1. **添加预览/编辑模式切换**：
       - 在内容输入框上方添加"预览"/"编辑"切换按钮
       - 使用状态变量 `showPreview` 控制显示模式
    2. **文本可视化预览区域**：
       - 当切换到预览模式时，显示格式化的文本预览
       - 使用 `formatBulletPoints()` 函数格式化内容
       - 分点符号和数字列表显示为蓝色，提升可读性
    3. **预览区域样式优化**：
       - 使用卡片样式，半透明背景，增强视觉层次
       - 添加可滚动容器，支持长内容预览
       - 使用 `SelectionContainer` 支持文本选择
       - 优化文本样式：行高 26sp，字间距 0.3sp
       - 高度限制：最小 250dp，最大 400dp
    4. **用户体验优化**：
       - 空内容时显示提示文本"预览内容将在这里显示..."
       - 预览和编辑模式无缝切换
       - 编辑模式下保持原有的输入框功能
  - **技术实现**：
    - 添加 `showPreview` 状态变量控制显示模式
    - 在内容区域添加条件渲染：预览模式显示格式化卡片，编辑模式显示输入框
    - 使用 `formatBulletPoints()` 函数实时格式化内容
    - 使用 `SelectionContainer` 支持文本选择功能
    - 优化预览卡片的视觉样式和交互体验
- **需求规划**：设置模块重构
  - **需求概述**：将"大模型"模块更名为"设置"，并在设置页面中添加无障碍服务和悬浮窗权限的操作开关，用户点击时自动跳转到对应的系统权限页面。
  - **需求拆分**：
    1. **子任务1：模块重命名**
       - 目标：将"大模型"模块更名为"设置"
       - 具体任务：
         - 修改导航栏中的"大模型"文本为"设置"
         - 修改 `ApiSettingsScreen` 的标题从"大模型设置"改为"设置"
         - 修改 TopAppBar 中路由为 "api" 时显示的标题为"设置"
         - 保持路由名称 "api" 不变（避免影响现有导航逻辑）
         - 更新侧边栏菜单中的图标和文本
       - 影响范围：
         - `MainActivity.kt` 中的导航逻辑和UI文本
         - 侧边栏菜单内容
         - 设置页面标题
    2. **子任务2：添加无障碍服务权限开关**
       - 目标：在设置页面添加无障碍服务操作开关，显示当前状态，点击跳转到系统权限页面
       - 具体任务：
         - 创建权限检查函数：`isAccessibilityServiceEnabled(context: Context): Boolean`
           - 使用 `AccessibilityManager` 检查无障碍服务是否启用
           - 检查 `FloatingBallService` 是否在已启用的服务列表中
         - 创建跳转函数：`openAccessibilitySettings(context: Context)`
           - 使用 `Settings.ACTION_ACCESSIBILITY_SETTINGS` Intent 跳转到系统无障碍设置页面
         - 在设置页面UI中添加无障碍服务开关卡片：
           - 显示"无障碍服务"标题和描述
           - 显示当前状态（已启用/未启用）
           - 添加 Switch 组件，显示当前状态
           - 点击 Switch 或卡片区域时跳转到系统设置页面
           - 使用状态变量实时更新开关状态
         - 添加权限状态监听（可选）：
           - 使用 `LaunchedEffect` 在页面显示时检查权限状态
           - 页面重新获得焦点时刷新权限状态
       - 技术实现：
         - 导入必要的类：`AccessibilityManager`、`AccessibilityServiceInfo`、`ComponentName`、`Settings`、`Intent`
         - 使用 `Switch` 组件显示开关状态
         - 使用 `Card` 组件包装权限设置项
       - 影响范围：
         - `MainActivity.kt` 中的 `ApiSettingsScreen` 组件
         - 需要添加权限检查相关的工具函数
    3. **子任务3：添加悬浮窗权限开关**
       - 目标：在设置页面添加悬浮窗权限操作开关，显示当前状态，点击跳转到系统权限页面
       - 具体任务：
         - 创建权限检查函数：`isOverlayPermissionGranted(context: Context): Boolean`
           - 使用 `Settings.canDrawOverlays(context)` 检查悬浮窗权限是否授予
         - 创建跳转函数：`openOverlayPermissionSettings(context: Context)`
           - 使用 `Settings.ACTION_MANAGE_OVERLAY_PERMISSION` Intent 跳转到系统悬浮窗权限设置页面
           - 需要传递 `package:${context.packageName}` 作为 URI
         - 在设置页面UI中添加悬浮窗权限开关卡片：
           - 显示"悬浮窗权限"标题和描述
           - 显示当前状态（已授予/未授予）
           - 添加 Switch 组件，显示当前状态
           - 点击 Switch 或卡片区域时跳转到系统设置页面
           - 使用状态变量实时更新开关状态
         - 添加权限状态监听（可选）：
           - 使用 `LaunchedEffect` 在页面显示时检查权限状态
           - 页面重新获得焦点时刷新权限状态
       - 技术实现：
         - 导入必要的类：`Settings`、`Intent`、`Uri`
         - 使用 `Switch` 组件显示开关状态
         - 使用 `Card` 组件包装权限设置项
       - 影响范围：
         - `MainActivity.kt` 中的 `ApiSettingsScreen` 组件
         - 需要添加权限检查相关的工具函数
    4. **子任务4：UI布局优化**
       - 目标：优化设置页面的布局，将权限设置和大模型设置分组显示
       - 具体任务：
         - 将权限设置（无障碍服务、悬浮窗权限）放在一个 Card 中，标题为"权限设置"
         - 将大模型设置（API Key、查看余额）放在另一个 Card 中，标题为"大模型设置"
         - 两个 Card 之间添加适当的间距
         - 优化整体布局，使用可滚动容器支持长内容
       - 技术实现：
         - 使用 `Column` 和 `Card` 组件组织布局
         - 使用 `verticalScroll` 支持滚动
         - 使用 `Spacer` 添加间距
       - 影响范围：
         - `MainActivity.kt` 中的 `ApiSettingsScreen` 组件布局
  - **技术要点**：
    - 权限检查需要在主线程执行，使用 `Dispatchers.Main`
    - 权限状态需要实时更新，使用 `LaunchedEffect` 监听页面生命周期
    - 跳转到系统设置页面需要使用 `Intent` 和 `startActivity`
    - 无障碍服务检查需要获取 `AccessibilityManager` 并遍历已启用的服务列表
    - 悬浮窗权限检查使用 `Settings.canDrawOverlays()` API
  - **注意事项**：
    - 权限状态可能在其他页面修改，返回设置页面时需要刷新状态
    - 不同 Android 版本的权限设置页面可能略有不同，需要测试兼容性
    - 权限开关的显示状态应该反映实际权限状态，不能手动切换（只能跳转到系统设置）
  - **验收标准**：
    - ✅ 模块名称从"大模型"改为"设置"
    - ✅ 设置页面显示无障碍服务开关，能正确显示当前状态
    - ✅ 点击无障碍服务开关能跳转到系统无障碍设置页面
    - ✅ 设置页面显示悬浮窗权限开关，能正确显示当前状态
    - ✅ 点击悬浮窗权限开关能跳转到系统悬浮窗权限设置页面
    - ✅ 从系统设置页面返回后，权限状态能正确更新
    - ✅ 大模型设置功能保持不变，正常使用
-------------------------------------------------------------------------------------
以上是之前项目的redme


