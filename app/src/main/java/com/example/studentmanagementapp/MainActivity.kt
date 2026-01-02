package com.example.studentmanagementapp

import android.database.Cursor
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var editName: TextInputEditText
    private lateinit var editEmail: TextInputEditText
    private lateinit var btnAdd: MaterialButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: StudentAdapter
    private val studentList = ArrayList<Student>()
    private var selectedStudentId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editName = findViewById(R.id.editName)
        editEmail = findViewById(R.id.editEmail)
        btnAdd = findViewById(R.id.btnAdd)
        recyclerView = findViewById(R.id.recyclerView)

        dbHelper = DatabaseHelper(this)

        adapter = StudentAdapter(
            studentList,
            onUpdateClick = { student ->
                editName.setText(student.name)
                editEmail.setText(student.email)
                selectedStudentId = student.id
                btnAdd.text = "Update Student"
            },
            onDeleteClick = { student ->
                dbHelper.deleteStudent(student.id)
                loadStudents()
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadStudents()

        btnAdd.setOnClickListener {
            val name = editName.text?.toString()?.trim() ?: ""
            val email = editEmail.text?.toString()?.trim() ?: ""

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Please enter both name and email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedStudentId == null) {
                if (dbHelper.addStudent(name, email)) loadStudents()
            } else {
                if (dbHelper.updateStudent(selectedStudentId!!, name, email)) {
                    loadStudents()
                    selectedStudentId = null
                    btnAdd.text = "Add Student"
                }
            }

            editName.text?.clear()
            editEmail.text?.clear()
        }
    }

    private fun loadStudents() {
        studentList.clear()
        val cursor: Cursor = dbHelper.getAllStudents()
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                val name = cursor.getString(cursor.getColumnIndexOrThrow("name"))
                val email = cursor.getString(cursor.getColumnIndexOrThrow("email"))
                studentList.add(Student(id, name, email))
            } while (cursor.moveToNext())
        }
        cursor.close()
        adapter.notifyDataSetChanged()
    }
}