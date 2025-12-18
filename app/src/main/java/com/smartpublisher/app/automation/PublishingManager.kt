package com.smartpublisher.app.automation

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.smartpublisher.app.data.AppDatabase
import com.smartpublisher.app.services.AutomationAccessibilityService
import kotlinx.coroutines.delay

/**
 * مدير النشر - ينسق بين قاعدة البيانات وخدمة الأتمتة
 */
class PublishingManager(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private var isPublishing = false
    private var isPaused = false

    /**
     * بدء النشر على جميع القوائم المحددة
     */
    suspend fun startPublishing(testMode: Boolean = false) {
        if (isPublishing) return
        isPublishing = true

        try {
            // الحصول على القوائم المحددة
            val selectedLists = db.listDao().getSelectedLists()
            
            if (selectedLists.isEmpty()) {
                isPublishing = false
                return
            }

            // الحصول على خطوات النقر
            val steps = db.clickStepDao().getAll()
            
            if (steps.isEmpty()) {
                isPublishing = false
                return
            }

            // في وضع التجربة، نشر على رابط واحد فقط
            val listsToProcess = if (testMode) selectedLists.take(1) else selectedLists

            for (list in listsToProcess) {
                if (!isPublishing || isPaused) break

                // الحصول على روابط القائمة
                val links = db.linkDao().getByList(list.id)

                for (link in links) {
                    if (!isPublishing || isPaused) break

                    // فتح الرابط
                    openLink(link.url)
                    
                    // الانتظار لتحميل الصفحة
                    delay(2000)

                    // تنفيذ خطوات النقر
                    for (step in steps) {
                        if (!isPublishing || isPaused) break

                        // النقر على الإحداثيات
                        AutomationAccessibilityService.instance?.click(
                            step.boxX,
                            step.boxY
                        )

                        // التحقق من الكلمة المفتاحية إن وجدت
                        if (!step.keyword.isNullOrEmpty()) {
                            AutomationAccessibilityService.instance?.waitFor(step.keyword)
                        }

                        // تأخير بين الخطوات
                        delay(500)
                    }

                    // تأخير بين الروابط
                    delay(1000)
                }
            }

        } finally {
            isPublishing = false
        }
    }

    /**
     * إيقاف النشر
     */
    fun stopPublishing() {
        isPublishing = false
    }

    /**
     * إيقاف مؤقت للنشر
     */
    fun pausePublishing() {
        isPaused = true
    }

    /**
     * استئناف النشر
     */
    fun resumePublishing() {
        isPaused = false
    }

    /**
     * فتح رابط في التطبيق
     */
    private fun openLink(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * الحصول على حالة النشر
     */
    fun isPublishingActive(): Boolean = isPublishing

    /**
     * الحصول على حالة الإيقاف المؤقت
     */
    fun isPaused(): Boolean = isPaused
}
