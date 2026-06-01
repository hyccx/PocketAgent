package com.example.note

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity

/**
 * 透明的Activity，用于处理图片选择
 * 从FloatingBallService启动，选择图片后返回结果
 */
class ImagePickerActivity : ComponentActivity() {
    
    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val imageUri: Uri? = result.data?.data
            if (imageUri != null) {
                // 将结果返回给FloatingBallService
                val resultIntent = Intent("com.example.note.IMAGE_PICKED")
                resultIntent.putExtra("image_uri", imageUri.toString())
                sendBroadcast(resultIntent)
                Log.d("ImagePicker", "已发送图片选择结果: $imageUri")
            } else {
                Log.w("ImagePicker", "图片Uri为空")
            }
        }
        // 关闭Activity
        finish()
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 启动图片选择器
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        imagePickerLauncher.launch(intent)
    }
}

