package com.resumix.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SummaryDao {

    @Query("SELECT * FROM summaries ORDER BY createdAt DESC")
    fun getAll(): Flow<List<SummaryEntity>>

    @Insert
    suspend fun insert(summary: SummaryEntity): Long

    @Query("DELETE FROM summaries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM summaries")
    suspend fun deleteAll()
}
