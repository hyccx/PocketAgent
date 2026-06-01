package com.example.note

import android.content.ContentUris
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 相册选择Activity（类似微信、豆包的相册选择界面）
 * 功能：
 * - 顶部工具栏：取消按钮、相册分类选择
 * - 中间：图片网格列表
 * - 底部：添加按钮
 */
class ImageGalleryActivity : ComponentActivity() {
    
    private lateinit var cancelButton: ImageButton
    private lateinit var albumTitle: TextView
    private lateinit var imageRecyclerView: RecyclerView
    private lateinit var addButton: Button
    
    // 相册数据
    private val albums = mutableListOf<AlbumItem>()
    private var currentAlbumId: String? = null  // null表示"所有图片"
    
    // 图片数据
    private val images = mutableListOf<ImageAdapter.ImageItem>()
    private lateinit var imageAdapter: ImageAdapter
    
    // 选中的图片列表（按选中顺序）
    private val selectedImages = mutableListOf<ImageAdapter.ImageItem>()
    
    // 权限请求
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("ImageGallery", "权限已授予，开始加载相册")
            loadAlbums()
            loadImages()
        } else {
            Log.w("ImageGallery", "权限被拒绝")
            albumTitle.text = "需要相册权限"
            Toast.makeText(this, "需要相册权限才能查看图片", Toast.LENGTH_LONG).show()
        }
    }
    
    // 数据类：相册项
    data class AlbumItem(
        val id: String,  // bucket_id
        val name: String,  // bucket_display_name
        val count: Int  // 图片数量
    )
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 设置全屏模式，确保显示在最上层
        // 注意：由于输入框使用TYPE_APPLICATION_OVERLAY，会在启动相册前关闭输入框
        // 这样相册界面就能正常显示，不会被输入框挡住
        
        setContentView(R.layout.activity_image_gallery)
        
        // 初始化视图
        initViews()
        
        // 设置点击事件
        setupClickListeners()
        
        // 检查并请求权限
        checkAndRequestPermission()
        
        Log.d("ImageGallery", "相册选择界面已创建")
    }
    
    /**
     * 初始化视图
     */
    private fun initViews() {
        cancelButton = findViewById(R.id.btn_cancel)
        albumTitle = findViewById(R.id.tv_album_title)
        imageRecyclerView = findViewById(R.id.recycler_images)
        addButton = findViewById(R.id.btn_add)
        
        // 设置默认相册标题
        albumTitle.text = "所有图片"
        
        // 初始化RecyclerView
        setupRecyclerView()
    }
    
    /**
     * 设置点击事件
     */
    private fun setupClickListeners() {
        // 取消按钮：关闭Activity
        cancelButton.setOnClickListener {
            Log.d("ImageGallery", "点击取消按钮")
            finish()
        }
        
        // 相册标题：点击切换相册
        albumTitle.setOnClickListener {
            Log.d("ImageGallery", "点击相册标题")
            showAlbumSelector()
        }
        
        // 添加按钮：将选中的图片传递回FloatingBallService（子任务6）
        addButton.setOnClickListener {
            Log.d("ImageGallery", "点击添加按钮，已选中${selectedImages.size}张图片")
            if (selectedImages.isNotEmpty()) {
                // 将选中的图片URI通过BroadcastReceiver传递回FloatingBallService
                val imageUriStrings = selectedImages.map { it.uri.toString() }
                
                val intent = Intent("com.example.note.IMAGES_PICKED").apply {
                    putStringArrayListExtra("image_uris", ArrayList(imageUriStrings))
                }
                sendBroadcast(intent)
                
                Log.d("ImageGallery", "已发送${selectedImages.size}张图片到FloatingBallService")
                
                // 关闭Activity
                finish()
            }
        }
        
        // 初始状态：添加按钮隐藏（没有选中图片时）
        updateAddButtonVisibility()
    }
    
    /**
     * 检查并请求权限
     */
    private fun checkAndRequestPermission() {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            android.Manifest.permission.READ_MEDIA_IMAGES
        } else {
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        }
        
        when {
            ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED -> {
                // 权限已授予，直接加载
                Log.d("ImageGallery", "权限已授予")
                loadAlbums()
                loadImages()
            }
            else -> {
                // 请求权限
                Log.d("ImageGallery", "请求权限: $permission")
                requestPermissionLauncher.launch(permission)
            }
        }
    }
    
    /**
     * 加载相册列表
     */
    private fun loadAlbums() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val albumsList = withContext(Dispatchers.IO) {
                    queryAlbums()
                }
                
                albums.clear()
                albums.addAll(albumsList)
                
                Log.d("ImageGallery", "加载相册列表完成，共${albums.size}个相册")
                
                // 如果相册列表为空，显示提示
                if (albums.isEmpty()) {
                    albumTitle.text = "无相册"
                    Log.w("ImageGallery", "未找到任何相册")
                }
            } catch (e: Exception) {
                Log.e("ImageGallery", "加载相册列表失败: ${e.message}", e)
                albumTitle.text = "加载失败"
            }
        }
    }
    
    /**
     * 查询相册列表
     */
    private fun queryAlbums(): List<AlbumItem> {
        val albumsList = mutableListOf<AlbumItem>()
        
        val projection = arrayOf(
            MediaStore.Images.Media.BUCKET_ID,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media._ID
        )
        
        // 查询条件：图片大小大于0（排除无效图片）
        val selection = "${MediaStore.Images.Media.SIZE} > 0"
        val sortOrder = "${MediaStore.Images.Media.BUCKET_DISPLAY_NAME} ASC"
        
        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        Log.d("ImageGallery", "开始查询相册，URI: $uri")
        
        val cursor: Cursor? = try {
            contentResolver.query(uri, projection, selection, null, sortOrder)
        } catch (e: SecurityException) {
            Log.e("ImageGallery", "查询相册时权限不足: ${e.message}", e)
            return albumsList
        } catch (e: Exception) {
            Log.e("ImageGallery", "查询相册时发生错误: ${e.message}", e)
            return albumsList
        }
        
        cursor?.use {
            Log.d("ImageGallery", "查询结果：共${it.count}条记录")
            
            if (it.count == 0) {
                Log.w("ImageGallery", "未找到任何图片记录")
                return albumsList
            }
            
            val bucketIdColumn = it.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_ID)
            val bucketNameColumn = it.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            
            val albumMap = mutableMapOf<String, AlbumItem>()
            
            while (it.moveToNext()) {
                val bucketId = it.getString(bucketIdColumn)
                val bucketName = it.getString(bucketNameColumn) ?: "未知相册"
                
                if (albumMap.containsKey(bucketId)) {
                    // 更新图片数量
                    val existing = albumMap[bucketId]!!
                    albumMap[bucketId] = existing.copy(count = existing.count + 1)
                } else {
                    // 新建相册项
                    albumMap[bucketId] = AlbumItem(bucketId, bucketName, 1)
                    Log.d("ImageGallery", "发现新相册: $bucketName (ID: $bucketId)")
                }
            }
            
            albumsList.addAll(albumMap.values)
            Log.d("ImageGallery", "相册查询完成，共${albumsList.size}个相册")
        } ?: run {
            Log.w("ImageGallery", "查询相册返回null cursor")
        }
        
        // 按图片数量降序排序
        albumsList.sortByDescending { it.count }
        
        return albumsList
    }
    
    /**
     * 显示相册选择器（弹出菜单）
     */
    private fun showAlbumSelector() {
        if (albums.isEmpty()) {
            Toast.makeText(this, "没有可用的相册", Toast.LENGTH_SHORT).show()
            return
        }
        
        // 创建相册列表（包含"所有图片"选项）
        val albumNames = mutableListOf<String>()
        albumNames.add("所有图片")
        albums.forEach { album ->
            albumNames.add("${album.name} (${album.count})")
        }
        
        // 创建AlertDialog显示相册列表
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("选择相册")
        builder.setItems(albumNames.toTypedArray()) { dialog, which ->
            if (which == 0) {
                // 选择"所有图片"
                currentAlbumId = null
                albumTitle.text = "所有图片"
            } else {
                // 选择具体相册
                val selectedAlbum = albums[which - 1]
                currentAlbumId = selectedAlbum.id
                albumTitle.text = selectedAlbum.name
            }
            
            // 切换相册后更新图片列表
            loadImages()
            
            Log.d("ImageGallery", "切换到相册: ${albumTitle.text}")
            dialog.dismiss()
        }
        builder.show()
    }
    
    /**
     * 初始化RecyclerView
     */
    private fun setupRecyclerView() {
        // 创建适配器，支持选中状态
        imageAdapter = ImageAdapter(
            images = images,
            selectedImages = selectedImages,
            onImageClick = { image, position ->
                // 图片点击事件：切换选中状态
                toggleImageSelection(image, position)
            },
            onImageLongClick = { image, position ->
                // 长按事件（查看大图，子任务5中实现）
                Log.d("ImageGallery", "长按图片: ${image.uri}, position: $position")
                // TODO: 子任务5中实现图片预览功能
            }
        )
        
        // 设置GridLayoutManager（3列）
        val gridLayoutManager = GridLayoutManager(this, 3)
        imageRecyclerView.layoutManager = gridLayoutManager
        imageRecyclerView.adapter = imageAdapter
    }
    
    /**
     * 切换图片选中状态
     */
    private fun toggleImageSelection(image: ImageAdapter.ImageItem, position: Int) {
        val index = selectedImages.indexOfFirst { it.id == image.id }
        
        if (index >= 0) {
            // 已选中，取消选中
            selectedImages.removeAt(index)
            Log.d("ImageGallery", "取消选中图片: ${image.uri}")
        } else {
            // 未选中，添加到选中列表
            selectedImages.add(image)
            Log.d("ImageGallery", "选中图片: ${image.uri}，当前选中${selectedImages.size}张")
        }
        
        // 更新UI
        updateAddButtonVisibility()
        imageAdapter.notifyItemChanged(position)
        
        // 更新所有已选中项的显示（因为顺序可能改变）
        selectedImages.forEachIndexed { selectedIndex, selectedImage ->
            val itemPosition = images.indexOfFirst { it.id == selectedImage.id }
            if (itemPosition >= 0) {
                imageAdapter.notifyItemChanged(itemPosition)
            }
        }
    }
    
    /**
     * 更新添加按钮的显示/隐藏
     */
    private fun updateAddButtonVisibility() {
        if (selectedImages.isNotEmpty()) {
            addButton.visibility = View.VISIBLE
            addButton.text = "添加(${selectedImages.size})"
        } else {
            addButton.visibility = View.GONE
        }
    }
    
    /**
     * 加载图片列表
     */
    private fun loadImages() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val imagesList = withContext(Dispatchers.IO) {
                    queryImages()
                }
                
                images.clear()
                images.addAll(imagesList)
                
                // 清空选中列表（切换相册时）
                selectedImages.clear()
                updateAddButtonVisibility()
                
                imageAdapter.notifyDataSetChanged()
                
                Log.d("ImageGallery", "加载图片列表完成，共${images.size}张图片")
            } catch (e: Exception) {
                Log.e("ImageGallery", "加载图片列表失败: ${e.message}", e)
            }
        }
    }
    
    /**
     * 查询图片列表
     */
    private fun queryImages(): List<ImageAdapter.ImageItem> {
        val imagesList = mutableListOf<ImageAdapter.ImageItem>()
        
        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DATE_ADDED
        )
        
        // 根据当前选中的相册构建查询条件
        val selection = if (currentAlbumId != null) {
            "${MediaStore.Images.Media.BUCKET_ID} = ? AND ${MediaStore.Images.Media.SIZE} > 0"
        } else {
            "${MediaStore.Images.Media.SIZE} > 0"
        }
        
        val selectionArgs = if (currentAlbumId != null) {
            arrayOf(currentAlbumId)
        } else {
            null
        }
        
        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"  // 按添加时间降序排序（最新的在前）
        
        val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val cursor: Cursor? = contentResolver.query(uri, projection, selection, selectionArgs, sortOrder)
        
        cursor?.use {
            val idColumn = it.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val dateAddedColumn = it.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            
            while (it.moveToNext()) {
                val id = it.getLong(idColumn)
                val dateAdded = it.getLong(dateAddedColumn)
                
                // 构建图片URI
                val imageUri = ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    id
                )
                
                imagesList.add(ImageAdapter.ImageItem(id, imageUri, dateAdded))
            }
        }
        
        return imagesList
    }
}

