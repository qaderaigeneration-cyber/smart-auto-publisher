package com.smartpublisher.app.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.smartpublisher.app.MainActivity
import com.smartpublisher.app.R
import com.smartpublisher.app.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * خدمة النشر في الخلفية
 */
class PublishingService : Service() {

    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private lateinit var db: AppDatabase
    private var isPublishing = false

    companion object {
        const val NOTIFICATION_ID = 1001
        const val CHANNEL_ID = "publishing_channel"
        const val ACTION_START = "com.smartpublisher.action.START"
        const val ACTION_STOP = "com.smartpublisher.action.STOP"
    }

    override fun onCreate() {
        super.onCreate()
        db = AppDatabase.getDatabase(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                startPublishing()
            }
            ACTION_STOP -> {
                stopPublishing()
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startPublishing() {
        if (isPublishing) return
        isPublishing = true

        scope.launch {
            try {
                // الحصول على القوائم المحددة
                val selectedLists = db.listDao().getSelectedLists()
                
                for (list in selectedLists) {
                    // الحصول على روابط القائمة
                    val links = db.linkDao().getByList(list.id)
                    
                    for (link in links) {
                        // فتح الرابط
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = android.net.Uri.parse(link.url)
                        }
                        startActivity(intent)
                        
                        // تنفيذ خطوات النقر
                        val steps = db.clickStepDao().getAll()
                        for (step in steps) {
                            // النقر على الإحداثيات المحددة
                            AutomationAccessibilityService.instance?.click(
                                step.boxX,
                                step.boxY
                            )
                            
                            // التحقق من الكلمة المفتاحية
                            if (!step.keyword.isNullOrEmpty()) {
                                AutomationAccessibilityService.instance?.waitFor(step.keyword)
                            }
                        }
                    }
                }
                
                isPublishing = false
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            } catch (e: Exception) {
                e.printStackTrace()
                isPublishing = false
            }
        }
    }

    private fun stopPublishing() {
        isPublishing = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "النشر التلقائي",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun getNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("الناشر الذكي")
            .setContentText("جاري النشر...")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }
}
