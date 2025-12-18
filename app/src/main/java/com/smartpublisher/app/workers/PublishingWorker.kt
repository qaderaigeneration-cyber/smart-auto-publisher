package com.smartpublisher.app.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.smartpublisher.app.automation.PublishingManager
import com.smartpublisher.app.utils.NotificationHelper

/**
 * عامل النشر في الخلفية
 */
class PublishingWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val publishingManager = PublishingManager(context)
    private val notificationHelper = NotificationHelper(context)

    override suspend fun doWork(): Result {
        return try {
            // إظهار إشعار النشر الجاري
            notificationHelper.showPublishingNotification(
                "الناشر الذكي",
                "جاري النشر التلقائي..."
            )

            // بدء النشر
            publishingManager.startPublishing(testMode = false)

            // إظهار إشعار النجاح
            notificationHelper.showSuccessNotification(
                "الناشر الذكي",
                "تم الانتهاء من النشر بنجاح"
            )

            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()

            // إظهار إشعار الخطأ
            notificationHelper.showErrorNotification(
                "الناشر الذكي",
                "حدث خطأ أثناء النشر"
            )

            Result.retry()
        }
    }
}
