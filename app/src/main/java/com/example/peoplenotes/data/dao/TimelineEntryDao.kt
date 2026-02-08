package com.example.peoplenotes.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.peoplenotes.data.entity.TimelineEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TimelineEntryDao {
    @Query("SELECT * FROM timeline_entries WHERE personId = :personId ORDER BY date DESC, createdAt DESC")
    fun getEntriesForPerson(personId: Long): Flow<List<TimelineEntryEntity>>

    @Insert
    suspend fun insert(entry: TimelineEntryEntity): Long

    @Update
    suspend fun update(entry: TimelineEntryEntity)

    @Delete
    suspend fun delete(entry: TimelineEntryEntity)

    @Query("SELECT * FROM timeline_entries WHERE content LIKE '%' || :query || '%'")
    fun searchEntries(query: String): Flow<List<TimelineEntryEntity>>
}
