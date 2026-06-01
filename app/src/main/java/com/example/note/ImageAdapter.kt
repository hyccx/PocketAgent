package com.example.note

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

/**
 * 图片网格适配器
 * 功能：显示图片缩略图，支持多选和选中状态显示
 */
class ImageAdapter(
    private val images: List<ImageItem>,
    private val selectedImages: MutableList<ImageItem>,
    private val onImageClick: (ImageItem, Int) -> Unit,
    private val onImageLongClick: ((ImageItem, Int) -> Unit)? = null
) : RecyclerView.Adapter<ImageAdapter.ImageViewHolder>() {
    
    // 数据类：图片项
    data class ImageItem(
        val id: Long,  // _ID
        val uri: Uri,  // 图片URI
        val dateAdded: Long  // 添加时间
    )
    
    class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val thumbnail: ImageView = itemView.findViewById(R.id.img_thumbnail)
        val selectedOverlay: View = itemView.findViewById(R.id.view_selected_overlay)
        val selectedIndicator: View = itemView.findViewById(R.id.view_selected_indicator)
        val selectedNumber: TextView = itemView.findViewById(R.id.tv_selected_number)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_image_grid, parent, false)
        return ImageViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val image = images[position]
        
        // 使用Glide加载图片缩略图
        Glide.with(holder.itemView.context)
            .load(image.uri)
            .thumbnail(0.1f)  // 先加载10%大小的缩略图，提高性能
            .centerCrop()
            .into(holder.thumbnail)
        
        // 检查是否已选中
        val selectedIndex = selectedImages.indexOfFirst { it.id == image.id }
        val isSelected = selectedIndex >= 0
        
        // 更新选中状态指示器
        if (isSelected) {
            holder.selectedOverlay.visibility = View.VISIBLE
            holder.selectedIndicator.visibility = View.VISIBLE
            holder.selectedNumber.visibility = View.VISIBLE
            holder.selectedNumber.text = "${selectedIndex + 1}"  // 显示选中顺序（1、2、3...）
        } else {
            holder.selectedOverlay.visibility = View.GONE
            holder.selectedIndicator.visibility = View.GONE
            holder.selectedNumber.visibility = View.GONE
        }
        
        // 图片点击事件：切换选中状态
        holder.itemView.setOnClickListener {
            onImageClick(image, position)
        }
        
        // 图片长按事件：查看大图（子任务5中实现）
        if (onImageLongClick != null) {
            holder.itemView.setOnLongClickListener {
                onImageLongClick(image, position)
                true
            }
        }
    }
    
    override fun getItemCount(): Int = images.size
}

