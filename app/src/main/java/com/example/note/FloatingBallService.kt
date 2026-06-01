package com.example.note

import android.accessibilityservice.AccessibilityService
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageButton
import android.widget.EditText
import android.text.TextWatcher
import android.text.Editable
import android.widget.ImageView
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.MotionEvent
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.example.note.R
import android.util.Log
import android.widget.TextView
import android.widget.ScrollView
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import com.example.note.data.ChatRequest
import com.example.note.data.Message
import com.example.note.data.RetrofitInstance
import com.example.note.data.AppDatabase
import com.example.note.data.StoredMessage
import com.example.note.data.OcrHelper
import retrofit2.HttpException
import java.net.SocketTimeoutException
import java.net.ConnectException
import java.net.UnknownHostException
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.Context
import android.content.SharedPreferences
import android.provider.Settings
import android.net.Uri
import android.graphics.Color
import androidx.core.content.ContextCompat
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.view.animation.OvershootInterpolator
import android.view.animation.DecelerateInterpolator
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.Build
import android.os.VibratorManager
import android.accessibilityservice.AccessibilityService.ScreenshotResult
import android.accessibilityservice.AccessibilityService.TakeScreenshotCallback
import android.graphics.Bitmap
import android.hardware.HardwareBuffer
import androidx.annotation.RequiresApi
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import android.view.inputmethod.InputMethodManager
import android.view.ViewTreeObserver
import android.provider.MediaStore
import android.content.ContentValues
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.ParcelFileDescriptor
import java.io.InputStream
import android.util.Base64
import java.io.ByteArrayOutputStream

class FloatingBallService : AccessibilityService() {
    private lateinit var windowManager: WindowManager
    private var floatingView: View? = null
    private var params: WindowManager.LayoutParams? = null
    private var vibrator: Vibrator? = null

    // Add alpha variables
    private var ballAlpha: Float = 0.95f  // 简约风格：提高不透明度，更清晰
    private var scrollPadAlpha: Float = 0.3f  // 滑动区透明度，更透明

    private var dialogView: View? = null
    private var dialogParams: WindowManager.LayoutParams? = null
    private var confirmDialogView: View? = null
    private var confirmDialogParams: WindowManager.LayoutParams? = null
    private var suggestionViews = mutableListOf<View>()  // 存储提示框视图，用于清理
    private var suggestionContainerView: View? = null  // 智能提示框容器视图
    private var suggestionContainerParams: WindowManager.LayoutParams? = null  // 智能提示框容器参数
    private var isSendingMessage = false  // 防止重复发送消息
    private var isCategoryExpanded = false  // 分类选项列表是否展开
    private var selectedCategory = "默认"  // 当前选中的分类（默认"默认"）
    private var lastAiReply = ""  // 保存最后一次AI回复，用于刷新提示词
    private var currentSuggestions = listOf<String>()  // 保存当前的提示词列表，用于重新渲染
    private var previousSuggestions = mutableListOf<String>()  // 保存之前生成的所有提示词，用于避免重复
    
    // 加载保存的分类选择
    private fun loadSelectedCategory(): String {
        return categoryPrefs.getString("selected_category", "默认") ?: "默认"
    }
    
    // 保存分类选择
    private fun saveSelectedCategory(category: String) {
        categoryPrefs.edit().putString("selected_category", category).apply()
        Log.d("FloatingBall", "已保存分类选择: $category")
    }
    
    // 截屏相关：使用AccessibilityService的takeScreenshot方法（Android 9.0+）
    private val screenshotExecutor: Executor = Executors.newSingleThreadExecutor()
    
    // 检查是否可以截屏（需要无障碍服务已启用且Android 9.0+）
    private fun canTakeScreenshot(): Boolean {
        // 检查Android版本（需要Android 9.0+）
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            Log.w("FloatingBall", "Android版本过低，不支持takeScreenshot（需要Android 9.0+）")
            return false
        }
        // 检查无障碍服务是否已启用
        val accessibilityManager = getSystemService(Context.ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        val isServiceEnabled = enabledServices?.contains(packageName) == true
        if (!isServiceEnabled) {
            Log.w("FloatingBall", "无障碍服务未启用，无法使用takeScreenshot")
            return false
        }
        return true
    }
    
    // 使用takeScreenshot方法截屏
    @RequiresApi(Build.VERSION_CODES.P)
    private fun captureScreen(callback: (Bitmap?) -> Unit) {
        if (!canTakeScreenshot()) {
            Log.e("FloatingBall", "无法截屏：无障碍服务未启用或Android版本过低")
            callback(null)
            return
        }
        
        // 获取显示ID（使用默认显示，值为0）
        // 注意：Display.DEFAULT_DISPLAY 常量在 API 30+ 才可用，但值始终为 0
        val displayId = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            @Suppress("NewApi")
            android.view.Display.DEFAULT_DISPLAY
        } else {
            // Android 9-10: DEFAULT_DISPLAY 的值为 0
            0
        }
        
