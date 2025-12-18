package com.smartpublisher.app.utils

import android.content.Context
import android.net.Uri
import java.io.File

/**
 * مدير المحتوى المتعدد
 * يدير النصوص والصور والفيديوهات
 */
class ContentManager(private val context: Context) {

    /**
     * محتوى المنشور
     */
    data class PostContent(
        val text: String = "",
        val images: List<Uri> = emptyList(),
        val video: Uri? = null,
        val folderPath: String? = null
    )

    /**
     * التحقق من صحة المحتوى
     */
    fun validateContent(content: PostContent): Boolean {
        return content.text.isNotEmpty() || 
               content.images.isNotEmpty() || 
               content.video != null
    }

    /**
     * الحصول على حجم الملف
     */
    fun getFileSize(uri: Uri): Long {
        return try {
            val file = File(uri.path ?: return 0)
            file.length()
        } catch (e: Exception) {
            0
        }
    }

    /**
     * التحقق من حجم الفيديو (حد أقصى 500 ميجا)
     */
    fun isVideoSizeValid(uri: Uri): Boolean {
        val maxSize = 500 * 1024 * 1024 // 500 MB
        return getFileSize(uri) <= maxSize
    }

    /**
     * التحقق من عدد الصور (حد أقصى 10)
     */
    fun isImageCountValid(images: List<Uri>): Boolean {
        return images.size <= 10
    }

    /**
     * الحصول على الملفات من المجلد
     */
    fun getFilesFromFolder(folderPath: String): List<File> {
        return try {
            val folder = File(folderPath)
            if (folder.isDirectory) {
                folder.listFiles()?.toList() ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * فصل الصور والفيديوهات من المجلد
     */
    fun separateMediaFiles(files: List<File>): Pair<List<File>, List<File>> {
        val images = mutableListOf<File>()
        val videos = mutableListOf<File>()

        for (file in files) {
            when {
                isImageFile(file) -> images.add(file)
                isVideoFile(file) -> videos.add(file)
            }
        }

        return Pair(images, videos)
    }

    /**
     * التحقق من أن الملف صورة
     */
    private fun isImageFile(file: File): Boolean {
        val imageExtensions = listOf("jpg", "jpeg", "png", "gif", "bmp", "webp")
        return imageExtensions.any { file.name.endsWith(it, ignoreCase = true) }
    }

    /**
     * التحقق من أن الملف فيديو
     */
    private fun isVideoFile(file: File): Boolean {
        val videoExtensions = listOf("mp4", "avi", "mov", "mkv", "flv", "wmv", "webm")
        return videoExtensions.any { file.name.endsWith(it, ignoreCase = true) }
    }

    /**
     * إنشاء محتوى من مجلد
     */
    fun createContentFromFolder(folderPath: String, text: String): PostContent {
        val files = getFilesFromFolder(folderPath)
        val (images, videos) = separateMediaFiles(files)

        return PostContent(
            text = text,
            images = images.map { Uri.fromFile(it) },
            video = if (videos.isNotEmpty()) Uri.fromFile(videos[0]) else null,
            folderPath = folderPath
        )
    }
}
