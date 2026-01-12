package com.example.bleststudentmanagement

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues

class DBHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "BlestStudents.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_NAME = "students"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    fun addStudent(student: Student, db: SQLiteDatabase) {
        val values = ContentValues().apply {
            put(COLUMN_NAME, student.name)
        }
        db.insert(TABLE_NAME, null, values)
    }

    fun getAllStudents(db: SQLiteDatabase): List<Student> {
        val list = mutableListOf<Student>()
        val cursor = db.rawQuery("SELECT * FROM $TABLE_NAME", null)
        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME))
                list.add(Student(id, name))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteStudent(id: Int, db: SQLiteDatabase) {
        db.delete(TABLE_NAME, "$COLUMN_ID=?", arrayOf(id.toString()))
    }

    fun updateStudent(student: Student, db: SQLiteDatabase) {
        val values = ContentValues().apply {
            put(COLUMN_NAME, student.name)
        }
        db.update(TABLE_NAME, values, "$COLUMN_ID=?", arrayOf(student.id.toString()))
    }
}
