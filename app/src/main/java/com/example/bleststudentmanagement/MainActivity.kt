package com.example.bleststudentmanagement

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private lateinit var studentListView: ListView
    private lateinit var nameEditText: EditText
    private lateinit var addButton: Button
    private lateinit var adapter: ArrayAdapter<String>
    private val studentList = mutableListOf<Student>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(com.example.bleststudentmanagement.R.layout.activity_main)

        studentListView = findViewById(com.example.bleststudentmanagement.R.id.listViewStudents)
        nameEditText = findViewById(com.example.bleststudentmanagement.R.id.editTextName)
        addButton = findViewById(com.example.bleststudentmanagement.R.id.buttonAdd)

        dbHelper = DBHelper(this)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        studentListView.adapter = adapter

        loadStudents()

        // Add or update student
        addButton.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            if (name.isNotEmpty()) {
                val db = dbHelper.writableDatabase
                // If editing, use tag to store id
                val editingId = addButton.tag as? Int
                if (editingId != null) {
                    dbHelper.updateStudent(Student(editingId, name), db)
                    addButton.text = "Add Student"
                    addButton.tag = null
                } else {
                    dbHelper.addStudent(Student(name = name), db)
                }
                nameEditText.text.clear()
                loadStudents()
            }
        }

        // Long click for options: Edit or Delete
        studentListView.setOnItemLongClickListener { _, _, position, _ ->
            val student = studentList[position]
            AlertDialog.Builder(this)
                .setTitle(student.name)
                .setItems(arrayOf("Edit", "Delete")) { _, which ->
                    when (which) {
                        0 -> editStudent(student) // Edit
                        1 -> deleteStudent(student) // Delete
                    }
                }.show()
            true
        }
    }

    private fun editStudent(student: Student) {
        nameEditText.setText(student.name)
        addButton.text = "Update Student"
        addButton.tag = student.id
    }

    private fun deleteStudent(student: Student) {
        AlertDialog.Builder(this)
            .setTitle("Delete Student")
            .setMessage("Are you sure you want to delete ${student.name}?")
            .setPositiveButton("Yes") { _, _ ->
                val db = dbHelper.writableDatabase
                dbHelper.deleteStudent(student.id, db)
                loadStudents()
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun loadStudents() {
        val db = dbHelper.readableDatabase
        studentList.clear()
        studentList.addAll(dbHelper.getAllStudents(db))
        adapter.clear()
        adapter.addAll(studentList.map { it.name })
        adapter.notifyDataSetChanged()
    }
}
