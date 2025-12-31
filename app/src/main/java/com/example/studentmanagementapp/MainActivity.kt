package com.example.studentmanagementapp

import android.database.Cursor
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
class MainActivity : AppCompatActivity() {
    private lateinit var editName: EditText
    private lateinit var editEmail: EditText
    private lateinit var btnAdd: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: StudentAdapter
    private val studentList = ArrayList<Student>()
    private var selectedStudentId: Int? = null  // Track student for update

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editName = findViewById(R.id.editName)
        editEmail = findViewById(R.id.editEmail)
        btnAdd = findViewById(R.id.btnAdd)
        recyclerView = findViewById(R.id.recyclerView)

        dbHelper = DatabaseHelper(this)
        adapter = StudentAdapter(studentList,
            onUpdateClick = { student ->
                // Fill fields for editing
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
            val name = editName.text.toString()
            val email = editEmail.text.toString()

            if (selectedStudentId == null) {
                // Add new student
                if (dbHelper.addStudent(name, email)) {
                    loadStudents()
                }
            } else {
                // Update existing student
                if (dbHelper.updateStudent(selectedStudentId!!, name, email)) {
                    loadStudents()
                    selectedStudentId = null
                    btnAdd.text = "Add Student"
                }
            }
            editName.text.clear()
            editEmail.text.clear()
        }
    }

    private fun loadStudents() {
        studentList.clear()
        val cursor: Cursor = dbHelper.getAllStudents()
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(0)
                val name = cursor.getString(1)
                val email = cursor.getString(2)
                studentList.add(Student(id, name, email))
            } while (cursor.moveToNext())
        }
        cursor.close()
        adapter.notifyDataSetChanged()
    }
}