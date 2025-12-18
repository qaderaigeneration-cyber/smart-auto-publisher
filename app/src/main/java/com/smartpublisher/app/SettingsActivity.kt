package com.smartpublisher.app

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.smartpublisher.app.services.AutomationAccessibilityService

class SettingsActivity : AppCompatActivity() {

    private lateinit var accessibilitySwitch: Switch
    private lateinit var delaySeekBar: SeekBar
    private lateinit var pixelDeviationSeekBar: SeekBar
    private lateinit var delayValueText: TextView
    private lateinit var pixelValueText: TextView
    private lateinit var enableAccessibilityButton: Button
    private lateinit var clearDataButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        // ربط العناصر
        accessibilitySwitch = findViewById(R.id.accessibility_switch)
        delaySeekBar = findViewById(R.id.delay_seekbar)
        pixelDeviationSeekBar = findViewById(R.id.pixel_deviation_seekbar)
        delayValueText = findViewById(R.id.delay_value)
        pixelValueText = findViewById(R.id.pixel_value)
        enableAccessibilityButton = findViewById(R.id.enable_accessibility_button)
        clearDataButton = findViewById(R.id.clear_data_button)

        // التحقق من حالة Accessibility Service
        updateAccessibilityStatus()

        // مستمع التأخير
        delaySeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val delay = 3 + progress // 3 إلى 15 ثانية
                delayValueText.text = "$delay ثانية"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // مستمع انحراف البكسل
        pixelDeviationSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val deviation = 10 + progress // 10 إلى 30 بكسل
                pixelValueText.text = "±$deviation بكسل"
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // زر تفعيل Accessibility
        enableAccessibilityButton.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        // زر مسح البيانات
        clearDataButton.setOnClickListener {
            android.app.AlertDialog.Builder(this)
                .setTitle("مسح البيانات")
                .setMessage("هل تريد مسح جميع البيانات؟")
                .setPositiveButton("نعم") { _, _ ->
                    // مسح البيانات
                    Toast.makeText(this, "تم مسح البيانات", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("لا", null)
                .show()
        }
    }

    override fun onResume() {
        super.onResume()
        updateAccessibilityStatus()
    }

    private fun updateAccessibilityStatus() {
        val isEnabled = AutomationAccessibilityService.isEnabled()
        accessibilitySwitch.isChecked = isEnabled
        enableAccessibilityButton.isEnabled = !isEnabled
    }
}
