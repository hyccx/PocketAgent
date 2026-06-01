package com.example.note.data

import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions

/**
 * OCR识别工具类
 * 文件说明：
 * - 用途：使用Google ML Kit实现文本识别功能，支持多种语言（包括中文）
 * - 版本：V1.0（2025-11-30）
 * - 修改记录：初始版本，使用中文识别器（支持中英文等多种语言）
 * - 使用说明：调用 recognizeText() 方法，传入 Bitmap 和回调函数即可
 */
object OcrHelper {
    private const val TAG = "OcrHelper"
    
    // 中文文本识别器（专门优化的中文识别模型，也支持英文等其他语言）
    // 注意：中文识别器实际上也支持英文等多种语言，识别准确率更高
    private val chineseTextRecognizer: TextRecognizer by lazy {
        TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
    }
    
    /**
     * 功能：识别图片中的文本内容
     * 通俗解释：将图片中的文字提取出来，支持中文、英文等多种语言
     * 
     * @param bitmap 要识别的图片（Bitmap格式）
     * @param useChineseRecognizer 是否使用中文识别器（true=使用专门的中文识别器，false=使用通用识别器）
     * @param onSuccess 识别成功回调，返回识别到的文本内容
     * @param onFailure 识别失败回调，返回错误信息
     */
    fun recognizeText(
        bitmap: Bitmap,
        useChineseRecognizer: Boolean = true,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        try {
            // 创建输入图像（旋转角度为0，表示不旋转）
            val image = InputImage.fromBitmap(bitmap, 0)
            
            // 使用中文识别器（支持中英文等多种语言，识别准确率更高）
            // 注意：即使 useChineseRecognizer 为 false，也使用中文识别器，因为它支持多种语言
            val recognizer = chineseTextRecognizer
            
            Log.d(TAG, "开始OCR识别，图片尺寸: ${bitmap.width}x${bitmap.height}，使用识别器: 中文识别器（支持多种语言）")
            
            // 执行识别
            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    try {
                        // 提取所有识别的文本
                        val recognizedText = extractText(visionText)
                        
                        if (recognizedText.isNotEmpty()) {
                            Log.d(TAG, "OCR识别成功，识别到文本长度: ${recognizedText.length}")
                            onSuccess(recognizedText)
                        } else {
                            Log.w(TAG, "OCR识别成功，但未识别到任何文本")
                            onFailure(Exception("未识别到任何文本，请确保图片中包含清晰的文字"))
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "处理OCR识别结果失败: ${e.message}", e)
                        onFailure(e)
                    }
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "OCR识别失败: ${e.message}", e)
                    onFailure(e)
                }
        } catch (e: Exception) {
            Log.e(TAG, "创建输入图像失败: ${e.message}", e)
            onFailure(e)
        }
    }
    
    /**
     * 功能：从识别结果中提取文本内容
     * 通俗解释：将ML Kit返回的识别结果转换为纯文本字符串
     * 
     * @param visionText ML Kit返回的识别结果
     * @return 提取的文本内容（已清理格式，去除多余空格和换行）
     */
    private fun extractText(visionText: Text): String {
        val textBuilder = StringBuilder()
        
        // 遍历所有文本块
        for (block in visionText.textBlocks) {
            // 遍历文本块中的所有行
            for (line in block.lines) {
                // 获取行的文本内容
                val lineText = line.text.trim()
                if (lineText.isNotEmpty()) {
                    textBuilder.append(lineText)
                    textBuilder.append("\n") // 每行之间用换行符分隔
                }
            }
        }
        
        // 清理文本：去除首尾空白，合并多个连续换行
        val result = textBuilder.toString()
            .trim()
            .replace(Regex("\n{3,}"), "\n\n") // 将3个或更多连续换行替换为2个换行
        
        Log.d(TAG, "提取文本完成，原始长度: ${textBuilder.length}，清理后长度: ${result.length}")
        return result
    }
    
    /**
     * 功能：关闭识别器，释放资源
     * 通俗解释：在不再需要OCR识别时，关闭识别器以释放内存
     * 
     * ⚠️ 注意：通常不需要手动关闭，识别器会在应用退出时自动释放
     * 但如果需要立即释放资源，可以调用此方法
     */
    fun close() {
        try {
            chineseTextRecognizer.close()
            Log.d(TAG, "OCR识别器已关闭")
        } catch (e: Exception) {
            Log.w(TAG, "关闭OCR识别器失败: ${e.message}", e)
        }
    }
}

