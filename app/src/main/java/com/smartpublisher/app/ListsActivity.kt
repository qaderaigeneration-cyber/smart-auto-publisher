package com.smartpublisher.app

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.smartpublisher.app.data.AppDatabase
import com.smartpublisher.app.data.entities.ListEntity
import kotlinx.coroutines.launch

class ListsActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var listView: ListView
    private lateinit var addButton: Button
    private var lists = mutableListOf<ListEntity>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lists)

        db = AppDatabase.getDatabase(this)
        listView = findViewById(R.id.lists_view)
        addButton = findViewById(R.id.add_list_button)

        loadLists()

        addButton.setOnClickListener {
            showAddListDialog()
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            val list = lists[position]
            // فتح شاشة الروابط
            val intent = Intent(this, LinksActivity::class.java).apply {
                putExtra("list_id", list.id)
                putExtra("list_name", list.name)
            }
            startActivity(intent)
        }

        listView.setOnItemLongClickListener { _, _, position, _ ->
            val list = lists[position]
            showListOptionsDialog(list, position)
            true
        }
    }

    override fun onResume() {
        super.onResume()
        loadLists()
    }

    private fun loadLists() {
        lifecycleScope.launch {
            lists = db.listDao().getAll().toMutableList()
            // تحديث الـ ListView
            // يمكنك استخدام ArrayAdapter هنا
        }
    }

    private fun showAddListDialog() {
        val input = EditText(this).apply {
            hint = "اسم القائمة"
            inputType = android.text.InputType.TYPE_CLASS_TEXT
        }

        AlertDialog.Builder(this)
            .setTitle("إضافة قائمة جديدة")
            .setView(input)
            .setPositiveButton("إضافة") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    lifecycleScope.launch {
                        db.listDao().insert(ListEntity(name = name))
                        loadLists()
                        Toast.makeText(this@ListsActivity, "تم إضافة القائمة", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "الرجاء إدخال اسم القائمة", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun showListOptionsDialog(list: ListEntity, position: Int) {
        val options = arrayOf("تعديل", "حذف", "تحديد/إلغاء التحديد")
        AlertDialog.Builder(this)
            .setTitle(list.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showEditListDialog(list)
                    1 -> deleteList(list, position)
                    2 -> toggleListSelection(list)
                }
            }
            .show()
    }

    private fun showEditListDialog(list: ListEntity) {
        val input = EditText(this).apply {
            setText(list.name)
            inputType = android.text.InputType.TYPE_CLASS_TEXT
        }

        AlertDialog.Builder(this)
            .setTitle("تعديل القائمة")
            .setView(input)
            .setPositiveButton("حفظ") { _, _ ->
                val newName = input.text.toString().trim()
                if (newName.isNotEmpty()) {
                    lifecycleScope.launch {
                        db.listDao().update(list.copy(name = newName))
                        loadLists()
                        Toast.makeText(this@ListsActivity, "تم تحديث القائمة", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun deleteList(list: ListEntity, position: Int) {
        AlertDialog.Builder(this)
            .setTitle("تأكيد الحذف")
            .setMessage("هل تريد حذف القائمة '${list.name}'؟")
            .setPositiveButton("حذف") { _, _ ->
                lifecycleScope.launch {
                    db.listDao().delete(list)
                    lists.removeAt(position)
                    loadLists()
                    Toast.makeText(this@ListsActivity, "تم حذف القائمة", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun toggleListSelection(list: ListEntity) {
        lifecycleScope.launch {
            db.listDao().updateSelected(list.id, !list.selected)
            loadLists()
            val status = if (!list.selected) "محددة" else "غير محددة"
            Toast.makeText(this@ListsActivity, "القائمة $status", Toast.LENGTH_SHORT).show()
        }
    }
}
