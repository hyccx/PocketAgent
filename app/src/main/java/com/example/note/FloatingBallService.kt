package com.example.note

import android.accessibilityservice.AccessibilityService
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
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
import android.widget.LinearLayout
import com.example.note.data.ChatRequest
import com.example.note.data.Message
import com.example.note.data.RetrofitInstance
import com.example.note.data.AppDatabase
import com.example.note.data.StoredMessage
import retrofit2.HttpException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.Context
import android.content.SharedPreferences
import android.provider.Settings
import android.net.Uri
import android.graphics.Color
import androidx.core.content.ContextCompat

class FloatingBallService : AccessibilityService() {
    private lateinit var windowManager: WindowManager
    private var floatingView: View? = null
    private var params: WindowManager.LayoutParams? = null
    private var initialX: Int = 0
    private var initialY: Int = 0
    private var initialTouchX: Float = 0f
    private var initialTouchY: Float = 0f

    // Add alpha variables
    private var ballAlpha: Float = 0.8f  // 提高透明度：从 0.8f 调整为 0.5f

    private var dialogView: View? = null
    private var dialogParams: WindowManager.LayoutParams? = null

    private var isInputOpen = false
    private var isDialogOpen = false
    private var inputView: View? = null
    private var inputParams: WindowManager.LayoutParams? = null
    private var isDragging = false
    private val dragHandler = Handler(Looper.getMainLooper())
    private var dragRunnable: Runnable? = null

    private lateinit var db: AppDatabase
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    private var currentConversationId: Long = System.currentTimeMillis()
    private var conversationActive = false
    private var scrollPadView: View? = null
    private var scrollPadParams: WindowManager.LayoutParams? = null
    private var lastScrollPadY: Float = 0f
    private val conversationMessages = mutableListOf<Message>()

    private val scrollPadWidthDp = 50
    private val scrollPadHeightDp = 166
    private val scrollPadTopMarginDp = 50
    private val floatingBallDefaultYOffsetDp = scrollPadTopMarginDp + scrollPadHeightDp + 50
    private val defaultSystemMessage = Message("system", "You are a helpful assistant.")

    private val conversationPrefs: SharedPreferences by lazy {
        this.applicationContext.getSharedPreferences("conversation_state", Context.MODE_PRIVATE)
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        db = AppDatabase.getDatabase(this)
        currentConversationId = loadConversationId()
        if (currentConversationId == 0L) {
            currentConversationId = System.currentTimeMillis()
            saveConversationId(currentConversationId)
        }
    }

    private fun setupFloatingBall() {
        floatingView = LayoutInflater.from(this).inflate(R.layout.floating_ball, null, false)
        params = WindowManager.LayoutParams(
            120,  
            WindowManager.LayoutParams.WRAP_CONTENT,  
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        params!!.gravity = Gravity.TOP or Gravity.RIGHT
        params!!.x = 0
        params!!.y = dpToPx(floatingBallDefaultYOffsetDp)
        windowManager.addView(floatingView, params)

        floatingView?.alpha = ballAlpha

        val toggleButton = floatingView?.findViewById<Button>(R.id.toggle_button)
        val ocrButton = floatingView?.findViewById<Button>(R.id.ocr_button)
        val closeButton = floatingView?.findViewById<Button>(R.id.close_button)
        val newConversationButton = floatingView?.findViewById<Button>(R.id.new_conversation_button)

        toggleButton?.setOnClickListener {
            if (!isInputOpen) {
                showInputBottomSheet()
                isInputOpen = true
                Log.d("FloatingBall", "Input sheet shown")
            } else {
                closeInput()
                isInputOpen = false
            }
        }

        ocrButton?.setOnClickListener {
            sendBroadcastToApp("TRIGGER_OCR", "")
        }

        newConversationButton?.setOnClickListener { startNewConversation() }

        closeButton?.setOnClickListener {
            archiveConversation("会话已关闭")
            closeInput()
            closeDialog()
        }

        val dragTouchListener = View.OnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params?.x ?: 0
                    initialY = params?.y ?: 0
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    dragRunnable?.let { dragHandler.removeCallbacks(it) }
                    dragRunnable = Runnable { isDragging = true }
                    dragHandler.postDelayed(dragRunnable!!, 500)
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    if (isDragging) {
                        params?.let { layoutParams ->
                            layoutParams.x = initialX + (initialTouchX - event.rawX).toInt()
                            layoutParams.y = initialY + (event.rawY - initialTouchY).toInt()
                            windowManager.updateViewLayout(floatingView, layoutParams)
                        }
                        true
                    } else {
                        false
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    dragRunnable?.let { dragHandler.removeCallbacks(it) }
                    val wasDragging = isDragging
                    isDragging = false
                    wasDragging
                }
                else -> false
            }
        }

        val dragTargets = listOf(floatingView, toggleButton, ocrButton, closeButton, newConversationButton)
        dragTargets.forEach { target ->
            target?.setOnTouchListener(dragTouchListener)
        }

