package com.smartpublisher.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.smartpublisher.app.data.AppDatabase
import com.smartpublisher.app.services.AutomationAccessibilityService
import com.smartpublisher.app.services.PublishingService
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var selectedListsText: TextView
    private lateinit var totalLinksText: TextView
    private lateinit var startButton: Button
    private lateinit var testModeButton: Button
    private lateinit var settingsButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = AppDatabase.getDatabase(this)

        // ربط العناصر
        selectedListsText = findViewById(R.id.selected_lists)
        totalLinksText = findViewById(R.id.total_links)
        startButton = findViewById(R.id.start_button)
        testModeButton = findViewById(R.id.test_mode_button)
        settingsButton = findViewById(R.id.settings_button)

        // تحميل الإحصائيات
        loadStats()

        // زر البدء
        startButton.setOnClickListener {
            if (!isAccessibilityServiceEnabled()) {
                Toast.makeText(this, "الرجاء تفعيل خدمة Accessibility", Toast.LENGTH_LONG).show()
                openAccessibilitySettings()
                return@setOnClickListener
            }

            startPublishing()
        }

        // زر وضع التجربة
        testModeButton.setOnClickListener {
            if (!isAccessibilityServiceEnabled()) {
                Toast.makeText(this, "الرجاء تفعيل خدمة Accessibility", Toast.LENGTH_LONG).show()
                openAccessibilitySettings()
                return@setOnClickListener
            }

            startTestMode()
        }

        // زر الإعدادات
        settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadStats()
    }

    private fun loadStats() {
        lifecycleScope.launch {
            val selectedCount = db.listDao().getSelectedLists().size
            val totalLinks = db.linkDao().getLinksFromSelectedLists().size

            selectedListsText.text = "$selectedCount قائمة محددة"
            totalLinksText.text = "$totalLinks رابط للنشر"
        }
    }

    private fun startPublishing() {
        val intent = Intent(this, PublishingService::class.java).apply {
            action = PublishingService.ACTION_START
        }
        startService(intent)
        Toast.makeText(this, "بدء النشر...", Toast.LENGTH_SHORT).show()
    }

    private fun startTestMode() {
        // نسخة اختبار من النشر على رابط واحد فقط
        lifecycleScope.launch {
            val links = db.linkDao().getLinksFromSelectedLists()
            if (links.isEmpty()) {
                Toast.makeText(this@MainActivity, "لا توجد روابط للاختبار", Toast.LENGTH_SHORT).show()
                return@launch
            }

            val link = links.first()
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = android.net.Uri.parse(link.url)
            }
            startActivity(intent)
            Toast.makeText(this@MainActivity, "وضع التجربة: ${link.title}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        return AutomationAccessibilityService.isEnabled()
    }

    private fun openAccessibilitySettings() {
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }
}
