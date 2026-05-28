package com.example.mobilememo.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MemoRepository(context: Context) {
    private val database = MemoDatabaseHelper(context.applicationContext)

    suspend fun loadMemos(): List<Memo> = withContext(Dispatchers.IO) {
        database.getAll()
    }

    suspend fun addMemo(title: String, content: String, imageUri: String?): List<Memo> =
        withContext(Dispatchers.IO) {
            database.insert(title, content, imageUri)
            database.getAll()
        }

    suspend fun deleteMemo(id: Long): List<Memo> = withContext(Dispatchers.IO) {
        database.delete(id)
        database.getAll()
    }
}
