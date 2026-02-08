package com.example.peoplenotes.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.peoplenotes.data.entity.PersonTagCrossRef
import com.example.peoplenotes.data.entity.TagEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {
    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun getAllTags(): Flow<List<TagEntity>>

    @Insert
    suspend fun insert(tag: TagEntity): Long

    @Delete
    suspend fun delete(tag: TagEntity)

    @Insert
    suspend fun insertPersonTag(crossRef: PersonTagCrossRef)

    @Query("DELETE FROM person_tag_cross_ref WHERE personId = :personId AND tagId = :tagId")
    suspend fun deletePersonTag(personId: Long, tagId: Long)
}