        setupScrollPad()
    }

    private fun setupScrollPad() {
        if (scrollPadView != null) return
        scrollPadView = View(this).apply {
            background = ContextCompat.getDrawable(this@FloatingBallService, R.drawable.scroll_pad_background)
            alpha = ballAlpha
        }
        scrollPadParams = WindowManager.LayoutParams(
            dpToPx(scrollPadWidthDp),
            dpToPx(scrollPadHeightDp),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 0
            y = dpToPx(scrollPadTopMarginDp)
        }
        windowManager.addView(scrollPadView, scrollPadParams)
        scrollPadView?.setOnTouchListener { _, event ->
            val scrollView = dialogView?.findViewById<ScrollView>(R.id.dialog_scroll)
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    lastScrollPadY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dy = lastScrollPadY - event.rawY
                    lastScrollPadY = event.rawY
                    if (scrollView != null) {
                        scrollView.scrollBy(0, dy.toInt())
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> true
                else -> false
            }
        }
    }

    private fun showInputBottomSheet() {
        inputView = LayoutInflater.from(this).inflate(R.layout.input_bottom_sheet, null as ViewGroup?)
        inputParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        inputParams!!.gravity = Gravity.BOTTOM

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
        }

        val input = inputView?.findViewById<EditText>(R.id.input_text)
        input?.requestFocus()  // Request focus for input

        val sendButton = inputView?.findViewById<Button>(R.id.send_button)

        sendButton?.setOnClickListener {
            val content = input?.text.toString()
            if (content.isNotEmpty()) {
                closeInput()
                isInputOpen = false
                if (!isDialogOpen) {
                    ensureConversationSession()
                    showDialogWithBubbles()
                    isDialogOpen = true
                } else {
                    ensureConversationSession()
                }
                addDialogBubble(content, true)
                sendMessage(content)  // Call real API
            }
        }
    }

    private fun showDialogWithBubbles(userText: String = "", aiResponse: String = "") {
        dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_bubble, null as ViewGroup?)
        val displayMetrics = resources.displayMetrics
        val fixedHeight = (displayMetrics.heightPixels * 0.45f).toInt()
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
    }

    private fun clearDialogBubbles() {
        dialogView?.findViewById<LinearLayout>(R.id.dialog_container)?.removeAllViews()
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
            params.marginEnd = dpToPx(40)
        } else {
            params.gravity = Gravity.START
            params.marginStart = dpToPx(16)
            params.marginEnd = dpToPx(48)
        }
        bubble.layoutParams = params
        container.addView(bubble)
        dialogView?.findViewById<ScrollView>(R.id.dialog_scroll)?.post {
            dialogView?.findViewById<ScrollView>(R.id.dialog_scroll)?.fullScroll(View.FOCUS_DOWN)
        }
    }

    private fun closeDialog() {
        if (dialogView != null) {
            windowManager.removeView(dialogView)
            dialogView = null
        }
        isDialogOpen = false
    }

    private fun closeInput() {
        if (inputView != null) {
            windowManager.removeView(inputView)
            inputView = null
        }
        isInputOpen = false
    }

    private fun removeScrollPad() {
        if (scrollPadView != null) {
            windowManager.removeView(scrollPadView)
            scrollPadView = null
        }
    }

    private fun sendBroadcastToApp(action: String, content: String) {
        val intent = Intent(action)
        intent.putExtra("content", content)
        this.applicationContext.sendBroadcast(intent)
    }

    private fun sendMessage(content: String) {
        coroutineScope.launch {
            try {
                Log.d("FloatingBall", "Starting sendMessage with content: $content")
                val apiKey = getApiKey()
                if (apiKey.isEmpty()) {
                    Log.w("FloatingBall", "API Key is empty")
                    addDialogBubble("错误: 请设置 API Key", false)
                    return@launch
                }
                Log.d("FloatingBall", "API Key found, proceeding to call")
                conversationMessages.add(Message("user", content))
                val requestMessages = conversationMessages.toList()
                val response = withContext(Dispatchers.IO) {
                    try {
                        RetrofitInstance.api.getChatCompletion(
                            "Bearer $apiKey",
                            ChatRequest(model = "deepseek-chat", messages = requestMessages)
                        )
                    } catch (e: Exception) {
                        Log.e("FloatingBall", "API call failed in IO: ${e.message}", e)
                        null
                    }
                }
                if (response == null) {
                    addDialogBubble("错误: API 调用失败", false)
                    return@launch
                }
                val aiReply = response.choices.firstOrNull()?.message?.content ?: "无回复"
                Log.d("FloatingBall", "Received reply: $aiReply")
                addDialogBubble(aiReply, false)
                conversationMessages.add(Message("assistant", aiReply))
                storeMessage(content, aiReply)
            } catch (e: SecurityException) {
                Log.e("FloatingBall", "Permission Error: ${e.message}", e)
                addDialogBubble("错误: 缺少互联网权限，请在设置中授予", false)
            } catch (e: HttpException) {
                Log.e("FloatingBall", "HTTP Error: ${e.code()} - ${e.message()}", e)
                addDialogBubble("HTTP 错误: ${e.message()}", false)
            } catch (e: Exception) {
                Log.e("FloatingBall", "General Error: ${e.message}", e)
                addDialogBubble("错误: ${e.message}", false)
            } catch (t: Throwable) {
                Log.e("FloatingBall", "Unexpected Error: ${t.message}", t)
                addDialogBubble("意外错误: 请检查日志", false)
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
        archiveConversation("会话已归档")
        closeInput()
        closeDialog()
        ensureConversationSession()
        showDialogWithBubbles()
        isDialogOpen = true
        addDialogBubble("已开始新会话", false)
    }

    override fun onInterrupt() {}
    override fun onAccessibilityEvent(event: android.view.accessibility.AccessibilityEvent?) {}
    override fun onDestroy() {
        super.onDestroy()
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
}
