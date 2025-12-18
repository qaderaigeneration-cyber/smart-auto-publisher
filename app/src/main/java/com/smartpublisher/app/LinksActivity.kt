package com.smartpublisher.app

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.smartpublisher.app.data.AppDatabase
import com.smartpublisher.app.data.entities.LinkEntity
import kotlinx.coroutines.launch

class LinksActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private var listId: Int = 0
    private var listName: String = ""
    private lateinit var listView: ListView
    private lateinit var addButton: Button
    private var links = mutableListOf<LinkEntity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_links)

        db = AppDatabase.getDatabase(this)
        listId = intent.getIntExtra("list_id", 0)
        listName = intent.getStringExtra("list_name") ?: ""

        title = listName

        listView = findViewById(R.id.links_view)
        addButton = findViewById(R.id.add_link_button)

        loadLinks()

        addButton.setOnClickListener {
            showAddLinkDialog()
        }

        listView.setOnItemLongClickListener { _, _, position, _ ->
            val link = links[position]
            showLinkOptionsDialog(link, position)
            true
        }
    }

    override fun onResume() {
        super.onResume()
        loadLinks()
    }

    private fun loadLinks() {
        lifecycleScope.launch {
            links = db.linkDao().getByList(listId).toMutableList()
            // تحديث الـ ListView
        }
    }

    private fun showAddLinkDialog() {
        val titleInput = EditText(this).apply {
            hint = "اسم المجموعة"
            inputType = android.text.InputType.TYPE_CLASS_TEXT
        }

        val urlInput = EditText(this).apply {
            hint = "رابط المجموعة"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
        }

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            addView(titleInput)
            addView(urlInput)
        }

        AlertDialog.Builder(this)
            .setTitle("إضافة رابط جديد")
            .setView(container)
            .setPositiveButton("إضافة") { _, _ ->
                val title = titleInput.text.toString().trim()
                val url = urlInput.text.toString().trim()

                if (title.isNotEmpty() && url.isNotEmpty()) {
                    lifecycleScope.launch {
                        db.linkDao().insert(
                            LinkEntity(
                                listId = listId,
                                title = title,
                                url = url,
                                order = links.size
                            )
                        )
                        loadLinks()
                        Toast.makeText(this@LinksActivity, "تم إضافة الرابط", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "الرجاء ملء جميع الحقول", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun showLinkOptionsDialog(link: LinkEntity, position: Int) {
        val options = arrayOf("تعديل", "حذف")
        AlertDialog.Builder(this)
            .setTitle(link.title)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditLinkDialog(link)
                    1 -> deleteLink(link, position)
                }
            }
            .show()
    }

    private fun showEditLinkDialog(link: LinkEntity) {
        val titleInput = EditText(this).apply {
            setText(link.title)
            inputType = android.text.InputType.TYPE_CLASS_TEXT
        }

        val urlInput = EditText(this).apply {
            setText(link.url)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
        }

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            addView(titleInput)
            addView(urlInput)
        }

        AlertDialog.Builder(this)
            .setTitle("تعديل الرابط")
            .setView(container)
            .setPositiveButton("حفظ") { _, _ ->
                val newTitle = titleInput.text.toString().trim()
                val newUrl = urlInput.text.toString().trim()

                if (newTitle.isNotEmpty() && newUrl.isNotEmpty()) {
                    lifecycleScope.launch {
                        db.linkDao().update(link.copy(title = newTitle, url = newUrl))
                        loadLinks()
                        Toast.makeText(this@LinksActivity, "تم تحديث الرابط", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun deleteLink(link: LinkEntity, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("تأكيد الحذف")
            .setMessage("هل تريد حذف الرابط '${link.title}'؟")
            .setPositiveButton("حذف") { _, _ ->
                lifecycleScope.launch {
                    db.linkDao().delete(link)
                    links.removeAt(position)
                    loadLinks()
                    Toast.makeText(this@LinksActivity, "تم حذف الرابط", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }
}
