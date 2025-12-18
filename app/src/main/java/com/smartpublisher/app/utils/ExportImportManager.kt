package com.smartpublisher.app.utils

import android.content.Context
import com.smartpublisher.app.data.AppDatabase
import com.smartpublisher.app.data.entities.ClickStepEntity
import com.smartpublisher.app.data.entities.LinkEntity
import com.smartpublisher.app.data.entities.ListEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileWriter
import java.io.FileReader

/**
 * مدير التصدير والاستيراد
 * يصدر ويستورد البيانات بصيغة JSON
 */
class ExportImportManager(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)

    /**
     * تصدير جميع البيانات إلى ملف JSON
     */
    suspend fun exportData(filePath: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val lists = db.listDao().getAll()
            val links = db.linkDao().getAll()
            val steps = db.clickStepDao().getAll()

            val jsonObject = JSONObject().apply {
                put("lists", JSONArray(lists.map { it.toJson() }))
                put("links", JSONArray(links.map { it.toJson() }))
                put("steps", JSONArray(steps.map { it.toJson() }))
                put("exportDate", System.currentTimeMillis())
                put("version", "1.0")
            }

            val file = File(filePath)
            FileWriter(file).use { writer ->
                writer.write(jsonObject.toString(2))
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * استيراد البيانات من ملف JSON
     */
    suspend fun importData(filePath: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val file = File(filePath)
            val content = FileReader(file).use { it.readText() }
            val jsonObject = JSONObject(content)

            // استيراد القوائم
            val listsArray = jsonObject.getJSONArray("lists")
            for (i in 0 until listsArray.length()) {
                val listJson = listsArray.getJSONObject(i)
                val list = ListEntity.fromJson(listJson)
                db.listDao().insert(list)
            }

            // استيراد الروابط
            val linksArray = jsonObject.getJSONArray("links")
            for (i in 0 until linksArray.length()) {
                val linkJson = linksArray.getJSONObject(i)
                val link = LinkEntity.fromJson(linkJson)
                db.linkDao().insert(link)
            }

            // استيراد الخطوات
            val stepsArray = jsonObject.getJSONArray("steps")
            for (i in 0 until stepsArray.length()) {
                val stepJson = stepsArray.getJSONObject(i)
                val step = ClickStepEntity.fromJson(stepJson)
                db.clickStepDao().insert(step)
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * مسح جميع البيانات
     */
    suspend fun clearAllData(): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            db.listDao().deleteAll()
            db.linkDao().deleteAll()
            db.clickStepDao().deleteAll()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

// إضافة دوال التحويل إلى JSON للـ Entities

fun ListEntity.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("selected", selected)
    put("createdAt", createdAt)
}

fun ListEntity.Companion.fromJson(json: JSONObject): ListEntity {
    return ListEntity(
        id = json.optInt("id", 0),
        name = json.optString("name", ""),
        selected = json.optBoolean("selected", false),
        createdAt = json.optLong("createdAt", System.currentTimeMillis())
    )
}

fun LinkEntity.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("listId", listId)
    put("title", title)
    put("url", url)
    put("order", order)
}

fun LinkEntity.Companion.fromJson(json: JSONObject): LinkEntity {
    return LinkEntity(
        id = json.optInt("id", 0),
        listId = json.optInt("listId", 0),
        title = json.optString("title", ""),
        url = json.optString("url", ""),
        order = json.optInt("order", 0)
    )
}

fun ClickStepEntity.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("order", order)
    put("imageUri", imageUri)
    put("boxX", boxX)
    put("boxY", boxY)
    put("boxWidth", boxWidth)
    put("boxHeight", boxHeight)
    put("keyword", keyword)
}

fun ClickStepEntity.Companion.fromJson(json: JSONObject): ClickStepEntity {
    return ClickStepEntity(
        id = json.optInt("id", 0),
        order = json.optInt("order", 0),
        imageUri = json.optString("imageUri", ""),
        boxX = json.optDouble("boxX", 0.0).toFloat(),
        boxY = json.optDouble("boxY", 0.0).toFloat(),
        boxWidth = json.optDouble("boxWidth", 0.0).toFloat(),
        boxHeight = json.optDouble("boxHeight", 0.0).toFloat(),
        keyword = json.optString("keyword", null)
    )
}
