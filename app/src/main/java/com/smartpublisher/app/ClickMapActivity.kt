package com.smartpublisher.app

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.smartpublisher.app.data.AppDatabase
import com.smartpublisher.app.data.entities.ClickStepEntity
import kotlinx.coroutines.launch
import java.io.File

class ClickMapActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var stepsView: ListView
    private lateinit var addButton: Button
    private var steps = mutableListOf<ClickStepEntity>()
    private var currentImageUri: Uri? = null
    private var currentImageBitmap: Bitmap? = null
    private var isDrawing = false
    private var startX = 0f
    private var startY = 0f
    private var endX = 0f
    private var endY = 0f

    companion object {
        private const val PICK_IMAGE_REQUEST = 1
        private const val CAPTURE_IMAGE_REQUEST = 2
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clickmap)

        db = AppDatabase.getDatabase(this)
        stepsView = findViewById(R.id.steps_view)
        addButton = findViewById(R.id.add_step_button)

        loadSteps()

        addButton.setOnClickListener {
            showAddStepDialog()
        }

        stepsView.setOnItemLongClickListener { _, _, position, _ ->
            val step = steps[position]
            showStepOptionsDialog(step, position)
            true
        }
    }

    override fun onResume() {
        super.onResume()
        loadSteps()
    }

    private fun loadSteps() {
        lifecycleScope.launch {
            steps = db.clickStepDao().getAll().toMutableList()
            // تحديث الـ ListView
        }
    }

    private fun showAddStepDialog() {
        val options = arrayOf("التقاط صورة", "اختيار من المعرض")
        AlertDialog.Builder(this)
            .setTitle("إضافة خطوة جديدة")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> captureImage()
                    1 -> pickImage()
                }
            }
            .show()
    }

    private fun captureImage() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        startActivityForResult(intent, CAPTURE_IMAGE_REQUEST)
    }

    private fun pickImage() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK && data != null) {
            when (requestCode) {
                CAPTURE_IMAGE_REQUEST -> {
                    val bitmap = data.getParcelableExtra<Bitmap>("data")
                    if (bitmap != null) {
                        currentImageBitmap = bitmap
                        showDrawingDialog(bitmap)
                    }
                }
                PICK_IMAGE_REQUEST -> {
                    currentImageUri = data.data
                    if (currentImageUri != null) {
                        val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, currentImageUri)
                        currentImageBitmap = bitmap
                        showDrawingDialog(bitmap)
                    }
                }
            }
        }
    }

    private fun showDrawingDialog(bitmap: Bitmap) {
        val imageView = ImageView(this).apply {
            setImageBitmap(bitmap)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
        }

        val keywordInput = EditText(this).apply {
            hint = "كلمة مفتاحية (اختياري)"
            inputType = android.text.InputType.TYPE_CLASS_TEXT
        }

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            addView(imageView, android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                500
            ))
            addView(keywordInput)
        }

        AlertDialog.Builder(this)
            .setTitle("رسم مربع على الصورة")
            .setView(container)
            .setPositiveButton("حفظ") { _, _ ->
                val keyword = keywordInput.text.toString().trim()
                saveClickStep(bitmap, keyword)
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun saveClickStep(bitmap: Bitmap, keyword: String) {
        if (startX == 0f || startY == 0f) {
            Toast.makeText(this, "الرجاء رسم مربع على الصورة", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            // حفظ الصورة
            val imageFile = File(cacheDir, "step_${System.currentTimeMillis()}.jpg")
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, imageFile.outputStream())

            // حفظ خطوة النقر
            db.clickStepDao().insert(
                ClickStepEntity(
                    order = steps.size,
                    imageUri = imageFile.absolutePath,
                    boxX = startX,
                    boxY = startY,
                    boxWidth = Math.abs(endX - startX),
                    boxHeight = Math.abs(endY - startY),
                    keyword = keyword.ifEmpty { null }
                )
            )

            loadSteps()
            Toast.makeText(this@ClickMapActivity, "تم حفظ الخطوة", Toast.LENGTH_SHORT).show()

            // إعادة تعيين المتغيرات
            startX = 0f
            startY = 0f
            endX = 0f
            endY = 0f
        }
    }

    private fun showStepOptionsDialog(step: ClickStepEntity, position: Int) {
        val options = arrayOf("حذف")
        AlertDialog.Builder(this)
            .setTitle("الخطوة ${position + 1}")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> deleteStep(step, position)
                }
            }
            .show()
    }

    private fun deleteStep(step: ClickStepEntity, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("تأكيد الحذف")
            .setMessage("هل تريد حذف هذه الخطوة؟")
            .setPositiveButton("حذف") { _, _ ->
                lifecycleScope.launch {
                    db.clickStepDao().delete(step)
                    steps.removeAt(position)
                    loadSteps()
                    Toast.makeText(this@ClickMapActivity, "تم حذف الخطوة", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }
}
