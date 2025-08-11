package com.pretend.yu.number.drawingboard.detail

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.graphics.scale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException


class DrawingHistoryManager(private val context: Context) {

    companion object {
        private const val PREF_NAME = "drawing_history"
        private const val HISTORY_KEY = "history"
        private const val IMAGE_QUALITY = 95
        private const val THUMBNAIL_SIZE = 200
    }

    private val sharedPref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val filesDir = context.filesDir


    suspend fun saveDrawingAsync(bitmap: Bitmap): Result<String> = withContext(Dispatchers.IO) {
        try {
            val filename = generateFilename()
            val file = File(filesDir, filename)

            file.outputStream().use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, IMAGE_QUALITY, outputStream)
            }

            addToHistory(filename)
            Result.success(filename)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }




    fun getHistoryList(): List<String> {
        return try {
            val historySet = sharedPref.getStringSet(HISTORY_KEY, emptySet()) ?: emptySet()
            historySet.toList()
                .filter { File(filesDir, it).exists() } // 过滤不存在的文件
                .sortedDescending() // 按时间倒序排列
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }


    suspend fun getHistoryListAsync(): List<String> = withContext(Dispatchers.IO) {
        getHistoryList()
    }


    fun loadDrawing(filename: String): Bitmap? {
        return try {
            val file = File(filesDir, filename)
            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath)
            } else {
                removeFromHistory(filename) // 如果文件不存在，从历史记录中移除
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }


    suspend fun loadDrawingAsync(filename: String): Bitmap? = withContext(Dispatchers.IO) {
        loadDrawing(filename)
    }


    fun createThumbnail(bitmap: Bitmap, maxSize: Int = THUMBNAIL_SIZE): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        val scale = minOf(
            maxSize.toFloat() / width,
            maxSize.toFloat() / height
        )

        val scaledWidth = (width * scale).toInt()
        val scaledHeight = (height * scale).toInt()

        return bitmap.scale(scaledWidth, scaledHeight)
    }


    fun loadThumbnail(filename: String, maxSize: Int = THUMBNAIL_SIZE): Bitmap? {
        return loadDrawing(filename)?.let { bitmap ->
            createThumbnail(bitmap, maxSize)
        }
    }


    suspend fun loadThumbnailAsync(filename: String, maxSize: Int = THUMBNAIL_SIZE): Bitmap? =
        withContext(Dispatchers.IO) {
            loadThumbnail(filename, maxSize)
        }


    fun deleteDrawing(filename: String): Boolean {
        return try {
            val file = File(filesDir, filename)
            val deleted = file.delete()

            if (deleted) {
                removeFromHistory(filename)
            }
            deleted
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteDrawingAsync(filename: String): Boolean = withContext(Dispatchers.IO) {
        deleteDrawing(filename)
    }













    /**
     * 获取文件信息
     */
    data class DrawingInfo(
        val filename: String,
        val size: Long,
        val lastModified: Long,
        val exists: Boolean
    )

    /**
     * 获取绘画文件信息
     */
    fun getDrawingInfo(filename: String): DrawingInfo {
        val file = File(filesDir, filename)
        return DrawingInfo(
            filename = filename,
            size = if (file.exists()) file.length() else 0L,
            lastModified = if (file.exists()) file.lastModified() else 0L,
            exists = file.exists()
        )
    }

    /**
     * 获取所有绘画文件信息
     */
    suspend fun getAllDrawingInfoAsync(): List<DrawingInfo> = withContext(Dispatchers.IO) {
        getHistoryList().map { filename ->
            getDrawingInfo(filename)
        }
    }

    private fun generateFilename(): String {
        return "drawing_${System.currentTimeMillis()}.png"
    }

    private fun addToHistory(filename: String) {
        try {
            val historySet = sharedPref.getStringSet(HISTORY_KEY, mutableSetOf())?.toMutableSet()
                ?: mutableSetOf()
            historySet.add(filename)
            sharedPref.edit().putStringSet(HISTORY_KEY, historySet).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun removeFromHistory(filename: String) {
        try {
            val historySet = sharedPref.getStringSet(HISTORY_KEY, mutableSetOf())?.toMutableSet()
                ?: mutableSetOf()
            historySet.remove(filename)
            sharedPref.edit().putStringSet(HISTORY_KEY, historySet).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}