        try {
            // 使用takeScreenshot方法（Android 9.0+）
            // 方法签名：takeScreenshot(displayId: Int, executor: Executor, callback: TakeScreenshotCallback)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val screenshotCallback = object : TakeScreenshotCallback {
                    override fun onSuccess(result: ScreenshotResult) {
                        try {
                            // 使用 use 函数自动管理资源（ScreenshotResult 实现了 AutoCloseable）
                            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
                                // 从ScreenshotResult获取HardwareBuffer
                                @Suppress("NewApi")
                                val hardwareBuffer = result.hardwareBuffer
                                try {
                                    // 将HardwareBuffer转换为Bitmap（需要API 29+）
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                        @Suppress("NewApi")
                                        Bitmap.wrapHardwareBuffer(hardwareBuffer, null)
                                    } else {
                                        null
                                    }
                                } finally {
                                    // 释放HardwareBuffer
                                    @Suppress("NewApi")
                                    hardwareBuffer?.close()
                                }
                            } else {
                                null
                            }
                            Log.d("FloatingBall", "截屏成功，Bitmap: ${bitmap != null}")
                            callback(bitmap)
                        } catch (e: Exception) {
                            Log.e("FloatingBall", "截屏结果处理失败: ${e.message}", e)
                            // 在主线程更新UI
                            Handler(Looper.getMainLooper()).post {
                                if (isDialogOpen) {
                                    addDialogBubble("❌ 截屏处理失败 → ${e.message ?: "未知错误，请重试"}", false)
                                }
                            }
                            callback(null)
                        }
                        // 注意：ScreenshotResult 实现了 AutoCloseable，但系统会自动管理资源
                        // 不需要手动调用 close()，系统会在回调结束后自动释放
                    }
                    
                    override fun onFailure(errorCode: Int) {
                        // 错误代码说明：
                        // 1 = ERROR_TAKE_SCREENSHOT_NO_ACCESSIBILITY_ACCESS
                        // 2 = ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_NOT_ENOUGH
                        // 3 = ERROR_TAKE_SCREENSHOT_INVALID_DISPLAY
                        // 4 = ERROR_TAKE_SCREENSHOT_INVALID_WINDOW
                        val errorMessage = when (errorCode) {
                            1 -> "无无障碍访问权限 → 请前往设置重新启用无障碍服务"
                            2 -> "截屏间隔时间不足 → 请稍候再试（建议间隔1秒以上）"
                            3 -> "无效的显示ID → 请重试"
                            4 -> "无效的窗口 → 请确保屏幕已完全加载后重试"
                            else -> "未知错误"
                        }
                        Log.e("FloatingBall", "截屏失败，错误代码: $errorCode ($errorMessage)")
                        // 在主线程更新UI
                        Handler(Looper.getMainLooper()).post {
                            if (isDialogOpen) {
                                addDialogBubble("❌ 截屏失败: $errorMessage", false)
                            }
                        }
                        callback(null)
                    }
                }
                
                takeScreenshot(displayId, screenshotExecutor, screenshotCallback)
            } else {
                Log.e("FloatingBall", "Android版本过低，不支持takeScreenshot")
                callback(null)
            }
        } catch (e: Exception) {
            Log.e("FloatingBall", "截屏失败: ${e.message}", e)
            callback(null)
        }
    }
    
    // 提示词分类列表
    private val suggestionCategories = listOf(
        "默认",
        "深入探讨",
        "扩展思考",
        "实践应用",
        "问题解决",
        "知识学习",
        "创意发散"
    )
    
    // 分类prompt映射表
    private val categoryPrompts = mapOf(
        "默认" to "",
        "深入探讨" to "生成能引导用户深入探讨当前话题的问题，帮助用户更深入地理解核心概念。问题应该聚焦于当前话题的本质和深层含义。",
        "扩展思考" to "生成能引导用户从不同角度扩展思考的问题，帮助用户拓宽思路。问题应该从多个维度、不同视角来探讨话题。",
        "实践应用" to "生成能引导用户思考实际应用场景的问题，帮助用户将理论转化为实践。问题应该关注如何在实际生活中应用这些知识。",
        "问题解决" to "生成能引导用户解决相关问题的问题，帮助用户找到解决方案。问题应该聚焦于如何解决当前遇到的具体问题或挑战。",
        "知识学习" to "生成能引导用户学习相关知识的问题，帮助用户获取新知识。问题应该引导用户探索相关领域的新知识或概念。",
        "创意发散" to "生成能引导用户进行创意思考的问题，帮助用户产生新的想法。问题应该鼓励用户进行创新思维和发散性思考。"
    )

    private var isInputOpen = false
    private var isDialogOpen = false
    private var inputView: View? = null
    private var inputParams: WindowManager.LayoutParams? = null
    // 多张图片支持（子任务6）
    private val selectedImages = mutableListOf<SelectedImageItem>()  // 选中的图片列表
    data class SelectedImageItem(
        val uri: Uri,  // 图片URI
        val bitmap: Bitmap,  // 图片Bitmap（用于预览）
        val base64: String  // 图片Base64编码（用于发送）
    )
    private var bottomMenuView: View? = null  // 底部菜单视图（微信风格）
    private var bottomMenuParams: WindowManager.LayoutParams? = null  // 底部菜单窗口参数
    private var isCollapsed = true  // 悬浮球是否处于缩小状态
    private var imagePickerReceiver: BroadcastReceiver? = null  // 图片选择结果接收器
    private var keyboardLayoutListener: ViewTreeObserver.OnGlobalLayoutListener? = null  // 输入法监听器
    private var lastInputContent: String = ""  // 保存最近一次输入的内容，用于快速重新发送

    private lateinit var db: AppDatabase
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    private var currentConversationId: Long = System.currentTimeMillis()
    private var conversationActive = false
    private var scrollPadViewLeft: View? = null
    private var scrollPadParamsLeft: WindowManager.LayoutParams? = null
    private var lastScrollPadY: Float = 0f
    private var scrollPadInitialY: Float = 0f
    private var isScrolling: Boolean = false
    private val scrollThreshold = 10f // 滑动阈值（像素），超过此值才认为是滑动
    private val conversationMessages = mutableListOf<Message>()
    private val scrollPadWidthDp = 62  // 宽度：125dp缩小一半 = 62dp
    private val scrollPadHeightDp = 166
    private val scrollPadBottomMarginDp = 50  // 底部边距
    private val inputMinHeightDp = 300  // 输入框窗口最小高度300dp（进一步扩大以容纳更大的黄色边框容器）
    private val defaultSystemMessage = Message("system", "You are a helpful assistant.")
    
    // 悬浮球尺寸常量
    private val collapsedBallWidthDp = 27  // 缩小状态宽度：27dp（36dp * 0.75）
    private val expandedBallWidthDp = 50  // 展开状态宽度：50dp
    private val ballRightMarginDp = 10  // 距离边缘：10dp（展开和缩小状态都使用）

    private val conversationPrefs: SharedPreferences by lazy {
        this.applicationContext.getSharedPreferences("conversation_state", Context.MODE_PRIVATE)
    }
    
    // 分类选择状态持久化
    private val categoryPrefs: SharedPreferences by lazy {
        this.applicationContext.getSharedPreferences("suggestion_category", Context.MODE_PRIVATE)
    }
    
    // OCR设置持久化（是否自动保存截图到相册）
    private val ocrPrefs: SharedPreferences by lazy {
        this.applicationContext.getSharedPreferences("ocr_settings", Context.MODE_PRIVATE)
    }
    
    // 检查是否启用自动保存截图到相册
    private fun isAutoSaveScreenshotEnabled(): Boolean {
        return ocrPrefs.getBoolean("auto_save_screenshot", false) // 默认关闭
    }
    
    // 保存截图到相册
    private fun saveScreenshotToGallery(bitmap: Bitmap): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // Android 10+ 使用 MediaStore API
                saveScreenshotToGalleryQ(bitmap)
            } else {
                // Android 9及以下使用旧方法（需要WRITE_EXTERNAL_STORAGE权限）
                // 注意：由于minSdk=33，这里实际上不会执行，但保留代码以兼容
                saveScreenshotToGalleryLegacy(bitmap)
            }
        } catch (e: Exception) {
            Log.e("FloatingBall", "保存截图到相册失败: ${e.message}", e)
            false
        }
    }
    
    // Android 10+ 保存截图到相册
    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveScreenshotToGalleryQ(bitmap: Bitmap): Boolean {
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, generateScreenshotFileName())
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Screenshots")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        
        val uri = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        if (uri != null) {
            try {
                contentResolver.openOutputStream(uri)?.use { outputStream ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
                }
                // 标记为已完成
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                contentResolver.update(uri, contentValues, null, null)
                Log.d("FloatingBall", "截图已保存到相册: $uri")
                return true
            } catch (e: Exception) {
                Log.e("FloatingBall", "写入截图失败: ${e.message}", e)
                contentResolver.delete(uri, null, null)
                return false
            }
        }
        return false
    }
    
    // Android 9及以下保存截图到相册（需要WRITE_EXTERNAL_STORAGE权限）
    @Suppress("DEPRECATION")
    private fun saveScreenshotToGalleryLegacy(bitmap: Bitmap): Boolean {
        return try {
            val imageUrl = MediaStore.Images.Media.insertImage(
                contentResolver,
                bitmap,
                generateScreenshotFileName(),
                "OCR截图 - ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}"
            )
            if (imageUrl != null) {
                Log.d("FloatingBall", "截图已保存到相册: $imageUrl")
                true
            } else {
                Log.e("FloatingBall", "保存截图失败：返回的URI为null")
                false
            }
        } catch (e: Exception) {
            Log.e("FloatingBall", "保存截图失败: ${e.message}", e)
            false
        }
    }
    
    // 生成截图文件名（使用时间戳）
    private fun generateScreenshotFileName(): String {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        return "Screenshot_$timestamp.jpg"
    }

    override fun onCreate() {
        super.onCreate()
        // 加载保存的分类选择
        selectedCategory = loadSelectedCategory()
        Log.d("FloatingBall", "已加载保存的分类选择: $selectedCategory")
        
        // 不再需要注册MediaProjection权限接收器，改用takeScreenshot方法
        
        // 注册图片选择结果接收器
        imagePickerReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == "com.example.note.IMAGE_PICKED") {
                    // 支持单张图片（旧版兼容）
                    val imageUriString = intent.getStringExtra("image_uri")
                    if (imageUriString != null) {
                        val imageUri = Uri.parse(imageUriString)
                        handleSelectedImage(imageUri)
                    }
                } else if (intent?.action == "com.example.note.IMAGES_PICKED") {
                    // 支持多张图片（子任务6）
                    val imageUriStrings = intent.getStringArrayListExtra("image_uris")
                    if (imageUriStrings != null && imageUriStrings.isNotEmpty()) {
                        handleSelectedImages(imageUriStrings.map { Uri.parse(it) })
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction("com.example.note.IMAGE_PICKED")
            addAction("com.example.note.IMAGES_PICKED")
        }
        registerReceiver(imagePickerReceiver, filter, android.content.Context.RECEIVER_NOT_EXPORTED)
        
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        // 获取震动器（Android 8.0+使用VibratorManager，这里使用兼容方式）
        try {
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            Log.d("FloatingBall", "震动器初始化成功: ${vibrator != null}")
        } catch (e: Exception) {
            Log.e("FloatingBall", "震动器初始化失败", e)
            vibrator = null
        }
        db = AppDatabase.getDatabase(this)
        currentConversationId = loadConversationId()
        if (currentConversationId == 0L) {
            currentConversationId = System.currentTimeMillis()
            saveConversationId(currentConversationId)
        }
    }

    private fun setupFloatingBall() {
        // 使用缩小状态的布局
        floatingView = LayoutInflater.from(this).inflate(R.layout.floating_ball_collapsed, null, false)
        params = WindowManager.LayoutParams(
            dpToPx(collapsedBallWidthDp),  // 缩小状态宽度：18dp
            WindowManager.LayoutParams.WRAP_CONTENT,  // 高度自适应，显示四个小球
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        // 设置位置：距离右侧边缘10dp，垂直居中
        params!!.gravity = Gravity.CENTER_VERTICAL or Gravity.RIGHT
        params!!.x = dpToPx(ballRightMarginDp)  // 距离右边缘10dp
        params!!.y = 0  // 垂直居中时y为0
        windowManager.addView(floatingView, params)

        floatingView?.alpha = ballAlpha

        // 整个缩小状态的视图都可以点击，用于展开
        floatingView?.setOnClickListener {
            if (isCollapsed) {
                expandFromSidebar()
            } else {
                collapseToSidebar()
            }
        }

        setupScrollPad()
        }

    private fun createScrollPadView(): View {
        return object : View(this) {
            override fun onTouchEvent(event: MotionEvent): Boolean {
                val scrollView = dialogView?.findViewById<ScrollView>(R.id.dialog_scroll)
                Log.d("ScrollPad", "onTouchEvent: action=${event.actionMasked}, rawX=${event.rawX}, rawY=${event.rawY}")
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                        scrollPadInitialY = event.rawY
                        lastScrollPadY = event.rawY
                        isScrolling = false
                        Log.d("ScrollPad", "ACTION_DOWN: initialY=$scrollPadInitialY")
                        // 拦截事件以接收后续的MOVE和UP事件
                        return true
                }
                MotionEvent.ACTION_MOVE -> {
                        val totalDy = Math.abs(event.rawY - scrollPadInitialY)
                        val dy = lastScrollPadY - event.rawY
                        lastScrollPadY = event.rawY
                        Log.d("ScrollPad", "ACTION_MOVE: totalDy=$totalDy, dy=$dy")
                        
                        // 如果移动距离超过阈值，认为是滑动
                        if (totalDy > scrollThreshold) {
                            if (!isScrolling) {
                                Log.d("ScrollPad", "开始滑动，开始拦截事件")
                                isScrolling = true
                            }
                            // 处理滑动
                            if (scrollView != null) {
                                scrollView.scrollBy(0, dy.toInt())
                        }
                            return true
                    } else {
                            // 移动距离很小，继续等待判断
                            return true
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        val wasScrolling = isScrolling
                        val totalDy = Math.abs(event.rawY - scrollPadInitialY)
                        Log.d("ScrollPad", "ACTION_UP: wasScrolling=$wasScrolling, totalDy=$totalDy")
                        isScrolling = false
                        
                        // 拦截所有事件（包括点击和滑动）
                        return true
                }
                    else -> {
                        Log.d("ScrollPad", "其他事件: ${event.actionMasked}")
                        return false
            }
        }
            }
        }.apply {
            background = ContextCompat.getDrawable(this@FloatingBallService, R.drawable.scroll_pad_background)
            alpha = scrollPadAlpha  // 使用更透明的值
        }
    }

    private fun setupScrollPad() {
        if (scrollPadViewLeft != null) {
            Log.d("ScrollPad", "setupScrollPad: View已存在，跳过创建")
            return
        }
        Log.d("ScrollPad", "setupScrollPad: 开始创建View")
        
        // 创建左侧滑动区
        if (scrollPadViewLeft == null) {
            scrollPadViewLeft = createScrollPadView()
            scrollPadParamsLeft = WindowManager.LayoutParams(
            dpToPx(scrollPadWidthDp),
            dpToPx(scrollPadHeightDp),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
                gravity = Gravity.CENTER_VERTICAL or Gravity.START
                x = 0  // 紧贴左边缘
                y = 0  // 垂直居中
            }
        }
        
        // 不自动添加到窗口，由updateScrollPadVisibility控制显示/隐藏
        Log.d("ScrollPad", "setupScrollPad: 左侧滑动区已创建，等待显示")
    }

    private fun showInputBottomSheet() {
        // 如果输入框已存在，先清理旧的视图（避免bitmap引用问题）
        if (inputView != null) {
            // 先清除所有ImageView的bitmap引用（但不回收bitmap，因为可能还需要使用）
            inputView?.findViewById<HorizontalScrollView>(R.id.image_preview_scroll)?.let { scrollView ->
                scrollView.findViewById<LinearLayout>(R.id.image_preview_container)?.let { container ->
                    for (i in 0 until container.childCount) {
                        val child = container.getChildAt(i)
                        child.findViewById<ImageView>(R.id.img_thumbnail)?.setImageBitmap(null)
                    }
                }
            }
            // 移除旧的输入框视图
            try {
                windowManager.removeView(inputView)
            } catch (e: Exception) {
                Log.w("FloatingBall", "移除旧输入框失败: ${e.message}")
            }
            inputView = null
        }
        // 注意：这里不调用clearSelectedImages()，因为bitmap可能还需要使用
        
        inputView = LayoutInflater.from(this).inflate(R.layout.input_bottom_sheet, null as ViewGroup?)
        
        // 如果存在最近输入的内容，恢复显示（用于快速重新发送）
        // 注意：只在用户主动打开输入框时恢复，发送成功后不清空lastInputContent，方便用户重新发送
        inputParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            dpToPx(inputMinHeightDp),  // 初始窗口高度400dp，后续会根据输入法动态调整
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or 
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        inputParams!!.gravity = Gravity.BOTTOM
        inputParams!!.y = 0  // 初始位置在底部
        // 设置输入法模式：自动显示输入法（注意：TYPE_APPLICATION_OVERLAY 不支持 ADJUST_RESIZE，需要手动调整位置）
        inputParams!!.softInputMode = WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE

        // Permission check
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            return
        }

        try {
            windowManager.addView(inputView, inputParams)
        } catch (e: Exception) {
            Log.e("FloatingBall", "Failed to add input view: ${e.message}")
            return
        }

        val input = inputView?.findViewById<EditText>(R.id.input_text)
        val imagePreviewContainer = inputView?.findViewById<LinearLayout>(R.id.image_preview_container)
        
        // 初始化图片预览区域（子任务6：支持多张图片）
        setupImagePreview(imagePreviewContainer)
        
        // 如果存在最近输入的内容，恢复显示（用于快速重新发送）
        // 注意：只在用户主动打开输入框时恢复，发送成功后不清空lastInputContent，方便用户重新发送
        if (lastInputContent.isNotEmpty()) {
            input?.setText(lastInputContent)
            // 将光标移到文本末尾，方便用户继续编辑
            input?.setSelection(lastInputContent.length)
            Log.d("FloatingBall", "已恢复最近输入内容: $lastInputContent")
        }
        
        // 延迟请求焦点和显示输入法，确保视图已完全添加到窗口
        // 使用多次延迟和重试机制，确保输入法能够正确弹出
        inputView?.post {
        input?.requestFocus()  // Request focus for input
            Log.d("FloatingBall", "输入框已请求焦点")
            
            // 第一次尝试显示输入法（延迟50ms，确保焦点已设置）
            inputView?.postDelayed({
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                if (imm != null && input != null && input.hasFocus()) {
                    val result = imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT)
                    Log.d("FloatingBall", "第一次尝试显示输入法，结果: $result")
                    
                    // 如果第一次失败，延迟100ms后重试
                    if (!result) {
                        inputView?.postDelayed({
                            val retryResult = imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT)
                            Log.d("FloatingBall", "重试显示输入法，结果: $retryResult")
                            
                            // 如果仍然失败，再次延迟200ms后最后一次尝试
                            if (!retryResult) {
                                inputView?.postDelayed({
                                    val finalResult = imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT)
                                    Log.d("FloatingBall", "最后一次尝试显示输入法，结果: $finalResult")
                                }, 200)
                            }
                        }, 100)
                    }
                } else {
                    Log.w("FloatingBall", "输入法管理器或输入框为空，或输入框未获得焦点")
                }
            }, 50)
        }

        // 监听输入法显示/隐藏，动态调整输入框位置和高度
        // 注意：TYPE_APPLICATION_OVERLAY 类型的窗口不支持 SOFT_INPUT_ADJUST_RESIZE，
        // 需要手动监听输入法高度并调整窗口位置和高度
        keyboardLayoutListener = object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                inputView?.let { view ->
                    val rect = android.graphics.Rect()
                    // 使用根视图获取可见区域，避免窗口高度变化影响计算
                    view.rootView.getWindowVisibleDisplayFrame(rect)
                    val screenHeight = resources.displayMetrics.heightPixels
                    // 计算输入法高度：屏幕高度 - 可见区域底部
                    val keypadHeight = screenHeight - rect.bottom
                    
                    // 最小输入法高度阈值：0（屏幕底部），只要检测到输入法高度大于0就调整位置
                    val minKeypadHeight = 0  // 默认为屏幕底部（0）
                    
                    // 如果输入法显示（高度超过阈值），调整输入框位置和高度
                    if (keypadHeight > minKeypadHeight) {
                        // 输入法已显示，将输入框向上移动输入法的高度，并调整窗口高度
                        inputParams?.let { params ->
                            // 窗口高度 = 输入法高度 + 最小高度，确保输入框完整显示
                            val newHeight = keypadHeight + dpToPx(inputMinHeightDp)
                            val targetHeight = newHeight.coerceAtLeast(dpToPx(inputMinHeightDp))  // 确保不低于最小高度
                            val targetY = -keypadHeight  // 负数表示向上移动
                            
                            // 只有当位置或高度发生变化时才更新，避免频繁更新
                            if (params.height != targetHeight || params.y != targetY) {
                                params.height = targetHeight
                                params.y = targetY
                                try {
                                    windowManager.updateViewLayout(view, params)
                                    Log.d("FloatingBall", "输入框已调整到输入法上方 - 屏幕高度: $screenHeight, 可见区域底部: ${rect.bottom}, 输入法高度: $keypadHeight, 窗口高度: ${params.height}, y: ${params.y}, inputMinHeightDp: $inputMinHeightDp")
                                } catch (e: Exception) {
                                    Log.e("FloatingBall", "更新输入框位置失败: ${e.message}", e)
                                }
                            }
                        }
                    } else {
                        // 输入法已隐藏，恢复到底部并恢复最小高度
                        inputParams?.let { params ->
                            val targetHeight = dpToPx(inputMinHeightDp)  // 恢复最小高度
                            val targetY = 0  // 恢复到底部
                            
                            // 只有当位置或高度发生变化时才更新，避免频繁更新
                            if (params.height != targetHeight || params.y != targetY) {
                                params.height = targetHeight
                                params.y = targetY
                                try {
                                    windowManager.updateViewLayout(view, params)
                                    Log.d("FloatingBall", "输入框已恢复到底部，窗口高度: ${params.height}, 输入法高度: $keypadHeight, inputMinHeightDp: $inputMinHeightDp")
                                } catch (e: Exception) {
                                    Log.e("FloatingBall", "更新输入框位置失败: ${e.message}", e)
                                }
                            }
                        }
                    }
                }
            }
        }
        inputView?.viewTreeObserver?.addOnGlobalLayoutListener(keyboardLayoutListener)

        val sendButton = inputView?.findViewById<ImageButton>(R.id.send_button)

        // 根据输入框文字动态切换按钮图标
        // 有文字时显示发送图标（白色，蓝色背景），无文字时显示加号图标（深色，浅色背景）
        val updateButtonIcon = { text: String ->
            val hasText = text.trim().isNotEmpty()
            sendButton?.let { button ->
                if (hasText) {
                    // 有文字：显示发送图标（白色），蓝色背景
                    button.setImageResource(R.drawable.ic_send)
                    button.setBackgroundResource(R.drawable.ios_circle_button)
                } else {
                    // 无文字：显示加号图标（深色），浅色背景
                    button.setImageResource(R.drawable.ic_add_circle)
                    button.setBackgroundResource(R.drawable.ios_circle_button_gray)
                }
            }
        }

        // 添加文字变化监听器
        input?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                // 不需要处理
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // 不需要处理
            }

            override fun afterTextChanged(s: Editable?) {
                // 文字变化后更新按钮图标
                updateButtonIcon(s?.toString() ?: "")
            }
        })

        // 初始化按钮图标（根据当前输入框内容）
        val currentText = input?.text?.toString() ?: ""
        updateButtonIcon(currentText)

        sendButton?.setOnClickListener {
            val content = input?.text.toString().trim()  // 去除首尾空格
            
            // 如果有选择的图片，发送带图片的消息（支持多张图片）
            if (selectedImages.isNotEmpty()) {
                sendMessageWithImages(content, selectedImages.map { it.base64 })
                // 发送后清除图片预览
                removeImagePreview()
                return@setOnClickListener
            }
            if (content.isNotEmpty()) {
                // 有文字时：发送消息
                // 保存最近输入的内容，用于快速重新发送（如果发送失败）
                lastInputContent = content
                
                // 在关闭前清空输入框，但保留内容在内存中（已保存到lastInputContent）
                // 这样用户可以看到输入框立即清空，但内容不会丢失
                input?.setText("")
                
                // 隐藏输入法（在关闭输入框前先隐藏，避免闪烁）
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                imm?.hideSoftInputFromWindow(input?.windowToken, 0)
                
                // 立即关闭输入框，无需等待API调用完成
                closeInput()
                isInputOpen = false
                
                // 显示对话框并添加用户消息气泡
                if (!isDialogOpen) {
                    ensureConversationSession()
                    showDialogWithBubbles()
                    isDialogOpen = true
                } else {
                    ensureConversationSession()
                }
                addDialogBubble(content, true)
                
                // 调用API（异步执行，不阻塞UI）
                sendMessage(content)  // Call real API
                
                Log.d("FloatingBall", "消息已发送，输入框已关闭，API调用进行中，已保存最近输入内容: $lastInputContent")
            } else {
                // 无文字时：收回输入法，弹出底部菜单
                // 收回输入法
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                imm?.hideSoftInputFromWindow(input?.windowToken, 0)
                
                Log.d("FloatingBall", "输入内容为空，收回输入法并弹出底部菜单")
                
                // 显示底部弹出菜单（子任务4中会实现完整菜单，这里先准备框架）
                showBottomMenu()
            }
        }
    }

    private fun showDialogWithBubbles(userText: String = "", aiResponse: String = "") {
        dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_bubble, null as ViewGroup?)
        val displayMetrics = resources.displayMetrics
        val fixedHeight = (displayMetrics.heightPixels * 0.25f).toInt()
        dialogParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            fixedHeight,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        dialogParams!!.gravity = Gravity.TOP
        windowManager.addView(dialogView, dialogParams)
        clearDialogBubbles()
        if (userText.isNotEmpty()) addDialogBubble(userText, true)
        if (aiResponse.isNotEmpty()) addDialogBubble(aiResponse, false)
        // 对话框显示后，延迟更新滑动区的显示状态（等待布局完成）
        dialogView?.postDelayed({
            updateScrollPadVisibility()
        }, 100)
        
    }

    private fun clearDialogBubbles() {
        dialogView?.findViewById<LinearLayout>(R.id.dialog_container)?.removeAllViews()
        // 清空提示框
        hideSmartSuggestions()
        // 清空消息后，更新滑动区的显示状态
        dialogView?.postDelayed({
            updateScrollPadVisibility()
        }, 50)
    }

    private fun addDialogBubble(text: String, isUser: Boolean) {
        if (dialogView == null) return
        val container = dialogView?.findViewById<LinearLayout>(R.id.dialog_container) ?: return
        val bubble = TextView(this).apply {
            this.text = text
            textSize = 16f
            setTextColor(if (isUser) Color.WHITE else Color.parseColor("#1E1E1E"))
            background = ContextCompat.getDrawable(
                this@FloatingBallService,
                if (isUser) R.drawable.bubble_user else R.drawable.bubble_ai
            )
            setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8))
        }
        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.bottomMargin = dpToPx(8)
        if (isUser) {
            params.gravity = Gravity.END
            params.marginStart = dpToPx(120)
            params.marginEnd = dpToPx(10)
        } else {
            params.gravity = Gravity.START
            params.marginStart = dpToPx(16)
            params.marginEnd = dpToPx(48)
        }
        bubble.layoutParams = params
        container.addView(bubble)
        dialogView?.findViewById<ScrollView>(R.id.dialog_scroll)?.post {
            dialogView?.findViewById<ScrollView>(R.id.dialog_scroll)?.fullScroll(View.FOCUS_DOWN)
            // 添加消息后，更新滑动区的显示状态
            updateScrollPadVisibility()
        }
    }

    private fun closeDialog() {
        if (dialogView != null) {
            windowManager.removeView(dialogView)
            dialogView = null
        }
        isDialogOpen = false
        // 关闭对话框后，隐藏滑动区
        hideScrollPad()
        
        // 隐藏智能提示框
        hideSmartSuggestions()
    }

    private fun updateScrollPadVisibility() {
        if (dialogView == null) {
            // 如果对话框不存在，隐藏滑动区
            hideScrollPad()
            return
        }
        
        val scrollView = dialogView?.findViewById<ScrollView>(R.id.dialog_scroll)
        if (scrollView == null) {
            hideScrollPad()
            return
        }
        
        // 检查内容是否需要滚动：内容高度 > 可视高度
        scrollView.post {
            val scrollViewHeight = scrollView.height
            val scrollViewContentHeight = scrollView.getChildAt(0)?.height ?: 0
            
            val needsScroll = scrollViewContentHeight > scrollViewHeight
            
            Log.d("ScrollPad", "检查滚动需求: 内容高度=$scrollViewContentHeight, 可视高度=$scrollViewHeight, 需要滚动=$needsScroll")
            
            if (needsScroll) {
                // 需要滚动，显示滑动区
                showScrollPad()
            } else {
                // 不需要滚动，隐藏滑动区
                hideScrollPad()
            }
        }
    }
    
    private fun showScrollPad() {
        if (scrollPadViewLeft == null || scrollPadParamsLeft == null) {
            setupScrollPad()
            // setupScrollPad后，滑动区应该已经创建
            if (scrollPadViewLeft == null || scrollPadParamsLeft == null) {
                Log.e("ScrollPad", "创建滑动区失败")
                return
            }
        }
        
        // 显示左侧滑动区
        try {
            if (scrollPadViewLeft?.parent == null) {
                windowManager.addView(scrollPadViewLeft, scrollPadParamsLeft)
                Log.d("ScrollPad", "显示左侧滑动区")
            } else {
                scrollPadViewLeft?.visibility = View.VISIBLE
            }
        } catch (e: Exception) {
            Log.e("ScrollPad", "显示左侧滑动区失败: ${e.message}", e)
        }
    }
    
    private fun hideScrollPad() {
        // 隐藏左侧滑动区
        if (scrollPadViewLeft != null) {
            try {
                if (scrollPadViewLeft?.parent != null) {
                    windowManager.removeView(scrollPadViewLeft)
                    Log.d("ScrollPad", "隐藏左侧滑动区")
                }
            } catch (e: Exception) {
                Log.e("ScrollPad", "隐藏左侧滑动区失败: ${e.message}", e)
            }
        }
    }

    /**
     * 显示底部弹出菜单（微信风格：从屏幕底部向上滑出，带半透明遮罩层）
     * 功能：显示相册、截图等选项菜单
     */
    private fun showBottomMenu() {
        // 如果菜单已显示，先关闭
        if (bottomMenuView != null) {
            hideBottomMenu()
            return
        }
        
        try {
            // 创建菜单布局（微信风格：包含遮罩层和菜单内容）
            val menuView = LayoutInflater.from(this).inflate(R.layout.bottom_menu_wechat, null as ViewGroup?)
            bottomMenuView = menuView
            
            // 获取菜单元素
            val menuOverlay = menuView.findViewById<View>(R.id.menu_overlay)
            val menuContent = menuView.findViewById<LinearLayout>(R.id.menu_content)
            val galleryButton = menuView.findViewById<LinearLayout>(R.id.menu_gallery_button)
            val screenshotButton = menuView.findViewById<LinearLayout>(R.id.menu_screenshot_button)
            
            // 遮罩层点击事件：关闭菜单
            menuOverlay?.setOnClickListener {
                hideBottomMenu()
            }
            
            // 相册按钮点击事件
            galleryButton?.setOnClickListener {
                Log.d("FloatingBall", "点击相册按钮")
                openImagePicker()
                hideBottomMenu()
            }
            
            // 截图按钮点击事件（子任务5中会实现）
            screenshotButton?.setOnClickListener {
                Log.d("FloatingBall", "点击截图按钮")
                // TODO: 子任务5中实现截图功能
                hideBottomMenu()
            }
            
            // 创建窗口参数（全屏覆盖，从屏幕底部向上滑出）
            bottomMenuParams = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.BOTTOM
                y = 0
            }
            
            // 添加菜单视图到窗口
            windowManager.addView(menuView, bottomMenuParams)
            
                // 实现从底部向上展开的动画（微信风格）
                // 先测量菜单内容高度
                menuContent.measure(
                    View.MeasureSpec.makeMeasureSpec(resources.displayMetrics.widthPixels, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                )
                val menuHeight = menuContent.measuredHeight
                
                menuContent.alpha = 0f
                menuContent.translationY = menuHeight.toFloat()  // 初始位置在屏幕外（底部）
                menuContent.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(300)
                    .setInterpolator(android.view.animation.DecelerateInterpolator())
                    .start()
            
            // 遮罩层淡入动画
            menuOverlay.alpha = 0f
            menuOverlay.animate()
                .alpha(1f)
                .setDuration(300)
                .start()
            
            Log.d("FloatingBall", "底部菜单已显示（微信风格）")
        } catch (e: Exception) {
            Log.e("FloatingBall", "显示底部菜单失败: ${e.message}", e)
            bottomMenuView = null
            bottomMenuParams = null
        }
    }
    
    /**
     * 隐藏底部菜单（带关闭动画）
     */
    private fun hideBottomMenu() {
        bottomMenuView?.let { view ->
            try {
                val menuContent = view.findViewById<LinearLayout>(R.id.menu_content)
                val menuOverlay = view.findViewById<View>(R.id.menu_overlay)
                
                // 获取菜单内容高度（用于关闭动画）
                val menuHeight = menuContent.height
                val finalHeight = if (menuHeight > 0) menuHeight else dpToPx(200)  // 如果高度为0，使用默认值
                
                // 实现关闭动画（向下滑出并淡出）
                menuContent.animate()
                    .alpha(0f)
                    .translationY(finalHeight.toFloat())
                    .setDuration(250)
                    .setInterpolator(android.view.animation.AccelerateInterpolator())
                    .withEndAction {
                        // 动画结束后移除视图
                        try {
                            windowManager.removeView(view)
                            Log.d("FloatingBall", "底部菜单已关闭")
                        } catch (e: Exception) {
                            Log.e("FloatingBall", "移除底部菜单失败: ${e.message}", e)
                        }
                        bottomMenuView = null
                        bottomMenuParams = null
                    }
                    .start()
                
                // 遮罩层淡出动画
                menuOverlay.animate()
                    .alpha(0f)
                    .setDuration(250)
                    .start()
            } catch (e: Exception) {
                Log.e("FloatingBall", "关闭底部菜单失败: ${e.message}", e)
                // 如果动画失败，直接移除视图
                try {
                    windowManager.removeView(view)
                } catch (removeException: Exception) {
                    Log.e("FloatingBall", "移除底部菜单视图失败: ${removeException.message}", removeException)
                }
                bottomMenuView = null
                bottomMenuParams = null
            }
        }
    }
    
    /**
     * 打开图片选择器（启动ImageGalleryActivity - 新版相册选择界面）
     */
    private fun openImagePicker() {
        try {
            // 先关闭输入框和底部菜单，避免挡住相册选择界面
            closeInput()
            hideBottomMenu()
            
            // 延迟一小段时间，确保输入框已完全关闭
            Handler(Looper.getMainLooper()).postDelayed({
                val intent = Intent(this, ImageGalleryActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                startActivity(intent)
                Log.d("FloatingBall", "已启动相册选择界面")
            }, 100)  // 延迟100ms，确保输入框已关闭
        } catch (e: Exception) {
            Log.e("FloatingBall", "打开相册选择界面失败: ${e.message}", e)
            addDialogBubble("❌ 打开相册失败: ${e.message}", false)
        }
    }
    
    /**
     * 处理选择的多张图片（子任务6）
     * @param imageUris 图片Uri列表
     */
    private fun handleSelectedImages(imageUris: List<Uri>) {
        coroutineScope.launch {
            try {
                addDialogBubble("📷 正在处理${imageUris.size}张图片...", false)
                
                // 清空之前的选中图片
                clearSelectedImages()
                
                // 处理每张图片
                imageUris.forEachIndexed { index, uri ->
                    try {
                        // 从Uri读取图片并转换为Bitmap
                        val bitmap = uriToBitmap(uri)
                        if (bitmap == null) {
                            Log.w("FloatingBall", "图片读取失败: $uri")
                            return@forEachIndexed
                        }
                        
                        // 将图片转换为base64编码（注意：bitmapToBase64内部会创建scaledBitmap，但不回收原始bitmap）
                        val imageBase64 = bitmapToBase64(bitmap)
                        if (imageBase64 == null) {
                            Log.w("FloatingBall", "图片编码失败: $uri")
                            if (!bitmap.isRecycled) {
                                bitmap.recycle()
                            }
                            return@forEachIndexed
                        }
                        
                        // 创建预览用的bitmap副本（使用copy方法，确保是独立的bitmap）
                        // 注意：bitmapToBase64内部会创建scaledBitmap并回收它，但不会回收原始bitmap
                        // 所以我们需要创建一个独立的预览bitmap，然后可以安全地回收原始bitmap
                        val previewBitmap = bitmap.copy(bitmap.config ?: Bitmap.Config.ARGB_8888, false)  // false表示不共享像素数据
                        
                        // 添加到选中列表（注意：previewBitmap是独立的，不会受原始bitmap回收影响）
                        selectedImages.add(SelectedImageItem(uri, previewBitmap, imageBase64))
                        
                        // 现在可以安全地回收原始bitmap（因为previewBitmap是独立的副本，且base64已编码完成）
                        try {
                            if (!bitmap.isRecycled) {
                                bitmap.recycle()
                            }
                        } catch (e: Exception) {
                            Log.w("FloatingBall", "回收原始bitmap失败: ${e.message}")
                        }
                        
                        Log.d("FloatingBall", "已处理图片 ${index + 1}/${imageUris.size}: $uri")
                    } catch (e: Exception) {
                        Log.e("FloatingBall", "处理图片失败: $uri, ${e.message}", e)
                    }
                }
                
                // 如果输入框未打开，先打开输入框
                if (!isInputOpen || inputView == null) {
                    withContext(Dispatchers.Main) {
                        // 注意：showInputBottomSheet可能会清理旧的bitmap，所以要在处理完图片后再打开
                        // 但这里我们需要先打开输入框，所以需要确保bitmap不会被清理
                        showInputBottomSheet()
                        isInputOpen = true
                        Log.d("FloatingBall", "已打开输入框以显示图片预览")
                    }
                    // 等待输入框完全加载
                    delay(200)
                }
                
                // 显示图片预览列表（在主线程）
                withContext(Dispatchers.Main) {
                    showImagePreviewList()
                }
                
                if (selectedImages.isNotEmpty()) {
                    addDialogBubble("✅ 已选择${selectedImages.size}张图片", false)
                } else {
                    addDialogBubble("❌ 图片处理失败，请重试", false)
                }
                
            } catch (e: Exception) {
                Log.e("FloatingBall", "处理选择的图片失败: ${e.message}", e)
                addDialogBubble("❌ 处理图片失败: ${e.message}", false)
                clearSelectedImages()
            }
        }
    }
    
    /**
     * 处理选择的图片（单张，旧版兼容）
     * @param imageUri 图片Uri
     */
    private fun handleSelectedImage(imageUri: Uri) {
        coroutineScope.launch {
            try {
                addDialogBubble("📷 正在处理图片...", false)
                
                // 从Uri读取图片并转换为Bitmap
                val bitmap = uriToBitmap(imageUri)
                if (bitmap == null) {
                    addDialogBubble("❌ 图片读取失败，请重试", false)
                    return@launch
                }
                
                // 将图片转换为base64编码
                val imageBase64 = bitmapToBase64(bitmap)
                if (imageBase64 == null) {
                    addDialogBubble("❌ 图片编码失败，请重试", false)
                    bitmap.recycle()
                    return@launch
                }
                
                // 保存图片数据（用于预览和发送）
                // 注意：需要创建一个新的bitmap副本用于预览，因为原始bitmap可能会被回收
                val previewBitmap = Bitmap.createBitmap(bitmap)
                
                // 回收原始bitmap（已保存副本）
                bitmap.recycle()
                
                // 清空之前的选中图片，添加新图片
                clearSelectedImages()
                selectedImages.add(SelectedImageItem(imageUri, previewBitmap, imageBase64))
                
                // 显示图片预览列表
                showImagePreviewList()
                
                addDialogBubble("✅ 图片已选择，可以发送", false)
                
            } catch (e: Exception) {
                Log.e("FloatingBall", "处理选择的图片失败: ${e.message}", e)
                addDialogBubble("❌ 处理图片失败: ${e.message}", false)
                // 清理资源
                clearSelectedImages()
            }
        }
    }
    
    /**
     * 清空选中的图片
     */
    private fun clearSelectedImages() {
        // 先清除所有ImageView的bitmap引用
        inputView?.findViewById<HorizontalScrollView>(R.id.image_preview_scroll)?.let { scrollView ->
            scrollView.findViewById<LinearLayout>(R.id.image_preview_container)?.let { container ->
                for (i in 0 until container.childCount) {
                    val child = container.getChildAt(i)
                    child.findViewById<ImageView>(R.id.img_thumbnail)?.setImageBitmap(null)
                }
            }
        }
        
        // 然后回收bitmap
        selectedImages.forEach { item ->
            if (!item.bitmap.isRecycled) {
                item.bitmap.recycle()
            }
        }
        selectedImages.clear()
    }
    
    /**
     * 设置图片预览区域（子任务6：支持多张图片）
     */
    private fun setupImagePreview(container: LinearLayout?) {
        // 如果有已选择的图片，显示预览列表
        if (selectedImages.isNotEmpty()) {
            showImagePreviewList()
        }
    }
    
    /**
     * 显示图片预览列表（子任务6：支持多张图片横向滚动）
     */
    private fun showImagePreviewList() {
        val scrollView = inputView?.findViewById<HorizontalScrollView>(R.id.image_preview_scroll)
        val container = inputView?.findViewById<LinearLayout>(R.id.image_preview_container)
        
        if (container == null || scrollView == null) {
            Log.w("FloatingBall", "图片预览容器未找到，inputView=${inputView != null}, isInputOpen=$isInputOpen")
            // 如果输入框未打开，尝试打开它
            if (!isInputOpen || inputView == null) {
                Handler(Looper.getMainLooper()).post {
                    showInputBottomSheet()
                    isInputOpen = true
                    // 延迟后重试
                    Handler(Looper.getMainLooper()).postDelayed({
                        showImagePreviewList()
                    }, 200)
                }
            }
            return
        }
        
        // 清空容器（先清除所有ImageView的bitmap引用，避免使用已回收的bitmap）
        container.removeAllViews()
        
        if (selectedImages.isEmpty()) {
            scrollView.visibility = View.GONE
            return
        }
        
        // 显示滚动视图
        scrollView.visibility = View.VISIBLE
        
        // 为每张图片创建缩略图视图
        selectedImages.forEachIndexed { index, imageItem ->
            val itemView = LayoutInflater.from(this).inflate(R.layout.item_image_preview, container, false)
            
            val thumbnail = itemView.findViewById<ImageView>(R.id.img_thumbnail)
            val deleteButton = itemView.findViewById<ImageButton>(R.id.btn_delete)
            
            // 检查bitmap是否已被回收
            if (imageItem.bitmap.isRecycled) {
                Log.w("FloatingBall", "Bitmap已被回收，跳过显示: ${imageItem.uri}")
                return@forEachIndexed
            }
            
            // 设置缩略图
            try {
                thumbnail.setImageBitmap(imageItem.bitmap)
            } catch (e: Exception) {
                Log.e("FloatingBall", "设置图片缩略图失败: ${e.message}", e)
                return@forEachIndexed
            }
            
            // 设置删除按钮点击事件
            deleteButton.setOnClickListener {
                removeImageAt(index)
            }
            
            // 设置图片点击事件（可选：查看大图）
            thumbnail.setOnClickListener {
                // TODO: 子任务5中实现查看大图功能
                Log.d("FloatingBall", "点击图片: ${imageItem.uri}")
            }
            
            // 添加到容器
            container.addView(itemView)
            
            // 设置间距
            if (index < selectedImages.size - 1) {
                val marginParams = itemView.layoutParams as? LinearLayout.LayoutParams
                marginParams?.marginEnd = dpToPx(8)
            }
        }
        
        Log.d("FloatingBall", "已显示${selectedImages.size}张图片预览")
    }
    
    /**
     * 移除指定索引的图片
     */
    private fun removeImageAt(index: Int) {
        if (index < 0 || index >= selectedImages.size) {
            return
        }
        
        // 先清除ImageView的bitmap引用
        inputView?.findViewById<HorizontalScrollView>(R.id.image_preview_scroll)?.let { scrollView ->
            scrollView.findViewById<LinearLayout>(R.id.image_preview_container)?.let { container ->
                if (index < container.childCount) {
                    val child = container.getChildAt(index)
                    child.findViewById<ImageView>(R.id.img_thumbnail)?.setImageBitmap(null)
                }
            }
        }
        
        // 回收bitmap资源
        val item = selectedImages[index]
        if (!item.bitmap.isRecycled) {
            item.bitmap.recycle()
        }
        selectedImages.removeAt(index)
        
        // 更新预览列表
        showImagePreviewList()
        
        Log.d("FloatingBall", "已删除图片，剩余${selectedImages.size}张")
    }
    
    /**
     * 移除所有图片预览（不回收bitmap，只隐藏视图）
     */
    private fun removeImagePreview() {
        // 先清除所有ImageView的bitmap引用
        inputView?.findViewById<HorizontalScrollView>(R.id.image_preview_scroll)?.let { scrollView ->
            scrollView.findViewById<LinearLayout>(R.id.image_preview_container)?.let { container ->
                for (i in 0 until container.childCount) {
                    val child = container.getChildAt(i)
                    child.findViewById<ImageView>(R.id.img_thumbnail)?.setImageBitmap(null)
                }
            }
            scrollView.visibility = View.GONE
        }
        Log.d("FloatingBall", "图片预览已移除")
    }
    
    /**
     * 将Uri转换为Bitmap
     * @param uri 图片Uri
     * @return Bitmap对象，失败返回null
     */
    private fun uriToBitmap(uri: Uri): Bitmap? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                // Android 9.0+ 使用ImageDecoder
                val source = ImageDecoder.createSource(contentResolver, uri)
                ImageDecoder.decodeBitmap(source)
            } else {
                // Android 8.0及以下使用BitmapFactory
                val inputStream: InputStream? = contentResolver.openInputStream(uri)
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            Log.e("FloatingBall", "Uri转Bitmap失败: ${e.message}", e)
            null
        }
    }
    
    /**
     * 将Bitmap转换为base64编码字符串
     * @param bitmap Bitmap对象
     * @return base64编码字符串，失败返回null
     */
    private fun bitmapToBase64(bitmap: Bitmap): String? {
        return try {
            // 压缩图片以减少base64大小（质量80%，最大宽度/高度1920px）
            val maxSize = 1920
            val width = bitmap.width
            val height = bitmap.height
            val scale = if (width > height) {
                maxSize.toFloat() / width
            } else {
                maxSize.toFloat() / height
            }
            
            val scaledBitmap = if (scale < 1.0f) {
                val scaledWidth = (width * scale).toInt()
                val scaledHeight = (height * scale).toInt()
                Bitmap.createScaledBitmap(bitmap, scaledWidth, scaledHeight, true)
            } else {
                bitmap
            }
            
            // 转换为字节数组
            val outputStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            val byteArray = outputStream.toByteArray()
            
            // 如果缩放过，回收缩放后的bitmap
            if (scaledBitmap != bitmap) {
                scaledBitmap.recycle()
            }
            
            // 转换为base64
            Base64.encodeToString(byteArray, Base64.NO_WRAP)
        } catch (e: Exception) {
            Log.e("FloatingBall", "Bitmap转base64失败: ${e.message}", e)
            null
        }
    }
    
    /**
     * 发送带图片的消息给大模型API
     * @param textContent 文字内容
     * @param imageBase64 图片base64编码
     */
    /**
     * 发送带多张图片的消息（子任务6）
     */
    private fun sendMessageWithImages(textContent: String, imageBase64List: List<String>) {
        // 防止重复发送
        if (isSendingMessage) {
            Log.w("FloatingBall", "消息正在发送中，忽略重复请求")
            return
        }
        
        coroutineScope.launch {
            try {
                isSendingMessage = true
                Log.d("FloatingBall", "开始发送带${imageBase64List.size}张图片的消息，文字长度: ${textContent.length}")
                
                val apiKey = getApiKey()
                if (apiKey.isEmpty()) {
                    Log.w("FloatingBall", "API Key is empty")
                    addDialogBubble("请设置 API Key → 前往「大模型设置」页面配置", false)
                    isSendingMessage = false
                    return@launch
                }
                
                // 构建消息内容（文字 + 多张图片）
                // 注意：当前DeepSeek API可能不支持图片格式，这里先以文本形式发送图片信息
                // 如果API支持图片，需要修改Message格式为支持multimodal content
                val messages = mutableListOf<Message>()
                val imageInfo = if (imageBase64List.isNotEmpty()) {
                    // 只发送图片数量信息，不发送完整的base64（因为太长会导致400错误）
                    "\n[包含${imageBase64List.size}张图片，图片内容已省略]"
                } else {
                    ""
                }
                val combinedContent = if (textContent.isNotEmpty()) {
                    textContent + imageInfo
                } else {
                    "请查看图片" + imageInfo
                }
                messages.add(Message("user", combinedContent))
                
                // 合并到对话历史
                conversationMessages.addAll(messages)
                val requestMessages = conversationMessages.toList()
                
                val messageContent = if (textContent.isNotEmpty()) {
                    "$textContent\n[${imageBase64List.size}张图片]"
                } else {
                    "[${imageBase64List.size}张图片]"
                }
                
                val response = withContext(Dispatchers.IO) {
                    try {
                        RetrofitInstance.api.getChatCompletion(
                            "Bearer $apiKey",
                            ChatRequest(model = "deepseek-chat", messages = requestMessages)
                        )
                    } catch (e: Exception) {
                        Log.e("FloatingBall", "API调用失败: ${e.message}", e)
                        throw e
                    }
                }
                
                // 检查响应
                if (response.choices.isNullOrEmpty()) {
                    isSendingMessage = false
                    addDialogBubble("API 返回数据格式异常 → 请稍后重试", false)
                    return@launch
                }
                
                val aiReply = response.choices.firstOrNull()?.message?.content
                if (aiReply.isNullOrEmpty()) {
                    isSendingMessage = false
                    addDialogBubble("API 返回内容为空 → 请稍后重试", false)
                    return@launch
                }
                
                Log.d("FloatingBall", "收到AI回复: $aiReply")
                addDialogBubble(aiReply, false)
                conversationMessages.add(Message("assistant", aiReply))
                
                // 保存对话记录（文字内容，图片不保存）
                storeMessage(messageContent, aiReply)
                
                // 生成智能提示框
                generateSmartSuggestions(aiReply, selectedCategory)
                
                // API调用成功后，清空最近输入内容和图片
                lastInputContent = ""
                clearSelectedImages()
                removeImagePreview()
                isSendingMessage = false
                Log.d("FloatingBall", "带${imageBase64List.size}张图片的消息发送成功")
                
            } catch (e: Exception) {
                Log.e("FloatingBall", "发送带图片的消息失败: ${e.message}", e)
                isSendingMessage = false
                addDialogBubble("❌ 发送失败: ${e.message}", false)
            }
        }
    }
    
    /**
     * 发送带单张图片的消息（旧版兼容）
     */
    private fun sendMessageWithImage(textContent: String, imageBase64: String) {
        // 防止重复发送
        if (isSendingMessage) {
            Log.w("FloatingBall", "消息正在发送中，忽略重复请求")
            return
        }
        
        coroutineScope.launch {
            try {
                isSendingMessage = true
                Log.d("FloatingBall", "开始发送带图片的消息，文字长度: ${textContent.length}, 图片base64长度: ${imageBase64.length}")
                
                val apiKey = getApiKey()
                if (apiKey.isEmpty()) {
                    Log.w("FloatingBall", "API Key is empty")
                    addDialogBubble("请设置 API Key → 前往「大模型设置」页面配置", false)
                    isSendingMessage = false
                    return@launch
                }
                
                // 构建消息内容（文字 + 图片）
                // 注意：这里假设API支持base64图片，如果API不支持，需要先上传图片获取URL
                val messageContent = if (textContent.isNotEmpty()) {
                    // 如果有文字，将文字和图片一起发送
                    // 格式：文字内容 + [图片: base64数据]
                    "$textContent\n[图片已附加]"
                } else {
                    // 如果只有图片，发送提示
                    "[图片]"
                }
                
                // 检查是否已经添加过用户消息（避免重复添加）
                val lastUserMessage = conversationMessages.lastOrNull { it.role == "user" }
                if (lastUserMessage?.content != messageContent) {
                    conversationMessages.add(Message("user", messageContent))
                }
                
                val requestMessages = conversationMessages.toList()
                val response = withContext(Dispatchers.IO) {
                    try {
                        RetrofitInstance.api.getChatCompletion(
                            "Bearer $apiKey",
                            ChatRequest(model = "deepseek-chat", messages = requestMessages)
                        )
                    } catch (e: Exception) {
                        Log.e("FloatingBall", "API调用失败: ${e.message}", e)
                        throw e
                    }
                }
                
                // 检查响应（response不可能为null，因为suspend函数返回非空类型）
                if (response.choices.isNullOrEmpty()) {
                    isSendingMessage = false
                    addDialogBubble("API 返回数据格式异常 → 请稍后重试", false)
                    return@launch
                }
                
                val aiReply = response.choices.firstOrNull()?.message?.content
                if (aiReply.isNullOrEmpty()) {
                    isSendingMessage = false
                    addDialogBubble("API 返回内容为空 → 请稍后重试", false)
                    return@launch
                }
                
                Log.d("FloatingBall", "收到AI回复: $aiReply")
                addDialogBubble(aiReply, false)
                conversationMessages.add(Message("assistant", aiReply))
                
                // 保存对话记录（文字内容，图片不保存）
                storeMessage(messageContent, aiReply)
                
                // 生成智能提示框
                generateSmartSuggestions(aiReply, selectedCategory)
                
                // API调用成功后，清空最近输入内容和图片
                lastInputContent = ""
                // 清空图片
                clearSelectedImages()
                removeImagePreview()
                isSendingMessage = false
                Log.d("FloatingBall", "带图片的消息发送成功")
                
            } catch (e: Exception) {
                Log.e("FloatingBall", "发送带图片的消息失败: ${e.message}", e)
                isSendingMessage = false
                addDialogBubble("❌ 发送失败: ${e.message}", false)
            }
        }
    }

    private fun closeInput() {
        // 关闭底部菜单（如果正在显示）
        hideBottomMenu()
        
        // 移除输入法监听器
        keyboardLayoutListener?.let { listener ->
            inputView?.viewTreeObserver?.removeOnGlobalLayoutListener(listener)
        }
        keyboardLayoutListener = null
        
        // 隐藏输入法（如果还在显示）
        val input = inputView?.findViewById<EditText>(R.id.input_text)
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(input?.windowToken, 0)
        
        // 清空输入框内容（如果还未清空）
        input?.setText("")
        
        // 清理图片资源
        removeImagePreview()
        
        // 移除输入框视图
        if (inputView != null) {
            try {
            windowManager.removeView(inputView)
                Log.d("FloatingBall", "输入框视图已移除")
            } catch (e: Exception) {
                Log.e("FloatingBall", "移除输入框视图失败: ${e.message}", e)
            }
            inputView = null
        }
        inputParams = null
        isInputOpen = false
        
        Log.d("FloatingBall", "输入框已关闭，状态已重置")
    }

    private fun removeScrollPad() {
        // 移除左侧滑动区
        if (scrollPadViewLeft != null) {
            try {
                windowManager.removeView(scrollPadViewLeft)
                scrollPadViewLeft = null
                scrollPadParamsLeft = null
            } catch (e: Exception) {
                Log.e("ScrollPad", "移除左侧滑动区失败: ${e.message}", e)
            }
        }
    }

    private fun sendBroadcastToApp(action: String, content: String) {
        val intent = Intent(action)
        intent.putExtra("content", content)
        this.applicationContext.sendBroadcast(intent)
    }

    private fun sendMessage(content: String) {
        // 防止重复发送
        if (isSendingMessage) {
            Log.w("FloatingBall", "消息正在发送中，忽略重复请求: $content")
            return
        }
        
        coroutineScope.launch {
            try {
                isSendingMessage = true
                Log.d("FloatingBall", "Starting sendMessage with content: $content")
                val apiKey = getApiKey()
                if (apiKey.isEmpty()) {
                    Log.w("FloatingBall", "API Key is empty")
                    addDialogBubble("请设置 API Key → 前往「大模型设置」页面配置", false)
                    isSendingMessage = false
                    return@launch
                }
                Log.d("FloatingBall", "API Key found, proceeding to call")
                
                // 检查是否已经添加过用户消息（避免重复添加）
                val lastUserMessage = conversationMessages.lastOrNull { it.role == "user" }
                if (lastUserMessage?.content != content) {
                    conversationMessages.add(Message("user", content))
                }
                val requestMessages = conversationMessages.toList()
                val response = withContext(Dispatchers.IO) {
                    try {
                        RetrofitInstance.api.getChatCompletion(
                            "Bearer $apiKey",
                            ChatRequest(model = "deepseek-chat", messages = requestMessages)
                        )
                    } catch (e: SocketTimeoutException) {
                        Log.e("FloatingBall", "Socket Timeout: ${e.message}", e)
                        throw e  // 重新抛出，让外层catch处理
                    } catch (e: ConnectException) {
                        Log.e("FloatingBall", "Connection Error: ${e.message}", e)
                        throw e  // 重新抛出，让外层catch处理
                    } catch (e: UnknownHostException) {
                        Log.e("FloatingBall", "Unknown Host: ${e.message}", e)
                        throw e  // 重新抛出，让外层catch处理
                    } catch (e: IOException) {
                        Log.e("FloatingBall", "IO Error: ${e.message}", e)
                        throw e  // 重新抛出，让外层catch处理
                    } catch (e: HttpException) {
                        Log.e("FloatingBall", "HTTP Error in IO: ${e.code()} - ${e.message()}", e)
                        throw e  // 重新抛出，让外层catch处理
                    } catch (e: Exception) {
                        Log.e("FloatingBall", "API call failed in IO: ${e.message}", e)
                        throw e  // 重新抛出，让外层catch处理
                    }
                }
                
                // 检查响应中的choices是否为空（response不可能为null，因为suspend函数返回非空类型）
                if (response.choices.isNullOrEmpty()) {
                    isSendingMessage = false
                    addDialogBubble("API 返回数据格式异常 → 请稍后重试", false)
                    return@launch
                }
                
                val aiReply = response.choices.firstOrNull()?.message?.content
                if (aiReply.isNullOrEmpty()) {
                    isSendingMessage = false
                    addDialogBubble("API 返回内容为空 → 请稍后重试", false)
                    return@launch
                }
                
                Log.d("FloatingBall", "Received reply: $aiReply")
                addDialogBubble(aiReply, false)
                conversationMessages.add(Message("assistant", aiReply))
                storeMessage(content, aiReply)
                
                // 生成智能提示框
                generateSmartSuggestions(aiReply, selectedCategory)
                
                // API调用成功后，清空最近输入内容（因为已经成功发送，不需要保留）
                lastInputContent = ""
                isSendingMessage = false
                Log.d("FloatingBall", "API调用成功，已清空最近输入内容")
            } catch (e: SocketTimeoutException) {
                Log.e("FloatingBall", "Socket Timeout Error: ${e.message}", e)
                isSendingMessage = false
                // 判断是连接超时还是读取超时，提供更具体的错误信息
                val errorMsg = if (e.message?.contains("timeout") == true) {
                    "请求超时 → 可能是网络较慢或响应较大，请检查网络连接后重试"
                } else {
                    "请求超时 → 请检查网络连接后重试"
                }
                addDialogBubble(errorMsg, false)
            } catch (e: ConnectException) {
                Log.e("FloatingBall", "Connection Error: ${e.message}", e)
                isSendingMessage = false
                addDialogBubble("无法连接服务器 → 请检查网络设置", false)
            } catch (e: UnknownHostException) {
                Log.e("FloatingBall", "Unknown Host Error: ${e.message}", e)
                isSendingMessage = false
                addDialogBubble("无法解析服务器地址 → 请检查网络连接", false)
            } catch (e: IOException) {
                Log.e("FloatingBall", "IO Error: ${e.message}", e)
                isSendingMessage = false
                addDialogBubble("网络传输异常 → 请检查网络连接", false)
            } catch (e: SecurityException) {
                Log.e("FloatingBall", "Permission Error: ${e.message}", e)
                isSendingMessage = false
                addDialogBubble("缺少互联网权限 → 请在系统设置中授予", false)
            } catch (e: HttpException) {
                Log.e("FloatingBall", "HTTP Error: ${e.code()} - ${e.message()}", e)
                isSendingMessage = false
                val errorMsg = when (e.code()) {
                    401 -> "API Key 无效 → 请前往「大模型设置」检查并更新"
                    429 -> "请求过于频繁 → 请等待1分钟后重试"
                    500, 502, 503, 504 -> "服务器异常 → 请稍后重试"
                    in 400..499 -> "请求错误 → 请检查输入内容或API设置"
                    in 500..599 -> "服务器错误 → 请稍后重试"
                    else -> "HTTP ${e.code()} 错误 → 请稍后重试"
                }
                addDialogBubble(errorMsg, false)
            } catch (e: NullPointerException) {
                Log.e("FloatingBall", "Null Pointer Error: ${e.message}", e)
                isSendingMessage = false
                addDialogBubble("响应数据为空 → 请稍后重试", false)
            } catch (e: Exception) {
                Log.e("FloatingBall", "General Error: ${e.message}", e)
                isSendingMessage = false
                addDialogBubble("发生错误 → 请稍后重试", false)
            } catch (t: Throwable) {
                Log.e("FloatingBall", "Unexpected Error: ${t.message}", t)
                isSendingMessage = false
                addDialogBubble("系统异常 → 请重启应用", false)
            }
        }
    }

    private fun storeMessage(userContent: String, aiReply: String) {
        coroutineScope.launch {
            val currentTimestamp = System.currentTimeMillis()
            db.messageDao().insert(
                StoredMessage(
                    role = "user",
                    content = userContent,
                    timestamp = currentTimestamp,
                    conversationId = currentConversationId
                )
            )
            db.messageDao().insert(
                StoredMessage(
                    role = "assistant",
                    content = aiReply,
                    timestamp = System.currentTimeMillis(),
                    conversationId = currentConversationId
                )
            )
        }
    }

    private fun startNewConversation() {
        // 清空历史提示词记录，新会话重新开始
        previousSuggestions.clear()
        Log.d("FloatingBall", "已开始新会话，清空历史提示词记录")
        
        // 检查是否有实际的用户或AI对话内容（排除系统消息）
        val hasRealConversation = conversationMessages.any { 
            it.role == "user" || it.role == "assistant" 
        }
        
        // 直接执行新建对话
        if (!hasRealConversation) {
            // 没有对话内容，直接执行新建对话
            archiveConversation("会话已归档")
            closeInput()
            closeDialog()
            ensureConversationSession()
            showDialogWithBubbles()
            isDialogOpen = true
            addDialogBubble("已开始新会话", false)
            // 自动弹出输入框，方便用户继续输入
            if (!isInputOpen) {
                showInputBottomSheet()
                isInputOpen = true
                Log.d("FloatingBall", "新建对话后自动弹出输入框")
            }
        }
    }

    override fun onInterrupt() {}
    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) {
        // 过滤掉输入法相关的事件，避免干扰输入法的无障碍处理
        event?.packageName?.let { packageName ->
            if (packageName.contains("inputmethod") || 
                packageName.contains("sogou") || 
                packageName.contains("ime")) {
                return
            }
        }
        // 我们的服务主要用于悬浮窗，不需要处理其他无障碍事件
    }
    override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
        super.onConfigurationChanged(newConfig)
        // 处理屏幕旋转等配置变化
        // 如果输入框正在显示，重新调整位置以适应新的屏幕尺寸
        if (isInputOpen && inputView != null) {
            inputView?.post {
                // 重新计算并调整输入框位置
                keyboardLayoutListener?.onGlobalLayout()
                Log.d("FloatingBall", "配置变化，已重新调整输入框位置")
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        // 不再需要注销MediaProjection权限接收器
        
        // 注销图片选择结果接收器
        imagePickerReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (e: Exception) {
                Log.e("FloatingBall", "注销图片选择接收器失败: ${e.message}", e)
            }
        }
        imagePickerReceiver = null
        
        archiveConversation("服务结束，自动归档")
        if (floatingView != null) windowManager.removeView(floatingView)
        if (dialogView != null) windowManager.removeView(dialogView)
        removeScrollPad()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        setupFloatingBall()  // Remove delay
    }

    // Add or modify getApiKey to be accessible
    private fun getApiKey(): String {
        val prefs = this.applicationContext.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        return prefs.getString("api_key", "") ?: ""  // Assume stored in prefs
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }
    
    /**
     * 触发轻微震动反馈（iOS风格）
     * @param duration 震动时长（毫秒），默认10ms
     */
    private fun vibrate(duration: Long = 10) {
        // 在方法入口立即打印日志，确保方法被调用
        Log.d("FloatingBall", "🔔 [震动方法入口] 尝试触发震动: duration=$duration, vibrator=${vibrator != null}, Thread=${Thread.currentThread().name}")
        
        if (vibrator == null) {
            Log.w("FloatingBall", "❌ [震动方法] 震动器未初始化")
            return
        }
        
        // 检查震动器是否可用
        val hasVibrator = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                vibrator?.hasVibrator() ?: false
            } else {
                @Suppress("DEPRECATION")
                (vibrator as? Vibrator)?.hasVibrator() ?: false
            }
        } catch (e: Exception) {
            Log.e("FloatingBall", "检查震动器失败", e)
            true  // 如果检查失败，假设支持震动，继续尝试
        }
        
        Log.d("FloatingBall", "震动器可用性: $hasVibrator")
        
        if (!hasVibrator) {
            Log.w("FloatingBall", "❌ 设备不支持震动")
            return
        }
        
        try {
            // 确保在主线程执行震动
            if (Looper.myLooper() == Looper.getMainLooper()) {
                Log.d("FloatingBall", "✅ 在主线程执行震动")
            } else {
                Log.w("FloatingBall", "⚠️ 不在主线程，切换到主线程执行震动")
                Handler(Looper.getMainLooper()).post {
                    executeVibrate(duration)
                }
                return
            }
            
            executeVibrate(duration)
        } catch (e: SecurityException) {
            Log.e("FloatingBall", "❌ 震动权限不足", e)
        } catch (e: Exception) {
            Log.e("FloatingBall", "❌ 震动失败", e)
        }
    }
    
    /**
     * 执行震动（内部方法）
     */
    private fun executeVibrate(duration: Long) {
        if (vibrator == null) {
            Log.e("FloatingBall", "❌ [executeVibrate] 震动器为null")
            return
        }
        
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Android 8.0+ 使用VibrationEffect
                // 直接使用最大强度255，确保用户能明显感受到
                val amplitude = 255  // 使用最大强度
                Log.d("FloatingBall", "🔧 [executeVibrate] 创建震动效果: duration=$duration, amplitude=$amplitude")
                val effect = VibrationEffect.createOneShot(duration, amplitude)
                Log.d("FloatingBall", "🔧 [executeVibrate] 震动效果已创建，准备调用vibrate()")
                
                // 不使用安全调用，直接调用，确保真的执行
                vibrator!!.vibrate(effect)
                
                Log.d("FloatingBall", "✅ [executeVibrate] vibrate()方法已调用: 时长=${duration}ms, 强度=$amplitude (最大强度) (Android ${Build.VERSION.SDK_INT})")
            } else {
                // Android 8.0以下使用deprecated方法
                Log.d("FloatingBall", "🔧 [executeVibrate] 使用旧版本震动方法")
                @Suppress("DEPRECATION")
                vibrator!!.vibrate(duration)
                Log.d("FloatingBall", "✅ [executeVibrate] vibrate()方法已调用: 时长=${duration}ms (旧版本 Android ${Build.VERSION.SDK_INT})")
            }
        } catch (e: SecurityException) {
            Log.e("FloatingBall", "❌ [executeVibrate] 震动权限不足", e)
        } catch (e: Exception) {
            Log.e("FloatingBall", "❌ [executeVibrate] 震动执行失败", e)
            e.printStackTrace()
        }
    }
    
    /**
     * 展开悬浮球：从缩小状态展开显示四个功能按钮（带动画效果）
     */
    private fun expandFromSidebar() {
        if (params == null || floatingView == null || !isCollapsed) {
            return
        }
        
        Log.d("FloatingBall", "展开悬浮球（带动画）")
        
        val startWidth = dpToPx(collapsedBallWidthDp)
        val endWidth = dpToPx(expandedBallWidthDp)
        
        // 移除当前视图
        try {
            windowManager.removeView(floatingView)
        } catch (e: Exception) {
            Log.e("FloatingBall", "移除视图失败", e)
        }
        
        // 加载展开状态的布局
        floatingView = LayoutInflater.from(this).inflate(R.layout.floating_ball, null, false)
        
        // 初始状态：设置为缩小状态的宽度，透明度稍低
        params!!.width = startWidth
        params!!.height = WindowManager.LayoutParams.WRAP_CONTENT
        params!!.x = dpToPx(ballRightMarginDp)
        params!!.y = 0
        
        // 重新添加视图
        try {
            windowManager.addView(floatingView, params)
        } catch (e: Exception) {
            Log.e("FloatingBall", "添加视图失败", e)
            return
        }
        
        // 初始透明度
        floatingView?.alpha = 0.7f
        
        // 设置按钮点击事件
        val toggleButton = floatingView?.findViewById<Button>(R.id.toggle_button)
        val ocrButton = floatingView?.findViewById<Button>(R.id.ocr_button)
        val closeButton = floatingView?.findViewById<Button>(R.id.close_button)
        val newConversationButton = floatingView?.findViewById<Button>(R.id.new_conversation_button)
        
        toggleButton?.setOnClickListener {
            animateButtonClick(toggleButton) {
                if (!isInputOpen) {
                    showInputBottomSheet()
                    isInputOpen = true
                    Log.d("FloatingBall", "Input sheet shown")
                } else {
                    closeInput()
                    isInputOpen = false
                }
            }
        }
        
        ocrButton?.setOnClickListener {
            animateButtonClick(ocrButton) {
                // 检查是否可以截屏（需要无障碍服务已启用且Android 9.0+）
                if (!canTakeScreenshot()) {
                    Log.w("FloatingBall", "无法截屏：无障碍服务未启用或Android版本过低")
                    if (isDialogOpen) {
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
                            addDialogBubble("需要Android 9.0以上版本才能使用OCR功能", false)
                        } else {
                            addDialogBubble("需要启用无障碍服务才能使用OCR功能 → 请前往设置开启", false)
                        }
                    }
                    return@animateButtonClick
                }
                
                Log.d("FloatingBall", "开始截屏并执行OCR识别")
                
                // 添加视觉反馈：震动和屏幕闪烁效果
                vibrator?.let { v ->
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            v.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                        } else {
                            @Suppress("DEPRECATION")
                            v.vibrate(50)
                        }
                    } catch (e: Exception) {
                        Log.w("FloatingBall", "震动失败: ${e.message}")
                    }
                }
                
                // 屏幕闪烁效果：快速改变悬浮球透明度
                floatingView?.let { view ->
                    val originalAlpha = view.alpha
                    val animator = ObjectAnimator.ofFloat(view, "alpha", originalAlpha, 0.3f, originalAlpha)
                    animator.duration = 200
                    animator.start()
                }
                
                if (isDialogOpen) {
                    addDialogBubble("📸 正在截屏...", false)
                }
                
                // 执行截屏（子任务2-7中实现OCR识别逻辑）
                // 注意：takeScreenshot() 是静默的，不会触发系统截屏动画，也不会保存到相册
                // 这是正常行为，因为它是为程序化获取屏幕内容设计的
                captureScreen { bitmap ->
                    if (bitmap != null) {
                        Log.d("FloatingBall", "截屏成功，开始OCR识别，Bitmap尺寸: ${bitmap.width}x${bitmap.height}")
                        
                        // 截屏成功反馈：震动
                        vibrator?.let { v ->
                            try {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    v.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE))
                                } else {
                                    @Suppress("DEPRECATION")
                                    v.vibrate(100)
                                }
                            } catch (e: Exception) {
                                Log.w("FloatingBall", "震动失败: ${e.message}")
                            }
                        }
                        
                        // 可选：自动保存截图到相册（如果设置启用）
                        if (isAutoSaveScreenshotEnabled()) {
                            val saved = saveScreenshotToGallery(bitmap)
                            if (saved) {
                                Log.d("FloatingBall", "截图已自动保存到相册")
                                if (isDialogOpen) {
                                    addDialogBubble("📸 截图已保存到相册", false)
                                }
                            } else {
                                Log.w("FloatingBall", "自动保存截图失败")
                                if (isDialogOpen) {
                                    addDialogBubble("⚠️ 保存截图失败", false)
                                }
                            }
                        }
                        
                        // 开始OCR识别
                        if (isDialogOpen) {
                            addDialogBubble("🔍 正在识别文本...", false)
                        }
                        
                        // 调用OCR识别（使用中文识别器，识别准确率更高）
                        OcrHelper.recognizeText(
                            bitmap = bitmap,
                            useChineseRecognizer = true,
                            onSuccess = { recognizedText ->
                                Log.d("FloatingBall", "OCR识别成功，识别文本长度: ${recognizedText.length}")
                                
                                // 检查识别结果是否为空（虽然OcrHelper已经处理，但这里再检查一次以确保安全）
                                if (recognizedText.isBlank()) {
                                    Log.w("FloatingBall", "OCR识别结果为空")
                                    Handler(Looper.getMainLooper()).post {
                                        if (isDialogOpen) {
                                            addDialogBubble("⚠️ 未识别到文本内容 → 请确保图片中包含清晰的文字，或尝试重新截屏", false)
                                        }
                                        // 释放Bitmap资源
                                        try {
                                            bitmap.recycle()
                                        } catch (e: Exception) {
                                            Log.w("FloatingBall", "释放Bitmap资源失败: ${e.message}")
                                        }
                                    }
                                    return@recognizeText
                                }
                                
                                // 在主线程更新UI
                                Handler(Looper.getMainLooper()).post {
                                    try {
                                        // 检查输入框是否已打开
                                        val input = inputView?.findViewById<EditText>(R.id.input_text)
                                        val isInputOpen = inputView != null && isDialogOpen && input != null
                                        
                                        if (isInputOpen) {
                                            // 输入框已打开，将识别结果填入输入框
                                            input?.setText(recognizedText)
                                            // 将光标移到文本末尾，方便用户继续编辑
                                            input?.setSelection(recognizedText.length)
                                            // 保存到最近输入内容，方便用户重新发送
                                            lastInputContent = recognizedText
                                            
                                            Log.d("FloatingBall", "OCR识别结果已填入输入框，文本长度: ${recognizedText.length}")
                                            if (isDialogOpen) {
                                                addDialogBubble("✅ OCR识别成功（${recognizedText.length}字），已填入输入框", false)
                                            }
                                        } else {
                                            // 输入框未打开，直接发送识别结果
                                            Log.d("FloatingBall", "输入框未打开，直接发送OCR识别结果，文本长度: ${recognizedText.length}")
                                            if (isDialogOpen) {
                                                addDialogBubble("✅ OCR识别成功（${recognizedText.length}字），正在发送...", false)
                                            }
                                            // 调用sendMessage发送识别结果（会自动保存到对话记录）
                                            sendMessage(recognizedText)
                                        }
                                        
                                        // 释放Bitmap资源
                                        try {
                                            bitmap.recycle()
                                        } catch (e: Exception) {
                                            Log.w("FloatingBall", "释放Bitmap资源失败: ${e.message}")
                                        }
                                    } catch (e: Exception) {
                                        Log.e("FloatingBall", "处理OCR识别结果时发生错误: ${e.message}", e)
                                        if (isDialogOpen) {
                                            addDialogBubble("❌ 处理识别结果失败 → ${e.message ?: "未知错误"}", false)
                                        }
                                        // 确保释放Bitmap资源
                                        try {
                                            bitmap.recycle()
                                        } catch (recycleException: Exception) {
                                            Log.w("FloatingBall", "释放Bitmap资源失败: ${recycleException.message}")
                                        }
                                    }
                                }
                            },
                            onFailure = { exception ->
                                Log.e("FloatingBall", "OCR识别失败: ${exception.message}", exception)
                                
                                // 在主线程更新UI
                                Handler(Looper.getMainLooper()).post {
                                    if (isDialogOpen) {
                                        // 根据不同的错误类型显示友好的提示信息
                                        val errorMessage = when {
                                            exception.message?.contains("未识别到任何文本") == true -> 
                                                "未识别到文本 → 请确保图片中包含清晰的文字，或尝试调整图片角度"
                                            exception.message?.contains("创建输入图像失败") == true -> 
                                                "图片处理失败 → 请重试"
                                            exception.message?.contains("处理OCR识别结果失败") == true -> 
                                                "识别结果处理失败 → 请重试"
                                            else -> 
                                                "OCR识别失败 → ${exception.message ?: "未知错误，请重试"}"
                                        }
                                        addDialogBubble("❌ $errorMessage", false)
                                    }
                                    
                                    // 释放Bitmap资源
                                    try {
                                        bitmap.recycle()
                                    } catch (e: Exception) {
                                        Log.w("FloatingBall", "释放Bitmap资源失败: ${e.message}")
                                    }
                                }
                            }
                        )
                    } else {
                        // 截屏失败：显示详细错误信息
                        Log.e("FloatingBall", "截屏失败，无法获取屏幕内容")
                        Handler(Looper.getMainLooper()).post {
                            if (isDialogOpen) {
                                addDialogBubble("❌ 截屏失败 → 请检查无障碍服务是否已启用，或稍后重试", false)
                            }
                        }
                    }
                }
            }
        }
        
        newConversationButton?.setOnClickListener {
            animateButtonClick(newConversationButton) {
                startNewConversation()
            }
        }
        
        closeButton?.setOnClickListener {
            animateButtonClick(closeButton) {
                // 检查是否有实际的用户或AI对话内容（排除系统消息）
                val hasRealConversation = conversationMessages.any { 
                    it.role == "user" || it.role == "assistant" 
                }
                
                // 直接执行关闭
                if (!hasRealConversation) {
                    // 没有对话内容，直接执行关闭
                    archiveConversation("会话已关闭")
                    closeInput()
                    closeDialog()
                    collapseToSidebar()  // 关闭后自动缩小
                }
            }
        }
        
        // 创建动画组合
        val animatorSet = AnimatorSet()
        
        // 宽度动画：从缩小状态到展开状态，使用弹性插值器
        val widthAnimator = ValueAnimator.ofInt(startWidth, endWidth).apply {
            duration = 200  // 动画时长200ms（加快）
            interpolator = OvershootInterpolator(1.5f)  // iOS风格弹性效果
            
            addUpdateListener { animation ->
                val currentWidth = animation.animatedValue as Int
                params?.let { layoutParams ->
                    layoutParams.width = currentWidth
                    try {
                        windowManager.updateViewLayout(floatingView, layoutParams)
                    } catch (e: Exception) {
                        Log.e("FloatingBall", "更新视图宽度失败", e)
                    }
                }
            }
        }
        
        // 透明度动画：从0.7到1.0，使用减速插值器
        val alphaAnimator = ObjectAnimator.ofFloat(floatingView, "alpha", 0.7f, ballAlpha).apply {
            duration = 180  // 动画时长180ms（加快）
            interpolator = DecelerateInterpolator()  // 减速效果
        }
        
        // 组合动画：同时执行宽度和透明度动画
        animatorSet.playTogether(widthAnimator, alphaAnimator)
        
        // 在动画开始前触发震动（确保震动及时响应）
        Log.d("FloatingBall", "📱 [展开动画] 准备调用震动方法")
        vibrate(10)  // 10ms，iOS风格轻微震动
        Log.d("FloatingBall", "📱 [展开动画] 震动方法调用完成")
        
        animatorSet.addListener(object : android.animation.Animator.AnimatorListener {
            override fun onAnimationStart(animation: android.animation.Animator) {
                Log.d("FloatingBall", "展开动画开始")
            }
            
            override fun onAnimationEnd(animation: android.animation.Animator) {
                Log.d("FloatingBall", "展开动画完成")
                isCollapsed = false
            }
            
            override fun onAnimationCancel(animation: android.animation.Animator) {
                Log.d("FloatingBall", "展开动画取消")
            }
            
            override fun onAnimationRepeat(animation: android.animation.Animator) {
                // 不需要重复
            }
        })
        
        animatorSet.start()
    }
    
    /**
     * 缩小悬浮球：收起成侧边栏样式（带动画效果，与展开动画对称可逆）
     */
    private fun collapseToSidebar() {
        if (params == null || floatingView == null || isCollapsed) {
            return
        }
        
        Log.d("FloatingBall", "缩小悬浮球（带动画，对称可逆）")
        
        val startWidth = dpToPx(expandedBallWidthDp)
        val endWidth = dpToPx(collapsedBallWidthDp)
        
        // 先切换布局（与展开动画对称：展开是先切换布局再动画，收起也是先切换布局再动画）
        try {
            windowManager.removeView(floatingView)
        } catch (e: Exception) {
            Log.e("FloatingBall", "移除视图失败", e)
        }
        
        // 加载缩小状态的布局
        floatingView = LayoutInflater.from(this).inflate(R.layout.floating_ball_collapsed, null, false)
        
        // 初始状态：设置为展开状态的宽度，透明度为正常值（与展开动画对称）
        params!!.width = startWidth
        params!!.height = WindowManager.LayoutParams.WRAP_CONTENT
        params!!.x = dpToPx(ballRightMarginDp)
        params!!.y = 0
        
        // 重新添加视图
        try {
            windowManager.addView(floatingView, params)
        } catch (e: Exception) {
            Log.e("FloatingBall", "添加视图失败", e)
            return
        }
        
        // 初始透明度（与展开动画对称：展开从0.7到1.0，收起从1.0到0.7）
        floatingView?.alpha = ballAlpha
        
        // 整个缩小状态的视图都可以点击，用于展开
        floatingView?.setOnClickListener {
            expandFromSidebar()
        }
        
        // 创建动画组合
        val animatorSet = AnimatorSet()
        
        // 宽度动画：从展开状态到缩小状态，使用弹性插值器（与展开动画对称）
        val widthAnimator = ValueAnimator.ofInt(startWidth, endWidth).apply {
            duration = 200  // 与展开动画时长一致（200ms，加快）
            interpolator = OvershootInterpolator(1.5f)  // 与展开动画弹性系数一致（1.5f）
            
            addUpdateListener { animation ->
                val currentWidth = animation.animatedValue as Int
                params?.let { layoutParams ->
                    layoutParams.width = currentWidth
                    try {
                        windowManager.updateViewLayout(floatingView, layoutParams)
                    } catch (e: Exception) {
                        Log.e("FloatingBall", "更新视图宽度失败", e)
                    }
                }
            }
        }
        
        // 透明度动画：从1.0到0.7，使用减速插值器（与展开动画对称）
        val alphaAnimator = ObjectAnimator.ofFloat(floatingView, "alpha", ballAlpha, 0.7f).apply {
            duration = 180  // 与展开动画时长一致（180ms，加快）
            interpolator = DecelerateInterpolator()  // 与展开动画插值器一致
        }
        
        // 组合动画：同时执行宽度和透明度动画
        animatorSet.playTogether(widthAnimator, alphaAnimator)
        
        // 在动画开始前触发震动（确保震动及时响应）
        Log.d("FloatingBall", "📱 [收起动画] 准备调用震动方法")
        vibrate(10)  // 10ms，iOS风格轻微震动
        Log.d("FloatingBall", "📱 [收起动画] 震动方法调用完成")
        
        animatorSet.addListener(object : android.animation.Animator.AnimatorListener {
            override fun onAnimationStart(animation: android.animation.Animator) {
                Log.d("FloatingBall", "缩小动画开始")
            }
            
            override fun onAnimationEnd(animation: android.animation.Animator) {
                Log.d("FloatingBall", "缩小动画完成")
                isCollapsed = true
            }
            
            override fun onAnimationCancel(animation: android.animation.Animator) {
                Log.d("FloatingBall", "缩小动画取消")
            }
            
            override fun onAnimationRepeat(animation: android.animation.Animator) {
                // 不需要重复
            }
        })
        
        animatorSet.start()
    }

    private fun ensureConversationSession() {
        if (!conversationActive) {
            conversationActive = true
            if (currentConversationId == 0L) {
                currentConversationId = System.currentTimeMillis()
            }
            saveConversationId(currentConversationId)
            resetConversationMessages()
            coroutineScope.launch {
                db.messageDao().insert(
                    StoredMessage(
                        role = "system",
                        content = "新会话开始",
                        timestamp = System.currentTimeMillis(),
                        conversationId = currentConversationId
                    )
                )
            }
        }
    }

    private fun archiveConversation(reason: String) {
        if (!conversationActive) {
            currentConversationId = System.currentTimeMillis()
            saveConversationId(currentConversationId)
            return
        }
        val finishedId = currentConversationId
        coroutineScope.launch {
            db.messageDao().insert(
                StoredMessage(
                    role = "system",
                    content = reason,
                    timestamp = System.currentTimeMillis(),
                    conversationId = finishedId
                )
            )
        }
        conversationActive = false
        currentConversationId = System.currentTimeMillis()
        saveConversationId(currentConversationId)
        conversationMessages.clear()
    }

    private fun resetConversationMessages() {
        conversationMessages.clear()
        conversationMessages.add(defaultSystemMessage)
    }

    private fun loadConversationId(): Long {
        return conversationPrefs.getLong("current_conversation_id", 0L)
    }

    private fun saveConversationId(value: Long) {
        conversationPrefs.edit().putLong("current_conversation_id", value).apply()
    }

    // iOS风格按钮点击动画
    private fun animateButtonClick(button: Button, action: () -> Unit) {
        // 缩放动画：按下时缩小，释放时弹回（iOS风格）
        val scaleDown = ObjectAnimator.ofFloat(button, "scaleX", 1f, 0.90f)
        val scaleDownY = ObjectAnimator.ofFloat(button, "scaleY", 1f, 0.90f)
        scaleDown.duration = 80
        scaleDownY.duration = 80
        scaleDown.interpolator = DecelerateInterpolator()
        scaleDownY.interpolator = DecelerateInterpolator()

        val scaleUp = ObjectAnimator.ofFloat(button, "scaleX", 0.90f, 1f)
        val scaleUpY = ObjectAnimator.ofFloat(button, "scaleY", 0.90f, 1f)
        scaleUp.duration = 250
        scaleUpY.duration = 250
        scaleUp.interpolator = OvershootInterpolator(1.5f)
        scaleUpY.interpolator = OvershootInterpolator(1.5f)

        scaleDown.start()
        scaleDownY.start()

        // 使用Handler延迟执行action，确保动画流畅
        Handler(Looper.getMainLooper()).postDelayed({
            action()
            scaleUp.start()
            scaleUpY.start()
        }, 80)
    }
    
    // 显示确认对话框
    private fun showConfirmDialog(message: String, onYes: () -> Unit, onNo: () -> Unit) {
        // 如果已有确认对话框，先移除
        hideConfirmDialog()
        
        confirmDialogView = LayoutInflater.from(this).inflate(R.layout.confirm_dialog, null as ViewGroup?)
        val messageView = confirmDialogView?.findViewById<TextView>(R.id.dialog_message)
        val yesButton = confirmDialogView?.findViewById<Button>(R.id.btn_yes)
        val noButton = confirmDialogView?.findViewById<Button>(R.id.btn_no)
        
        messageView?.text = message
        
        confirmDialogParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        confirmDialogParams!!.gravity = Gravity.CENTER
        
        windowManager.addView(confirmDialogView, confirmDialogParams)
        
        yesButton?.setOnClickListener {
            hideConfirmDialog()
            onYes()
        }
        
        noButton?.setOnClickListener {
            hideConfirmDialog()
            onNo()
        }
    }
    
    // 隐藏确认对话框
    private fun hideConfirmDialog() {
        if (confirmDialogView != null) {
            try {
                windowManager.removeView(confirmDialogView)
            } catch (e: Exception) {
                Log.e("FloatingBall", "移除确认对话框失败: ${e.message}", e)
            }
            confirmDialogView = null
            confirmDialogParams = null
        }
    }
    
    // 显示加载状态的智能提示框
    private fun showSmartSuggestionsLoading() {
        if (dialogView == null || dialogParams == null) return
        
        // 先清除旧的提示框
        hideSmartSuggestions()
        
        // 计算提示框位置（在对话气泡下方）
        val displayMetrics = resources.displayMetrics
        val screenHeight = displayMetrics.heightPixels
        val dialogHeight = (screenHeight * 0.25f).toInt()
        
        // 创建主容器（水平布局：左侧加载提示，右侧按钮）
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dpToPx(16), 0, dpToPx(16), dpToPx(8))
            background = null  // 透明背景
            gravity = Gravity.TOP
        }
        
        // 创建加载提示容器（垂直布局）
        val loadingContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f  // 占据剩余空间
            ).apply {
                marginEnd = dpToPx(4)  // 容器右边距，贴近按钮
                    }
                }
                
        // 创建加载提示文本
        val loadingView = TextView(this).apply {
            text = "正在生成提示词..."
            textSize = 14f
            setTextColor(Color.parseColor("#8E8E93"))  // iOS浅灰色
            background = ContextCompat.getDrawable(
                this@FloatingBallService,
                R.drawable.bubble_ai
            )
            setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8))
                }
                
        val loadingParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        loadingParams.gravity = Gravity.START
        loadingView.layoutParams = loadingParams
        loadingContainer.addView(loadingView)
        
        // 创建按钮容器（垂直布局，位于右侧）- 复用原有逻辑
        val buttonContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            gravity = Gravity.CENTER_VERTICAL
        }
        
        // 展开/收起按钮（保持当前状态）
        val expandButton = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dpToPx(24), dpToPx(24)).apply {
                bottomMargin = dpToPx(8)
            }
            setImageDrawable(ContextCompat.getDrawable(
                this@FloatingBallService,
                if (isCategoryExpanded) R.drawable.ic_expand_up else R.drawable.ic_expand_down
            ))
            isClickable = true
            isFocusable = true
            setOnClickListener {
                isCategoryExpanded = !isCategoryExpanded
                Log.d("FloatingBall", "展开/收起按钮点击，当前状态: $isCategoryExpanded")
                // 如果正在加载，不重新渲染
            }
        }
        buttonContainer.addView(expandButton)
        
        // 刷新按钮（禁用状态）
        val refreshButton = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dpToPx(24), dpToPx(24))
            setImageDrawable(ContextCompat.getDrawable(
                this@FloatingBallService,
                R.drawable.ic_refresh
            ))
            alpha = 0.5f  // 半透明，表示禁用
            isClickable = false  // 禁用点击
        }
        buttonContainer.addView(refreshButton)
        
        // 将容器添加到主容器
        container.addView(loadingContainer)
        container.addView(buttonContainer)
        
        // 创建独立的窗口来显示加载状态（可接收触摸事件）
        suggestionContainerView = container
        suggestionContainerParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        suggestionContainerParams!!.gravity = Gravity.TOP
        suggestionContainerParams!!.y = dialogHeight + dpToPx(20)  // 位于对话气泡下方，再往下20dp
        
        windowManager.addView(suggestionContainerView, suggestionContainerParams)
    }
    
    // 生成智能提示框
    private fun generateSmartSuggestions(aiReply: String, category: String = "默认") {
        // 保存最后一次AI回复，用于刷新提示词
        lastAiReply = aiReply
        Log.d("FloatingBall", "开始生成智能提示词，分类: $category")
        coroutineScope.launch {
            try {
                val apiKey = getApiKey()
                if (apiKey.isEmpty()) {
                    Log.w("FloatingBall", "API Key为空，跳过生成智能提示")
                    return@launch
                }
                
                // 获取当前分类的prompt引导文本
                val categoryPrompt = categoryPrompts[category] ?: ""
                Log.d("FloatingBall", "分类prompt: $categoryPrompt")
                
                // 构建生成建议提问的请求
                val suggestionPrompt = buildString {
                    append("根据以下对话内容，生成2个简洁的建议提问（每个不超过15字），帮助用户继续对话。\n")
                    append("要求：\n")
                    append("1. 问题要具体、有针对性\n")
                    append("2. 问题要能引导用户深入讨论\n")
                    // 如果分类不是"默认"，添加分类特定的引导
                    if (categoryPrompt.isNotEmpty()) {
                        append("3. $categoryPrompt\n")
                    }
                    // 添加避免重复的要求
                    if (previousSuggestions.isNotEmpty()) {
                        append("4. 重要：必须生成与之前不同的新问题，避免重复。之前已生成的问题包括：\n")
                        previousSuggestions.takeLast(6).forEachIndexed { index, prev ->
                            append("   - ${prev}\n")
                        }
                        append("   请确保新生成的问题在内容、角度或表达方式上与上述问题有明显区别。\n")
                        append("5. 以JSON数组格式返回，格式：[\"问题1\", \"问题2\"]\n\n")
                    } else {
                        if (categoryPrompt.isNotEmpty()) {
                            append("4. 以JSON数组格式返回，格式：[\"问题1\", \"问题2\"]\n\n")
                        } else {
                    append("3. 以JSON数组格式返回，格式：[\"问题1\", \"问题2\"]\n\n")
                        }
                    }
                    append("对话内容：\n")
                    // 只使用最近的几条消息，避免上下文过长
                    val recentMessages = conversationMessages.takeLast(4)
                    recentMessages.forEach { msg ->
                        append("${if (msg.role == "user") "用户" else "AI"}: ${msg.content}\n")
                    }
                }
                
                // 构建system message，根据分类调整
                val systemMessage = buildString {
                    append("你是一个智能对话助手，擅长根据对话内容生成有价值的后续问题。")
                    if (categoryPrompt.isNotEmpty()) {
                        append("当前分类：$category。$categoryPrompt")
                    }
                    if (previousSuggestions.isNotEmpty()) {
                        append("重要：每次生成的问题必须与之前生成的问题不同，要从不同角度、使用不同表达方式，确保每次刷新都能提供新的思考方向。")
                    }
                }
                
                val suggestionMessages = listOf(
                    Message("system", systemMessage),
                    Message("user", suggestionPrompt)
                )
                
                val response = withContext(Dispatchers.IO) {
                    try {
                        RetrofitInstance.api.getChatCompletion(
                            "Bearer $apiKey",
                            ChatRequest(model = "deepseek-chat", messages = suggestionMessages)
                        )
                    } catch (e: Exception) {
                        Log.w("FloatingBall", "生成智能提示失败: ${e.message}")
                        null
                    }
                }
                
                if (response == null || response.choices.isNullOrEmpty() || response.choices.firstOrNull()?.message?.content.isNullOrEmpty()) {
                    Log.w("FloatingBall", "生成智能提示失败: API返回为空")
                    return@launch
                }
                
                val suggestionText = response.choices.first().message.content
                
                // 解析JSON数组
                val suggestions = mutableListOf<String>()
                try {
                    // 尝试提取JSON数组中的字符串
                    val regex = Regex("\"([^\"]+)\"")
                    val matches = regex.findAll(suggestionText)
                    matches.forEach { match ->
                        suggestions.add(match.groupValues[1])
                    }
                    
                    // 如果解析失败，尝试按行分割
                    if (suggestions.isEmpty()) {
                        val lines = suggestionText.split("\n").filter { it.trim().isNotEmpty() }
                        suggestions.addAll(lines.take(2))
                    }
                } catch (e: Exception) {
                    Log.w("FloatingBall", "解析智能提示失败: ${e.message}")
                    return@launch
                }
                
                // 显示提示框（最多2个），保持当前的展开/收起状态
                if (suggestions.isNotEmpty()) {
                    val finalSuggestions = suggestions.take(2)
                    // 将新生成的提示词添加到历史记录（用于避免下次重复）
                    previousSuggestions.addAll(finalSuggestions)
                    // 限制历史记录数量，只保留最近20条（避免列表过长）
                    if (previousSuggestions.size > 20) {
                        previousSuggestions = previousSuggestions.takeLast(20).toMutableList()
                    }
                    Log.d("FloatingBall", "已生成提示词: $finalSuggestions，历史记录数量: ${previousSuggestions.size}")
                    showSmartSuggestions(finalSuggestions)
                } else {
                    // 如果生成失败，隐藏加载状态
                    hideSmartSuggestions()
                }
                
            } catch (e: Exception) {
                Log.w("FloatingBall", "生成智能提示异常: ${e.message}", e)
                // 静默失败，不影响主流程
            }
        }
    }
    
    // 显示智能提示框
    private fun showSmartSuggestions(suggestions: List<String>) {
        if (dialogView == null || dialogParams == null) return
        
        // 保存当前的提示词列表
        currentSuggestions = suggestions
        
        // 先清除旧的提示框
        hideSmartSuggestions()
        
        // 计算提示框位置（在对话气泡下方）
        val displayMetrics = resources.displayMetrics
        val screenHeight = displayMetrics.heightPixels
        val dialogHeight = (screenHeight * 0.25f).toInt()
        
        // 创建主容器（水平布局：左侧提示词，右侧按钮）
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dpToPx(16), 0, dpToPx(16), dpToPx(8))
            background = null  // 透明背景
            gravity = Gravity.TOP
        }
        
        // 创建提示词列表容器（垂直布局）
        val suggestionsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f  // 占据剩余空间
            ).apply {
                marginEnd = dpToPx(4)  // 提示词容器右边距，贴近按钮
            }
        }
        
        // 如果展开，显示分类选项列表
        if (isCategoryExpanded) {
            val categoryContainer = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setPadding(0, 0, 0, dpToPx(8))  // 底部间距
            }
            
            // 创建分类选项
            suggestionCategories.forEach { category ->
                val categoryView = TextView(this).apply {
                    text = category
                    textSize = 13f
                    // 根据选中状态设置样式
                    val isSelected = category == selectedCategory
                    setTextColor(if (isSelected) Color.parseColor("#FFFFFF") else Color.parseColor("#333333"))
                    background = ContextCompat.getDrawable(
                        this@FloatingBallService,
                        if (isSelected) R.drawable.ios_category_item_selected else R.drawable.ios_category_item
                    )
                    setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8))
                    isClickable = true
                    isFocusable = true
                    setOnClickListener {
                        // 选中分类并收起列表
                        selectedCategory = category
                        saveSelectedCategory(category)  // 保存分类选择
                        isCategoryExpanded = false
                        Log.d("FloatingBall", "选中分类: $category")
                        // 重新渲染提示框（收起分类列表）
                        showSmartSuggestions(currentSuggestions)
                    }
                }
                
                val categoryParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dpToPx(40)  // 固定高度40dp
                )
                categoryParams.bottomMargin = dpToPx(6)  // 选项间距
                categoryView.layoutParams = categoryParams
                categoryContainer.addView(categoryView)
            }
            
            suggestionsContainer.addView(categoryContainer)
        }
        
        // 创建提示框
        suggestions.forEach { suggestion ->
            val suggestionView = TextView(this).apply {
                text = suggestion
                textSize = 14f
                setTextColor(Color.parseColor("#007AFF"))  // iOS蓝色
                background = ContextCompat.getDrawable(
                    this@FloatingBallService,
                    R.drawable.bubble_ai
                )
                setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8))
                // 设置为可点击
                isClickable = true
                isFocusable = true
                // 添加点击效果
                setOnClickListener {
                    // 点击后自动发送
                    sendSuggestion(suggestion)
                }
            }
            
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            params.bottomMargin = dpToPx(8)
            params.gravity = Gravity.START
            
            suggestionView.layoutParams = params
            suggestionsContainer.addView(suggestionView)
            suggestionViews.add(suggestionView)
        }
        
        // 创建按钮容器（垂直布局，位于右侧）
        val buttonContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            // 移除左边距，让按钮更贴近提示词
            gravity = Gravity.CENTER_VERTICAL
        }
        
        // 展开/收起按钮
        val expandButton = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dpToPx(24), dpToPx(24)).apply {
                bottomMargin = dpToPx(8)
            }
            // 根据展开状态显示不同的图标
            setImageDrawable(ContextCompat.getDrawable(
                this@FloatingBallService,
                if (isCategoryExpanded) R.drawable.ic_expand_up else R.drawable.ic_expand_down
            ))
            isClickable = true
            isFocusable = true
            setOnClickListener {
                // 切换展开/收起状态
                isCategoryExpanded = !isCategoryExpanded
                Log.d("FloatingBall", "展开/收起按钮点击，当前状态: $isCategoryExpanded")
                // 重新渲染提示框以显示/隐藏分类选项列表
                showSmartSuggestions(currentSuggestions)
            }
        }
        buttonContainer.addView(expandButton)
        
        // 刷新按钮
        val refreshButton = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dpToPx(24), dpToPx(24))
            setImageDrawable(ContextCompat.getDrawable(
                this@FloatingBallService,
                R.drawable.ic_refresh
            ))
            isClickable = true
            isFocusable = true
            setOnClickListener {
                // 重新生成智能提示词
                if (lastAiReply.isNotEmpty()) {
                    Log.d("FloatingBall", "刷新智能提示词，当前分类: $selectedCategory")
                    // 显示加载状态
                    showSmartSuggestionsLoading()
                    // 调用生成方法（传递当前选中的分类，子任务4中会使用）
                    generateSmartSuggestions(lastAiReply, selectedCategory)
                } else {
                    Log.w("FloatingBall", "没有可用的AI回复，无法刷新提示词")
                }
            }
        }
        buttonContainer.addView(refreshButton)
        
        // 将提示词容器和按钮容器添加到主容器
        container.addView(suggestionsContainer)
        container.addView(buttonContainer)
        
        // 创建独立的窗口来显示提示框（可接收触摸事件）
        suggestionContainerView = container
        suggestionContainerParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        suggestionContainerParams!!.gravity = Gravity.TOP
        suggestionContainerParams!!.y = dialogHeight + dpToPx(20)  // 位于对话气泡下方，再往下20dp
        
        windowManager.addView(suggestionContainerView, suggestionContainerParams)
    }
    
    // 隐藏智能提示框
    private fun hideSmartSuggestions() {
        if (suggestionContainerView != null) {
            try {
                windowManager.removeView(suggestionContainerView)
            } catch (e: Exception) {
                Log.e("FloatingBall", "移除智能提示框失败: ${e.message}", e)
            }
            suggestionContainerView = null
            suggestionContainerParams = null
        }
        suggestionViews.clear()
    }
    
    // 发送建议内容（直接发送，不经过输入框）
    private fun sendSuggestion(suggestion: String) {
        // 清除提示框
        hideSmartSuggestions()
        
        // 确保对话框已打开并显示用户消息
        if (!isDialogOpen) {
            ensureConversationSession()
            showDialogWithBubbles()
            isDialogOpen = true
        } else {
            ensureConversationSession()
        }
        
        // 添加用户消息气泡
        addDialogBubble(suggestion, true)
        
        // 调用sendMessage发送
        sendMessage(suggestion)
    }
}

