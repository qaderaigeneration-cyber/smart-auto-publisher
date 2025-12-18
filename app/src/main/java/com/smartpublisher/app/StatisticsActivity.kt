package com.smartpublisher.app

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.smartpublisher.app.data.AppDatabase
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class StatisticsActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var totalListsText: TextView
    private lateinit var totalLinksText: TextView
    private lateinit var totalStepsText: TextView
    private lateinit var lastPublishText: TextView
    private lateinit var successCountText: TextView
    private lateinit var failureCountText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)

        db = AppDatabase.getDatabase(this)

        // ربط العناصر
        totalListsText = findViewById(R.id.total_lists)
        totalLinksText = findViewById(R.id.total_links)
        totalStepsText = findViewById(R.id.total_steps)
        lastPublishText = findViewById(R.id.last_publish)
        successCountText = findViewById(R.id.success_count)
        failureCountText = findViewById(R.id.failure_count)

        loadStatistics()
    }

    override fun onResume() {
        super.onResume()
        loadStatistics()
    }

    private fun loadStatistics() {
        lifecycleScope.launch {
            // حساب الإحصائيات
            val totalLists = db.listDao().getAll().size
            val totalLinks = db.linkDao().getAll().size
            val totalSteps = db.clickStepDao().getAll().size

            totalListsText.text = totalLists.toString()
            totalLinksText.text = totalLinks.toString()
            totalStepsText.text = totalSteps.toString()

            // الوقت الحالي كآخر نشر (يمكن تحسينه بحفظ البيانات)
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale("ar", "SA"))
            lastPublishText.text = dateFormat.format(Date())

            // عدادات النجاح والفشل (يمكن تحسينها بحفظ البيانات)
            successCountText.text = "0"
            failureCountText.text = "0"
        }
    }
}
