package com.example.mobilememo.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MemoDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE memos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                content TEXT NOT NULL,
                image_uri TEXT,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS memos")
        onCreate(db)
    }

    fun getAll(): List<Memo> {
        val result = mutableListOf<Memo>()
        readableDatabase.query(
            TABLE,
            arrayOf("id", "title", "content", "image_uri", "created_at", "updated_at"),
            null,
            null,
            null,
            null,
            "updated_at DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += Memo(
                    id = cursor.getLong(0),
                    title = cursor.getString(1),
                    content = cursor.getString(2),
                    imageUri = cursor.getString(3),
                    createdAt = cursor.getLong(4),
                    updatedAt = cursor.getLong(5)
                )
            }
        }
        return result
    }

    fun insert(title: String, content: String, imageUri: String?): Long {
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put("title", title)
            put("content", content)
            put("image_uri", imageUri)
            put("created_at", now)
            put("updated_at", now)
        }
        return writableDatabase.insert(TABLE, null, values)
    }

    fun delete(id: Long) {
        writableDatabase.delete(TABLE, "id = ?", arrayOf(id.toString()))
    }

    companion object {
        private const val DB_NAME = "memos.db"
        private const val DB_VERSION = 1
        private const val TABLE = "memos"
    }
}
