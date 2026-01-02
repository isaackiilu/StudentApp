package com.example.studentmanagementapp

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "student.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "students"
        private const val COL_ID = "id"
        private const val COL_NAME = "name"
        private const val COL_EMAIL = "email"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT,
                $COL_EMAIL TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun addStudent(name: String, email: String): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_EMAIL, email)
        }
        val result = db.insert(TABLE_NAME, null, cv)
        db.close()
        return result != -1L
    }

    fun updateStudent(id: Int, name: String, email: String): Boolean {
        val db = writableDatabase
        val cv = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_EMAIL, email)
        }
        val result = db.update(TABLE_NAME, cv, "$COL_ID=?", arrayOf(id.toString()))
        db.close()
        return result > 0
    }

    fun deleteStudent(id: Int): Boolean {
        val db = writableDatabase
        val result = db.delete(TABLE_NAME, "$COL_ID=?", arrayOf(id.toString()))
        db.close()
        return result > 0
    }

    fun getAllStudents(): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_NAME", null)
    }
}