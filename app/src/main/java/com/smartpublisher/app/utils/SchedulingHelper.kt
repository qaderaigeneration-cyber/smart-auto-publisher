package com.smartpublisher.app.utils

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * مساعد الجدولة باستخدام WorkManager
 */
class SchedulingHelper(private val context: Context) {

    private val workManager = WorkManager.getInstance(context)

    companion object {
        const val PUBLISHING_WORK_NAME = "publishing_work"
    }

    /**
     * جدولة النشر الدوري
     */
    fun schedulePeriodicPublishing(intervalMinutes: Long = 60) {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(false)
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val publishingWork = PeriodicWorkRequestBuilder<PublishingWorker>(
            intervalMinutes,
            TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniquePeriodicWork(
            PUBLISHING_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            publishingWork
        )
    }

    /**
     * إلغاء جدولة النشر
     */
    fun cancelScheduledPublishing() {
        workManager.cancelUniqueWork(PUBLISHING_WORK_NAME)
    }

    /**
     * الحصول على حالة الجدولة
     */
    fun isScheduled(): Boolean {
        val workInfo = workManager.getWorkInfosForUniqueWork(PUBLISHING_WORK_NAME)
        return try {
            !workInfo.get().isEmpty()
        } catch (e: Exception) {
            false
        }
    }
}
